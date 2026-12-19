package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Begin Landing Your Troops (begin-landing-your-troops), Battle, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a site with 2 or more of your piloted AATs."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny. Armored Attack Tank (14_121) is power 5 when piloted;
 * Battle Droid Pilot (14_74) adds 2 to the power of anything he pilots. Light defends with Rebel Troopers (power 1).
 */
public class Achievement_begin_landing_your_troops_Tests {
    private static final String ID = "begin-landing-your-troops";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("rebel1", "1_28");    // Rebel Trooper, power 1
                    put("chewie", "2_3");     // Chewbacca, power 6
                }},
                new HashMap<>() {{
                    put("aat1", "14_121");    // Armored Attack Tank
                    put("aat2", "14_121");
                    put("pilot1", "14_74");   // Battle Droid Pilot
                    put("pilot2", "14_74");
                }});
    }

    @Test
    public void BeginLandingYourTroopsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Begin Landing Your Troops", row.name());
        assertEquals("You win a battle at a site with 2 or more of your piloted AATs.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TwoPilotedAatsWinningEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("aat1"), scn.GetDSCard("aat2"), scn.GetLSCard("chewie"));
        scn.BoardAsPilot(scn.GetDSCard("aat1"), scn.GetDSCard("pilot1"));
        scn.BoardAsPilot(scn.GetDSCard("aat2"), scn.GetDSCard("pilot2"));

        // (5 + 2) + (5 + 2) = 14 against Chewbacca's 6: Light owes 8.
        B10Table.darkBattlesAndWins(scn, site, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OnePilotedAndOneEmptyAatWinningDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("aat1"), scn.GetDSCard("aat2"), scn.GetLSCard("rebel1"));
        scn.BoardAsPilot(scn.GetDSCard("aat1"), scn.GetDSCard("pilot1"));

        // Only the piloted AAT has power: 5 + 2 = 7 against 1, Light owes 6.
        B10Table.darkBattlesAndWins(scn, site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
