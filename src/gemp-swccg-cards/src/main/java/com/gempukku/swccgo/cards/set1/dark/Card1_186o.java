package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Type: Character
 * Title: LIN-V8M (Elleyein-Veeateemm)
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * Printed Premiere (1995) text, from wiki.swccg.com [[LIN-V8M (Elleyein-Veeateemm)]]; reworded by [[LIN-V8M
 * (Elleyein- Veeateemm) (PC Errata)]] (printed text superseded by the Decipher Glossary Version 2.0 (November 1998),
 * entry of its counterpart LIN-V8K). "Lays mines" names no game action (Premiere has no mines), so only the defuse
 * ability plays. So this state reuses the current card's (Card1_186) game text code and differs only in its text and
 * text-state information.
 */
public class Card1_186o extends Card1_186 {
    public Card1_186o() {
        super();
        setGameText("Lays mines. OR At any time during your turn, may use 1 Force to 'defuse' (lose) any one mine at same site.");
        setTextState(new TextState("1_186", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }
}
