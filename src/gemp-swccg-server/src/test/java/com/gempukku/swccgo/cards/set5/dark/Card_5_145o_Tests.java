package com.gempukku.swccgo.cards.set5.dark;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** The printed text of Human Shield: every test of the current card runs on it. */
public class Card_5_145o_Tests extends Card_5_145_Tests {
    @Override
    protected String CardId() {
        return "5_145o";
    }

    @Test
    public void HumanShieldPrintedHasItsOwnGameText() {
        var card = GetScenario().GetDSCard("shield").getBlueprint();
        assertEquals("Printed", card.getTextState().label());
        assertEquals("5_145", card.getTextState().currentId());
        assertEquals("USED: If an opponent's weapon just 'hit' an Imperial present with a captive being escorted, the captive is 'hit' instead. LOST: During a battle at a site, you may forfeit any or all captives present.", card.getGameText());
    }

    @Override
    protected void PassToHumanShieldWindow(com.gempukku.swccgo.framework.VirtualTableScenario scn) {
        scn.PassResponses("ABOUT_TO_BE_HIT");
    }
}
