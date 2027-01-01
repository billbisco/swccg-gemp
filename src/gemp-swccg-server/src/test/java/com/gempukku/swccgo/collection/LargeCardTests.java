package com.gempukku.swccgo.collection;

import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.DefaultCardCollection;
import com.gempukku.swccgo.game.SortAndFilterCards;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** The large marker (~): oversized cards are entries of their own in collections and decks, and the same card otherwise. */
public class LargeCardTests {
    private static SwccgCardBlueprintLibrary library;
    private static SwccgoFormatLibrary formats;
    private static CollectionsManager collections;

    @BeforeClass
    public static void load() {
        library = new SwccgCardBlueprintLibrary();
        formats = new SwccgoFormatLibrary(library);
        collections = new CollectionsManager(null, null, null, library);
    }

    @Test
    public void MarkersAreReadInAnyOrderAndWrittenInOne() {
        for (String id : new String[]{"7_297*~", "7_297~*"})
            assertEquals("7_297*~", BlueprintModifiers.normalize(id));
        for (String id : new String[]{"1_80^*~", "1_80~*^", "1_80*^~", "1_80~^*"})
            assertEquals("1_80^*~", BlueprintModifiers.normalize(id));
        assertEquals("7_297_BACK~", BlueprintModifiers.normalize("7_297~_BACK"));
        assertEquals("7_297", BlueprintModifiers.normalize("7_297"));
        assertEquals("2_45o*~", BlueprintModifiers.normalize("2_45o~*"));
        // names that are not card ids are left alone
        for (String other : new String[]{"~OzzelBot 2", "Premiere Booster Pack", ""})
            assertEquals(other, BlueprintModifiers.normalize(other));
        assertNull(BlueprintModifiers.normalize(null));
    }

    @Test
    public void AnyCardCanBeNamedAsLargeAndLoadsTheBareCard() {
        for (String bare : new String[]{"7_297", "7_138", "1_80", "200_20", "2_45o"}) {
            assertNotNull(bare, library.getSwccgoCardBlueprint(bare));
            for (String markers : new String[]{"~", "*~", "~*"}) {
                assertSame(library.getSwccgoCardBlueprint(bare), library.getSwccgoCardBlueprint(bare + markers));
                assertEquals(library.getBaseBlueprintId(bare), library.getBaseBlueprintId(bare + markers));
                assertTrue(library.isLarge(bare + markers));
            }
        }
        assertSame(library.getSwccgoCardBlueprintBack("7_297"), library.getSwccgoCardBlueprintBack("7_297*~"));
        assertFalse(library.isLarge("7_297*"));
        assertNull("a repeated marker names no card", library.getSwccgoCardBlueprint("7_297~~"));
        assertEquals("2_45", TextState.currentIdOf("2_45o*~"));
    }

    @Test
    public void OnlyTheTwoBoxTopperObjectivesAreOfferedAsLargeCards() {
        for (boolean playtesting : new boolean[]{false, true}) {
            var large = new TreeSet<String>();
            for (String id : collections.getDefaultCollection(playtesting).getAll().keySet())
                if (BlueprintModifiers.isLarge(id))
                    large.add(id);
            assertEquals(new TreeSet<>(List.of("7_138~", "7_138*~", "7_297~", "7_297*~")), large);
            for (String id : large)
                assertEquals(60, collections.getDefaultCollection(playtesting).getItemCount(id));
        }
    }

    private static List<String> search(String filter, CardCollection collection) {
        List<String> ids = new ArrayList<>();
        for (var item : new SortAndFilterCards().process(filter, collection.getAll().values(), library, formats, Collections.emptyMap()))
            ids.add(item.getBlueprintId());
        return ids;
    }

    @Test
    public void SearchByNameOrIdReturnsEveryPrintingSideBySide() {
        var owned = new DefaultCardCollection();
        for (String id : new String[]{"1_194", "7_297", "7_296", "7_297*", "7_297~", "7_298", "7_297*~", "7_138~", "17_297"})
            if (library.getSwccgoCardBlueprint(id) != null)
                owned.addItem(id, 1);
        var all = List.of("7_297", "7_297*", "7_297~", "7_297*~");
        assertEquals(all, search("name:Hunt name:Down name:Destroy", owned));
        assertEquals(all, search("name:7_297", owned));
        assertEquals("a marked id finds that printing", List.of("7_297*~"), search("name:7_297~*", owned));
        assertEquals(List.of("7_297*", "7_297*~"), search("name:Hunt product:foil", owned));
        assertEquals(List.of("7_297", "7_297~"), search("name:Hunt product:nonFoil", owned));
        assertTrue(search("side:DARK cardType:OBJECTIVE set:7", owned).containsAll(all));
        assertEquals(List.of("7_297", "7_297~", "7_297*~"),
                search("format:open name:7_297", collections.getDefaultCollection(false)));
    }

