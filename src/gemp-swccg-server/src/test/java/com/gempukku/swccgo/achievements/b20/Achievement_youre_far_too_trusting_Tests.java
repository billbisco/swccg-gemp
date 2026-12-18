package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * You're Far Too Trusting (youre-far-too-trusting), Ships and places, 5 points, Dark Side.
 * Catalog wording: "You blow away Alderaan with Commence Primary Ignition."
 * <p>
 * Played with real cards in SuperlaserTable: the Death Star orbits a Light planet system and Dark plays Commence
 * Primary Ignition (destiny 7 + Y 2 - Z 0 = 9 > 8 blows it away; destiny 6 makes 8 and misses).
 */
public class Achievement_youre_far_too_trusting_Tests {
    private static final String ID = "youre-far-too-trusting";

    @Test
    public void YoureFarTooTrustingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You're Far Too Trusting", row.name());
        assertEquals("You blow away Alderaan with Commence Primary Ignition.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BlowingAwayAlderaanWithCommencePrimaryIgnitionEarnsItForDarkOnly() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Alderaan");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.blowAway(scn, "ignition1", "alderaan");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void AShotAtAlderaanThatMissesDoesNotEarnIt() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Alderaan");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.miss(scn, "ignition1", "alderaan");

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlowingAwayDantooineInsteadDoesNotEarnIt() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Dantooine");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.blowAway(scn, "ignition1", "dantooine");

        awards.AssertNobodyEarned(ID);
    }
}
