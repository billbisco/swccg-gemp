package com.gempukku.swccgo.cards.set2272.light;

import com.gempukku.swccgo.cards.set1272.light.Card1272_014;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 7.2
 * Type: Character
 * Subtype: Rebel/Republic
 * Title: Bail Organa, Father Of Rebellion
 * PC-E2 version of 1272_14: the PC card image, which repeats the release sheet's words, lore "Senator. Leader." included.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2272_2014 extends Card1272_014 {
    public Card2272_2014() {
        super();
        setLore("Senator. Leader.");
        setLegacyVersion(new LegacyVersion("1272_14", "PC-E2",
                "PC card image (image server folder Virtual7-Light, file dated 2013-02-25)", LocalDate.of(2013, 2, 25), LocalDate.of(2013, 4, 27)));
    }
}
