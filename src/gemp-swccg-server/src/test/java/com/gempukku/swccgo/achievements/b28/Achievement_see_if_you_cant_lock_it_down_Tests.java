package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * See If You Can't Lock It Down (see-if-you-cant-lock-it-down), People, 3 points, Generic.
 * Catalog wording: "You win a battle in which you have 2 or more droids aboard your starships or vehicles there (both may
 * be aboard the same one)."
 * <p>
 * At Kashyyyk: Dark's Imperial-Class Star Destroyer (1_302) carries R5-A2 (A New Hope) and R4-M9 (Premiere) as
 * passengers against Light's X-wing (1_146); Light's Mon Calamari Star Cruiser (9_79) carries R5-D4 (A New Hope) and
 * R2-X2 (Premiere) against Dark's TIE Fighter (1_304). Nobody draws battle destiny.
 */
public class Achievement_see_if_you_cant_lock_it_down_Tests {
    private static final String ID = "see-if-you-cant-lock-it-down";

    private static VirtualTableScenario table() {
        var scn = ShipTable.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146", "cruiser", "9_79", "r5d4", "2_15", "r2x2", "1_24"),
                Map.of("destroyer", "1_302", "tie", "1_304", "r5a2", "2_101", "r4m9", "1_193"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void SeeIfYouCantLockItDownCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("See If You Can't Lock It Down", row.name());
        assertEquals("You win a battle in which you have 2 or more droids aboard your starships or vehicles there (both may be aboard the same one).", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void StarDestroyerWithTwoDroidsAboardWinningEarnsItForDarkOnly() {
        var scn = table();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("r5a2"), scn.GetDSCard("r4m9"));

        // The Star Destroyer's power is 6 more than the X-wing's.
        ShipTable.darkWinsBattle(scn, kashyyyk, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void StarCruiserWithTwoDroidsAboardWinningEarnsItForLightOnly() {
        var scn = table();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser"), scn.GetDSCard("tie"));
        scn.BoardAsPassenger(scn.GetLSCard("cruiser"), scn.GetLSCard("r5d4"), scn.GetLSCard("r2x2"));

        // The Star Cruiser's power is 7 more than the TIE Fighter's.
        ShipTable.lightWinsBattle(scn, kashyyyk, 7);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void StarDestroyerWithOneDroidAboardWinningDoesNotEarnIt() {
        var scn = table();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("r5a2"));
        // The second droid waits on Tatooine.
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("r4m9"));

        // The Star Destroyer's power is 6 more than the X-wing's.
        ShipTable.darkWinsBattle(scn, kashyyyk, 6);

        awards.AssertNobodyEarned(ID);
    }
}
