package com.gempukku.swccgo.cards.set2220.dark;

import com.gempukku.swccgo.cards.set1220.dark.Card1220_064;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.Title;
import java.time.LocalDate;
import java.util.List;

/**
 * Set: Virtual Block 2
 * Type: Interrupt
 * Subtype: Used Or Lost
 * Title: Release Your Anger
 * PC-E1 version of 1220_64 (PC card list, 2012): "weapon or lightsaber combat destiny"; same play. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2220_1064 extends Card1220_064 {
    public Card2220_1064() {
        super();
        setGameText("Destiny +2 when drawn for weapon or lightsaber combat destiny. USED: Take Your Powers Are Weak, Old Man into hand from Reserve Deck; reshuffle. LOST: If you just lost a character armed with a non-[Permanent Weapon] lightsaber, lose 1 Force to take that character (or lightsaber) into hand.");
        setLegacyVersion(new LegacyVersion("1220_64", "PC-E1",
                "PC website card list (by 2012-07-21); superseded by the Virtual Cards Master List (2013-04-27)", LocalDate.of(2012, 7, 21), LocalDate.of(2013, 4, 27)));
    }
}
