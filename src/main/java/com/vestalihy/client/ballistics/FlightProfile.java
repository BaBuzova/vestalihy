package com.vestalihy.client.ballistics;

import net.minecraft.world.phys.Vec3;

/** Профиль полёта снаряда в блоках/тиках. */
public record FlightProfile(
        double muzzleVelocityBpt,
        double gravityBpt2,
        double linearDrag,
        boolean quadraticDrag,
        Vec3 windBpt,
        double gravityDimMultiplier,
        double dragDimMultiplier,
        boolean guided,
        boolean inheritCarrierVelocity,
        int maxTicks,
        String sourceId) {

    public static FlightProfile fallback() {
        return new FlightProfile(8.2, 0.065, 0.010, false, Vec3.ZERO,
                1.0, 1.0, false, false, 400, "fallback");
    }

    public FlightProfile withG(double gravity) {
        return new FlightProfile(this.muzzleVelocityBpt, gravity, this.linearDrag, this.quadraticDrag,
                this.windBpt, this.gravityDimMultiplier, this.dragDimMultiplier, this.guided,
                this.inheritCarrierVelocity, this.maxTicks, this.sourceId);
    }

    public FlightProfile withWind(Vec3 wind) {
        return new FlightProfile(this.muzzleVelocityBpt, this.gravityBpt2, this.linearDrag, this.quadraticDrag,
                wind, this.gravityDimMultiplier, this.dragDimMultiplier, this.guided,
                this.inheritCarrierVelocity, this.maxTicks, this.sourceId);
    }

    public FlightProfile withVelocity(double velocity) {
        return new FlightProfile(velocity, this.gravityBpt2, this.linearDrag, this.quadraticDrag,
                this.windBpt, this.gravityDimMultiplier, this.dragDimMultiplier, this.guided,
                this.inheritCarrierVelocity, this.maxTicks, this.sourceId);
    }
}
