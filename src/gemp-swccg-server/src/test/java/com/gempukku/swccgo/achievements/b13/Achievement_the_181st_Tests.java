package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The 181st (the-181st), Ships and places, 5 points, Dark Side.
 * Baron Soontir Fel (9_99) pilots Saber 1 (9_162), Major Turr Phennir (9_116) pilots Saber 2 (9_163), and a TIE
 * Interceptor (9_175) has its permanent pilot: three piloted TIE Interceptors at Kashyyyk (2_64) against Light's
 * X-wing (1_146). Dark battles and draws battle destiny; Fel adds 1 to Dark's total battle destiny for each piloted
 * TIE Interceptor, so 3. Near miss: without the TIE Interceptor Fel adds only 2.
 */
public class Achievement_the_181st_Tests {
    private static final String ID = "the-181st";

    private static VirtualTableScenario ready(boolean thirdInterceptor) {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("saber1", "9_162", "fel", "9_99", "saber2", "9_163", "phennir", "9_116", "interceptor", "9_175"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("saber1"), scn.GetDSCard("saber2"));
        scn.BoardAsPilot(scn.GetDSCard("saber1"), scn.GetDSCard("fel"));
        scn.BoardAsPilot(scn.GetDSCard("saber2"), scn.GetDSCard("phennir"));
        if (thirdInterceptor)
            scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("interceptor"));
        return scn;
    }

    /**
     * Dark battles at Kashyyyk and draws {@code draws} battle destinies, each a 1 (Light's X-wing, ability 1, is under
     * the ability of 4 needed to draw). Light pays {@code damage} from its Reserve Deck, then forfeits the X-wing to the attrition
     * (Dark's total battle destiny).
     */
    private static void darkBattlesDrawingOnes(VirtualTableScenario scn, int draws, int totalDestiny, int damage) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(1);
        scn.DSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.SkipToPowerSegment();
        scn.DSExpectDecision("draw " + draws + " battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertEquals(totalDestiny, scn.GetDSTotalDestiny());
        assertTrue(scn.DSWonBattle());
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        assertEquals(totalDestiny, scn.GetUnpaidLSAttrition());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.LSExpectDecision("Choose a card from battle to forfeit");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void The181stCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The 181st", row.name());
        assertEquals("Your Baron Soontir Fel is in a battle with 3 or more of your piloted TIE Interceptors, so he adds 3 or more to your total battle destiny.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void FelWithThreePilotedInterceptorsEarnsItForDarkOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // Kashyyyk needs total ability 6 for Dark to draw: Fel 3 + Phennir 2 + the TIE Interceptor's permanent pilot 1 = 6,
        // so Dark draws one, plus one for Fel piloting Saber 1. Total battle destiny 1 + 1 + 3 (Fel: three piloted TIE Interceptors) = 5.
        // Power: Saber 1 3 (+3 Fel) 6 + Saber 2 3 (+3 Phennir) 6 + TIE Interceptor 3 (+1 present with an X-wing) 4 = 16;
        // 16 + 5 = 21 against the X-wing's 3: Light owes 18.
        darkBattlesDrawingOnes(scn, 2, 5, 18);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FelWithTwoPilotedInterceptorsEarnsNothing() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        // Without the TIE Interceptor Dark's ability is 5, under Kashyyyk's 6: Dark draws only the one Phennir draws on Saber 2
        // when not able to otherwise.
        // Total battle destiny 1 + 2 (Fel: two piloted TIE Interceptors) = 3. Power 6 + 6 = 12; 12 + 3 = 15 against 3: Light owes 12.
        darkBattlesDrawingOnes(scn, 1, 3, 12);

        awards.AssertNobodyEarned(ID);
    }
}
