package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Attack Run (2_42) with a TIE Advanced x1 carrying an Enhanced TIE Laser Cannon already in the trench.
 * Luke's X-wing carries Proton Torpedoes and is the lead starfighter. Its maneuver is 4, and the Trench makes Light's
 * starfighters maneuver -2 there, so 2 in the trench. During Provide Cover the TIE fires at it: destiny 3 is more
 * than 2 and the X-wing is lost; destiny 2 is not more than 2 and it flies on.
 */
final class TrenchHarness {
    private TrenchHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of(
                        "attack", "2_42",
                        "trench", "2_62",
                        "xwing", "1_146",
                        "luke", "1_019",
                        "torpedoes", "1_158")),
                new HashMap<>(Map.of("deathStar", "2_143", "tie", "1_303", "tieCannon", "2_158")),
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
        var tie = scn.GetDSCard("tie");
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, scn.GetLSCard("attack"));
        scn.MoveCardsToLocation(deathStar, xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("luke"));
        scn.AttachCardsTo(xwing, scn.GetLSCard("torpedoes"));
        scn.MoveCardsToLocation(trench, tie);
        scn.AttachCardsTo(tie, scn.GetDSCard("tieCannon"));
        scn.SkipToLSTurn(Phase.MOVE);
        return scn;
    }

    /** Destiny 3 against maneuver 2: the lead X-wing is hit and lost in the trench, so the run ends there. */
    static void tieShootsDownTheLead(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        startRunAndFire(scn, 3);
        // The X-wing, Luke and the torpedoes are lost together: Light picks the Lost Pile order, two picks.
        orderLostPileCard(scn);
        orderLostPileCard(scn);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        assertTrue(xwing.getZone() == Zone.LOST_PILE || xwing.getZone() == Zone.TOP_OF_LOST_PILE);
    }

    /** Destiny 2 is not more than maneuver 2: the X-wing flies on, and the run misses with destinies 0 and 1. */
    static void tieMissesTheLead(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        startRunAndFire(scn, 2);
        assertFalse(xwing.isHit());
        // Provide Cover: both players pass, then It's Away! draws two destinies.
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(1), scn.GetLSDestiny(0));
        scn.LSExpectDecision("provide cover");
        scn.LSPass();
        scn.DSExpectDecision("provide cover");
        scn.DSPass();
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        assertEquals(Zone.AT_LOCATION, xwing.getZone());
        assertFalse(scn.GetDSCard("deathStar").isBlownAway());
    }

    private static void startRunAndFire(VirtualTableScenario scn, int destiny) {
        var xwing = scn.GetLSCard("xwing");
        assertEquals(4, scn.GetManeuver(xwing), scn.epsilon);
        scn.LSUseCardAction(scn.GetLSCard("attack"), "Attempt to 'blow away' Death Star");
        // One legal starfighter is taken into the trench without a prompt. Pass that move.
        scn.PassResponses("MOVING_AT_START_OF_ATTACK_RUN");
        scn.PassResponses("MOVED_AT_START_OF_ATTACK_RUN");
        // Provide Cover: Light passes, then Dark fires the TIE's cannon at the lead X-wing.
        scn.LSExpectDecision("provide cover");
        scn.LSPass();
        scn.DSExpectDecision("provide cover");
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("tieCannon"), "Fire");
        scn.DSChooseCard(xwing);
        assertEquals(2, scn.GetManeuver(xwing), scn.epsilon);
        scn.PassAllResponses();
    }

    /** When several cards are lost together, their owner picks the Lost Pile order one card at a time. */
    private static void orderLostPileCard(VirtualTableScenario scn) {
        scn.LSExpectDecision("Lost Pile");
        scn.PlayerDecided(scn.LS, scn.GetADParam(scn.LS, "cardId")[0]);
    }
}
