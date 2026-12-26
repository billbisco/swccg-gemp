package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Hyper Escape
 * Text state: d (Decipher's errata; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Hyper Escape (Decipher Errata 1998)]] and its image
 * (Premiere-L-hyperescape-Decipher-Errata-1998-glossary.png); superseded by the Players Committee Advanced Rulebook
 * 3.0, Appendix A (released 18 January 2016; not in version 2.0 of 2012). Decipher's text still cancels the battle;
 * the current card (Card1_088) only moves the starships and vehicles away. Otherwise this state plays as the bare
 * card (Card1_088).
 */
public class Card1_088d extends Card1_088 {
    public Card1_088d() {
        super();
        setGameText("Cancel a battle just initiated at any system or sector by moving all your starships and vehicles there away.");
        setTextState(new TextState("1_88", "D-E1", "Decipher Glossary Version 2.0 (November 1998)",
                LocalDate.of(1998, 11, 1), LocalDate.of(2016, 1, 18)));
    }

    @Override
    protected boolean cancelsBattle() {
        return true;
    }
}
