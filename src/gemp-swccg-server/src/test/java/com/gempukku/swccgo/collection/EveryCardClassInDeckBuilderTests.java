package com.gempukku.swccgo.collection;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.game.SortAndFilterCards;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Every card class can be found in the deck builder with the format Anything Goes. A card that fails here is coded but
 * no player can put it in a deck: extend the list its set is counted from (CardCounts, LegacyCardPool.SHEETS,
 * ReplacedCardPool or textStates.txt).
 */
public class EveryCardClassInDeckBuilderTests {
    private static final Pattern FRONT_CLASS = Pattern.compile("^Card(\\d+)_0*(\\d+)([a-z]+\\d?)?\\.java$");
    private static final Pattern ALT_PRINTING = Pattern.compile("^(2\\d\\d_\\d+)ai$");

    private static SwccgCardBlueprintLibrary library;
    private static Set<String> offered;
    private static Set<String> classIds;

    @BeforeClass
    public static void loadDeckBuilder() throws IOException {
        library = new SwccgCardBlueprintLibrary();
        var collections = new CollectionsManager(null, null, null, library);
        var formats = new SwccgoFormatLibrary(library);
        offered = new SortAndFilterCards().process("format:anything_goes",
                        collections.getDefaultCollection(false).getAll().values(), library, formats, Collections.emptyMap())
                .stream().map(item -> item.getBlueprintId()).collect(Collectors.toSet());

        classIds = new TreeSet<>();
        Path cards = Paths.get("..", "gemp-swccg-cards", "src", "main", "java", "com", "gempukku", "swccgo", "cards");
        try (Stream<Path> files = Files.walk(cards)) {
            files.forEach(p -> {
                Matcher m = FRONT_CLASS.matcher(p.getFileName().toString());
                if (m.matches())
                    classIds.add(m.group(1) + "_" + m.group(2) + (m.group(3) != null ? m.group(3) : ""));
            });
        }
        assertTrue(classIds.size() > 7000);
    }

    /** The card an id plays as; an alias can point at another alias (2240_2058, 1240_58, 601_87). */
    private static String baseOf(String id) {
        String base = library.getBaseBlueprintId(id);
        return base.equals(id) ? id : baseOf(base);
    }

    /** Game aids (Hyperoute Navigation Chart) are no deck cards in any format. */
    private static boolean mayBeInADeck(SwccgCardBlueprint blueprint) {
        return !blueprint.excludeFromDeckBuilder() && blueprint.getCardCategory() != CardCategory.GAME_AID;
    }

    @Test
    public void EveryCardClassIsOffered() {
        Set<String> missing = new TreeSet<>();
        for (String id : classIds) {
            // An aliased id plays as its base card, which is the one that has to be offered
            String base = baseOf(id);
            // The class of a Virtual Modern ALT printing (203_24ai is deck id 203_24^) is the wording of its picture: it
            // plays as the regular card, and the ALT picture comes from the alternate-image packs
            // (docs/legacy-versions.md "AI printings")
            Matcher alt = ALT_PRINTING.matcher(base);
            if (alt.matches())
                base = baseOf(alt.group(1));
            SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(base);
            if (blueprint == null)
                missing.add(id + " (does not load)");
            else if (mayBeInADeck(blueprint) && !offered.contains(base))
                missing.add(id);
        }
        assertEquals(Collections.emptySet(), missing);
    }

    @Test
    public void EveryAliasPlaysAsACardThatIsOffered() throws IOException {
        Set<String> missing = new TreeSet<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                SwccgCardBlueprintLibrary.class.getResourceAsStream("/blueprintMapping.txt"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("#") || line.contains("_BACK") || !line.contains(","))
                    continue;
                String base = baseOf(line.split(",")[0].trim());
                SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(base);
                if (blueprint == null || (mayBeInADeck(blueprint) && !offered.contains(base)))
                    missing.add(line);
            }
        }
        assertEquals(Collections.emptySet(), missing);
    }

    @Test
    public void EveryListedTextStateIsOffered() {
        Set<String> missing = new TreeSet<>(TextStateCardPool.listedIds());
        missing.removeAll(offered);
        assertEquals(Collections.emptySet(), missing);
    }

    @Test
    public void ShieldsAndEffectsPrintedAfterTheirSheetAreOffered() {
        for (String id : new String[]{"1210_175", "1230_119", "1230_120", "1261_115", "1261_117", "1261_119"})
            assertTrue(id, offered.contains(id));
    }
}
