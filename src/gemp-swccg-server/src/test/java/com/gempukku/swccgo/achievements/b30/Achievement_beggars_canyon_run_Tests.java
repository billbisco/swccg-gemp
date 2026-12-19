package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Beggar's Canyon Run (beggars-canyon-run), Ships and places, 3 points, Light Side.
 * Catalog wording: "You Force drain at Tatooine: Beggar's Canyon while you control it with a T-16."
 * <p>
 * Tatooine: Beggar's Canyon (7_130, one icon a side; light side: "T-16s deploy free (and are power +2) here. If you
 * control with a T-16, Force drain +1 here."). Incom T-16 Skyhopper (2_75) has a permanent pilot, so it holds the site
 * alone. A Rebel Trooper (1_28) holds it without a T-16; a Stormtrooper (1_194) holds it for Dark.
 */
public class Achievement_beggars_canyon_run_Tests {
    private static final String ID = "beggars-canyon-run";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("canyon", "7_130");
                    put("t16", "2_75");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("canyon"));
        return scn;
    }

    @Test
    public void BeggarsCanyonRunCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Beggar's Canyon Run", row.name());
        assertEquals("You Force drain at Tatooine: Beggar's Canyon while you control it with a T-16.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DrainingWithAT16ThereEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var canyon = scn.GetLSCard("canyon");
        scn.MoveCardsToLocation(canyon, scn.GetLSCard("t16"));
        scn.SkipToLSTurn(Phase.CONTROL);

        // One Dark Side icon, +1 for controlling with a T-16: a drain of 2.
        B30Table.lightDrains(scn, canyon, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DrainingWithARebelTrooperDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var canyon = scn.GetLSCard("canyon");
        scn.MoveCardsToLocation(canyon, scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);

        B30Table.lightDrains(scn, canyon, 1);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DarkDrainingThereDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var canyon = scn.GetLSCard("canyon");
        scn.MoveCardsToLocation(canyon, scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);

        B30Table.darkDrains(scn, canyon, 1);

        awards.AssertNobodyEarned(ID);
    }
}
