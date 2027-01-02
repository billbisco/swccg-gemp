package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.save.GameSave;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.GameStateHash;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Two-player games between people are saved, listed, continued from a lobby table, and conceded. */
public class PairSaveHallTests {
    private static final String FORMAT = "premiere_reflections_gold";
    private static final GameSaveCodec CODEC = new GameSaveCodec(VirtualTableScenario._cardLibrary,
            VirtualTableScenario._formatLibrary, SaveBuild.current());

    static final class TestClock extends Clock {
        long now = 1_000_000_000_000L;

        void advance(Duration d) {
            now += d.toMillis();
        }

        @Override
        public long millis() {
            return now;
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochMilli(now);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    private InMemoryGameSaveDAO _dao;
    private TestClock _clock;
    private PlayNowTestServer _server;
    private Player _leia, _han, _luke, _wedge;

    @BeforeEach
    public void setUp() throws Exception {
        _dao = new InMemoryGameSaveDAO();
        _clock = new TestClock();
        startServer();
    }

    private void startServer() throws Exception {
        _server = new PlayNowTestServer();
        _server.hallServer.setOperational();
        var field = SwccgoServer.class.getDeclaredField("_deckDao");
        field.setAccessible(true);
        var decks = (DeckDAO) field.get(_server.swccgoServer);
        when(decks.getDeckForPlayer(any(Player.class), eq("light"))).thenReturn(GuestDecks.deck(PlayNowSide.LIGHT));
        when(decks.getDeckForPlayer(any(Player.class), eq("dark"))).thenReturn(GuestDecks.deck(PlayNowSide.DARK));
        GameRecorder.GameRecordingInProgress recording = mock(GameRecorder.GameRecordingInProgress.class);
        when(_server.gameRecorder.recordGame(any(), anyString(), anyString(), anyMap())).thenReturn(recording);
        when(_server.gameRecorder.recordGame(any(), anyString(), anyString(), anyMap(), anyMap())).thenReturn(recording);
        _server.hallServer.enablePairSaves(_dao, CODEC, _clock, Duration.ofDays(15));
        _leia = _server.member(1, "Leia");
        _han = _server.member(2, "Han");
        _luke = _server.member(3, "Luke");
        _wedge = _server.member(4, "Wedge");
    }

    private String startGame(Player light, Player dark) throws Exception {
        AwaitingTable opened = _server.hallServer.createNewTable(FORMAT, light, "light", false, "a friendly game",
                true, null, false, null, null, false, "default", false, null);
        HallInfoVisitor view = mock(HallInfoVisitor.class);
        _server.hallServer.processHall(dark, view);
        String table = org.mockito.Mockito.mockingDetails(view).getInvocations().stream()
                .filter(i -> i.getMethod().getName().equals("visitTable")).findFirst().orElseThrow().getArgument(0);
        _server.hallServer.joinTableAsPlayer(table, dark, "dark", false, null);
        return opened.getStartedGameId();
    }

    private SwccgGameMediator game(String gameId) {
        return _server.swccgoServer.getGameById(gameId);
    }

    private static int turns(SwccgGameMediator m) {
        return m.getGameState().getPlayersLatestTurnNumber(m.getGameState().getDarkPlayer())
                + m.getGameState().getPlayersLatestTurnNumber(m.getGameState().getLightPlayer());
    }

    private static int signup(SwccgGameMediator m, Player player) throws Exception {
        int[] channel = {-1};
        ParticipantCommunicationVisitor visitor = mock(ParticipantCommunicationVisitor.class);
        org.mockito.Mockito.doAnswer(i -> channel[0] = i.getArgument(0)).when(visitor).visitChannelNumber(org.mockito.ArgumentMatchers.anyInt());
        m.signupUserForGame(player, visitor);
        m.processVisitor(m.getCommunicationChannel(player, channel[0]), channel[0], player.getName(), visitor);
        return channel[0];
    }

    private static void playUntilTurn(SwccgGameMediator m, Player light, Player dark, int turn) throws Exception {
        int lightChannel = signup(m, light);
        int darkChannel = signup(m, dark);
        BeginnerAi ai = new BeginnerAi();
        for (int i = 0; i < 4000 && turns(m) < turn && !m.isFinished(); i++) {
            boolean answered = false;
            for (Player player : List.of(light, dark)) {
                AwaitingDecision decision = m.getAwaitingDecision(player.getName());
                if (decision == null)
                    continue;
                ai.setGame(m.getSaveRoot().game());
                String answer = ai.decide(player.getName(), decision, m.getGameState());
                int channel = player == light ? lightChannel : darkChannel;
                m.playerAnswered(player, channel, decision.getAwaitingDecisionId(), answer);
                answered = true;
            }
            if (!answered)
                Thread.sleep(5);
        }
        assertTrue(turns(m) >= turn, "game reached turn " + turn);
    }

    private void stopAndStart() throws Exception {
        _server.hallServer.savePairGames();
        startServer();
    }

    private String onlySave(Player player) {
        List<Map<String, Object>> games = _server.hallServer.unfinishedGames(player);
        assertEquals(1, games.size());
        return (String) games.get(0).get("gameId");
    }

    @Test
    public void AStoppedGameIsListedAndNotLive() throws Exception {
        //test1: after a clean stop the game is not live, and both players see it unfinished
        String gameId = startGame(_leia, _han);
        playUntilTurn(game(gameId), _leia, _han, 3);
        stopAndStart();
        assertNull(game(gameId));
        assertEquals(gameId, onlySave(_leia));
        assertEquals(gameId, onlySave(_han));
        assertEquals("Han", _server.hallServer.unfinishedGames(_leia).get(0).get("opponent"));
    }

    @Test
    public void PuttingTheTableUpDoesNotStartTheGame() throws Exception {
        //test1: the lobby table waits, and a stranger cannot join
        String gameId = startGame(_leia, _han);
        playUntilTurn(game(gameId), _leia, _han, 3);
        stopAndStart();
        String tableId = _server.hallServer.putUpSavedGame(_leia, gameId);
        assertNotNull(tableId);
        assertNull(game(gameId), "the game has not started");
        HallException refused = assertThrows(HallException.class,
                () -> _server.hallServer.joinTableAsPlayer(tableId, _luke, "dark", false, null));
        assertTrue(refused.getMessage().contains("Only the other player")
                || refused.getMessage().toLowerCase().contains("invit"));
    }

    @Test
    public void JoiningContinuesFromTheSavedPosition() throws Exception {
        //test1: both see the same board as at the save
        String gameId = startGame(_leia, _han);
        playUntilTurn(game(gameId), _leia, _han, 3);
        String before = GameStateHash.of(game(gameId).getSaveRoot().game());
        stopAndStart();
        String tableId = _server.hallServer.putUpSavedGame(_leia, gameId);
        _server.hallServer.joinTableAsPlayer(tableId, _han, "dark", false, null);
        SwccgGameMediator resumed = game(gameId);
        assertNotNull(resumed);
        assertEquals(before, GameStateHash.of(resumed.getSaveRoot().game()));
        assertFalse(resumed.isFinished());
    }

    @Test
    public void LeavingTheWaitingTableKeepsTheSave() throws Exception {
        String gameId = startGame(_leia, _han);
        playUntilTurn(game(gameId), _leia, _han, 3);
        stopAndStart();
        String tableId = _server.hallServer.putUpSavedGame(_leia, gameId);
        _server.hallServer.leaveAwaitingTable(_leia, tableId);
        assertEquals(gameId, onlySave(_leia));
        assertNull(game(gameId));
    }

    @Test
    public void ConcedeClosesTheSaveForBoth() throws Exception {
        String gameId = startGame(_leia, _han);
        playUntilTurn(game(gameId), _leia, _han, 3);
        stopAndStart();
        _server.hallServer.concedeSavedGame(_leia, gameId);
        SwccgGameMediator finished = game(gameId);
        assertNotNull(finished);
        assertTrue(finished.isFinished());
        assertEquals("Han", finished.getWinner());
        assertTrue(_server.hallServer.unfinishedGames(_leia).isEmpty());
        assertTrue(_server.hallServer.unfinishedGames(_han).isEmpty());
    }

    @Test
    public void ASaveThatNoLongerReplaysCanBeConceded() throws Exception {
        String gameId = startGame(_leia, _han);
        playUntilTurn(game(gameId), _leia, _han, 3);
        stopAndStart();
        GameSave save = _dao.load(gameId);
        save.getHeader().replayable = false;
        _dao.save(gameId, PairSaves.OWNER, save);
        _server.hallServer.concedeSavedGame(_leia, gameId);
        assertEquals("Han", game(gameId).getWinner());
        assertTrue(_server.hallServer.unfinishedGames(_leia).isEmpty());
        assertTrue(_server.hallServer.unfinishedGames(_han).isEmpty());
        assertNull(_dao.load(gameId));
    }

    @Test
    public void AMinigameHoldsNobodyUp() throws Exception {
        for (String name : new String[]{"Asteroid Dogfight", "Never Tell Me The Odds"}) {
            String gameId = startGame(_leia, _han);
            playUntilTurn(game(gameId), _leia, _han, 2);
            stopAndStart();
            GameSave save = _dao.load(gameId);
            save.getHeader().tournamentName = name;
            _dao.save(gameId, PairSaves.OWNER, save);
        }
        assertTrue(_server.hallServer.unfinishedGames(_leia).isEmpty());
        _server.hallServer.refuseIfAtCap(_leia);
    }

    @Test
    public void AThirdUnfinishedGameIsRefused() throws Exception {
        startGame(_leia, _han);
        startGame(_leia, _luke);
        HallException refused = assertThrows(HallException.class, () -> _server.hallServer.refuseIfAtCap(_leia));
        assertEquals(PairSaves.CAP_MESSAGE, refused.getMessage());
        _server.hallServer.refuseIfAtCap(_han);
    }

    @Test
    public void OneUnfinishedGameStillLeavesRoomForACasualTable() throws Exception {
        startGame(_leia, _han);
        _server.hallServer.refuseIfAtCap(_leia);
        AwaitingTable table = _server.hallServer.createNewTable(FORMAT, _leia, "light", false, "casual",
                true, null, false, null, null, false, "default", false, null);
        assertNotNull(table);
    }

    @Test
    public void ASaveOlderThanFifteenDaysIsGone() throws Exception {
        String gameId = startGame(_leia, _han);
        playUntilTurn(game(gameId), _leia, _han, 3);
        stopAndStart();
        _clock.advance(Duration.ofDays(16));
        _server.hallServer.tickPairSaves();
        assertTrue(_server.hallServer.unfinishedGames(_leia).isEmpty());
        assertNull(_dao.load(gameId));
    }

    @Test
    public void ASaveThatNoLongerReplaysStartsAgainFromTheBeginning() throws Exception {
        String gameId = startGame(_leia, _han);
        playUntilTurn(game(gameId), _leia, _han, 3);
        stopAndStart();
        GameSave save = _dao.load(gameId);
        save.getHeader().replayable = false;
        _dao.save(gameId, PairSaves.OWNER, save);
        HallException told = assertThrows(HallException.class, () -> _server.hallServer.putUpSavedGame(_leia, gameId));
        assertTrue(told.getMessage().contains("starts the pairing again from the beginning"));
        HallInfoVisitor view = mock(HallInfoVisitor.class);
        _server.hallServer.processHall(_han, view);
        String tableId = org.mockito.Mockito.mockingDetails(view).getInvocations().stream()
                .filter(i -> i.getMethod().getName().equals("visitTable")).findFirst().orElseThrow().getArgument(0);
        _server.hallServer.joinTableAsPlayer(tableId, _han, "dark", false, null);
        assertNull(_dao.load(gameId), "the old save is closed");
        String live = findLiveGame();
        assertNotNull(live);
        assertNotEquals(gameId, live);
        assertTrue(turns(game(live)) < 3);
    }

    private String findLiveGame() {
        try {
            for (var field : SwccgoServer.class.getDeclaredFields()) {
                if (!Map.class.isAssignableFrom(field.getType()))
                    continue;
                field.setAccessible(true);
                Object value = field.get(_server.swccgoServer);
                if (value instanceof Map<?, ?> games)
                    for (Object game : games.values())
                        if (game instanceof SwccgGameMediator mediator && !mediator.isFinished())
                            return mediator.getGameId();
            }
            return null;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
