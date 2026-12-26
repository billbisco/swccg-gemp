package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Virtual Set 5: A Dark Time
 * Title: Scrambled Transmission (V)
 * Text state: o2 (revised slip, 19 June 2003; docs/legacy-versions.md "Text states")
 * <p>
 * As the first slip (Card1105_018o), but Monnok may look at and remove the cards, as on the current card.
 */
public class Card1105_018o2 extends Card1105_018o {
    public Card1105_018o2() {
        super();
        setGameText("Deploy on table. Opponent may not look at or remove cards from your hand while you hold < 13 cards (except with Monnok). Once per turn, you may peek at any face down card just placed on table, [upload] Logistical Delay, or lose 2 Force to cancel a Political Effect. [Immune to Alter]");
        setTextState(new TextState("1105_18", "PC-E1",
                "Revised Virtual Set 5 slip (19 June 2003)",
                LocalDate.of(2003, 6, 19), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Filter getCardsKeptOffHand() {
        return Filters.except(Filters.Monnok);
    }
}
