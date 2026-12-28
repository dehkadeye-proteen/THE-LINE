package com.theline.engine;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterBalanceModelTest {
    @Test public void respondsToBridgeTiltAndRecovers() {
        CharacterBalanceModel model = new CharacterBalanceModel();
        CharacterBalanceModel.Pose pose = model.update(0.5f, 0f, 1f / 30f);
        assertNotEquals(CharacterBalanceModel.State.STEADY, pose.state());
        assertTrue(pose.armSpread() > 0.12f);

        for (int i = 0; i < 80; i++) pose = model.update(0f, 0f, 1f / 30f);
        assertEquals(CharacterBalanceModel.State.STEADY, pose.state());
    }
}
