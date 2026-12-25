package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.TreeMap;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** A rematch after a casual game for two: only when both ask, with the same decks, format and options. */
public class RematchHallTests {
    private static final String FORMAT = "premiere_reflections_gold";
    private PlayNowTestServer _server;
    private Player _leia, _han, _luke;
    private String _gameId;

    @Before
    public void aGameForTwo() throws Exception {
        _server = new PlayNowTestServer();
        _server.hallServer.setOperational();
        var field = SwccgoServer.class.getDeclaredField("_deckDao");
        field.setAccessible(true);
        var decks = (DeckDAO) field.get(_server.swccgoServer);
        when(decks.getDeckForPlayer(any(Player.class), eq("light"))).thenReturn(GuestDecks.deck(PlayNowSide.LIGHT));
        when(decks.getDeckForPlayer(any(Player.class), eq("dark"))).thenReturn(GuestDecks.deck(PlayNowSide.DARK));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        _leia = _server.member(1, "Leia");
        _han = _server.member(2, "Han");
        _luke = _server.member(3, "Luke");
        AwaitingTable opened = _server.hallServer.createNewTable(FORMAT, _leia, "light", false, "a friendly game", true, null, false, null, null, false, "default", false, null);
        HallInfoVisitor view = mock(HallInfoVisitor.class);
        _server.hallServer.processHall(_han, view);
        String table = mockingDetails(view).getInvocations().stream().filter(i -> i.getMethod().getName().equals("visitTable")).findFirst().orElseThrow().getArgument(0);
        _server.hallServer.joinTableAsPlayer(table, _han, "dark", false, null);
        _gameId = opened.getStartedGameId();
    }

    private static String decks(SwccgGameMediator game) {
        TreeMap<String, List<String>> decks = new TreeMap<>();
        for (SwccgGameParticipant player : game.getPlayersPlaying())
            decks.put(player.getPlayerId(), player.getDeck().getCards());
        return decks.toString();
    }

    private void refused(Player player) {
        assertThrows(HallException.class, () -> _server.hallServer.rematch(_gameId, player, true));
    }

    @Test
    public void ARematchStartsWhenBothAskForIt() throws Exception {
        HallServer hall = _server.hallServer;
        SwccgGameMediator game = _server.swccgoServer.getGameById(_gameId);
        //test1: not while they play, and not for anybody else
        refused(_leia);
        game.concede(_han);
        assertTrue(game.isFinished());
        refused(_luke);
        //test2: one asks, the other one sees it; who takes it back does not ask any more
        assertEquals(new HallServer.Rematch(null, false, false), hall.rematch(_gameId, _han, false));
        assertEquals(new HallServer.Rematch(null, false, false), hall.rematch(_gameId, _leia, true));
        assertEquals(new HallServer.Rematch(null, true, false), hall.rematch(_gameId, _han, false));
        hall.rematch(_gameId, _leia, false);
        assertEquals(new HallServer.Rematch(null, false, false), hall.rematch(_gameId, _han, true));
        //test3: both: one new game, which both are told about however often they ask
        HallServer.Rematch started = hall.rematch(_gameId, _leia, true);
        assertNotNull(started.gameId());
        assertNotEquals(_gameId, started.gameId());
        assertEquals(started, hall.rematch(_gameId, _han, true));
        SwccgGameMediator again = _server.swccgoServer.getGameById(started.gameId());
        assertEquals(decks(game), decks(again));
        assertEquals(game.getFormat().getCode(), again.getFormat().getCode());
        assertEquals(game.getGameSetup().toJson(), again.getGameSetup().toJson());
        assertTrue("a private table stays private", again.isPrivate());
        //test4: and once more after that
        again.concede(_leia);
        assertEquals(new HallServer.Rematch(null, false, false), hall.rematch(started.gameId(), _leia, true));
    }

    @Test
    public void WhoWaitsReadsThatTheOtherOneIsGone() throws Exception {
        HallServer hall = _server.hallServer;
        _server.swccgoServer.getGameById(_gameId).concede(_han);
        var field = HallServer.class.getDeclaredField("_runningTables");
        field.setAccessible(true);
        var seen = ((java.util.Map<?, RunningTable>) field.get(hall)).values().iterator().next().getSeenAtEnd();
        //test1: nobody is gone who has not been here yet, or who still asks
        assertFalse(hall.rematch(_gameId, _leia, true).opponentLeft());
        hall.rematch(_gameId, _han, false);
        assertFalse(hall.rematch(_gameId, _leia, true).opponentLeft());
        //test2: the page of the other one is closed, and opened again
        seen.put("Han", System.currentTimeMillis() - 20_000);
        assertTrue(hall.rematch(_gameId, _leia, true).opponentLeft());
        hall.rematch(_gameId, _han, false);
        assertFalse(hall.rematch(_gameId, _leia, true).opponentLeft());
    }
}
