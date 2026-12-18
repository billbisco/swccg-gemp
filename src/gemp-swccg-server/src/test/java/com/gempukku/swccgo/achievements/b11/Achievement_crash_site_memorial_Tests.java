package com.gempukku.swccgo.achievements.b11;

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
 * Crash Site Memorial (crash-site-memorial), Ships and places, 3 points, Light Side.
 * Catalog wording: "You have 3 or more cards stacked on your Crash Site Memorial at once."
 * <p>
 * Crash Site Memorial (1_45): "If you just lost a vehicle, droid, weapon, or device, may stack it here." Light's
 * R4-E1 (Arfour-Eeone) (1_25, power 1, forfeit 3) and a Rebel Trooper (1_28) are at Hoth: North Ridge (4th Marker)
 * (3_62) against Dark's General Veers (3_87, power 3, +1 at a Hoth site). Dark battles with no battle destiny: Light owes 2, forfeits R4-E1 and stacks it.
 * Earlier stacked cards are other R4-E1 copies, put there first.
 */
public class Achievement_crash_site_memorial_Tests {
    private static final String ID = "crash-site-memorial";

    @Test
    public void CrashSiteMemorialCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Crash Site Memorial", row.name());
        assertEquals("You have 3 or more cards stacked on your Crash Site Memorial at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TheThirdStackedCardEarnsItForLightOnly() {
        var scn = scenario();
        scn.StartGame();
        var memorial = scn.GetLSCard("memorial");
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.StackCardsOn(memorial, scn.GetLSCard("droid2"), scn.GetLSCard("droid3"));
        var awards = AchievementRecorder.attach(scn);

        darkBattlesAndLightStacksTheForfeitedDroid(scn);

        // 2 stacked before + R4-E1 = 3.
        assertEquals(3, scn.gameState().getStackedCards(memorial).size());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheSecondStackedCardEarnsNothing() {
        var scn = scenario();
        scn.StartGame();
        var memorial = scn.GetLSCard("memorial");
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.StackCardsOn(memorial, scn.GetLSCard("droid2"));
        var awards = AchievementRecorder.attach(scn);

        darkBattlesAndLightStacksTheForfeitedDroid(scn);

        // 1 stacked before + R4-E1 = 2: one short.
        assertEquals(2, scn.gameState().getStackedCards(memorial).size());
        awards.AssertNobodyEarned(ID);
    }

    private static void darkBattlesAndLightStacksTheForfeitedDroid(VirtualTableScenario scn) {
        var memorial = scn.GetLSCard("memorial");
        var ridge = scn.GetLSCard("ridge");
        var droid = scn.GetLSCard("droid");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, droid, scn.GetLSCard("trooper"), scn.GetDSCard("veers"));

        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(ridge);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        // Veers 3, +1 for each Imperial at his Hoth site (himself) = 4, against R4-E1 1 + Rebel Trooper 1 = 2:
        // Light owes 2 and forfeits R4-E1 (forfeit 3).
        assertEquals(4, Math.round(scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetDSCard("veers"))));
        assertEquals(2, scn.GetUnpaidLSBattleDamage());
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(droid);
        // Dark passes its response to the forfeit; then Crash Site Memorial offers Light to stack R4-E1.
        scn.DSPass();
        scn.LSUseCardAction(memorial, "Stack");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(memorial, droid.getStackedOn());
    }

    private static VirtualTableScenario scenario() {
        return B11Table.open(
                new HashMap<>() {{
                    put("memorial", "1_45");
                    put("ridge", "3_62");
                    put("droid", "1_25");
                    put("droid2", "1_25");
                    put("droid3", "1_25");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("veers", "3_87");
                }});
    }
}
