package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Now Witness The Firepower (now-witness-the-firepower), Ships and places, 10 points, Dark Side.
 * Catalog wording: "You blow away 2 planet systems in one game."
 * <p>
 * Played with real cards in SuperlaserTable: the Death Star orbits a Light planet system and Dark plays Commence
 * Primary Ignition (destiny 7 + Y 2 - Z 0 = 9 > 8 blows it away; destiny 6 makes 8 and misses).
 * Two planets take two copies: the first copy is lost after its hit, the Death Star moves on to the second planet, and
 * the second copy fires in Dark's next control phase.
 */
public class Achievement_now_witness_the_firepower_Tests {
    private static final String ID = "now-witness-the-firepower";

    @Test
    public void NowWitnessTheFirepowerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Now Witness The Firepower", row.name());
        assertEquals("You blow away 2 planet systems in one game.", row.description());
        assertEquals(10, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BlowingAwayAlderaanThenDantooineEarnsItForDarkOnly() {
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

        awards.AssertEarned(scn.DS, ID);
        assertEquals("2", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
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
