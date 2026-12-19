package com.gempukku.swccgo.achievements.b15;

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
 * Combined Attack (combined-attack), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Combined Attack hits an opponent's starship."
 * At Kashyyyk (2_64) Light's two X-wings (1_146) each carry an X-wing Laser Cannon (7_162, "Draw destiny. If destiny + X >
 * defense value, target hit") and face Dark's TIE Fighter (1_304, maneuver 3). In the weapons segment Light plays
 * Combined Attack (1_75) on the TIE with both cannons (X = 0): "Add all weapon destiny draws together."
 * Near misses: Combined Attack drawing 1 and 1 misses; one cannon firing by itself hits the TIE without Combined Attack.
 */
public class Achievement_combined_attack_Tests {
    private static final String ID = "combined-attack";

    /** Kashyyyk with two X-wings, each with an X-wing Laser Cannon, against a TIE Fighter; Combined Attack in hand. */
    private static VirtualTableScenario ready() {
        var scn = B15Harness.scenario(
                Map.of("kashyyyk", "2_64", "xwing1", "1_146", "xwing2", "1_146", "cannon1", "7_162", "cannon2", "7_162", "combined", "1_75"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing1"), scn.GetLSCard("xwing2"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("xwing1"), scn.GetLSCard("cannon1"));
        scn.AttachCardsTo(scn.GetLSCard("xwing2"), scn.GetLSCard("cannon2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("combined"));
        return scn;
    }

    /** Light battles at Kashyyyk and plays Combined Attack on the TIE with both cannons, drawing the two destinies. */
    private static void combinedAttack(VirtualTableScenario scn, int first, int second) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        B15Harness.prepareLS(scn, first, second);
        scn.LSPlayCard(scn.GetLSCard("combined"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.LSExpectDecision("Choose two or more starship weapons");
        scn.LSChooseCards(scn.GetLSCard("cannon1"), scn.GetLSCard("cannon2"));
        scn.PassAllResponses();
        // Each cannon asks for X; X = 0 uses no Force.
        scn.LSExpectDecision("Choose number for X");
        scn.LSDecided(0);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose number for X");
        scn.LSDecided(0);
        scn.PassAllResponses();
        // The combined total applies to each cannon in an order Light chooses.
        scn.LSExpectDecision("Choose which weapon result applies first");
        scn.PlayerDecided(scn.LS, scn.LSGetCardChoices().getFirst());
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");
    }

    @Test
    public void CombinedAttackHittingTheTieEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 2 + 3 = 5 > the TIE's maneuver 3: hit (either draw alone would miss).
        combinedAttack(scn, 2, 3);

        assertEquals(3, scn.GetDefense(scn.GetDSCard("tie")));
        assertTrue(scn.GetDSCard("tie").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CombinedAttackMissingEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 1 + 1 = 2 is not more than maneuver 3: missed.
        combinedAttack(scn, 1, 1);

        assertFalse(scn.GetDSCard("tie").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneCannonHittingWithoutCombinedAttackEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // The first cannon fires alone with X = 0: destiny 4 > maneuver 3, hit.
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("cannon1"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.LSExpectDecision("Choose number for X");
        scn.LSDecided(0);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");

        assertTrue(scn.GetDSCard("tie").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void CombinedAttackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Combined Attack", row.name());
        assertEquals("Your Combined Attack hits an opponent's starship.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
