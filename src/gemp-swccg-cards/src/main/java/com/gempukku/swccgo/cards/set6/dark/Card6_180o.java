package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Jabba's Palace
 * Type: Weapon
 * Title: Vibro-Ax
 * Text state: o (as printed, 29 April 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Vibro-Ax (Dark)]] and its Decipher archive scan (JabbasPalace-D-vibroax-decipher-archive.gif); superseded by [[Vibro-Ax (Dark) (PC Errata)]].
 * The printed text has no "a character" after "May target"; the excluding comparison is by power, so it plays as the bare card.
 * The errata: Players Committee "Decipher Errata" sheet (PDF made on 16 April 2013).
 */
public class Card6_180o extends Card6_180 {
    public Card6_180o() {
        super();
        setGameText("Use 3 Force to deploy on any alien warrior. Adds 1 to power. May target using 1 Force. Both players draw destiny. Target immediately excluded from battle if warrior's power + your destiny > target's power + opponent's destiny.");
        setTextState(new TextState("6_180", "Printed",
                "Jabba's Palace printing (Decipher, 29 April 1998)",
                LocalDate.of(1998, 4, 29), LocalDate.of(2013, 4, 16)));
    }
}
