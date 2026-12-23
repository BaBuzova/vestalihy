/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Direction
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.context.UseOnContext
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.vestalihy.item;

import com.vestalihy.entity.PeriscopeEntity;
import com.vestalihy.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class PeriscopeItem
extends Item {
    private final boolean isArc;

    public PeriscopeItem(Item.Properties properties, boolean isArc) {
        super(properties);
        this.isArc = isArc;
    }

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
        double halfWidth = 0.25;
        double halfHeight = 0.25;
        if (clickedFace == Direction.UP) {
            y -= 0.375;
        } else if (clickedFace == Direction.DOWN) {
            y -= 0.5;
        } else {
            x += (double)clickedFace.getNormal().getX() * halfWidth;
            z += (double)clickedFace.getNormal().getZ() * halfWidth;
            y -= halfHeight;
        }
        PeriscopeEntity periscope = new PeriscopeEntity((EntityType<? extends PeriscopeEntity>)((EntityType)ModEntities.PERISCOPE.get()), level);
        periscope.moveTo(x, y, z, horizontalFacing.toYRot(), 0.0f);
        periscope.setFacing(horizontalFacing);
        periscope.setArc(this.isArc);
        level.addFreshEntity((Entity)periscope);
        if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}

