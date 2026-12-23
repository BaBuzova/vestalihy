package com.vestalihy.flame;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.*;
import java.nio.ByteBuffer;
import java.util.*;

/** Local collision occupancy, independent of the camera depth map and source visibility. */
public final class BlockLightOcclusion {
    public static final int SIZE=64;
    private static final Map<Integer,Grid> grids=new HashMap<>();
    private static Object world;
    private static final class Grid {
        int texture,x,y,z;
        long tick=Long.MIN_VALUE;
        final ByteBuffer pixels=org.lwjgl.BufferUtils.createByteBuffer(SIZE*SIZE*SIZE);
    }
    public record Snapshot(int texture,Vec3 origin,int size) {}
    public static Snapshot prepare(Vec3 eye){
        var level=Minecraft.getInstance().level;
        if(level==null)return new Snapshot(0,Vec3.ZERO,0);
        if(world!=level){close();world=level;}
        var grid=grids.computeIfAbsent(0,key->new Grid());
        int x=(Math.floorDiv((int)Math.floor(eye.x),16)-2)*16;
        int y=(Math.floorDiv((int)Math.floor(eye.y),16)-2)*16;
        int z=(Math.floorDiv((int)Math.floor(eye.z),16)-2)*16;
        long tick=level.getGameTime();
        if(grid.texture==0 || grid.x!=x || grid.y!=y || grid.z!=z || tick-grid.tick>=2 || tick<grid.tick){
            grid.x=x;grid.y=y;grid.z=z;grid.tick=tick;
            var masks=new IdentityHashMap<BlockState,Integer>();
            var pos=new BlockPos.MutableBlockPos();
            for(int dz=0;dz<SIZE;dz++)for(int dy=0;dy<SIZE;dy++)for(int dx=0;dx<SIZE;dx++){
                pos.set(x+dx,y+dy,z+dz);
                int mask=0;
                if(level.hasChunkAt(pos)){
                    BlockState state=level.getBlockState(pos);
                    if(!state.isAir()){
                        Integer cached=masks.get(state);
                        if(cached!=null)mask=cached;
                        else {
                            if(!state.is(net.minecraft.tags.BlockTags.IMPERMEABLE) && !state.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS) && !state.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_PANES) && !state.is(net.minecraft.world.level.block.Blocks.GLASS_PANE)){
                                var shape=state.getCollisionShape(level,pos);
                                for(var box:shape.toAabbs())for(int iz=0;iz<2;iz++)for(int iy=0;iy<2;iy++)for(int ix=0;ix<2;ix++){
                                    if(box.maxX>ix*.5+1e-5 && box.minX<(ix+1)*.5-1e-5 && box.maxY>iy*.5+1e-5 && box.minY<(iy+1)*.5-1e-5 && box.maxZ>iz*.5+1e-5 && box.minZ<(iz+1)*.5-1e-5)
                                        mask|=1<<(ix+iy*2+iz*4);
                                }
                            }
                            masks.put(state,mask);
                        }
                    }
                }
                grid.pixels.put(dx+dy*SIZE+dz*SIZE*SIZE,(byte)mask);
            }
            try(var state=new LightingRenderState()){
                RenderSystem.activeTexture(GL13.GL_TEXTURE0);
                if(grid.texture==0)grid.texture=GL11.glGenTextures();
                RenderSystem.bindTexture(grid.texture);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL30.GL_R8,SIZE*SIZE,SIZE,0,GL11.GL_RED,GL11.GL_UNSIGNED_BYTE,grid.pixels);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
            }
        }
        return new Snapshot(grid.texture,new Vec3(x,y,z),SIZE);
    }
    public static void close(){
        for(var g:grids.values())if(g.texture!=0)RenderSystem.deleteTexture(g.texture);
        grids.clear();
    }
    private BlockLightOcclusion(){}
}
