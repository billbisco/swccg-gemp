package com.gempukku.swccgo.game;

import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.Mockito.mock;

/** Replays with card infos of a test game that has no mediator of its own. */
public final class CardInfoRecordingAccess {
    private final SwccgGameMediator _mediator;
    private final CardInfoRecording _recording;

    public CardInfoRecordingAccess(DefaultSwccgGame game, List<String> players) throws Exception {
        SwccgGameParticipant[] participants = players.stream()
                .map(player -> new SwccgGameParticipant(player, new SwccgDeck(player))).toArray(SwccgGameParticipant[]::new);
        _mediator = new SwccgGameMediator("1", mock(SwccgFormat.class), null, participants,
                mock(SwccgCardBlueprintLibrary.class), 3600, true, false, false, false, 60, false, false);
        Field field = SwccgGameMediator.class.getDeclaredField("_swccgoGame");
        field.setAccessible(true);
        field.set(_mediator, game);
        _recording = new CardInfoRecording(_mediator);
    }

    public GameCommunicationChannel channelFor(String player) {
        return _recording.channelFor(player);
    }

    /** What the inspector shows this player in the game now. */
    public String live(String player, int cardId) {
        return _mediator.cardInfoFor(player, cardId);
    }
}
