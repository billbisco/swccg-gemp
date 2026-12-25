package com.gempukku.swccgo.cards.set2200.dark;

import com.gempukku.swccgo.cards.set601.dark.Card601_037;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: I Find Your Lack Of Faith Disturbing (V)
 * Original version of 1200_2: the PC card image, which prints destiny 5 and no uniqueness dot. The
 * Virtual Cards Master List slip (the current card) prints destiny 0 and the dot. Same game text.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2200_002 extends Card601_037 {
    public Card2200_002() {
        super();
        setLegacyVersion(new LegacyVersion("1200_2", "",
                "PC card image (image server folder VirtualDS-Dark, file dated 2013-02-25; the image may be older)", LocalDate.of(2013, 2, 25), LocalDate.of(2013, 4, 27)));
    }

    @Override
    public Uniqueness getUniqueness() {
        return Uniqueness.UNRESTRICTED;
    }

    @Override
    public Float getDestiny() {
        return 5f;
    }
}
