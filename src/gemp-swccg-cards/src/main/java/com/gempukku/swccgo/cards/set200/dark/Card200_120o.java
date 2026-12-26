package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 0
 * Type: Interrupt
 * Subtype: Lost
 * Title: Force Push (V)
 * Text state: o (Printed; docs/legacy-versions.md "Text states")
 * <p>
 * Original text: "ability present" stands after both targets, which plays as the current card. The card image of 31 July 2022 prints the
 * same words. The end date is the day of the first image with the new words, no errata sheet names this card.
 */
public class Card200_120o extends Card200_120 {
    public Card200_120o() {
        super();
        setGameText("Once per game, choose: during battle, use 2 Force to target your Dark Jedi and opponent's character of equal or lesser ability present. Both targets are excluded from battle. OR Exchange two cards from hand with any one card from Force Pile; reshuffle.");
        setTextState(new TextState("200_120", "Printed",
                "Players Committee Virtual Set 0, released 24 September 2014; same words on the card image of 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2014, 9, 24), LocalDate.of(2024, 8, 2)));
    }
}
