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

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/** try.html and what it asks the server: any card, on the Test server only. */
public class TryCardRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final Path WEB = Path.of("src", "main", "web");

    @TempDir
    Path folder;
    private Map<Type, Object> _context;
    private SwccgoServer _server;
    private LookCheckRequestHandler _handler;

    @BeforeEach
    void setUp() throws Exception {
        flag("true");
        GuestHandlerFixture f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        _server = new SwccgoServer(mock(DeckDAO.class), LIBRARY, f.chatServer, mock(GameRecorder.class), null);
        _context = new HashMap<>(f.context);
        _context.put(SwccgoServer.class, _server);
        _context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        _context.put(SwccgoFormatLibrary.class, new SwccgoFormatLibrary(LIBRARY));
        _handler = new LookCheckRequestHandler(_context, new LookResults(folder.resolve("results.jsonl")));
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

    private RecordingResponseWriter send(String uri, FullHttpRequest request, String host) throws Exception {
        request.headers().set("Host", host);
        RecordingResponseWriter writer = new RecordingResponseWriter();
        try {
            _handler.handleRequest(uri, request, _context, writer, "1.2.3.4");
        } catch (HttpProcessingException exp) {
            writer.status = exp.getStatus();
        }
        return writer;
    }

    private RecordingResponseWriter ask(String card, String host) throws Exception {
        return send("/card", Requests.get("/gemp-swccg-server/lookChecks/card?card=" + card, null), host);
    }

    private RecordingResponseWriter open(String form, String host) throws Exception {
        return send("/open", Requests.post("/gemp-swccg-server/lookChecks/open", form, null), host);
    }

    @Test
    public void ThePageLearnsWhatTheCardIs() throws Exception {
        JSONObject card = JSON.parseObject(ask("5_23", "test.swccg.com").body);
        assertTrue(card.getBooleanValue("found"));
        assertEquals("Frozen Assets", card.getString("title"));
        assertEquals(List.of("IN_HAND"), card.getJSONArray("starts"));
        assertEquals("frozen-assets", card.getJSONArray("prepared").getJSONObject(0).getString("id"));
        assertEquals("7_297~", JSON.parseObject(ask("7_297%7E", "test.swccg.com").body).getString("card"));
        assertTrue(JSON.parseObject(ask("211_10o", "test.swccg.com").body).getBooleanValue("found"));
        assertEquals("{\"found\":false}", ask("1_99999", "test.swccg.com").body);
        assertEquals("{\"found\":false}", ask("", "test.swccg.com").body);
    }

    @Test
    public void AVisitorPlaysTheCardOnItsOwnSide() throws Exception {
        RecordingResponseWriter opened = open("card=1_168&start=IN_HAND", "test.swccg.com");
        String gameId = JSON.parseObject(opened.body).getString("gameId");
        assertTrue(_server.getGameById(gameId).isPlayerPlaying("Dark Side"));
        String cookie = GuestIdentity.COOKIE + "=" + Requests.cookieValue(opened.headers.get("set-cookie"));
        JSONObject panel = JSON.parseObject(send("/game", Requests.get("/x?gameId=" + gameId, cookie), "test.swccg.com").body);
        assertTrue(panel.getBooleanValue("free"));
        assertTrue(panel.getJSONArray("steps").getString(0).contains("in your hand"));
        assertEquals(404, open("card=nothing", "test.swccg.com").status);
        // a written look check still has its script
        opened = open("id=frozen-assets", "test.swccg.com");
        cookie = GuestIdentity.COOKIE + "=" + Requests.cookieValue(opened.headers.get("set-cookie"));
        gameId = JSON.parseObject(opened.body).getString("gameId");
        assertFalse(JSON.parseObject(send("/game", Requests.get("/x?gameId=" + gameId, cookie), "test.swccg.com").body).getBooleanValue("free"));
    }

    @Test
    public void NothingOfItIsOnPlayOrWithoutTheFlag() throws Exception {
        assertEquals(404, ask("5_23", "play.swccg.com").status);
        assertEquals(404, open("card=5_23", "play.swccg.com").status);
        flag("false");
        assertEquals(404, ask("5_23", "test.swccg.com").status);
        assertEquals(404, open("card=5_23", "test.swccg.com").status);
        // the page itself is there everywhere, and says when it is not available; no page sends players to another server
        String script = Files.readString(WEB.resolve("js/gemp-016/tryCard.js"), StandardCharsets.UTF_8);
        assertTrue(script.contains("This page is not available on this site."));
        for (String page : new String[]{"tryCard.js", "howToTest.js", "lookChecks.js"})
            assertFalse(Files.readString(WEB.resolve("js/gemp-016/" + page), StandardCharsets.UTF_8).contains("test.swccg.com"), page);
        assertFalse(script.contains(".html("));
        assertTrue(Files.readString(WEB.resolve("howtotest.html"), StandardCharsets.UTF_8).contains("href=\"try.html\""));
    }
}
