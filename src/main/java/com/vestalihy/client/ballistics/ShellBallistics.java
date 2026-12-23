package com.vestalihy.client.ballistics;

public class ShellBallistics {
    private final String id;
    private final double velocity; // в блоках за тик (1 бл/тик = 20 м/с)
    private final double gravity;  // в блоках за тик^2 (обычно 0.05)
    private final double drag;     // коэффициент замедления за тик (обычно 0.005)
    private final boolean isGuided;

    public ShellBallistics(String id, double velocity, double gravity, double drag, boolean isGuided) {
        this.id = id;
        this.velocity = velocity;
        this.gravity = gravity;
        this.drag = drag;
        this.isGuided = isGuided;
    }

    public String getId() {
        return id;
    }

    public double getVelocity() {
        return velocity;
    }

    public double getGravity() {
        return gravity;
    }

    public double getDrag() {
        return drag;
    }

    public boolean isGuided() {
        return isGuided;
    }

    @Override
    public String toString() {
        return "ShellBallistics{" +
                "id='" + id + '\'' +
                ", velocity=" + velocity +
                ", gravity=" + gravity +
                ", drag=" + drag +
                ", isGuided=" + isGuided +
                '}';
    }
}
