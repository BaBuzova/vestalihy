package com.vestalihy.item;

import riftyboi.cbcmodernwarfare.munitions.medium_cannon.MediumcannonAmmoType;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.MediumcannonCartridgeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Гильза Medium Cannon с 9М119М1 (CBC MW).
 * Снаряд (InvarMRoundItem) лежит в PROJECTILE-компоненте.
 * Детонатор (Фотоприёмник с привязкой к прицелу) ставится КРАФТОМ:
 * картридж + привязанный Фотоприёмник -> картридж с детонатором.
 */
public class InvarMMediumCartridgeItem extends MediumcannonCartridgeItem {

    public InvarMMediumCartridgeItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack getSpentItem(ItemStack stack) {
        // Пустая гильза CBC MW по registry id (без Registrate-классов в compileOnly).
        ItemStack spent = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("cbcmodernwarfare", "empty_mediumcannon_cartridge")));
        return spent.isEmpty() ? ItemStack.EMPTY : spent;
    }

    @Override
    public MediumcannonAmmoType getType() {
        return MediumcannonAmmoType.MEDIUMCANNON;
    }
}
