package com.vestalihy.client.ballistics;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.world.phys.Vec3;

/** Датапак-профили баллистики: data/vestalihy/vestalihy_ballistics/*.json */
public final class BallisticProfileReloadListener extends SimpleJsonResourceReloadListener {
    public static final BallisticProfileReloadListener INSTANCE =
            new BallisticProfileReloadListener(new Gson());

    private static final Map<String, FlightProfile> PROFILES = new HashMap<>();

    private BallisticProfileReloadListener(Gson gson) {
        super(gson, "vestalihy_ballistics");
    }

    public static FlightProfile get(String id) {
        if (id == null || id.isEmpty()) return null;
        FlightProfile exact = PROFILES.get(id.toLowerCase());
        if (exact != null) return exact;
        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        for (Map.Entry<String, FlightProfile> entry : PROFILES.entrySet()) {
            String key = entry.getKey();
            String keyPath = key.contains(":") ? key.substring(key.indexOf(':') + 1) : key;
            if (keyPath.equalsIgnoreCase(path)) return entry.getValue();
        }
        return null;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> map, ResourceManager manager, ProfilerFiller profiler) {
        PROFILES.clear();
        for (Map.Entry<ResourceLocation, JsonElement> entry : map.entrySet()) {
            try {
                JsonObject obj = entry.getValue().getAsJsonObject();
                String id = getString(obj, "id", entry.getKey().toString());
                double velocity = getDouble(obj, "muzzle_velocity_bpt", 8.2);
                double gravity = getDouble(obj, "gravity_bpt2", 0.0245166);
                double drag = getDouble(obj, "linear_drag", 0.01);
                boolean quadratic = getBool(obj, "quadratic_drag", false);
                double gDim = getDouble(obj, "gravity_dim_multiplier", 1.0);
                double dDim = getDouble(obj, "drag_dim_multiplier", 1.0);
                boolean guided = getBool(obj, "guided", false);
                boolean inherit = getBool(obj, "inherit_carrier_velocity", false);
                int maxTicks = (int) getDouble(obj, "max_ticks", 400);
                double windSpeed = getDouble(obj, "wind_ms", 0.0) / 20.0;
                double windDir = Math.toRadians(getDouble(obj, "wind_direction_deg", 0.0));
                Vec3 wind = new Vec3(Math.sin(windDir) * windSpeed, 0.0, Math.cos(windDir) * windSpeed);
                FlightProfile profile = new FlightProfile(velocity, gravity, drag, quadratic, wind,
                        gDim, dDim, guided, inherit, maxTicks, "datapack:" + id);
                PROFILES.put(id.toLowerCase(), profile);
            } catch (Throwable ignored) {
            }
        }
    }

    private static String getString(JsonObject obj, String key, String fallback) {
        return obj.has(key) ? obj.get(key).getAsString() : fallback;
    }

    private static double getDouble(JsonObject obj, String key, double fallback) {
        return obj.has(key) ? obj.get(key).getAsDouble() : fallback;
    }

    private static boolean getBool(JsonObject obj, String key, boolean fallback) {
        return obj.has(key) ? obj.get(key).getAsBoolean() : fallback;
    }
}
