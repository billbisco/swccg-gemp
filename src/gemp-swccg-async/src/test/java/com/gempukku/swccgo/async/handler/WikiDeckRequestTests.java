package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** GET /deck/wiki: the request a wiki deck link makes. */
public class WikiDeckRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String NAME = "PANH Test LS 1996.txt";
    private GuestHandlerFixture f;
    private WikiDeckFetcher wiki;
    private DeckDAO dao;
    private DeckRequestHandler handler;
    private String cookie;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        cookie = f.member("Wiki reader");
        dao = mock(DeckDAO.class);
        wiki = mock(WikiDeckFetcher.class);
        f.context.put(DeckDAO.class, dao);
        f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        f.context.put(SwccgoFormatLibrary.class, FORMATS);
        f.context.put(CollectionsManager.class, mock(CollectionsManager.class));
        handler = new DeckRequestHandler(f.context, wiki);
    }

    private RecordingResponseWriter open(String fileName, String as) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest("/wiki", Requests.get("/gemp-swccg-server/deck/wiki?file=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8), as),
                f.context, writer, null);
        return writer;
    }

    private void wikiHas(String xml) {
        when(wiki.fetch(anyString())).thenReturn(CompletableFuture.completedFuture(xml.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    public void AWikiDeckHasGempsOwnTitlesAndNothingFromTheFileButNames() throws Exception {
        wikiHas("<deck><!-- Yoda's Hope played: GEMP has no card with its text; 1_172 (x) stands in --><card blueprintId=\"1_172\" title=\"&lt;b&gt;fake\" testingText=\"&lt;script&gt;\" horizontal=\"true\"/>"
                + "<card blueprintId=\"9999_1\" title=\"&lt;b&gt;New&lt;/b&gt;\"/><cardOutsideDeck blueprintId=\"13_54\"/></deck>");
        var writer = open(NAME, cookie);
        assertEquals(200, writer.status);
        Element deck = writer.xml.getDocumentElement();
        assertEquals("PANH Test LS 1996", deck.getAttribute("name"));
        Element card = (Element) deck.getElementsByTagName("card").item(0);
        assertEquals(1, deck.getElementsByTagName("card").getLength());
        assertEquals(1, deck.getElementsByTagName("cardOutsideDeck").getLength());
        assertEquals("false", card.getAttribute("horizontal"));
        assertEquals("", card.getAttribute("testingText"));
        assertEquals(-1, card.getAttribute("title").indexOf("fake"));
        Element missing = (Element) deck.getElementsByTagName("missingCard").item(0);
        assertEquals("<b>New</b>", missing.getAttribute("title"));
        assertEquals("1", missing.getAttribute("count"));
        assertEquals("Yoda's Hope", ((Element) deck.getElementsByTagName("standIn").item(0)).getAttribute("played"));
        verifyNoInteractions(dao);
    }

    @Test
    public void ADeckMadeFromAWikiPageHasItsOwnNameAndSaysWhatIsLeftOut() throws Exception {
        wikiHas("<deck><!-- deck: PVB7.1 Vile Culpepper DS 2010 Worlds --><!-- not identified: 2x Blasted Orchid --><!-- other side: 1x Battle Plan --><card blueprintId=\"1_172\"/></deck>");
        Element deck = open("deck-12345.txt", cookie).xml.getDocumentElement();
        assertEquals("PVB7.1 Vile Culpepper DS 2010 Worlds", deck.getAttribute("name"));
        Element unread = (Element) deck.getElementsByTagName("unreadCard").item(0);
        assertEquals("Blasted Orchid", unread.getAttribute("title"));
        assertEquals("2", unread.getAttribute("count"));
        assertEquals("Battle Plan", ((Element) deck.getElementsByTagName("otherSideCard").item(0)).getAttribute("title"));
        assertEquals(0, deck.getElementsByTagName("missingCard").getLength());
    }

    @Test
    public void SomeoneNotSignedInIsAskedToSignInAndTheWikiIsNotAsked() {
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> open(NAME, null)).getStatus());
        verifyNoInteractions(wiki);
    }

    @Test
    public void ABadNameIsRefusedAndTheWikiIsNotAsked() {
        for (String name : new String[]{"", "../LocalSettings.php", "https://evil.example/a.txt", "a/b.txt", "a%2fb.txt"})
            assertEquals(400, assertThrows(HttpProcessingException.class, () -> open(name, cookie)).getStatus());
        verifyNoInteractions(wiki);
    }

    @Test
    public void ProblemsKeepTheirStatus() throws Exception {
        when(wiki.fetch(any())).thenReturn(CompletableFuture.failedFuture(new HttpProcessingException(404)));
        assertEquals(404, open(NAME, cookie).status);
        wikiHas("not a deck");
        var writer = open(NAME, cookie);
        assertEquals(422, writer.status);
        assertNull(writer.xml);
    }

    @Test
    public void SigningInComesBackToTheDeck() {
        String page = "deckBuild.html?wikideck=2020-worlds-d1-d%27AmboiseDS-TTO.txt";
        assertEquals("/play/" + page, OidcRequestHandler.safeReturn("/play/" + page, "https://swccg.com/play/"));
        assertEquals("/gemp-swccg/" + page, OidcRequestHandler.safeReturn("/gemp-swccg/" + page, "https://test.swccg.com/gemp-swccg/"));
        String accents = "/play/deckBuild.html?wikideck=M%C3%BCller%E2%80%99s%20Ma%C3%B1ana%20(1).txt";
        assertEquals(accents, OidcRequestHandler.safeReturn(accents, "https://swccg.com/play/"));
    }
}
