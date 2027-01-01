package com.gempukku.swccgo.game.asking;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

/**
 * Finds the actions a card has only in an opponent's turn or phase ({@link AskHint#MOMENT}), and those it has once in every
 * turn ({@link AskHint#EACH_TURN}). A card asks a condition such as "during opponent's deploy phase" just before it makes the
 * action, so the condition leaves a note here and the next action made takes it. The note is thrown away before the next card
 * is looked at.
 */
public final class OpponentsMoment {
    private static final ThreadLocal<AskHint> NOTED = new ThreadLocal<>();

    private OpponentsMoment() {
    }

    /** @return the condition itself */
    public static boolean is(boolean opponentsMoment) {
        if (opponentsMoment)
            NOTED.set(AskHint.MOMENT);
        return opponentsMoment;
    }

    /**
     * For a condition "once per turn", in the turn of anybody else, teammates too.
     * @param playerId the player who may, or null for the owner of the card
     * @return the condition itself
     */
    public static boolean isEachTurn(SwccgGame game, PhysicalCard card, String playerId, boolean condition) {
        if (condition && NOTED.get() == null && card.getZone() != null && card.getZone().isInPlay()
                && !(playerId != null ? playerId : card.getOwner()).equals(game.getGameState().getCurrentPlayerId()))
            NOTED.set(AskHint.EACH_TURN);
        return condition;
    }

    /** The hint for the action that is made now, or null. */
    public static AskHint take() {
        AskHint noted = NOTED.get();
        if (noted != null)
            NOTED.remove();
        return noted;
    }

    public static void forget() {
        NOTED.remove();
    }
}
