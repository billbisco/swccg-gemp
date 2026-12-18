package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * An Effective Demonstration (an-effective-demonstration), Ships and places, 1 points, Light Side.
 * Catalog wording: "An opponent blows away Dantooine."
 * <p>
 * Played with real cards in SuperlaserTable: the Death Star orbits a Light planet system and Dark plays Commence
 * Primary Ignition (destiny 7 + Y 2 - Z 0 = 9 > 8 blows it away; destiny 6 makes 8 and misses).
 * The player whose Dantooine is blown away (Light) earns it.
 */
public class Achievement_an_effective_demonstration_Tests {
    private static final String ID = "an-effective-demonstration";

    @Test
    public void AnEffectiveDemonstrationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("An Effective Demonstration", row.name());
        assertEquals("An opponent blows away Dantooine.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DarkBlowingAwayDantooineEarnsItForLightOnly() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Dantooine");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.blowAway(scn, "ignition1", "dantooine");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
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
    public void AlderaanBlownAwayInsteadDoesNotEarnIt() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Alderaan");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.blowAway(scn, "ignition1", "alderaan");

        awards.AssertNobodyEarned(ID);
    }
}
