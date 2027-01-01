package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Frustration
 * Text state: d (Decipher errata; docs/legacy-versions.md "Text states")
 * <p>
 * Decipher Glossary 2.0 (November 1998): opponent must deploy the targeted card itself, or that card is lost if it
 * is still in hand. The current card (Card4_142) is satisfied by, and takes, any card of the same title.
 */
public class Card4_142d extends Card4_142 {
    public Card4_142d() {
        super();
        setGameText("During your control phase, peek at opponent's hand and target one non-Interrupt card you find there that has a deploy cost < total number of [Light Side Force] icons on table. Opponent must deploy target by the end of your next turn, or it is lost (if still in hand).");
        setTextState(new TextState("4_142", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2017, 5, 31)));
    }

    @Override
    protected Filter getObligationFilter(PhysicalCard targetedCard) {
        return Filters.samePermanentCardId(targetedCard);
    }

    @Override
    protected String getObligationText(String playerId) {
        return "it by the end of " + playerId + "'s next turn, or it is lost (if still in hand)";
    }
}
