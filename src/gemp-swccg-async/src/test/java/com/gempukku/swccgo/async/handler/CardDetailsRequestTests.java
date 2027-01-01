package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/** GET /deck/cardDetails, as the deck builder asks it. */
public class CardDetailsRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private GuestHandlerFixture f;
    private DeckRequestHandler handler;
    private String cookie;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        cookie = f.member("Card reader");
        f.context.put(DeckDAO.class, mock(DeckDAO.class));
        f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        f.context.put(SwccgoFormatLibrary.class, FORMATS);
        f.context.put(CollectionsManager.class, mock(CollectionsManager.class));
        handler = new DeckRequestHandler(f.context);
    }

    private JSONObject details(String query, String asWhom) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest("/cardDetails", Requests.get("/gemp-swccg-server/deck/cardDetails?" + query, asWhom), f.context, writer, null);
        assertEquals(200, writer.status);
        return JSON.parseObject(writer.body);
    }

    @Test
    public void theAnswerHasTheTextTheVersionsAndTheChosenFormat() throws Exception {
        //test1: an older text: its own words, its versions, legal in Anything Goes and not in the chosen format
        JSONObject card = details("blueprintId=2_45o&format=open", cookie);
        assertEquals("2_45o", card.getString("id"));
        assertEquals("Original printing", card.getJSONObject("version").getString("label"));
        assertEquals("1996-07-01", card.getJSONObject("version").getString("date"));
        assertEquals(LIBRARY.getSwccgoCardBlueprint("2_45o").getGameText(), card.getJSONArray("texts").getJSONObject(0).getString("text"));
        assertEquals(3, card.getJSONArray("versions").size());
        assertEquals("Anything Goes", card.getJSONArray("formats").getJSONObject(0).getString("name"));
        assertFalse(card.getJSONObject("deckFormat").getBooleanValue("legal"));
        assertTrue(details("blueprintId=2_45&format=open", cookie).getJSONObject("deckFormat").getBooleanValue("legal"));
        assertNull(details("blueprintId=2_45", cookie).getJSONObject("deckFormat"));
    }

    @Test
    public void tableRulesCountInTheChosenFormat() throws Exception {
        //test2: "Open (no shields)" is Open with a table option; a Defensive Shield is not legal there
        assertTrue(details("blueprintId=13_54&format=open", cookie).getJSONObject("deckFormat").getBooleanValue("legal"));
        assertFalse(details("blueprintId=13_54&format=open_no_shields", cookie).getJSONObject("deckFormat").getBooleanValue("legal"));
    }

    @Test
    public void anybodyMayAskAndOnlyAboutCards() throws Exception {
        //test3: somebody who follows a link has no account; then an unknown card, no card
        assertEquals(details("blueprintId=2_45", cookie), details("blueprintId=2_45", null));
        for (String asWhom : new String[]{cookie, null})
            for (String query : new String[]{"blueprintId=1_9999", "blueprintId=%3Cb%3E", ""})
                assertEquals(404, assertThrows(HttpProcessingException.class, () -> details(query, asWhom)).getStatus());
    }
}
