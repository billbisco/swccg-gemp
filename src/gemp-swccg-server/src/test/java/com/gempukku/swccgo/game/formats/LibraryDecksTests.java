package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

/**
 * The Deck Library's decks in src/db-scripts: a player without a deck is offered one of them, so every format of the hall
 * needs one that is legal for each side.
 */
public class LibraryDecksTests {
    private static final SwccgoFormatLibrary FORMATS = VirtualTableScenario._formatLibrary;
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final Pattern DECK = Pattern.compile("'((?:[^'\\\\]|\\\\.|'')*)', *'([0-9_a-z,]+)\\|([0-9_a-z,]*)'");

    private static Path script(String name) {
        for (Path folder = Path.of("").toAbsolutePath(); folder != null; folder = folder.getParent())
            for (String place : List.of("db-scripts", "src/db-scripts"))
                if (Files.isRegularFile(folder.resolve(place).resolve(name)))
                    return folder.resolve(place).resolve(name);
        throw new AssertionError("No " + name + " in src/db-scripts");
    }

    private static Map<String, SwccgDeck> decks(String... scripts) throws IOException {
        Map<String, SwccgDeck> decks = new LinkedHashMap<>();
        for (String script : scripts) {
            Matcher found = DECK.matcher(Files.readString(script(script)));
            while (found.find()) {
                SwccgDeck deck = new SwccgDeck(found.group(1));
                for (String card : found.group(2).split(","))
                    deck.addCard(card);
                for (String card : found.group(3).split(","))
                    if (!card.isEmpty())
                        deck.addCardOutsideDeck(card);
                assertNull("two library decks are called " + deck.getDeckName(), decks.put(deck.getDeckName(), deck));
            }
        }
        return decks;
    }

    private static boolean isLegal(SwccgFormat format, SwccgDeck deck) {
        try {
            format.validateDeck(deck);
            return true;
        } catch (DeckInvalidException e) {
            return false;
        }
    }

    @Test
    public void EveryFormatOfTheHallHasALegalLibraryDeckForEachSide() throws Exception {
        var decks = decks("sample_decks.sql", "utinni_sample_decks.sql");
        List<String> missing = new ArrayList<>();
        for (SwccgFormat format : FORMATS.getHallFormats().values())
            for (Side side : List.of(Side.LIGHT, Side.DARK))
                if (decks.values().stream().noneMatch(deck -> deck.getSide(LIBRARY) == side && isLegal(format, deck)))
                    missing.add(format.getName() + ": " + side);
        assertEquals(List.of(), missing);
    }

    @Test
    public void EveryUtinniAndScavengerDeckIsLegalInItsFormat() throws Exception {
        int checked = 0;
        for (SwccgDeck deck : decks("sample_decks.sql", "utinni_sample_decks.sql").values()) {
            String code = deck.getDeckName().startsWith("Utinni") ? "utinni" : deck.getDeckName().startsWith("Scavenger") ? "scavenger_premiere_ds2" : null;
            if (code == null)
                continue;
            FORMATS.getFormat(code).validateDeck(deck);
            checked++;
        }
        assertEquals(10, checked);
    }

    /** A database that is updated gets the decks that a new one has. */
    @Test
    public void TheUpdateScriptBringsTheSameDecks() throws Exception {
        var fresh = decks("sample_decks.sql", "utinni_sample_decks.sql");
        String update = Files.readString(script("update_add_starter_decks.sql"));
        for (SwccgDeck deck : fresh.values()) {
            if (!deck.getDeckName().startsWith("Utinni") && !deck.getDeckName().startsWith("Scavenger"))
                continue;
            String contents = "'" + String.join(",", deck.getCards()) + "|" + String.join(",", deck.getCardsOutsideDeck()) + "'";
            assertTrue(deck.getDeckName(), update.lines().anyMatch(line -> line.contains("'" + deck.getDeckName() + "'") && line.contains(contents)));
        }
    }
}
