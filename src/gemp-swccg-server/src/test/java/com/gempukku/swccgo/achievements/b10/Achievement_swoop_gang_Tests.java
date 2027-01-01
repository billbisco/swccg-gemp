package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Swoop Gang (swoop-gang), Battle, 3 points, Dark Side.
 * Catalog wording: "You win a battle with 2 Swoop Mercenaries, each driving a swoop."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny. Flare-S Racing Swoops (7_314, power 0) driven by Swoop
 * Mercenaries (7_207, power 2, add 2 to the power of anything they drive); a swoop is open, so the driver's own power
 * counts too. For the near miss a Mercenary Pilot (112_13, power 2, also adds 2) drives the second swoop.
 */
public class Achievement_swoop_gang_Tests {
    private static final String ID = "swoop-gang";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("swoop1", "7_314");
                    put("swoop2", "7_314");
                    put("merc1", "7_207");
                    put("merc2", "7_207");
                    put("pilot", "112_13");
                }});
    }

    @Test
    public void SwoopGangCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Swoop Gang", row.name());
        assertEquals("You win a battle with 2 Swoop Mercenaries, each driving a swoop.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TwoSwoopMercenariesOnSwoopsWinningEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("swoop1"), scn.GetDSCard("swoop2"), scn.GetLSCard("rebel"));
        scn.BoardAsPilot(scn.GetDSCard("swoop1"), scn.GetDSCard("merc1"));
        scn.BoardAsPilot(scn.GetDSCard("swoop2"), scn.GetDSCard("merc2"));

        // (0 + 2 + 2) + (0 + 2 + 2) = 8 against 1: Light owes 7.
        B10Table.darkBattlesAndWins(scn, site, 7);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AMercenaryPilotOnTheSecondSwoopDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("swoop1"), scn.GetDSCard("swoop2"), scn.GetLSCard("rebel"));
        scn.BoardAsPilot(scn.GetDSCard("swoop1"), scn.GetDSCard("merc1"));
        scn.BoardAsPilot(scn.GetDSCard("swoop2"), scn.GetDSCard("pilot"));

        // (0 + 2 + 2) + (0 + 2 + 2) = 8 against 1: Light owes 7, but only one Swoop Mercenary drives.
        B10Table.darkBattlesAndWins(scn, site, 7);

        awards.AssertNobodyEarned(ID);
    }
}
