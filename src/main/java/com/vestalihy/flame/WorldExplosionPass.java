package com.vestalihy.flame;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import foundry.veil.api.client.render.framebuffer.AdvancedFbo;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.*;
import org.lwjgl.opengl.*;

/** One surface-light pass covers ordinary and DH terrain, independent of native Veil light rendering. */
@net.neoforged.fml.common.EventBusSubscriber(modid="vestalihy",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class WorldExplosionPass {
    private static int diagFrame;
    @net.neoforged.bus.api.SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void render(RenderLevelStageEvent event){
        boolean opticalOnly=event.getStage()==RenderLevelStageEvent.Stage.AFTER_PARTICLES;
        if((!opticalOnly && event.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS) || !ExplosionLighting.hasLights())return;
        var shader=FlameShaders.getWorldExplosionShader();if(shader==null)return;
        if(!opticalOnly){VeilLightBuffers.begin();VeilLightBuffers.end();}
        var source=AdvancedFbo.getMainFramebuffer();if(!source.isDepthTextureAttachment())return;
        var camera=event.getCamera().getPosition();
        var lights=ExplosionLighting.visibleLights(camera,event.getPartialTick().getGameTimeDeltaPartialTick(false));
        if(lights.isEmpty())return;
        int mainDepth=VeilLightBuffers.geometryDepthTexture(source.getId());if(mainDepth==0)mainDepth=source.getDepthTextureAttachment().getId();
        int albedo=VeilLightBuffers.geometryColorTexture(source.getId());
        if(albedo==0)albedo=VeilLightBuffers.albedoTexture(source.getId());
        renderSurface(source.getId(),source.getWidth(),source.getHeight(),mainDepth,albedo,camera,event.getModelViewMatrix(),event.getProjectionMatrix(),event.getPartialTick().getGameTimeDeltaPartialTick(false),opticalOnly);
    }
    public static void renderCamera(int framebuffer,int width,int height,int depth,net.minecraft.world.phys.Vec3 camera,Matrix4f view,Matrix4f projection,float partial){
        ExplosionLighting.prepareLights(partial);
        renderSurface(framebuffer,width,height,depth,DistantTerrainBridge.depth()>0?VeilLightBuffers.geometryColorTexture(framebuffer):0,camera,view,projection,partial,false);
    }
    static void renderSurface(int framebuffer,int width,int height,int mainDepth,int albedo,net.minecraft.world.phys.Vec3 camera,Matrix4f viewMatrix,Matrix4f projection,float partial,boolean opticalOnly){
        var shader=FlameShaders.getWorldExplosionShader();if(shader==null)return;
        var lights=ExplosionLighting.visibleLights(camera,partial);if(lights.isEmpty())return;
        int dh=DistantTerrainBridge.depth();
        var shadows=!opticalOnly && lights.stream().anyMatch(light->light.energy()>0)?BlockLightOcclusion.prepare(camera):new BlockLightOcclusion.Snapshot(0,net.minecraft.world.phys.Vec3.ZERO,0);
        int[] buffers=null;
        try(var state=new LightingRenderState()){
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,framebuffer);
            buffers=new int[GL11.glGetInteger(GL20.GL_MAX_DRAW_BUFFERS)];
            for(int i=0;i<buffers.length;i++)buffers[i]=GL11.glGetInteger(GL20.GL_DRAW_BUFFER0+i);
            GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0);
            GL11.glDisable(GL11.GL_SCISSOR_TEST);RenderSystem.colorMask(true,true,true,true);
            RenderSystem.viewport(0,0,width,height);RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_COLOR,GL11.GL_ZERO,GL11.GL_ONE);
            shader.setSampler("MainDepth",mainDepth);shader.setSampler("DhDepth",dh>0?dh:mainDepth);
            shader.setSampler("AlbedoSampler",albedo>0?albedo:mainDepth);
            shader.setSampler("ShadowGrid",shadows.texture()>0?shadows.texture():mainDepth);
            shader.safeGetUniform("ShadowSize").set((float)shadows.size());
            shader.safeGetUniform("ShadowOrigin").set((float)(shadows.origin().x-camera.x),(float)(shadows.origin().y-camera.y),(float)(shadows.origin().z-camera.z));
            shader.safeGetUniform("InverseView").set(new Matrix4f(viewMatrix).invert());
            shader.safeGetUniform("Projection").set(projection);
            shader.safeGetUniform("HasAlbedo").set(albedo>0?1F:0F);shader.safeGetUniform("HasDh").set(dh>0?1F:0F);
            shader.safeGetUniform("InverseProjection").set(new Matrix4f(projection).invert());
            shader.safeGetUniform("DhInverseProjection").set(DistantTerrainBridge.inverseProjection());
            shader.safeGetUniform("DhToMainView").set(DistantTerrainBridge.toMainView(camera,viewMatrix));
            shader.safeGetUniform("Aspect").set((float)width/height);
            shader.safeGetUniform("FlameTime").set((System.nanoTime()%60_000_000_000L)/1_000_000_000F);
            RenderSystem.setShader(()->shader);
            for(var light:lights){
                if(opticalOnly?light.optical()<=0:light.energy()<=0)continue;
                var view=new Vector3f((float)(light.position().x-camera.x),(float)(light.position().y-camera.y),(float)(light.position().z-camera.z));
                viewMatrix.transformPosition(view);
                // Фрустум-куллинг: сфера влияния источника целиком вне пирамиды — квад не рисуем.
                // Для освещения это радиус затухания света, для оптики — гало + луч факела.
                float bound=opticalOnly?light.opticalSize()+light.exhaustLength()+1F:light.radius();
                if(offscreenFrustum(view,bound,projection))continue;
                shader.safeGetUniform("Light").set(view.x,view.y,view.z,light.radius());
                shader.safeGetUniform("LightColor").set(light.red(),light.green(),light.blue());
                shader.safeGetUniform("Energy").set(opticalOnly?0F:light.energy());
                var clip=projection.transform(new Vector4f(view,1));
                float radius=(float)java.lang.Math.clamp(light.opticalSize()*projection.m11()/java.lang.Math.max(1,-2*view.z),.0005,.35);
                float intensity=opticalOnly && clip.w>0 && light.exhaustLength()<=0?light.optical():0;
                shader.safeGetUniform("Flash").set(clip.w>0?clip.x/clip.w*.5F+.5F:.5F,clip.w>0?clip.y/clip.w*.5F+.5F:.5F,intensity,radius);
                var exhaustView=viewMatrix.transformDirection(new Vector3f((float)light.exhaust().x,(float)light.exhaust().y,(float)light.exhaust().z));
                shader.safeGetUniform("Exhaust").set(exhaustView.x,exhaustView.y,exhaustView.z,light.exhaustLength());
                shader.safeGetUniform("ExhaustRadius").set(light.exhaustLength()>4.5F?1.05F:light.exhaustLength()>3F?.85F:.18F);
                var swirlView=viewMatrix.transformDirection(new Vector3f((float)light.swirl().x,(float)light.swirl().y,(float)light.swirl().z));
                shader.safeGetUniform("Swirl").set(swirlView.x,swirlView.y,swirlView.z,0F);
                var tailView=new Vector3f(view).add(exhaustView.mul(light.exhaustLength()));
                var tailClip=projection.transform(new Vector4f(tailView,1));
                float screenLength=clip.w>0&&tailClip.w>0?(float)java.lang.Math.hypot((clip.x/clip.w-tailClip.x/tailClip.w)*width/2F,(clip.y/clip.w-tailClip.y/tailClip.w)*height/2F):0;
                float tailIntensity=opticalOnly && light.exhaustLength()>0?light.optical():0;
                float nozzleWidth=light.exhaustLength()>4.5F?1.20F:light.exhaustLength()>3F?.95F:.26F;
                float beamWidth=(float)java.lang.Math.clamp(nozzleWidth*projection.m11()/java.lang.Math.max(1,-2*view.z),.0003,.06);
                shader.safeGetUniform("Beam").set(tailClip.w>0?tailClip.x/tailClip.w*.5F+.5F:.5F,tailClip.w>0?tailClip.y/tailClip.w*.5F+.5F:.5F,tailIntensity,beamWidth);
                shader.safeGetUniform("TailDepth").set(tailView.z);
                var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
                b.addVertex(-1,-1,0).setUv(0,0);b.addVertex(1,-1,0).setUv(1,0);b.addVertex(1,1,0).setUv(1,1);b.addVertex(-1,1,0).setUv(0,1);
                BufferUploader.drawWithShader(b.buildOrThrow());
            }
            GL20.glDrawBuffers(buffers);buffers=null;
        }finally{
            if(buffers!=null){int draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,framebuffer);GL20.glDrawBuffers(buffers);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);}
        }
    }
    /** Сфера источника (центр в view-space, радиус bound) целиком вне перспективной пирамиды камеры.
     *  Плоскости пирамиды: право x+z·tanX=0, лево x−z·tanX=0 (внутри — x+z·tanX<0 и x−z·tanX>0). */
    private static boolean offscreenFrustum(Vector3f view,float bound,Matrix4f projection){
        if(view.z>bound)return true;
        float tanX=1F/projection.m00(),tanY=1F/projection.m11();
        float marginX=bound*(float)java.lang.Math.sqrt(1F+tanX*tanX),marginY=bound*(float)java.lang.Math.sqrt(1F+tanY*tanY);
        return view.x+view.z*tanX>marginX || view.z*tanX-view.x>marginX
            || view.y+view.z*tanY>marginY || view.z*tanY-view.y>marginY;
    }
    private WorldExplosionPass(){}
}
