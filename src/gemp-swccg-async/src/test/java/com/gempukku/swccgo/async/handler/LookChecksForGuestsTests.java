package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.guest.GuestIdentity;
import com.gempukku.swccgo.watch.LookResults;
import io.netty.handler.codec.http.FullHttpRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.function.Executable;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/** A visitor without an account uses the look checks with real games, and reaches nothing but their own. */
public class LookChecksForGuestsTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String TEST = "test.swccg.com";
    private static final String IP = "1.2.3.4";

    @TempDir
    Path folder;
    private GuestHandlerFixture f;
    private Map<Type, Object> context;
    private SwccgoServer server;
    private LookResults results;
    private LookCheckRequestHandler looks;
    private GameRequestHandler games;
    private ChatRequestHandler chat;

    @BeforeEach
    void setUp() throws Exception {
        flag("true");
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        server = new SwccgoServer(mock(DeckDAO.class), LIBRARY, f.chatServer, mock(GameRecorder.class), null);
        context = new HashMap<>(f.context);
        context.put(SwccgoServer.class, server);
        context.put(SwccgoFormatLibrary.class, FORMATS);
        results = new LookResults(folder.resolve("results.jsonl"));
        looks = new LookCheckRequestHandler(context, results);
        games = new GameRequestHandler(context, null);
        chat = new ChatRequestHandler(context, null);
    }

    @AfterEach
    void flagOff() throws Exception {
        flag("${GEMP_WATCH_SCENARIOS:-false}");
    }

    private static void flag(String value) throws Exception {
        ApplicationConfiguration.getProperty("watchScenarios.enabled");
        Field field = ApplicationConfiguration.class.getDeclaredField("_properties");
        field.setAccessible(true);
        ((Properties) field.get(null)).setProperty("watchScenarios.enabled", value);
    }

    private RecordingResponseWriter send(UriRequestHandler handler, String uri, FullHttpRequest request, String host, String ip) throws Exception {
        request.headers().set("Host", host);
        RecordingResponseWriter answer = new RecordingResponseWriter();
        handler.handleRequest(uri, request, context, answer, ip);
        return answer;
    }

    private RecordingResponseWriter get(String uri, String cookie) throws Exception {
        return send(looks, uri, Requests.get("/gemp-swccg-server/lookChecks" + uri, cookie), TEST, IP);
    }

    private RecordingResponseWriter post(String uri, String form, String cookie) throws Exception {
        return send(looks, uri, Requests.post("/gemp-swccg-server/lookChecks" + uri, form, cookie), TEST, IP);
    }

    private RecordingResponseWriter gameState(String gameId, String cookie, String host) throws Exception {
        return send(games, "/" + gameId, Requests.get("/gemp-swccg-server/game/" + gameId, cookie), host, IP);
    }

    private static void assertStatus(int status, Executable request) {
        assertEquals(status, assertThrows(HttpProcessingException.class, request).getStatus());
    }

    private static String cookieOf(RecordingResponseWriter answer) {
        return GuestIdentity.COOKIE + "=" + Requests.cookieValue(answer.headers.get("set-cookie"));
    }

    private static String gameOf(RecordingResponseWriter answer) {
        return JSON.parseObject(answer.body).getString("gameId");
    }

    private RecordingResponseWriter openAsNewGuest(String ip) throws Exception {
        return send(looks, "/open", Requests.post("/gemp-swccg-server/lookChecks/open", "id=frozen-assets", null), TEST, ip);
    }

    @Test
    public void VisitorSeesTheListWithoutSigningInAndWithoutTheNamesOfOthers() throws Exception {
        results.add("frozen-assets", "Tester", "g1", false, "The pile is empty", "2026-12-24T00:00:00Z");
        RecordingResponseWriter answer = get("", null);
        JSONObject list = JSON.parseObject(answer.body);
        assertTrue(list.getBooleanValue("guest"));
        assertFalse(list.getBooleanValue("admin"));
        assertTrue(answer.body.contains("The pile is empty"));
        assertFalse(answer.body.contains("Tester"));
        assertNull(answer.headers.get("set-cookie"));
        assertStatus(403, () -> get("/results", null));
    }

    @Test
    public void VisitorOpensPlaysAndAnswersALookCheckAsAGuest() throws Exception {
        RecordingResponseWriter opened = openAsNewGuest(IP);
        assertTrue(JSON.parseObject(opened.body).getBooleanValue("guest"));
        String cookie = cookieOf(opened);
        String gameId = gameOf(opened);

        RecordingResponseWriter board = gameState(gameId, cookie, TEST);
        assertEquals(200, board.status);
        assertTrue(server.getGameById(gameId).isPlayerPlaying("Light Side"));

        JSONObject panel = JSON.parseObject(get("/game?gameId=" + gameId, cookie).body);
        assertEquals("frozen-assets", panel.getString("id"));
        assertEquals(0, panel.getIntValue("step"));

        JSONObject next = JSON.parseObject(post("/next", "gameId=" + gameId + "&step=0", cookie).body);
        assertNotNull(next.get("answer"));
        assertEquals(1, next.getIntValue("step"));

        post("/result", "gameId=" + gameId + "&looksRight=false&note=odd", cookie);
        assertEquals("guest", results.all().get(0).get("user"));
        assertEquals("odd", results.all().get(0).get("note"));
    }

    @Test
    public void AnotherGuestOrNoCookieReachesNothingOfALookCheck() throws Exception {
        String gameId = gameOf(openAsNewGuest(IP));
        String other = cookieOf(openAsNewGuest("5.6.7.8"));
        for (String cookie : new String[]{other, null}) {
            assertStatus(401, () -> gameState(gameId, cookie, TEST));
            assertStatus(401, () -> send(games, "/" + gameId + "/cardInfo",
                    Requests.get("/gemp-swccg-server/game/" + gameId + "/cardInfo?cardId=1", cookie), TEST, IP));
            assertStatus(401, () -> send(games, "/" + gameId + "/concede",
                    Requests.post("/x", "participantId=Light%20Side", cookie), TEST, IP));
            assertStatus(401, () -> send(chat, "/Game" + gameId, Requests.get("/x", cookie), TEST, IP));
            assertStatus(404, () -> get("/game?gameId=" + gameId, cookie));
            assertStatus(404, () -> post("/next", "gameId=" + gameId + "&step=0", cookie));
            assertStatus(404, () -> post("/result", "gameId=" + gameId + "&looksRight=true", cookie));
        }
        assertTrue(results.all().isEmpty());
    }

    @Test
    public void GuestWithALookCheckReachesNoOtherGame() throws Exception {
        String member = f.member("Tester");
        String membersGame = gameOf(post("/open", "id=frozen-assets", member));
        String playNowCookie = GuestIdentity.COOKIE + "=" + Requests.cookieValue(
                f.guestStart(new GuestRequestHandler(f.context), null, IP).headers.get("set-cookie"));
        assertNotNull(f.games.get("g1"));

        String cookie = cookieOf(openAsNewGuest(IP));
        assertStatus(401, () -> gameState(membersGame, cookie, TEST));
        assertStatus(401, () -> gameState("g1", cookie, TEST));
        assertStatus(401, () -> gameState("no-such-game", cookie, TEST));
        assertStatus(404, () -> get("/game?gameId=" + membersGame, cookie));
        assertStatus(401, () -> gameState(membersGame, playNowCookie, TEST));
    }

    @Test
    public void GuestSeatOpensNothingOnPlayOrWithoutTheFlag() throws Exception {
        RecordingResponseWriter opened = openAsNewGuest(IP);
        String gameId = gameOf(opened);
        String cookie = cookieOf(opened);
        assertStatus(401, () -> gameState(gameId, cookie, "play.swccg.com"));
        assertStatus(404, () -> send(looks, "/open", Requests.post("/x", "id=frozen-assets", cookie), "play.swccg.com", IP));
        assertStatus(404, () -> send(looks, "/game", Requests.get("/x?gameId=" + gameId, cookie), "play.swccg.com", IP));

        flag("false");
        assertStatus(401, () -> gameState(gameId, cookie, TEST));
        assertStatus(404, () -> get("", cookie));

        flag("true");
        assertEquals(200, gameState(gameId, cookie, TEST).status);
    }

    @Test
    public void LookCheckOfAGuestIsNoPlayNowGame() throws Exception {
        RecordingResponseWriter opened = openAsNewGuest(IP);
        String guestId = GuestIdentity.guestIdFor(Requests.cookieValue(opened.headers.get("set-cookie")));
        assertNull(f.games.get(gameOf(opened)));
        assertTrue(f.games.ownedBy(guestId).isEmpty());
        assertTrue(f.games.adopt(guestId, "Tester").isEmpty());
        assertEquals(0, f.games.countGuestGamesFromIp(IP));
    }

    @Test
    public void NextLookCheckOfTheSameGuestClosesTheEarlierOne() throws Exception {
        RecordingResponseWriter first = openAsNewGuest(IP);
        String cookie = cookieOf(first);
        RecordingResponseWriter second = post("/open", "id=laser-gate&side=light", cookie);
        assertEquals(cookie, cookieOf(second));
        assertNull(server.getGameById(gameOf(first)));
        assertStatus(401, () -> gameState(gameOf(first), cookie, TEST));
        assertEquals(200, gameState(gameOf(second), cookie, TEST).status);
    }

    @Test
    public void SeventhGuestFromOneAddressClosesTheOldestLookCheckThereOnly() throws Exception {
        String elsewhere = gameOf(openAsNewGuest("5.6.7.8"));
        String first = gameOf(openAsNewGuest(IP));
        String second = gameOf(openAsNewGuest(IP));
        for (int i = 3; i <= 6; i++)
            openAsNewGuest(IP);
        assertNotNull(server.getGameById(first));

        openAsNewGuest(IP);
        assertNull(server.getGameById(first));
        assertNotNull(server.getGameById(second));
        assertNotNull(server.getGameById(elsewhere));
    }

    @Test
    public void SignedInPlayerStillPlaysUnderTheirOwnName() throws Exception {
        String member = f.member("Tester");
        RecordingResponseWriter opened = post("/open", "id=frozen-assets", member);
        String gameId = gameOf(opened);
        assertFalse(JSON.parseObject(opened.body).getBooleanValue("guest"));
        assertNull(opened.headers.get("set-cookie"));
        assertTrue(server.getGameById(gameId).isPlayerPlaying("Tester"));
        assertEquals(200, gameState(gameId, member, TEST).status);

        post("/result", "gameId=" + gameId + "&looksRight=true", member);
        assertEquals("Tester", results.all().get(0).get("user"));
        assertTrue(get("", member).body.contains("Tester"));
    }
}
