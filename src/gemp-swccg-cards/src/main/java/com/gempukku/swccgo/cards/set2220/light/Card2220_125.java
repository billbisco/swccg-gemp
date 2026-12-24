package com.gempukku.swccgo.cards.set2220.light;

import com.gempukku.swccgo.cards.set1220.light.Card1220_125;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 2
 * Type: Effect
 * Title: Hopping Mad
 * Original version of 1220_125 (Virtual Block 2 release sheet, Dec 2009): Mantellian Savrip listed second; same play. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2220_125 extends Card1220_125 {
    public Card2220_125() {
        super();
        setGameText("Deploy on non-[Episode I] C-3PO. Once per turn, you may take How Did We Get Into This Mess?, Mantellian Savrip, Thank The Maker, or We're Doomed into hand from Reserve Deck; reshuffle. If C-3PO present at a battleground, Savrip is immune to Alter. Thank The Maker is a Used Interrupt and treat '5' in its game text as '3'.");
        setLegacyVersion(new LegacyVersion("1220_125", "",
                "Virtual Block 2 release sheet (2009-12-07), card #125; superseded by the PC card list text (by 2012-07-21)", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21)));
    }
}
