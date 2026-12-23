/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.simibubi.create.content.equipment.wrench.IWrenchable
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.context.BlockPlaceContext
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.EntityBlock
 *  net.minecraft.world.level.block.Mirror
 *  net.minecraft.world.level.block.Rotation
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.DirectionProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.Shapes
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.vestalihy.block;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.OpticsModuleBlock;
import com.vestalihy.block.ScopeType;
import com.vestalihy.client.AimingHandler;
import com.vestalihy.compat.CBCHelper;
import com.vestalihy.compat.SableHelper;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import com.vestalihy.item.OpticsConnectorItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AimingBlock
extends Block
implements EntityBlock,
IWrenchable {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final ScopeType scopeType;
    protected static final VoxelShape SHAPE_NORTH = Shapes.or((VoxelShape)Block.box((double)5.5, (double)0.0, (double)0.0, (double)10.5, (double)3.0, (double)3.0), (VoxelShape)Block.box((double)2.5, (double)3.0, (double)0.0, (double)13.5, (double)15.0, (double)3.0));
    protected static final VoxelShape SHAPE_SOUTH = Shapes.or((VoxelShape)Block.box((double)5.5, (double)0.0, (double)13.0, (double)10.5, (double)3.0, (double)16.0), (VoxelShape)Block.box((double)2.5, (double)3.0, (double)13.0, (double)13.5, (double)15.0, (double)16.0));
    protected static final VoxelShape SHAPE_EAST = Shapes.or((VoxelShape)Block.box((double)13.0, (double)0.0, (double)5.5, (double)16.0, (double)3.0, (double)10.5), (VoxelShape)Block.box((double)13.0, (double)3.0, (double)2.5, (double)16.0, (double)15.0, (double)13.5));
    protected static final VoxelShape SHAPE_WEST = Shapes.or((VoxelShape)Block.box((double)0.0, (double)0.0, (double)5.5, (double)3.0, (double)3.0, (double)10.5), (VoxelShape)Block.box((double)0.0, (double)3.0, (double)2.5, (double)3.0, (double)15.0, (double)13.5));

    public AimingBlock(BlockBehaviour.Properties properties, ScopeType scopeType) {
        super(properties);
        this.scopeType = scopeType;
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)FACING, (Comparable)Direction.NORTH));
    }

    public ScopeType getScopeType() {
        return this.scopeType;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING});
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return (BlockState)this.defaultBlockState().setValue((Property)FACING, (Comparable)context.getHorizontalDirection());
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue((Property)FACING, (Comparable)rotation.rotate((Direction)state.getValue((Property)FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation((Direction)state.getValue((Property)FACING)));
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch ((Direction)state.getValue((Property)FACING)) {
            case Direction.SOUTH -> SHAPE_SOUTH;
            case Direction.EAST -> SHAPE_EAST;
            case Direction.WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AimingBlockEntity(pos, state);
    }



    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof OpticsConnectorItem) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof OpticsConnectorItem ||
            player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof OpticsConnectorItem) {
            return InteractionResult.PASS;
        }
        AimingBlockEntity aimingBE;
        BlockEntity be = SableHelper.isAvailable() ? SableHelper.getBlockEntitySafely(level, pos) : level.getBlockEntity(pos);
        java.util.List<BlockPos> opticsModuleList = java.util.List.of();
        BlockPos cannonMountPos = null;
        if (be instanceof AimingBlockEntity) {
            aimingBE = (AimingBlockEntity) be;
            cannonMountPos = aimingBE.getCannonMountPos();
            // Список оптики читаем как есть: клиент НЕ должен удалять модули из BE —
            // это рассинхронизирует сервер, особенно при большом числе модулей.
            // Некорректный активный модуль сам отфильтруется validateOpticsModule().
            opticsModuleList = new java.util.ArrayList<>(aimingBE.getOpticsModuleList());
        }
        if (cannonMountPos == null && CBCHelper.isAvailable()) {
            cannonMountPos = CBCHelper.findNearbyCannonMount(level, pos);
        }
        if (level.isClientSide) {
            Direction facing = (Direction)state.getValue((Property)FACING);
            AimingHandler.startAiming(pos, cannonMountPos, facing, hit.getLocation(), this.scopeType, opticsModuleList);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }
}

