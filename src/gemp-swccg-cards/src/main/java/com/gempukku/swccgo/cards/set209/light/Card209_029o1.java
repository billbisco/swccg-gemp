package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 9
 * Type: Objective
 * Title: They Have No Idea We're Coming / Until We Win, Or The Chances Are Spent
 * Text state: o1 (PC-E1, 9 September 2019; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E1: the errata is on the 7 side only (Card209_029o1_BACK); this side plays as printed.
 */
public class Card209_029o1 extends Card209_029o {
    public Card209_029o1() {
        super();
        setGameText("Deploy Scarif system, Data Vault (with Stardust there), and Massassi War Room. For remainder of game, you may not deploy Jedi. Baze, Chirrut, and Rebel troopers are spies. While this side up, once per turn, may [download] a Rebel starship (except Home One or [Reflections III] Falcon) or a Scarif site. Each player's characters (except Imperials and spies) and vehicles deploy +2 to Scarif sites that player does not occupy. Flip this card if you control two Scarif locations.");
        setTextState(new TextState("209_29", "PC-E1",
                "Players Committee \"Errata Sheet 2019 Fall\", official text as of 9 September 2019; the card image is of 26 September 2019",
                LocalDate.of(2019, 9, 9), LocalDate.of(2020, 10, 14)));
    }
}
