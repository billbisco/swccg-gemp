package com.gempukku.swccgo.collection;

import com.gempukku.swccgo.game.SortAndFilterCards;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Withdrawn Virtual cards (sets 701 and 702) are in the deck builder, for Anything Goes. */
public class ReplacedCardPoolTests {
    @Test
    public void EveryReplacedOrBlankedCardClassIsListed() throws IOException {
        Path cards = Paths.get("..", "gemp-swccg-cards", "src", "main", "java", "com", "gempukku", "swccgo", "cards");
        Pattern className = Pattern.compile("^Card(70[12])_(\\d+)\\.java$");
        Set<String> classIds = new TreeSet<>();
        for (String set : new String[]{"set701", "set702"}) {
            try (Stream<Path> files = Files.walk(cards.resolve(set))) {
                files.forEach(p -> {
                    Matcher m = className.matcher(p.getFileName().toString());
                    if (m.matches())
                        classIds.add(m.group(1) + "_" + Integer.parseInt(m.group(2)));
                });
            }
        }
        assertEquals(classIds, new TreeSet<>(ReplacedCardPool.ids()));
    }

    @Test
    public void ReplacedAndBlankedCardsAreInTheDeckBuilderForAnythingGoesOnly() {
        var library = new SwccgCardBlueprintLibrary();
        var collections = new CollectionsManager(null, null, null, library);
        var formats = new SwccgoFormatLibrary(library);
        var all = collections.getDefaultCollection(false).getAll().values();
        var anythingGoes = new SortAndFilterCards().process("format:anything_goes set:701,702", all, library, formats, Collections.emptyMap());
        var open = new SortAndFilterCards().process("format:open", all, library, formats, Collections.emptyMap());
        for (String id : ReplacedCardPool.ids()) {
            assertEquals(id, 60, collections.getDefaultCollection(false).getItemCount(id));
            assertEquals(id, 60, collections.getDefaultCollection(true).getItemCount(id));
            assertTrue(id, anythingGoes.stream().anyMatch(item -> item.getBlueprintId().equals(id)));
            assertFalse(id, open.stream().anyMatch(item -> item.getBlueprintId().equals(id)));
            var blueprint = library.getSwccgoCardBlueprint(id);
            assertTrue(id, formats.getFormat("anything_goes").getAllCardBlueprintsValidInFormat().contains(blueprint));
            assertFalse(id, formats.getFormat("open").getAllCardBlueprintsValidInFormat().contains(blueprint));
        }
    }
}
