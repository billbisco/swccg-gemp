package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Into The Trenches (into-the-trenches), People, 3 points, Light Side.
 * Catalog wording: "You win a battle on Hoth in which 3 or more of your Echo Base troopers take part."
 * <p>
 * Echo Base Troopers battle a Snowtrooper at Hoth: Echo Corridor. Echo Base Trooper is non-unique. Nobody draws
 * battle destiny.
 */
public class Achievement_into_the_trenches_Tests {
    private static final String ID = "into-the-trenches";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("corridor", "3_58");    // Hoth: Echo Corridor (Light)
                    put("echo1", "3_6");        // Echo Base Trooper
                    put("echo2", "3_6");
                    put("echo3", "3_6");
                    put("rebel", "1_28");       // Rebel Trooper: a trooper, but no Echo Base trooper
                }},
                new HashMap<>() {{
                    put("snowtrooper", "3_91");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void IntoTheTrenchesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Into The Trenches", row.name());
        assertEquals("You win a battle on Hoth in which 3 or more of your Echo Base troopers take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ThreeEchoBaseTroopersWinningOnHothEarnItForLightOnly() {
        var scn = table();
        var corridor = scn.GetLSCard("corridor");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("echo1"), scn.GetLSCard("echo2"), scn.GetLSCard("echo3"), scn.GetDSCard("snowtrooper"));

        // Echo Base Troopers 2 + 2 + 2 = 6 against the Snowtrooper's 2.
        B06Table.lightBattlesAndWins(scn, corridor, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoEchoBaseTroopersAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var corridor = scn.GetLSCard("corridor");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("echo1"), scn.GetLSCard("echo2"), scn.GetLSCard("rebel"), scn.GetDSCard("snowtrooper"));

        // 2 + 2 + 1 = 5 against 2.
        B06Table.lightBattlesAndWins(scn, corridor, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeEchoBaseTroopersWinningAwayFromHothDoNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("echo1"), scn.GetLSCard("echo2"), scn.GetLSCard("echo3"), scn.GetDSCard("trooper"));

        // At Cloud City: Chasm Walkway each Echo Base Trooper is power -1: 1 + 1 + 1 = 3 against the Stormtrooper's 1.
        B06Table.lightBattlesAndWins(scn, walkway, 2);

        awards.AssertNobodyEarned(ID);
    }
}
