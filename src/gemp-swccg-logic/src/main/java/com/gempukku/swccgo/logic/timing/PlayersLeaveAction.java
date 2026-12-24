package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.SystemQueueAction;
import com.gempukku.swccgo.logic.effects.LoseCardsFromTableSimultaneouslyEffect;

import java.util.Collection;

/**
 * In a game with more than two players: takes the players who are out off the table. Their cards on table are lost by the
 * usual rules (captives are released, what others attached to those cards is lost too); locations stay.
 */
class PlayersLeaveAction extends SystemQueueAction {

    PlayersLeaveAction(SwccgGame game) {
        for (final String playerId : game.getGameState().getSeatsInPlay().getLeaving()) {
            appendEffect(new PassthruEffect(this) {
                @Override
                protected void doPlayEffect(SwccgGame game) {
                    Collection<PhysicalCard> cards = Filters.filterAllOnTable(game, Filters.and(Filters.owner(playerId), Filters.not(Filters.location)));
                    if (!cards.isEmpty())
                        insertEffect(new LoseCardsFromTableSimultaneouslyEffect(PlayersLeaveAction.this, cards, false, true));
                }
            });
            appendEffect(new PassthruEffect(this) {
                @Override
                protected void doPlayEffect(SwccgGame game) {
                    GameState gameState = game.getGameState();
                    String nextPlayer = gameState.getNextPlayer(playerId);
                    game.getModifiersEnvironment().passOnNextTurnModifiers(playerId, nextPlayer);
                    game.getActionsEnvironment().passOnNextTurnActionProxies(playerId, nextPlayer);
                    gameState.playerLeavesTable(playerId);
                }
            });
        }
    }
}
