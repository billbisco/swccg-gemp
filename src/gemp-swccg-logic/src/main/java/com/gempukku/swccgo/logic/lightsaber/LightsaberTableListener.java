package com.gempukku.swccgo.logic.lightsaber;

import com.gempukku.swccgo.game.SwccgGame;

/** What a lightsaber match needs from outside the game: somebody to say something when the fight turns. */
public interface LightsaberTableListener {
    /**
     * Something happened in the match that a duelist may comment on.
     * @param game  the game
     * @param table the table; say something with {@link LightsaberTable#say}
     * @param event "start", "attack", "hit", "gotHit", "blocked", "canceled", "riposte", "press", "behind", "ahead", "tie", "win" or "lose"
     * @param seat  the duelist it happened to
     */
    default void onDuelEvent(SwccgGame game, LightsaberTable table, String event, String seat) {
    }
}
