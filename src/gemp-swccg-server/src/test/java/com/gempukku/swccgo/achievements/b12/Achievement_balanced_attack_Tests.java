package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Balanced Attack (balanced-attack), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Balanced Attack adds 3 or more to attrition against an opponent."
 * Balanced Attack (7_84) adds 1 to attrition for each snub fighter class Light has in the battle. Luke (1_19) pilots Red 5
 * (2_71, an X-wing) beside an A-wing (9_62) and a B-wing Attack Fighter (7_140) at Kashyyyk against a TIE Fighter
 * (1_304). Light draws one battle destiny (a 2), so there is attrition to add to.
 * Near miss: without the B-wing, two classes add only 2.
 */
public class Achievement_balanced_attack_Tests {
    private static final String ID = "balanced-attack";

    private static VirtualTableScenario ready(String... otherShips) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "red5", "2_71", "luke", "1_19", "awing", "9_62", "bwing", "7_140",
                        "balanced", "7_84"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("red5"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
        for (String ship : otherShips)
            scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard(ship));
        scn.MoveCardsToLSHand(scn.GetLSCard("balanced"));
        return scn;
    }

    /** Light battles, draws one battle destiny of 2, and plays Balanced Attack once attrition is calculated. */
    private static void battleAndPlayBalancedAttack(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PrepareLSDestiny(2);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        // Dark answers the attrition window first and passes; then Light plays Balanced Attack.
        scn.DSExpectDecision("INITIAL_ATTRITION_CALCULATED");
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("balanced"), "attrition");
        scn.PassAllResponses();
    }

    @Test
    public void BalancedAttackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Balanced Attack", row.name());
        assertEquals("Your Balanced Attack adds 3 or more to attrition against an opponent.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AddingThreeForThreeClassesEarnsItForLightOnly() {
        var scn = ready("awing", "bwing");
        var awards = AchievementRecorder.attach(scn);

        battleAndPlayBalancedAttack(scn);

        // Battle destiny 2 + 3 from Balanced Attack (X-wing, A-wing, B-wing).
        assertEquals(5, scn.GetUnpaidDSAttrition());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AddingTwoForTwoClassesEarnsNothing() {
        var scn = ready("awing");
        var awards = AchievementRecorder.attach(scn);

        battleAndPlayBalancedAttack(scn);

        // Battle destiny 2 + 2 from Balanced Attack (X-wing, A-wing).
        assertEquals(4, scn.GetUnpaidDSAttrition());
        awards.AssertNobodyEarned(ID);
    }
}
