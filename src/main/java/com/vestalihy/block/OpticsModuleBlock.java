/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.simibubi.create.content.equipment.wrench.IWrenchable
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.world.item.context.BlockPlaceContext
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.EntityBlock
 *  net.minecraft.world.level.block.Mirror
 *  net.minecraft.world.level.block.RenderShape
 *  net.minecraft.world.level.block.Rotation
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.DirectionProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.vestalihy.block;

import com.simibubi.create.AllTags;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.vestalihy.block.OpticsModuleBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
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

public class OpticsModuleBlock
extends Block
implements EntityBlock,
IWrenchable {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    protected static final VoxelShape SHAPE_NORTH = Block.box((double)5.0, (double)4.0, (double)4.0, (double)11.0, (double)10.0, (double)12.0);
    protected static final VoxelShape SHAPE_SOUTH = Block.box((double)5.0, (double)4.0, (double)4.0, (double)11.0, (double)10.0, (double)12.0);
    protected static final VoxelShape SHAPE_EAST = Block.box((double)4.0, (double)4.0, (double)5.0, (double)12.0, (double)10.0, (double)11.0);
    protected static final VoxelShape SHAPE_WEST = Block.box((double)4.0, (double)4.0, (double)5.0, (double)12.0, (double)10.0, (double)11.0);

    public OpticsModuleBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)FACING, (Comparable)Direction.NORTH));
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

    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape baseShape = switch ((Direction)state.getValue((Property)FACING)) {
            case Direction.SOUTH -> Block.box((double)5.0, (double)4.0, (double)4.0, (double)11.0, (double)10.0, (double)12.0);
            case Direction.EAST -> Block.box((double)4.0, (double)4.0, (double)5.0, (double)12.0, (double)10.0, (double)11.0);
            case Direction.WEST -> Block.box((double)4.0, (double)4.0, (double)5.0, (double)12.0, (double)10.0, (double)11.0);
            default -> SHAPE_NORTH;
        };
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof OpticsModuleBlockEntity) {
            OpticsModuleBlockEntity optics = (OpticsModuleBlockEntity)blockEntity;
            float x = optics.getOffsetX();
            float y = optics.getOffsetY();
            float z = optics.getOffsetZ();
            if (x != 0.0f || y != 0.0f || z != 0.0f) {
                return baseShape.move((double)x, (double)y, (double)z);
            }
        }
        return baseShape;
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OpticsModuleBlockEntity(pos, state);
    }

    // --- Copycat: ПКМ полным блоком — модуль принимает его текстуру по своей развёртке ---

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof OpticsModuleBlockEntity optics) {
            BlockState material = acceptedState(level, pos, stack);
            boolean same = material != null && material.getBlock() == (optics.getSkin() == null ? null : optics.getSkin().getBlock());
            if (material == null || same) {
                return super.useItemOn(stack, state, level, pos, player, hand, hit);
            }
            if (!level.isClientSide()) {
                ItemStack previous = optics.setSkin(material, stack.copyWithCount(1));
                if (!previous.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(previous);
                }
                stack.consume(1, (LivingEntity)player);
                level.playSound((Player)null, pos, material.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0f, 0.75f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (level.getBlockEntity(pos) instanceof OpticsModuleBlockEntity optics && optics.getSkin() != null) {
            // Сначала снимаем скин и возвращаем его, ключ вращает модуль только без скина.
            if (!level.isClientSide()) {
                ItemStack previous = optics.setSkin(null, ItemStack.EMPTY);
                Player player = context.getPlayer();
                if (player != null && !player.isCreative()) {
                    player.getInventory().placeItemBackInInventory(previous);
                }
                level.levelEvent(2001, pos, Block.getId(optics.getSkin()));
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return IWrenchable.super.onWrenched(state, context);
    }

    /** Только полные кубы: не copycat-сам, не EntityBlock, не ступени; Create-теги
     *  COPYCAT_ALLOW/DENY перекрывают. Как в Aeroworks (DeskSkin.acceptedState). */
    @Nullable
    private static BlockState acceptedState(Level level, BlockPos pos, ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return null;
        }
        Block block = blockItem.getBlock();
        if (block instanceof OpticsModuleBlock) {
            return null;
        }
        BlockState applied = block.defaultBlockState();
        if (AllTags.AllBlockTags.COPYCAT_ALLOW.matches(block)) {
            return applied;
        }
        if (AllTags.AllBlockTags.COPYCAT_DENY.matches(block)) {
            return null;
        }        if (block instanceof EntityBlock || block instanceof StairBlock) {
            return null;
        }
        VoxelShape shape = applied.getShape((BlockGetter)level, pos);
        if (shape.isEmpty() || !shape.bounds().equals(Shapes.block().bounds())) {
            return null;
        }
        if (applied.getCollisionShape((BlockGetter)level, pos).isEmpty()) {
            return null;
        }
        return applied;
    }
}

