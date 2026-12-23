package com.vestalihy.flame;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.dynamicbuffer.DynamicBufferType;
import foundry.veil.api.client.render.framebuffer.AdvancedFbo;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

@EventBusSubscriber(modid="vestalihy",value={Dist.CLIENT})
public final class VeilLightBuffers {
    private static final Map<Integer, DepthSnapshot> geometryDepth = new HashMap<>();
    private static final Map<Integer, Inputs> inputs = new HashMap<>();
    private static final Set<Integer> captured = new HashSet<>();
    private static Inputs active;
    private static int lightingDepth;

    public static int geometryDepthTexture(int fbo) {
        DepthSnapshot s = geometryDepth.get(fbo);
        return captured.contains(fbo) && s != null ? s.texture : 0;
    }

    public static int geometryColorTexture(int fbo) {
        DepthSnapshot s = geometryDepth.get(fbo);
        return captured.contains(fbo) && s != null ? s.color : 0;
    }

    public static int depthTexture() {
        return active == null ? 0 : lightingDepth;
    }

    public static int albedoTexture(int fbo) {
        Inputs value = inputs.get(fbo);
        return value == null ? 0 : value.color;
    }

    public static void end() {
        active = null;
    }

    /** Динамические буферы Veil не подменяются (заглушка для миксина). */
    public static int texture(DynamicBufferType type) {
        return 0;
    }

