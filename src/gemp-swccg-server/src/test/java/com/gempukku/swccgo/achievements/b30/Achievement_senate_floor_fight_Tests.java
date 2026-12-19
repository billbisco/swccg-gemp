package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Senate Floor Fight (senate-floor-fight), Ships and places, 3 points, Generic.
 * Catalog wording: "You win a battle at Coruscant: Galactic Senate."
 * <p>
 * Coruscant: Galactic Senate (12_167; both sides: "During battles here, a character's power is equal to that
 * character's politics."). Lott Dod (12_110, politics 4) against Tendau Bendon (12_32, politics 2); Senator Palpatine
 * (12_29, politics 4) against Aks Moe (12_97, politics 3). Nobody draws battle destiny.
 */
public class Achievement_senate_floor_fight_Tests {
    private static final String ID = "senate-floor-fight";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("tendau", "12_32");
                    put("palpatine", "12_29");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("senate", "12_167");
                    put("lottDod", "12_110");
                    put("aksMoe", "12_97");
                    put("vader", "1_168");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        return scn;
    }

    @Test
    public void SenateFloorFightCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Senate Floor Fight", row.name());
        assertEquals("You win a battle at Coruscant: Galactic Senate.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LottDodWinningOnTheSenateFloorEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var senate = scn.GetDSCard("senate");
        scn.MoveCardsToLocation(senate, scn.GetDSCard("lottDod"), scn.GetLSCard("tendau"));

        // Politics 4 against 2: Light owes 2.
        B30Table.darkBattlesAndWins(scn, senate, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PalpatineWinningOnTheSenateFloorEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var senate = scn.GetDSCard("senate");
        scn.MoveCardsToLocation(senate, scn.GetLSCard("palpatine"), scn.GetDSCard("aksMoe"));

        // Politics 4 against 3: Dark owes 1.
        B30Table.lightBattlesAndWins(scn, senate, 1);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WinningAtTheMarketplaceDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("vader"), scn.GetLSCard("rebel"));

        B30Table.darkBattlesAndWins(scn, marketplace, 5);

        awards.AssertNobodyEarned(ID);
    }
}
