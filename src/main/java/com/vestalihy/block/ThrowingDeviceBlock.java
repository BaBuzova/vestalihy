package com.vestalihy.block;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior;
import rbasamoyai.createbigcannons.munitions.big_cannon.propellant.BigCannonPropellantBlock;

/**
 * Метательное устройство (вышибной заряд ТУР) 9М119М1 «Инвар-М».
 *
 * Для CBC это пропеллент: вставляется в казённик на месте пороховых зарядов.
 * Большой Инвар-М стреляет ТОЛЬКО им (проверка в MixinMountedBigCannonContraption),
 * а само устройство не стреляет никакие другие снаряды.
 */
public class ThrowingDeviceBlock extends RotatedPillarBlock implements BigCannonPropellantBlock, IWrenchable {
    /** Мощность вышибного заряда: 4.0 — как у картриджа на 4 (запас над минимумом Инвар-М 1.0). */
    public static final float CHARGE_POWER = 4.0f;
    public static final float STRESS_ON_CANNON = 4.0f;

    private static final VoxelShape SHAPE_Y = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_X = Block.box(0.0, 3.0, 0.0, 16.0, 13.0, 13.0);
    private static final VoxelShape SHAPE_Z = Block.box(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);

    public ThrowingDeviceBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> SHAPE_X;
            case Y -> SHAPE_Y;
            case Z -> SHAPE_Z;
        };
    }

    @Override
    public boolean canBeLoaded(BlockState state, Direction.Axis axis) {
        return axis == state.getValue(AXIS);
    }

    @Override
    public float getChargePower(StructureTemplate.StructureBlockInfo data) {
        return CHARGE_POWER;
    }

    @Override
    public float getChargePower(ItemStack stack) {
        return CHARGE_POWER;
    }

    @Override
    public float getStressOnCannon(StructureTemplate.StructureBlockInfo data) {
        return STRESS_ON_CANNON;
    }

    @Override
    public float getStressOnCannon(ItemStack stack) {
        return STRESS_ON_CANNON;
    }

    @Override
    public float getSpread(StructureTemplate.StructureBlockInfo data) {
        return 0.0f;
    }

    @Override
    public float getRecoil(StructureTemplate.StructureBlockInfo data) {
        return STRESS_ON_CANNON;
    }

    @Override
    public void consumePropellant(BigCannonBehavior behavior) {
        behavior.removeBlock();
    }

    @Override
    public BlockState onCannonRotate(BlockState oldState, Direction.Axis rotationAxis, Rotation rotation) {
        if (oldState.hasProperty(BlockStateProperties.AXIS)) {
            Direction.Axis axis = oldState.getValue(BlockStateProperties.AXIS);
            if (axis == rotationAxis) {
                return oldState;
            }
            for (int i = 0; i < rotation.ordinal(); ++i) {
                axis = switch (axis) {
                    case X -> rotationAxis == Direction.Axis.Y ? Direction.Axis.Z : Direction.Axis.Y;
                    case Y -> rotationAxis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
                    case Z -> rotationAxis == Direction.Axis.Y ? Direction.Axis.X : Direction.Axis.Y;
                };
            }
            return oldState.setValue(BlockStateProperties.AXIS, axis);
        }
        return oldState;
    }

    @Override
    public Direction.Axis getAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public StructureTemplate.StructureBlockInfo getHandloadingInfo(ItemStack stack, BlockPos localPos, Direction cannonOrientation, HolderLookup.Provider registries) {
        return new StructureTemplate.StructureBlockInfo(localPos, this.defaultBlockState().setValue(AXIS, cannonOrientation.getAxis()), null);
    }

    @Override
    public ItemStack getExtractedItem(StructureTemplate.StructureBlockInfo info, HolderLookup.Provider registries) {
        return new ItemStack(this);
    }
}
