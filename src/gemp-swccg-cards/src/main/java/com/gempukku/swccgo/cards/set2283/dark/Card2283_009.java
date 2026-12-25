package com.gempukku.swccgo.cards.set2283.dark;

import com.gempukku.swccgo.cards.set1283.dark.Card1283_009;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 8.3
 * Type: Device
 * Title: Carbonite Chamber Console (V)
 * Preview of 1283_9: the text of the 8.3 preview set, known from the PC forum (2012-12-26).
 * The release sheet adds "and Uutkik" to the immunity.
 * The preview is known as text only; no picture of it survives. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2283_009 extends Card1283_009 {
    public Card2283_009() {
        super();
        setGameText("Deploy on Carbonite Chamber. Once per game may use 3 Force to ▲ [Virtual Block 6] [Jabba's Palace] Boba Fett. While Jabba's Prize on Tatooine, once per game may ▲ Audience Chamber, and you may add 1 to your destiny draws in battle anywhere. Immune to Sabotage.");
        setLegacyVersion(new LegacyVersion("1283_9", "Preview",
                "PC preview of Virtual Block 8.3 (quoted on the PC forum 2012-12-26)", LocalDate.of(2012, 12, 26), LocalDate.of(2013, 3, 28)));
    }

    @Override
    protected boolean immuneToUutkik() {
        return false;
    }
}
