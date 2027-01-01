package com.gempukku.swccgo.cards.set2200.dark;

import com.gempukku.swccgo.cards.set601.dark.Card601_036;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: Firepower (V)
 * Older version of 1200_1: the PC card image, which prints destiny 3. The Virtual Cards Master List slip
 * (the current card) prints destiny 0. Same game text.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2200_1001 extends Card601_036 {
    public Card2200_1001() {
        super();
        setLegacyVersion(new LegacyVersion("1200_1", "PC card image",
                "PC card image (image server folder VirtualDS-Dark, file dated 2013-02-25; the image may be older)", LocalDate.of(2013, 2, 25), LocalDate.of(2013, 4, 27)));
    }

    @Override
    public Float getDestiny() {
        return 3f;
    }
}
