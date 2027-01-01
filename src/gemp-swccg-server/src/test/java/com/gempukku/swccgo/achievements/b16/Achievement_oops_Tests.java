package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Oops! (oops), Plays, 1 point, Generic.
 * Catalog wording: "Your I'll Try Spinning or The Deflector Shield Is Too Strong makes your own starfighter lost."
 * Setup in {@link SpinHarness}. Light's I'll Try Spinning loses the duel and Light's own N-1 is lost; Dark's The Deflector
 * Shield Is Too Strong loses the duel and Dark's own Droid Starfighter is lost.
 * Near miss: Light's I'll Try Spinning wins the duel (the opponent's starfighter is lost).
 */
public class Achievement_oops_Tests {
    private static final String ID = "oops";

    @Test
    public void IllTrySpinningLosingTheDuelEarnsItForLightOnly() {
        var scn = SpinHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Light 0 + 3 + 4 = 7 against Dark 6 + 2 = 8: Light's N-1 is lost.
        SpinHarness.lightSpins(scn, 0, 6);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("n1").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheDeflectorShieldLosingTheDuelEarnsItForDarkOnly() {
        var scn = SpinHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Dark 0 + 2 + 3 = 5 against Light 5 + 3 = 8: Dark's Droid Starfighter is lost.
        SpinHarness.darkSpins(scn, 0, 5);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("droid2").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WinningTheDuelEarnsNothing() {
        var scn = SpinHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Light 0 + 7 = 7 against Dark 0 + 2 = 2: Dark's Droid Starfighter is lost.
        SpinHarness.lightSpins(scn, 0, 0);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("droid").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OopsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Oops!", row.name());
        assertEquals("Your I'll Try Spinning or The Deflector Shield Is Too Strong makes your own starfighter lost.", row.description());
        assertEquals(1, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }
}
