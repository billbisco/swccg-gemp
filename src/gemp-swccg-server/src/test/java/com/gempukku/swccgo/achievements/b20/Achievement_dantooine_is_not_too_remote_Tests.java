package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Dantooine Is Not Too Remote (dantooine-is-not-too-remote), Ships and places, 5 points, Dark Side.
 * Catalog wording: "You blow away Dantooine with Commence Primary Ignition."
 * <p>
 * Played with real cards in SuperlaserTable: the Death Star orbits a Light planet system and Dark plays Commence
 * Primary Ignition (destiny 7 + Y 2 - Z 0 = 9 > 8 blows it away; destiny 6 makes 8 and misses).
 */
public class Achievement_dantooine_is_not_too_remote_Tests {
    private static final String ID = "dantooine-is-not-too-remote";

    @Test
    public void DantooineIsNotTooRemoteCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Dantooine Is Not Too Remote", row.name());
        assertEquals("You blow away Dantooine with Commence Primary Ignition.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BlowingAwayDantooineWithCommencePrimaryIgnitionEarnsItForDarkOnly() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Dantooine");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.blowAway(scn, "ignition1", "dantooine");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void AShotAtDantooineThatMissesDoesNotEarnIt() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Dantooine");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.miss(scn, "ignition1", "dantooine");

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlowingAwayAlderaanInsteadDoesNotEarnIt() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Alderaan");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.blowAway(scn, "ignition1", "alderaan");

        awards.AssertNobodyEarned(ID);
    }
}
