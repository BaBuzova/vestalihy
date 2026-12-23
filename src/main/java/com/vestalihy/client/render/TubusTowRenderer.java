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
import com.vestalihy.entity.TubusTowEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;

public class TubusTowRenderer
extends EntityRenderer<TubusTowEntity> {
    private static final ResourceLocation JSON_LOADED = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"models/block/tubus_tow.json");
    private static final ResourceLocation JSON_EMPTY = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"models/block/tubus_tow.json");
    private static final ResourceLocation TEXTURE_LOADED = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/entity/tubus_tow.png");
    private static final ResourceLocation TEXTURE_EMPTY = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"textures/entity/tubus_tow.png");
    private BbModelRenderer modelLoaded;
    private BbModelRenderer modelEmpty;

    public TubusTowRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.reloadModels(context.getResourceManager());
    }

    public void reloadModels(ResourceManager resourceManager) {
        this.modelLoaded = BbModelRenderer.load(resourceManager, JSON_LOADED);
        this.modelEmpty = BbModelRenderer.load(resourceManager, JSON_EMPTY);
    }

    public void render(TubusTowEntity tubusTowEntity, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
        BbModelRenderer bbModelRenderer = tubusTowEntity.isEmpty() ? this.modelEmpty : this.modelLoaded;
        ResourceLocation resourceLocation = tubusTowEntity.isEmpty() ? TEXTURE_EMPTY : TEXTURE_LOADED;
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-tubusTowEntity.getRenderYaw() + 180.0f));
        bbModelRenderer.applyCalibrationRotation(poseStack, tubusTowEntity);
        poseStack.translate(-0.5f, -0.006249994f, -0.4703125f);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)resourceLocation));
        bbModelRenderer.render(poseStack, vertexConsumer, n);
        poseStack.popPose();
        super.render(tubusTowEntity, f, f2, poseStack, multiBufferSource, n);
    }

    public ResourceLocation getTextureLocation(TubusTowEntity tubusTowEntity) {
        return tubusTowEntity.isEmpty() ? TEXTURE_EMPTY : TEXTURE_LOADED;
    }
}

