package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.PublicDeckDAO;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.events.EventPageService;
import com.gempukku.swccgo.game.CardDetails;
import com.gempukku.swccgo.game.DefaultCardCollection;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.lrevent.LongRunningEventService;
import com.gempukku.swccgo.lrevent.MemoryLongRunningEventRepository;
import io.netty.handler.codec.http.HttpRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** What another site reads when somebody posts a link to a page: always without a sign-in. */
public class LinkPreviewsRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final Path WEB = Path.of("src/main/web");
    private static final String EVIL = "\"><script>alert(1)</script>\n&'";
    private final EventPageService _events = mock(EventPageService.class);
    private final LongRunningEventService _leagues = new LongRunningEventService(new MemoryLongRunningEventRepository());
    private final PublicDeckDAO _public = mock(PublicDeckDAO.class);
    private long _now = 1_000_000;
    private GuestHandlerFixture _f;
    private WebRequestHandler _web;
    @TempDir
    Path _none;

    @BeforeEach
    public void setUp() throws Exception {
        _f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        when(_public.tournamentDecks(anyInt())).thenReturn(List.of(
                new PublicDeckDAO.PublicDeck("t12", false, EVIL, "leia", "e1", "Cup & Co", "open", 1_700_000_000_000L, "1_168,1_291|13_54", 2)));
        DeckDAO decks = mock(DeckDAO.class);
        when(decks.getAllDecksForPlayer(any())).thenReturn(List.of());
        DefaultCardCollection cards = new DefaultCardCollection();
        cards.addItem("1_168", 1);
        CollectionsManager collections = mock(CollectionsManager.class);
        when(collections.getDefaultCollection(false)).thenReturn(cards);
        _f.context.put(DeckDAO.class, decks);
        _f.context.put(PublicDeckDAO.class, _public);
        _f.context.put(CollectionsManager.class, collections);
        _f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        _f.context.put(SwccgoFormatLibrary.class, FORMATS);
        _f.context.put(EventPageService.class, _events);
        _f.context.put(LongRunningEventService.class, _leagues);
        _f.context.put(Path.class, _none.resolve("no-wiki-decks.gz"));
        var decksHandler = new DeckRequestHandler(_f.context, mock(WikiDeckFetcher.class));
        _web = new WebRequestHandler(WEB.toFile().getCanonicalPath() + "/", new LinkPreviews(_f.context, decksHandler.deckFinder(), new CardPictures(WEB.resolve("js/gemp-016/cards/CardImages.js")), () -> _now));
    }

    private record Answer(int status, String body, String etag) {
    }

    private Answer get(String address, String etag) throws Exception {
        Answer[] answer = new Answer[1];
        RecordingResponseWriter writer = new RecordingResponseWriter() {
            @Override
            public void writeFile(String fileName, byte[] bytes, Map<String, String> headers) {
                answer[0] = new Answer(200, new String(bytes, java.nio.charset.StandardCharsets.UTF_8), headers.get("etag"));
            }
        };
        HttpRequest request = Requests.get("/gemp-swccg/" + address, null);
        if (etag != null)
            request.headers().set("If-None-Match", etag);
        _web.handleRequest(address.replaceFirst("\\?.*", ""), request, _f.context, writer, "203.0.113.9");
        return answer[0] != null ? answer[0] : new Answer(writer.status, "", writer.headers.get("etag"));
    }

    /** As a robot reads them, with the escapes undone. */
    private Map<String, String> tags(String address) throws Exception {
        String body = get(address, null).body();
        String head = body.substring(0, body.indexOf("</head>"));
        assertFalse(head.contains("<script>alert"), head);
        Map<String, String> tags = new LinkedHashMap<>();
        Matcher found = Pattern.compile("<meta (?:name|property)=\"([^\"]+)\" content=\"([^\"]*)\">").matcher(head);
        while (found.find())
            if (!found.group(1).equals("viewport"))
                assertNull(tags.put(found.group(1), org.apache.commons.text.StringEscapeUtils.unescapeHtml4(found.group(2))), found.group(1) + " twice");
        return tags;
    }

    private String title(String address) throws Exception {
        return tags(address).get("og:title");
    }

    @Test
    public void ADeck() throws Exception {
        Map<String, String> tags = tags("decks.html?deck=t12");
        assertEquals("\"><script>alert(1)</script> &'", tags.get("og:title"));
        assertEquals("leia \u00b7 Cup & Co \u00b7 14 Nov 2023 \u00b7 Open \u00b7 2 wins \u00b7 Dark Side", tags.get("og:description"));
        assertEquals("https://swccg.com/cards/Premiere-Dark/large/tatooinedockingbay94.gif", tags.get("og:image"));
        assertEquals("summary", tags.get("twitter:card"));
        String raw = get("decks.html?deck=t12", null).body();
        assertTrue(raw.contains("content=\"&quot;&gt;&lt;script&gt;alert(1)&lt;/script&gt; &amp;"), raw.substring(0, 1500));
    }

    @Test
    public void WhatIsNotThereOrNotPublicSaysNothingAboutItself() throws Exception {
        when(_events.page(anyString())).thenReturn(null); // a private one is the same as none
        for (String[] page : new String[][]{{"decks.html", "deck=t99", "deck=mine:Secret", "deck=" + "x".repeat(5000), "deck=", "deck=%zz", "deck=%3Cb%3E", "deck=Secret&deck=t12"},
                {"event.html", "event=ptq-Secret", "event=ptq-Secret&player=Secret", "event=ptq-Secret&game=m1", "event=lr999", "event=lr99999999999"},
                {"includes/league.html", "event=77&player=Secret", "event=Secret", "event=-1"}, {"includes/league-game.html", "pairing=77", "pairing=Secret"},
                {"formats.html", "format=Secret", "format=%22%3E"}, {"card.html", "card=1_9999", "card=Secret", "card=%3Cscript%3E", "card=501_1"}}) {
            Map<String, String> plain = tags(page[0]);
            assertTrue(plain.get("og:title").length() > 5 && plain.get("og:description").length() > 20, page[0]);
            for (int i = 1; i < page.length; i++)
                assertEquals(plain, tags(page[0] + "?" + page[i]), page[0] + "?" + page[i]);
        }
    }

    @Test
    public void AnErrorLeavesThePageAsItIs() throws Exception {
        when(_events.page(anyString())).thenThrow(new RuntimeException("Secret table is missing"));
        Answer answer = get("event.html?event=cup", null);
        assertEquals(200, answer.status());
        assertFalse(answer.body().contains("Secret"));
        assertEquals("An event on GEMP", title("event.html?event=cup"));
    }

    private static Map<String, Object> row(Object... pairs) {
        Map<String, Object> row = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2)
            row.put((String) pairs[i], pairs[i + 1]);
        return row;
    }

    @Test
    public void AnEventAPlayerAndAGame() throws Exception {
        List<Map<String, Object>> standings = List.of(row("player", "Leia", "standing", 1, "won", 2, "lost", 0, "deck", "t11"), row("player", EVIL, "standing", 2, "won", 1, "lost", 1));
        List<Map<String, Object>> games = List.of(row("id", "m1", "round", 1, "dark", "Luke", "light", "Leia", "winner", "Leia", "why", "Luke conceded.", "at", 1_700_000_000_000L), row("id", "m2", "round", 2, "dark", "Leia"));
        when(_events.page("cup")).thenReturn(row("name", "The <i>Cup</i>", "format", "Open", "over", true, "start", 1_700_000_000_000L, "standings", standings, "games", games));
        Map<String, String> event = tags("event.html?event=cup");
        assertEquals("The <i>Cup</i>", event.get("og:title"));
        assertTrue(event.get("og:description").startsWith("14 Nov 2023 \u00b7 Open \u00b7 2 players \u00b7 Finished \u00b7 1. Leia, 2. "), event.toString());
        assertEquals("Place 1 of 2 \u00b7 2 wins, 0 losses \u00b7 Open", tags("event.html?event=cup&player=Leia").get("og:description"));
        assertEquals("Leia in The <i>Cup</i>", title("event.html?event=cup&player=Leia"));
        assertEquals("Luke and Leia, The <i>Cup</i>", title("event.html?event=cup&game=m1"));
        assertEquals("Round 1 \u00b7 Leia won \u00b7 Luke conceded. \u00b7 14 Nov 2023", tags("event.html?event=cup&game=m1").get("og:description"));
        assertEquals("Round 2 \u00b7 No opponent this round", tags("event.html?event=cup&game=m2").get("og:description"));
        for (String more : List.of("&player=Nobody", "&game=m9"))
            assertEquals("An event on GEMP", title("event.html?event=cup" + more), "nothing that only the address says");
        assertFalse(get("event.html?event=cup", null).body().contains("t11"), "no decks");
    }

    @Test
    public void ALongLeague() throws Exception {
        when(_f.playerDao.getPlayer(41)).thenReturn(new Player(41, "Leia", "x", "u", null, null, null, null));
        when(_f.playerDao.getPlayer("Leia")).thenReturn(new Player(41, "Leia", "x", "u", null, null, null, null));
        when(_f.playerDao.getPlayer("Han")).thenReturn(new Player(43, "Han", "x", "u", null, null, null, null));
        int event = _leagues.createEvent("Players & Friends", "", "[]", com.gempukku.swccgo.lrevent.LeagueKind.CHALLENGER);
        when(_f.playerDao.getPlayer(42)).thenReturn(new Player(42, "Luke", "x", "u", null, null, null, null));
        int game = _leagues.addPublishedPairing(event, _leagues.addLeg(event, 1, "open", "{}", 0, 10), _leagues.addParticipant(event, 41, null), _leagues.addParticipant(event, 42, null), 0, 10);
        assertEquals("Leia and Luke, Players & Friends", title("includes/league-game.html?pairing=" + game));
        assertEquals("Open \u00b7 Week of 1 Jan 1970", tags("includes/league-game.html?pairing=" + game).get("og:description"));
        for (String page : List.of("event.html?event=lr" + event, "includes/league.html?event=" + event)) {
            assertEquals("Players & Friends", title(page));
            assertEquals("Players & Friends", title(page + "&player=all"));
            assertEquals("Leia in Players & Friends", title(page + "&player=Leia"));
            assertFalse(title(page + "&player=Han").contains("Han"), "has an account and is not in this league");
        }
    }

    @Test
    public void AFormat() throws Exception {
        assertEquals("Open, a Star Wars CCG format", title("formats.html?format=open"));
        assertEquals(FORMATS.getFormatInfo("open").description(), tags("formats.html?format=open").get("og:description"));
        for (SwccgFormat format : FORMATS.getAllFormats().values())
            assertEquals(format.isPlaytesting(), title("formats.html?format=" + format.getCode()).equals("Formats on GEMP"), format.getCode());
    }

    @Test
    public void ACard() throws Exception {
        Map<String, String> vader = tags("card.html?card=1_168");
        assertEquals("Darth Vader", vader.get("og:title"));
        assertTrue(vader.get("og:description").startsWith("Dark Side \u00b7 Character \u00b7 ") && vader.get("og:description").length() <= 300, vader.toString());
        assertEquals("https://swccg.com/cards/Premiere-Dark/large/darthvader.gif", vader.get("og:image"));
        assertEquals("summary_large_image", vader.get("twitter:card"));
        assertEquals(vader.get("og:image"), tags("card.html?card=1_168*").get("og:image"), "a foil has the same picture");
        assertTrue(tags("card.html?card=2_45o").get("og:description").contains("Original printing"));
    }

    @Test
    public void ACardThatIsOnlyBeingTestedIsForNobodyElse() {
        List<String> hidden = new ArrayList<>();
        List<SwccgFormat> playtesting = FORMATS.getAllFormats().values().stream().filter(SwccgFormat::isPlaytesting).toList();
        for (String id : List.of("1_168", "2_45", "13_54"))
            if (CardDetails.forVisitor(LIBRARY, playtesting, id) == null)
                hidden.add(id);
        assertEquals(3, hidden.size(), "no format but those of the playtesters allows them");
        assertNotNull(CardDetails.forVisitor(LIBRARY, FORMATS.getAllFormats().values(), "1_168"));
    }

    @Test
    public void ItIsKeptForAMinuteAndTheBrowserToo() throws Exception {
        when(_events.page("cup")).thenReturn(row("name", "One", "format", "Open", "standings", List.of(), "games", List.of()));
        Answer first = get("event.html?event=cup", null);
        assertEquals(304, get("event.html?event=cup", first.etag()).status());
        assertEquals(304, get("event.html?event=cup&utm=x", first.etag()).status());
        verify(_events, times(1)).page("cup");
        when(_events.page("cup")).thenReturn(row("name", "Two", "format", "Open", "standings", List.of(), "games", List.of()));
        _now += LinkPreviews.KEEP_MILLIS + 1;
        Answer second = get("event.html?event=cup", first.etag());
        assertEquals(200, second.status());
        assertTrue(second.body().contains("content=\"Two\""));
        assertNotEquals(second.etag(), get("event.html", null).etag());
    }

    @Test
    public void EveryCardWithAPictureHasOneThatAnybodyCanLoad() throws Exception {
        CardPictures pictures = new CardPictures(WEB.resolve("js/gemp-016/cards/CardImages.js"));
        for (String id : List.of("1_168", "1_291", "15_62", "13_54"))
            assertTrue(pictures.of(id).startsWith("https://swccg.com/"), id);
        assertNull(pictures.of("nothing"));
        assertNull(new CardPictures(_none.resolve("no.js")).of("1_168"));
        assertTrue(Files.readString(WEB.resolve("card.html")).contains("</head>"));
    }
}
