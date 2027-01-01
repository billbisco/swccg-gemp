package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** POST /deck/rename never replaces another deck. */
public class DeckRenameTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private GuestHandlerFixture f;
    private DeckDAO dao;
    private DeckRequestHandler handler;
    private String cookie;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        cookie = f.member("Deck owner");
        dao = mock(DeckDAO.class);
        f.context.put(DeckDAO.class, dao);
        f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        f.context.put(SwccgoFormatLibrary.class, FORMATS);
        f.context.put(CollectionsManager.class, mock(CollectionsManager.class));
        handler = new DeckRequestHandler(f.context, mock(WikiDeckFetcher.class));
        when(dao.renameDeck(any(), anyString(), anyString())).thenAnswer(call -> new SwccgDeck(call.getArgument(2)));
        when(dao.getDeckForPlayer(any(), eq("Mine"))).thenReturn(new SwccgDeck("Mine"));
        when(dao.getDeckForPlayer(any(), eq("Other"))).thenReturn(new SwccgDeck("Other"));
    }

    private int rename(String from, String to) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest("/rename", Requests.post("/gemp-swccg-server/deck/rename", "oldDeckName=" + from + "&deckName=" + to, cookie),
                f.context, writer, null);
        return writer.status;
    }

    @Test
    public void ANameAnotherDeckHasIsRefusedAndNothingIsRenamed() throws Exception {
        assertEquals(409, assertThrows(HttpProcessingException.class, () -> rename("Mine", "Other")).getStatus());
        verify(dao, never()).renameDeck(any(), anyString(), anyString());
    }

    @Test
    public void AFreeNameAndTheSameNameAreFine() throws Exception {
        assertEquals(200, rename("Mine", "New"));
        assertEquals(200, rename("Mine", "Mine"));
    }
}
