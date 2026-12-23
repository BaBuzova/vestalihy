/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.component.DataComponentType
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.component.CustomData
 *  net.minecraft.world.item.context.UseOnContext
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 */
package com.vestalihy.item;

import com.vestalihy.block.AimingBlock;
import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlock;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.block.OpticsModuleBlock;
import com.vestalihy.compat.CBCHelper;
import com.vestalihy.compat.SableHelper;
import com.vestalihy.entity.TubusEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;

public class OpticsConnectorItem
extends Item {
    public OpticsConnectorItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isCrouching()) {
            stack.remove(DataComponents.CUSTOM_DATA);
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§eПамять провода очищена!"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();

        if (player != null && player.isCrouching()) {
            stack.remove(DataComponents.CUSTOM_DATA);
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§eПамять провода очищена!"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        BlockEntity hitBe = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(level, pos) : level.getBlockEntity(pos);
        if (hitBe != null && hitBe.getClass().getName().contains("AmmoRackBlockEntity")) {
            java.util.UUID rackSubLevel = SableHelper.getSubLevelIdManagingPos(level, pos);
            CustomData.update((DataComponentType)DataComponents.CUSTOM_DATA, (ItemStack)stack, tag -> {
                tag.putInt("rack_x", pos.getX());
                tag.putInt("rack_y", pos.getY());
                tag.putInt("rack_z", pos.getZ());
                if (rackSubLevel != null) {
                    tag.putUUID("rack_sublevel", rackSubLevel);
                }
            });
            boolean appliedToScope = !level.isClientSide && OpticsConnectorItem.applyRememberedRack(level, stack, pos);
            System.out.println("[RACKWIRE] rack clicked pos=" + pos + " applied=" + appliedToScope);
            if (!level.isClientSide && context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.literal(appliedToScope
                        ? "§aПрицел подключён: [Ammo Rack]"
                        : "§aAmmo Rack привязан [" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (hitBe != null && CBCHelper.isAvailable() && CBCHelper.isCannonMount(hitBe)) {
            CustomData.update((DataComponentType)DataComponents.CUSTOM_DATA, (ItemStack)stack, tag -> {
                tag.putInt("mount_x", pos.getX());
                tag.putInt("mount_y", pos.getY());
                tag.putInt("mount_z", pos.getZ());
            });
            // Двустороннее подключение: если прицел уже был запомнен ранее — сразу цепляем лафет к нему.
            boolean appliedToScope = !level.isClientSide && OpticsConnectorItem.applyToRememberedScope(level, stack, null, pos);
            if (!level.isClientSide && context.getPlayer() != null) {
                // Тот же стиль, что и при подключении лафета к прицелу обычным порядком.
                String msg = appliedToScope
                    ? "§aПрицел подключён: [Маунт орудия]"
                    : "§aМаунт орудия привязан [" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]";
                context.getPlayer().displayClientMessage(Component.literal(msg), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (state.getBlock() instanceof OpticsModuleBlock) {
            CustomData.update((DataComponentType)DataComponents.CUSTOM_DATA, (ItemStack)stack, tag -> {
                tag.putInt("optics_x", pos.getX());
                tag.putInt("optics_y", pos.getY());
                tag.putInt("optics_z", pos.getZ());
            });
            // Двустороннее подключение: прицел мог быть кликнут ДО оптики — цепляем модуль к нему сейчас.
            boolean appliedToScope = !level.isClientSide && OpticsConnectorItem.applyToRememberedScope(level, stack, pos, null);
            if (!level.isClientSide && context.getPlayer() != null) {
                // Тот же стиль, что и при подключении модуля к прицелу обычным порядком.
                String msg = appliedToScope
                    ? "§aПрицел подключён: [Модуль оптики]"
                    : "§aМодуль оптики привязан [" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]";
                context.getPlayer().displayClientMessage(Component.literal(msg), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (state.getBlock() instanceof AimingBlock || state.getBlock() instanceof CommanderScopeBlock) {
            boolean isScope = state.getBlock() instanceof CommanderScopeBlock;
            CustomData customData = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
            boolean connectedOptics = false;
            boolean connectedMount = false;
            boolean connectedRack = false;
            BlockEntity targetBe = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(level, pos) : level.getBlockEntity(pos);
            if (customData != null) {
                CompoundTag tag = customData.copyTag();

                if (tag.contains("optics_x")) {
                    BlockPos modulePos = new BlockPos(tag.getInt("optics_x"), tag.getInt("optics_y"), tag.getInt("optics_z"));
                    BlockState moduleState = SableHelper.isAvailable() ? SableHelper.getBlockStateSafely(level, modulePos) : level.getBlockState(modulePos);
                    if (moduleState.getBlock() instanceof OpticsModuleBlock) {
                        if (targetBe instanceof AimingBlockEntity aimingBE) {
                            aimingBE.setOpticsModulePos(modulePos);
                            connectedOptics = true;
                        } else if (targetBe instanceof CommanderScopeBlockEntity scopeBE) {
                            scopeBE.setOpticsModulePos(modulePos);
                            connectedOptics = true;
                        }
                    }
                }
                if (tag.contains("mount_x")) {
                    BlockPos mountPos = new BlockPos(tag.getInt("mount_x"), tag.getInt("mount_y"), tag.getInt("mount_z"));
                    if (targetBe instanceof AimingBlockEntity aimingBE) {
                        aimingBE.setCannonMountPos(mountPos);
                        connectedMount = true;
                    } else if (targetBe instanceof CommanderScopeBlockEntity scopeBE) {
                        scopeBE.setCannonMountPos(mountPos);
                        connectedMount = true;
                    }
                }
                if (tag.contains("rack_x") && targetBe instanceof AimingBlockEntity aimingBE) {
                    BlockPos rackPos = new BlockPos(tag.getInt("rack_x"), tag.getInt("rack_y"), tag.getInt("rack_z"));
                    java.util.UUID rackSubLevel = tag.hasUUID("rack_sublevel") ? tag.getUUID("rack_sublevel") : null;
                    aimingBE.setAmmoRackPos(rackPos, rackSubLevel);
                    connectedRack = true;
                }
            }

            CustomData.update((DataComponentType)DataComponents.CUSTOM_DATA, (ItemStack)stack, itemTag -> {
                itemTag.putInt("commander_scope_x", pos.getX());
                itemTag.putInt("commander_scope_y", pos.getY());
                itemTag.putInt("commander_scope_z", pos.getZ());
            });

            // Двустороннее подключение ТПК: пусковая могла быть кликнута ДО прицела — привязываем её сейчас.
            boolean connectedLauncher = !level.isClientSide && OpticsConnectorItem.bindRememberedLauncher(level, stack, pos);
            System.out.println("[RACKWIRE] scope clicked pos=" + pos
                    + " tagHasRack=" + (customData != null && customData.copyTag().contains("rack_x"))
                    + " connectedRack=" + connectedRack + " be=" + (targetBe == null ? "null" : targetBe.getClass().getName()));

            if (!level.isClientSide && context.getPlayer() != null) {
                String name = isScope ? "Командирский прицел" : "Прицел";
                StringBuilder sb = new StringBuilder("§a" + name + " подключён: ");
                if (connectedMount) sb.append("[Маунт орудия] ");
                if (connectedOptics) sb.append("[Модуль оптики] ");
                if (connectedLauncher) sb.append("[ТПК] ");
                if (connectedRack) sb.append("[Ammo Rack] ");
                if (!connectedMount && !connectedOptics && !connectedLauncher && !connectedRack) sb.append("[" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]");
                context.getPlayer().displayClientMessage(Component.literal(sb.toString()), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    /** Подключает Ammo Rack к прицелу, который был запомнен проводом раньше. */
    private static boolean applyRememberedRack(Level level, ItemStack stack, BlockPos rackPos) {
        CustomData customData = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) return false;
        CompoundTag tag = customData.copyTag();
        if (!tag.contains("commander_scope_x")) return false;
        BlockPos scopePos = new BlockPos(tag.getInt("commander_scope_x"), tag.getInt("commander_scope_y"), tag.getInt("commander_scope_z"));
        BlockState scopeState = SableHelper.isAvailable() ? SableHelper.getBlockStateSafely(level, scopePos) : level.getBlockState(scopePos);
        if (!(scopeState.getBlock() instanceof AimingBlock)) return false;
        BlockEntity scopeBe = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(level, scopePos) : level.getBlockEntity(scopePos);
        if (!(scopeBe instanceof AimingBlockEntity aimingBE)) return false;
        java.util.UUID subLevelId = tag.hasUUID("rack_sublevel") ? tag.getUUID("rack_sublevel") : null;
        aimingBE.setAmmoRackPos(rackPos, subLevelId);
        return true;
    }

    /**
     * Двустороннее подключение: применяет оптику/лафет к прицелу, который был
     * запомнен коннектором РАНЕЕ (клик по прицелу до клика по оптике/лафету).
     * opticsPos/mountPos — что подключаем; null = не трогаем.
     */
    private static boolean applyToRememberedScope(Level level, ItemStack stack, BlockPos opticsPos, BlockPos mountPos) {
        if (opticsPos == null && mountPos == null) {
            return false;
        }
        CustomData customData = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return false;
        }
        CompoundTag tag = customData.copyTag();
        if (!tag.contains("commander_scope_x")) {
            return false;
        }
        BlockPos scopePos = new BlockPos(tag.getInt("commander_scope_x"), tag.getInt("commander_scope_y"), tag.getInt("commander_scope_z"));
        BlockState scopeState = SableHelper.isAvailable() ? SableHelper.getBlockStateSafely(level, scopePos) : level.getBlockState(scopePos);
        if (!(scopeState.getBlock() instanceof AimingBlock) && !(scopeState.getBlock() instanceof CommanderScopeBlock)) {
            return false;
        }
        BlockEntity scopeBe = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(level, scopePos) : level.getBlockEntity(scopePos);
        boolean applied = false;
        if (opticsPos != null) {
            if (scopeBe instanceof AimingBlockEntity aimingBE) {
                aimingBE.setOpticsModulePos(opticsPos);
                applied = true;
            } else if (scopeBe instanceof CommanderScopeBlockEntity scopeBE) {
                scopeBE.setOpticsModulePos(opticsPos);
                applied = true;
            }
        }
        if (mountPos != null) {
            if (scopeBe instanceof AimingBlockEntity aimingBE) {
                aimingBE.setCannonMountPos(mountPos);
                applied = true;
            } else if (scopeBe instanceof CommanderScopeBlockEntity scopeBE) {
                scopeBE.setCannonMountPos(mountPos);
                applied = true;
            }
        }
        return applied;
    }

    /** Запомнить пусковую в проводе: храним ВСЕ подключённые ТПК, а не только последний. */
    public static void rememberLauncher(ItemStack stack, UUID launcherId) {
        CompoundTag tag = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
        ListTag ids = tag.contains("tubus_uuids", 9) ? tag.getList("tubus_uuids", 10) : new ListTag();
        for (Tag t : ids) {
            if (t instanceof CompoundTag idTag && idTag.hasUUID("id") && idTag.getUUID("id").equals(launcherId)) {
                return;
            }
        }
        CompoundTag idTag = new CompoundTag();
        idTag.putUUID("id", launcherId);
        ids.add(idTag);
        tag.put("tubus_uuids", ids);
        tag.putUUID("tubus_uuid", launcherId); // обратная совместимость
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /**
     * Двусторонняя привязка ТПК: если коннектор запомнил пусковые (клик по ним был
     * ДО клика по прицелу) — привязываем ВСЕ живые ТПК к этому прицелу.
     */
    private static boolean bindRememberedLauncher(Level level, ItemStack stack, BlockPos scopePos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        CustomData customData = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return false;
        }
        CompoundTag tag = customData.copyTag();
        List<UUID> ids = new ArrayList<>();
        if (tag.contains("tubus_uuids", 9)) {
            for (Tag t : tag.getList("tubus_uuids", 10)) {
                if (t instanceof CompoundTag idTag && idTag.hasUUID("id")) {
                    ids.add(idTag.getUUID("id"));
                }
            }
        }
        if (tag.hasUUID("tubus_uuid") && !ids.contains(tag.getUUID("tubus_uuid"))) {
            ids.add(tag.getUUID("tubus_uuid"));
        }
        boolean bound = false;
        for (UUID id : ids) {
            Entity entity = serverLevel.getEntity(id);
            if (entity instanceof TubusEntity tubus && tubus.isAlive()) {
                tubus.setCommanderScopePos(scopePos);
                bound = true;
            }
        }
        return bound;
    }
}

