package com.gempukku.swccgo.cards.set2220.dark;

import com.gempukku.swccgo.cards.set1220.dark.Card1220_064;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 2
 * Type: Interrupt
 * Subtype: Used Or Lost
 * Title: Release Your Anger
 * Original version of 1220_64 (Virtual Block 2 release sheet, Dec 2009): printed "Destiny +2 with drawn for"; same play. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2220_064 extends Card1220_064 {
    public Card2220_064() {
        super();
        setGameText("Destiny +2 with drawn for lightsaber combat or weapon destiny. USED: Take Your Powers Are Weak, Old Man into hand from Reserve Deck; reshuffle. LOST: If you just lost a character armed with a non-[Permanent Weapon] lightsaber, lose 1 Force to take that character (or lightsaber) into hand.");
        setLegacyVersion(new LegacyVersion("1220_64", "",
                "Virtual Block 2 release sheet (2009-12-07), card #64; superseded by the PC card list rephrase (by 2012-07-21)", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21)));
    }
}
