package com.gempukku.swccgo.cards.effects;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect that stacks a card from void on a specified card.
 */
public class StackCardFromVoidEffect extends AbstractSuccessfulEffect {
    private PhysicalCard _card;
    private PhysicalCard _stackOn;

    /**
     * Creates an effect that stacks a card from void on a specified card.
     * @param action the action performing this effect
     * @param card the card to stack
     * @param stackOn the card to stack the card on
     */
    public StackCardFromVoidEffect(Action action, PhysicalCard card, PhysicalCard stackOn) {
        super(action);
        _card = card;
        _stackOn = stackOn;
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        if (_card.getZone() == Zone.VOID
                || GameUtils.getZoneFromZoneTop(_card.getZone()) == Zone.UNRESOLVED_DESTINY_DRAW) {
            boolean fromVoid = _card.getZone() == Zone.VOID;
            GameState gameState = game.getGameState();
            if (_action.getPerformingPlayer() != null)
                gameState.sendMessage(_action.getPerformingPlayer() + " stacks " + GameUtils.getCardLink(_card) + " on " + GameUtils.getCardLink(_stackOn));
            else
                gameState.sendMessage(_card.getOwner() + " stacks " + GameUtils.getCardLink(_card) + " on " + GameUtils.getCardLink(_stackOn));
            gameState.removeCardFromZone(_card);
            gameState.stackCard(_card, _stackOn, false, false, false);
            if (fromVoid && _card.getStackedOn() == _stackOn)
                recordGrab(game);
        }
    }

    /** Grabber stacking one card it took from the void. Destiny draws and other stacks are not grabs. */
    private void recordGrab(SwccgGame game) {
        PhysicalCard source = _action.getActionSource();
        if (source == null || source.getCardId() == _card.getCardId())
            return;
        if (!Filters.grabber.accepts(game, source) || !Filters.grabber.accepts(game, _stackOn))
            return;
        String playerId = _action.getPerformingPlayer();
        if (playerId == null)
            playerId = source.getOwner();
        AchievementListener listener = game.getAchievementListener();
        if (listener != null && playerId != null)
            listener.onCardFact(game, playerId, "grab", _card);
    }
}
