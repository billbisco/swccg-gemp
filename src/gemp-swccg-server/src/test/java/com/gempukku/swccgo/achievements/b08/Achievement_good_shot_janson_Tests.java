package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Good Shot, Janson! (good-shot-janson), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Power Harpoon crashes an opponent's vehicle."
 * <p>
 * Power Harpoon (3_79) on a Snowspeeder (3_69, permanent pilot, maneuver 4): "May target an AT-AT or AT-ST for
 * 1 Force. Draw destiny. Target crashes if destiny + your vehicle's maneuver > 8. Your vehicle crashes if
 * destiny = 0." Light battles Blizzard 2 (3_155) at Hoth: North Ridge (4th Marker) (3_62).
 */
public class Achievement_good_shot_janson_Tests {
    private static final String ID = "good-shot-janson";

    @Test
    public void GoodShotJansonCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Good Shot, Janson!", row.name());
        assertEquals("Your Power Harpoon crashes an opponent's vehicle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void CrashingBlizzard2EarnsItForLightOnly() {
        var scn = scenario();
        var awards = setUp(scn);

        // Destiny 5 + maneuver 4 = 9 > 8.
        lightFiresTheHarpoon(scn, 5);

        assertTrue(scn.GetDSCard("blizzard2").isCrashed());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DestinyFourEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);

        // Destiny 4 + maneuver 4 = 8, not more than 8.
        lightFiresTheHarpoon(scn, 4);

        assertFalse(scn.GetDSCard("blizzard2").isCrashed());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void CrashingYourOwnSnowspeederEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);

        // Destiny 0: the Snowspeeder crashes itself; 0 + 4 does not crash Blizzard 2.
        lightFiresTheHarpoon(scn, 0);

        assertTrue(scn.GetLSCard("snowspeeder").isCrashed());
        assertFalse(scn.GetDSCard("blizzard2").isCrashed());
        awards.AssertNobodyEarned(ID);
    }

    private static AchievementRecorder setUp(VirtualTableScenario scn) {
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        var snowspeeder = scn.GetLSCard("snowspeeder");
        scn.MoveCardsToLocation(ridge, snowspeeder, scn.GetDSCard("blizzard2"));
        scn.AttachCardsTo(snowspeeder, scn.GetLSCard("harpoon"));
        return AchievementRecorder.attach(scn);
    }

    private static void lightFiresTheHarpoon(VirtualTableScenario scn, int destiny) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("ridge"));
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("harpoon"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("blizzard2"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("ridge"), scn.GetDSCard("blizzard2").getAtLocation());
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("ridge", "3_62");
                    put("snowspeeder", "3_69");
                    put("harpoon", "3_79");
                }},
                new HashMap<>() {{
                    put("blizzard2", "3_155");
                }});
    }
}
