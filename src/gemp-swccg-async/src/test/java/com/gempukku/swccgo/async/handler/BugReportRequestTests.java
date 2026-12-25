package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.bugreport.BugReports;
import com.gempukku.swccgo.db.BugReportDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.guest.GuestIdentity;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** POST and GET /bugReports: who may report, who may read, and that a player gets nothing back but "saved". */
public class BugReportRequestTests {
    private final BugReportDAO _stored = mock(BugReportDAO.class);
    private GuestHandlerFixture _f;
    private BugReportRequestHandler _handler;
    private SwccgGameMediator _game;

    @BeforeEach
    public void setUp() throws Exception {
        _f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        when(_stored.isAvailable()).thenReturn(true);
        _f.context.put(BugReportDAO.class, _stored);
        _f.context.put(BugReports.class, new BugReports(_stored, _f.playerDao, null));
        _handler = new BugReportRequestHandler(_f.context);
        _game = mock(SwccgGameMediator.class);
        when(_f.swccgoServer.getGameById("t1")).thenReturn(_game);
        seat(_game, "t1", "luke", "vader");
    }

    private static void seat(SwccgGameMediator game, String id, String light, String dark) {
        SwccgDeck secret = new SwccgDeck("Secret deck");
        secret.addCard("1_168");
        when(game.getGameId()).thenReturn(id);
        when(game.isPlayerPlaying(light)).thenReturn(true);
        when(game.isPlayerPlaying(dark)).thenReturn(true);
        when(game.canWatch(any(Player.class))).thenAnswer(i -> i.getArgument(0) != null && game.isPlayerPlaying(i.getArgument(0, Player.class).getName()));
        when(game.getPlayersPlaying()).thenReturn(List.of(new SwccgGameParticipant(light, new SwccgDeck("Mine")), new SwccgGameParticipant(dark, secret)));
        when(game.getLastMessages(anyInt(), anyLong())).thenReturn(List.of("a line"));
    }

    private String signIn(int id, String name, String type) {
        when(_f.playerDao.getPlayer(name)).thenReturn(new Player(id, name, "x", type, null, null, null, null));
        return "loggedUser=" + _f.loggedUsers.logUser(name);
    }

    /** The answer, once it is there: the report is written on another thread. Or the status of the refusal. */
    private RecordingResponseWriter post(String path, String form, String cookie) throws Exception {
        RecordingResponseWriter writer = new RecordingResponseWriter();
        int before = writer.status;
        try {
            _handler.handleRequest(path, Requests.post("/gemp-swccg-server/bugReports" + path, form, cookie), _f.context, writer, "1.2.3.4");
        } catch (HttpProcessingException exp) {
            writer.status = exp.getStatus();
        }
        for (int i = 0; i < 500 && writer.status == before; i++)
            Thread.sleep(10);
        return writer;
    }

    private RecordingResponseWriter get(String query, String cookie) throws Exception {
        RecordingResponseWriter writer = new RecordingResponseWriter();
        try {
            _handler.handleRequest(query, Requests.get("/gemp-swccg-server/bugReports" + query, cookie), _f.context, writer, "1.2.3.4");
        } catch (HttpProcessingException exp) {
            writer.status = exp.getStatus();
        }
        return writer;
    }

    @Test
    public void APlayerReportsAndLearnsNothing() throws Exception {
        //test1: saved with both decks, and the answer has none of it
        RecordingResponseWriter writer = post("", "gameId=t1&note=Luke+is+wrong", signIn(12, "luke", "u"));
        assertEquals(200, writer.status);
        assertEquals("{\"saved\":true}", writer.body);
        ArgumentCaptor<BugReportDAO.Report> report = ArgumentCaptor.forClass(BugReportDAO.Report.class);
        verify(_stored).add(report.capture());
        assertEquals("Luke is wrong", report.getValue().note());
        assertEquals(12, report.getValue().reporterId());
        assertTrue(report.getValue().decks().contains("1x 1_168"));
        assertFalse(report.getValue().toString().contains("1.2.3.4"));
    }

