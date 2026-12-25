package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Stalker (V) (Virtual Set 1): 201_41o, the first printing (27 March 2015 to 18 March 2021).
 */
public class Card_201_041_TextStates_Tests {
    @Test
    public void StalkerPrintedText() {
        assertTextState("201_41o", "May add 6 pilots, 8 passengers, 2 vehicles and 4 TIEs. Permanent pilot provides ability of 1. If opponent's starship just moved from here, Stalker may follow it as a regular move (if within range).",
                "Printed", "2015-03-27", "2021-03-18");
    }

    /** Light Side's Corvette moves away from Stalker in each of its turns; is following offered the second time, after following once? */
    private static boolean followsTwice(String stalkerId) {
        var scn = start(Map.of("corvette", "1_140", "yavin4", "1_135"), Map.of("stalker", stalkerId, "dantooine", "1_282"));
        var stalker = scn.GetDSCard("stalker");
        var corvette = scn.GetLSCard("corvette");
        var dantooine = scn.GetDSCard("dantooine");
        var yavin4 = scn.GetLSCard("yavin4");
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(yavin4);
        scn.MoveCardsToLocation(dantooine, stalker, corvette);
        for (PhysicalCardImpl system : List.of(yavin4, dantooine)) {
            scn.SkipToLSTurn();
            scn.LSActivateForceCheat(6);
            scn.DSActivateForceCheat(6);
            scn.SkipToPhase(Phase.MOVE);
            scn.LSMoveCard(corvette, system);
            boolean follows = offeredBefore(scn, scn.DS, stalker, "Follow", () -> scn.AwaitingDSMovePhaseActions() || scn.AwaitingLSMovePhaseActions());
            if (system == dantooine)
                return follows;
            assertTrue(follows);
            scn.DSUseCardAction(stalker, "Follow");
            stepUntil(scn, () -> scn.AwaitingDSMovePhaseActions() || scn.AwaitingLSMovePhaseActions());
            assertAtLocation(yavin4, stalker, corvette);
        }
        throw new AssertionError();
    }

    @Test
    public void StalkerPrintedFollowsEveryTimeNotOncePerGame() {
        assertTrue(followsTwice("201_41o"));
        assertFalse(followsTwice("201_41"));
    }
}
