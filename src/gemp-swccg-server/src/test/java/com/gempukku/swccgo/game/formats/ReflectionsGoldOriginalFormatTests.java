package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.collection.LegacyCardPool;
import com.gempukku.swccgo.collection.TextStateCardPool;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SortAndFilterCards;
import com.gempukku.swccgo.game.StartingCredits;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

/**
 * The 310 original 2001 Reflections Gold playtest cards (15_No; docs/legacy-versions.md "Reflections Gold originals"):
 * selectable in Anything Goes and in Reflections Gold Original (2001 playtest), which plays set 15 only with them.
 */
public class ReflectionsGoldOriginalFormatTests {
    private static final Set<String> OWN_CLASS = Set.of("15_2o", "15_62o", "15_72o", "15_82o", "15_116o", "15_133o",
            "15_136o", "15_150o", "15_162o", "15_309o");
    private static SwccgCardBlueprintLibrary library;
    private static SwccgoFormatLibrary formats;
    private static SwccgFormat original;

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
        formats = new SwccgoFormatLibrary(library);
        original = formats.getFormat("reflections_gold_original");
    }

    private static SwccgDeck deck(String... cards) {
        SwccgDeck deck = new SwccgDeck("originals");
        for (String card : cards)
            deck.addCard(card);
        while (deck.getCards().size() < 60)
            deck.addCard("1_28"); // Rebel Trooper
        return deck;
    }

    private static Set<String> gold(String filter) {
        var all = new CollectionsManager(null, null, null, library).getDefaultCollection(false).getAll().values();
        Set<String> ids = new TreeSet<>();
        for (CardCollection.Item item : new SortAndFilterCards().process(filter, all, library, formats, Map.of())) {
            if (item.getBlueprintId().startsWith("15_"))
                ids.add(item.getBlueprintId());
        }
        return ids;
    }

    private static Set<String> ids(String suffix) {
        Set<String> ids = new TreeSet<>();
        for (int i = 1; i <= 310; i++)
            ids.add("15_" + i + suffix);
        return ids;
    }

    @Test
    public void EveryOriginalLoadsAndPlaysAsTheBareCardUnlessItHasItsOwnClass() {
        for (String id : ids("o")) {
            var state = library.getSwccgoCardBlueprint(id);
            assertNotNull(id, state);
            String bare = id.substring(0, id.length() - 1);
            if (OWN_CLASS.contains(id)) {
                assertEquals(id, library.getBaseBlueprintId(id));
                assertEquals(bare, state.getTextState().currentId());
            } else {
                assertEquals(bare, library.getBaseBlueprintId(id));
                assertSame(id, library.getSwccgoCardBlueprint(bare).getClass(), state.getClass());
            }
            assertEquals("the game shows the original's own picture", id, library.getLoadedBlueprintId(state));
        }
    }

    @Test
    public void EveryOriginalHasItsOwnScan() throws Exception {
        String js = Files.readString(Paths.get("..", "gemp-swccg-async", "src", "main", "web", "js", "gemp-016", "cards", "CardImages.js"));
        Matcher m = Pattern.compile("(?m)^\"(15_\\d+o)\":\"(https://wiki\\.swccg\\.com/images/[^\"]+/RG-C1-[^\"]+\\.jpg)\",$").matcher(js);
        Set<String> found = new TreeSet<>();
        Set<String> urls = new HashSet<>();
        while (m.find()) {
            found.add(m.group(1));
            assertTrue(m.group(1), urls.add(m.group(2)));
        }
        assertEquals(ids("o"), found);
    }

    @Test
    public void AnythingGoesOffersTheOriginalsNextToTheRemasteredCards() throws Exception {
        Set<String> both = ids("o");
        both.addAll(ids(""));
        assertEquals(both, gold("format:anything_goes"));
        formats.getFormat("anything_goes").validateDeck(deck("15_1", "15_1o", "15_2", "15_2o"));
    }

    @Test
    public void ReflectionsGoldOriginalOffersOnlyTheOriginals() {
        assertEquals("Reflections Gold Original (2001 playtest)", original.getName());
        assertTrue(formats.getHallFormats().containsKey("reflections_gold_original"));
        assertEquals(ids("o"), gold("format:reflections_gold_original"));
        assertEquals(ids("o"), gold("set:reflections_gold_original"));
        assertEquals(formats.getFormat("premiere_reflections_gold").getValidSets(), original.getValidSets());
        assertEquals(5, StartingCredits.resolve(original, null));
        var pool = original.getAllCardBlueprintsValidInFormat();
        for (String id : List.of("15_1o", "15_2o")) {
            var card = library.getSwccgoCardBlueprint(id);
            assertEquals(id, 1L, pool.stream().filter(c -> c == card).count());
        }
        assertFalse(pool.contains(library.getSwccgoCardBlueprint("15_2")));
    }

    @Test
    public void ReflectionsGoldOriginalPlaysTheOriginalOfARemasteredCard() throws Exception {
        SwccgDeck saved = deck("15_1", "15_2", "15_116o", "15_3*");
        original.validateDeck(saved);
        assertEquals(List.of("15_1o", "15_2o", "15_116o", "15_3o*"), original.resolveDeck(saved).getCards().subList(0, 4));
        assertEquals("15_1", saved.getCards().get(0));
        assertEquals("1_28", original.resolveCardId("1_28"));
        // Older texts of other sets and Virtual cards are not part of the format
        for (String id : List.of("2_45o", "200_1"))
            assertThrows(id, DeckInvalidException.class, () -> original.validateCard(id, false));
    }

    @Test
    public void OtherFormatsDoNotOfferTheOriginals() throws Exception {
        assertEquals(ids(""), gold("format:premiere_reflections_gold"));
        for (String id : List.of("15_1o", "15_2o")) {
            for (String code : List.of("premiere_reflections_gold", "open", "legacy"))
                assertThrows(id + " " + code, DeckInvalidException.class, () -> formats.getFormat(code).validateCard(id, false));
        }
        formats.getFormat("premiere_reflections_gold").validateCard("15_1", false);
    }

    @Test
    public void AliasedOriginalKeepsItsPictureInHallDecksAndDeckLists() {
        for (String id : List.of("15_1o", "15_2o")) {
            assertEquals(id, LegacyCardPool.defaultDeckPrinting(library, id));
            assertEquals(id, TextStateCardPool.displayId(library, id));
            assertEquals(id, TextStateCardPool.displayId(library, id + "*"));
        }
        // Any other alias still shows its base card
        assertEquals("107_5", LegacyCardPool.defaultDeckPrinting(library, "57_214"));
        assertEquals("107_5", TextStateCardPool.displayId(library, "57_214"));
    }
}
