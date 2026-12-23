package com.vestalihy.client;

import com.vestalihy.client.ballistics.BallisticProfileResolver;
import com.vestalihy.client.ballistics.FlightProfile;
import com.vestalihy.client.ballistics.MathPredictorEngine;
import com.vestalihy.client.ballistics.NumericalBallisticsSolver;
import com.vestalihy.client.ballistics.ShellBallistics;
import com.vestalihy.client.ballistics.ShellConfigManager;
import com.vestalihy.compat.CBCHelper;
import com.vestalihy.compat.CbcPropertiesBridge;
import com.vestalihy.compat.SableHelper;
import com.vestalihy.network.BallisticElevationPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * СУО: замер дальномера, баллистический расчёт угла возвышения и применение
 * поправки к маунту (пакет + локальный adjustMountPitch).
 */
public final class FireControlSystem {
    /** Максимальная дистанция замера, выше которой решение не считается. */
    private static final int MAX_RANGE_METERS = 9999;

    private FireControlSystem() {
    }

    public static float fireRangefinder(Level level, BlockPos cannonMountPos,
                                        ScopeHudRenderer.TargetMeasurement target,
                                        float previousAppliedPitch) {
        float newElevation = 0.0f;
        if (cannonMountPos != null && target.rangeMeters() > 0 && target.rangeMeters() < MAX_RANGE_METERS) {
            try {
                BlockEntity be = SableHelper.getBlockEntitySafely(level, cannonMountPos);
                String shellId = CBCHelper.getLoadedShellBlockId(be);
                boolean mwAmmo = shellId == null || shellId.isEmpty();
                // CBC:MW держит патрон ItemStack, а не блок в казёнке.
                if (mwAmmo) {
                    shellId = CBCHelper.getLoadedMwAmmoItemId(be);
                }
                String propellantId = CBCHelper.getLoadedPropellantBlockId(be);
                float propellantPower = CBCHelper.getLoadedCannonPropellantPower(be);
                int barrelLengthBlocks = CBCHelper.getCannonBarrelLength(be);

                Vec3 eyePos = AimingHandler.getAbsoluteWorldCameraPosition(1.0f);
                Vec3 look = null;
                Quaternionf rotation = AimingHandler.getAbsoluteWorldCameraRotation(1.0f);
                if (rotation != null) {
                    Vector3f forward = new Vector3f(0.0f, 0.0f, -1.0f).rotate(rotation);
                    look = new Vec3(forward.x, forward.y, forward.z);
                }
                if (look == null && Minecraft.getInstance().player != null) {
                    look = Minecraft.getInstance().player.getViewVector(1.0f);
                }
                if (look == null) look = new Vec3(0.0, 0.0, 1.0);
                Vec3 horizontal = new Vec3(look.x, 0.0, look.z);
                if (horizontal.lengthSqr() < 1.0e-6) horizontal = new Vec3(0.0, 0.0, 1.0);
                horizontal = horizontal.normalize();

                Vec3 muzzlePos = Vec3.atCenterOf(cannonMountPos);
                Object mountSubLevel = SableHelper.getSubLevelManagingPos(level, cannonMountPos);
                if (mountSubLevel != null) {
                    muzzlePos = SableHelper.sublevelToWorld(mountSubLevel, muzzlePos);
                }
                muzzlePos = muzzlePos.add(horizontal.scale(Math.max(0.0, barrelLengthBlocks)));

                Vec3 targetWorld = eyePos == null ? muzzlePos.add(horizontal.scale(target.horizontalDistance()))
                        : eyePos.add(horizontal.scale(target.horizontalDistance()));
                targetWorld = targetWorld.add(0.0, target.heightDiff(), 0.0);

                FlightProfile profile = BallisticProfileResolver.resolve(
                        level, shellId, propellantId, propellantPower, false, !mwAmmo);
                Double autocannonSpeed = CbcPropertiesBridge.autocannonMuzzleVelocityBpt(be, shellId);
                if (autocannonSpeed != null && !profile.sourceId().startsWith("datapack")) {
                    profile = profile.withVelocity(autocannonSpeed.doubleValue());
                }
                if (!profile.guided()) {
                    double solved = NumericalBallisticsSolver.solveElevationDeg(profile, muzzlePos, targetWorld);
                    double dx = targetWorld.x - muzzlePos.x;
                    double dz = targetWorld.z - muzzlePos.z;
                    double horizontalDist = Math.sqrt(dx * dx + dz * dz);
                    double losPitchDeg = Math.toDegrees(Math.atan2(targetWorld.y - muzzlePos.y, horizontalDist));
                    if (Double.isFinite(solved)) {
                        newElevation = (float) Math.max(-45.0, Math.min(45.0, solved - losPitchDeg));
                    }
                }
            } catch (Throwable t) {
                newElevation = legacyElevation(level, cannonMountPos, target);
            }
        }

        if (cannonMountPos != null) {
            float delta = newElevation - previousAppliedPitch;
            PacketDistributor.sendToServer(new BallisticElevationPacket(cannonMountPos, delta));
            CBCHelper.adjustMountPitch(level, cannonMountPos, delta);
        }
        return newElevation;
    }

    /** Старый расчёт как запасной путь, если новый солвер не справился. */
    private static float legacyElevation(Level level, BlockPos mountPos, ScopeHudRenderer.TargetMeasurement target) {
        try {
            BlockEntity be = SableHelper.getBlockEntitySafely(level, mountPos);
            String shellId = CBCHelper.getLoadedShellBlockId(be);
            if (shellId == null) shellId = CBCHelper.getLoadedMwAmmoItemId(be);
            float power = CBCHelper.getLoadedCannonPropellantPower(be);
            double multiplier = Math.sqrt(Math.max(0.0f, power) / 2.0f);
            ShellBallistics base = ShellConfigManager.getBallistics(shellId);
            ShellBallistics adjusted = new ShellBallistics(base.getId(), base.getVelocity() * multiplier,
                    base.getGravity(), base.getDrag(), base.isGuided());
            int barrelLength = CBCHelper.getCannonBarrelLength(be);
            double losPitchDeg = Math.toDegrees(Math.atan2(target.heightDiff(), target.horizontalDistance()));
            return (float) (MathPredictorEngine.calculateElevationAngle(adjusted, target.horizontalDistance(),
                    target.heightDiff(), barrelLength) - losPitchDeg);
        } catch (Throwable t) {
            return 0.0f;
        }
    }
}
