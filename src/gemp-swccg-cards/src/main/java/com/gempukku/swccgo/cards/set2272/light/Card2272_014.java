package com.gempukku.swccgo.cards.set2272.light;

import com.gempukku.swccgo.cards.set1272.light.Card1272_014;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 7.2
 * Type: Character
 * Subtype: Rebel/Republic
 * Title: Bail Organa, Father Of Rebellion
 * Original version of 1272_14: the Virtual Block 7.2 release sheet, lore "Senator. Leader." (the Virtual Cards Master List,
 * the current card, prints "Leader. Senator.").
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2272_014 extends Card1272_014 {
    public Card2272_014() {
        super();
        setLore("Senator. Leader.");
        setLegacyVersion(new LegacyVersion("1272_14", "",
                "Virtual Block 7.2 release sheet (2010-12-15), card #03", LocalDate.of(2010, 12, 15), LocalDate.of(2012, 7, 21)));
    }
}
