package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Move Along (move-along), Professions & Droids, 3 points, Dark Side.
 * Catalog wording: "You win a battle on Tatooine or at a desert site in which 3 or more of your sandtroopers take part."
 * <p>
 * Changed by Bill 21 Dec 2026: was "You have 3 or more sandtroopers on Tatooine." (a board check).
 * <p>
 * Dark battles a lone Rebel Trooper (power 1) without battle destiny, so power alone decides. Sandtrooper (non-unique,
 * power 2, power -1 when not on Tatooine) and Trooper Davin Felth (power 2) both carry the sandtrooper keyword; a
 * Stormtrooper does not. Sites: Tatooine: Marketplace (Dark's), Cloud City: Chasm Walkway (Light's) and the Desert
 * (a desert site, placed on Dantooine).
 */
public class Achievement_move_along_Tests {
    private static final String ID = "move-along";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper, power 1
                }},
                new HashMap<>() {{
                    put("sand1", "7_201");      // Sandtrooper
                    put("sand2", "7_201");
                    put("sand3", "7_201");
                    put("felth", "2_106");      // Trooper Davin Felth: a sandtrooper
                    put("trooper", "1_194");    // Stormtrooper: no sandtrooper
                    put("dantooine", "1_282");  // Dantooine (system)
                    put("desert", "7_281");     // Desert
                }});
    }

    @Test
    public void MoveAlongCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Move Along", row.name());
        assertEquals("You win a battle on Tatooine or at a desert site in which 3 or more of your sandtroopers take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TwoSandtroopersAndDavinFelthWinningAtMarketplaceEarnItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("sand1"), scn.GetDSCard("sand2"), scn.GetDSCard("felth"),
                scn.GetLSCard("rebel"));

        // Power 2 + 2 + 2 against 1: Light owes 5. Davin Felth is the third sandtrooper.
        B06Table.darkBattlesAndWins(scn, marketplace, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeSandtroopersWinningAtADesertSiteOffTatooineEarnIt() {
        var scn = table();
        var desert = scn.GetDSCard("desert");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // The Desert goes to Dantooine, so it is a desert site that is not on Tatooine.
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        var placements = scn.gameState().getLocationPlacement(scn.game(), desert, "Dantooine", null);
        scn.MoveLocationToTable(desert, placements.getFirst());
        assertEquals("Dantooine", desert.getPartOfSystem());
        assertTrue(desert.getBlueprint().hasKeyword(Keyword.DESERT));
        scn.MoveCardsToLocation(desert, scn.GetDSCard("sand1"), scn.GetDSCard("sand2"), scn.GetDSCard("sand3"),
                scn.GetLSCard("rebel"));

        // Off Tatooine each Sandtrooper is power 1: 3 against 1, Light owes 2.
        B06Table.darkBattlesAndWins(scn, desert, 2);

        awards.AssertEarned(scn.DS, ID);
    }

    @Test
    public void TwoSandtroopersAndAStormtrooperWinningAtMarketplaceDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("sand1"), scn.GetDSCard("sand2"), scn.GetDSCard("trooper"),
                scn.GetLSCard("rebel"));

        // Power 2 + 2 + 1 against 1: Light owes 4, but only 2 sandtroopers took part.
        B06Table.darkBattlesAndWins(scn, marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeSandtroopersWinningAtCloudCityDoNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("sand1"), scn.GetDSCard("sand2"), scn.GetDSCard("sand3"),
                scn.GetLSCard("rebel"));

        // Cloud City: Chasm Walkway is neither on Tatooine nor a desert site. 3 against 1: Light owes 2.
        B06Table.darkBattlesAndWins(scn, walkway, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeSandtroopersOnTatooineWithoutABattleDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("sand1"), scn.GetDSCard("sand2"));

        // The old board check: a third sandtrooper deployed to Tatooine is no longer enough.
        B06Table.darkDeploys(scn, scn.GetDSCard("felth"), marketplace, 3);

        awards.AssertNobodyEarned(ID);
    }
}
