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
 * Ace Pilot (ace-pilot), Ships and places, 3 points, Generic.
 * Light: its X-wing (1_146) beats Dark's TIE Fighter (1_304) at Kashyyyk (2_64); Dark forfeits the TIE Fighter and
 * Light deploys Legendary Starfighter (7_68) on the X-wing. Dark: its TIE Interceptor (9_175) beats Light's X-wing;
 * Light forfeits the X-wing and Dark deploys Pride Of The Empire (7_236) on the TIE Interceptor.
 * Near miss: the Virtual Pride Of The Empire (211_9) deploys on a pilot (DS-181-4, 9_108, just deployed aboard Vader's
 * Custom TIE, 1_306), not on a starfighter.
 */
public class Achievement_ace_pilot_Tests {
    private static final String ID = "ace-pilot";

    private static VirtualTableScenario ready() {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146", "legendary", "7_68"),
                Map.of("tie", "1_304", "interceptor", "9_175", "pride", "7_236", "custom", "1_306", "ds1814", "9_108",
                        "virtualPride", "211_9"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void AcePilotCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ace Pilot", row.name());
        assertEquals("You deploy Legendary Starfighter or Pride Of The Empire on your starfighter.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }
    @Test
    public void LegendaryStarfighterOnTheXwingEarnsItForLightOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var xwing = scn.GetLSCard("xwing");
        var legendary = scn.GetLSCard("legendary");
        scn.MoveCardsToLocation(kashyyyk, xwing, scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(legendary);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(kashyyyk);
        scn.SkipToDamageSegment(false);
        // X-wing 3 against the TIE Fighter's 1: Dark owes 2 and forfeits the TIE Fighter (forfeit 2).
        assertTrue(scn.LSWonBattle());
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSExpectDecision("Choose Force to lose or a card from battle to forfeit");
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.LSExpectDecision("Just forfeited");
        scn.LSUseCardAction(legendary);
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();

        assertEquals(xwing, legendary.getAttachedTo());
        assertFalse(scn.IsActiveBattle());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void PrideOfTheEmpireOnTheTieInterceptorEarnsItForDarkOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var interceptor = scn.GetDSCard("interceptor");
        var pride = scn.GetDSCard("pride");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), interceptor);
        scn.MoveCardsToDSHand(pride);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(kashyyyk);
        scn.SkipToDamageSegment(false);
        // TIE Interceptor 3 (+1 present with an X-wing) = 4 against the X-wing's 3: Light owes 1 and forfeits the X-wing.
        assertTrue(scn.DSWonBattle());
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSExpectDecision("Choose Force to lose or a card from battle to forfeit");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.DSExpectDecision("Just forfeited");
        scn.DSUseCardAction(pride);
        scn.DSChooseCard(interceptor);
        scn.PassAllResponses();

        assertEquals(interceptor, pride.getAttachedTo());
        assertFalse(scn.IsActiveBattle());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VirtualPrideOfTheEmpireOnAPilotEarnsNothing() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var custom = scn.GetDSCard("custom");
        var pilot = scn.GetDSCard("ds1814");
        var pride = scn.GetDSCard("virtualPride");
        scn.MoveCardsToLocation(kashyyyk, custom);
        scn.MoveCardsToDSHand(pilot, pride);
        var awards = AchievementRecorder.attach(scn);

        // DS-181-4 deploys for 2 aboard Vader's Custom TIE (a Black Squadron TIE); Pride Of The Empire then deploys on him.
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(pilot);
        scn.DSChooseCard(custom);
        scn.PassResponses("Use 2 Force");
        scn.LSExpectDecision("PLAY - Optional responses");
        scn.LSPass();
        scn.DSExpectDecision("just deployed");
        scn.DSUseCardAction(pride);
        scn.DSChooseCard(pilot);
        scn.PassAllResponses();

        assertEquals(custom, pilot.getAttachedTo());
        assertEquals(pilot, pride.getAttachedTo());
        awards.AssertNobodyEarned(ID);
    }
}
