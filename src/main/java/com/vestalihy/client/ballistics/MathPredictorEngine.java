package com.vestalihy.client.ballistics;

/**
 * Точный баллистический вычислитель СУО.
 * Точный порт прямой настильной математической модели из Ballistics.lua.
 */
public class MathPredictorEngine {

    /**
     * Симулирует время полёта снаряда по вертикали Y до высоты цели yTarget.
     */
    private static double timeInAirY(double y0, double yTarget, double Vy, double gravity, double dragRetention, int maxSteps) {
        int t = 0;
        double currentY = y0;
        double currentVy = Vy;
        double tBelow = -1.0;

        if (y0 < yTarget) {
            while (t < maxSteps) {
                double yPrev = currentY;
                currentY += currentVy;
                currentVy = dragRetention * currentVy - gravity;
                t++;
                if (currentY > yTarget) {
                    tBelow = (t - 1) + (yTarget - yPrev) / (currentY - yPrev);
                    break;
                }
                if (currentY - yPrev < 0) {
                    return -1.0;
                }
            }
        }

        while (t < maxSteps) {
            double yPrev = currentY;
            currentY += currentVy;
            currentVy = dragRetention * currentVy - gravity;
            t++;
            if (currentY <= yTarget) {
                double tFrac = (t - 1) + (yPrev - yTarget) / (yPrev - currentY);
                if (tBelow >= 0) {
                    return Math.min(tBelow, tFrac);
                }
                return tFrac;
            }
        }

        return tBelow;
    }

    /**
     * Проверяет заданный угол возвышения pitchDeg по формуле из Ballistics.lua.
     */
    public static Double tryPitch(double pitchDeg, double speed, double barrelLength, double horizontalDist, double heightDiff, double gravity, double dragRetention) {
        double pitchRad = Math.toRadians(pitchDeg);
        double Vw = Math.cos(pitchRad) * speed;
        double Vy = Math.sin(pitchRad) * speed;

        double xTip = barrelLength * Math.cos(pitchRad);
        if (Vw <= 0.0001) return null;

        double retention = dragRetention;
        if (retention >= 1.0) retention = 0.99;

        double part = 1.0 - (horizontalDist - xTip) / ((1.0 / (1.0 - retention)) * Vw);
        if (part <= 0.0) return null;

        double timeH = Math.abs(Math.log(part) / Math.log(retention));
        double yTip = Math.sin(pitchRad) * barrelLength;

        double timeY = timeInAirY(yTip, heightDiff, Vy, gravity, retention, 1000);
        if (timeY < 0) return null;

        return Math.abs(timeH - timeY);
    }

    /**
     * Вычисляет точнейший угол возвышения для прямого выстрела (настильная траектория r1).
     * Диапазон -45..30 градусов: отрицательный угол = ствол наклонён ВНИЗ
     * (цель ниже ствола, например пушка на стене).
     */
    public static float calculateElevationAngle(ShellBallistics shell, double horizontalDist, double heightDiff, int barrelLength) {
        if (shell == null || shell.isGuided() || horizontalDist < 1.0 || horizontalDist >= 9999.0) {
            return 0.0f;
        }

        final double minPitch = -45.0;
        final double maxPitch = 30.0;
        double speed = shell.getVelocity();
        double gravity = shell.getGravity();
        double dragRetention = 1.0 - shell.getDrag();

        // 1. Поиск первого (НАИМЕНЬШЕГО) прямого угла возвышения в диапазоне -45..30 градусов
        double bestPitch = 0.0;
        double minError = Double.MAX_VALUE;

        for (double p = minPitch; p <= maxPitch; p += 0.25) {
            Double err = tryPitch(p, speed, barrelLength, horizontalDist, heightDiff, gravity, dragRetention);
            if (err != null && err < minError) {
                minError = err;
                bestPitch = p;
                if (err < 0.05) {
                    // Нашли прямое настильное попадание!
                    break;
                }
            }
        }

        // 2. Локальное уточнение угла вокруг найденного наименьшего корня
        double low = Math.max(minPitch, bestPitch - 0.5);
        double high = Math.min(maxPitch, bestPitch + 0.5);

        for (int iter = 0; iter < 16; iter++) {
            double mid = (low + high) * 0.5;
            Double errLow = tryPitch(low, speed, barrelLength, horizontalDist, heightDiff, gravity, dragRetention);
            Double errHigh = tryPitch(high, speed, barrelLength, horizontalDist, heightDiff, gravity, dragRetention);

            if (errLow == null) errLow = 99999.0;
            if (errHigh == null) errHigh = 99999.0;

            if (errLow < errHigh) {
                high = mid;
                bestPitch = (low + mid) * 0.5;
            } else {
                low = mid;
                bestPitch = (mid + high) * 0.5;
            }
        }

        return (float) Math.max(minPitch, Math.min(maxPitch, bestPitch));
    }
}
