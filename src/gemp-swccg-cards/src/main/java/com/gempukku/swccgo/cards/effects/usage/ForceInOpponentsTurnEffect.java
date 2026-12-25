package com.gempukku.swccgo.cards.effects.usage;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.asking.AskHint;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.actions.GameTextAction;
import com.gempukku.swccgo.logic.effects.AbstractUsageLimitEffect;

/**
 * Remembers that a card gave Force in the turn of somebody else: "during opponent's turn", or "once per turn"
 * ({@link ForcePerTurnEffect}). With more than two players that is once between two turns of the player, unless the table
 * chose each turn; the player's own turn counts by itself. With two players it changes nothing.
 */
public class ForceInOpponentsTurnEffect extends AbstractUsageLimitEffect {
    private final GameTextAction _gameTextAction;
    private final String _playerId;

    public ForceInOpponentsTurnEffect(GameTextAction action, String playerId) {
        super(action);
        action.setAskHint(AskHint.ONCE_A_ROUND);
        _gameTextAction = action;
        _playerId = playerId;
    }

    /**
     * Whether the player may use this text of the card now.
     * @param times how often in one turn
     */
    public static boolean isLeft(SwccgGame game, PhysicalCard card, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId, int times) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        String player = playerId != null ? playerId : card.getOwner();
        return seats == null || player.equals(game.getGameState().getCurrentPlayerId())
                || seats.mayUseForForceInOthersTurn(player, use(card, gameTextSourceCardId, gameTextActionId), times);
    }

    static void note(SwccgGame game, GameTextAction action, String playerId) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        PhysicalCard card = action.getActionSource();
        String player = playerId != null ? playerId : card.getOwner();
        if (seats != null && !player.equals(game.getGameState().getCurrentPlayerId()))
            seats.usedForForceInOthersTurn(player, use(card, action.getGameTextSourceCardId(), action.getGameTextActionId()));
    }

    /** Copies of an Interrupt count together. */
    private static String use(PhysicalCard card, int gameTextSourceCardId, GameTextActionId gameTextActionId) {
        return (card.getBlueprint().getCardCategory() == CardCategory.INTERRUPT ? card.getTitle() : card.getCardId() + "|" + gameTextSourceCardId) + "|" + gameTextActionId;
    }

    @Override
    public FullEffectResult playEffectReturningResult(SwccgGame game) {
        note(game, _gameTextAction, _playerId);
        return new FullEffectResult(true);
    }
}
