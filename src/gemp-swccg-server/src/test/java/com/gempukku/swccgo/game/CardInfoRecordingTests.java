package com.gempukku.swccgo.game;

import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Card infos for replays are worked out only when something happened since the last question: in big games they cost most. */
public class CardInfoRecordingTests {
    private int _workedOut;
    private String _info = "Power: 3";

    private static long infos(GameCommunicationChannel replay) {
        return replay.consumeGameEvents().stream().filter(event -> event.getType() == GameEvent.Type.CI).count();
    }

    private static void ask(GameCommunicationChannel... replays) {
        YesNoDecision question = new YesNoDecision("Optional responses");
        for (GameCommunicationChannel replay : replays)
            replay.decisionRequired("p1", question);
    }

    @Test
    public void InfosAreWorkedOutAgainOnlyWhenSomethingHappened() {
        PhysicalCard card = mock(PhysicalCard.class);
        when(card.getCardId()).thenReturn(7);
        CardInfoRecording recording = new CardInfoRecording(() -> List.of(card), cardId -> {
            _workedOut++;
            return _info;
        });
        GameCommunicationChannel first = recording.channelFor("p1"), second = recording.channelFor("p2");

        //test1: the first question: both replays get the info, worked out once
        ask(first, second);
        assertEquals(1, _workedOut);
        assertEquals(1, infos(first));
        assertEquals(1, infos(second));

        //test2: question after question, nothing in between: not again
        for (int i = 0; i < 5; i++)
            ask(first, second);
        assertEquals(1, _workedOut);
        assertEquals(0, infos(first));

        //test3: something happened: again, and a change is written in both
        _info = "Power: 5";
        first.sendMessage("Luke gets stronger");
        second.sendMessage("Luke gets stronger");
        ask(first, second);
        assertEquals(2, _workedOut);
        assertEquals(1, infos(first));
        assertEquals(1, infos(second));

        //test4: the table is sent anew (an undo): the info is written again although it is the same
        first.setPlayerOrder(List.of("p1", "p2"));
        second.setPlayerOrder(List.of("p1", "p2"));
        ask(first, second);
        assertEquals(1, infos(first));
        assertEquals(1, infos(second));
    }
}
