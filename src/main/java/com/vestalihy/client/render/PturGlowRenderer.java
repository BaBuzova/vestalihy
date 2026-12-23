package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Реактивные сопла и ИК-маячок ПТУРов:
 *  - ИК-маячок: аддитивный биллборд внутри корпуса (красное / в тепловизоре белое),
 *    bloom — через Veil, свет на окружение НЕ даёт;
 *  - боковые сопла: два реактивных факела-конуса под ~30° от оси ракеты, по бокам
 *    хитбокса — рисуются шейдерным проходом CTAW (WorldExplosionPass + world_explosion.fsh)
 *    и дают свет на окружение (ExplosionLighting + VeilLightBuffers).
 */
public final class PturGlowRenderer extends RenderStateShard {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("vestalihy", "textures/entity/ptur_glow.png");
    private static final ResourceLocation TEXTURE_THERMAL = ResourceLocation.fromNamespaceAndPath("vestalihy", "textures/entity/ptur_glow_thermal.png");

    private static RenderType glowType(String id, ResourceLocation texture) {
        return RenderType.create(
                "vestalihy_ptur_glow_" + id,
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                        .setTextureState(new TextureStateShard(texture, false, false))
                        .setTransparencyState(ADDITIVE_TRANSPARENCY)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .createCompositeState(false));
    }

    private static final RenderType BEACON_TYPE = glowType("beacon", TEXTURE);
    private static final RenderType BEACON_TYPE_THERMAL = glowType("beacon_thermal", TEXTURE_THERMAL);

    private PturGlowRenderer() {
        super("vestalihy_ptur_glow_host", () -> {}, () -> {});
    }

    public static void renderTailGlow(PoseStack poseStack, MultiBufferSource buffers, Quaternionf cameraOrientation,
                                      Entity entity, float partialTicks, double backOffset, double size) {
        // ИК-маячок — аддитивный биллборд внутри корпуса (центр - look*backOffset):
        // яркие эмиссивные пиксели подхватываются bloom-пайплайном Veil.
        // Свет на окружение не даёт; реактивные струи рисует WorldExplosionPass.
        Vec3 look = entity.getLookAngle();
        if (look.lengthSqr() < 1.0E-6) {
            return;
        }
        boolean thermal = com.vestalihy.client.AimingHandler.isThermalVisionActive();
        RenderType beaconType = thermal ? BEACON_TYPE_THERMAL : BEACON_TYPE;
        float pulse = 0.78f + 0.22f * Mth.sin((entity.tickCount + partialTicks) * 0.4f);
        drawBillboard(poseStack, buffers, beaconType, cameraOrientation,
                new Vec3(-look.x * backOffset, -look.y * backOffset, -look.z * backOffset), size, pulse);
    }

    /** Один аддитивный биллборд в локальной точке сущности. */
    private static void drawBillboard(PoseStack poseStack, MultiBufferSource buffers, RenderType type,
                                      Quaternionf cameraOrientation, Vec3 localPos, double size, float alpha) {
        poseStack.pushPose();
        poseStack.translate(localPos.x, localPos.y, localPos.z);
        poseStack.mulPose(cameraOrientation);
        float s = (float) size;
        float a = Mth.clamp(alpha, 0.0f, 1.0f);
        VertexConsumer vc = buffers.getBuffer(type);
        Matrix4f mat = poseStack.last().pose();
        vc.addVertex(mat, -s, -s, 0.0f).setColor(1.0f, 1.0f, 1.0f, a).setUv(0.0f, 1.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 0.0f, 1.0f);
        vc.addVertex(mat, s, -s, 0.0f).setColor(1.0f, 1.0f, 1.0f, a).setUv(1.0f, 1.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 0.0f, 1.0f);
        vc.addVertex(mat, s, s, 0.0f).setColor(1.0f, 1.0f, 1.0f, a).setUv(1.0f, 0.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 0.0f, 1.0f);
        vc.addVertex(mat, -s, s, 0.0f).setColor(1.0f, 1.0f, 1.0f, a).setUv(0.0f, 0.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 0.0f, 1.0f);
        poseStack.popPose();
    }
}
