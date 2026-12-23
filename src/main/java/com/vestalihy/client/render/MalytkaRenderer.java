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
import com.vestalihy.entity.MalytkaEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class MalytkaRenderer
extends EntityRenderer<MalytkaEntity> {
    private static final ResourceLocation JSON_LOC = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"models/block/malytka.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/entity/malytka.png");
    private BbModelRenderer model;

    public MalytkaRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = BbModelRenderer.load(context.getResourceManager(), JSON_LOC);
    }

    public void render(MalytkaEntity malytkaEntity, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
        poseStack.pushPose();
        float f3 = Mth.wrapDegrees((float)malytkaEntity.yRotO);
        float f4 = Mth.wrapDegrees((float)malytkaEntity.getYRot());
        if (f4 - f3 < -180.0f) {
            f3 -= 360.0f;
        } else if (f4 - f3 > 180.0f) {
            f3 += 360.0f;
        }
        float f5 = Mth.lerp((float)f2, (float)f3, (float)f4);
        float f6 = Mth.lerp((float)f2, (float)malytkaEntity.xRotO, (float)malytkaEntity.getXRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(-f5 + 180.0f));
        poseStack.mulPose(Axis.XP.rotationDegrees(-f6));
        poseStack.translate(-0.5f, -0.1875f, -0.28125f);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)TEXTURE));
        this.model.render(poseStack, vertexConsumer, n);
        poseStack.popPose();
        // РРљ-РјР°СЏС‡РѕРє: РєСЂР°СЃРЅРѕРµ СЃРІРµС‡РµРЅРёРµ РЅР° С…РІРѕСЃС‚Рµ СЂР°РєРµС‚С‹.
        PturGlowRenderer.renderTailGlow(poseStack, multiBufferSource, this.entityRenderDispatcher.cameraOrientation(), malytkaEntity, f2, 1.95, 0.27);
        super.render(malytkaEntity, f, f2, poseStack, multiBufferSource, n);
    }

    public ResourceLocation getTextureLocation(MalytkaEntity malytkaEntity) {
        return TEXTURE;
    }
}

