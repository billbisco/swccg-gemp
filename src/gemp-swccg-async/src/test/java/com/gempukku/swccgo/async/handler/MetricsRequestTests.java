package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.guest.GuestIdentity;
import com.gempukku.swccgo.metrics.GameMetrics;
import com.gempukku.swccgo.metrics.MetricsEventType;
import com.gempukku.swccgo.metrics.MetricsRecorder;
import com.gempukku.swccgo.metrics.MetricsService;
import io.netty.handler.codec.http.FullHttpRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** /metrics: anyone's browser may add to the count, only admins read it. */
public class MetricsRequestTests {
    private static final LocalDate THURSDAY = LocalDate.of(2026, 10, 22);
    private final MetricsRecorder _recorder = mock(MetricsRecorder.class);
    private final MetricsService _service = mock(MetricsService.class);
    private GuestHandlerFixture _f;
    private MetricsRequestHandler _handler;

    @BeforeEach
    public void setUp() throws Exception {
        _f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        _f.context.put(MetricsRecorder.class, _recorder);
        _f.context.put(MetricsService.class, _service);
        _handler = new MetricsRequestHandler(_f.context);
        when(_service.today()).thenReturn(THURSDAY);
    }

    private RecordingResponseWriter ask(String path, FullHttpRequest request, String address) throws Exception {
        RecordingResponseWriter writer = new RecordingResponseWriter();
        try {
            _handler.handleRequest(path, request, _f.context, writer, address);
        } catch (HttpProcessingException exp) {
            writer.status = exp.getStatus();
        }
        return writer;
    }

    private RecordingResponseWriter post(String path, String form, String cookie, String... header) throws Exception {
        FullHttpRequest request = Requests.post("/gemp-swccg-server/metrics" + path, form, cookie);
        if (header.length > 0)
            request.headers().set(header[0], "1");
        return ask(path, request, "1.2.3.4");
    }

    private String signIn(String name, String type) {
        when(_f.playerDao.getPlayer(name)).thenReturn(new Player(12, name, "x", type, null, null, null, null));
        return "loggedUser=" + _f.loggedUsers.logUser(name);
    }

    @Test
    public void VisitsAndClicksAreCounted() throws Exception {
        String token = GuestIdentity.newToken();
        String id = GameMetrics.anonymousId(GuestIdentity.guestIdFor(token));
        String guest = GuestIdentity.COOKIE + "=" + token;
        RecordingResponseWriter writer = post("/visit", "page=start", guest);
        assertEquals("{}", writer.body);
        verify(_recorder).record(MetricsEventType.VISIT, id, null, false, false, Map.of("page", "start"));
        //test1: both ways a browser asks not to be tracked
        post("/visit", "page=start", guest, "DNT");
        post("/visit", "page=start", guest, "Sec-GPC");
        verify(_recorder, times(2)).record(MetricsEventType.VISIT, id, null, false, true, Map.of("page", "start"));
        //test2: a member
        post("/visit", "page=hall", signIn("luke", "u"));
        verify(_recorder).record(MetricsEventType.VISIT, null, null, true, false, Map.of("page", "hall"));
        post("/click", "target=wiki&path=%2Fcard&name=luke", null);
        verify(_recorder).record(MetricsEventType.OUTBOUND_CLICK, null, null, false, false, Map.of("target", "wiki", "path", "/card"));
        verifyNoMoreInteractions(_recorder);
    }

    @Test
    public void AnythingElseIsRefused() throws Exception {
        assertEquals(400, post("/visit", "page=luke", null).status);
        assertEquals(400, post("/visit", "", null).status);
        assertEquals(400, post("/click", "target=wiki&path=%2Fwiki%2FUser%3ALuke", null).status);
        assertEquals(404, post("/game_start", "side=light", null).status);
        verifyNoInteractions(_recorder);
    }

