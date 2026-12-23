package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vestalihy.block.OpticsModuleBlock;
import com.vestalihy.block.OpticsModuleBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import javax.annotation.Nullable;
import org.jetbrains.annotations.NotNull;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.joml.Quaternionf;

public class OpticsModuleRenderer implements BlockEntityRenderer<OpticsModuleBlockEntity> {
    public OpticsModuleRenderer(BlockEntityRendererProvider.Context context) {}

    public void render(OpticsModuleBlockEntity opticsModuleBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int n, int n2) {
        poseStack.pushPose();
        float f2 = opticsModuleBlockEntity.getOffsetX();
        float f3 = opticsModuleBlockEntity.getOffsetY();
        float f4 = opticsModuleBlockEntity.getOffsetZ();
        poseStack.translate(f2, f3, f4);
        BlockState blockState = opticsModuleBlockEntity.getBlockState();
        if (blockState.hasProperty((Property) OpticsModuleBlock.FACING)) {
            float f5 = opticsModuleBlockEntity.getYaw();
            float f6 = opticsModuleBlockEntity.getPitch();
            // Командирский прицел: его активный оптический модуль только вращается
            // по горизонтали, вперёд/назад не наклоняется — наклон остаётся только
            // в камере (данные pitch в BE не трогаются, наведение ПТУР не страдает).
            if (com.vestalihy.client.AimingHandler.isCommanderScope()
                    && opticsModuleBlockEntity.getBlockPos().equals(com.vestalihy.client.AimingHandler.getOpticsModulePos())) {
                f6 = 0.0f;
            }
            if (f5 != 0.0f || f6 != 0.0f) {
                Direction facing = (Direction) blockState.getValue((Property) OpticsModuleBlock.FACING);
                float f7 = f5 - facing.toYRot();
                poseStack.translate(0.5f, 0.5f, 0.5f);
                poseStack.mulPose(new Quaternionf().rotationYXZ(-f7 * ((float) Math.PI / 180), -f6 * ((float) Math.PI / 180), 0.0f));
                poseStack.translate(-0.5f, -0.5f, -0.5f);
            }
        }
        BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderer();
        BakedModel bakedModel = blockRenderDispatcher.getBlockModel(blockState);
        RenderType renderType = ItemBlockRenderTypes.getRenderType(blockState, false);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(renderType);
        blockRenderDispatcher.getModelRenderer().renderModel(poseStack.last(), vertexConsumer, blockState, bakedModel, 1.0f, 1.0f, 1.0f, n, n2);
        // Copycat: если применён материал — родная модель не рисуется, вместо неё
        // квадры модуля с текстурой материала (своя развёртка сохраняется).
        BlockState skin = opticsModuleBlockEntity.getSkin();
        if (skin != null) {
            renderSkinQuads(poseStack, multiBufferSource, blockState, skin, bakedModel, n, n2);
        }
        poseStack.popPose();
    }

    /** Переносит квадры модели модуля в спрайт материала-скина: форма и развёртка
     *  модуля сохраняются, текстура становится как у блока, которым кликнули. */
    private static void renderSkinQuads(PoseStack poseStack, MultiBufferSource multiBufferSource,
                                        BlockState moduleState, BlockState skinState, BakedModel bakedModel,
                                        int light, int overlay) {
        BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderer();
        TextureAtlasSprite to = blockRenderDispatcher.getBlockModelShaper().getParticleIcon(skinState);
        RenderType renderType = ItemBlockRenderTypes.getRenderType(skinState, false);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(renderType);
        RandomSource random = RandomSource.create(42L);
        for (Direction side : Direction.values()) {
            emitRemapped(poseStack.last(), vertexConsumer, bakedModel, moduleState, side, to, light, overlay, random);
        }
        emitRemapped(poseStack.last(), vertexConsumer, bakedModel, moduleState, null, to, light, overlay, random);
    }

    private static void emitRemapped(PoseStack.Pose pose, VertexConsumer vertexConsumer, BakedModel bakedModel,
                                     BlockState moduleState, @Nullable Direction side, TextureAtlasSprite to,
                                     int light, int overlay, RandomSource random) {
        for (BakedQuad quad : bakedModel.getQuads(moduleState, side, random)) {
            TextureAtlasSprite from = quad.getSprite();
            if (from == null) {
                vertexConsumer.putBulkData(pose, quad, 1.0f, 1.0f, 1.0f, 1.0f, light, overlay, false);
                continue;
            }
            float u0 = from.getU0();
            float du = from.getU1() - u0;
            float v0 = from.getV0();
            float dv = from.getV1() - v0;
            int[] verts = quad.getVertices();
            float[] x = new float[4];
            float[] y = new float[4];
            float[] z = new float[4];
            float[] u = new float[4];
            float[] v = new float[4];
            int[] color = new int[4];
            for (int i = 0; i < 4; ++i) {
                int o = i * 8;
                x[i] = Float.intBitsToFloat(verts[o]);
                y[i] = Float.intBitsToFloat(verts[o + 1]);
                z[i] = Float.intBitsToFloat(verts[o + 2]);
                color[i] = verts[o + 3];
                u[i] = (Float.intBitsToFloat(verts[o + 4]) - u0) / du;
                v[i] = (Float.intBitsToFloat(verts[o + 5]) - v0) / dv;
            }
            for (int i = 0; i < 4; ++i) {
                vertexConsumer.addVertex(pose, x[i], y[i], z[i])
                        .setColor(color[i])
                        .setUv(to.getU(u[i]), to.getV(v[i]))
                        .setOverlay(overlay)
                        .setLight(light)
                        .setNormal(pose, quad.getDirection().getNormal().getX(), quad.getDirection().getNormal().getY(), quad.getDirection().getNormal().getZ());
            }
        }
    }
}
