package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Help You I Can, Yes (help-you-i-can-yes), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Yoda at Dagobah: Yoda's Hut reduces attrition against you at another location."
 * <p>
 * Dagobah: Yoda's Hut (4_89; light side: "If Yoda here, once per turn, may subtract 2 from attrition against you at
 * another location.") with Yoda (4_2) there. Darth Vader (1_168) battles a Rebel Trooper (1_28) at Dark's Marketplace.
 * Dark draws a battle destiny of 2, +1 from Vader ("adds 1 to each of your battle destiny draws"): attrition 3 against
 * Light. Light draws a 0.
 */
public class Achievement_help_you_i_can_yes_Tests {
    private static final String ID = "help-you-i-can-yes";

    private static VirtualTableScenario battleAtTheMarketplace() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("hut", "4_89");
                    put("yoda", "4_2");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }});
        scn.StartGame();
        var hut = scn.GetLSCard("hut");
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, scn.GetLSCard("yoda"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(0);
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }

    @Test
    public void HelpYouICanCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Help You I Can, Yes", row.name());
        assertEquals("Your Yoda at Dagobah: Yoda's Hut reduces attrition against you at another location.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void YodasHutReducingAttritionEarnsItForLightOnly() {
        var scn = battleAtTheMarketplace();
        var awards = AchievementRecorder.attach(scn);
        assertEquals(3, scn.GetUnpaidLSAttrition());

        scn.LSUseCardAction(scn.GetLSCard("hut"), "Reduce attrition");
        scn.PassAllResponses();

        // 3 - 2 = 1.
        assertEquals(1, scn.GetUnpaidLSAttrition());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void PassingTheHutDoesNotEarnIt() {
        var scn = battleAtTheMarketplace();
        var awards = AchievementRecorder.attach(scn);

        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");

        assertEquals(3, scn.GetUnpaidLSAttrition());
        awards.AssertNobodyEarned(ID);
    }
}
