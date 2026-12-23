/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Direction
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.context.UseOnContext
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.vestalihy.item;

import com.vestalihy.entity.TubusTowKdEntity;
import com.vestalihy.item.TubusTowItem;
import com.vestalihy.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TubusTowKdItem
extends TubusTowItem {
    public TubusTowKdItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Vec3 clickLoc = context.getClickLocation();
        Direction horizontalFacing = context.getHorizontalDirection();
        Direction clickedFace = context.getClickedFace();
        double x = clickLoc.x;
        double y = clickLoc.y;
        double z = clickLoc.z;
        double halfWidth = 0.275;
        double halfHeight = 0.275;
        if (clickedFace != Direction.UP) {
            if (clickedFace == Direction.DOWN) {
                y -= 0.55;
            } else {
                x += (double)clickedFace.getNormal().getX() * halfWidth;
                z += (double)clickedFace.getNormal().getZ() * halfWidth;
                y -= halfHeight;
            }
        }
        TubusTowKdEntity tubus = new TubusTowKdEntity((EntityType<? extends TubusTowKdEntity>)((EntityType)ModEntities.TUBUS_TOW_KD.get()), level);
        tubus.moveTo(x, y, z, horizontalFacing.toYRot(), 0.0f);
        tubus.setFacing(horizontalFacing);
        level.addFreshEntity((Entity)tubus);
        if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}

