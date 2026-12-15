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

    /** The game just got a winner. Piles are still the piles that decided it. Default does nothing. */
    default void onGameFinished(SwccgGame game, String winnerPlayerId, String winReason) {
    }
}
