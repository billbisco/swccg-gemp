package com.gempukku.swccgo.cards.set2200.light;

import com.gempukku.swccgo.cards.set1200.light.Card1200_012;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: Traffic Control (V)
 * Original version of 1200_12: the PC card image, which prints destiny 3 and no uniqueness dot. The
 * Virtual Cards Master List slip (the current card) prints destiny 0 and the dot. Same game text.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2200_012 extends Card1200_012 {
    public Card2200_012() {
        super();
        setLegacyVersion(new LegacyVersion("1200_12", "",
                "PC card image (image server folder VirtualDS-Light, file dated 2013-02-25; the image may be older)", LocalDate.of(2013, 2, 25), LocalDate.of(2013, 4, 27)));
    }

    @Override
    public Uniqueness getUniqueness() {
        return Uniqueness.UNRESTRICTED;
    }

    @Override
    public Float getDestiny() {
        return 3f;
    }
}
