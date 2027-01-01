package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.guest.GuestIdentity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** GET /game/&lt;id&gt;/cardDetails: the inspector's game text, for members and for a guest in their own game. */
public class InspectedCardRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private GuestHandlerFixture f;
    private GameRequestHandler handler;
    private String guest;

    @BeforeEach
    public void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        f.context.put(SwccgoFormatLibrary.class, FORMATS);
        handler = new GameRequestHandler(f.context, null);
        guest = GuestIdentity.COOKIE + "=" + Requests.cookieValue(f.guestStart(new GuestRequestHandler(f.context), null, "1.2.3.4").headers.get("set-cookie"));
        f.guestStart(new GuestRequestHandler(f.context), null, "5.6.7.8");
        f.swccgoServer.getGameById("g1");
    }

    private RecordingResponseWriter ask(String gameId, String blueprintId, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest("/" + gameId + "/cardDetails",
                Requests.get("/gemp-swccg-server/game/" + gameId + "/cardDetails?blueprintId=" + blueprintId, cookie), f.context, writer, "1.2.3.4");
        return writer;
    }

    private void refused(int status, String gameId, String blueprintId, String cookie) {
        assertEquals(status, assertThrows(HttpProcessingException.class, () -> ask(gameId, blueprintId, cookie)).getStatus());
    }

    @Test
    public void theTextOfThisVersionIsSent() throws Exception {
        //test1: a guest in their own game reads the printed text of 2_45o
        assertEquals(LIBRARY.getSwccgoCardBlueprint("2_45o").getGameText(),
                JSON.parseObject(ask("g1", "2_45o", guest).body).getJSONArray("texts").getJSONObject(0).getString("text"));
        //test2: the back of a two-sided card is marked
        var sides = JSON.parseObject(ask("g1", "7_138", guest).body).getJSONArray("texts");
        assertFalse(sides.getJSONObject(0).getBooleanValue("back"));
        assertTrue(sides.getJSONObject(1).getBooleanValue("back"));
    }

    @Test
    public void aCardBackOrAnotherGameTellsNothing() {
        //test3: the id of a face-down card is a card back; somebody else's game and no sign-in are refused
        refused(404, "g1", "-1_1", guest);
        refused(404, "g1", "111", guest);
        refused(401, "g2", "2_45", guest);
        refused(401, "g1", "2_45", null);
    }
}
