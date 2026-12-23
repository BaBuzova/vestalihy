package com.vestalihy.mixin;

import com.vestalihy.entity.MalytkaEntity;
import com.vestalihy.entity.PturEntity;
import com.vestalihy.entity.PturJetEntity;
import com.vestalihy.entity.TowEntity;
import dev.ryanhcode.sable.api.entity.EntitySubLevelUtil;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Вариант A (фикс увода кумулятивной струи на 90 градусов у Sable-кораблей).
 *
 * Sable в SubLevelEntityCollision.collide() "кикает" entity, застрявшую в сублевеле:
 * EntitySubLevelUtil.kickEntity() пересчитывает мировые позицию и скорость через pose
 * корабля (transformPosition/transformNormal). Это корректно для entity, живущих в
 * локальном фрейме корабля, но наши снаряды (струя ПТУР и сами ракеты) всегда живут
 * в МИРОВЫХ координатах — повторный поворот уводил струю и ракеты на угол корпуса
 * (на развёрнутом на ~90 градусов корабле струя уходила вбок на 90 градусов).
 *
 * Фикс: запрещаем кикать наши снаряды. Они остаются в мировом фрейме и пробивают
 * любое число Sable по вектору движения штатным мировым clip'ом; ERA/Kontakt-1 и
 * лимит пробития (4 блока + discard) работают как раньше.
 */
@Mixin(value = EntitySubLevelUtil.class, remap = false)
public abstract class MixinSableEntitySubLevelUtil {

    @Inject(method = "kickEntity", at = @At("HEAD"), cancellable = true)
    private static void vestalihy$noKickForVestalihyProjectiles(SubLevel subLevel, Entity entity, CallbackInfo ci) {
        if (entity instanceof PturJetEntity || entity instanceof PturEntity
                || entity instanceof TowEntity || entity instanceof MalytkaEntity) {
            ci.cancel();
        }
    }
}
