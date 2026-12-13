package com.gempukku.swccgo.achievements;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AchievementSwitchTests {
    @After
    public void backToConfig() {
        AchievementSwitch.override(null);
    }

    @Test
    public void missingOrBlankSettingIsOn() {
        assertTrue(AchievementSwitch.parse(null));
        assertTrue(AchievementSwitch.parse(""));
        assertTrue(AchievementSwitch.parse("true"));
    }

    @Test
    public void falseInAnyCaseIsOff() {
        assertFalse(AchievementSwitch.parse("false"));
        assertFalse(AchievementSwitch.parse(" FALSE "));
    }

    @Test
    public void theShippedConfigIsOn() {
        assertTrue(AchievementSwitch.enabled());
    }

    @Test
    public void anOverrideWinsUntilCleared() {
        AchievementSwitch.override(false);
        assertFalse(AchievementSwitch.enabled());
        AchievementSwitch.override(null);
        assertTrue(AchievementSwitch.enabled());
    }
}
