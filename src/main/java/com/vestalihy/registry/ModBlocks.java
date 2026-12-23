/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.material.MapColor
 *  net.neoforged.neoforge.registries.DeferredBlock
 *  net.neoforged.neoforge.registries.DeferredRegister
 *  net.neoforged.neoforge.registries.DeferredRegister$Blocks
 */
package com.vestalihy.registry;

import com.vestalihy.block.AimingBlock;
import com.vestalihy.block.CommanderScopeBlock;
import com.vestalihy.block.OpticsModuleBlock;
import com.vestalihy.block.ScopeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks((String)"vestalihy");
    public static final DeferredBlock<Block> AIMING_BLOCK_USSR = BLOCKS.register("aiming_block_ussr", () -> new AimingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops(), ScopeType.USSR));
    public static final DeferredBlock<Block> AIMING_BLOCK_CHINA = BLOCKS.register("aiming_block_china", () -> new AimingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops(), ScopeType.CHINA));
    public static final DeferredBlock<Block> AIMING_BLOCK_NATO = BLOCKS.register("aiming_block_nato", () -> new AimingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops(), ScopeType.NATO));
    public static final DeferredBlock<Block> AIMING_BLOCK_GERMANY = BLOCKS.register("aiming_block_germany", () -> new AimingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops(), ScopeType.GERMANY));
    public static final DeferredBlock<Block> AIMING_BLOCK_BTR = BLOCKS.register("aiming_block_btr", () -> new AimingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f).sound(SoundType.METAL).requiresCorrectToolForDrops(), ScopeType.BTR));
    public static final DeferredBlock<Block> OPTICS_MODULE = BLOCKS.register("optics_module", () -> new OpticsModuleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0f).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> INVAR_M_SHELL = BLOCKS.register("invar_m_shell", () -> new com.vestalihy.block.InvarMShellBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> COMMANDER_SCOPE = BLOCKS.register("commander_scope", () -> new CommanderScopeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.0f).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> THROWING_DEVICE = BLOCKS.register("throwing_device", () -> new com.vestalihy.block.ThrowingDeviceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5f).sound(SoundType.WOOD)));
    @Deprecated
    public static final DeferredBlock<Block> AIMING_BLOCK = AIMING_BLOCK_USSR;
}

