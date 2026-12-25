package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * The effect result that is emitted once after a player retrieved Force, when all cards of that retrieval were retrieved.
 */
public class ForceRetrievalCompletedResult extends EffectResult {
    private final List<PhysicalCard> _cardsRetrieved;

    /**
     * Creates an effect result that is emitted once after a player retrieved Force.
     * @param playerId the player
     * @param cardsRetrieved the cards retrieved
     */
    public ForceRetrievalCompletedResult(String playerId, Collection<PhysicalCard> cardsRetrieved) {
        super(Type.FORCE_RETRIEVAL_COMPLETED, playerId);
        _cardsRetrieved = new ArrayList<PhysicalCard>(cardsRetrieved);
    }

    /**
     * Gets the number of cards retrieved.
     * @return the number of cards
     */
    public int getAmountOfForceRetrieved() {
        return _cardsRetrieved.size();
    }

    /**
     * Gets the cards retrieved.
     * @return the cards
     */
    public List<PhysicalCard> getCardsRetrieved() {
        return Collections.unmodifiableList(_cardsRetrieved);
    }

    /**
     * Gets the text to show to describe the effect result.
     * @param game the game
     * @return the text
     */
    @Override
    public String getText(SwccgGame game) {
        return "Just retrieved " + getAmountOfForceRetrieved() + " Force";
    }
}
