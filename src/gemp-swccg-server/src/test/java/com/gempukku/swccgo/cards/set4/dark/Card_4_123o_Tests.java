package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.Uniqueness;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** The printed text of He Is Not Ready: every test of the current card runs on it. */
public class Card_4_123o_Tests extends Card_4_123_Tests {
    @Override
    protected String CardId() {
        return "4_123o";
    }

    @Test
    public void HeIsNotReadyPrintedHasItsOwnGameText() {
        var card = GetScenario().GetDSCard("ready").getBlueprint();
        assertEquals("Printed", card.getTextState().label());
        assertEquals("4_123", card.getTextState().currentId());
        assertEquals("Deploy on any character. Subtracts 2 from that character's training destiny draws. OR Deploy on an opponent's pilot at a site. During each of opponent's move phases, opponent must choose to move that character, lose that character or lose 1 Force.", card.getGameText());
    }

    @Override
    protected Uniqueness CardUniqueness() {
        return Uniqueness.UNRESTRICTED;
    }
}
