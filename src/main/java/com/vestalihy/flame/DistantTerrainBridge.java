package com.vestalihy.flame;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * DH-интеграция отключена (архив: dh_support_archive/).
 * Заглушка отдаёт «нет данных»; world_explosion.fsh при HasDh=0
 * использует только MainDepth.
 */
public final class DistantTerrainBridge {
    public static int depth() { return 0; }
    public static Matrix4f inverseProjection() { return new Matrix4f(); }
    public static Matrix4f toMainView(Vec3 camera, Matrix4f viewMatrix) { return new Matrix4f(); }
    private DistantTerrainBridge() {}
}
