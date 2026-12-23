package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vestalihy.entity.InvarMProjectile;
import com.vestalihy.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Р РµРЅРґРµСЂ СЃС‚РІРѕР»СЊРЅРѕРіРѕ 9Рњ119Рњ1: CBC-РјРѕРґРµР»СЊ Р±Р»РѕРє-СЃРЅР°СЂСЏРґР° + РІСЂР°С‰РµРЅРёРµ РІРѕРєСЂСѓРі
 * РїСЂРѕРґРѕР»СЊРЅРѕР№ РѕСЃРё (СЃРїРёРЅ), С…Р°СЂР°РєС‚РµСЂРЅРѕРµ РґР»СЏ 9Рњ119 (РІС‹С…Р»РѕРї РёР· СЃС‚РІРѕР»Р° С‚Р°РЅРєР°).
 */
public class InvarMProjectileRenderer extends EntityRenderer<InvarMProjectile> {

    public InvarMProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(InvarMProjectile entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        Vec3 vel = entity.getDeltaMovement();
        if (vel.lengthSqr() < 1.0E-6) {
            vel = new Vec3(0, 0, 1);
        }
        Vec3 n = vel.normalize();
        // Закрутка вокруг продольной оси — та же формула, что у ПТУР «Атака» (PturRenderer).
        float roll = ((float) entity.tickCount + partialTicks) * 40.0f;

        BlockState state = ModBlocks.INVAR_M_SHELL.get().defaultBlockState().setValue(DirectionalBlockHelper.FACING, Direction.NORTH);
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();

        poseStack.pushPose();
        // 1) Подъём в центр хитбокса (0.3) — точка вращения.
        poseStack.translate(0.0, 0.15, 0.0);
        // 2) Блокstate (facing=north, x:90) запекает модель ЛЁЖА: продольная ось — Z,
        //    нос модели (+Y) оказывается на -Z. Разворачиваем запечённый -Z в направление
        //    полёта (rotationTo), затем крен вокруг продольной оси (локальная Z).
        Quaternionf q = new Quaternionf().rotationTo(new org.joml.Vector3f(0.0f, 0.0f, -1.0f),
                new org.joml.Vector3f((float) n.x, (float) n.y, (float) n.z));
        q.rotateAxis(roll * ((float) Math.PI / 180.0f), 0.0f, 0.0f, -1.0f);
        poseStack.mulPose(q);
        // 3) Центрирование блочной модели 0..1 вокруг точки вращения (renderSingleBlock
        //    внутреннего сдвига не делает, в отличие от renderStatic).
        poseStack.translate(-0.5, -0.5, -0.5);
        dispatcher.renderSingleBlock(state, poseStack, buffers, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        // ИК-маячок: красное свечение на хвосте снаряда.
        PturGlowRenderer.renderTailGlow(poseStack, buffers, this.entityRenderDispatcher.cameraOrientation(), entity, partialTicks, 1.6, 0.27);
        super.render(entity, entityYaw, partialTicks, poseStack, buffers, packedLight);
    }

    @Override
    public net.minecraft.resources.ResourceLocation getTextureLocation(InvarMProjectile entity) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("vestalihy", "textures/block/atgm_projectile.png");
    }

    /** РҐРµР»РїРµСЂ, С‡С‚РѕР±С‹ РЅРµ С‚СЏРЅСѓС‚СЊ BlockStateProperties РІ С€Р°РїРєСѓ РєР»Р°СЃСЃР°. */
    private static final class DirectionalBlockHelper {
        static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING =
                net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
    }
}
