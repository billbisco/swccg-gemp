package com.gempukku.swccgo.async.handler;

import com.gempukku.polling.LongPollingSystem;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.db.PlayerGameSettingsDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.asking.AskingSettings;
import com.gempukku.swccgo.game.asking.KeptAsking;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Passing in advance over HTTP: the game page's requests and My Account's (docs/passing.md). */
public class PassingRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    /** The settings table; broken, it answers as a database without it. */
    private static class Table implements PlayerGameSettingsDAO {
        final Map<String, String> rows = new HashMap<>();
        boolean broken;

        @Override
        public Map<String, String> load(int playerId) {
            if (broken)
                throw new RuntimeException("no such table");
            Map<String, String> mine = new HashMap<>();
            rows.forEach((key, value) -> {
                if (key.startsWith(playerId + ":"))
                    mine.put(key.substring(key.indexOf(':') + 1), value);
            });
            return mine;
        }

        @Override
        public void save(int playerId, String form, String format, String options) {
            if (broken)
                throw new RuntimeException("no such table");
            rows.put(playerId + ":" + form + "|" + format, options);
        }
    }

    private GuestHandlerFixture f;
    private final Table table = new Table();
    private final AskingSettings bills = new AskingSettings();
    private final SwccgGameMediator game = mock(SwccgGameMediator.class);
    private GameRequestHandler handler;
    private String bill;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        f.context.put(PlayerGameSettingsDAO.class, table);
        f.context.put(KeptAsking.class, new KeptAsking(table, f.playerDao));
        bill = f.member("Bill");
        when(f.swccgoServer.getGameById("g")).thenReturn(game);
        when(game.getSeatCount()).thenReturn(4);
        when(game.getPassing("Bill")).thenReturn(bills);
        handler = new GameRequestHandler(f.context, mock(LongPollingSystem.class));
    }

    private JsonObject get(String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest("/g/passing", Requests.get("/gemp-swccg-server/game/g/passing?participantId=null", cookie), f.context, writer, null);
        return JsonParser.parseString(writer.body).getAsJsonObject();
    }

    private JsonObject post(String body, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest("/g/passing", Requests.post("/gemp-swccg-server/game/g/passing", body, cookie), f.context, writer, null);
        assertEquals(200, writer.status);
        return JsonParser.parseString(writer.body).getAsJsonObject();
    }

    private int refused(String body, String cookie) {
        return assertThrows(HttpProcessingException.class, () -> post(body, cookie)).getStatus();
    }

    @Test
    public void ThePageChangesAndReadsThePlayersOwnSettings() throws Exception {
        //test1: each change is answered with everything, and the player's page hears of it
        assertEquals("CONCERNS_ME", post("do=preset&value=CONCERNS_ME&keep=false", bill).get("preset").getAsString());
        assertEquals("TURN", post("do=until&value=TURN", bill).get("until").getAsString());
        assertTrue(post("do=next&value=true", bill).get("next").getAsBoolean());
        verify(game, times(3)).tellPassing("Bill");
        assertTrue(table.rows.isEmpty(), "nothing is stored unless the player says so");
        //test2: a card of any printing is marked by its plain id and shown with its title
        JsonObject card = post("do=card&card=1_44*&value=NEVER&keep=true", bill).getAsJsonArray("cards").get(0).getAsJsonObject();
        assertEquals("{\"card\":\"1_44\",\"title\":\"Beggar\",\"value\":\"NEVER\",\"kept\":true}", card.toString());
        //test3: kept for games of this kind only; the same mark without "remember" is for this game
        post("do=preset&value=QUICK&keep=true", bill);
        assertEquals("{\"more\":\"QUICK\"}", table.rows.get("7:passing|presets"));
        assertFalse(post("do=card&card=1_44&value=NEVER&keep=false", bill).getAsJsonArray("cards").get(0).getAsJsonObject().get("kept").getAsBoolean());
        assertEquals("{}", table.rows.get("7:passing|cards"));
        assertEquals(0, post("do=card&card=1_44&value=NONE&keep=true", bill).getAsJsonArray("cards").size());
        //test4: what was passed is plain text
        assertEquals("Han plays Sense - Optional responses", PassingRequests.plain("Han plays <div class='cardHint' value='1_113'>Sense</div> -\n Optional responses"));
        assertEquals(0, get(bill).get("passedCount").getAsInt());
        assertTrue(get(bill).get("kept").getAsBoolean());
    }

    @Test
    public void NobodyElseGetsThem() throws Exception {
        //test1: an onlooker, a guest without a seat and somebody not signed in
        Player leia = new Player(8, "Leia", "x", "u", null, null, null, null);
        when(f.playerDao.getPlayer("Leia")).thenReturn(leia);
        String other = "loggedUser=" + f.loggedUsers.logUser("Leia");
        assertEquals(403, refused("do=preset&value=QUICK", other));
        assertEquals(403, assertThrows(HttpProcessingException.class, () -> get(other)).getStatus());
        assertEquals(401, refused("do=preset&value=QUICK", null));
        //test2: an administrator does not get them either by naming the player
        Player admin = new Player(9, "Boss", "x", "a", null, null, null, null);
        when(f.playerDao.getPlayer("Boss")).thenReturn(admin);
        assertEquals(403, refused("do=preset&value=QUICK&participantId=Bill", "loggedUser=" + f.loggedUsers.logUser("Boss")));
        assertEquals(AskingSettings.Preset.EVERY_TIME, bills.getPreset());
        verify(game, never()).tellPassing(any());
    }

    @Test
    public void UnknownValuesChangeNothing() throws Exception {
        //test1: every part of a request is checked
        for (String body : new String[]{"do=preset&value=SOMETIMES", "do=until&value=EVER", "do=next&value=1", "do=card&card=1_44&value=MAYBE",
                "do=card&card=99999_1&value=NEVER", "do=card&card=<b>&value=NEVER", "do=card&value=NEVER", "do=other&value=1", "value=QUICK"})
            assertEquals(400, refused(body, bill), body);
        assertTrue(bills.isAskedEveryTime() && bills.getMarks().isEmpty() && table.rows.isEmpty());
        //test2: a game that is gone
        assertEquals(404, assertThrows(HttpProcessingException.class, () -> handler.handleRequest("/x/passing",
                Requests.get("/gemp-swccg-server/game/x/passing", bill), f.context, new RecordingResponseWriter(), null)).getStatus());
    }

    @Test
    public void WithoutTheTableTheGameStillListens() throws Exception {
        //test1: the change counts in the game, and the page is told that it is not kept
        table.broken = true;
        JsonObject state = post("do=preset&value=QUICK&keep=true", bill);
        assertEquals("QUICK", state.get("preset").getAsString());
        assertFalse(state.get("kept").getAsBoolean());
        assertEquals("ALWAYS", post("do=card&card=1_44&value=ALWAYS&keep=true", bill).getAsJsonArray("cards").get(0).getAsJsonObject().get("value").getAsString());
    }

    @Test
    public void AGuestsChoicesAreNotStored() throws Exception {
        //test1: a guest at their own table changes them for the game; the browser keeps them
        var start = f.guestStart(new GuestRequestHandler(f.context), null, "1.2.3.4");
        String cookie = start.headers.get("set-cookie") == null ? start.headers.get("Set-Cookie") : start.headers.get("set-cookie");
        cookie = Requests.cookieValue(cookie);
        AskingSettings guests = new AskingSettings();
        when(f.swccgoServer.getGameById("g1").getPassing(anyString())).thenReturn(guests);
        var writer = new RecordingResponseWriter();
        handler.handleRequest("/g1/passing", Requests.post("/gemp-swccg-server/game/g1/passing", "do=preset&value=QUICK&keep=true", cookie), f.context, writer, null);
        assertFalse(JsonParser.parseString(writer.body).getAsJsonObject().get("kept").getAsBoolean());
        assertEquals(AskingSettings.Preset.QUICK, guests.getPreset());
        assertTrue(table.rows.isEmpty());
    }

    @Test
    public void MyAccountKeepsThemForLaterGames() throws Exception {
        //test1: the usual presets first, then what the player chose; the Play form's settings do not list them
        f.context.put(com.gempukku.swccgo.game.GameHistoryService.class, mock(com.gempukku.swccgo.game.GameHistoryService.class));
        var account = new PlayerStatsRequestHandler(f.context);
        var writer = new RecordingResponseWriter();
        account.handleRequest("/passing", Requests.get("/gemp-swccg-server/playerStats/passing", bill), f.context, writer, null);
        assertEquals("{\"kept\":true,\"two\":\"EVERY_TIME\",\"more\":\"CONCERNS_ME\",\"cards\":[]}", writer.body);
        account.handleRequest("/passing", Requests.post("/gemp-swccg-server/playerStats/passing", "do=two&value=QUICK", bill), f.context, writer, null);
        account.handleRequest("/passing", Requests.post("/gemp-swccg-server/playerStats/passing", "do=card&card=1_44&value=ALWAYS", bill), f.context, writer, null);
        assertEquals("{\"kept\":true,\"two\":\"QUICK\",\"more\":\"CONCERNS_ME\",\"cards\":[{\"card\":\"1_44\",\"title\":\"Beggar\",\"value\":\"ALWAYS\"}]}", writer.body);
        account.handleRequest("/gameSettings", Requests.get("/gemp-swccg-server/playerStats/gameSettings", bill), f.context, writer, null);
        assertEquals("{}", writer.body);
        //test2: a server that can't store says so
        table.broken = true;
        assertEquals(503, assertThrows(HttpProcessingException.class, () -> account.handleRequest("/passing",
                Requests.post("/gemp-swccg-server/playerStats/passing", "do=two&value=QUICK", bill), f.context, writer, null)).getStatus());
    }
}
