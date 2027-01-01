package com.gempukku.swccgo.cards.set7.dark;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** The printed text of Pride Of The Empire: every test of the current card runs on it. */
public class Card_7_236o_Tests extends Card_7_236_Tests {
    @Override
    protected String CardId() {
        return "7_236o";
    }

    @Test
    public void PrideOfTheEmpirePrintedHasItsOwnGameText() {
        var card = GetScenario().GetDSCard("card").getBlueprint();
        assertEquals("Printed", card.getTextState().label());
        assertEquals("7_236", card.getTextState().currentId());
        assertEquals("If you just won a battle in which opponent lost a starship, deploy on your participating starfighter. Once during each of opponent's move phases, opponent loses 1 Force (2 if starfighter is a TIE/ln). Also, that starfighter is power +2. (Immune to Control.)", card.getGameText());
    }
}
