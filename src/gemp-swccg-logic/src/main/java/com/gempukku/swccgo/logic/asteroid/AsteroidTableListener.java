package com.gempukku.swccgo.logic.asteroid;

import com.gempukku.swccgo.game.SwccgGame;

/** What a dogfight needs from outside the game: pilots who say something when the fight turns. */
public interface AsteroidTableListener {
    /**
     * @param event "start", "asteroid" (hit by one), "nearMiss", "hit" (the own weapon hits), "gotHit", "missed", "low" (the own hull is low), "win" or "lose"
     * @param pilot the one it happened to
     */
    default void onDogfightEvent(SwccgGame game, AsteroidTable table, String event, Dogfighter pilot) {
    }
}
