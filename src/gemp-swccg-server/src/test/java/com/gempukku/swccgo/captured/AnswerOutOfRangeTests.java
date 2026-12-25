package com.gempukku.swccgo.captured;

import com.gempukku.swccgo.game.capture.CapturedGame;
import org.junit.Test;

import static org.junit.Assert.assertFalse;

/**
 * Captured on a server (docs/errors.md). The game failed with ArrayIndexOutOfBoundsException at MultipleChoiceAwaitingDecision.decisionMade.
 * The table just before the last answer:
 * <pre>
 * Turn of PlayerA135, PLAY_STARTING_CARDS
 * PlayerA135 is asked: Select OK to start game
 * The last answer, by PlayerA135: "99"
 * </pre>
 */
public class AnswerOutOfRangeTests {
    @Test
    public void TheGameGoesOnAfterTheLastAnswer() throws Exception {
        CapturedGame game = Captures.start("AnswerOutOfRange");
        game.playToTheLastAnswer();
        game.giveTheLastAnswer();
        assertFalse(game.game().isCancelled());
    }
}
