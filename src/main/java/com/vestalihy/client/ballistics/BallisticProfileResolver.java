package com.vestalihy.client.ballistics;

import com.vestalihy.compat.CbcPropertiesBridge;
import com.vestalihy.compat.RealisticBallisticsBridge;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.munitions.config.DimensionMunitionProperties;
import rbasamoyai.createbigcannons.munitions.config.DimensionMunitionPropertiesHandler;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;

/** Приоритет: датапак → cbc-realistic-ballistics → параметры CBC/MW → эвристика. */
public final class BallisticProfileResolver {
    private BallisticProfileResolver() {
    }

    public static FlightProfile resolve(Level level, String shellId, String propellantId,
                                        float propellantPower, boolean guidedHint, boolean useChargePower) {
        FlightProfile manual = BallisticProfileReloadListener.get(shellId);
        if (manual != null) {
            return manual;
        }

        ShellBallistics heuristic = ShellConfigManager.getBallistics(shellId);
        boolean guided = heuristic.isGuided() || guidedHint;
        // У CBC:MW средних пушек нет картриджа: зарядный мост вернул бы 2.0,
        // из-за чего скорость была бы вдвое ниже реальной и снаряд летел выше цели.
        double velocity = useChargePower && propellantPower > 0.0f
                ? propellantPower * 2.0
                : heuristic.getVelocity();
        double gravity = heuristic.getGravity();
        double drag = heuristic.getDrag();
        boolean quadratic = false;
        String source = "heuristic";

        EntityType<?> type = CbcPropertiesBridge.entityTypeForBlockId(shellId);
        if (type == null) {
            type = CbcPropertiesBridge.entityTypeForItemId(shellId);
        }
        BallisticPropertiesComponent component = CbcPropertiesBridge.ballisticsFor(type);
        double gravityDim = 1.0;
        double dragDim = 1.0;
        if (level != null) {
            DimensionMunitionProperties dim = DimensionMunitionPropertiesHandler.getProperties(level);
            if (dim != null) {
                gravityDim = dim.gravityMultiplier();
                dragDim = dim.dragMultiplier();
            }
        }
        if (component != null) {
            gravity = Math.abs(component.gravity()) * gravityDim;
            drag = component.drag() * dragDim;
            quadratic = component.isQuadraticDrag();
            source = "cbc";
        }

        FlightProfile profile = new FlightProfile(velocity, gravity, drag, quadratic, Vec3.ZERO,
                gravityDim, dragDim, guided, false, 400, source);

        if (RealisticBallisticsBridge.isActive() && RealisticBallisticsBridge.affectsBigCannons()) {
            profile = profile.withG(RealisticBallisticsBridge.gravityBpt2())
                    .withWind(RealisticBallisticsBridge.windBpt());
            profile = new FlightProfile(profile.muzzleVelocityBpt(), profile.gravityBpt2(),
                    profile.linearDrag(), profile.quadraticDrag(), profile.windBpt(),
                    1.0, profile.dragDimMultiplier(), profile.guided(), profile.inheritCarrierVelocity(),
                    profile.maxTicks(), "realistic");
        }
        return profile;
    }
}
