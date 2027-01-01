package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.game.DefaultCardCollection;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.league.LeagueService;
import com.gempukku.polling.LongPollingSystem;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** What the Format Definitions page asks: all formats, card names, and what the formats say about a card. */
public class FormatDefinitionsRequestTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private GuestHandlerFixture f;
    private HallRequestHandler handler;
    private String cookie;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        cookie = f.member("Reader");
        var cards = new DefaultCardCollection();
        for (String id : List.of("1_168", "1_169", "13_54", "2_45", "2_45o"))
            cards.addItem(id, 1);
        var collections = mock(CollectionsManager.class);
        when(collections.getDefaultCollection(false)).thenReturn(cards);
        f.context.put(CollectionsManager.class, collections);
        f.context.put(SwccgCardBlueprintLibrary.class, LIBRARY);
        f.context.put(SwccgoFormatLibrary.class, FORMATS);
        f.context.put(LeagueService.class, mock(LeagueService.class));
        handler = new HallRequestHandler(f.context, mock(LongPollingSystem.class));
    }

    private String get(String uri, String query, String asWhom) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest(uri, Requests.get("/gemp-swccg-server/hall" + uri + "?" + query, asWhom), f.context, writer, null);
        assertEquals(200, writer.status);
        return writer.body;
    }

    private static List<String> found(String regex, String text) {
        List<String> result = new ArrayList<>();
        for (Matcher m = Pattern.compile(regex, Pattern.DOTALL).matcher(text); m.find(); )
            result.add(m.group(1));
        return result;
    }

    @Test
    public void EveryFormatSaysTheSameAsTheOldPage() throws Exception {
        Map<String, JsonObject> formats = new LinkedHashMap<>();
        for (JsonElement element : JsonParser.parseString(get("/formats/json", "details=true", cookie)).getAsJsonObject().getAsJsonArray("formats"))
            formats.put(element.getAsJsonObject().get("name").getAsString(), element.getAsJsonObject());
        String[] old = get("/formats/html", "", cookie).split("class=\"format-name\"");
        int compared = 0, cards = 0;
        for (int i = 1; i < old.length; i++) {
            JsonObject json = formats.get(found("format-name-label\"[^>]*>([^<]*)<", old[i]).get(0));
            assertNotNull(json);
            String[][] lists = {{"banned", "x-listed"}, {"restricted", "r-listed"}, {"alsoValid", "additional-valid"}};
            for (String[] list : lists) {
                List<String> part = found("format-" + list[1] + "-content\"[^>]*>(.*?)</ul>", old[i]);
                List<String> ids = part.isEmpty() ? List.of() : found("cardHint' value='([^']*)'", part.get(0));
                // the old page also showed playtesting cards to everybody
                List<String> expected = ids.stream().filter(id -> !id.startsWith("501_")).toList();
                List<String> actual = new ArrayList<>();
                json.getAsJsonArray(list[0]).forEach(id -> actual.add(id.getAsString()));
                assertEquals(expected, actual, json.get("name") + " " + list[0]);
                cards += actual.size();
            }
            List<String> sets = found("<li>([^<]*)</li>", found("format-valid-sets-content\"[^>]*>(.*?)</ul>", old[i]).get(0));
            List<String> actualSets = new ArrayList<>();
            json.getAsJsonArray("sets").forEach(set -> actualSets.add(set.getAsString()));
            assertEquals(sets, actualSets, json.get("name") + " sets");
            compared++;
        }
        assertEquals(FORMATS.getHallFormats().values().stream().filter(format -> !format.isPlaytesting()).count(), compared);
        System.out.println("Compared " + compared + " formats, " + cards + " listed cards, with the old page.");
    }

    @Test
    public void AnybodyMayReadTheFormatsWithoutPlaytesting() throws Exception {
        String visitor = get("/formats/json", "details=true", null);
        assertEquals(get("/formats/json", "details=true", cookie), visitor);
        JsonParser.parseString(visitor).getAsJsonObject().getAsJsonArray("formats")
                .forEach(format -> assertFalse(FORMATS.getFormat(format.getAsJsonObject().get("code").getAsString()).isPlaytesting()));
    }

    @Test
    public void ACardIsFoundByNameAndEveryFormatAnswers() throws Exception {
        String name = JsonParser.parseString(get("/formats/cards", "q=darth+va", cookie)).getAsJsonArray().get(0).getAsString();
        assertEquals("Darth Vader", name);
        JsonObject answer = JsonParser.parseString(get("/formats/cards", "name=Darth+Vader", cookie)).getAsJsonObject();
        assertEquals("dark", answer.getAsJsonObject("cards").entrySet().iterator().next().getValue().getAsJsonObject().get("side").getAsString());
        assertEquals(FORMATS.getAllFormats().values().stream().filter(format -> !format.isPlaytesting()).count(), answer.getAsJsonArray("formats").size());
        for (String query : List.of("name=Nobody", "name=%3Cb%3E"))
            assertEquals(404, assertThrows(HttpProcessingException.class, () -> get("/formats/cards", query, cookie)).getStatus());
        assertEquals(400, assertThrows(HttpProcessingException.class, () -> get("/formats/cards", "", cookie)).getStatus());
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> get("/formats/cards", "q=vader", null)).getStatus());
    }
}
