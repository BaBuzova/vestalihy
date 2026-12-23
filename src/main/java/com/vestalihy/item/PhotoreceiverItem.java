package com.vestalihy.item;

import com.vestalihy.block.AimingBlock;
import com.vestalihy.block.CommanderScopeBlock;
import com.vestalihy.block.OpticsModuleBlock;
import com.vestalihy.compat.SableHelper;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;

/**
 * Фотоприёмник 9М119М1 «Инвар-М».
 *
 * Функция №1 — привязка к прицелу: ПКМ по прицельному блоку / оптическому модулю /
 * командирскому прицелу сохраняет ссылку на конкретный прицел в NBT предмета.
 * Функция №2 — контактный взрыватель: как фьюз снаряда детонирует при контакте
 * с целью (устанавливается на блок-снаряд как обычный детонатор CBC).
 */
public class PhotoreceiverItem extends FuzeItem {

    public PhotoreceiverItem(Item.Properties properties) {
        super(properties);
    }

    /** Позиция привязанного прицела из NBT предмета (или null, если не привязан). */
    @Nullable
    public static BlockPos getScopePos(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        if (!tag.contains("scope_pos")) {
            return null;
        }
        return BlockPos.of(tag.getLong("scope_pos"));
    }

    public static void setScopePos(ItemStack stack, @Nullable BlockPos pos) {
        if (pos == null) {
            stack.remove(DataComponents.CUSTOM_DATA);
            return;
        }
        CompoundTag tag = new CompoundTag();
        tag.putLong("scope_pos", pos.asLong());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    private static boolean isScopeBlock(BlockState state) {
        return state.getBlock() instanceof AimingBlock
                || state.getBlock() instanceof OpticsModuleBlock
                || state.getBlock() instanceof CommanderScopeBlock;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (player == null || !isScopeBlock(state)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            setScopePos(context.getItemInHand(), pos.immutable());
            player.displayClientMessage(Component.literal("§aФотоприёмник привязан к прицелу [" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    // ---- Контактный взрыватель: детонация при любом контакте снаряда ----

    @Override
    public boolean onProjectileImpact(ItemStack stack, AbstractCannonProjectile projectile, net.minecraft.world.phys.HitResult hitResult, AbstractCannonProjectile.ImpactResult impactResult, boolean baseFuze) {
        if (baseFuze || impactResult.shouldRemove()) {
            return false;
        }
        return true;
    }

    @Override
    public boolean onBlockImpact(ItemStack stack, Level level, BlockPos pos, BlockState state, net.minecraft.world.phys.HitResult hitResult, AbstractCannonProjectile.ImpactResult impactResult, net.minecraft.world.phys.Vec3 impactPos) {
        return impactResult.shouldRemove() ? false : true;
    }

    @Override
    public void addExtraInfo(List<Component> tooltip, boolean isSneaking, ItemStack stack) {
        BlockPos scope = getScopePos(stack);
        if (scope != null) {
            tooltip.add(Component.literal("Прицел: [" + scope.getX() + ", " + scope.getY() + ", " + scope.getZ() + "]").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.literal("Прицел не привязан").withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, ctx, tooltip, flag);
        BlockPos scope = getScopePos(stack);
        if (scope != null) {
            tooltip.add(Component.literal("Привязан к прицелу [" + scope.getX() + ", " + scope.getY() + ", " + scope.getZ() + "]").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.literal("ПКМ по прицелу для привязки").withStyle(ChatFormatting.GRAY));
        }
    }
}
