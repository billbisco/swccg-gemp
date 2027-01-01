package com.gempukku.swccgo.cards.set2200.dark;

import com.gempukku.swccgo.cards.set1200.dark.Card1200_016;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: After Her! (V)
 * Older version of 1200_16: the PC card image, which prints destiny 5. The Virtual Cards Master List slip
 * (the current card) prints destiny 0. Same game text.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2200_016 extends Card1200_016 {
    public Card2200_016() {
        super();
        setLegacyVersion(new LegacyVersion("1200_16", "",
                "PC card image (image server folder VirtualDS-Dark, file dated 2013-02-25; the image may be older)", LocalDate.of(2013, 2, 25), LocalDate.of(2013, 4, 27)));
    }

    @Override
    public Float getDestiny() {
        return 5f;
    }
}
