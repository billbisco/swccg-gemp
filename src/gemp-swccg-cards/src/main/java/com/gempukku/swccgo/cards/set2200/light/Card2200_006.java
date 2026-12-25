package com.gempukku.swccgo.cards.set2200.light;

import com.gempukku.swccgo.cards.set601.light.Card601_064;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: Affect Mind (V)
 * Older version of 1200_6: the PC card image, which prints destiny 5. The Virtual Cards Master List slip
 * (the current card) prints destiny 0. Same game text. The PC shield list of 2009 linked an
 * image of the same file name.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2200_006 extends Card601_064 {
    public Card2200_006() {
        super();
        setLegacyVersion(new LegacyVersion("1200_6", "",
                "PC card image (image server folder VirtualDS-Light, file dated 2013-02-25; the image may be older)", LocalDate.of(2013, 2, 25), LocalDate.of(2013, 4, 27)));
    }

    @Override
    public Float getDestiny() {
        return 5f;
    }
}
