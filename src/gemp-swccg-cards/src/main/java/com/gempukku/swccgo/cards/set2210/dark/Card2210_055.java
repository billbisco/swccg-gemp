package com.gempukku.swccgo.cards.set2210.dark;

import com.gempukku.swccgo.cards.set1210.dark.Card1210_055;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.Title;
import java.time.LocalDate;

/**
 * Set: Virtual Block 1
 * Type: Interrupt
 * Subtype: Used
 * Title: Collateral Damage
 * Original version of 1210_55 (Virtual Block 1 release sheet, Dec 2009): "battle damage this battle" (GEMP's text had "damagethis"); same play. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2210_055 extends Card1210_055 {
    public Card2210_055() {
        super();
        setGameText("If you just initiated battle where you have at least two characters (one a trooper and the other a leader), add two battle destiny. Opponent takes no battle damage this battle. OR ▼ one Dewback");
        setLegacyVersion(new LegacyVersion("1210_55", "",
                "Virtual Block 1 release sheet (2009-12-07), card #55; superseded by the PC card list text (by 2012-07-21)", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21)));
    }
}
