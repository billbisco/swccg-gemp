package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.achievements.BattleDamageAwards;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Dealt-damage rows for the watch scenario, in the order BattleDamageAwards returns them. */
public class BattleDamageWatchTests {
    @Test
    public void thirtyDamageEarnsTheThreeDealtRows() {
        assertEquals(List.of(BattleDamageAwards.GOT_HIM, BattleDamageAwards.I_HAVE_YOU_NOW, BattleDamageAwards.INTENSIFY),
                BattleDamageWatch.dealtIds(30f));
    }

    @Test
    public void nineDamageEarnsNothing() {
        assertTrue(BattleDamageWatch.dealtIds(9f).isEmpty());
    }

    @Test
    public void tenDamageEarnsOnlyGotHim() {
        assertEquals(List.of(BattleDamageAwards.GOT_HIM), BattleDamageWatch.dealtIds(10f));
    }

    @Test
    public void twentyDamageEarnsGotHimThenIHaveYouNow() {
        assertEquals(List.of(BattleDamageAwards.GOT_HIM, BattleDamageAwards.I_HAVE_YOU_NOW),
                BattleDamageWatch.dealtIds(20f));
    }
}
