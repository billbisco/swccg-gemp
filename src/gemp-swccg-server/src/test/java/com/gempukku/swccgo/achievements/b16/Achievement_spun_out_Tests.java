package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Spun Out (spun-out), Plays, 1 point, Generic.
 * Catalog wording: "Your starfighter is lost to an opponent's I'll Try Spinning or The Deflector Shield Is Too Strong."
 * Setup in {@link SpinHarness}. Light's I'll Try Spinning makes Dark's Droid Starfighter lost (Dark earns it); Dark's The
 * Deflector Shield Is Too Strong makes Light's X-wing lost (Light earns it).
 * Near miss: Light's own I'll Try Spinning loses the duel and Light's N-1 is lost (that is Oops!, not this row).
 */
public class Achievement_spun_out_Tests {
    private static final String ID = "spun-out";

    @Test
    public void DroidStarfighterLostToIllTrySpinningEarnsItForDarkOnly() {
        var scn = SpinHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Light 0 + 3 + 4 = 7 against Dark 0 + 2 = 2: the Droid Starfighter is lost.
        SpinHarness.lightSpins(scn, 0, 0);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("droid").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void XwingLostToTheDeflectorShieldEarnsItForLightOnly() {
        var scn = SpinHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Dark 0 + 2 + 3 = 5 against Light 0 + 3 = 3: the X-wing is lost.
        SpinHarness.darkSpins(scn, 0, 0);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("xwing").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingYourOwnDuelEarnsNothing() {
        var scn = SpinHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Light 0 + 7 = 7 against Dark 6 + 2 = 8: Light's own N-1 is lost.
        SpinHarness.lightSpins(scn, 0, 6);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("n1").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SpunOutCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Spun Out", row.name());
        assertEquals("Your starfighter is lost to an opponent's I'll Try Spinning or The Deflector Shield Is Too Strong.", row.description());
        assertEquals(1, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }
}
