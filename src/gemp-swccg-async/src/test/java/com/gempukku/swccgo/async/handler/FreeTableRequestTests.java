package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.polling.LongPollingSystem;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.state.SeatLook;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.looks.Looks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** The free table over HTTP (#2017): who may see and do what, and answers that wait for news. */
public class FreeTableRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final LongPollingSystem POLLING = new LongPollingSystem();

    static {
        POLLING.start();
    }

    @TempDir
    File _root;
    private GuestHandlerFixture f;
    private FreeTableRequestHandler _handler;

    @BeforeEach
    public void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        SwccgDeck deck = new SwccgDeck("Mine");
        for (int i = 0; i < 20; i++)
            deck.addCard("1_19");
        DeckDAO decks = mock(DeckDAO.class);
        when(decks.getDeckForPlayer(any(), eq("Mine"))).thenReturn(deck);
        f.context.put(DeckDAO.class, decks);
        f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        f.context.put(GameRecorder.class, new GameRecorder(null, null, null, _root));
        _handler = new FreeTableRequestHandler(f.context, POLLING);
    }

    @Test
    public void whatPlayersWearIsSeenByAllAndKept() throws Exception {
        //test: card backs and table mats (#2003), as they are when the page is opened; who wears nothing has nothing in the answer
        Looks looks = mock(Looks.class);
        when(looks.atTable("Lisa", Side.LIGHT)).thenReturn(new SeatLook("Moff", "light-hoth", "mat-endor", ""));
        when(looks.atTable("Lisa", Side.DARK)).thenReturn(new SeatLook("Moff", "", "mat-endor", ""));
        f.context.put(Looks.class, looks);
        _handler = new FreeTableRequestHandler(f.context, POLLING);
        String bill = f.member("Bill"), lisa = f.member("Lisa"), code = post("/open", "open=false", bill).getString("code");
        post("/" + code + "/sit", "since=", lisa);
        get("/" + code, lisa);
        JSONObject view = get("/" + code, bill);
        assertNull(view.getJSONObject("table").getJSONArray("seats").getJSONObject(0).get("look"));
        assertEquals(java.util.Map.of("light", "light-hoth", "dark", "", "mat", "mat-endor"), view.getJSONObject("table").getJSONArray("seats").getJSONObject(1).getJSONObject("look"));
        //test: nothing new, no news
        String at = view.getString("at");
        get("/" + code, lisa);
        assertEquals(at, get("/" + code, bill).getString("at"));
        //test: taken off
        when(looks.atTable(eq("Lisa"), any())).thenReturn(null);
        get("/" + code, lisa);
        assertNull(get("/" + code, bill).getJSONObject("table").getJSONArray("seats").getJSONObject(1).get("look"));
    }

    private JSONObject get(String path, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        _handler.handleRequest(path.replaceAll("\\?.*", ""), Requests.get("/gemp-swccg-server/freeTable" + path, cookie), f.context, writer, null);
        for (int i = 0; i < 100 && writer.body == null && path.contains("since"); i++)
            Thread.sleep(20);
        return writer.body == null ? null : JSON.parseObject(writer.body);
    }

    private JSONObject post(String path, String form, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        _handler.handleRequest(path, Requests.post("/gemp-swccg-server/freeTable" + path, form, cookie), f.context, writer, null);
        return JSON.parseObject(writer.body);
    }

    private static String move(String json) {
        return "since=&move=" + URLEncoder.encode(json, StandardCharsets.UTF_8);
    }

    @Test
    public void openSitAndPlay() throws Exception {
        String bill = f.member("Bill"), lisa = f.member("Lisa"), nosy = f.member("Nosy");
        String code = post("/open", "open=false", bill).getString("code");
        assertNotNull(f.chatServer.getChatRoom("Free table " + code));
        //test1: an account is needed, and a seat; who has none hears only who sits there
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> post("/open", "open=false", null)).getStatus());
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> post("/" + code + "/act", move("{\"do\":\"roll\",\"sides\":6}"), null)).getStatus());
        assertEquals(404, assertThrows(HttpProcessingException.class, () -> get("/AAAAAA", bill)).getStatus());
        for (String cookie : new String[]{nosy, null}) {
            JSONObject door = get("/" + code + "?watch=true", cookie);
            assertEquals("Bill", door.getString("host"));
            assertNull(door.get("things"));
        }
        assertEquals(0, get("", lisa).getJSONArray("tables").size(), "not listed");
        assertEquals(1, get("", bill).getJSONArray("mine").size());
        //test2: a deck on the table and a hand that only its player sees
        post("/" + code + "/sit", "since=", lisa);
        assertEquals("That deck is not there any more.", post("/" + code + "/deck", "deck=Nothing&since=", bill).getString("error"));
        JSONObject view = post("/" + code + "/deck", "deck=Mine&since=", bill);
        String reserve = view.getJSONArray("things").getJSONObject(0).getString("i");
        view = post("/" + code + "/act", move("{\"do\":\"put\",\"p\":\"" + reserve + "\",\"k\":3,\"to\":\"hand\"}"), bill);
        assertEquals(3, view.getJSONArray("hand").size());
        assertEquals("1_19", view.getJSONArray("hand").getJSONObject(0).getString("b"));
        JSONObject seen = get("/" + code, lisa);
        assertFalse(seen.toJSONString().contains("1_19"));
        assertEquals(3, seen.getJSONObject("table").getJSONArray("seats").getJSONObject(0).getIntValue("hand"));
        //test3: an answer waits until there is news, and then has only that
        String at = seen.getString("at");
        Thread later = new Thread(() -> {
            try {
                Thread.sleep(300);
                post("/" + code + "/act", move("{\"do\":\"activate\",\"k\":2}"), bill);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
        later.start();
        long start = System.currentTimeMillis();
        JSONObject news = get("/" + code + "?since=" + at, lisa);
        later.join();
        assertTrue(System.currentTimeMillis() - start >= 250);
        assertEquals(2, news.getJSONArray("things").size());
        assertNull(news.get("whole"));
        //test4: watchers when the host lets them, and never a hand
        post("/" + code + "/act", move("{\"do\":\"settings\",\"watch\":true}"), bill);
        JSONObject watched = get("/" + code + "?watch=true", null);
        assertNotNull(watched.getJSONArray("things"));
        assertFalse(watched.toJSONString().contains("1_19"));
        //test5: words that are no step
        assertEquals(400, assertThrows(HttpProcessingException.class, () -> post("/" + code + "/act", "move=nothing", bill)).getStatus());
        assertEquals("Nobody knows how to do that.", post("/" + code + "/act", move("{\"do\":\"win\"}"), bill).getString("error"));
        //test6: who gets up hears it, and the table goes with the last one
        assertTrue(post("/" + code + "/act", move("{\"do\":\"getUp\"}"), bill).getBooleanValue("left"));
        assertTrue(post("/" + code + "/act", move("{\"do\":\"getUp\"}"), lisa).getBooleanValue("left"));
        assertEquals(404, assertThrows(HttpProcessingException.class, () -> get("/" + code, lisa)).getStatus());
        assertNull(f.chatServer.getChatRoom("Free table " + code));
    }
}
