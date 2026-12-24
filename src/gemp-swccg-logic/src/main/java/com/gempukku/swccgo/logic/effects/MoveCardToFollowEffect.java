package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * An effect that causes the specified card to follow another card (a regular move limited to the ways a card may follow).
 */
public class MoveCardToFollowEffect extends MoveCardAsRegularMoveEffect {
    private final String _playerId;
    private final PhysicalCard _cardToMove;
    private final boolean _forFree;
    private final Filterable _moveTargetFilter;

    /**
     * Creates an effect that causes the specified card to follow another card to a location accepted by the move target filter.
     * @param action the action performing this effect
     * @param performingPlayerId the performing player
     * @param cardToMove the card to move
     * @param forFree true if moving for free, otherwise false
     * @param moveTargetFilter the move target filter
     */
    public MoveCardToFollowEffect(Action action, String performingPlayerId, PhysicalCard cardToMove, boolean forFree, Filterable moveTargetFilter) {
        super(action, performingPlayerId, cardToMove, forFree, false, moveTargetFilter);
        _playerId = performingPlayerId;
        _cardToMove = cardToMove;
        _forFree = forFree;
        _moveTargetFilter = moveTargetFilter;
    }

    @Override
    protected Action getMoveAction(SwccgGame game) {
        return _cardToMove.getBlueprint().getFollowMoveAction(_playerId, game, _cardToMove, _forFree, Filters.and(_moveTargetFilter));
    }
}
