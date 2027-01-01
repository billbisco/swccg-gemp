package com.gempukku.swccgo.cards.set2273.light;

import com.gempukku.swccgo.cards.set601.light.Card601_041;
import com.gempukku.swccgo.common.LegacyVersion;
import java.time.LocalDate;

/** Original Communing (Virtual Block 7.3, official text as of 2011-06-03), a version of 1273_33, RECONSTRUCTED (Bill, 2026-11-10): no copy of the first printing survives; the PC news post "5 immediate changes from the CBT" (2011-06-23) gives the PC-E1 errata text and says the errata added "I Can't Believe He's Gone is canceled", so the original is PC-E1 (2273_1033) without that sentence. Replaced by the 2011-06-22/23 CBT errata (PC-E1). Anything Goes only (docs/legacy-versions.md). */
public class Card2273_033 extends Card601_041 {
    public Card2273_033() {
        super();
        setGameText("If your starting location has exactly two [Light Side], play instead of a Starting Interrupt. [download] two always [Immune to Alter] Effects. Deploy on table; [upload] and stack a Jedi here. Luminous Beings: Whenever a Jedi is lost (or placed out of play) from table, may stack it here. Jedi stacked here are 'communing' and considered out of play. You generate +1 Force for each card stacked here. Once per turn, if two cards here, may use 1 Force to look at top card of Reserve Deck, Force Pile, and/or Used Pile; return one card to each deck or pile.");
        setLegacyVersion(new LegacyVersion("1273_33", "",
                "Virtual Block 7.3, first printing (2011-06-03), reconstructed: the PC-E1 text of the PC news post \"5 immediate changes from the CBT\" (2011-06-23) without \"I Can't Believe He's Gone is canceled.\"", LocalDate.of(2011, 6, 3), LocalDate.of(2011, 6, 22)));
    }

    @Override
    protected boolean cancelsICantBelieveHesGone() {
        return false;
    }
}
