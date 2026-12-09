package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.game.SwccgGame;

/**
 * One script the automated test and a live Test game both run.
 * The test builds a {@code VirtualTableScenario} and calls {@link #play}.
 * The live game seats the logged-in player and calls the same method.
 */
public interface GameScenario {
    String id();

    String name();

    void play(SwccgGame game, String humanId);
}
