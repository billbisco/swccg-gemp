package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Loaded Cube (loaded-cube), People, 3 points, Dark Side.
 * Catalog wording: "Your Watto's Chance Cube comes up even and adds two battle destiny."
 * <p>
 * Watto's Chance Cube (Tatooine, Used Interrupt): "If Watto is in a battle at a site, draw destiny. If destiny is odd,
 * your total battle destiny = 0 this battle. If destiny is even, add two battle destiny." Dark's Watto battles a Rebel
 * Trooper at Dark's Tatooine: Marketplace and Dark plays the Cube in the weapons segment.
 */
public class Achievement_loaded_cube_Tests {
    private static final String ID = "loaded-cube";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("watto", "11_65");      // Watto
                    put("cube", "11_90");       // Watto's Chance Cube
                }});
    }

    @Test
    public void LoadedCubeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Loaded Cube", row.name());
        assertEquals("Your Watto's Chance Cube comes up even and adds two battle destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("People", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark battles at the Marketplace with Watto and plays the Cube; its destiny is {@code destiny}. */
    private static void wattoRollsTheCube(VirtualTableScenario scn, int destiny) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel"), scn.GetDSCard("watto"));
        scn.MoveCardsToDSHand(scn.GetDSCard("cube"));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(marketplace);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("cube"), "Draw destiny");
        scn.PassAllResponses();
    }

    @Test
    public void AnEvenCubeEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        wattoRollsTheCube(scn, 2);
        // 2 is even: Watto (ability 2, no battle destiny of his own) draws two battle destiny.
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(true);
        assertEquals(2, scn.GetDSBattleDestinyCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void AnOddCubeDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 3 is odd: Dark's total battle destiny is 0 this battle instead.
        wattoRollsTheCube(scn, 3);

        awards.AssertNobodyEarned(ID);
    }
}
