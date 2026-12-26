package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.DbAccess;
import com.gempukku.swccgo.decks.DeckCatalogDAO.Row;
import com.gempukku.swccgo.decks.DeckCatalogDAO.State;
import com.gempukku.swccgo.decks.DeckFinder.Found;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Brings the decks of the wiki in the catalogue in step with a file (docs/deck-catalogue.md). Only what is new, changed or gone is written.
 * The whole file is read and checked before anything is written, so a file that is cut off or that lacks many decks changes nothing.
 */
public final class DeckCatalogImport {
    /** A file that takes away more than this part of the decks is not believed; a few can always go. */
    static final double MOST_LOST = 0.03;
    static final int FEW = 20;

    /** @param lost       decks that are gone, and decks that could be opened and can't be with this file
     *  @param newerTexts decks with a card that the file has with an older text than the one of the deck's day */
    public record Result(int read, int added, int changed, int removed, int lost, int withoutCards, int unreadable, int newerTexts) {
    }

    static final class RefusedException extends RuntimeException {
        RefusedException(String message) {
            super(message);
        }
    }

    private final DeckCatalogDAO _dao;
    private final SwccgCardBlueprintLibrary _library;
    private final WikiDecks _wiki;
    private final List<String> _titles = new ArrayList<>();
    private final TextInForce _texts;
    private final Predicate<String> _dailyFormat;
    /** Whether the table has a place for the kind of event. Without it the decks are the same as before, and the import after the script fills it. */
    private boolean _eventTypes;

    /** @param dailyFormat whether a format, by its code, is played with the texts of the day: {@link TextInForce#dailyFormats} */
    DeckCatalogImport(DeckCatalogDAO dao, SwccgCardBlueprintLibrary library, Supplier<? extends Collection<String>> cards, UnaryOperator<String> formatCode, Predicate<String> dailyFormat) {
        _dao = dao;
        _library = library;
        _texts = new TextInForce(library::getSwccgoCardBlueprint);
        _dailyFormat = dailyFormat;
        Map<String, Integer> numbers = new HashMap<>();
        _wiki = new WikiDecks(null, library, cards, title -> numbers.computeIfAbsent(title, key -> {
            _titles.add(key);
            return _titles.size() - 1;
        }), formatCode);
    }

    private boolean isCard(String id) {
        return _library.getSwccgoCardBlueprint(id) != null;
    }

    /**
     * @param write     false: only says what would be done
     * @param manyLost  true: also when many decks are lost with this file
     */
    Result run(Path file, boolean write, boolean manyLost) throws IOException {
        _eventTypes = _dao.hasEventTypes();
        Map<String, Row> rows = new LinkedHashMap<>();
        Map<String, State> before = _dao.states(DeckFinder.WIKI);
        int[] counts = new int[5]; // read, without cards, unreadable, no longer to be opened, with newer texts
        Set<String> gone = new HashSet<>(before.keySet());
        Set<String> seen = new HashSet<>();
        _wiki.read(file, (deck, more) -> {
            String key = deck.id().substring(DeckFinder.WIKI.length() + 1);
            if (!seen.add(key))
                throw new RefusedException("Two decks have the page number " + key);
            counts[0]++;
            WikiDeckFile cards = null;
            if (more.deckFile() != null)
                try {
                    cards = WikiDeckFile.read(more.deckFile().getBytes(StandardCharsets.UTF_8), this::isCard);
                } catch (WikiDeckFile.UnreadableDeckException exp) {
                    counts[2]++;
                }
            // One place for the finder, the button on the wiki page and "Play this deck": they all open the deck from here
            if (cards != null && deck.date() != null && _dailyFormat.test(deck.format())) {
                _texts.read(cards, deck.date());
                if (!cards.newerTexts.isEmpty())
                    counts[4]++;
            }
            Row row = row(key, deck, more, cards);
            State old = before.get(key);
            gone.remove(key);
            if (row.cards().isEmpty()) {
                counts[1]++;
                if (old != null && old.cards())
                    counts[3]++;
            }
            if (old == null || !old.revision().equals(row.revision()))
                rows.put(key, row);
        });
        if (counts[0] == 0)
            throw new RefusedException("There is no deck in the file");
        int added = (int) rows.keySet().stream().filter(key -> !before.containsKey(key)).count(), lost = gone.size() + counts[3];
        if (!manyLost && lost > Math.max(FEW, before.size() * MOST_LOST))
            throw new RefusedException("With this file " + gone.size() + " of " + before.size() + " decks would go and " + counts[3] + " more could not be opened any more. Nothing was written."
                    + " If that is right, run it again with --many-lost");
        if (write)
            _dao.apply(DeckFinder.WIKI, rows.values(), gone);
        return new Result(counts[0], added, rows.size() - added, gone.size(), lost, counts[1], counts[2], counts[4]);
    }

