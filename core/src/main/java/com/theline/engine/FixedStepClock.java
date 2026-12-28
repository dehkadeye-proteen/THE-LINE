package com.theline.engine;

/**
 * Converts variable render-frame time into bounded fixed simulation steps.
 * Excessive accumulated time is deliberately capped to avoid a spiral of death.
 */
public final class FixedStepClock {
    @FunctionalInterface
    public interface Step { void update(float seconds); }

    private final float stepSeconds;
    private final int maxStepsPerFrame;
    private float accumulator;
    private long totalSteps;

    public FixedStepClock(float stepSeconds, int maxStepsPerFrame) {
        if (!(stepSeconds > 0f) || maxStepsPerFrame < 1) {
            throw new IllegalArgumentException("Invalid fixed-step configuration");
        }
        this.stepSeconds = stepSeconds;
        this.maxStepsPerFrame = maxStepsPerFrame;
    }

    public int advance(float frameSeconds, Step step) {
        if (step == null) throw new IllegalArgumentException("step callback is required");
        if (!Float.isFinite(frameSeconds) || frameSeconds < 0f) {
            throw new IllegalArgumentException("frame time must be finite and non-negative");
        }
        accumulator += Math.min(frameSeconds, stepSeconds * maxStepsPerFrame);
        int count = 0;
        while (accumulator >= stepSeconds && count < maxStepsPerFrame) {
            step.update(stepSeconds);
            accumulator -= stepSeconds;
            count++;
            totalSteps++;
        }
        if (count == maxStepsPerFrame && accumulator >= stepSeconds) {
            accumulator = accumulator % stepSeconds;
        }
        return count;
    }

    public float interpolationAlpha() { return accumulator / stepSeconds; }
    public long totalSteps() { return totalSteps; }
    public float stepSeconds() { return stepSeconds; }
    public void reset() { accumulator = 0f; totalSteps = 0L; }
}
