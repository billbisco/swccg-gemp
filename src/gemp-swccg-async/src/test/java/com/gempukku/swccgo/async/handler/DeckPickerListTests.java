package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** What the deck picker of the hall asks: which decks are not legal and why, their tags and when they were saved. */
public class DeckPickerListTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private GuestHandlerFixture f;
    private DeckDAO dao;
    private DeckRequestHandler handler;
    private String cookie;
    private SwccgDeck deck;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        cookie = f.member("Deck picker");
        dao = mock(DeckDAO.class);
        f.context.put(DeckDAO.class, dao);
        f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        f.context.put(SwccgoFormatLibrary.class, FORMATS);
        f.context.put(CollectionsManager.class, mock(CollectionsManager.class));
        handler = new DeckRequestHandler(f.context);
        deck = new SwccgDeck("Too small");
        while (deck.getCards().size() < 59) deck.addCard("1_175");
        deck.setSourceCollection("default");
        when(dao.getAllDecksForPlayer(any(Player.class))).thenReturn(List.of(deck));
    }

    private RecordingResponseWriter list(String query) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest("/list", Requests.get("/gemp-swccg-server/deck/list?collection=default&" + query, cookie),
                f.context, writer, null);
        assertEquals(200, writer.status);
        return writer;
    }

    @Test
    public void ADeckThatIsNotLegalIsListedOnlyWhenAskedForWithItsReason() throws Exception {
        assertEquals(0, list("format=open").xml.getElementsByTagName("darkDeck").getLength());
        for (String options : List.of("", "&gameOptions=%7B%22timer%22%3A%22blitz%22%7D")) {
            var entry = (org.w3c.dom.Element) list("format=open&withIllegal=true" + options).xml.getElementsByTagName("darkDeck").item(0);
            assertEquals("Deck contains 59 cards, however 60 cards are required.", entry.getAttribute("reason"));
        }
        deck.addCard("1_175");
        deck.setFormatIndex(null);
        deck.setTags("Control,Teams");
        deck.setModified(5);
        var entry = (org.w3c.dom.Element) list("format=open&withIllegal=true").xml.getElementsByTagName("darkDeck").item(0);
        assertEquals("", entry.getAttribute("reason"));
        assertEquals("Control,Teams", entry.getAttribute("tags"));
        assertEquals("5", entry.getAttribute("modified"));
    }

    /** Options that are not the format's own decide about a deck, and the reason names what the table asks for. */
    @Test
    public void AnOptionOfTheTableMakesADeckNotLegalAndSaysWhy() throws Exception {
        deck.addCard("1_175");
        deck.addCardOutsideDeck("13_52");
        assertEquals("", ((org.w3c.dom.Element) list("format=open&withIllegal=true").xml.getElementsByTagName("darkDeck").item(0)).getAttribute("reason"));
        String options = "&gameOptions=" + java.net.URLEncoder.encode("{\"noShields\":\"true\"}", java.nio.charset.StandardCharsets.UTF_8);
        assertEquals(0, list("format=open" + options).xml.getElementsByTagName("darkDeck").getLength());
        String reason = ((org.w3c.dom.Element) list("format=open&withIllegal=true" + options).xml.getElementsByTagName("darkDeck").item(0)).getAttribute("reason");
        assertTrue(reason.toLowerCase().contains("shield"), reason);
    }

    @Test
    public void TagsAreTidiedAndOnlyForADeckOfOnesOwn() throws Exception {
        when(dao.getDeckForPlayer(any(Player.class), eq("Too small"))).thenReturn(deck);
        var writer = new RecordingResponseWriter();
        handler.handleRequest("/tags", Requests.post("/gemp-swccg-server/deck/tags", "deckName=Too+small&tags=+Control+,,control,Teams", cookie), f.context, writer, null);
        verify(dao).setDeckTags(any(Player.class), eq("Too small"), eq("Control,Teams"));
        assertEquals(404, assertThrows(HttpProcessingException.class, () -> handler.handleRequest("/tags",
                Requests.post("/gemp-swccg-server/deck/tags", "deckName=Another&tags=x", cookie), f.context, new RecordingResponseWriter(), null)).getStatus());
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> handler.handleRequest("/tags",
                Requests.post("/gemp-swccg-server/deck/tags", "deckName=Too+small&tags=x", null), f.context, new RecordingResponseWriter(), null)).getStatus());
    }
}
