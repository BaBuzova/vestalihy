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

import com.vestalihy.entity.MalytkaLauncherEntity;
import com.vestalihy.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LaunchMalytkaItem
extends Item {
    private final boolean loaded;

    public LaunchMalytkaItem(Item.Properties properties, boolean loaded) {
        super(properties);
        this.loaded = loaded;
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
        MalytkaLauncherEntity launcher = new MalytkaLauncherEntity((EntityType<? extends MalytkaLauncherEntity>)((EntityType)ModEntities.MALYTKA_LAUNCHER.get()), level);
        launcher.moveTo(x, y, z, horizontalFacing.toYRot(), 0.0f);
        launcher.setFacing(horizontalFacing);
        launcher.setEmpty(!this.loaded);
        level.addFreshEntity((Entity)launcher);
        if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}

