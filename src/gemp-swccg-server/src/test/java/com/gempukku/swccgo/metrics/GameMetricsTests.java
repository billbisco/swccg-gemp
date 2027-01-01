package com.gempukku.swccgo.metrics;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.save.SavedGameManager;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.hall.PlayNowTestServer;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Which games are counted, and what a row says about them: with real games of the hall, and with stand-ins for long ones. */
public class GameMetricsTests {
    private final InMemoryMetricsDAO _dao = new InMemoryMetricsDAO();
    private final MetricsRecorder _recorder = new MetricsRecorder(new MetricsService(_dao, Clock.systemUTC()));
    private long _now = 1_800_000_000_000L;
    private final GameMetrics _metrics = new GameMetrics(_recorder, () -> _now);

    @BeforeEach
    public void start() {
        _recorder.start();
    }

    @AfterEach
    public void stop() {
        _recorder.stop();
    }

    /** What was counted, once the writer is done. */
    private List<MetricsEvent> counted() {
        _recorder.stop();
        return _dao.allEvents();
    }

    private static List<String> kinds(List<MetricsEvent> events) {
        List<String> kinds = new ArrayList<>();
        events.forEach(event -> kinds.add(event.event.wireName()));
        return kinds;
    }

    private static SwccgGameMediator standIn(String id, String... players) {
        SwccgGameMediator game = mock(SwccgGameMediator.class);
        GameState state = mock(GameState.class);
        List<SwccgGameParticipant> seats = new ArrayList<>();
        for (String player : players)
            seats.add(new SwccgGameParticipant(player, null));
        when(game.getGameId()).thenReturn(id);
        when(game.getPlayersPlaying()).thenReturn(seats);
        when(game.getGameState()).thenReturn(state);
        when(state.getCurrentPhase()).thenReturn(Phase.DEPLOY);
        when(state.getSide(players[0])).thenReturn(Side.DARK);
        return game;
    }

    private static GameResultListener listenerOf(SwccgGameMediator game) {
        ArgumentCaptor<GameResultListener> listener = ArgumentCaptor.forClass(GameResultListener.class);
        verify(game).addGameResultListener(listener.capture());
        return listener.getValue();
    }

    @Test
    public void AGuestsGameInTheHallIsCountedWithoutSayingWho() throws Exception {
        PlayNowTestServer server = new PlayNowTestServer();
        server.hallServer.setGameMetrics(_metrics);
        _metrics.guestAsked("guest-abc", false);
        String gameId = server.hallServer.startPlayNowGame("guest-abc", null, PlayNowSide.LIGHT, PlayNowBot.YODA, "10.0.0.1");
        server.hallServer.startPlayNowGame("guest-dnt", null, PlayNowSide.DARK, PlayNowBot.OZZEL, "10.0.0.2");
        server.hallServer.startPlayNowGame("bill", server.member(42, "bill"), PlayNowSide.DARK, PlayNowBot.OZZEL, "10.0.0.3");
        server.swccgoServer.getGameById(gameId).concede(PlayNowTestServer.seat("Light Side"));
        List<MetricsEvent> events = counted();
        assertEquals(List.of("game_start", "game_start", "game_start", "game_end"), kinds(events));
        //test1: a guest has an anonymous id, one that asks not to be tracked and a member have none
        assertEquals(GameMetrics.anonymousId("guest-abc"), events.get(0).guestId);
        assertNull(events.get(1).guestId);
        assertFalse(events.get(1).loggedIn);
        assertNull(events.get(2).guestId);
        assertTrue(events.get(2).loggedIn);
        assertEquals(Map.of("side", "light", "bot", "yoda"), events.get(0).details);
        assertEquals("bot_won", events.get(3).details.get("result"));
        //test2: start and end belong together, by a number that is not the game's id
        assertEquals(events.get(0).gameId, events.get(3).gameId);
        assertNotEquals(gameId, events.get(0).gameId);
        //test3: no name, guest id, address or game id anywhere
        for (MetricsEvent event : events) {
            String row = event.guestId + " " + event.gameId + " " + event.details;
            for (String secret : List.of("bill", "guest-", "10.0.0", gameId, "Light Side"))
                assertFalse(row.contains(secret), row);
        }
    }

