package com.vestalihy.block;

import com.vestalihy.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;

/**
 * BlockEntity блок-снаряда 9М119М1: наследует CBC FuzedBlockEntity (слоты
 * трассера и детонатора), но регистрируется собственным типом — CBC-шный
 * FUZED_BLOCK имеет фиксированный список валидных блоков.
 */
public class InvarMShellBlockEntity extends FuzedBlockEntity {

    public InvarMShellBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INVAR_M_SHELL_ENTITY.get(), pos, state);
    }
}
