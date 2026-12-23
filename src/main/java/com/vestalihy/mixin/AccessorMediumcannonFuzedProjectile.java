package com.vestalihy.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.MediumcannonFuzedProjectile;

/** Доступ к приватному фьюзу MW-снаряда (Фотоприёмник с привязкой к прицелу). */
@Mixin(value = MediumcannonFuzedProjectile.class, remap = false)
public interface AccessorMediumcannonFuzedProjectile {

    @Accessor(value = "fuze", remap = false)
    ItemStack vestalihy$getFuze();
}
