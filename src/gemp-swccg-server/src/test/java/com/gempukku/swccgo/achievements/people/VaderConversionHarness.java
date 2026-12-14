package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The two ways Vader crosses.
 * Anakin Skywalker (9_48): destiny 7, plus 6 because the Emperor is present, minus 3 from the Emperor's
 * own game text, plus 3 from one card stacked on I Feel The Conflict, is 13, more than 12.
 * Destiny 6 in that same spot is 12, which is not more than 12.
 * I Can Save Him: destiny 7 plus 3 for each of three stacked cards is 16, more than 14.
 * Destiny 5 plus those 9 is 14, which is not more than 14.
 */
final class VaderConversionHarness {
    private VaderConversionHarness() {
    }

    static VirtualTableScenario anakinTable() {
        return new VirtualTableScenario(
                new HashMap<>(Map.of(
                        "luke", "1_019",
                        "anakin", "9_48",
                        "conflict", "9_34",
                        "obiwan", "1_021")),
                new HashMap<>(Map.of(
                        "vader", "1_168",
                        "emperor", "9_109",
                        "labria", "1_184",
                        "kitik", "1_183")),
                30,
                30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** One card stacked on I Feel The Conflict, then Luke is about to be forfeited with Vader and the Emperor present. */
    static void anakinConverts(VirtualTableScenario scn, int destiny, boolean crosses) {
        var site = scn.GetDSStartingLocation();
        var conflict = scn.GetLSCard("conflict");
        var anakin = scn.GetLSCard("anakin");
        scn.MoveCardsToHand(anakin);
        scn.MoveCardsToLSSideOfTable(conflict);
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("labria"));
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        // Obi-Wan 5 against Labria 1: Dark owes 4. I Feel The Conflict also makes Dark lose 1, and that card is stacked.
        for (int i = 0; i < 8; i++) {
            var step = scn.GetCurrentDecision();
            if (step == null || !step.getText().toLowerCase().contains("optional"))
                break;
            if (scn.DSGetDecision() != null)
                scn.DSPass();
            else
                scn.LSPass();
        }
        assertEquals(4, scn.GetUnpaidDSBattleDamage());
        if (scn.AwaitingDSForceLossPayment() && !scn.AwaitingDSBattleDamagePayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        var damageDecision = scn.GetCurrentDecision();
        org.junit.Assert.assertTrue(damageDecision == null ? "none" : damageDecision.getText(), scn.AwaitingDSBattleDamagePayment());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.gameState().getStackedCards(conflict).size());

        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("obiwan"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("emperor"), scn.GetDSCard("kitik"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        // Kitik 8 + Vader 6 + Emperor 4, and the battle total is 19. Luke is 3, so Light owes 16.
        assertEquals(19, scn.GetDSTotalPower());
        assertEquals(3, scn.GetLSTotalPower());
        scn.SkipToDamageSegment(false);
        assertEquals(16, scn.GetUnpaidLSBattleDamage());
        // Luke's forfeit is 7, so 15 from the Reserve Deck leaves the card that Anakin responds to.
        scn.LSPayBattleDamageFromReserveDeck(15);
        leaveOnlyReserveDestiny(scn, destiny);
        var luke = scn.GetLSCard("luke");
        scn.LSChooseCard(luke);
        scn.LSExpectDecision("About to forfeit");
        scn.LSPlayCard(anakin, "save");
        scn.PassAllResponses();
        assertEquals(crosses, scn.GetDSCard("vader").isCrossedOver());
    }

    static VirtualTableScenario saveHimTable() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("obiwan", "1_021")),
                new HashMap<>(Map.of("vader", "1_168", "labria", "1_184", "trooper", "1_194")),
                30,
                30,
                StartingSetup.ThereIsGoodInHimObjective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        return scn;
    }

    /** Flip to I Can Save Him, stack {@code stacks} cards, then draw {@code destiny}. */
    static void saveHimDraws(VirtualTableScenario scn, int stacks, int destiny, boolean crosses) {
        var luke = scn.GetLSCard("lsjk");
        var objective = scn.GetLSCard("tigih");
        var hut = scn.GetLSCard("hut");
        var conflict = scn.GetLSCard("conflict");
        scn.MoveCardsToLocation(hut, scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassAllResponses();
        assertTrue(objective.isFlipped());
        assertTrue(luke.isCaptive());
        // Vader takes the escort, so the back's end-of-turn Force loss does not fire between battles.
        scn.MoveCardsToLocation(hut, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSChooseAction("Transfer Luke to Vader");
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("vader"), luke.getEscort());
        var site = scn.GetDSStartingLocation();
        for (int i = 0; i < stacks; i++) {
            // Obi-Wan 5 against Labria 1. Dark initiates and loses, so Light wins and one card is stacked.
            scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("labria"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.SkipToDamageSegment(false);
            for (int step = 0; step < 8; step++) {
                var decision = scn.GetCurrentDecision();
                if (decision == null || !decision.getText().toLowerCase().contains("optional"))
                    break;
                if (scn.DSGetDecision() != null)
                    scn.DSPass();
                else
                    scn.LSPass();
            }
            // Obi-Wan 5 against Labria 1. The Force Pile may already have been spent, so refill it from Used.
            var used = new java.util.ArrayList<PhysicalCardImpl>();
            for (var card : scn.GetDSUsedPile())
                used.add((PhysicalCardImpl) card);
            if (!used.isEmpty())
                scn.MoveCardsToTopOfDSReserveDeck(used.toArray(PhysicalCardImpl[]::new));
            int reserve = scn.GetDSReserveDeckCount();
            if (reserve > 0)
                scn.DSActivateForceCheat(Math.min(6, reserve));
            assertEquals(4, scn.GetUnpaidDSBattleDamage());
            if (scn.AwaitingDSForceLossPayment() && !scn.AwaitingDSBattleDamagePayment()) {
                scn.PlayerDecided(scn.DS, scn.DSGetADParam("cardId")[0]);
                scn.PassAllResponses();
            }
            for (int paid = 0; paid < 8 && scn.AwaitingDSBattleDamagePayment(); paid++) {
                scn.PlayerDecided(scn.DS, scn.DSGetADParam("cardId")[0]);
                scn.PassCardLeavingTable();
            }
            scn.PassAllResponses();
        }
        assertEquals(stacks, scn.gameState().getStackedCards(conflict).size());
        leaveOnlyReserveDestiny(scn, destiny);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(objective, "Shuffle Reserve Deck and draw destiny");
        scn.PassAllResponses();
        assertEquals(crosses, scn.GetDSCard("vader").isCrossedOver());
    }

    private static void leaveOnlyReserveDestiny(VirtualTableScenario scn, int destiny) {
        PhysicalCardImpl keep = scn.GetLSDestiny(destiny);
        for (var card : new java.util.ArrayList<>(scn.GetLSReserveDeck())) {
            if (card != keep)
                scn.MoveCardsToTopOfLSLostPile((PhysicalCardImpl) card);
        }
        scn.MoveCardsToTopOfLSReserveDeck(keep);
    }
}
