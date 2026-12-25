package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PublicDeckDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Finds decks by year, event, player, card and more: the sample decks and the decks that events have made public
 * ({@link PublicDeckDAO}). They are read into memory at the first question and again when that is ten minutes old, so a
 * search asks the database nothing. A player's own decks come with the question and are searched the same way.
 * <p>
 * Another kind of deck needs one more supplier in {@link #load}.
 */
public class DeckFinder {
    private static final Logger LOG = LogManager.getLogger(DeckFinder.class);
    static final long KEEP_MILLIS = 10 * 60 * 1000;
    /** Of each kind, the latest. */
    static final int MOST = 5000;
    static final int CARDS_NAMED = 12;
    public static final String SAMPLE = "sample", TOURNAMENT = "tournament", LEAGUE = "league", MINE = "mine";

    /**
     * @param id     as a page names it: "t12", "g34d", "sample:name", "mine:name"
     * @param event  what the player reads; {@code null} without one
     * @param format the code of the format it was played in, or {@code null}
     * @param time   0 when unknown
     * @param side   {@code null} when it is neither
     * @param start  the title of its Objective, or {@code null}: what else a deck starts with is not in a deck list
     * @param titles the titles of all of its cards, outside the deck too
     */
    public record Found(String id, String kind, String name, String player, String eventId, String event, String format, long time, Integer wins,
                        Side side, String start, Set<String> titles, SwccgDeck deck) {
        public Integer year() {
            return time <= 0 ? null : Instant.ofEpochMilli(time).atZone(ZoneOffset.UTC).getYear();
        }
    }

    /** Every part is {@code null} for all. words: each must be in the name, player or event. card: all of its words in one title. */
    public record Question(String kind, Integer year, String event, String player, Side side, String start, String format, String card, String words) {
    }

    /** One choice in a list, and how many decks it leaves. */
    public record Choice(String value, String label, int count) {
    }

    public record Answer(List<Found> decks, Map<String, List<Choice>> choices, List<Choice> cards) {
    }

    /** How many of the decks have a card, with the version that most of them have. */
    public record Played(String title, String id, int decks) {
    }

    private final PublicDeckDAO _public;
    private final DeckDAO _decks;
    private final PlayerDAO _players;
    private final SwccgCardBlueprintLibrary _library;
    private final UnaryOperator<String> _formatCode;
    private final LongSupplier _clock;
    private final Map<String, String> _titles = new ConcurrentHashMap<>();
    private List<Found> _all;
    /** The titles of all cards in them. */
    private Set<String> _allTitles = Set.of();
    private long _loaded;

    /** @param formatCode the code of today for a format, by its code of then */
    public DeckFinder(PublicDeckDAO publicDecks, DeckDAO decks, PlayerDAO players, SwccgCardBlueprintLibrary library, UnaryOperator<String> formatCode) {
        this(publicDecks, decks, players, library, formatCode, System::currentTimeMillis);
    }

    public DeckFinder(PublicDeckDAO publicDecks, DeckDAO decks, PlayerDAO players, SwccgCardBlueprintLibrary library, UnaryOperator<String> formatCode, LongSupplier clock) {
        _public = publicDecks;
        _decks = decks;
        _players = players;
        _library = library;
        _formatCode = formatCode;
        _clock = clock;
    }

    /** What everybody may read, the latest first, the sample decks last. */
    public synchronized List<Found> all() {
        long now = _clock.getAsLong();
        if (_all == null || now - _loaded > KEEP_MILLIS) {
            _all = load();
            Set<String> titles = new HashSet<>();
            _all.forEach(deck -> titles.addAll(deck.titles()));
            _allTitles = Set.copyOf(titles);
            _loaded = now;
        }
        return _all;
    }

    private synchronized Set<String> titles() {
        return new HashSet<>(_allTitles);
    }

    private List<Found> load() {
        List<Found> found = new ArrayList<>();
        // The same list played again by the same player in the same league is shown once, at its latest game
        Set<String> seen = new HashSet<>();
        for (PublicDeckDAO.PublicDeck deck : read("tournaments", () -> _public.tournamentDecks(MOST)))
            add(found, deck, TOURNAMENT);
        for (PublicDeckDAO.PublicDeck deck : read("leagues", () -> _public.leagueDecks(MOST)))
            if (seen.add(deck.eventId() + "\n" + deck.player() + "\n" + deck.contents()))
                add(found, deck, LEAGUE);
        found.sort(Comparator.comparingLong(Found::time).reversed());
        Player librarian = _players.getPlayer("Librarian");
        if (librarian != null)
            found.addAll(own(read("sample decks", () -> _decks.getAllDecksForPlayer(librarian)), SAMPLE));
        return List.copyOf(found);
    }

    /** A kind that can't be read is missing until the next time; the others are there. */
    private static <T> List<T> read(String what, Supplier<List<T>> decks) {
        try {
            return decks.get();
        } catch (RuntimeException exp) {
            LOG.error("The decks of the " + what + " can't be found for now", exp);
            return List.of();
        }
    }

    private void add(List<Found> found, PublicDeckDAO.PublicDeck deck, String kind) {
        SwccgDeck cards = DeckSerialization.buildDeckFromContents(deck.name(), deck.contents(), _library);
        if (!cards.getCards().isEmpty())
            found.add(found(deck.id(), kind, deck.player(), deck.eventId(), deck.event(), deck.format() == null ? null : _formatCode.apply(deck.format()), deck.time(), deck.wins(), cards));
    }

    /** Saved decks of one player, by name. */
    public List<Found> own(Collection<SwccgDeck> decks, String kind) {
        List<Found> found = new ArrayList<>();
        for (SwccgDeck deck : decks)
            if (deck != null)
                found.add(found(kind + ":" + deck.getDeckName(), kind, null, null, null, null, 0, null, deck));
        found.sort(Comparator.comparing(Found::name, String.CASE_INSENSITIVE_ORDER));
        return found;
    }

    private Found found(String id, String kind, String player, String eventId, String event, String format, long time, Integer wins, SwccgDeck deck) {
        Set<String> titles = new HashSet<>();
        String start = null;
        for (String card : new HashSet<>(deck.getCards())) {
            String title = title(card);
            if (title == null)
                continue;
            titles.add(title);
            if (_library.getSwccgoCardBlueprint(card).getCardCategory() == CardCategory.OBJECTIVE && (start == null || title.compareTo(start) < 0))
                start = title;
        }
        for (String card : new HashSet<>(deck.getCardsOutsideDeck()))
            if (title(card) != null)
                titles.add(title(card));
        return new Found(id, kind, deck.getDeckName(), player, eventId, event, format, time, wins, deck.getSide(_library), start, titles, deck);
    }

    /** The title without "(V)" and the like: every version of a card has it. */
    private String title(String id) {
        String title = _titles.computeIfAbsent(id, key -> {
            SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(key);
            return card == null || card.getTitle() == null ? "" : card.getTitle();
        });
        return title.isEmpty() ? null : title;
    }

    public Found byId(String id) {
        return all().stream().filter(deck -> deck.id().equals(id)).findFirst().orElse(null);
    }

    private static List<String> words(String text) {
        return text == null || text.isBlank() ? List.of() : List.of(text.strip().toLowerCase(Locale.ROOT).split("\\s+"));
    }

    private static boolean has(String text, List<String> words) {
        String lower = text.toLowerCase(Locale.ROOT);
        return words.stream().allMatch(lower::contains);
    }

    /**
     * @param own      the asking player's decks (own()), or none
     * @param playable whether a deck without a format of its own can be played in the format of the question
     * @return the decks, and for year, event, player, side, start and kind what each choice would leave, given the others
     */
    public Answer find(Question question, List<Found> own, Predicate<Found> playable) {
        List<Found> decks = new ArrayList<>(own);
        decks.addAll(all());

        // The cards first: a title is looked at once, however many decks have it
        List<String> cardWords = words(question.card()), words = words(question.words());
        Set<String> cards = null;
        if (!cardWords.isEmpty()) {
            Set<String> titles = titles();
            own.forEach(deck -> titles.addAll(deck.titles()));
            // A whole title means that card, not also "Luke Skywalker's Lightsaber"
            Set<String> exact = new HashSet<>(titles);
            exact.removeIf(title -> !title.equalsIgnoreCase(question.card().strip()));
            titles.removeIf(title -> !has(title, cardWords));
            cards = exact.isEmpty() ? titles : exact;
        }
        Set<String> wanted = cards;

        Map<String, Predicate<Found>> filters = new LinkedHashMap<>();
        filters.put("year", deck -> question.year() == null || question.year().equals(deck.year()));
        filters.put("event", deck -> question.event() == null || question.event().equals(deck.eventId()));
        filters.put("player", deck -> question.player() == null || question.player().equals(deck.player()));
        filters.put("side", deck -> question.side() == null || question.side() == deck.side());
        filters.put("start", deck -> question.start() == null || question.start().equals(deck.start()));
        filters.put("kind", deck -> question.kind() == null || question.kind().equals(deck.kind()));
        Map<Found, Boolean> known = new HashMap<>();
        Predicate<Found> rest = deck -> (wanted == null || !Collections.disjoint(deck.titles(), wanted))
                && (words.isEmpty() || has(String.join(" ", deck.name(), text(deck.player()), text(deck.event())), words))
                && (question.format() == null || known.computeIfAbsent(deck, one -> one.format() != null ? one.format().equals(question.format()) : playable.test(one)));
        decks.removeIf(rest.negate());

        Map<String, Function<Found, String>> values = new LinkedHashMap<>();
        values.put("year", deck -> deck.year() == null ? null : String.valueOf(deck.year()));
        values.put("event", Found::eventId);
        values.put("player", Found::player);
        values.put("side", deck -> deck.side() == null ? null : deck.side().name());
        values.put("start", Found::start);
        values.put("kind", Found::kind);
        Map<String, List<Choice>> choices = new LinkedHashMap<>();
        values.forEach((name, value) -> choices.put(name, count(decks.stream()
                .filter(deck -> filters.entrySet().stream().allMatch(filter -> filter.getKey().equals(name) || filter.getValue().test(deck))).toList(), name, value)));
        filters.values().forEach(filter -> decks.removeIf(filter.negate()));

        Map<String, Integer> named = new HashMap<>();
        if (wanted != null)
            decks.forEach(deck -> deck.titles().stream().filter(wanted::contains).forEach(title -> named.merge(title, 1, Integer::sum)));
        List<Choice> best = named.entrySet().stream().map(entry -> new Choice(entry.getKey(), entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt(Choice::count).reversed().thenComparing(Choice::label)).limit(CARDS_NAMED).toList();
        return new Answer(decks, choices, best);
    }

    private static String text(String text) {
        return text == null ? "" : text;
    }

    /** Years and events the latest first, everything else by its name. */
    private static List<Choice> count(List<Found> decks, String name, Function<Found, String> value) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, Found> first = new HashMap<>();
        for (Found deck : decks) {
            String one = value.apply(deck);
            if (one != null) {
                counts.merge(one, 1, Integer::sum);
                first.putIfAbsent(one, deck);
            }
        }
        List<Choice> choices = new ArrayList<>();
        counts.forEach((one, count) -> choices.add(new Choice(one, name.equals("event") ? first.get(one).event() : one, count)));
        if (name.equals("year"))
            choices.sort(Comparator.comparing(Choice::value).reversed());
        else if (!name.equals("event"))
            choices.sort(Comparator.comparing(Choice::label, String.CASE_INSENSITIVE_ORDER));
        return choices;
    }

    /** The public decks with this Objective. */
    public List<Found> startingWith(String start) {
        return all().stream().filter(deck -> start.equals(deck.start())).toList();
    }

    /** What these decks have in them, the most played first. */
    public List<Played> played(List<Found> decks, int most) {
        Map<String, Integer> counts = new HashMap<>();
        Map<String, Map<String, Integer>> versions = new HashMap<>();
        for (Found deck : decks)
            for (String card : new HashSet<>(deck.deck().getCards())) {
                String title = title(card);
                if (title == null)
                    continue;
                versions.computeIfAbsent(title, key -> new HashMap<>()).merge(_library.getBaseBlueprintId(card), 1, Integer::sum);
            }
        for (Found deck : decks) {
            Set<String> titles = new HashSet<>();
            deck.deck().getCards().forEach(card -> titles.add(text(title(card))));
            titles.forEach(title -> counts.merge(title, 1, Integer::sum));
        }
        counts.remove("");
        return counts.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey())).limit(most)
                .map(entry -> new Played(entry.getKey(), versions.get(entry.getKey()).entrySet().stream()
                        .max(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey())).orElseThrow().getKey(), entry.getValue())).toList();
    }
}
