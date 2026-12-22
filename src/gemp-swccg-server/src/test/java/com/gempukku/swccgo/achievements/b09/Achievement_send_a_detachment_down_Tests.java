package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Send A Detachment Down (send-a-detachment-down), Professions & Droids, 3 points, Generic.
 * Catalog wording: "You win a battle at a site where all your ability there comes from troopers and/or creature vehicles."
 * <p>
 * Changed by Bill 21 Dec 2026: was "You win a battle at a site with 5 or more of your troopers."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny, so power alone decides. Stormtroopers and Rebel Troopers
 * are power 1 and ability 1 each. A Dewback is a creature vehicle (ability 1/4); Admiral Motti is not a trooper
 * (ability 3).
 */
public class Achievement_send_a_detachment_down_Tests {
    private static final String ID = "send-a-detachment-down";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    for (int i = 1; i <= 2; i++)
                        put("rebel" + i, "1_28");  // Rebel Trooper, power 1
                }},
                new HashMap<>() {{
                    for (int i = 1; i <= 2; i++)
                        put("trooper" + i, "1_194"); // Stormtrooper, power 1
                    put("dewback", "7_312");         // Dewback: a creature vehicle
                    put("motti", "1_164");           // Admiral Motti: no trooper
                }});
    }

    @Test
    public void SendADetachmentDownCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Send A Detachment Down", row.name());
        assertEquals("You win a battle at a site where all your ability there comes from troopers and/or creature vehicles.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwoStormtroopersWinningEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetLSCard("rebel1"));

        // 2 against 1: Light owes 1.
        B09Table.darkBattlesAndWins(scn, site, 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoRebelTroopersWinningEarnItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetDSCard("trooper1"));

        // 2 against 1: Dark owes 1.
        B09Table.lightBattlesAndWins(scn, site, 1);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AStormtrooperAndADewbackWinningEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper1"), scn.GetDSCard("dewback"), scn.GetLSCard("rebel1"));

        // Stormtrooper 1 + Dewback 2 against 1: Light owes 2. The Dewback's ability 1/4 comes from a creature vehicle.
        B09Table.darkBattlesAndWins(scn, site, 2);

        awards.AssertEarned(scn.DS, ID);
    }

    @Test
    public void StormtroopersWinningWithAdmiralMottiDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("motti"),
                scn.GetLSCard("rebel1"));

        // 1 + 1 + 3 against 1: Light owes 4, but Admiral Motti's ability 3 does not come from a trooper.
        B09Table.darkBattlesAndWins(scn, site, 4);

        awards.AssertNobodyEarned(ID);
    }
}
