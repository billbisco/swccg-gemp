package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.db.PublicDeckDAO;
import com.gempukku.swccgo.decks.DeckCatalogDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;

import java.nio.file.Files;
import java.nio.file.Path;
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
    private Path _file;

    @AfterEach
    public void tearDown() throws Exception {
        Files.deleteIfExists(_file);
    }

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
        var cards = new com.gempukku.swccgo.game.DefaultCardCollection();
        cards.addItem("1_168", 60);
        CollectionsManager collections = mock(CollectionsManager.class);
        when(collections.getDefaultCollection(false)).thenReturn(cards);
        _f.context.put(CollectionsManager.class, collections);
        _file = Files.createTempFile("decks", ".gz");
        try (var out = new java.util.zip.GZIPOutputStream(Files.newOutputStream(_file))) {
            out.write(("{\"id\":12345,\"page\":\"2001 Worlds & Co\",\"players\":[{\"name\":\"Hunter\",\"page\":null}],\"event\":{\"name\":\"2001 World Championship\",\"page\":null},\"stage\":\"Day 2\","
                    + "\"format\":{\"name\":\"x\",\"page\":\"Premiere - Death Star II\"},\"year\":2001,\"date\":\"2001-07\",\"side\":\"Dark\",\"finish\":\"1\",\"complete\":true,\"gemp\":null,"
                    + "\"cards\":[[\"Darth Vader (Premiere)\",2,\"Character\",null],[null,4,\"Not identified\",\"Vadr\"]],\"outside\":[[\"Rare Card\",1,\"x\",null]]}").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        _f.context.put(Path.class, _file);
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
        assertEquals(0, find("from=2", null).getJSONArray("decks").size());
        //test2: nobody's own decks are there, also not for their owner unless asked
        assertFalse(get("/find", "", null).body.contains("My secret"));
        assertFalse(get("/find", "", _cookie).body.contains("My secret"));
        assertTrue(get("/find", "mine=true", _cookie).body.contains("My secret"));
        assertFalse(get("/find", "mine=true", _f.member("han")).body.contains("My secret"));
        assertEquals(401, refused("/find", "mine=true", null));
        //test3: nonsense
        for (String query : List.of("side=UP", "year=1", "year=20x4", "from=-1", "from=9999999"))
            assertEquals(400, refused("/find", query, null), query);
        assertEquals(0, find("format=nothing", null).getIntValue("count"));
    }

    @Test
    public void ADeckOfTheWikiLeadsToItsPageAndItsFile() throws Exception {
        JSONObject answer = find("year=2001&format=premiere_ds2", null);
        assertEquals(1, answer.getIntValue("count"));
        JSONObject deck = answer.getJSONArray("decks").getJSONObject(0);
        assertEquals(List.of("wiki:12345", "deck-12345.txt", "wiki", "Hunter", "2001 World Championship", "Day 2", "2001-07", "1", "Premiere - Death Star II", 6, true, "2001 Worlds & Co"),
                List.of(deck.get("id"), deck.get("file"), deck.get("kind"), deck.get("player"), deck.get("event"), deck.get("stage"), deck.get("date"), deck.get("finish"), deck.get("format"), deck.get("cards"), deck.get("whole"), deck.get("page")));
        assertEquals(false, answer.get("member"), "a visitor can't have the server fetch files of the wiki");
        Element cards = get("/found", "id=wiki:12345", null).xml.getDocumentElement();
        assertEquals(0, cards.getElementsByTagName("card").getLength(), "the page's own names only");
        Element vader = (Element) cards.getElementsByTagName("listed").item(0), unread = (Element) cards.getElementsByTagName("listed").item(1), outside = (Element) cards.getElementsByTagName("listedOutside").item(0);
        assertEquals("2 Darth Vader (Premiere) 4 Vadr false 1 Rare Card", String.join(" ", vader.getAttribute("count"), vader.getAttribute("page"), unread.getAttribute("count"), unread.getAttribute("title"),
                "" + unread.hasAttribute("page"), outside.getAttribute("count"), outside.getAttribute("title")));
        assertEquals(404, refused("/found", "id=wiki:12345&open=true", _cookie), "it opens from its file");
        //test2: one list in full, with the numbers that the search with it has
        assertEquals("[{\"value\":\"Hunter\",\"label\":\"Hunter\",\"count\":1},{\"value\":\"leia\",\"label\":\"leia\",\"count\":1}]", JSON.toJSONString(find("list=player", null).get("choices"), com.alibaba.fastjson.serializer.SerializerFeature.SortField)
                .replaceAll("\\{\"count\":(\\d+),\"label\":(\"\\w+\"),\"value\":(\"\\w+\")}", "{\"value\":$3,\"label\":$2,\"count\":$1}"));
    }

    /** The wiki makes drafts of its decklist pages from these answers (docs/find-a-deck.md). */
    @Test
    public void TheDecksOfAnEventCanBeReadByItsId() throws Exception {
        JSONObject event = find("kind=tournament&list=event", null).getJSONArray("choices").getJSONObject(0);
        assertEquals(List.of("e1", "Cup & Co", 1), List.of(event.get("value"), event.get("label"), event.get("count")));
        assertEquals(0, find("kind=league&list=event", null).getJSONArray("choices").size());
        JSONObject answer = find("event=e1&from=0", null), deck = answer.getJSONArray("decks").getJSONObject(0);
        assertEquals(1, answer.getIntValue("count"));
        assertEquals(List.of("t12", "tournament", "<b>Hunt</b>", "leia", "Open", 1_700_000_000_000L, "DARK"),
                List.of(deck.get("id"), deck.get("kind"), deck.get("name"), deck.get("player"), deck.get("format"), deck.get("time"), deck.get("side")));
        assertEquals(0, find("event=Cup+%26+Co", null).getIntValue("count"), "the id, not the name: two events can have one name");
        Element cards = get("/found", "id=t12", null).xml.getDocumentElement(), outside = (Element) cards.getElementsByTagName("cardOutsideDeck").item(0);
        assertEquals("1_168 7_297", ((Element) cards.getElementsByTagName("card").item(0)).getAttribute("blueprintId") + " " + ((Element) cards.getElementsByTagName("card").item(1)).getAttribute("blueprintId"));
        assertEquals("13_54", outside.getAttribute("blueprintId"));
        assertFalse(outside.getAttribute("title").isEmpty());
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
        assertEquals(400, refused("/played", "start=x&year=1", null));
        assertEquals(0, JSON.parseObject(get("/played", "year=2001&start=" + java.net.URLEncoder.encode(start, "UTF-8"), null).body).getIntValue("decks"));
    }

    /** A deck of the wiki that the catalogue has: no file of the wiki is asked for, by nobody. */
    @Test
    public void ADeckOfTheCatalogueIsOpenedFromItsRow() throws Exception {
        DeckCatalogDAO catalogue = mock(DeckCatalogDAO.class);
        DeckCatalogDAO.Stored stored = new DeckCatalogDAO.Stored(5, new DeckCatalogDAO.Row("wiki", "12345", "PTDS HD Hunter DS 2001 Worlds.txt", "Hunt", "2001 Worlds & Co", "Hunter", null, null, null, null, null, 0,
                "2001", 2001, "D", "1", null, null, null, 4, true, "1_168:2|13_54", "[[\"missing\",1,\"Rare <Card>\"],[\"standin\",1,\"Darth Vader (X)\",\"1_168\"]]", List.of()));
        when(catalogue.isAvailable()).thenReturn(true);
        when(catalogue.has("wiki")).thenReturn(true);
        when(catalogue.byId(5)).thenReturn(stored);
        when(catalogue.byKey("wiki", "12345")).thenReturn(stored);
        when(catalogue.byAlias("wiki", "PTDS HD Hunter DS 2001 Worlds.txt")).thenReturn(stored);
        doAnswer(call -> {
            ((DeckCatalogDAO.Reader) call.getArgument(1)).read(stored, new int[0]);
            return null;
        }).when(catalogue).read(any(), any());
        _f.context.put(DeckCatalogDAO.class, catalogue);
        WikiDeckFetcher wiki = mock(WikiDeckFetcher.class);
        when(wiki.fetch("Other.txt")).thenReturn(java.util.concurrent.CompletableFuture.failedFuture(new HttpProcessingException(404)));
        _handler = new DeckRequestHandler(_f.context, wiki);
        JSONObject deck = find("words=hunt+worlds", null).getJSONArray("decks").getJSONObject(0);
        assertEquals(List.of("c5", true, "2001 Worlds & Co", 4), List.of(deck.get("id"), deck.get("ready"), deck.get("page"), deck.get("cards")));
        for (String id : List.of("c5", "wiki:12345")) {
            Element cards = get("/found", "id=" + id, null).xml.getDocumentElement();
            assertEquals("Hunt", cards.getAttribute("name"));
            assertEquals(2, cards.getElementsByTagName("card").getLength());
            assertEquals(1, cards.getElementsByTagName("cardOutsideDeck").getLength());
            assertEquals("Rare <Card>", ((Element) cards.getElementsByTagName("missingCard").item(0)).getAttribute("title"));
            assertEquals("Darth Vader (X)", ((Element) cards.getElementsByTagName("standIn").item(0)).getAttribute("played"));
        }
        assertEquals(401, refused("/found", "id=c5&open=true", null));
        assertEquals(2, get("/found", "id=c5&open=true", _cookie).xml.getElementsByTagName("card").getLength());
        assertEquals(404, refused("/found", "id=c6", _cookie));
        //test2: the links of the wiki's pages, which still need a sign-in
        for (String file : List.of("deck-12345.txt", "PTDS_HD_Hunter_DS_2001_Worlds.txt")) {
            assertEquals(2, get("/wiki", "file=" + file, _cookie).xml.getElementsByTagName("card").getLength());
            assertEquals(401, refused("/wiki", "file=" + file, null));
        }
        verifyNoInteractions(wiki);
        //test3: what the catalogue lacks comes from the wiki
        assertEquals(404, get("/wiki", "file=Other.txt", _cookie).status);
        verify(wiki).fetch("Other.txt");
    }
}
