package com.vestalihy.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBigCannonProjectile;

/**
 * Доступ к приватному фьюзу CBC-снаряда: из Фотоприёмника-фьюза читается
 * привязка к прицелу (для наведения 9М119М1).
 */
@Mixin(value = FuzedBigCannonProjectile.class, remap = false)
public interface AccessorFuzedBigCannonProjectile {

    @Accessor(value = "fuze", remap = false)
    ItemStack vestalihy$getFuze();
}
