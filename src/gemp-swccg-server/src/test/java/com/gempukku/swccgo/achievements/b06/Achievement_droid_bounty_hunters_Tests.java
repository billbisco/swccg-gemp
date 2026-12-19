package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Droid Bounty Hunters (droid-bounty-hunters), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle in which your 4-LOM and your IG-88 both take part."
 * <p>
 * 4-LOM and IG-88 ("May initiate battle and be battled") battle a Rebel Trooper at Tatooine: Marketplace. Nobody
 * draws battle destiny.
 */
public class Achievement_droid_bounty_hunters_Tests {
    private static final String ID = "droid-bounty-hunters";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("lom", "4_91");         // 4-LOM
                    put("ig88", "4_101");       // IG-88
                    put("trooper", "1_194");    // Stormtrooper
                }});
    }

    @Test
    public void DroidBountyHuntersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Droid Bounty Hunters", row.name());
        assertEquals("You win a battle in which your 4-LOM and your IG-88 both take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void FourLomAndIG88WinningABattleEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("lom"), scn.GetDSCard("ig88"), scn.GetLSCard("rebel"));

        // 4-LOM 2 + IG-88 4 = 6 against 1 (no alien/droid pair for 4-LOM's bonus).
        B06Table.darkBattlesAndWins(scn, site, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FourLomWithAStormtrooperWinningDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("lom"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));

        // 4-LOM 2 + Stormtrooper 1 = 3 against 1: IG-88 is not there.
        B06Table.darkBattlesAndWins(scn, site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
