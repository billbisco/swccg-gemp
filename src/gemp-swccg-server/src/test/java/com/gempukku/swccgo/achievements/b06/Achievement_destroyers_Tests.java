package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Destroyers! (destroyers), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more destroyer droids in one battle."
 * <p>
 * The row asks only that the destroyer droids are in the battle, not who starts or wins it. Dark's destroyer droids
 * and a Stormtrooper battle a Rebel Trooper at Tatooine: Marketplace; in the second test Light starts the battle
 * against them. Nobody draws battle destiny (the destroyer droids' own draw is declined).
 */
public class Achievement_destroyers_Tests {
    private static final String ID = "destroyers";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("destroyer1", "12_104");    // Destroyer Droid
                    put("destroyer2", "12_104");
                    put("p60", "12_115");           // P-60, a unique destroyer droid
                    put("trooper", "1_194");        // Stormtrooper: presence to start the battle
                }});
    }

    @Test
    public void DestroyersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Destroyers!", row.name());
        assertEquals("You have 3 or more destroyer droids in one battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThreeDestroyerDroidsInADarkBattleEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("destroyer1"), scn.GetDSCard("destroyer2"), scn.GetDSCard("p60"),
                scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));

        // Destroyer Droids 3 + 3 + P-60 3 + Stormtrooper 1 = 10 against 1.
        B06Table.darkBattlesAndWins(scn, site, 9);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeDestroyerDroidsDefendingALightBattleEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("destroyer1"), scn.GetDSCard("destroyer2"), scn.GetDSCard("p60"),
                scn.GetLSCard("rebel"));

        // Light's Rebel Trooper 1 against 3 + 3 + 3 = 9: Light loses and owes 8.
        B06Table.lightBattlesAndLoses(scn, site, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoDestroyerDroidsInABattleDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("destroyer1"), scn.GetDSCard("destroyer2"), scn.GetDSCard("trooper"),
                scn.GetLSCard("rebel"));
        // P-60 waits elsewhere: on table, but not in the battle.
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("p60"));

        // 3 + 3 + 1 = 7 against 1.
        B06Table.darkBattlesAndWins(scn, site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
