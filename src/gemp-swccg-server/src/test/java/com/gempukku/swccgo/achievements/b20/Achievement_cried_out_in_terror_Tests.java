package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Cried Out In Terror (cried-out-in-terror), Ships and places, 3 points, Light Side.
 * Catalog wording: "An opponent blows away 2 planet systems in one game."
 * <p>
 * Played with real cards in SuperlaserTable: the Death Star orbits a Light planet system and Dark plays Commence
 * Primary Ignition (destiny 7 + Y 2 - Z 0 = 9 > 8 blows it away; destiny 6 makes 8 and misses).
 * Two planets take two copies: the first copy is lost after its hit, the Death Star moves on to the second planet, and
 * the second copy fires in Dark's next control phase.
 * The player whose planets are blown away (Light) earns it.
 */
public class Achievement_cried_out_in_terror_Tests {
    private static final String ID = "cried-out-in-terror";

    @Test
    public void CriedOutInTerrorCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cried Out In Terror", row.name());
        assertEquals("An opponent blows away 2 planet systems in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DarkBlowingAwayAlderaanThenDantooineEarnsItForLightOnly() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Alderaan");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.blowAway(scn, "ignition1", "alderaan");
        awards.AssertNobodyEarned(ID);

        SuperlaserTable.orbit(scn, "Dantooine");
        SuperlaserTable.darkControl(scn);
        SuperlaserTable.blowAway(scn, "ignition2", "dantooine");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void OnePlanetAndAMissDoNotEarnIt() {
        var scn = SuperlaserTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SuperlaserTable.arm(scn, "Alderaan");
        SuperlaserTable.darkControl(scn);

        SuperlaserTable.blowAway(scn, "ignition1", "alderaan");

        SuperlaserTable.orbit(scn, "Dantooine");
        SuperlaserTable.darkControl(scn);
        SuperlaserTable.miss(scn, "ignition2", "dantooine");

        awards.AssertNobodyEarned(ID);
    }
}
