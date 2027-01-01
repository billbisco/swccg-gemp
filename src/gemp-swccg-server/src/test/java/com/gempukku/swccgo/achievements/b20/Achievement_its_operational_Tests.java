package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * It's Operational! (its-operational), Force, 3 points, Dark Side.
 * Catalog wording: "An opponent loses 3 or more Force at once to your That Thing's Operational."
 * <p>
 * Played with real cards in OperationalTable: Death Star II orbits Tatooine and Dark uses That Thing's Operational
 * in its control phase. X = 2 plus the related battleground sites Dark occupies: 1 site makes 3, none makes 2.
 * Changed by Bill 21 Dec 2026: 3 or more (was 4), and 3 points (was 5).
 */
public class Achievement_its_operational_Tests {
    private static final String ID = "its-operational";

    @Test
    public void ItsOperationalCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It's Operational!", row.name());
        assertEquals("An opponent loses 3 or more Force at once to your That Thing's Operational.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LightLosingThreeAtOnceEarnsItForDarkOnly() {
        var scn = OperationalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        OperationalTable.ready(scn, 1);

        // 2 + 1 occupied battleground site = 3.
        OperationalTable.makeLightLose(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void LightLosingTwoDoesNotEarnIt() {
        var scn = OperationalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        OperationalTable.ready(scn, 0);

        // 2 + no occupied battleground site = 2.
        OperationalTable.makeLightLose(scn, 2);

        awards.AssertNobodyEarned(ID);
    }
}
