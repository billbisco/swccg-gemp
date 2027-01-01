package com.gempukku.swccgo.cards.set2261.dark;

import com.gempukku.swccgo.cards.set1261.dark.Card1261_047;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 6.1
 * Type: Interrupt
 * Title: We Have A Prisoner & I Can't Shake Him!
 * Preview of 1261_47: the Players Committee posted its text on 2009-05-30 (Virtual Set 18 preview set).
 * Same play as the released card.
 * The preview is known as text only; no picture of it survives. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2261_047 extends Card1261_047 {
    public Card2261_047() {
        super();
        setGameText("USED: During opponent's deploy phase, ▼ an Imperial of ability < 3 (except an admiral) aboard your starship. LOST: If opponent just lost or forfeited a character from battle, use 1 Force. Character is captured instead (for remainder of turn, you may not deploy Bounty on that character).");
        setLegacyVersion(new LegacyVersion("1261_47", "Preview",
                "PC preview of Virtual Set 18 (text posted 2009-05-30)", LocalDate.of(2009, 5, 30), LocalDate.of(2009, 9, 4)));
    }
}
