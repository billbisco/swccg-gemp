package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * This effect result is triggered when cards are exchanged with a card pile and the card pile was not shuffled.
 */
public class ExchangedCardsInCardPileResult extends EffectResult {
    private final PhysicalCard _source;
    private final Collection<PhysicalCard> _cardsPlacedInCardPile;

    /**
     * Creates an effect result that is triggered when a cards are exchanged with a card pile and the card pile was not shuffled.
     * @param action the action performing this effect result
     * @param cardsPlacedInCardPile the cards placed in the card pile by the exchange
     */
    public ExchangedCardsInCardPileResult(Action action, Collection<PhysicalCard> cardsPlacedInCardPile) {
        super(Type.EXCHANGE_WITH_CARD_PILE, action.getPerformingPlayer());
        _source = action.getActionSource();
        _cardsPlacedInCardPile = new ArrayList<PhysicalCard>(cardsPlacedInCardPile);
    }

    /**
     * Gets the card that performed the exchange.
     * @return the card, or null
     */
    public PhysicalCard getSource() {
        return _source;
    }

    /**
     * Gets the cards placed in the card pile by the exchange.
     * @return the cards
     */
    public Collection<PhysicalCard> getCardsPlacedInCardPile() {
        return Collections.unmodifiableCollection(_cardsPlacedInCardPile);
    }

    /**
     * Gets the text to show to describe the effect result.
     * @param game the game
     * @return the text
     */
    @Override
    public String getText(SwccgGame game) {
        return "Exchanged cards with a card pile";
    }
}
