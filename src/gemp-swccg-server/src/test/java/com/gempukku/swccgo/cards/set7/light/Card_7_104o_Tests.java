package com.gempukku.swccgo.cards.set7.light;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** The printed text of Stay Sharp!: every test of the current card runs on it. */
public class Card_7_104o_Tests extends Card_7_104_Tests {
    @Override
    protected String CardId() {
        return "7_104o";
    }

    @Test
    public void StaySharpPrintedHasItsOwnGameText() {
        var card = GetScenario().GetLSCard("stay_sharp").getBlueprint();
        assertEquals("Printed", card.getTextState().label());
        assertEquals("7_104", card.getTextState().currentId());
        assertEquals("During your control phase, fire one of your starship weapons (for free). If Han or any gunner is aboard that starship, may add 2 to destiny draw. 'Hit' target is lost. OR If you just fired a weapon in battle, add that weapon's destiny number to your total power.", card.getGameText());
    }
}
