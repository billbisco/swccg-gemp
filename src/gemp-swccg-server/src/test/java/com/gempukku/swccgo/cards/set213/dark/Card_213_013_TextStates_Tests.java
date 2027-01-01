package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 213_13 against the current card. */
public class Card_213_013_TextStates_Tests {
    @Test
    public void FailureAtTheCavePrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "213_13o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "213_13", "Printed", LocalDate.of(2020, 11, 9),
                "Plays on table. Opponent's Undercover spies are immune to Double Agent. While a Jedi Test on table, Projection Of A Skywalker is canceled. If Grimtaash just revealed your hand, you may place up to two cards from hand in your Used Pile.");
        assertEquals(0, card.getDestiny(), 0.01);
        assertTrue(card.hasVirtualSuffix());
    }

    private static HashMap<String, String> light() {
        return cards("projection", "6_56", "test", "4_76", "luke", "1_19", "spy", "3_26", "undercover", "2_40", "pile", "4_39", "swamp", "4_87", "grimtaash", "2_49");
    }

    @Test
    public void FailureAtTheCavePrintedCancelsProjectionOfASkywalkerWhileJediTestOnTable() {
        for (String id : new String[]{"213_13o", "213_13"}) {
            for (boolean jediTest : new boolean[]{true, false}) {
                var scn = started(light(), cards("shield", id));
                scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
                if (jediTest) {
                    scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("test"));
                    scn.GetLSCard("test").setJediTestStatus(JediTestStatus.COMPLETED);
                }
                scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("projection"));
                stepTo(scn, LS, Phase.CONTROL);
                if (jediTest && id.equals("213_13o"))
                    assertInZone(Zone.LOST_PILE, scn.GetLSCard("projection"));
                else
                    assertInZone(Zone.ATTACHED, scn.GetLSCard("projection"));
            }
        }
    }

    @Test
    public void FailureAtTheCavePrintedDoesNotCancelStonePile() {
        var scn = started(light(), cards("shield", "213_13o"));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
        scn.AttachCardsTo(scn.GetLSCard("swamp"), scn.GetLSCard("pile"));
        stepTo(scn, LS, Phase.CONTROL);
        assertInZone(Zone.ATTACHED, scn.GetLSCard("pile"));
    }

    @Test
    public void FailureAtTheCavePrintedMakesOpponentsUndercoverSpiesImmuneToDoubleAgent() {
        for (String id : new String[]{"213_13o", "213_13"}) {
            var scn = started(light(), cards("shield", id));
            scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("spy"));
            assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("spy"), Title.Double_Agent));
            scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
            assertEquals(id.equals("213_13o"), scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("spy"), Title.Double_Agent));
        }
    }

    @Test
    public void FailureAtTheCavePrintedPutsUpToTwoCardsFromHandInUsedPileAgainstGrimtaash() {
        for (String id : new String[]{"213_13o", "213_13"}) {
            // Two copies of the same trooper would both be lost to Grimtaash
            var scn = started(light(), cards("shield", id, "trooper1", "1_194", "trooper2", "1_194"));
            var first = scn.GetDSCard("trooper1");
            scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
            scn.MoveCardsToHand(first, scn.GetDSCard("trooper2"), scn.GetLSCard("grimtaash"));
            ready(scn, LS, 6, Phase.CONTROL);
            scn.LSPlayCard(scn.GetLSCard("grimtaash"), "Reveal");
            for (int i = 0; i < 20 && !mayChoose(scn, DS, first) && !scn.LSDecisionAvailable("Control action"); i++)
                step(scn);
            assertEquals(id.equals("213_13o"), scn.DSDecisionAvailable("Choose card to put on Used Pile"));
            if (id.equals("213_13o")) {
                // chosen one at a time
                scn.DSChooseCard(first);
                choose(scn, DS, scn.GetDSCard("trooper2"));
                settle(scn);
                assertInZone(Zone.USED_PILE, first, scn.GetDSCard("trooper2"));
            }
            else {
                settle(scn);
                assertInZone(Zone.LOST_PILE, first, scn.GetDSCard("trooper2"));
            }
        }
    }
}