    @Test
    public void EachPrintingIsItsOwnCollectionEntryAndIsStoredWithItsCount() throws Exception {
        var owned = new DefaultCardCollection();
        owned.addCurrency(77);
        owned.addItem("7_297", 1);
        owned.addItem("7_297*", 2);
        owned.addItem("7_297~", 3);
        owned.addItem("7_297*~", 4);
        owned.addItem("7_138~", 5);
        owned.addItem("200_20^", 6);
        owned.addItem("200_20^~", 7);

        var read = roundTrip(owned, 3);

        assertEquals(77, read.getCurrency());
        assertEquals(owned.getAll().keySet().size(), read.getAll().size());
        for (var item : owned.getAll().values())
            assertEquals(item.getBlueprintId(), item.getCount(), read.getItemCount(item.getBlueprintId()));
    }

    @Test
    public void ACollectionWithoutLargeCardsIsStoredAsBefore() throws Exception {
        var owned = new DefaultCardCollection();
        owned.addItem("7_297", 1);
        owned.addItem("7_297*", 2);
        var read = roundTrip(owned, 2);
        assertEquals(1, read.getItemCount("7_297"));
        assertEquals(2, read.getItemCount("7_297*"));
        assertEquals(0, read.getItemCount("7_297~"));
    }

    private static CardCollection roundTrip(CardCollection collection, int version) throws Exception {
        var out = new ByteArrayOutputStream();
        new CollectionSerializer().serializeCollection(collection, out);
        assertEquals(version, out.toByteArray()[0]);
        return new CollectionSerializer().deserializeCollection(new ByteArrayInputStream(out.toByteArray()));
    }

    @Test
    public void DecksKeepTheMarkersWhenSavedAndRead() {
        SwccgDeck read = DeckSerialization.buildDeckFromContents("d", "7_297~*,7_297~,1_194,1_194*|7_138~", library);
        assertEquals(List.of("7_297*~", "7_297~", "1_194", "1_194*"), read.getCards());
        assertEquals(List.of("7_138~"), read.getCardsOutsideDeck());
        String saved = DeckSerialization.buildContentsFromDeck(read);
        assertEquals("7_297*~,7_297~,1_194,1_194*|7_138~", saved);
        assertEquals(saved, DeckSerialization.buildContentsFromDeck(DeckSerialization.buildDeckFromContents("d", saved, library)));
    }

    @Test
    public void AllCardsGamesKeepTheOfferedLargeCardsAndReplaceOtherUnownedOnes() {
        for (String id : LargeCardPool.ids())
            assertEquals(id, LegacyCardPool.defaultDeckPrinting(library, id));
        assertEquals("1_80", LegacyCardPool.defaultDeckPrinting(library, "1_80~"));
        assertEquals("7_297", LegacyCardPool.defaultDeckPrinting(library, "7_297*"));
    }

    private static SwccgDeck deck(String... cards) {
        SwccgDeck deck = new SwccgDeck("deck");
        for (String card : cards)
            deck.addCard(card);
        while (deck.getCards().size() < 60)
            deck.addCard("1_194"); // Stormtrooper
        return deck;
    }

    private static String refusal(SwccgFormat format, SwccgDeck deck) {
        try {
            format.validateDeck(deck);
            return null;
        } catch (DeckInvalidException e) {
            return e.getMessage();
        }
    }

    @Test
    public void ALargeCopyIsTheSameCardInADeck() {
        var open = formats.getFormat("open");
        for (String id : new String[]{"7_297", "7_297*", "7_297~", "7_297*~"})
            assertNull(id, refusal(open, deck(id)));
        // a regular and a large copy are two copies of one Objective, refused exactly as two regular copies are
        String two = refusal(open, deck("7_297", "7_297"));
        assertEquals("Deck contains more than one Objective", two);
        assertEquals(two, refusal(open, deck("7_297", "7_297~")));
        assertEquals(two, refusal(open, deck("7_297~", "7_297*~")));
    }

    @Test
    public void EveryFormatRulesOnALargeCopyAsOnTheRegularCard() {
        int refused = 0;
        for (SwccgFormat format : formats.getAllFormats().values()) {
            for (String bare : new String[]{"7_297", "7_138", "1_194", "1_80"}) {
                String regular = cardRefusal(format, bare);
                if (regular != null)
                    refused++;
                assertEquals(format.getName() + " " + bare, regular, cardRefusal(format, bare + "~"));
                assertEquals(format.getName() + " " + bare, regular, cardRefusal(format, bare + "*~"));
            }
        }
        assertTrue("some format refuses one of them", refused > 0);
    }

    private static String cardRefusal(SwccgFormat format, String id) {
        try {
            format.validateCard(id, false);
            return null;
        } catch (DeckInvalidException e) {
            return e.getMessage();
        }
    }
}