    @Test
    public void WhoMayNotReport() throws Exception {
        String cookie = signIn(14, "han", "u");
        //test1: a watcher only where watching is allowed
        assertEquals(403, post("", "gameId=t1&note=x", cookie).status);
        when(_game.canWatch(argThat(player -> player != null && player.getName().equals("han")))).thenReturn(true);
        assertEquals(200, post("", "gameId=t1&note=x", cookie).status);
        //test2: nobody without a sign-in or a game of their own; no game; no words
        assertEquals(401, post("", "gameId=t1&note=x", null).status);
        assertEquals(401, post("", "gameId=t1&note=x", GuestIdentity.COOKIE + "=" + GuestIdentity.newToken()).status);
        assertEquals(404, post("", "gameId=gone&note=x", cookie).status);
        String luke = signIn(12, "luke", "u");
        assertEquals(400, post("", "gameId=t1&note=+", luke).status);
        //test3: too many in an hour
        int last = 200;
        for (int i = 0; i < 7; i++)
            last = post("", "gameId=t1&note=x", luke).status;
        assertEquals(429, last);
        //test4: a database without the table
        when(_stored.isAvailable()).thenReturn(false);
        assertEquals(503, post("", "gameId=t1&note=x", luke).status);
    }

    @Test
    public void AGuestReportsFromTheirOwnGame() throws Exception {
        String cookie = GuestIdentity.COOKIE + "=" + Requests.cookieValue(
                _f.guestStart(new GuestRequestHandler(_f.context), null, "1.2.3.4").headers.get("set-cookie"));
        seat(_f.swccgoServer.getGameById("g1"), "g1", "Light Side", "~OzzelBot");
        assertEquals(200, post("", "gameId=g1&note=x", cookie).status);
        ArgumentCaptor<BugReportDAO.Report> report = ArgumentCaptor.forClass(BugReportDAO.Report.class);
        verify(_stored).add(report.capture());
        assertNull(report.getValue().reporterId());
        assertEquals(List.of(), report.getValue().accounts());
    }

    @Test
    public void OnlyAdminsReadAndTheirOwnRunningGameStaysHidden() throws Exception {
        when(_stored.count(true)).thenReturn(1);
        when(_stored.list(eq(true), anyInt(), anyInt())).thenReturn(List.of(new BugReportDAO.Report(3, new Date(5), true, 12, "luke", "t1", "Open",
                "words", "log", "[{\"player\":\"vader\",\"cards\":[\"1x 1_168\"]}]", List.of(), List.of(12, 13))));
        //test1: a player, even one with other rights, and a stranger get nothing
        assertEquals(403, get("", signIn(12, "luke", "u")).status);
        assertEquals(403, get("", signIn(15, "lando", "ulpm")).status);
        assertEquals(401, get("", null).status);
        assertEquals(403, post("/status", "id=3&status=done", signIn(12, "luke", "u")).status);
        verify(_stored, never()).list(anyBoolean(), anyInt(), anyInt());
        verify(_stored, never()).setOpen(anyLong(), anyBoolean());
        //test2: an admin gets all of it
        JSONObject seen = JSON.parseObject(get("?status=open&start=0&count=9999", signIn(20, "yoda", "ua")).body);
        verify(_stored).list(true, 0, 50);
        assertEquals("words", seen.getJSONArray("reports").getJSONObject(0).getString("note"));
        assertEquals("vader", seen.getJSONArray("reports").getJSONObject(0).getJSONArray("decks").getJSONObject(0).getString("player"));
        //test3: an admin at this table waits for the end of the game
        String vader = signIn(13, "vader", "ua");
        RecordingResponseWriter own = get("", vader);
        assertFalse(own.body.contains("1_168"), own.body);
        assertTrue(JSON.parseObject(own.body).getJSONArray("reports").getJSONObject(0).getBooleanValue("decksHidden"));
        when(_game.isFinished()).thenReturn(true);
        assertTrue(get("", vader).body.contains("1_168"));
        //test4: done; no such report; no such status
        when(_stored.setOpen(3, false)).thenReturn(true);
        assertEquals(200, post("/status", "id=3&status=done", vader).status);
        assertEquals(404, post("/status", "id=4&status=done", vader).status);
        assertEquals(400, post("/status", "id=3&status=lost", vader).status);
        //test5: a database without the table says so
        when(_stored.isAvailable()).thenReturn(false);
        assertFalse(JSON.parseObject(get("", vader).body).getBooleanValue("available"));
    }
}
