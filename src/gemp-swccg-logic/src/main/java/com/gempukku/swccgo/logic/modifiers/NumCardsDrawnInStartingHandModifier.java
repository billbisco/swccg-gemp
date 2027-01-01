package com.gempukku.swccgo.logic.modifiers;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

/**
 * A modifier to the number of cards drawn in starting hand.
 */
public class NumCardsDrawnInStartingHandModifier extends AbstractModifier {
    private int _numCards;
    private int _maxCards;

    /**
     * Creates a modifier to the number of cards drawn in specified player's starting hand.
     * @param source the source of the modifier
     * @param numCards the number of cards
     * @param playerId the player
     */
    public NumCardsDrawnInStartingHandModifier(PhysicalCard source, int numCards, String playerId) {
        this(source, numCards, numCards, playerId);
    }

    /**
     * Creates a modifier that lets the specified player go on drawing cards into the starting hand, one at a time.
     * @param source the source of the modifier
     * @param numCards the number of cards that must be drawn
     * @param maxCards the number of cards at which the player must stop
     * @param playerId the player
     */
    public NumCardsDrawnInStartingHandModifier(PhysicalCard source, int numCards, int maxCards, String playerId) {
        super(source, null, null, null, ModifierType.NUM_CARDS_DRAWN_IN_STARTING_HAND, true);
        _numCards = numCards;
        _maxCards = maxCards;
        _playerId = playerId;
    }

    @Override
    public float getValue(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
        return _numCards;
    }

    public int getMaxCards() {
        return _maxCards;
    }
}
