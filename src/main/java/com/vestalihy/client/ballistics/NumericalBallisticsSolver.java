package com.vestalihy.client.ballistics;

import net.minecraft.world.phys.Vec3;

/** Численный расчёт траектории: шаг совпадает с AbstractCannonProjectile CBC. */
public final class NumericalBallisticsSolver {
    private NumericalBallisticsSolver() {
    }

    /** Высота траектории в момент пересечения горизонтальной дистанции targetDist. */
    public static double heightAtDistance(FlightProfile p, Vec3 muzzle, Vec3 initialVelocity,
                                          Vec3 horizontalDir, double targetDist) {
        Vec3 pos = muzzle;
        Vec3 vel = initialVelocity;
        double prevProj = 0.0;
        double prevY = pos.y;
        double gravity = p.gravityBpt2() * p.gravityDimMultiplier();
        double kBase = p.linearDrag() * p.dragDimMultiplier();
        int ticks = Math.max(20, p.maxTicks());

        for (int i = 0; i < ticks; i++) {
            Vec3 relative = vel.subtract(p.windBpt());
            double k = kBase * (p.quadraticDrag() ? relative.length() : 1.0);
            if (k > 0.95) k = 0.95;
            Vec3 accel = relative.scale(-k).add(new Vec3(0.0, -gravity, 0.0));
            Vec3 nextPos = pos.add(vel).add(accel.scale(0.5));
            Vec3 nextVel = vel.add(accel);

            double proj = nextPos.subtract(muzzle).dot(horizontalDir);
            if (proj >= targetDist && prevProj < targetDist) {
                double t = (targetDist - prevProj) / Math.max(1.0e-6, proj - prevProj);
                return prevY + t * (nextPos.y - prevY);
            }
            pos = nextPos;
            vel = nextVel;
            prevProj = proj;
            prevY = pos.y;
        }
        return Double.NaN;
    }

    /** Угол возвышения (градусы) для настильного попадания в target. */
    public static double solveElevationDeg(FlightProfile p, Vec3 muzzle, Vec3 target) {
        if (p.guided() || p.muzzleVelocityBpt() <= 0.01) return 0.0;
        double dx = target.x - muzzle.x;
        double dz = target.z - muzzle.z;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < 0.5 || dist > 9999.0) return 0.0;
        Vec3 horizontalDir = new Vec3(dx / dist, 0.0, dz / dist);

        double loPitch = -45.0;
        double hiPitch = 45.0;
        double prevPitch = loPitch;
        Double prevError = errorAt(p, muzzle, target, horizontalDir, dist, prevPitch);
        double foundLo = Double.NaN;
        double foundHi = Double.NaN;

        for (double pitch = loPitch + 2.0; pitch <= hiPitch + 0.001; pitch += 2.0) {
            Double error = errorAt(p, muzzle, target, horizontalDir, dist, pitch);
            if (error == null || prevError == null) {
                prevPitch = pitch;
                prevError = error;
                continue;
            }
            if (prevError * error <= 0.0) {
                foundLo = prevPitch;
                foundHi = pitch;
                break;
            }
            prevPitch = pitch;
            prevError = error;
        }
        if (Double.isNaN(foundLo)) return 0.0;

        for (int i = 0; i < 32; i++) {
            double mid = (foundLo + foundHi) * 0.5;
            Double err = errorAt(p, muzzle, target, horizontalDir, dist, mid);
            if (err == null) {
                foundLo = mid;
                continue;
            }
            Double errLo = errorAt(p, muzzle, target, horizontalDir, dist, foundLo);
            if (errLo == null) errLo = 1.0e9;
            if (errLo * err <= 0.0) {
                foundHi = mid;
            } else {
                foundLo = mid;
            }
        }
        return Math.max(loPitch, Math.min(hiPitch, (foundLo + foundHi) * 0.5));
    }

    private static Double errorAt(FlightProfile p, Vec3 muzzle, Vec3 target,
                                  Vec3 horizontalDir, double dist, double pitchDeg) {
        double rad = Math.toRadians(pitchDeg);
        double speed = p.muzzleVelocityBpt();
        Vec3 velocity = horizontalDir.scale(Math.cos(rad) * speed)
                .add(new Vec3(0.0, Math.sin(rad) * speed, 0.0));
        double height = heightAtDistance(p, muzzle, velocity, horizontalDir, dist);
        return Double.isNaN(height) ? null : height - target.y;
    }
}