    @Test
    public void OneAddressCanNotFillTheTable() throws Exception {
        for (int i = 0; i < MetricsRequestHandler.MOST_PER_HOUR + 50; i++)
            assertEquals("{}", post("/visit", "page=start", null).body);
        verify(_recorder, times(MetricsRequestHandler.MOST_PER_HOUR)).record(any(), any(), any(), anyBoolean(), anyBoolean(), any());
        assertTrue(_handler.mayCount("5.6.7.8", System.currentTimeMillis()));
        assertTrue(_handler.mayCount("1.2.3.4", System.currentTimeMillis() + 3_600_000));
    }

    @Test
    public void OnlyAdminsReadTheTotals() throws Exception {
        Map<LocalDate, Map<String, Integer>> counts = new HashMap<>();
        counts.put(THURSDAY, Map.of("visit_hall", 5, "visit_hall_guest", 1, "visit_hall_member", 4));
        counts.put(THURSDAY.minusDays(3), Map.of("visit_hall", 2, "game_start", 3, "game_start_guest", 3, "game_finished", 1, "game_end_cancelled", 1));
        counts.put(THURSDAY.minusDays(4), Map.of("visit_hall", 70));
        when(_service.countsSince(any())).thenReturn(counts);
        assertEquals(401, ask("", Requests.get("/gemp-swccg-server/metrics", null), "1").status);
        assertEquals(403, ask("", Requests.get("/gemp-swccg-server/metrics", signIn("lando", "ulpm")), "1").status);
        verify(_service, never()).countsSince(any());

        JSONObject answer = JSON.parseObject(ask("", Requests.get("/gemp-swccg-server/metrics", signIn("bill", "ua")), "1").body);
        assertEquals(30, answer.getJSONArray("days").size());
        assertEquals("[5,1,4]", answer.getJSONArray("days").getJSONObject(0).getJSONArray("hall").toString());
        //test1: the week begins on Monday the 19th; Sunday belongs to the one before
        assertEquals(12, answer.getJSONArray("weeks").size());
        JSONObject week = answer.getJSONArray("weeks").getJSONObject(0);
        assertEquals("2026-10-19", week.getString("from"));
        assertEquals("[7,1,4]", week.getJSONArray("hall").toString());
        assertEquals("[3,3,0]", week.getJSONArray("started").toString());
        assertEquals(1, week.getIntValue("cancelled"));
        assertEquals("[70,0,0]", answer.getJSONArray("weeks").getJSONObject(1).getJSONArray("hall").toString());
        verify(_service).countsSince(LocalDate.of(2026, 8, 3));
    }

    @Test
    public void AdminsSeeWhetherNewPlayersComeBackWithoutSayingWho() throws Exception {
        com.gempukku.swccgo.db.GameHistoryDAO games = mock(com.gempukku.swccgo.db.GameHistoryDAO.class);
        long first = LocalDate.of(2026, 9, 1).toEpochDay();
        when(games.getDaysPlayed()).thenReturn(Map.of(4711, new java.util.TreeSet<>(java.util.Set.of(first, first + 2)), 4712, new java.util.TreeSet<>(java.util.Set.of(first))));
        _f.context.put(com.gempukku.swccgo.db.GameHistoryDAO.class, games);
        _handler = new MetricsRequestHandler(_f.context);
        String body = ask("", Requests.get("/gemp-swccg-server/metrics", signIn("bill", "ua")), "1").body;
        assertTrue(body.contains("\"returning\":[{\"month\":\"2026-09\",\"players\":2,\"back\":[[1,2],[0,2],[0,0]]}]"), body);
        assertFalse(body.contains("471"));
    }

    @Test
    public void WithoutTheTablesTheAdminIsToldSo() throws Exception {
        when(_service.countsSince(any())).thenThrow(new RuntimeException("Table 'metrics_daily' doesn't exist"));
        assertEquals("{\"available\":false}", ask("", Requests.get("/gemp-swccg-server/metrics", signIn("bill", "ua")), "1").body);
    }

