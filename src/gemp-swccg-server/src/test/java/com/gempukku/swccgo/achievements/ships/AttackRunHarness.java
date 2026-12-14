package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Attack Run (2_42) with Luke in an X-wing carrying Proton Torpedoes.
 * Two destinies of 7 and 6, Luke's ability 4, no Rebel Base sites and no TIE pilots:
 * 13 + 4 + 0 - 0 = 17, more than 15. Destinies of 0 and 1 make 1 + 4 = 5, which misses.
 */
final class AttackRunHarness {
    private AttackRunHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of(
                        "attack", "2_42",
                        "trench", "2_62",
                        "xwing", "1_146",
                        "luke", "1_019",
                        "torpedoes", "1_158")),
                new HashMap<>(Map.of("deathStar", "2_143")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var deathStar = scn.GetDSCard("deathStar");
        var trench = scn.GetLSCard("trench");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, scn.GetLSCard("attack"));
        scn.MoveCardsToLocation(deathStar, xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("luke"));
        scn.AttachCardsTo(xwing, scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.MOVE);
        return scn;
    }

    static void run(VirtualTableScenario scn, boolean hit) {
        var deathStar = scn.GetDSCard("deathStar");
        if (hit) {
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(6), scn.GetLSDestiny(7));
        } else {
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(1), scn.GetLSDestiny(0));
        }
        scn.LSUseCardAction(scn.GetLSCard("attack"), "Attempt to 'blow away' Death Star");
        // One legal starfighter is taken into the trench without a prompt. Pass that move.
        scn.PassResponses("MOVING_AT_START_OF_ATTACK_RUN");
        scn.PassResponses("MOVED_AT_START_OF_ATTACK_RUN");
        // One lead starfighter is identified without a prompt. Both players then pass the weapons window.
        scn.LSExpectDecision("provide cover");
        scn.LSPass();
        scn.DSExpectDecision("provide cover");
        scn.DSPass();
        // Two epic-event destinies, then the blow-away Force loss.
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        payForceLoss(scn);
        // The trench and Attack Run are lost together, so their owner orders the Lost Pile before the system flips.
        orderLostPile(scn);
        assertEquals(hit, deathStar.isBlownAway());
    }

    static VirtualTableScenario deathStarIITable() {
        return new VirtualTableScenario(
                new HashMap<>(Map.of("xwing", "1_146", "luke", "1_019")),
                new HashMap<>(Map.of(
                        "endor", "8_157",
                        "deathStarII", "9_142",
                        "reactor", "9_146",
                        "operational", "9_135")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Death Star II, Reactor Core, and That Thing's Operational, with Luke in an X-wing at the core. */
    static VirtualTableScenario deathStarIIReady() {
        var scn = deathStarIITable();
        scn.StartGame();
        var reactor = scn.GetDSCard("reactor");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("deathStarII"));
        scn.MoveLocationToTable(reactor);
        scn.AttachCardsTo(reactor, scn.GetDSCard("operational"));
        scn.MoveCardsToLocation(reactor, xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    /** Luke's ability 4 plus destiny 7 is 11, more than 8. */
    static PhysicalCardImpl fireAtDeathStarII(VirtualTableScenario scn) {
        var deathStarII = scn.GetDSCard("deathStarII");
        var xwing = scn.GetLSCard("xwing");
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetDSCard("operational"), "Attempt to 'blow away' Death Star II");
        scn.LSExpectDecision("Choose starfighter");
        scn.LSChooseCard(xwing);
        scn.LSExpectDecision("Choose starfighter pilot");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        // The X-wing may escape the reactor before the blow-away. Declining leaves it there.
        scn.LSExpectDecision("Choose starship to move");
        scn.LSPass();
        scn.PassAllResponses();
        payForceLoss(scn);
        orderLostPile(scn);
        return deathStarII;
    }

    /** When several cards are lost together, their owner picks the Lost Pile order one card at a time. */
    private static void orderLostPile(VirtualTableScenario scn) {
        for (int i = 0; i < 8; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("Lost Pile"))
                return;
            String player = scn.GetDecidingPlayer();
            scn.PlayerDecided(player, scn.GetADParam(player, "cardId")[0]);
            scn.PassAllResponses();
        }
    }

    private static void payForceLoss(VirtualTableScenario scn) {
        for (int i = 0; i < 12 && (scn.AwaitingLSForceLossPayment() || scn.AwaitingDSForceLossPayment()); i++) {
            if (scn.AwaitingLSForceLossPayment())
                scn.LSPayForceLossFromReserveDeck();
            else
                scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
    }
}
