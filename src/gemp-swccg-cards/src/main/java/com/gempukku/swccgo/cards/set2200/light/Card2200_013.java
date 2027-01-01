package com.gempukku.swccgo.cards.set2200.light;

import com.gempukku.swccgo.cards.set601.light.Card601_069;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: Weapons Display (V)
 * Original version of 1200_13: the PC card image, which prints destiny 3 and the uniqueness dot. The
 * Virtual Cards Master List slip (the current card) prints destiny 0 and the dot. Same game text.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2200_013 extends Card601_069 {
    public Card2200_013() {
        super();
        setLegacyVersion(new LegacyVersion("1200_13", "",
                "PC card image (image server folder VirtualDS-Light, file dated 2013-02-25; the image may be older)", LocalDate.of(2013, 2, 25), LocalDate.of(2013, 4, 27)));
    }

    @Override
    public Float getDestiny() {
        return 3f;
    }
}