    @Test
    public void ThePlayNowButtonsAreCounted() throws Exception {
        GameMetrics games = mock(GameMetrics.class);
        _f.context.put(GameMetrics.class, games);
        GuestRequestHandler guests = new GuestRequestHandler(_f.context);
        String token = Requests.cookieValue(_f.guestStart(guests, null, "1.2.3.4").headers.get("set-cookie"));
        String guestId = GuestIdentity.guestIdFor(token);
        verify(games).guestAsked(guestId, false);
        verify(_recorder).record(MetricsEventType.PLAY_CLICK, GameMetrics.anonymousId(guestId), null, false, false, Map.of("source", "direct"));
    }

    @Test
    public void OneTapAfterAGameCountsOnceForEachPlayer() throws Exception {
        GameMetrics games = mock(GameMetrics.class);
        com.gempukku.swccgo.game.SwccgGameMediator game = mock(com.gempukku.swccgo.game.SwccgGameMediator.class);
        when(_f.swccgoServer.getGameById("t1")).thenReturn(game);
        _f.context.put(GameMetrics.class, games);
        _handler = new MetricsRequestHandler(_f.context);
        String luke = signIn("luke", "u");
        assertEquals(404, post("/game", "gameId=t1&answer=fine", luke).status);
        when(game.isPlayerPlaying("luke")).thenReturn(true);
        assertEquals(404, post("/game", "gameId=t1&answer=fine", luke).status, "not over yet");
        when(game.isFinished()).thenReturn(true);
        assertEquals(400, post("/game", "gameId=t1&answer=bad", luke).status);
        assertEquals(401, post("/game", "gameId=t1&answer=fine", null).status);
        assertEquals(200, post("/game", "gameId=t1&answer=off", luke).status);
        assertEquals(200, post("/game", "gameId=t1&answer=fine", luke).status);
        verify(games, times(1)).answered(game, false, true);
        verifyNoMoreInteractions(games);
        //test2: a guest too
        String guest = GuestIdentity.COOKIE + "=" + Requests.cookieValue(_f.guestStart(new GuestRequestHandler(_f.context), null, "1.2.3.4").headers.get("set-cookie"));
        com.gempukku.swccgo.game.SwccgGameMediator bots = _f.swccgoServer.getGameById("g1");
        when(bots.isPlayerPlaying("Light Side")).thenReturn(true);
        when(bots.isFinished()).thenReturn(true);
        assertEquals(200, post("/game", "gameId=g1&answer=fine", guest).status);
        verify(games).answered(bots, true, false);
    }

    @Test
    public void HowGamesRanIsCountedByWeekBotAndFormat() throws Exception {
        when(_service.countsSince(any())).thenReturn(Map.of(
                THURSDAY, Map.of("game_feedback_fine", 3, "game_feedback_off", 1, "feedback_fine_bot_yoda", 3, "feedback_off_bot_none", 1, "feedback_fine_format_open", 3, "feedback_off_format_open", 1),
                THURSDAY.minusDays(1), Map.of("game_feedback_fine", 2, "feedback_fine_bot_none", 2, "feedback_fine_format_jawa", 2)));
        JSONObject seen = JSON.parseObject(ask("", Requests.get("/gemp-swccg-server/metrics", signIn("yoda", "ua")), "1.2.3.4").body);
        assertEquals("[5,1]", seen.getJSONArray("weeks").getJSONObject(0).getString("ran"));
        assertEquals("[3,1]", seen.getJSONArray("days").getJSONObject(0).getString("ran"));
        assertEquals("[3,0]", seen.getJSONObject("ranByBot").getString("yoda"));
        assertEquals("[2,1]", seen.getJSONObject("ranByBot").getString("none"));
        assertEquals("[3,1]", seen.getJSONObject("ranByFormat").getString("open"));
        assertEquals("[2,0]", seen.getJSONObject("ranByFormat").getString("jawa"));
    }
}
