package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Gamorrean Guards (gamorrean-guards), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle in which 2 or more of your Gamorreans armed with Gamorrean Axes take part."
 * <p>
 * Gamorrean Guards battle a Rebel Trooper at Tatooine: Marketplace. Both sides pass battle destiny, so power
 * alone decides.
 */
public class Achievement_gamorrean_guards_Tests {
    private static final String ID = "gamorrean-guards";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");     // Rebel Trooper (Premiere), power 1
                }},
                new HashMap<>() {{
                    put("guard1", "6_105");     // Gamorrean Guard (Jabba's Palace), power 4
                    put("guard2", "6_105");
                    put("ax1", "6_177");     // Gamorrean Ax (Jabba's Palace): adds 1 to power
                    put("ax2", "6_177");
                }});
    }

    @Test
    public void GamorreanGuardsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gamorrean Guards", row.name());
        assertEquals("You win a battle in which 2 or more of your Gamorreans armed with Gamorrean Axes take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TwoGamorreansWithAxesWinningEarnItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var guard1 = scn.GetDSCard("guard1");
        var guard2 = scn.GetDSCard("guard2");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, guard1, guard2, scn.GetLSCard("rebel"));
        scn.AttachCardsTo(guard1, scn.GetDSCard("ax1"));
        scn.AttachCardsTo(guard2, scn.GetDSCard("ax2"));
        assertEquals(5, scn.GetPower(guard1));

        // 5 + 5 = 10 against 1: Light owes 9.
        B04Table.darkBattlesAndWins(scn, site, 9);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OneGamorreanWithAnAxDoesNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        var guard1 = scn.GetDSCard("guard1");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, guard1, scn.GetDSCard("guard2"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(guard1, scn.GetDSCard("ax1"));

        // 5 + 4 = 9 against 1, but only one Gamorrean is armed with a Gamorrean Ax: Light owes 8.
        B04Table.darkBattlesAndWins(scn, site, 8);

        awards.AssertNobodyEarned(ID);
    }
}
