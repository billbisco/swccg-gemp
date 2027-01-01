package com.gempukku.swccgo.logic.podrace;

import com.gempukku.swccgo.game.SwccgGame;

/**
 * What a Podrace table needs from outside the game: somebody to say something when the race turns.
 */
public interface PodraceTableListener {
    /**
     * Something happened in the race that a racer may comment on.
     * @param game  the game
     * @param table the table; say something with {@link PodraceTable#say}
     * @param event "grid", "lead", "behind", "lap", "hit", "gotHit", "damaged", "bigDraw", "badDraw", "win" or "lose"
     * @param seat  the racer it happened to
     */
    default void onRaceEvent(SwccgGame game, PodraceTable table, String event, String seat) {
    }
}
