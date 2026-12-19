package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Gungans No Die'n Without A Fight (gungans-no-dien-without-a-fight), People, 3 points, Light Side.
 * Catalog wording: "You win a battle in which all your characters are Gungans."
 * <p>
 * Gungan Warriors (power 2) battle a Stormtrooper at Tatooine: Marketplace. Their own battle destiny draw is declined.
 */
public class Achievement_gungans_no_dien_without_a_fight_Tests {
    private static final String ID = "gungans-no-dien-without-a-fight";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("warrior1", "12_007");
                    put("warrior2", "12_007");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void GungansNoDienWithoutAFightCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gungans No Die'n Without A Fight", row.name());
        assertEquals("You win a battle in which all your characters are Gungans.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TwoGunganWarriorsWinningABattleEarnItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("warrior1"), scn.GetLSCard("warrior2"), scn.GetDSCard("trooper"));

        // 2 + 2 = 4 against 1. Dark owes 3.
        B01Table.lightBattlesAndWins(scn, site, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AGunganAndARebelTrooperWinningDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("warrior1"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // 2 + 1 = 3 against 1. Dark owes 2.
        B01Table.lightBattlesAndWins(scn, site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
