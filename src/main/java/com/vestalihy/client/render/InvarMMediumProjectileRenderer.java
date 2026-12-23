package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vestalihy.entity.InvarMMediumProjectile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Р РµРЅРґРµСЂ 9Рњ119Рњ1 РґР»СЏ Medium Cannon: MW-СЂРµРЅРґРµСЂ РїСЂРµРґРјРµС‚Р°-СЃРЅР°СЂСЏРґР° + СЃРїРёРЅ
 * РІРѕРєСЂСѓРі РїСЂРѕРґРѕР»СЊРЅРѕР№ РѕСЃРё.
 */
public class InvarMMediumProjectileRenderer extends riftyboi.cbcmodernwarfare.munitions.medium_cannon.MediumcannonProjectileRenderer<InvarMMediumProjectile> {

    public InvarMMediumProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(InvarMMediumProjectile entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        Vec3 vel = entity.getOrientation();
        if (vel.lengthSqr() < 1.0E-4) {
            vel = new Vec3(0, -1, 0);
        }
        org.joml.Vector3f dir = new org.joml.Vector3f((float) vel.x, (float) vel.y, (float) vel.z).normalize();
        // Закрутка вокруг продольной оси — та же формула, что у ПТУР «Атака» (PturRenderer).
        float roll = ((float) entity.tickCount + partialTicks) * 40.0f;

        poseStack.pushPose();
        // 1) РџРѕРґСЉС‘Рј РІ С†РµРЅС‚СЂ С…РёС‚Р±РѕРєСЃР° (0.3) вЂ” С‚РѕС‡РєР° РІСЂР°С‰РµРЅРёСЏ.
        poseStack.translate(0.0, 0.15, 0.0);
        // 2) РџРѕРІРѕСЂРѕС‚: РјРѕРґРµР»СЊ СЃРЅР°СЂСЏРґР° РІС‹С‚СЏРЅСѓС‚Р° РїРѕ Y (item-РјРѕРґРµР»СЊ) вЂ” СЂР°Р·РІРѕСЂР°С‡РёРІР°РµРј Y РІ РЅР°РїСЂР°РІР»РµРЅРёРµ
        //    РїРѕР»С‘С‚Р° (rotationTo), Р·Р°С‚РµРј РєСЂРµРЅ РІРѕРєСЂСѓРі РЎРћР‘РЎРўР’Р•РќРќРћР™ РїСЂРѕРґРѕР»СЊРЅРѕР№ РѕСЃРё (Р»РѕРєР°Р»СЊРЅР°СЏ Y).
        Quaternionf q = new Quaternionf().rotationTo(new org.joml.Vector3f(0.0f, 1.0f, 0.0f), dir);
        q.rotateAxis(roll * ((float) Math.PI / 180.0f), 0.0f, 1.0f, 0.0f);
        poseStack.mulPose(q);
        // 3) Р’РђР–РќРћ: renderStatic РЎРђРњ С†РµРЅС‚СЂРёСЂСѓРµС‚ item-РјРѕРґРµР»СЊ РІРЅСѓС‚СЂРµРЅРЅРёРј translate(-0.5,-0.5,-0.5).
        //    Р”РѕРїРѕР»РЅРёС‚РµР»СЊРЅС‹Р№ СЃРґРІРёРі Р·РґРµСЃСЊ РґР°РІР°Р» Р”Р’РћР™РќРћР• С†РµРЅС‚СЂРёСЂРѕРІР°РЅРёРµ: РјРѕРґРµР»СЊ СѓС…РѕРґРёР»Р° РЅР°
        //    (-0.5,-0.5,-0.5) РѕС‚ РѕСЃРё, Рё РєСЂРµРЅ РІСЂР°С‰Р°Р» РµС‘ РїРѕ РѕСЂР±РёС‚Рµ РІРѕРєСЂСѓРі РїСѓСЃС‚РѕРіРѕ С†РµРЅС‚СЂР°.
        Minecraft.getInstance().getItemRenderer().renderStatic(
                entity.getItem(), ItemDisplayContext.NONE,
                entity.isTracer() ? 0xF000F0 : packedLight, 0,
                poseStack, buffers, entity.level(), 0);
        poseStack.popPose();
        // РРљ-РјР°СЏС‡РѕРє: РєСЂР°СЃРЅРѕРµ СЃРІРµС‡РµРЅРёРµ РЅР° С…РІРѕСЃС‚Рµ СЃРЅР°СЂСЏРґР°.
        PturGlowRenderer.renderTailGlow(poseStack, buffers, this.entityRenderDispatcher.cameraOrientation(), entity, partialTicks, 1.6, 0.27);
        // Р’РђР–РќРћ: super.render (MediumcannonProjectileRenderer) РќР• РІС‹Р·С‹РІР°РµРј вЂ”
        // РѕРЅ СЂРёСЃСѓРµС‚ С‚Сѓ Р¶Рµ РјРѕРґРµР»СЊ РµС‰С‘ СЂР°Р· Р±РµР· РІСЂР°С‰РµРЅРёСЏ (СЃС‚Р°С‚РёС‡РЅР°СЏ РјРѕРґРµР»СЊ РІ С†РµРЅС‚СЂРµ).
    }
}
