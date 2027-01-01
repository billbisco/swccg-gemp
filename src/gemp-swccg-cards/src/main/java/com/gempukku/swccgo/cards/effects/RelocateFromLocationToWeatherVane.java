package com.gempukku.swccgo.cards.effects;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.effects.ReleaseCaptivesEffect;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.RelocateToWeatherVaneResult;

import java.util.List;

/**
 * An effect that relocates a card from a location to Weather Vane. Captives that it escorts are released first (Advanced Rulebook, Weather Vane).
 */
public class RelocateFromLocationToWeatherVane extends AbstractSubActionEffect {
    private PhysicalCard _card;

    /**
     * Creates an effect that relocates a card from a location to Weather Vane.
     * @param action the action performing this effect
     * @param card the card to relocate to Weather Vane
     */
    public RelocateFromLocationToWeatherVane(Action action, PhysicalCard card) {
        super(action);
        _card = card;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(SwccgGame game) {
        SubAction subAction = new SubAction(_action);
        if (Filters.at(Filters.location).accepts(game, _card) && Filters.findFirstActive(game, null, Filters.Weather_Vane) != null) {
            List<PhysicalCard> captives = game.getGameState().getCaptivesOfEscort(_card);
            if (!captives.isEmpty())
                subAction.appendEffect(new ReleaseCaptivesEffect(subAction, captives, true));
        }
        subAction.appendEffect(new PassthruEffect(subAction) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                relocate(game);
            }
        });
        return subAction;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return true;
    }

    private void relocate(SwccgGame game) {
        GameState gameState = game.getGameState();
        if (Filters.at(Filters.location).accepts(game, _card)) {
            Zone fromZone = _card.getZone();
            PhysicalCard weatherVane = Filters.findFirstActive(game, null, Filters.Weather_Vane);
            if (weatherVane != null) {
                // Restore the card back to "normal" and give it a new card id before attaching
                gameState.invertCard(game, _card, false);
                gameState.turnCardSideways(game, _card, true);
                boolean disarmed = _card.isDisarmed();
                gameState.clearCardStats(_card);
                // A Disarmed character is still Disarmed on Weather Vane
                _card.setDisarmed(disarmed);
                gameState.relocateCardAsStacked(_card, weatherVane, false, true);
                gameState.sendMessage(GameUtils.getCardLink(_card) + " is relocated to " + GameUtils.getCardLink(weatherVane));
                game.getActionsEnvironment().emitEffectResult(new RelocateToWeatherVaneResult(_action.getPerformingPlayer(), _card, fromZone));
            }
        }
    }
}
