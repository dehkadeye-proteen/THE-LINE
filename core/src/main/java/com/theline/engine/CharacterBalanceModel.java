package com.theline.engine;

/**
 * Small deterministic acting model for a character crossing a moving surface.
 * It produces pose intent, not artwork: animation/rendering layers interpret it.
 */
public final class CharacterBalanceModel {
    public enum State { STEADY, BALANCING, STUMBLING, RECOVERING }

    public record Pose(State state, float lean, float armSpread,
                       float stepUrgency, float recovery) {}

    private State state = State.STEADY;
    private float recovery;
    private float filteredTilt;

    /**
     * @param surfaceTiltRadians signed surface angle
     * @param surfaceAngularVelocityRadians signed angular velocity
     * @param deltaSeconds simulation delta
     */
    public Pose update(float surfaceTiltRadians, float surfaceAngularVelocityRadians,
                       float deltaSeconds) {
        float dt = Math.max(0f, Math.min(deltaSeconds, 0.05f));
        float stimulus = surfaceTiltRadians * 1.15f + surfaceAngularVelocityRadians * 0.12f;
        filteredTilt += (stimulus - filteredTilt) * Math.min(1f, dt * 9f);
        float intensity = Math.min(1f, Math.abs(filteredTilt) / 0.48f);

        if (intensity > 0.78f) {
            state = State.STUMBLING;
            recovery = 0f;
        } else if (state == State.STUMBLING) {
            state = State.RECOVERING;
            recovery = 0f;
        } else if (state == State.RECOVERING) {
            recovery = Math.min(1f, recovery + dt * 2.4f);
            if (recovery >= 1f && intensity < 0.2f) state = State.STEADY;
        } else if (intensity > 0.12f) {
            state = State.BALANCING;
        } else {
            state = State.STEADY;
        }

        float urgency = state == State.STUMBLING ? 1f
                : state == State.BALANCING ? intensity : 0f;
        float spread = 0.12f + urgency * 0.78f;
        float lean = Math.max(-0.55f, Math.min(0.55f, -filteredTilt * 0.75f));
        float blend = state == State.RECOVERING ? recovery : 0f;
        return new Pose(state, lean * (1f - blend), spread, urgency, recovery);
    }

    public void reset() {
        state = State.STEADY;
        recovery = 0f;
        filteredTilt = 0f;
    }
}
