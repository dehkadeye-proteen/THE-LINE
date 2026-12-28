package com.theline.core;

/**
 * Lightweight deterministic pedestrian flow for the offline metro prototype.
 * This class has no platform or rendering dependencies so its behavior can be
 * tested independently and remains usable on low-end Android devices.
 */
public final class MetroCrowdFlow {
    private final float[] x;
    private final float[] baseSpeed;
    private final float[] speed;
    private final float width;
    private final float minGap;
    private final int direction;
    private float elapsed;

    public MetroCrowdFlow(int count, float width, float minGap, int direction) {
        if (count < 1 || width <= 0f || minGap <= 0f) {
            throw new IllegalArgumentException("count, width and minGap must be positive");
        }
        if (direction != -1 && direction != 1) {
            throw new IllegalArgumentException("direction must be -1 or 1");
        }
        this.width = width;
        this.minGap = minGap;
        this.direction = direction;
        this.x = new float[count];
        this.baseSpeed = new float[count];
        this.speed = new float[count];
        for (int i = 0; i < count; i++) {
            x[i] = width * i / count;
            // Fixed arithmetic sequence: repeatable on every device and run.
            baseSpeed[i] = 0.48f + (i % 5) * 0.055f;
            speed[i] = baseSpeed[i];
        }
    }

    public void update(float deltaSeconds) {
        if (deltaSeconds <= 0f) return;
        float dt = Math.min(deltaSeconds, 0.05f);
        elapsed += dt;
        for (int i = 0; i < x.length; i++) {
            int ahead = direction > 0 ? (i + 1) % x.length
                                      : (i - 1 + x.length) % x.length;
            float gap = direction > 0 ? forwardDistance(x[i], x[ahead])
                                      : forwardDistance(x[ahead], x[i]);
            float targetSpeed = gap < minGap ? baseSpeed[i] * 0.35f : baseSpeed[i];
            speed[i] += (targetSpeed - speed[i]) * Math.min(1f, dt * 4f);
        }
        for (int i = 0; i < x.length; i++) {
            x[i] += direction * speed[i] * dt;
            if (x[i] >= width) x[i] -= width;
            if (x[i] < 0f) x[i] += width;
        }
    }

    private float forwardDistance(float from, float to) {
        float distance = to - from;
        if (distance < 0f) distance += width;
        return distance;
    }

    public int count() { return x.length; }
    public float x(int index) { return x[index]; }
    public float speed(int index) { return speed[index]; }
    public float elapsedSeconds() { return elapsed; }
    public int direction() { return direction; }
}
