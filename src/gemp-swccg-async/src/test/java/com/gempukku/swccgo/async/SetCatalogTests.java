package com.gempukku.swccgo.async;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.game.CardItem;
import com.gempukku.swccgo.game.SetCatalog;
import com.gempukku.swccgo.game.SortAndFilterCards;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** The Set filter's list against the card pool: no set with cards is left out, and every number is what a search finds. */
public class SetCatalogTests {
    private static SwccgCardBlueprintLibrary library;
    private static SwccgoFormatLibrary formats;
    private static Collection<? extends CardItem> pool;
    private static SetCatalog catalog;
    private static final List<SetCatalog.Choice> choices = SetCatalog.choices();

    @BeforeAll
    public static void setUpClass() throws Exception {
        library = new SwccgCardBlueprintLibrary();
        formats = new SwccgoFormatLibrary(library);
        pool = new CollectionsManager(null, null, null, library).getDefaultCollection(true).getAll().values();
        catalog = new SetCatalog(library, formats, pool);
    }

    private static List<String> search(String filter) {
        List<String> result = new ArrayList<>();
        for (CardItem item : new SortAndFilterCards().process(filter, pool, library, formats, Collections.emptyMap()))
            result.add(item.getBlueprintId());
        return result;
    }

    private static int at(String value) {
        for (int i = 0; i < choices.size(); i++)
            if (choices.get(i).value.equals(value))
                return i;
        return fail(value);
    }

    @Test
    public void EveryCardIsInAListedSet() {
        Map<String, String> missing = new TreeMap<>();
        for (String id : search("format:anything_goes")) {
            boolean found = false;
            for (SetCatalog.Choice choice : choices)
                found |= !choice.value.contains(",") && (id.startsWith(choice.value + "_") || (choice.value.equals("601") && id.startsWith("601_")));
            if (!found)
                missing.put(id.replaceAll("_.*", ""), id);
        }
        // 701 and 702: Withdrawn; 22xx: Legacy before errata; 51 to 60: texts of white-border printings
        missing.keySet().removeIf(set -> set.matches("70[12]|22\\d\\d"));
        for (Map.Entry<String, String> set : new TreeMap<>(missing).entrySet())
            for (SetCatalog.Choice choice : choices)
                if (search("format:anything_goes set:" + choice.value).contains(set.getValue()))
                    missing.remove(set.getKey());
        assertEquals(Collections.emptyMap(), missing);
    }

    @Test
    public void EveryListedSetHasCards() {
        int[] counts = catalog.counts("anything_goes");
        int sets = 0;
        for (int i = 0; i < choices.size(); i++) {
            if (!choices.get(i).value.equals("501"))
                assertTrue(counts[i] > 0, choices.get(i).name);
            if (!choices.get(i).wholeEra && choices.get(i).era != SetCatalog.Era.VERSIONS)
                sets++;
        }
        assertEquals(27 + 18 + 18 + 29, sets);
    }

    @Test
    public void EveryNumberIsWhatASearchFinds() {
        for (String format : List.of("anything_goes", "all", "open", "legacy", "premiere_ovs17")) {
            int[] counts = catalog.counts(format);
            assertEquals(search("format:" + format).size(), counts[choices.size()], format);
            for (int i = 0; i < choices.size(); i++)
                assertEquals(search("format:" + format + " set:" + choices.get(i).value).size(), counts[i], format + " " + choices.get(i).name);
        }
    }

    @Test
    public void PremiereOriginalVirtualSet17() {
        int[] counts = catalog.counts("premiere_ovs17");
        assertEquals(21, counts[at("1117")]);
        assertEquals("Original Virtual Set 17: The Force Unleashed", choices.get(at("1117")).name);
        assertEquals("Set 17: The Force Unleashed", choices.get(at("1117")).label);
        assertEquals(0, counts[at("217")]);
        assertEquals("Modern Virtual Set 17", choices.get(at("217")).name);
        assertEquals("Defensive Shields", choices.get(at("1100")).label);
        assertEquals("Block 6.2: Domain Of Evil", choices.get(at("1262")).label);
        assertEquals("Legacy Virtual Shields", choices.get(at("1200")).name);
    }

    @Test
    public void EachLegacyReleaseFindsItsOwnCards() {
        for (SetCatalog.Choice choice : choices)
            if (choice.era == SetCatalog.Era.LEGACY && !choice.wholeEra)
                for (String id : search("format:legacy set:" + choice.value))
                    assertTrue(id.startsWith(choice.value + "_") || library.hasAlternateInSet(library.stripBlueprintModifiers(id), Integer.parseInt(choice.value)), id);
    }

    @Test
    public void TheCountsAreMadeOnce() {
        long start = System.nanoTime();
        catalog.counts("open_no_virtual");
        long first = System.nanoTime();
        assertSame(catalog.counts("open_no_virtual"), catalog.counts("open_no_virtual"));
        System.out.println("counts of a format: " + (first - start) / 1000000 + " ms");
    }
}
