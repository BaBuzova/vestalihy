/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.entity.BlockEntityType$Builder
 *  net.neoforged.neoforge.registries.DeferredHolder
 *  net.neoforged.neoforge.registries.DeferredRegister
 */
package com.vestalihy.registry;

import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.block.OpticsModuleBlockEntity;
import com.vestalihy.registry.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create((ResourceKey)Registries.BLOCK_ENTITY_TYPE, (String)"vestalihy");
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AimingBlockEntity>> AIMING_BLOCK_ENTITY = BLOCK_ENTITIES.register("aiming_block", () -> BlockEntityType.Builder.of(AimingBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.AIMING_BLOCK_USSR.get(), (Block)ModBlocks.AIMING_BLOCK_CHINA.get(), (Block)ModBlocks.AIMING_BLOCK_NATO.get(), (Block)ModBlocks.AIMING_BLOCK_GERMANY.get(), (Block)ModBlocks.AIMING_BLOCK_BTR.get()}).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OpticsModuleBlockEntity>> OPTICS_MODULE_BLOCK_ENTITY = BLOCK_ENTITIES.register("optics_module", () -> BlockEntityType.Builder.of(OpticsModuleBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.OPTICS_MODULE.get()}).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CommanderScopeBlockEntity>> COMMANDER_SCOPE_BLOCK_ENTITY = BLOCK_ENTITIES.register("commander_scope", () -> BlockEntityType.Builder.of(CommanderScopeBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.COMMANDER_SCOPE.get()}).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.vestalihy.block.InvarMShellBlockEntity>> INVAR_M_SHELL_ENTITY = BLOCK_ENTITIES.register("invar_m_shell", () -> BlockEntityType.Builder.of(com.vestalihy.block.InvarMShellBlockEntity::new, (Block[])new Block[]{(Block)ModBlocks.INVAR_M_SHELL.get()}).build(null));
}

