/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 */
package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.vestalihy.client.render.BbModelRenderer;
import com.vestalihy.entity.PturEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class PturRenderer
extends EntityRenderer<PturEntity> {
    private static final ResourceLocation JSON_LOC = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"models/block/ptur.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/entity/ptur.png");
    private BbModelRenderer model;

    public PturRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = BbModelRenderer.load(context.getResourceManager(), JSON_LOC);
    }

    public void render(PturEntity pturEntity, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
        poseStack.pushPose();
        float f3 = Mth.wrapDegrees((float)pturEntity.yRotO);
        float f4 = Mth.wrapDegrees((float)pturEntity.getYRot());
        if (f4 - f3 < -180.0f) {
            f3 -= 360.0f;
        } else if (f4 - f3 > 180.0f) {
            f3 += 360.0f;
        }
        float f5 = Mth.lerp((float)f2, (float)f3, (float)f4);
        float f6 = Mth.lerp((float)f2, (float)pturEntity.xRotO, (float)pturEntity.getXRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(-f5 + 180.0f));
        poseStack.mulPose(Axis.XP.rotationDegrees(-f6));
        float roll = ((float)pturEntity.tickCount + f2) * 40.0f;
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
        poseStack.translate(-0.5f, -0.15625f, -0.28125f);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)TEXTURE));
        this.model.render(poseStack, vertexConsumer, n);
        poseStack.popPose();
        // РРљ-РјР°СЏС‡РѕРє: РєСЂР°СЃРЅРѕРµ СЃРІРµС‡РµРЅРёРµ РЅР° С…РІРѕСЃС‚Рµ СЂР°РєРµС‚С‹ (РІРёРґРµРЅ РѕРїРµСЂР°С‚РѕСЂСѓ РёР·РґР°Р»РµРєР°).
        PturGlowRenderer.renderTailGlow(poseStack, multiBufferSource, this.entityRenderDispatcher.cameraOrientation(), pturEntity, f2, 1.95, 0.27);
        super.render(pturEntity, f, f2, poseStack, multiBufferSource, n);
    }

    public ResourceLocation getTextureLocation(PturEntity pturEntity) {
        return TEXTURE;
    }
}

