package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Send A Detachment Down (send-a-detachment-down), Battle, 3 points, Generic.
 * Catalog wording: "You win a battle at a site with 5 or more of your troopers."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny, so power alone decides. Stormtroopers and Rebel Troopers
 * are power 1 each.
 */
public class Achievement_send_a_detachment_down_Tests {
    private static final String ID = "send-a-detachment-down";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    for (int i = 1; i <= 5; i++)
                        put("rebel" + i, "1_28");  // Rebel Trooper, power 1
                }},
                new HashMap<>() {{
                    for (int i = 1; i <= 5; i++)
                        put("trooper" + i, "1_194"); // Stormtrooper, power 1
                }});
    }

    @Test
    public void SendADetachmentDownCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Send A Detachment Down", row.name());
        assertEquals("You win a battle at a site with 5 or more of your troopers.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FiveStormtroopersWinningEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"),
                scn.GetDSCard("trooper4"), scn.GetDSCard("trooper5"), scn.GetLSCard("rebel1"));

        // 5 against 1: Light owes 4.
        B09Table.darkBattlesAndWins(scn, site, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FiveRebelTroopersWinningEarnItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"),
                scn.GetLSCard("rebel4"), scn.GetLSCard("rebel5"), scn.GetDSCard("trooper1"));

        // 5 against 1: Dark owes 4.
        B09Table.lightBattlesAndWins(scn, site, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourStormtroopersWinningDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"),
                scn.GetDSCard("trooper4"), scn.GetLSCard("rebel1"));

        // 4 against 1: Light owes 3, but only 4 troopers took part.
        B09Table.darkBattlesAndWins(scn, site, 3);

        awards.AssertNobodyEarned(ID);
    }
}
