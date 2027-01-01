package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 7
 * Title: This is MY Ship!
 * Text state: o1 (PC-E1, 3 June 2023; docs/legacy-versions.md "Text states")
 * <p>
 * Plays as the first printing: the errata only adds "reshuffle" and moves the "for -1 Force each".
 */
public class Card207_015o1 extends Card207_015o {
    public Card207_015o1() {
        setGameText("USED: Deploy Ghost and Hera simultaneously (for -1 Force each) from your hand and/or Reserve Deck; reshuffle. LOST: If Chopper, Ezra, Hera, Kanan, Sabine, or Zeb in a battle, they each add 1 to your total battle destiny.");
        setTextState(new TextState("207_15", "PC-E1",
                "Players Committee \"Current Rulings and Errata\", 3 June 2023; the card image, marked \"E1\", is of 31 May 2023",
                LocalDate.of(2023, 6, 3), LocalDate.of(2024, 12, 30)));
    }
}
