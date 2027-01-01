package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Scout Patrol (scout-patrol), People, 3 points, Generic.
 * Catalog wording: "You win a battle in which all your ability is provided by scouts."
 * <p>
 * Light: Sergeant Bruckman and Corporal Midge (scouts) battle a Stormtrooper at Cloud City: Chasm Walkway. Dark: two
 * Biker Scout Troopers (non-unique) battle a Rebel Trooper at Endor: Dense Forest. A droid has no ability, so R2-D2
 * beside the scouts does not break the row. Nobody draws battle destiny.
 */
public class Achievement_scout_patrol_Tests {
    private static final String ID = "scout-patrol";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("bruckman", "8_28");    // Sergeant Bruckman: scout
                    put("midge", "9_11");       // Corporal Midge: scout
                    put("r2", "2_14");          // R2-D2: ability 0
                    put("rebel", "1_28");       // Rebel Trooper: ability 1, no scout
                }},
                new HashMap<>() {{
                    put("forest", "8_162");     // Endor: Dense Forest (Dark)
                    put("biker1", "8_92");      // Biker Scout Trooper
                    put("biker2", "8_92");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void ScoutPatrolCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scout Patrol", row.name());
        assertEquals("You win a battle in which all your ability is provided by scouts.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwoScoutsAndADroidWinningEarnItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("bruckman"), scn.GetLSCard("midge"), scn.GetLSCard("r2"), scn.GetDSCard("trooper"));

        // Bruckman 2 + Midge 2 + R2-D2 1 = 5 against 1.
        B06Table.lightBattlesAndWins(scn, walkway, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoBikerScoutsWinningEarnItForDarkOnly() {
        var scn = table();
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetDSCard("biker1"), scn.GetDSCard("biker2"), scn.GetLSCard("rebel"));

        // Biker Scout Troopers 1 + 1 at a forest site = 2 against 1.
        B06Table.darkBattlesAndWins(scn, forest, 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AScoutAndARebelTrooperWinningDoNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("bruckman"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // Bruckman 2 + Rebel Trooper 1 = 3 against 1, but the Rebel Trooper's ability is no scout's.
        B06Table.lightBattlesAndWins(scn, walkway, 2);

        awards.AssertNobodyEarned(ID);
    }
}