    @Test
    public void AGamePutAwayIsLeftThenTakenUpAgainThenAMembers() throws Exception {
        PlayNowTestServer server = new PlayNowTestServer();
        server.hallServer.setGameMetrics(_metrics);
        long[] saveClock = {_now};
        Clock clock = mock(Clock.class);
        when(clock.millis()).thenAnswer(call -> saveClock[0]);
        when(clock.instant()).thenAnswer(call -> java.time.Instant.ofEpochMilli(saveClock[0]));
        InMemoryGameSaveDAO saves = new InMemoryGameSaveDAO();
        server.hallServer.enablePlayNowSaves(saves, new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, SaveBuild.current()), clock,
                new SavedGameManager.Settings(20, Duration.ofMinutes(15), Duration.ofMinutes(30), Duration.ofDays(15)));
        when(server.gameRecorder.recordGame(any(), anyString(), anyString(), anyMap(), anyMap())).thenReturn(mock(com.gempukku.swccgo.game.GameRecorder.GameRecordingInProgress.class));
        String gameId = server.hallServer.startPlayNowGame("guest-abc", null, PlayNowSide.LIGHT, PlayNowBot.OZZEL, "10.0.0.1");
        saveClock[0] += Duration.ofMinutes(16).toMillis();
        server.hallServer.tickPlayNowSaves();
        assertNull(server.swccgoServer.getGameById(gameId));
        _metrics.look();
        _metrics.look();
        _now += Duration.ofDays(3).toMillis();
        assertEquals(gameId, server.hallServer.resumePlayNowGame("guest-abc", gameId, "10.0.0.1"));
        server.hallServer.adoptGuestGames("guest-abc", "luke");
        server.swccgoServer.getGameById(gameId).concede(PlayNowTestServer.seat("Light Side"));
        List<MetricsEvent> events = counted();
        assertEquals(List.of("game_start", "game_abandoned", "game_resume", "signup_after_guest", "game_end"), kinds(events));
        assertFalse(events.get(2).loggedIn);
        assertEquals("3", events.get(2).details.get("days_since_last_visit"));
        assertTrue(events.get(4).loggedIn);
    }

    @Test
    public void TurnsAreCountedAtAFewPointsAndOnlyOnce() {
        SwccgGameMediator game = standIn("g", "luke", "vader");
        _metrics.started(game, null);
        when(game.hasLiveClientConnection("luke")).thenReturn(true);
        for (int turn = 1; turn <= 11; turn++) {
            when(game.getGameState().getPlayersLatestTurnNumber("vader")).thenReturn(turn);
            _metrics.look();
            _metrics.look();
            _now += 120_000;
        }
        listenerOf(game).gameFinished("vader", "reason", Map.of("luke", "reason"), "Dark", "Light");
        listenerOf(game).gameFinished("vader", "reason", Map.of("luke", "reason"), "Dark", "Light");
        _metrics.look();
        List<MetricsEvent> events = counted();
        assertEquals(List.of("game_start", "turn_reached", "turn_reached", "turn_reached", "game_end"), kinds(events));
        assertEquals(Map.of("side", "both", "bot", "none"), events.get(0).details);
        assertEquals("3", events.get(1).details.get("turn"));
        assertEquals("10", events.get(3).details.get("turn"));
        assertEquals(Map.of("result", "finished", "turns", "11", "active_minutes", "22", "total_minutes", "22"), events.get(4).details);
    }

    @Test
    public void AGameNobodyComesBackToIsLeftOnce() {
        SwccgGameMediator game = standIn("g", "luke", Player.AI_ELITE_ID);
        _metrics.started(game, null);
        for (int i = 0; i < 29; i++)
            _metrics.look();
        when(game.hasLiveClientConnection("luke")).thenReturn(true, false);
        for (int i = 0; i < 100; i++)
            _metrics.look();
        listenerOf(game).gameCancelled();
        List<MetricsEvent> events = counted();
        assertEquals(List.of("game_start", "game_abandoned", "game_end"), kinds(events));
        assertEquals(Map.of("side", "dark", "bot", "rando"), events.get(0).details);
        assertEquals("cancelled", events.get(2).details.get("result"));
    }

    @Test
    public void GamesOfBotsAndCardTablesAreNotCounted() {
        _metrics.started(standIn("bots", Player.AI_BEGINNER_ID, Player.AI_ADVANCED_ID), null);
        SwccgGameMediator sabacc = standIn("sabacc", "luke", "~Dealer");
        when(sabacc.getSabaccTable()).thenReturn(mock(com.gempukku.swccgo.logic.sabacc.SabaccTable.class));
        _metrics.started(sabacc, null);
        verify(sabacc, never()).addGameResultListener(any());
        assertEquals(List.of(), counted());
    }

    @Test
    public void AFaultInCountingStaysHere() {
        SwccgGameMediator game = standIn("g", "luke", "vader");
        when(game.getPodraceTable()).thenThrow(new IllegalStateException("broken"));
        _metrics.started(game, null);
        _metrics.look();
        assertEquals(List.of(), counted());
    }
}
