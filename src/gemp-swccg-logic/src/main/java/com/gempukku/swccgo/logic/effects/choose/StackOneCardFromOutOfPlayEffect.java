package com.gempukku.swccgo.logic.effects.choose;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.Collections;

/**
 * An effect that stacks a card that is out of play face up on another card.
 */
public class StackOneCardFromOutOfPlayEffect extends AbstractSuccessfulEffect {
    private final PhysicalCard _card;
    private final PhysicalCard _stackOn;

    /**
     * Creates an effect that stacks a card that is out of play face up on another card.
     * @param action the action performing this effect
     * @param card the card that is out of play
     * @param stackOn the card to stack it on
     */
    public StackOneCardFromOutOfPlayEffect(Action action, PhysicalCard card, PhysicalCard stackOn) {
        super(action);
        _card = card;
        _stackOn = stackOn;
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        if (_card.getZone() != Zone.OUT_OF_PLAY) {
            return;
        }
        GameState gameState = game.getGameState();
        gameState.sendMessage(_stackOn.getOwner() + " stacks " + GameUtils.getCardLink(_card) + " from out of play on " + GameUtils.getCardLink(_stackOn));
        gameState.removeCardsFromZone(Collections.singleton(_card));
        gameState.stackCard(_card, _stackOn, false, false, false);
    }
}