    private static int texture(int format, int external, int width, int height) {
        int id = GL11.glGenTextures();
        RenderSystem.bindTexture((int)id);
        GL11.glTexImage2D((int)3553, (int)0, (int)format, (int)width, (int)height, (int)0, (int)external, (int)5126, (ByteBuffer)null);
        GL11.glTexParameteri((int)3553, (int)10241, (int)9728);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9728);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        return id;
    }

    private static int fbo(int texture) {
        int fbo = GL30.glGenFramebuffers();
        GL30.glBindFramebuffer((int)36009, (int)fbo);
        GL30.glFramebufferTexture2D((int)36009, (int)36064, (int)3553, (int)texture, (int)0);
        GL11.glDrawBuffer((int)36064);
        if (GL30.glCheckFramebufferStatus((int)36009) != 36053) {
            throw new IllegalStateException("Incomplete light input framebuffer");
        }
        return fbo;
    }

    @SubscribeEvent
    public static void captureGeometry(RenderLevelStageEvent event) {
        Stage stage = event.getStage();
        if (stage != Stage.AFTER_SKY && stage != Stage.AFTER_TRIPWIRE_BLOCKS) {
            return;
        }
        AdvancedFbo source = AdvancedFbo.getMainFramebuffer();
        if (stage == Stage.AFTER_SKY) {
            captured.remove(source.getId());
            return;
        }
        if (!ExplosionLighting.hasLights() || !source.isDepthTextureAttachment()) {
            return;
        }
        try (LightingRenderState state = new LightingRenderState();){
            RenderSystem.activeTexture((int)33984);
            DepthSnapshot old = geometryDepth.get(source.getId());
            if (old == null || old.width != source.getWidth() || old.height != source.getHeight()) {
                if (old != null) {
                    RenderSystem.deleteTexture((int)old.texture);
                    RenderSystem.deleteTexture((int)old.color);
                }
                old = new DepthSnapshot(VeilLightBuffers.texture(36012, 6402, source.getWidth(), source.getHeight()), VeilLightBuffers.texture(34842, 6408, source.getWidth(), source.getHeight()), source.getWidth(), source.getHeight());
                geometryDepth.put(source.getId(), old);
            }
            RenderSystem.bindTexture((int)old.texture);
            GL30.glBindFramebuffer((int)36008, (int)source.getId());
            GL11.glCopyTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)0, (int)0, (int)source.getWidth(), (int)source.getHeight());
            int readBuffer = GL11.glGetInteger((int)3074);
            try {
                GL11.glReadBuffer((int)36064);
                RenderSystem.bindTexture((int)old.color);
                GL11.glCopyTexSubImage2D((int)3553, (int)0, (int)0, (int)0, (int)0, (int)0, (int)source.getWidth(), (int)source.getHeight());
            }
            finally {
                GL11.glReadBuffer((int)readBuffer);
            }
            captured.add(source.getId());
        }
    }

    public static boolean begin() {
        active = null;
        ExplosionLighting.prepareLights((float)Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        if (!ExplosionLighting.hasLights()) {
            return true;
        }
        ShaderInstance shader = FlameShaders.getLightBufferShader();
        if (shader == null) {
            return false;
        }
        AdvancedFbo source = AdvancedFbo.getMainFramebuffer();
        if (!source.isDepthTextureAttachment()) {
            return false;
        }
        int width = source.getWidth();
        int height = source.getHeight();
        lightingDepth = VeilLightBuffers.geometryDepthTexture(source.getId());
        if (lightingDepth == 0) {
            lightingDepth = source.getDepthTextureAttachment().getId();
        }
        try (LightingRenderState state = new LightingRenderState();){
            RenderSystem.activeTexture((int)33984);
            Inputs target = inputs.get(source.getId());
            if (target == null || target.width != width || target.height != height) {
                if (target != null) {
                    VeilLightBuffers.destroy(target);
                }
                int color = VeilLightBuffers.texture(34842, 6408, width, height);
                int normal = VeilLightBuffers.texture(34842, 6408, width, height);
                target = new Inputs(color, normal, VeilLightBuffers.fbo(color), VeilLightBuffers.fbo(normal), width, height);
                inputs.put(source.getId(), target);
            }
            GL11.glDisable((int)3089);
            GL30.glBindFramebuffer((int)36008, (int)source.getId());
            int previousRead = GL11.glGetInteger((int)3074);
            try {
                GL11.glReadBuffer((int)36064);
                GL30.glBindFramebuffer((int)36009, (int)target.colorFbo);
                GL30.glBlitFramebuffer((int)0, (int)0, (int)width, (int)height, (int)0, (int)0, (int)width, (int)height, (int)16384, (int)9728);
                ByteBuffer mask = BufferUtils.createByteBuffer((int)4);
                GL11.glGetBooleanv((int)3107, (ByteBuffer)mask);
                try {
                    RenderSystem.colorMask((boolean)false, (boolean)false, (boolean)false, (boolean)true);
                    RenderSystem.clearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                    GL11.glClear((int)16384);
                    RenderSystem.colorMask((mask.get(0) != 0 ? 1 : 0) != 0, (mask.get(1) != 0 ? 1 : 0) != 0, (mask.get(2) != 0 ? 1 : 0) != 0, (mask.get(3) != 0 ? 1 : 0) != 0);
                }
                catch (Throwable throwable) {
                    RenderSystem.colorMask((mask.get(0) != 0 ? 1 : 0) != 0, (mask.get(1) != 0 ? 1 : 0) != 0, (mask.get(2) != 0 ? 1 : 0) != 0, (mask.get(3) != 0 ? 1 : 0) != 0);
                    throw throwable;
                }
            }
            finally {
                GL11.glReadBuffer((int)previousRead);
            }
            GL30.glBindFramebuffer((int)36009, (int)target.normalFbo);
            RenderSystem.viewport((int)0, (int)0, (int)width, (int)height);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask((boolean)false);
            RenderSystem.disableBlend();
            RenderSystem.disableCull();
            shader.setSampler("DepthSampler", (Object)lightingDepth);
            shader.safeGetUniform("InverseProjection").set(VeilRenderSystem.renderer().getCameraMatrices().getInverseProjectionMatrix());
            shader.safeGetUniform("PixelSize").set(1.0f / (float)width, 1.0f / (float)height);
            RenderSystem.setShader(() -> shader);
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            b.addVertex(-1.0f, -1.0f, 0.0f).setUv(0.0f, 0.0f);
            b.addVertex(1.0f, -1.0f, 0.0f).setUv(1.0f, 0.0f);
            b.addVertex(1.0f, 1.0f, 0.0f).setUv(1.0f, 1.0f);
            b.addVertex(-1.0f, 1.0f, 0.0f).setUv(0.0f, 1.0f);
            BufferUploader.drawWithShader((MeshData)b.buildOrThrow());
            active = target;
            return true;
        }
    }

    private static void destroy(Inputs input) {
        RenderSystem.deleteTexture((int)input.color);
        RenderSystem.deleteTexture((int)input.normal);
        GL30.glDeleteFramebuffers((int)input.colorFbo);
        GL30.glDeleteFramebuffers((int)input.normalFbo);
    }

    public static void close() {
        active = null;
        if (geometryDepth.isEmpty() && inputs.isEmpty()) {
            return;
        }
        try (LightingRenderState state = new LightingRenderState();){
            geometryDepth.values().forEach(s -> {
                RenderSystem.deleteTexture((int)s.texture);
                RenderSystem.deleteTexture((int)s.color);
            });
            geometryDepth.clear();
            captured.clear();
            inputs.values().forEach(VeilLightBuffers::destroy);
            inputs.clear();
        }
    }

    private VeilLightBuffers() {
    }

    private record DepthSnapshot(int texture, int color, int width, int height) {}
    private record Inputs(int color, int normal, int colorFbo, int normalFbo, int width, int height) {}
}
