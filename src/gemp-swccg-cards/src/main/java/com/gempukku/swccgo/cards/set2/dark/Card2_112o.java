package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Hypo
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Hypo]]; superseded by the Players Committee's Decipher Errata sheet (16 April 2013).
 * As printed it needs a captive present with the IT-O (imprisoned captives came with the errata: "or with an imprisoned
 * captive"), and the added Force drain may be anywhere ("Increase Force drain by 1"; the errata: "where present").
 */
public class Card2_112o extends Card2_112 {
    public Card2_112o() {
        super();
        setGameText("Deploy on IT-O. If present with a captive during your control phase: You may ask one yes-or-no question about the cards in opponent's hand. Opponent must tell the truth or refuse to answer by losing 1 Force. OR Increase Force drain by 1.");
        setTextState(new TextState("2_112", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getCaptiveFilter(PhysicalCard self) {
        return Filters.and(Filters.captive, Filters.not(Filters.imprisoned), Filters.presentWith(self));
    }

    @Override
    protected Filter getForceDrainLocationFilter(PhysicalCard self) {
        return Filters.any;
    }
}
