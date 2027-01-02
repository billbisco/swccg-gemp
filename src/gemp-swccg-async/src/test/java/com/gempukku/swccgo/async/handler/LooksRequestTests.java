package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.achievements.MemoryAchievementAwardDAO;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.DefaultCardCollection;
import com.gempukku.swccgo.looks.LookCatalog;
import com.gempukku.swccgo.looks.LookDAO;
import com.gempukku.swccgo.looks.Looks;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** The shop for titles and card backs over HTTP (#2003). */
public class LooksRequestTests {
    private final CollectionsManager _collections = mock(CollectionsManager.class);
    private final LookDAO _dao = new LookDAO.InMemory();
    private GuestHandlerFixture f;
    private LooksRequestHandler _handler;
    private String _bill;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        f.context.put(Looks.class, new Looks(LookCatalog.get(), _dao, _collections, new MemoryAchievementAwardDAO(), f.playerDao));
        _bill = f.member("Bill");
        _handler = new LooksRequestHandler(f.context);
        DefaultCardCollection cards = new DefaultCardCollection();
        cards.addCurrency(300);
        when(_collections.getPlayerCollection(any(com.gempukku.swccgo.game.Player.class), eq("permanent"))).thenReturn(cards);
        when(_collections.removeCurrencyIfClaimed(anyString(), any(), eq(CollectionType.MY_CARDS), eq(250), any()))
                .thenAnswer(call -> ((BooleanSupplier) call.getArgument(4)).getAsBoolean());
    }

    private JsonObject ask(String uri, String body, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        _handler.handleRequest(uri, body == null ? Requests.get("/gemp-swccg-server/looks" + uri, cookie) : Requests.post("/gemp-swccg-server/looks" + uri, body, cookie), f.context, writer, null);
        return JsonParser.parseString(writer.body).getAsJsonObject();
    }

    private int refused(String uri, String body, String cookie) {
        return assertThrows(HttpProcessingException.class, () -> ask(uri, body, cookie)).getStatus();
    }

    private static JsonObject item(JsonObject shop, String id) {
        for (JsonElement item : shop.getAsJsonArray("items"))
            if (item.getAsJsonObject().get("id").getAsString().equals(id))
                return item.getAsJsonObject();
        throw new AssertionError(id);
    }

    @Test
    public void TheShopIsReadAndBoughtFromAndEverythingIsTheSignedInPlayers() throws Exception {
        //test1: everything is there, with what the player has
        JsonObject shop = ask("", null, _bill);
        assertEquals(300, shop.get("credits").getAsInt());
        assertEquals("Bill", shop.get("player").getAsString());
        assertEquals(LookCatalog.get().items().size(), shop.getAsJsonArray("items").size());
        assertFalse(item(shop, "title-moff").get("owned").getAsBoolean());
        //test2: bought, worn, taken off
        shop = ask("/buy", "item=title-moff&price=250", _bill);
        assertTrue(item(shop, "title-moff").get("owned").getAsBoolean());
        assertFalse(shop.has("said"));
        assertEquals("has it", ask("/buy", "item=title-moff&price=250", _bill).get("said").getAsString());
        assertTrue(item(ask("/wear", "kind=title&item=title-moff", _bill), "title-moff").get("worn").getAsBoolean());
        assertFalse(item(ask("/wear", "kind=title&item=", _bill), "title-moff").get("worn").getAsBoolean());
        //test3: why not
        assertEquals("price changed", ask("/buy", "item=light-hoth&price=1", _bill).get("said").getAsString());
        assertEquals("not enough", ask("/buy", "item=light-hoth&price=500", _bill).get("said").getAsString());
        assertEquals("not for sale", ask("/buy", "item=title-high-roller&price=0", _bill).get("said").getAsString());
        assertEquals(400, refused("/buy", "item=title-moff&price=x", _bill));
        assertEquals(400, refused("/wear", "kind=title&item=title-smuggler", _bill));
        assertEquals(400, refused("/wear", "kind=hat&item=", _bill));
        //test4: only for somebody who is signed in, and only by POST
        assertEquals(401, refused("", null, null));
        assertEquals(401, refused("/buy", "item=title-moff&price=250", null));
        assertEquals(404, refused("/buy", null, _bill));
        assertEquals(404, refused("/other", "item=", _bill));
    }

    @Test
    public void EveryItemHasItsPictureAndItIsSmall() {
        for (LookCatalog.Item item : LookCatalog.get().items())
            if (item.picture() != null) {
                File picture = new File("src/main/web/" + item.picture());
                assertTrue(picture.isFile(), item.picture());
                assertTrue(picture.length() < (item.kind() == LookCatalog.Kind.MAT ? 60_000 : 30_000), item.picture() + " is small");
            }
    }
}
