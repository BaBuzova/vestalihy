package com.vestalihy.entity;

import java.util.UUID;

/**
 * Энтити, калибруемое через GUI (сдвиг ±X/±Y/±Z и поворот по 3 осям).
 * Реализуют ПТУРы (TubusEntity) и перископы (PeriscopeEntity).
 */
public interface CalibratableEntity {
    UUID getUUID();

    /** Yaw для рендера: калиброванный, иначе — из FACING (старое поведение). */
    float getRenderYaw();

    float getCalibPitch();

    float getCalibRoll();

    /** Серверная калибровка поворота: реальные углы энтити (setRot) + синхедата. */
    void applyCalibration(float yaw, float pitch, float roll);
}
