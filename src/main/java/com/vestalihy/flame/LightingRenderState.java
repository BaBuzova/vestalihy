package com.vestalihy.flame;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

final class LightingRenderState
implements AutoCloseable {
    private final int read = GL11.glGetInteger((int)36010);
    private final int draw = GL11.glGetInteger((int)36006);
    private final int active = GL11.glGetInteger((int)34016);
    private final int program = GL11.glGetInteger((int)35725);
    private final int[] viewport = new int[4];
    private final int[] textures = new int[4];
    private final int[] samplers = new int[4];
    private final float[] clear = new float[4];
    private final ByteBuffer colors = BufferUtils.createByteBuffer((int)4);
    private final boolean depth = GL11.glIsEnabled((int)2929);
    private final boolean blend = GL11.glIsEnabled((int)3042);
    private final boolean cull = GL11.glIsEnabled((int)2884);
    private final boolean scissor = GL11.glIsEnabled((int)3089);
    private final boolean mask = GL11.glGetBoolean((int)2930);
    private final int srcRgb = GL11.glGetInteger((int)32969);
    private final int dstRgb = GL11.glGetInteger((int)32968);
    private final int srcAlpha = GL11.glGetInteger((int)32971);
    private final int dstAlpha = GL11.glGetInteger((int)32970);
    private final ShaderInstance shader = RenderSystem.getShader();

    LightingRenderState() {
        GL11.glGetBooleanv((int)3107, (ByteBuffer)this.colors);
        GL11.glGetIntegerv((int)2978, (int[])this.viewport);
        GL11.glGetFloatv((int)3106, (float[])this.clear);
        for (int i = 0; i < this.textures.length; ++i) {
            RenderSystem.activeTexture((int)(33984 + i));
            this.textures[i] = GL11.glGetInteger((int)32873);
            this.samplers[i] = GL11.glGetInteger((int)35097);
            GL33.glBindSampler((int)i, (int)0);
        }
        RenderSystem.activeTexture((int)this.active);
    }

    @Override
    public void close() {
        GL30.glBindFramebuffer((int)36008, (int)this.read);
        GL30.glBindFramebuffer((int)36009, (int)this.draw);
        RenderSystem.viewport((int)this.viewport[0], (int)this.viewport[1], (int)this.viewport[2], (int)this.viewport[3]);
        RenderSystem.colorMask((this.colors.get(0) != 0 ? 1 : 0) != 0, (this.colors.get(1) != 0 ? 1 : 0) != 0, (this.colors.get(2) != 0 ? 1 : 0) != 0, (this.colors.get(3) != 0 ? 1 : 0) != 0);
        RenderSystem.clearColor((float)this.clear[0], (float)this.clear[1], (float)this.clear[2], (float)this.clear[3]);
        RenderSystem.depthMask((boolean)this.mask);
        if (this.depth) {
            RenderSystem.enableDepthTest();
        } else {
            RenderSystem.disableDepthTest();
        }
        if (this.blend) {
            RenderSystem.enableBlend();
        } else {
            RenderSystem.disableBlend();
        }
        if (this.cull) {
            RenderSystem.enableCull();
        } else {
            RenderSystem.disableCull();
        }
        if (this.scissor) {
            GL11.glEnable((int)3089);
        } else {
            GL11.glDisable((int)3089);
        }
        RenderSystem.blendFuncSeparate((int)this.srcRgb, (int)this.dstRgb, (int)this.srcAlpha, (int)this.dstAlpha);
        for (int i = 0; i < this.textures.length; ++i) {
            RenderSystem.activeTexture((int)(33984 + i));
            RenderSystem.bindTexture((int)(GL11.glIsTexture((int)this.textures[i]) ? this.textures[i] : 0));
            GL33.glBindSampler((int)i, (int)this.samplers[i]);
        }
        RenderSystem.activeTexture((int)this.active);
        RenderSystem.setShader(() -> this.shader);
        GlStateManager._glUseProgram((int)this.program);
    }
}
