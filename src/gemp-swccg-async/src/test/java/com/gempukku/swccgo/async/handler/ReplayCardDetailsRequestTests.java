package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.*;

/** GET /replay/cardDetails: the inspector's game text in a replay, for anybody who has the link. */
public class ReplayCardDetailsRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private final GameRecorder recorder = mock(GameRecorder.class);
    private GuestHandlerFixture f;
    private ReplayRequestHandler handler;

    @BeforeEach
    public void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        f.context.put(GameRecorder.class, recorder);
        f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        f.context.put(SwccgoFormatLibrary.class, FORMATS);
        handler = new ReplayRequestHandler(f.context);
    }

    private RecordingResponseWriter ask(String path, String query) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest(path, Requests.get("/gemp-swccg-server/replay" + path + query, null), f.context, writer, "1.2.3.4");
        return writer;
    }

    private void refused(String path, String query) {
        assertEquals(404, assertThrows(HttpProcessingException.class, () -> ask(path, query)).getStatus());
    }

    @Test
    public void theTextNeedsNoSignIn() throws Exception {
        //test1: the text of exactly this version, without a cookie
        assertEquals(LIBRARY.getSwccgoCardBlueprint("2_45o").getGameText(),
                JSON.parseObject(ask("/cardDetails", "?blueprintId=2_45o").body).getJSONArray("texts").getJSONObject(0).getString("text"));
    }

    @Test
    public void otherAddressesAreAsBefore() throws Exception {
        //test2: a card back and nonsense have no text; a replay that does not exist is not found
        refused("/cardDetails", "?blueprintId=-1_1");
        refused("/cardDetails", "");
        refused("/17$abc", "");
        verify(recorder).getRecordedGame("17", "abc", null, null, false);
        refused("/../17$abc", "");
        verify(recorder, times(1)).getRecordedGame(any(), any(), nullable(String.class), nullable(String.class), eq(false));
    }

    @Test
    public void playtestCardsHaveNoTextHere() {
        //test3: a card that only the Playtesting format has
        for (int set = 501; set < 600; set++)
            for (int number = 1; number < 60; number++) {
                String id = set + "_" + number;
                if (LIBRARY.getSwccgoCardBlueprint(id) == null || FORMATS.getAllFormats().values().stream()
                        .anyMatch(format -> !format.isPlaytesting() && com.gempukku.swccgo.game.CardDetails.allows(format, id)))
                    continue;
                refused("/cardDetails", "?blueprintId=" + id);
            }
    }
}
