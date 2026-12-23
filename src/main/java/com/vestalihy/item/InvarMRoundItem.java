package com.vestalihy.item;

import com.vestalihy.entity.InvarMMediumProjectile;
import com.vestalihy.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import riftyboi.cbcmodernwarfare.index.CBCModernWarfareMunitionPropertiesHandlers;
import riftyboi.cbcmodernwarfare.munitions.ItemStackDataUtil;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.AbstractMediumcannonProjectile;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.FuzedMediumItemMunition;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.MediumcannonRoundItem;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.config.MediumcannonProjectilePropertiesComponent;
import riftyboi.cbcmodernwarfare.munitions.medium_cannon.heap.HEAPMediumcannonProjectileProperties;

/**
 * Снаряд 9М119М1 «Инвар-М» для заряжания Medium Cannon (CBC MW).
 * Детонатор (Фотоприёмник с привязкой к прицелу) уже зашит в предмет
 * крафтом —_fuze в CBCDataComponents.FUZE, при выстреле переносится в энтити.
 */
public class InvarMRoundItem extends MediumcannonRoundItem implements FuzedMediumItemMunition {

    public InvarMRoundItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public AbstractMediumcannonProjectile getMediumcannonProjectile(ItemStack stack, Level level) {
        InvarMMediumProjectile projectile = (InvarMMediumProjectile) ModEntities.INVAR_M_MEDIUM_PROJECTILE.get().create(level);
        ItemStack fuze = ItemStackDataUtil.getFuze(stack);
        if (!fuze.isEmpty()) {
            projectile.setFuze(fuze);
        }
        return projectile;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        ItemStack fuze = ItemStackDataUtil.getFuze(stack);
        if (!fuze.isEmpty()) {
            tooltip.add(Component.literal("Детонатор: ").append(fuze.getDisplayName().copy()).withStyle(ChatFormatting.YELLOW));
            if (fuze.getItem() instanceof PhotoreceiverItem photoreceiver) {
                List<Component> subTooltip = new ArrayList<>();
                photoreceiver.appendHoverText(fuze, context, subTooltip, flag);
                subTooltip.replaceAll(c -> Component.literal("  ").append(c).withStyle(ChatFormatting.GRAY));
                tooltip.addAll(subTooltip);
            }
        }
    }

    @Nonnull
    @Override
    public MediumcannonProjectilePropertiesComponent getMediumcannonProperties(ItemStack itemStack) {
        return ((HEAPMediumcannonProjectileProperties) CBCModernWarfareMunitionPropertiesHandlers.HEAP_MEDIUMCANNON.getPropertiesOf(this.getEntityType(itemStack))).mediumcannonProperties();
    }

    @Override
    public EntityType<?> getEntityType(ItemStack stack) {
        return ModEntities.INVAR_M_MEDIUM_PROJECTILE.get();
    }

    @Override
    public ItemStack getCartridgeType() {
        return new ItemStack(com.vestalihy.registry.ModItems.INVAR_M_MEDIUM_CARTRIDGE.get());
    }
}
