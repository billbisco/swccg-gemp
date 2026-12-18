package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.util.Collection;

/**
 * Told when the engine queues an effect result. Implementations record awards.
 * They must not change cards, Force, or the winner. swccg-guild/work#1578.
 */
public interface AchievementListener {
    void onEffectResult(SwccgGame game, EffectResult result);

    /** The response window for these results has closed. Default does nothing. */
    default void onResponsesFinished(SwccgGame game, Collection<? extends EffectResult> results) {
    }

    /** A fact that is not itself an effect result. Default does nothing. */
    default void onFact(SwccgGame game, String playerId, String factId) {
    }

    /** Same as {@link #onFact}, plus the card the fact is about. Default does nothing. */
    default void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
    }

    /** Fact id reported when a player is shown cards by a peek (see {@link #reportPeek}). */
    String FACT_PEEKED = "peeked";

    /**
     * Report only: {@code playerId} is being shown cards by a peek (top or bottom of a card pile, a face-down card, the
     * opponent's hand). Does nothing when the game has no achievement listener; it never changes the game.
     */
    static void reportPeek(SwccgGame game, String playerId) {
        AchievementListener listener = game.getAchievementListener();
        if (listener != null && playerId != null)
            listener.onFact(game, playerId, FACT_PEEKED);
    }

    /** The game just got a winner. Piles are still the piles that decided it. Default does nothing. */
    default void onGameFinished(SwccgGame game, String winnerPlayerId, String winReason) {
    }
}