    private Row row(String key, Found deck, WikiDecks.More more, WikiDeckFile file) {
        String cards = file == null ? "" : CatalogDeck.cards(file.cards, file.cardsOutsideDeck);
        Set<String> titles = new HashSet<>();
        if (cards.isEmpty())
            for (char title : deck.titles())
                titles.add(_titles.get(title));
        else {
            // The exact cards, and by their names those that are not in the file
            for (List<String> part : List.of(file.cards, file.cardsOutsideDeck))
                for (String id : new HashSet<>(part)) {
                    SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(id);
                    if (card.getTitle() != null)
                        titles.add(SameTitles.name(_library.getBaseBlueprintId(id), card.getTitle()));
                }
            for (Map<String, Integer> part : List.of(file.missing, file.notIdentified, file.otherSide))
                for (String title : part.keySet())
                    titles.add(_wiki.card(title, null, part == file.otherSide ? null : deck.side()).title());
        }
        String upload = more.uploaded() == null || !WikiDeckFile.isValidName(more.uploaded()) ? null : DeckCatalog.alias(more.uploaded());
        return new Row(DeckFinder.WIKI, key, upload, deck.name(), deck.source().page(), deck.player(), deck.eventId(), deck.event(), deck.stage(), deck.format(), deck.formatName(), deck.time(), deck.date(),
                deck.year(), CatalogDeck.letter(deck.side()), deck.finish(), null, deck.start(), more.strategy(), deck.size(), deck.whole(), cards,
                cards.isEmpty() ? CatalogDeck.notes(deck.source().lines()) : CatalogDeck.notes(file), List.copyOf(titles),
                _eventTypes ? deck.eventType() : null);
    }

    public static void main(String[] args) {
        List<String> asked = new ArrayList<>(List.of(args));
        boolean dry = asked.remove("--dry-run"), many = asked.remove("--many-lost");
        if (asked.size() != 1 || asked.get(0).startsWith("--")) {
            System.err.println("DeckCatalogImport [--dry-run] [--many-lost] deck-catalogue.jsonl.gz");
            System.exit(2);
        }
        try {
            DeckCatalogDAO dao = new DbDeckCatalogDAO(new DbAccess());
            if (!dao.isAvailable())
                throw new RefusedException("The tables are not there. Run db-scripts/update_add_deck_catalog.sql first");
            SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
            CollectionsManager collections = new CollectionsManager(null, null, null, library);
            SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
            Result result = new DeckCatalogImport(dao, library, () -> collections.getDefaultCollection(false).getAll().keySet(), DeckFinder.formatCodes(formats), TextInForce.dailyFormats(formats))
                    .run(Path.of(asked.get(0)), !dry, many);
            if (!dao.hasEventTypes())
                System.out.println("The table has no column event_type, so the decks can't be found by kind of event. Run db-scripts/update_deck_catalog_event_type.sql and import again");
            System.out.println((dry ? "Nothing written. " : "") + result);
            System.exit(0);
        } catch (RefusedException exp) {
            System.err.println("Refused: " + exp.getMessage());
            System.exit(3);
        } catch (IOException | RuntimeException exp) {
            exp.printStackTrace();
            System.exit(1);
        }
    }
}
