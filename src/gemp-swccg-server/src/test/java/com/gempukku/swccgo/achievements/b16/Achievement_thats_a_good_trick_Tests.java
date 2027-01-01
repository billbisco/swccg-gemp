package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * That's A Good Trick (thats-a-good-trick), Plays, 3 points, Generic.
 * Catalog wording: "Your I'll Try Spinning or The Deflector Shield Is Too Strong makes an opponent's starfighter lost."
 * Setup in {@link SpinHarness}. Light's I'll Try Spinning wins the duel and Dark's Droid Starfighter is lost; Dark's The
 * Deflector Shield Is Too Strong wins the duel and Light's X-wing is lost.
 * Near miss: the totals tie, so nothing is lost.
 */
public class Achievement_thats_a_good_trick_Tests {
    private static final String ID = "thats-a-good-trick";

    @Test
    public void IllTrySpinningWinningTheDuelEarnsItForLightOnly() {
        var scn = SpinHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Light 0 + 3 + 4 = 7 against Dark 0 + 2 = 2: the Droid Starfighter is lost.
        SpinHarness.lightSpins(scn, 0, 0);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("droid").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheDeflectorShieldWinningTheDuelEarnsItForDarkOnly() {
        var scn = SpinHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Dark 0 + 2 + 3 = 5 against Light 0 + 3 = 3: the X-wing is lost.
        SpinHarness.darkSpins(scn, 0, 0);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("xwing").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ATiedDuelEarnsNothing() {
        var scn = SpinHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Light 0 + 7 = 7 against Dark 5 + 2 = 7: no result.
        SpinHarness.lightSpins(scn, 0, 5);

        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("droid").getZone());
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("n1").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThatsAGoodTrickCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("That's A Good Trick", row.name());
        assertEquals("Your I'll Try Spinning or The Deflector Shield Is Too Strong makes an opponent's starfighter lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }
}
