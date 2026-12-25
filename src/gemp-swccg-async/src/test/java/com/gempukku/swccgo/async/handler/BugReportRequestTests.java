package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.bugreport.BugReports;
import com.gempukku.swccgo.bugreport.PlayerNotices;
import com.gempukku.swccgo.db.BugReportDAO;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.capture.GameCapture;
import com.gempukku.swccgo.game.capture.GameCaptures;
import com.gempukku.swccgo.game.capture.GameTape;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.guest.GuestIdentity;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.nio.file.Path;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** POST and GET /bugReports: who may report, who may read, and that a player gets nothing back but "saved". */
public class BugReportRequestTests {
    @TempDir
    Path _folder;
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
        when(_stored.countOfKind("broken", true, null)).thenReturn(1);
        when(_stored.ofKind(eq("broken"), eq(true), any(), anyInt(), anyInt())).thenReturn(List.of(new BugReportDAO.Report(3, new Date(5), true, 12, "luke", "t1", "Open",
                "words", "log", "[{\"player\":\"vader\",\"cards\":[\"1x 1_168\"]}]", List.of(), List.of(12, 13))));
        //test1: a player, even one with other rights, and a stranger get nothing
        assertEquals(403, get("", signIn(12, "luke", "u")).status);
        assertEquals(403, get("", signIn(15, "lando", "ulpm")).status);
        assertEquals(401, get("", null).status);
        String player = signIn(12, "luke", "u");
        assertEquals(403, post("/change", "ids=3&action=done", player).status);
        assertEquals(403, post("/change", "ids=3&action=delete", player).status);
        assertEquals(403, post("/block", "sender=13&blocked=true", player).status);
        for (String path : List.of("/players", "/from?sender=13", "/blocked"))
            assertEquals(403, get(path, player).status, path);
        verify(_stored, never()).ofKind(any(), anyBoolean(), any(), anyInt(), anyInt());
        verify(_stored, never()).setOpen(any(), anyBoolean(), anyInt());
        verify(_stored, never()).setBlocked(anyInt(), anyBoolean(), any());
        //test2: an admin gets all of it
        JSONObject seen = JSON.parseObject(get("?status=open&start=0&count=9999", signIn(20, "yoda", "ua")).body);
        verify(_stored).ofKind("broken", true, null, 0, 50);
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
        when(_stored.setOpen(List.of(3L), false, 13)).thenReturn(1);
        assertEquals("{\"changed\":1}", post("/change", "ids=3&action=done", vader).body);
        assertEquals("{\"changed\":0}", post("/change", "ids=4&action=done", vader).body);
        for (String wrong : List.of("ids=3&action=lost", "ids=&action=done", "ids=3)+OR+(1&action=delete", "ids=3,&action=done", "action=done"))
            assertEquals(400, post("/change", wrong, vader).status, wrong);
        verify(_stored, never()).delete(any(), anyInt());
        //test5: a database without the table says so
        when(_stored.isAvailable()).thenReturn(false);
        assertFalse(JSON.parseObject(get("", vader).body).getBooleanValue("available"));
    }

    @Test
    public void APlayerIsReportedBySomebodyWhoIsSignedIn() throws Exception {
        String luke = signIn(12, "luke", "u");
        signIn(13, "vader", "u");
        String form = "player=+vader+&reason=abuse&note=He+said+%3Cb%3Eno%3C%2Fb%3E";
        //test1: a guest or a stranger can't, and a database without the columns says so
        assertEquals(401, post("/player", form, null).status);
        assertEquals(401, post("/player", form, GuestIdentity.COOKIE + "=" + GuestIdentity.newToken()).status);
        assertEquals(503, post("/player", form, luke).status);
        //test2: saved, and nothing else is told; nobody can report in another name
        when(_stored.takesPlayerReports()).thenReturn(true);
        assertEquals("{\"saved\":true}", post("/player", form + "&participantId=vader", luke).body);
        ArgumentCaptor<BugReportDAO.Report> report = ArgumentCaptor.forClass(BugReportDAO.Report.class);
        verify(_stored).add(report.capture());
        assertEquals(List.of(12, 13, "abuse", "He said <b>no</b>"), List.of(report.getValue().reporterId(), report.getValue().reportedId(), report.getValue().reasons().get(0), report.getValue().note()));
        //test3: no such player, oneself, no words, no such reason, too many
        assertEquals(404, post("/player", "player=nobody&reason=abuse&note=x", luke).status);
        assertEquals(409, post("/player", "player=luke&reason=abuse&note=x", luke).status);
        assertEquals(400, post("/player", "player=vader&reason=abuse&note=+", luke).status);
        assertEquals(400, post("/player", "player=vader&reason=looks&note=x", luke).status);
        when(_stored.countPlayerReports(eq(12), any())).thenReturn(5);
        assertEquals(429, post("/player", form, luke).status);
        verify(_stored, times(1)).add(any());
    }

    @Test
    public void AnybodySendsFeedbackAndAGuestIsNotNamed() throws Exception {
        when(_stored.takesFeedback()).thenReturn(true);
        ArgumentCaptor<BugReportDAO.Report> report = ArgumentCaptor.forClass(BugReportDAO.Report.class);
        assertEquals("{\"saved\":true}", post("/feedback", "kind=like&note=The+table&mayQuote=true", signIn(12, "luke", "u")).body);
        assertEquals(200, post("/feedback", "kind=idea&note=More+music&mayQuote=true", null).status);
        assertEquals(200, post("/feedback", "kind=broken&note=x", GuestIdentity.COOKIE + "=" + GuestIdentity.newToken()).status);
        verify(_stored, times(3)).add(report.capture());
        assertEquals(List.of("like 12 true", "idea null false", "broken null false"), report.getAllValues().stream().map(r -> r.kind() + " " + r.reporterId() + " " + r.mayQuote()).toList());
        assertFalse(report.getAllValues().toString().contains("1.2.3.4"));
        assertEquals(400, post("/feedback", "kind=like&note=+", null).status);
        assertEquals(400, post("/feedback", "note=x", null).status);
        //test2: a guest has a limit, a stopped account sends nothing, and an old database takes only what is broken
        int last = 200;
        for (int i = 0; i < 12; i++)
            last = post("/feedback", "kind=idea&note=x", null).status;
        assertEquals(429, last);
        when(_stored.takesFeedback()).thenReturn(false);
        String han = signIn(14, "han", "u");
        assertEquals(503, post("/feedback", "kind=like&note=x", han).status);
        assertEquals(200, post("/feedback", "kind=broken&note=x", han).status);
        when(_stored.isBlocked(14)).thenReturn(true);
        assertEquals(423, post("/feedback", "kind=broken&note=x", han).status);
    }

    @Test
    public void AnAdminFindsEachKindWithItsCount() throws Exception {
        String yoda = signIn(20, "yoda", "ua");
        when(_stored.countOfKind("idea", true, null)).thenReturn(2);
        when(_stored.countOfKind("like", true, null)).thenReturn(1);
        assertFalse(JSON.parseObject(get("?kind=like", yoda).body).getBooleanValue("available"));
        when(_stored.takesFeedback()).thenReturn(true);
        when(_stored.ofKind("like", true, null, 0, 20)).thenReturn(List.of(new BugReportDAO.Report(3, new Date(5), true, 12, "luke", "", null, "words", null, null,
                List.of(), List.of(12), null, null, List.of(), List.of(), "like", true, null, null)));
        JSONObject seen = JSON.parseObject(get("?kind=like", yoda).body);
        assertEquals(java.util.Map.of("like", 1, "idea", 2, "broken", 0), seen.getJSONObject("kinds"));
        assertTrue(seen.getJSONArray("reports").getJSONObject(0).getBooleanValue("mayQuote"));
        assertEquals("like", seen.getJSONArray("reports").getJSONObject(0).getString("kind"));
    }

    @Test
    public void AReportNamesTheMomentOfTheGame() throws Exception {
        ArgumentCaptor<BugReportDAO.Report> report = ArgumentCaptor.forClass(BugReportDAO.Report.class);
        assertEquals(200, post("", "gameId=t1&note=x&turn=Start+of+luke's+turn+%232&after=3&line=vader+hits", signIn(12, "luke", "u")).status);
        verify(_stored).add(report.capture());
        assertEquals("vader hits", JSON.parseObject(report.getValue().moment()).getString("line"));
    }

    @Test
    public void WhoReportedItIsToldThatItIsFixed() throws Exception {
        PlayerNotices notices = mock(PlayerNotices.class);
        _f.context.put(PlayerNotices.class, notices);
        _handler = new BugReportRequestHandler(_f.context);
        String yoda = signIn(20, "yoda", "ua");
        BugReportDAO.Report mine = BugReportDAO.Report.feedback(new Date(1), "broken", 12, "Too strong", false, "1_19"), guests = BugReportDAO.Report.feedback(new Date(1), "broken", null, "x", false, null),
                rude = BugReportDAO.Report.player(new Date(1), 12, 13, "abuse", "rude", List.of());
        when(_stored.find(List.of(3L, 4L, 5L), 20)).thenReturn(List.of(mine, guests, rude));
        when(_stored.setOpen(List.of(3L, 4L, 5L), false, 20)).thenReturn(3);
        when(notices.fixed(eq(12), anyLong(), eq("1_19"), eq("Too strong"))).thenReturn(true);
        assertEquals(JSON.parseObject("{\"changed\":3,\"told\":1}"), JSON.parseObject(post("/change", "ids=3,4,5&action=fixed", yoda).body));
        verify(notices, times(1)).fixed(anyInt(), anyLong(), any(), any());
        assertEquals(403, post("/change", "ids=3&action=fixed", signIn(12, "luke", "u")).status);
    }

    @Test
    public void ACardIsKnownWhenSomebodyReportedIt() throws Exception {
        when(_stored.isCardReported("1_19")).thenReturn(true);
        assertEquals("{\"known\":true}", get("/card?id=1_19%5E", null).body);
        assertEquals("{\"known\":false}", get("/card?id=1_20", null).body);
        assertEquals(400, get("/card?id=Luke", null).status);
        assertEquals(400, get("/card", null).status);
        ArgumentCaptor<BugReportDAO.Report> report = ArgumentCaptor.forClass(BugReportDAO.Report.class);
        post("/feedback", "kind=broken&note=x&cardId=1_19*", null);
        post("", "gameId=t1&note=x&cardId=1_20", signIn(12, "luke", "u"));
        post("/feedback", "kind=broken&note=x&cardId=%3Cb%3E", null);
        verify(_stored, times(3)).add(report.capture());
        assertEquals(java.util.Arrays.asList("1_19", "1_20", null), report.getAllValues().stream().map(BugReportDAO.Report::cardId).toList());
    }

    @Test
    public void TheDownloadIsATableWithoutFormulas() throws Exception {
        assertEquals(403, get("/export?kind=like", signIn(12, "luke", "u")).status);
        String yoda = signIn(20, "yoda", "ua");
        when(_stored.all("broken", 20000, 20)).thenReturn(List.of(new BugReportDAO.Report(3, new Date(0), true, 12, "luke", "t1", "Open", "=HYPERLINK(\"x\")\nsecond", "secret log", "[\"secret deck\"]",
                List.of("12$a"), List.of(12), BugReports.moment("", "0", "+1 to power"), "1_19")));
        RecordingResponseWriter file = get("/export?kind=broken", yoda);
        String[] lines = file.body.split("\r\n");
        assertEquals(2, lines.length);
        assertEquals("\"3\",\"1970-01-01T00:00:00Z\",\"open\",\"luke\",\"\",\"\",\"\",\"Open\",\"1_19 1_19\",\"'+1 to power\",\"'=HYPERLINK(\"\"x\"\")\nsecond\",\"12$a\"", lines[1]);
        assertEquals(400, get("/export?kind=all", yoda).status);
        get("/export?kind=players", yoda);
        verify(_stored).all(null, 20000, 20);
    }

    @Test
    public void AStoppedAccountIsToldSoAndNothingMore() throws Exception {
        String luke = signIn(12, "luke", "u");
        signIn(13, "vader", "u");
        when(_stored.takesPlayerReports()).thenReturn(true);
        when(_stored.isBlocked(12)).thenReturn(true);
        assertEquals(423, post("/player", "player=vader&reason=abuse&note=x", luke).status);
        assertEquals(423, post("", "gameId=t1&note=x", luke).status);
        verify(_stored, never()).add(any());
    }

    @Test
    public void AReportNamesTheGameThatTheReporterCanSee() throws Exception {
        signIn(13, "vader", "u");
        when(_stored.takesPlayerReports()).thenReturn(true);
        ArgumentCaptor<BugReportDAO.Report> report = ArgumentCaptor.forClass(BugReportDAO.Report.class);
        post("/player", "player=vader&reason=abuse&note=x&gameId=t1", signIn(12, "luke", "u"));
        post("/player", "player=vader&reason=abuse&note=x&gameId=t1", signIn(14, "han", "u"));
        post("/player", "player=vader&reason=abuse&note=x&gameId=gone", signIn(15, "lando", "u"));
        verify(_stored, times(3)).add(report.capture());
        assertEquals(List.of(List.of("t1"), List.of(), List.of()), report.getAllValues().stream().map(BugReportDAO.Report::games).toList());
    }

    @Test
    public void ReportsAboutOnePlayerAreOneItem() throws Exception {
        String yoda = signIn(20, "yoda", "ua");
        assertFalse(JSON.parseObject(get("/players", yoda).body).getBooleanValue("available"));
        when(_stored.takesPlayerReports()).thenReturn(true);
        BugReportDAO.Filter filter = new BugReportDAO.Filter("va", "luke", "abuse");
        when(_stored.reportedPlayers(true, filter, 0, 20, 20)).thenReturn(List.of(13));
        List<BugReportDAO.Report> many = new java.util.ArrayList<>();
        for (long id = 30; id > 0; id--)
            many.add(new BugReportDAO.Report(id, new Date(id), true, 12, id == 1 ? "han" : "luke", "", null, "words " + id, null, null, List.of("12$a"), List.of(),
                    13, "vader", id == 2 ? List.of("abuse", "name") : List.of("abuse"), List.of("t1"), "broken", false, null, null));
        when(_stored.aboutPlayer(13, true, filter, 500, 20)).thenReturn(many);
        JSONObject group = JSON.parseObject(get("/players?status=open&player=va&sender=+luke+&reason=abuse", yoda).body).getJSONArray("groups").getJSONObject(0);
        assertEquals("vader", group.getString("player"));
        assertEquals(30, group.getJSONArray("ids").size());
        assertEquals(20, group.getJSONArray("reports").size());
        assertEquals(java.util.Map.of("abuse", 30, "name", 1), group.getJSONObject("reasons"));
        assertEquals(java.util.Map.of("luke", 29, "han", 1), group.getJSONObject("senders"));
    }

    @Test
    public void AnAdminDeletesWithTheCapturedGamesAndStopsASender() throws Exception {
        GameCaptures captures = new GameCaptures(_folder);
        GameSaveHeader header = new GameSaveHeader();
        header.gameId = "t1";
        header.seats.add(GameSaveHeader.seat("vader", "vader", null, new SwccgDeck("Mine")));
        for (String id : List.of("report-3", "report-4"))
            captures.keep(new GameTape(header), id, GameCapture.REPORT, null);
        GameRecorder recorder = mock(GameRecorder.class);
        _f.context.put(GameRecorder.class, recorder);
        when(_stored.find(List.of(3L, 4L), 20)).thenReturn(List.of(new BugReportDAO.Report(3, new java.util.Date(5), true, null, null, "g", "f", "n", null, null, List.of("Light Side$reported-x"), List.of())));
        _f.context.put(GameCaptures.class, captures);
        _handler = new BugReportRequestHandler(_f.context);
        String yoda = signIn(20, "yoda", "ua");
        //test1: 4 is not there for this admin, so its game stays
        when(_stored.delete(List.of(3L, 4L), 20)).thenReturn(List.of(3L));
        assertEquals("{\"changed\":1}", post("/change", "ids=3,4,3&action=delete", yoda).body);
        assertFalse(captures.has("report-3"));
        // the replays are asked about once the report is gone
        org.mockito.InOrder order = org.mockito.Mockito.inOrder(_stored, recorder);
        order.verify(_stored).delete(List.of(3L, 4L), 20);
        order.verify(recorder).deleteReported(List.of("Light Side$reported-x"));
        assertTrue(captures.has("report-4"));
        //test2: everything from a sender
        when(_stored.sentBy(12, 20)).thenReturn(List.of(9L, 5L));
        assertEquals("{\"ids\":[9,5]}", get("/from?sender=12", yoda).body);
        //test3: stopped and allowed again; without the table; nobody there
        assertEquals(503, post("/block", "sender=12&blocked=true", yoda).status);
        when(_stored.takesPlayerReports()).thenReturn(true);
        assertEquals(404, post("/block", "sender=12&blocked=true", yoda).status);
        when(_f.playerDao.getPlayer(12)).thenReturn(new Player(12, "luke", "x", "u", null, null, null, null));
        assertEquals(200, post("/block", "sender=12&blocked=true", yoda).status);
        verify(_stored).setBlocked(eq(12), eq(true), any());
        assertEquals(200, post("/block", "sender=12&blocked=false", yoda).status);
        verify(_stored).setBlocked(eq(12), eq(false), any());
    }

    @Test
    public void ACapturedGameGoesToAdminsOnly() throws Exception {
        GameCaptures captures = new GameCaptures(_folder);
        GameSaveHeader header = new GameSaveHeader();
        header.gameId = "t1";
        SwccgDeck deck = new SwccgDeck("Mine");
        deck.addCard("1_168");
        header.seats.add(GameSaveHeader.seat("vader", "vader", null, deck));
        GameTape tape = new GameTape(header);
        String report = captures.keep(tape, "report-3", GameCapture.REPORT, null);
        String error = captures.keep(tape, GameCapture.ERROR, new IllegalStateException("vader is stuck"));
        assertEquals("report-3", report);
        _f.context.put(GameCaptures.class, captures);
        _handler = new BugReportRequestHandler(_f.context);
        when(_stored.ofKind(eq("broken"), eq(true), any(), anyInt(), anyInt())).thenReturn(List.of(new BugReportDAO.Report(3, new Date(5), true, 12, "luke", "t1", "Open",
                "words", "log", "[]", List.of(), List.of(12, 13))));
        //test1: nobody but admins
        String luke = signIn(12, "luke", "u"), yoda = signIn(20, "yoda", "ua"), vader = signIn(13, "vader", "ua");
        assertEquals(403, get("/errors", luke).status);
        assertEquals(403, get("/capture?id=" + report, luke).status);
        assertEquals(401, get("/capture?id=" + report, null).status);
        //test2: the list and the file, without the player's name
        JSONObject group = JSON.parseObject(get("/errors", yoda).body).getJSONArray("errors").getJSONObject(0);
        assertEquals(1, group.getIntValue("count"));
        assertEquals(List.of(error), group.getJSONArray("captures"));
        RecordingResponseWriter file = get("/capture?id=" + report, yoda);
        assertTrue(file.body.contains("1_168"));
        assertFalse(file.body.contains("vader"));
        assertFalse(get("/errors", yoda).body.contains("vader"));
        assertEquals("report-3", JSON.parseObject(get("", yoda).body).getJSONArray("reports").getJSONObject(0).getString("capture"));
        //test3: no other file; an admin at this table waits for the end of the game
        assertEquals(404, get("/capture?id=report-4", yoda).status);
        assertEquals(404, get("/capture?id=..%2Freport-3", yoda).status);
        assertEquals(403, get("/capture?id=" + report, vader).status);
        when(_game.isFinished()).thenReturn(true);
        assertEquals(200, get("/capture?id=" + report, vader).status);
    }
}
