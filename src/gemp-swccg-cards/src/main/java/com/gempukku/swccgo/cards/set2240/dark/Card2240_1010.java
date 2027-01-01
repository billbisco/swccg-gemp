package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.set601.dark.Card601_090;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 4
 * Type: Character
 * Subtype: Alien/Imperial
 * Title: Mara Jade With Lightsaber
 * PC-E1 version of 1240_10: the PC card image, which prints "Jabba's Palace" and "power + 1". Same play.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2240_1010 extends Card601_090 {
    public Card2240_1010() {
        super();
        setLore("Ordered to kill Luke Skywalker. Assumed the identity of a dancer named 'Arica' in order to sneak into Jabba's Palace.");
        setGameText("While Luke or Emperor on table, power + 1 and she moves for free. Permanent weapon is •Mara Jade's Lightsaber (may target a character or creature for free; draw two destiny; target hit, and its forfeit = 0, if total destiny > defense value).");
        setLegacyVersion(new LegacyVersion("1240_10", "PC-E1",
                "PC card image (image server folder Virtual4-Dark, file dated 2013-02-25)", LocalDate.of(2013, 2, 25), LocalDate.of(2013, 4, 27)));
    }
}
