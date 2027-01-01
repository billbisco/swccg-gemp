package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.NumCardsDrawnInStartingHandModifier;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect that causes the specified player to draw a specified number of cards when drawing opening hand.
 */
public class ModifyNumCardsDrawnInStartingHandEffect extends AbstractSuccessfulEffect {
    private String _playerId;
    private int _numCards;
    private int _maxCards;

    /**
     * Creates an effect that causes the specified player to draw a specified number of cards when drawing opening hand.
     * @param action the action performing this effect
     * @param playerId the player
     * @param numCards the number of cards
     */
    public ModifyNumCardsDrawnInStartingHandEffect(Action action, String playerId, int numCards) {
        this(action, playerId, numCards, numCards);
    }

    /**
     * Creates an effect that lets the specified player go on drawing cards when drawing opening hand, one at a time.
     * @param action the action performing this effect
     * @param playerId the player
     * @param numCards the number of cards that must be drawn
     * @param maxCards the number of cards at which the player must stop
     */
    public ModifyNumCardsDrawnInStartingHandEffect(Action action, String playerId, int numCards, int maxCards) {
        super(action);
        _playerId = playerId;
        _numCards = numCards;
        _maxCards = maxCards;
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        PhysicalCard source = _action.getActionSource();
        game.getModifiersEnvironment().addUntilEndOfGameModifier(
                new NumCardsDrawnInStartingHandModifier(source, _numCards, _maxCards, _playerId));
    }
}
