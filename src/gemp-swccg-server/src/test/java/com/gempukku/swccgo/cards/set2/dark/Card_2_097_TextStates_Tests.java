package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Mosep (2_97o; docs/legacy-versions.md "Text states").
 * As printed the lost Force comes "from Reserve Deck only": once the opponent's Reserve Deck is empty no more Force is lost
 * from that Force drain (the errata: "if possible", so the rest is lost from elsewhere).
 */
public class Card_2_097_TextStates_Tests extends TextStateTestBase {
    @Test
    public void MosepPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_97o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_97", "Printed",
                "When opponent is losing Force from Force drains at the same or an adjacent site, lost Force must come from Reserve Deck only.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(5, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** Dark Side drains at the Cantina for 2 with Mosep there; Light Side has one card left in Reserve Deck. */
    private static VirtualTableScenario drain(String id) {
        var scn = ground(Map.of(), Map.of("mosep", id, "cantina", "1_290"));
        var site = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSCard("mosep"), scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount() - 1);
        assertEquals(1, scn.GetLSReserveDeckCount());
        scn.DSForceDrainAt(site);
        passResponsesUntil(scn, scn::AwaitingLSForceLossPayment);
        assertTrue(scn.GetForceDrainTotal() >= 2);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetTopOfLSForcePile()));
        scn.LSPayForceLossFromReserveDeck();
        passResponsesUntil(scn, scn::AwaitingLSForceLossPayment);
        return scn;
    }

    @Test
    public void MosepPrintedLosesNoMoreForceOnceReserveDeckIsEmpty() {
        var scn = drain("2_97o");
        assertEquals(1, scn.GetLSLostPileCount());
        assertFalse(scn.IsActiveForceDrain());
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void MosepLosesTheRestFromElsewhere() {
        var scn = drain("2_97");
        assertTrue(scn.AwaitingLSForceLossPayment());
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetTopOfLSForcePile()));
    }
}
