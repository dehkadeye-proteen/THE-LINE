package com.theline.engine;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedStepClockTest {
    @Test public void accumulatesFractionalFrames() {
        FixedStepClock clock = new FixedStepClock(1f / 60f, 5);
        final int[] calls = {0};
        assertEquals(0, clock.advance(1f / 120f, dt -> calls[0]++));
        assertEquals(1, clock.advance(1f / 120f, dt -> calls[0]++));
        assertEquals(1, calls[0]);
    }

    @Test public void capsCatchUpWork() {
        FixedStepClock clock = new FixedStepClock(1f / 60f, 4);
        int steps = clock.advance(1f, dt -> {});
        assertTrue(steps <= 4);
    }
}
