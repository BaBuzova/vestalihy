package com.vestalihy.block;

import com.mojang.serialization.MapCodec;
import com.vestalihy.item.PhotoreceiverItem;
import com.vestalihy.registry.ModBlockEntities;
import com.vestalihy.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBlockEntity;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedProjectileBlock;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;
import rbasamoyai.createbigcannons.munitions.fuzes.WiredFuzeItem;

/**
 * Блок-снаряд 9М119М1 «Инвар-М» (CBC).
 *
 * В отличие от обычных CBC-снарядов в качестве детонатора принимается ТОЛЬКО
 * наш Фотоприёмник (контактный взрыватель + привязка к прицелу).
 */
public class InvarMShellBlock extends FuzedProjectileBlock<InvarMShellBlockEntity, com.vestalihy.entity.InvarMProjectile> {
    private static final MapCodec<InvarMShellBlock> CODEC = simpleCodec(InvarMShellBlock::new);

    public InvarMShellBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean isBaseFuze() {
        return false;
    }

    @Override
    public EntityType<? extends com.vestalihy.entity.InvarMProjectile> getAssociatedEntityType() {
        return ModEntities.INVAR_M_PROJECTILE.get();
    }

    @Override
    public Class<InvarMShellBlockEntity> getBlockEntityClass() {
        return InvarMShellBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends InvarMShellBlockEntity> getBlockEntityType() {
        return ModBlockEntities.INVAR_M_SHELL_ENTITY.get();
    }

    /**
     * Как CBC принимает детонатор (грань FACING, слот 1 фьюза), но фильтруем:
     * только наш Фотоприёмник, никакие другие фьюзы и трассеры.
     */
    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, net.minecraft.world.phys.BlockHitResult hitResult) {
        if (hand == InteractionHand.OFF_HAND) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        BlockEntity be = this.getBlockEntity(level, pos);
        if (!(be instanceof FuzedBlockEntity fuzedBlock)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(stack.getItem() instanceof PhotoreceiverItem)) {
            // Чужие детонаторы/трассеры не принимаются — Инвар-М работает только с Фотоприёмником.
            return ItemInteractionResult.FAIL;
        }
        Direction fuzeFace = state.getValue(FuzedProjectileBlock.FACING);
        if (hitResult.getDirection() != fuzeFace) {
            return ItemInteractionResult.FAIL;
        }
        if (!fuzedBlock.getItem(1).isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide()) {
            ItemStack copy = player.getAbilities().instabuild ? stack.copy() : stack.split(1);
            copy.setCount(1);
            fuzedBlock.setItem(1, copy);
            fuzedBlock.notifyUpdate();
            if (!level.getBlockTicks().willTickThisTick(pos, this)) {
                level.scheduleTick(pos, this, 0);
            }
        }
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0f, 1.0f);
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }
}
