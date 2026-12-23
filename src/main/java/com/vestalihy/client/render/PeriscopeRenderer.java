/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.core.Direction
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraft.world.entity.Entity
 */
package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.vestalihy.client.AimingHandler;
import com.vestalihy.client.render.BbModelRenderer;
import com.vestalihy.entity.PeriscopeEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;

public class PeriscopeRenderer
extends EntityRenderer<PeriscopeEntity> {
    private static final ResourceLocation JSON_ARC = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"models/block/periscope_arc.json");
    private static final ResourceLocation JSON_SOLO = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"models/block/periscope_solo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/entity/periscope_arc.png");
    private BbModelRenderer modelArc;
    private BbModelRenderer modelSolo;

    public PeriscopeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.reloadModels(context.getResourceManager());
    }

    public void reloadModels(ResourceManager resourceManager) {
        this.modelArc = BbModelRenderer.load(resourceManager, JSON_ARC);
        this.modelSolo = BbModelRenderer.load(resourceManager, JSON_SOLO);
    }

    public void render(PeriscopeEntity periscopeEntity, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
        if (AimingHandler.isAiming() && AimingHandler.getActivePeriscope() == periscopeEntity && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            return;
        }
        BbModelRenderer bbModelRenderer = periscopeEntity.isArc() ? this.modelArc : this.modelSolo;
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-periscopeEntity.getRenderYaw() + 180.0f));
        bbModelRenderer.applyCalibrationRotation(poseStack, periscopeEntity);
        poseStack.translate(-0.5f, 0.484375f, -0.5f);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)TEXTURE));
        bbModelRenderer.render(poseStack, vertexConsumer, n);
        poseStack.popPose();
        super.render(periscopeEntity, f, f2, poseStack, multiBufferSource, n);
    }

    public ResourceLocation getTextureLocation(PeriscopeEntity periscopeEntity) {
        return TEXTURE;
    }
}

