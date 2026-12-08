package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.game.SwccgGame;

/**
 * Told when the engine queues an effect result. Implementations record awards.
 * They must not change cards, Force, or the winner. swccg-guild/work#1578.
 */
public interface AchievementListener {
    void onEffectResult(SwccgGame game, EffectResult result);

    /** A fact that is not itself an effect result. Default does nothing. */
    default void onFact(SwccgGame game, String playerId, String factId) {
    }
}
