package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import static org.junit.Assert.assertTrue;

/** Steps through the optional responses after an event, for tests of cards that respond to it. */
public final class ResponseSteps {
    private ResponseSteps() {
    }

    private static boolean isResponse(VirtualTableScenario scn) {
        return scn.GetCurrentDecision() != null && scn.GetCurrentDecision().getText().contains("ptional responses");
    }

    private static boolean isOfferedNow(VirtualTableScenario scn, PhysicalCardImpl card) {
        String player = scn.GetDecidingPlayer();
        return player.equals(scn.DS) ? scn.DSCardActionAvailable(card) : scn.LSCardActionAvailable(card);
    }

    /** Passes responses until the card can be used; fails if that never happens. */
    public static void passUntilOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (isResponse(scn) && !isOfferedNow(scn, card))
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(card.getBlueprint().getTitle() + " is not offered as a response", isResponse(scn));
    }

    /** Passes every response and tells whether the card could have been used in one of them. */
    public static boolean isOfferedInResponses(VirtualTableScenario scn, PhysicalCardImpl card) {
        boolean offered = false;
        while (isResponse(scn)) {
            offered |= isOfferedNow(scn, card);
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return offered;
    }
}
