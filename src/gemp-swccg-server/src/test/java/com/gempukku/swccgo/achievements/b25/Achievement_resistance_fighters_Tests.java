package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Resistance Fighters (resistance-fighters), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Dresselian Commandos on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there
 * from hand, which is when the board is checked.
 */
public class Achievement_resistance_fighters_Tests {
    private static final String ID = "resistance-fighters";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("commando1", "8_9"); // Dresselian Commando
                    put("commando2", "8_9"); // Dresselian Commando
                    put("commando3", "8_9"); // Dresselian Commando
                    put("orrimaarko", "8_23"); // Orrimaarko (Dresselian, not a Dresselian Commando)
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }});
    }

    @Test
    public void ResistanceFightersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Resistance Fighters", row.name());
        assertEquals("You have 3 or more Dresselian Commandos on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AThirdDresselianCommandoEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("commando1"), scn.GetLSCard("commando2"));
        awards.AssertNobodyEarned(ID);

        // 2 Dresselian Commandos on table; the 3rd is deployed.
        B25Table.lightDeploys(scn, scn.GetLSCard("commando3"), marketplace, 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoDresselianCommandosAndOrrimaarkoDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("commando1"), scn.GetLSCard("commando2"));
        awards.AssertNobodyEarned(ID);

        // Orrimaarko is a Dresselian, but not a Dresselian Commando: 2 Commandos only.
        B25Table.lightDeploys(scn, scn.GetLSCard("orrimaarko"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }
}
