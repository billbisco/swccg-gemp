package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Blizzard Force (blizzard-force), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle on Hoth in which 3 or more of your snowtroopers take part."
 * <p>
 * Snowtroopers battle a Rebel Trooper at Hoth: Echo Corridor. Snowtrooper is non-unique. Nobody draws battle destiny.
 */
public class Achievement_blizzard_force_Tests {
    private static final String ID = "blizzard-force";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("corridor", "3_58");    // Hoth: Echo Corridor (Light)
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("snow1", "3_91");       // Snowtrooper
                    put("snow2", "3_91");
                    put("snow3", "3_91");
                    put("trooper", "1_194");    // Stormtrooper: no snowtrooper
                }});
    }

    @Test
    public void BlizzardForceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Blizzard Force", row.name());
        assertEquals("You win a battle on Hoth in which 3 or more of your snowtroopers take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThreeSnowtroopersWinningOnHothEarnItForDarkOnly() {
        var scn = table();
        var corridor = scn.GetLSCard("corridor");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("snow1"), scn.GetDSCard("snow2"), scn.GetDSCard("snow3"), scn.GetLSCard("rebel"));

        // Snowtroopers 2 + 2 + 2 = 6 against 1.
        B06Table.darkBattlesAndWins(scn, corridor, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoSnowtroopersAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var corridor = scn.GetLSCard("corridor");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("snow1"), scn.GetDSCard("snow2"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));

        // 2 + 2 + 1 = 5 against 1.
        B06Table.darkBattlesAndWins(scn, corridor, 4);

        awards.AssertNobodyEarned(ID);
    }
}
