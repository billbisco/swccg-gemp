package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.db.PublicDeckDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

/** GET /deck/find, /deck/found and /deck/played. */
public class DeckFinderRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private final DeckDAO _decks = mock(DeckDAO.class);
    private GuestHandlerFixture _f;
    private DeckRequestHandler _handler;
    private String _cookie;

    @BeforeEach
    public void setUp() throws Exception {
        _f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        _cookie = _f.member("bill");
        PublicDeckDAO publicDecks = mock(PublicDeckDAO.class);
        when(publicDecks.tournamentDecks(anyInt())).thenReturn(List.of(new PublicDeckDAO.PublicDeck("t12", false, "<b>Hunt</b>", "leia", "e1", "Cup & Co", "open", 1_700_000_000_000L, "1_168,7_297|13_54", 2)));
        when(_decks.getAllDecksForPlayer(any())).thenReturn(List.of());
        when(_decks.getAllDecksForPlayer(argThat(player -> player != null && player.getName().equals("bill")))).thenReturn(List.of(DeckSerialization.buildDeckFromContents("My secret", "1_168|", LIBRARY)));
        when(_f.playerDao.getPlayer("Librarian")).thenReturn(new Player(1, "Librarian", "x", "u", null, null, null, null));
        _f.context.put(DeckDAO.class, _decks);
        _f.context.put(PublicDeckDAO.class, publicDecks);
        _f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        _f.context.put(SwccgoFormatLibrary.class, FORMATS);
        _f.context.put(CollectionsManager.class, mock(CollectionsManager.class));
        _handler = new DeckRequestHandler(_f.context, mock(WikiDeckFetcher.class));
    }

    private RecordingResponseWriter get(String uri, String query, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        _handler.handleRequest(uri, Requests.get("/gemp-swccg-server/deck" + uri + "?" + query, cookie), _f.context, writer, null);
        return writer;
    }

    private JSONObject find(String query, String cookie) throws Exception {
        return JSON.parseObject(get("/find", query, cookie).body);
    }

    private int refused(String uri, String query, String cookie) {
        return assertThrows(HttpProcessingException.class, () -> get(uri, query, cookie), query).getStatus();
    }

    @Test
    public void AnybodyMaySearchThePublicDecks() throws Exception {
        JSONObject answer = find("card=Darth+Vader&year=2023&side=DARK&kind=&words=", null);
        assertEquals(1, answer.getIntValue("count"));
        JSONObject deck = answer.getJSONArray("decks").getJSONObject(0);
        assertEquals(List.of("t12", "<b>Hunt</b>", "leia", "Cup & Co", 1_700_000_000_000L, 2, "DARK", 2),
                List.of(deck.get("id"), deck.get("name"), deck.get("player"), deck.get("event"), deck.get("time"), deck.get("wins"), deck.get("side"), deck.get("cards")));
        assertEquals("Darth Vader", answer.getJSONObject("choices").getJSONArray("card").getJSONObject(0).getString("label"));
        assertTrue(answer.getJSONObject("choices").getJSONArray("format").stream().noneMatch(one -> FORMATS.getFormat(((JSONObject) one).getString("value")).isPlaytesting()));
        assertEquals(1, find("format=open", null).getIntValue("count"));
        assertEquals(0, find("from=1", null).getJSONArray("decks").size());
        //test2: nobody's own decks are there, also not for their owner unless asked
        assertFalse(get("/find", "", null).body.contains("My secret"));
        assertFalse(get("/find", "", _cookie).body.contains("My secret"));
        assertTrue(get("/find", "mine=true", _cookie).body.contains("My secret"));
        assertFalse(get("/find", "mine=true", _f.member("han")).body.contains("My secret"));
        assertEquals(401, refused("/find", "mine=true", null));
        //test3: nonsense
        for (String query : List.of("side=UP", "year=1", "year=20x4", "from=-1", "from=9999999"))
            assertEquals(400, refused("/find", query, null), query);
        assertEquals(404, refused("/find", "format=nothing", null));
    }

    @Test
    public void AFoundDeckIsReadByAnybodyAndOpenedByMembers() throws Exception {
        Element deck = get("/found", "id=t12", null).xml.getDocumentElement();
        assertEquals("<b>Hunt</b>", deck.getAttribute("name"));
        assertEquals(2, deck.getElementsByTagName("card").getLength());
        assertEquals(1, deck.getElementsByTagName("cardOutsideDeck").getLength());
        assertEquals(401, refused("/found", "id=t12&open=true", null));
        assertEquals(2, get("/found", "id=t12&open=true", _cookie).xml.getDocumentElement().getElementsByTagName("card").getLength());
        for (String query : List.of("id=t13", "id=mine:My+secret", ""))
            assertEquals(404, refused("/found", query, _cookie), query);
    }

    @Test
    public void WhatDecksWithAnObjectivePlayed() throws Exception {
        String start = find("", null).getJSONArray("decks").getJSONObject(0).getString("start");
        JSONObject played = JSON.parseObject(get("/played", "start=" + java.net.URLEncoder.encode(start, "UTF-8"), null).body);
        assertEquals(List.of(1, 2023, 2023, 2), List.of(played.get("decks"), played.get("from"), played.get("to"), played.getJSONArray("cards").size()));
        assertEquals(0, JSON.parseObject(get("/played", "start=Nothing", null).body).getIntValue("decks"));
        assertEquals(400, refused("/played", "", null));
    }
}
