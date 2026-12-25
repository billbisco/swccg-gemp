package com.gempukku.swccgo.cards.effects.usage;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.asking.AskHint;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.actions.GameTextAction;
import com.gempukku.swccgo.logic.effects.AbstractUsageLimitEffect;

/**
 * Remembers that a card activated Force "during opponent's turn". With more than two players that is once between two
 * turns of the player, unless the table chose each opponent's turn; with two players it changes nothing.
 */
public class ForceInOpponentsTurnEffect extends AbstractUsageLimitEffect {
    private final String _playerId;
    private final String _use;

    public ForceInOpponentsTurnEffect(GameTextAction action, String playerId) {
        super(action);
        action.setAskHint(AskHint.ONCE_A_ROUND);
        _playerId = playerId;
        _use = use(action.getActionSource(), action.getGameTextSourceCardId(), action.getGameTextActionId());
    }

    /** Whether the player still may use this text of the card before their next own turn. */
    public static boolean isLeft(SwccgGame game, PhysicalCard card, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        return seats == null || seats.mayActivateForceInOpponentsTurn(playerId, use(card, gameTextSourceCardId, gameTextActionId));
    }

    private static String use(PhysicalCard card, int gameTextSourceCardId, GameTextActionId gameTextActionId) {
        return card.getCardId() + "|" + gameTextSourceCardId + "|" + gameTextActionId;
    }

    @Override
    public FullEffectResult playEffectReturningResult(SwccgGame game) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        if (seats != null)
            seats.activatedForceInOpponentsTurn(_playerId, _use);
        return new FullEffectResult(true);
    }
}
