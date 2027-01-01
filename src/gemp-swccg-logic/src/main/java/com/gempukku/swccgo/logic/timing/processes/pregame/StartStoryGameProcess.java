package com.gempukku.swccgo.logic.timing.processes.pregame;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.story.StoryTable;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;
import com.gempukku.swccgo.logic.timing.processes.turn.BetweenTurnsProcess;

/** The start of a story campaign's game: the campaign lays out the table, in place of starting cards. */
public class StartStoryGameProcess implements GameProcess {
    @Override
    public void process(SwccgGame game) {
        StoryTable.setUp(game);
    }

    @Override
    public GameProcess getNextProcess() {
        return new BetweenTurnsProcess();
    }
}
