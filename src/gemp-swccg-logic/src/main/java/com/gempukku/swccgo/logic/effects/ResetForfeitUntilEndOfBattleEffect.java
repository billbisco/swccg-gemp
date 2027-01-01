package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.ActionsEnvironment;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersEnvironment;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.modifiers.ResetForfeitModifier;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.timing.results.ResetOrModifyCardAttributeResult;

/**
 * An effect that resets the forfeit value of a card until end of the battle.
 */
public class ResetForfeitUntilEndOfBattleEffect extends AbstractSuccessfulEffect {
    private PhysicalCard _cardToReset;
    private float _resetValue;

    /**
     * Creates an effect that resets the forfeit value of a card until end of the battle.
     * @param action the action performing this effect
     * @param cardToReset the card whose forfeit value is reset
     * @param resetValue the reset value
     */
    public ResetForfeitUntilEndOfBattleEffect(Action action, PhysicalCard cardToReset, float resetValue) {
        super(action);
        _cardToReset = cardToReset;
        _resetValue = resetValue;
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        String performingPlayerId = _action.getPerformingPlayer();

        if (gameState.isDuringBattle()) {

            // Check if card's forfeit may not be reduced
            float currentForfeit = modifiersQuerying.getForfeit(gameState, _cardToReset);
            if (_resetValue < currentForfeit && modifiersQuerying.isProhibitedFromHavingForfeitReduced(gameState, _cardToReset)) {
                gameState.sendMessage(GameUtils.getCardLink(_cardToReset) + "'s forfeit is prevented from being reduced to " + _resetValue);
                return;
            }

            ActionsEnvironment actionsEnvironment = game.getActionsEnvironment();
            ModifiersEnvironment modifiersEnvironment = game.getModifiersEnvironment();
            PhysicalCard source = _action.getActionSource();

            gameState.sendMessage(GameUtils.getCardLink(_cardToReset) + "'s forfeit is reset to " + GuiUtils.formatAsString(_resetValue) + " until end of battle");
            gameState.cardAffectsCard(performingPlayerId, source, _cardToReset);

            // Filter for same card while it is in play
            Filter cardFilter = Filters.and(Filters.sameCardId(_cardToReset), Filters.in_play);

            modifiersEnvironment.addUntilEndOfBattleModifier(
                    new ResetForfeitModifier(source, cardFilter, _resetValue));

            actionsEnvironment.emitEffectResult(new ResetOrModifyCardAttributeResult(performingPlayerId, _cardToReset));
        }
    }
}
