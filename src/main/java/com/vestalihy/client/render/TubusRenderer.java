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
 *  net.minecraft.core.Direction
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraft.world.entity.Entity
 */
package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.vestalihy.client.render.BbModelRenderer;
import com.vestalihy.entity.TubusEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;

public class TubusRenderer
extends EntityRenderer<TubusEntity> {
    private static final ResourceLocation JSON_LOADED = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"models/block/tubus.json");
    private static final ResourceLocation JSON_EMPTY = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"models/block/tubus.json");
    private static final ResourceLocation TEXTURE_LOADED = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/entity/tubus.png");
    private static final ResourceLocation TEXTURE_EMPTY = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/entity/tubus_empty.png");
    private BbModelRenderer modelLoaded;
    private BbModelRenderer modelEmpty;

    public TubusRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.reloadModels(context.getResourceManager());
    }

    public void reloadModels(ResourceManager resourceManager) {
        this.modelLoaded = BbModelRenderer.load(resourceManager, JSON_LOADED);
        this.modelEmpty = BbModelRenderer.load(resourceManager, JSON_EMPTY);
    }

    public void render(TubusEntity tubusEntity, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
        BbModelRenderer bbModelRenderer = tubusEntity.isEmpty() ? this.modelEmpty : this.modelLoaded;
        ResourceLocation resourceLocation = tubusEntity.isEmpty() ? TEXTURE_EMPTY : TEXTURE_LOADED;
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-tubusEntity.getRenderYaw() + 180.0f));
        bbModelRenderer.applyCalibrationRotation(poseStack, tubusEntity);
        poseStack.translate(-0.5f, -0.006249994f, -0.4703125f);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)resourceLocation));
        bbModelRenderer.render(poseStack, vertexConsumer, n);
        poseStack.popPose();
        super.render(tubusEntity, f, f2, poseStack, multiBufferSource, n);
    }

    public ResourceLocation getTextureLocation(TubusEntity tubusEntity) {
        return tubusEntity.isEmpty() ? TEXTURE_EMPTY : TEXTURE_LOADED;
    }
}

