package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.vestalihy.entity.VerbaRocketEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Рендер ракеты 9М340 (GeckoLib).
 * GeckoLib для не-LivingEntity не применяет yaw/pitch (lerpBodyRot всегда 0),
 * поэтому повороты ракеты по вектору движения применяем сами — как в PturRenderer.
 */
public class VerbaRocketRenderer extends GeoEntityRenderer<VerbaRocketEntity> {
    public VerbaRocketRenderer(EntityRendererProvider.Context context) {
        super(context, VerbaModels.VERBA_ROCKET);
    }

    @Override
    protected void applyRotations(VerbaRocketEntity entity, PoseStack poseStack,
                                  float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
    }

    @Override
    public void render(VerbaRocketEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }
}
