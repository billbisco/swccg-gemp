package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Well-earned Command (well-earned-command), Battle, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a site with Well-earned Command on your participating general or commander."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny. Well-earned Command sits on General Veers.
 */
public class Achievement_well_earned_command_Tests {
    private static final String ID = "well-earned-command";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper, power 1
                }},
                new HashMap<>() {{
                    put("veers", "3_87");       // General Veers
                    put("command", "8_133");    // Well-earned Command
                    put("trooper", "1_194");    // Stormtrooper, power 1
                    put("trooper2", "1_194");
                }});
    }

    @Test
    public void WellEarnedCommandCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Well-earned Command", row.name());
        assertEquals("You win a battle at a site with Well-earned Command on your participating general or commander.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void VeersWithWellEarnedCommandWinningEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var veers = scn.GetDSCard("veers");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, veers, scn.GetLSCard("rebel"));
        scn.AttachCardsTo(veers, scn.GetDSCard("command"));

        // Veers is power 3 against the Rebel Trooper's 1: Light owes 2.
        B09Table.darkBattlesAndWins(scn, site, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WinningWhileVeersAndHisCommandStayOutOfTheBattleDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var veers = scn.GetDSCard("veers");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), veers);
        scn.AttachCardsTo(veers, scn.GetDSCard("command"));

        // Two Stormtroopers against the Rebel Trooper: 2 against 1, Light owes 1. Veers is at Cloud City.
        B09Table.darkBattlesAndWins(scn, site, 1);

        awards.AssertNobodyEarned(ID);
    }
}
