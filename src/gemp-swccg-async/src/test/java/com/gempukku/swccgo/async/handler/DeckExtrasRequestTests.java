package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckExtrasDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** The Maybe pile, the notes and the earlier versions of a deck, over HTTP. */
public class DeckExtrasRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private final DeckDAO _decks = mock(DeckDAO.class);
    private final DeckExtrasDAO _extras = mock(DeckExtrasDAO.class);
    private GuestHandlerFixture _f;
    private DeckRequestHandler _handler;
    private String _cookie;

    @BeforeEach
    public void setUp() throws Exception {
        _f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        _cookie = _f.member("bill");
        _f.context.put(DeckDAO.class, _decks);
        _f.context.put(DeckExtrasDAO.class, _extras);
        _f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        _f.context.put(SwccgoFormatLibrary.class, FORMATS);
        _f.context.put(CollectionsManager.class, mock(CollectionsManager.class));
        SwccgoServer server = mock(SwccgoServer.class);
        when(server.createDeckWithValidate(anyString(), anyString())).thenAnswer(call -> deck(call.getArgument(1)));
        _f.context.put(SwccgoServer.class, server);
        _handler = new DeckRequestHandler(_f.context, mock(WikiDeckFetcher.class));
        when(_decks.getDeckForPlayer(any(), eq("Mine"))).thenReturn(deck("1_2,1_2|"));
        when(_extras.isAvailable()).thenReturn(true);
        when(_extras.get(any(), anyString())).thenReturn(DeckExtrasDAO.Extras.NONE);
        when(_extras.store(any(), anyString(), any(), any())).thenReturn(true);
    }

    private static SwccgDeck deck(String contents) {
        return DeckSerialization.buildDeckFromContents("Mine", contents, LIBRARY);
    }

    private RecordingResponseWriter post(String uri, String form) throws Exception {
        var writer = new RecordingResponseWriter();
        _handler.handleRequest(uri, Requests.post("/gemp-swccg-server/deck" + uri, form, _cookie), _f.context, writer, null);
        return writer;
    }

    private RecordingResponseWriter get(String uri, String query, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        _handler.handleRequest(uri, Requests.get("/gemp-swccg-server/deck" + uri + "?" + query, cookie), _f.context, writer, null);
        return writer;
    }

    private static Player bill() {
        return argThat(player -> player.getName().equals("bill"));
    }

    private static String encoded(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    @Test
    public void TheVersionBeforeIsKeptAndTheDeckIsSavedWithItsOwnCardsOnly() throws Exception {
        Document answer = post("", "deckName=Mine&deckContents=1_2,1_3|1_4&maybe=" + encoded("1_5,1_6,9999_1,<b>|1_7") + "&notes=" + encoded("vs Hunt Down: \u00fc \ud83d\ude00\r\nsave Luke\u0007 ")).xml;
        //test1: first the version, then the deck, then the rest; unknown cards are dropped, and so are control characters
        InOrder order = inOrder(_extras, _decks);
        order.verify(_extras).keepVersion(bill(), eq("Mine"), eq("1_2,1_3|1_4"));
        order.verify(_decks).saveDeckForPlayer(bill(), eq("Mine"), argThat(deck -> deck.getCards().equals(List.of("1_2", "1_3")) && deck.getCardsOutsideDeck().equals(List.of("1_4"))));
        order.verify(_extras).store(bill(), eq("Mine"), any(), any());
        verify(_extras).store(bill(), eq("Mine"), eq("1_5,1_6,1_7"), eq("vs Hunt Down: \u00fc \ud83d\ude00\nsave Luke"));
        assertEquals("", answer.getDocumentElement().getAttribute("extras"));
        //test2: a save without them, as from the join screen, leaves them alone; one part alone is one part alone
        post("", "deckName=Mine&deckContents=1_2|");
        verify(_extras, times(1)).store(any(), any(), any(), any());
        post("", "deckName=Mine&deckContents=1_2|&notes=");
        verify(_extras).store(bill(), eq("Mine"), isNull(), eq(""));
    }

    @Test
    public void NothingBesideTheDeckStopsASave() throws Exception {
        //test1: the page is told that the Maybe pile and notes are not stored
        when(_extras.store(any(), anyString(), any(), any())).thenReturn(false).thenThrow(new RuntimeException("no database"));
        doThrow(new RuntimeException("no database")).when(_extras).keepVersion(any(), anyString(), anyString());
        for (int i = 0; i < 2; i++)
            assertEquals("false", post("", "deckName=Mine&deckContents=1_2|&notes=x").xml.getDocumentElement().getAttribute("extras"));
        //test2: also on a server without a place for them
        _f.context.remove(DeckExtrasDAO.class);
        _handler = new DeckRequestHandler(_f.context, mock(WikiDeckFetcher.class));
        assertEquals("false", post("", "deckName=Mine&deckContents=1_2|&notes=x").xml.getDocumentElement().getAttribute("extras"));
        assertEquals("", post("", "deckName=Mine&deckContents=1_2|").xml.getDocumentElement().getAttribute("extras"));
        verify(_decks, times(4)).saveDeckForPlayer(any(), eq("Mine"), any());
        assertFalse(JSON.parseObject(get("/versions", "deckName=Mine", _cookie).body).getBooleanValue("available"));
    }

    @Test
    public void OnlyWhoAsksGetsThemWithTheDeck() throws Exception {
        when(_extras.get(bill(), eq("Mine"))).thenReturn(new DeckExtrasDAO.Extras("1_5,1_5", "a < b"));
        Element root = get("", "deckName=Mine&extras=true", _cookie).xml.getDocumentElement();
        assertEquals(2, root.getElementsByTagName("maybeCard").getLength());
        assertEquals("1_5", ((Element) root.getElementsByTagName("maybeCard").item(0)).getAttribute("blueprintId"));
        assertFalse(((Element) root.getElementsByTagName("maybeCard").item(0)).getAttribute("title").isEmpty());
        assertEquals("a < b", root.getElementsByTagName("notes").item(0).getTextContent());
        assertEquals(2, root.getElementsByTagName("card").getLength());
        root = get("", "deckName=Mine", _cookie).xml.getDocumentElement();
        assertEquals(0, root.getElementsByTagName("maybeCard").getLength() + root.getElementsByTagName("notes").getLength());
    }

    @Test
    public void ADownloadHasTheMaybePileAndNotTheNotes() throws Exception {
        when(_extras.get(bill(), eq("Mine"))).thenReturn(new DeckExtrasDAO.Extras("1_5,1_5", "secret notes"));
        String file = get("", "deckName=Mine&pretty=true", _cookie).body;
        assertTrue(file.contains("maybeCard"), file);
        assertTrue(file.contains("blueprintId=\"1_5\""), file);
        assertFalse(file.contains("<notes"), file);
        assertFalse(file.contains("secret notes"), file);
        Document committee = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new java.io.ByteArrayInputStream(file.getBytes(StandardCharsets.UTF_8)));
        assertEquals(2, committee.getElementsByTagName("card").getLength());
        assertEquals(0, committee.getElementsByTagName("cardOutsideDeck").getLength());
        assertEquals(2, committee.getElementsByTagName("maybeCard").getLength());
    }

    @Test
    public void ThePlayerSeesTheVersionsOfTheirOwnDeck() throws Exception {
        when(_extras.versions(bill(), eq("Mine"))).thenReturn(List.of(new DeckExtrasDAO.Version(8, 5L, 9, "1_2,1_3|1_4"), new DeckExtrasDAO.Version(7, null, 5, "1_2|")));
        JSONObject answer = JSON.parseObject(get("/versions", "deckName=Mine", _cookie).body);
        assertTrue(answer.getBooleanValue("available"));
        JSONObject version = answer.getJSONArray("versions").getJSONObject(0);
        assertEquals(List.of(8, 5, 9, "1_2,1_3|1_4"), List.of(version.get("id"), version.get("saved"), version.get("replaced"), version.get("contents")));
        assertNull(answer.getJSONArray("versions").getJSONObject(1).get("saved"));
        Element root = get("/version", "deckName=Mine&id=8", _cookie).xml.getDocumentElement();
        assertEquals(2, root.getElementsByTagName("card").getLength());
        assertEquals(1, root.getElementsByTagName("cardOutsideDeck").getLength());
        //test2: a version that is not of this deck, or of somebody else, is not there; and nobody is anybody's
        for (String query : List.of("deckName=Mine&id=9", "deckName=Other&id=8", "id=8", "deckName=Mine"))
            assertEquals(404, assertThrows(HttpProcessingException.class, () -> get("/version", query, _cookie)).getStatus(), query);
        String leia = _f.member("leia");
        assertEquals(404, assertThrows(HttpProcessingException.class, () -> get("/version", "deckName=Mine&id=8", leia)).getStatus());
        assertEquals(0, JSON.parseObject(get("/versions", "deckName=Mine", leia).body).getJSONArray("versions").size());
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> get("/versions", "deckName=Mine", null)).getStatus());
    }

    @Test
    public void ADeletedDeckLeavesNothing() throws Exception {
        post("/delete", "deckName=Mine");
        InOrder order = inOrder(_extras, _decks);
        order.verify(_extras).forget(bill(), eq("Mine"));
        order.verify(_decks).deleteDeckForPlayer(bill(), eq("Mine"));
    }

    @Test
    public void NotesAreCutToTheirLength() {
        String long_ = "a".repeat(DeckRequestHandler.NOTES_LENGTH - 1) + "\ud83d\ude00b";
        assertEquals("a".repeat(DeckRequestHandler.NOTES_LENGTH - 1), DeckRequestHandler.cleanNotes(long_));
        assertEquals("a\n\tb", DeckRequestHandler.cleanNotes("a\r\n\tb\u0000\uffff\ud83d\r\n"));
    }
}
