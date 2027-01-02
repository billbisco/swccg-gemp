package com.gempukku.swccgo.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The decision record on disk while a game goes on (#1902). */
public class KeptDecisionsTests {
    @TempDir
    File _root;

    private KeptDecisions server() {
        return new KeptDecisions(() -> _root);
    }

    @Test
    public void EveryAnswerIsOnDiskWhenTheServerStops() {
        //test1: whenever the server stops, a new one reads each answer up to there, with its hashes
        GameSaveHeader header = new GameSaveHeader();
        header.gameId = "game";
        KeptDecisions running = server();
        running.begin(header);
        DecisionLog expected = new DecisionLog();
        for (int i = 1; i <= 130; i++) {
            String answer = i % 7 == 0 ? "a\tb\nc" : String.valueOf(i), hash = "h" + i;
            running.answered("game", "Bill", answer, () -> hash);
            expected.add("Bill", answer, hash);
            assertEquals(expected.getEntries(), server().read("game").getEntries());
        }
        long growing = server().logBytes("game");
        running.finish("game", () -> "end");
        expected.markLast("end");
        assertEquals(expected.getEntries(), server().read("game").getEntries());
        assertTrue(server().logBytes("game") < growing, "written again in one piece at the end");
        //test2: nothing is added to a game that is over
        running.answered("game", "Bill", "late", () -> "x");
        assertEquals(130, server().read("game").size());
    }
}
