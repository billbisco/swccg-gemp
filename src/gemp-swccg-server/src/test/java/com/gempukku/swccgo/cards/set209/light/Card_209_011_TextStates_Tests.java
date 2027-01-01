package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.finishBattle;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Rose Tico as first printed (209_11o; PC-E1 plays the same): retrieves 1 Force during your control phase, and is
 * not 'hit' in place of another card.
 */
public class Card_209_011_TextStates_Tests {
    private static final String LIGHT = "finn=204_6 paige=216_41 trooper=1_28 lost=1_28 rose=";

    private static boolean retrieves(String rose, boolean finn, boolean paigeOut) {
        var scn = start(LIGHT + rose, "vader=1_168");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rose"), scn.GetLSCard("trooper"));
        if (finn)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("finn"));
        if (paigeOut)
            scn.MoveOutOfPlay(scn.GetLSCard("paige"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
        scn.SkipToLSTurn(Phase.CONTROL);
        if (!scn.LSCardActionAvailable(scn.GetLSCard("rose"), "Retrieve 1 Force"))
            return false;
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("rose"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("rose"), "Retrieve 1 Force"));
        return true;
    }

    @Test
    public void RoseTicoPrintedTextRetrievesOneForceDuringYourControlPhase() {
        //test1: another Resistance character on table; test2: Paige out of play; test3: neither; test4: the current card
        assertTrue(retrieves("209_11o", true, false)); //test1
        assertTrue(retrieves("209_11o", false, true)); //test2
        assertFalse(retrieves("209_11o", false, false)); //test3
        assertFalse(retrieves("209_11", true, false)); //test4
    }

    private static boolean mayBeHitInsteadOfFinn(String rose) {
        var scn = start(LIGHT + rose, "vader=1_168 saber=1_324");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("rose"), scn.GetLSCard("finn"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("finn"));
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (offered(scn, LS, scn.GetLSCard("rose"), "Make Rose hit"))
                return true;
            step(scn);
        }
        assertTrue(scn.GetLSCard("finn").isHit());
        return false;
    }

    @Test
    public void RoseTicoPrintedTextDoesNotLetRoseBeHitInstead() {
        assertTrue(mayBeHitInsteadOfFinn("209_11"));
        assertFalse(mayBeHitInsteadOfFinn("209_11o"));
    }

    @Test
    public void RoseTicoPrintedTextPlacesFinnInUsedPile() {
        var scn = start(LIGHT + "209_11o", "vader=1_168 st=1_194");
        var site = scn.GetDSStartingLocation();
        assertState(scn.GetLSCard("rose").getBlueprint(), "209_11", "Printed", LocalDate.of(2018, 7, 6), "If Finn is about to be lost from same site, may place him in your Used Pile instead. During your control phase, if present at a battleground site, and another Resistance character on table (or Paige out of play), may retrieve 1 Force.");
        scn.MoveCardsToLocation(site, scn.GetLSCard("rose"), scn.GetLSCard("finn"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 60 && !scn.AwaitingLSBattleDamagePayment(); i++)
            step(scn);
        scn.LSChooseCard(scn.GetLSCard("finn"));
        assertTrue(passUntil(scn, LS, scn.GetLSCard("rose"), "Used Pile"));
        scn.LSUseCardAction(scn.GetLSCard("rose"), "Used Pile");
        finishBattle(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("finn"));
    }
}
