package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Counterattack (counterattack), Plays, 1 point, Generic.
 * Catalog wording: "You play Counterattack or Here We Go Again."
 * <p>
 * Luke (power 3) and Vader (power 6) battle at Cloud City: Chasm Walkway without battle destiny. When the battle the
 * opponent initiated ends, the other player plays Counterattack (Dark) or Here We Go Again (Light) to battle again.
 */
public class Achievement_counterattack_Tests {
    private static final String ID = "counterattack";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("hwga", "8_54");       // Here We Go Again
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("counterattack", "8_138");
                }});
    }

    @Test
    public void CounterattackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Counterattack", row.name());
        assertEquals("You play Counterattack or Here We Go Again.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void CounterattackAfterLightsBattleEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        var counterattack = scn.GetDSCard("counterattack");
        scn.MoveCardsToDSHand(counterattack);
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));

        lightBattlesAndLoses(scn, site);
        assertTrue(scn.DSCardPlayAvailable(counterattack));
        scn.DSPlayCard(counterattack);
        scn.PassAllResponses();
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();
        assertEquals(scn.DS, scn.gameState().getBattleState().getPlayerInitiatedBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HereWeGoAgainAfterDarksBattleEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        var hwga = scn.GetLSCard("hwga");
        scn.MoveCardsToLSHand(hwga);
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));

        darkBattlesAndWins(scn, site);
        assertTrue(scn.LSCardPlayAvailable(hwga));
        scn.LSPlayCard(hwga);
        scn.PassAllResponses();
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();
        assertEquals(scn.LS, scn.gameState().getBattleState().getPlayerInitiatedBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ABattleEndingWithoutEitherCardDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("counterattack"));
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));

        lightBattlesAndLoses(scn, site);
        // Dark could counterattack, but passes.
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("counterattack")));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    /** Light battles Vader with Luke and loses: 6 against 3, Light owes 3. Stops where Dark may answer. */
    private static void lightBattlesAndLoses(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
    }

    /** Dark battles Luke with Vader and wins: 6 against 3, Light owes 3. Stops where Light may answer. */
    private static void darkBattlesAndWins(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.DSActivateForceCheat(1);
        scn.LSActivateForceCheat(1); // Here We Go Again initiates a battle: 1 Force.
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
    }
}
