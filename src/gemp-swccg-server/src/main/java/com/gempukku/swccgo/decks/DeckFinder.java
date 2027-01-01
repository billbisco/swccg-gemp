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
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Path;
import java.text.Normalizer;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Finds decks by year, event, player, card and more: the sample decks, the decks that events have made public
 * ({@link PublicDeckDAO}), and the decklists of the wiki ({@link WikiDecks}). They are read into memory once and, when that is
 * ten minutes old, again beside the searches, so a search asks the database nothing and only the first one can have to wait. A
 * player's own decks come with the question and are searched the same way.
 * <p>
 * Where the server has the deck catalogue ({@link DeckCatalogDAO}) and the decks of the wiki are in it, all of these decks are found by what the
 * catalogue says of them. Memory then holds what a search looks at, and no cards: a deck is opened from its row.
 * <p>
 * Another kind of deck needs one more line in load().
 */
public class DeckFinder {
    private static final Logger LOG = LogManager.getLogger(DeckFinder.class);
    static final long KEEP_MILLIS = 10 * 60 * 1000;
    /** Of each kind, the latest. */
    static final int MOST = 5000;
    static final int CARDS_NAMED = 12;
    /** The kinds of events, as the wiki's index names them (event_type), in the order of the list. "strategy": published without an event. */
    static final List<String> EVENT_TYPES = List.of("world", "continental", "national", "regional", "state", "major", "online", "local", "retro", "other", "strategy");
    public static final String SAMPLE = "sample", TOURNAMENT = "tournament", LEAGUE = "league", MINE = "mine", WIKI = "wiki";

    /** What a found deck is made of. Only looked at when somebody opens the deck, or for what decks with one start played. */
    public interface Source {
        /** For a deck of the wiki: its titles, perhaps in another version. Good for counting; the deck itself is in file(). */
        SwccgDeck deck();

        /** The page of the wiki that has it, or {@code null}. */
        default String page() {
            return null;
        }

        /** The deck file of the wiki to open it from, or {@code null}. */
        default String file() {
            return null;
        }

        /** Whether GEMP has the cards here. Those of the wiki are not, unless they are in the catalogue. */
        default boolean ready() {
            return page() == null;
        }

        /** The deck's name for its address, for a deck of the catalogue; else {@code null}. */
        default String link() {
            return null;
        }

        /** The cards of a deck of the catalogue with what is to be said about them, or {@code null}. */
        default WikiDeckFile opened() {
            return null;
        }

        /** The cards as the wiki lists them; for no other deck. */
        default List<Line> lines() {
            return List.of();
        }
    }

    /** @param page the wiki page of the card; {@code null} when it is not known which card it is */
    public record Line(String title, String page, int count, boolean outside) {
    }

    /**
     * @param id         as a page names it: "t12", "g34d", "sample:name", "mine:name", "wiki:12345"; from the catalogue "c123"
     * @param event      what the player reads; {@code null} without one
     * @param stage      the day or the place within the event, or {@code null}
     * @param format     the code of the format it was played in, its name when GEMP has no such format, or {@code null}
     * @param formatName the wiki's name of it; {@code null} when the code says enough
     * @param time       0 when unknown
     * @param date       "2001", "2001-07" or "2001-07-14" when it is only known so far; {@code null} when time is exact
     * @param wins       won matches of a tournament on this server
     * @param finish     the place as the wiki has it
     * @param side       {@code null} when it is neither
     * @param start      the title of its Objective, or {@code null}; for a deck of the wiki also its starting location
     * @param titles     the numbers of the titles of all of its cards, outside the deck too, sorted
     * @param size       the cards in the deck
     * @param whole      false when only some of its cards are known
     * @param eventType  one of EVENT_TYPES; {@code null} when it is not known
     */
    public record Found(String id, String kind, String name, String player, String eventId, String event, String stage, String format, String formatName, long time, String date,
                        Integer year, Integer wins, String finish, Side side, String start, char[] titles, int size, boolean whole, Source source, String eventType) {
        public SwccgDeck deck() {
            return source.deck();
        }

        /**
         * What the deck is called in its address: by where it is from ("wiki:12345", "t12", "g34d", "sample:name"), with and without the catalogue. byId()
         * finds it by this name also after the catalogue was filled anew, when "c123" can be another deck. {@code null} for a player's own.
         */
        public String link() {
            return kind.equals(MINE) ? null : source.link() != null ? source.link() : kind.equals(SAMPLE) ? "sample:" + name : id;
        }
    }

    /** Every part is {@code null} for all. words: each must be in the name, player, event or wiki page. card: a title as it is written, words that
     *  are all in one title, or the name of a version: "Prophetess (V)". eventType: one of EVENT_TYPES. */
    public record Question(String kind, Integer year, String event, String player, Side side, String start, String format, String card, String words, String eventType) {
        public Question(String kind, Integer year, String event, String player, Side side, String start, String format, String card, String words) {
            this(kind, year, event, player, side, start, format, card, words, null);
        }
    }

    /** One choice in a list, and how many decks it leaves. */
    public record Choice(String value, String label, int count) {
    }

    public record Answer(List<Found> decks, Map<String, List<Choice>> choices, List<Choice> cards) {
    }

    /** How many of the decks have a card, with the version that most of them have. */
    public record Played(String title, String id, int decks) {
    }

    /** So many copies of a card that one deck has beyond those of the other. */
    public record Extra(String title, int count) {
    }

    /**
     * @param shared how many cards of the deck are in both, copy by copy; what is outside the deck does not count
     * @param more   what it has that the other one lacks, by title
     */
    public record Similar(Found deck, int shared, List<Extra> more) {
    }

    private final PublicDeckDAO _public;
    private final DeckDAO _decks;
    private final PlayerDAO _players;
    private final SwccgCardBlueprintLibrary _library;
    private final UnaryOperator<String> _formatCode;
    private final LongSupplier _clock;
    private final Executor _beside;
    private final WikiDecks _wiki;
    private final Map<String, String> _titles = new ConcurrentHashMap<>();
    /** Every title of a card has a number, for as long as the server runs. */
    private final Map<String, Integer> _numbers = new HashMap<>();
    private final List<String> _named = new ArrayList<>();
    /** The same titles by their spelling(). */
    private final List<String> _spelled = new ArrayList<>();
    private final DeckCatalog _catalog;
    /** Whether _all is from the catalogue. */
    private volatile boolean _catalogued;
    private volatile List<Found> _all;
    /** Whether it is known of the wiki's decks what kind of event they are from. Until then the list of kinds would only have GEMP's own events. */
    private volatile boolean _typed;
    /** Games whose list was played again later, with the game that it is found by: "g5d", "g7d". A link that was sent before still leads to it. */
    private volatile Map<String, String> _playedAgain = Map.of();
    private volatile long _loaded;
    private final AtomicBoolean _loading = new AtomicBoolean();

    /**
     * @param wikiFile   the decklists of the wiki, or {@code null}; it need not be there
     * @param cards      the ids of all cards of GEMP; only asked for when there are decks of the wiki
     * @param formatCode the code of today for a format, by its code of then or by the wiki's name for it
     * @param catalog    the deck catalogue; {@code null}, or without its tables: the decks come from where they are, those of the wiki from wikiFile
     */
    public DeckFinder(PublicDeckDAO publicDecks, DeckDAO decks, PlayerDAO players, SwccgCardBlueprintLibrary library, Path wikiFile, Supplier<? extends Collection<String>> cards, UnaryOperator<String> formatCode, DeckCatalogDAO catalog) {
        this(publicDecks, decks, players, library, wikiFile, cards, formatCode, catalog, System::currentTimeMillis, work -> {
            Thread thread = new Thread(work, "Find a deck");
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY);
            thread.start();
        });
    }

    DeckFinder(PublicDeckDAO publicDecks, DeckDAO decks, PlayerDAO players, SwccgCardBlueprintLibrary library, Path wikiFile, Supplier<? extends Collection<String>> cards, UnaryOperator<String> formatCode, LongSupplier clock, Executor beside) {
        this(publicDecks, decks, players, library, wikiFile, cards, formatCode, null, clock, beside);
    }

    /** @param beside runs the reading of the decks */
    DeckFinder(PublicDeckDAO publicDecks, DeckDAO decks, PlayerDAO players, SwccgCardBlueprintLibrary library, Path wikiFile, Supplier<? extends Collection<String>> cards, UnaryOperator<String> formatCode, DeckCatalogDAO catalog, LongSupplier clock, Executor beside) {
        _public = publicDecks;
        _decks = decks;
        _players = players;
        _library = library;
        _formatCode = formatCode;
        _clock = clock;
        _beside = beside;
        _catalog = catalog == null ? null : new DeckCatalog(catalog, id -> library.getSwccgoCardBlueprint(id) != null, this::number);
        _wiki = new WikiDecks(wikiFile, library, cards, this::number, formatCode);
    }

    /** GEMP's code for a format, by its code of then, or by the name or the wiki page of it; a name that GEMP has no format for stays. */
    public static UnaryOperator<String> formatCodes(SwccgoFormatLibrary formats) {
        Map<String, String> codes = new HashMap<>();
        formats.getAllFormats().forEach((code, format) -> codes.put(format.getName(), code));
        formats.getAllFormats().forEach((code, format) -> {
            if (formats.getFormatInfo(code) != null && formats.getFormatInfo(code).wiki() != null)
                codes.put(formats.getFormatInfo(code).wiki(), code);
        });
        return named -> {
            SwccgFormat format = formats.getFormat(named);
            return format != null ? format.getCode() : codes.getOrDefault(named, named);
        };
    }

    /** Reads the decks before somebody asks. */
    public void start() {
        readBeside();
    }

    /** What everybody may read, the latest first, the sample decks last. */
    public List<Found> all() {
        if (_all == null)
            synchronized (this) {
                if (_all == null)
                    load();
            }
        else if (_clock.getAsLong() - _loaded > KEEP_MILLIS)
            readBeside();
        return _all;
    }

    private void readBeside() {
        if (_loading.compareAndSet(false, true))
            _beside.execute(() -> {
                try {
                    synchronized (this) {
                        load();
                    }
                } catch (RuntimeException exp) {
                    LOG.error("The decks to be found stay as they were", exp);
                } finally {
                    _loading.set(false);
                }
            });
    }

    private void load() {
        Map<String, List<Found>> events = events();
        List<Found> samples = samples(), all = _catalog == null ? null : catalogued(events, samples);
        _catalogued = all != null;
        if (all != null)
            _wiki.forget();
        else {
            all = new ArrayList<>();
            events.values().forEach(all::addAll);
            all.addAll(_wiki.decks());
            all.sort(Comparator.comparingLong(Found::time).reversed());
            if (samples != null)
                all.addAll(samples);
        }
        _typed = all.stream().anyMatch(deck -> deck.kind().equals(WIKI) && deck.eventType() != null);
        _all = List.copyOf(all);
        _loaded = _clock.getAsLong();
    }

    /** The decks that events have made public, by their kind. A kind that can't be read is missing until the next time; the others are there. */
    private Map<String, List<Found>> events() {
        Map<String, List<Found>> events = new LinkedHashMap<>();
        List<PublicDeckDAO.PublicDeck> tournaments = read("tournaments", () -> _public.tournamentDecks(MOST)), leagues = read("leagues", () -> _public.leagueDecks(MOST));
        if (tournaments != null) {
            List<Found> found = new ArrayList<>();
            tournaments.forEach(deck -> add(found, deck, TOURNAMENT));
            events.put(TOURNAMENT, found);
        }
        if (leagues != null) {
            // The same list played again by the same player in the same league is shown once, at its latest game
            Map<String, String> seen = new HashMap<>(), again = new HashMap<>();
            List<Found> found = new ArrayList<>();
            for (PublicDeckDAO.PublicDeck deck : leagues) {
                String latest = seen.putIfAbsent(deck.eventId() + "\n" + deck.player() + "\n" + deck.contents(), deck.id());
                if (latest == null)
                    add(found, deck, LEAGUE);
                else
                    again.put(deck.id(), latest);
            }
            _playedAgain = again;
            events.put(LEAGUE, found);
        }
        return events;
    }

    /** The Librarian's decks; {@code null} when they can't be read. */
    private List<Found> samples() {
        Player librarian = _players.getPlayer("Librarian");
        List<SwccgDeck> decks = librarian == null ? List.of() : read("sample decks", () -> _decks.getAllDecksForPlayer(librarian));
        return decks == null ? null : own(decks, SAMPLE);
    }

    /** Puts what is public now into the catalogue, and reads what it has of all decks; {@code null} when it is not in use or doesn't work. */
    private List<Found> catalogued(Map<String, List<Found>> events, List<Found> samples) {
        try {
            if (!_catalog.isFilled())
                return null;
            Map<String, List<DeckCatalogDAO.Row>> rows = new LinkedHashMap<>();
            events.forEach((kind, decks) -> rows.put(kind, decks.stream().map(deck -> kind.equals(TOURNAMENT) ? DeckCatalog.row(deck, deck.id().substring(1), null, titles(deck))
                    // The game changes when the list is played again; the deck is the same one
                    : DeckCatalog.row(deck, deck.eventId() + ":" + DeckCatalogDAO.Row.sha1(deck.player() + "\n" + DeckSerialization.buildContentsFromDeck(deck.deck())), deck.id(), titles(deck))).toList()));
            if (samples != null)
                rows.put(SAMPLE, samples.stream().map(deck -> DeckCatalog.row(deck, deck.name(), null, titles(deck))).toList());
            return _catalog.decks(rows, samples == null ? List.of() : samples);
        } catch (RuntimeException exp) {
            LOG.error("The deck catalogue can't be used for now", exp);
            return null;
        }
    }

    private List<String> titles(Found deck) {
        List<String> titles = new ArrayList<>();
        synchronized (_named) {
            for (char title : deck.titles())
                titles.add(_named.get(title));
        }
        return titles;
    }

    private int number(String title) {
        synchronized (_named) {
            return _numbers.computeIfAbsent(title, key -> {
                if (_named.size() >= Character.MAX_VALUE)
                    throw new IllegalStateException("Too many titles of cards");
                _named.add(key);
                _spelled.add(spelling(key));
                return _named.size() - 1;
            });
        }
    }

    static char[] sorted(char[] numbers) {
        Arrays.sort(numbers);
        int kept = 0;
        for (int i = 0; i < numbers.length; i++)
            if (i == 0 || numbers[i] != numbers[i - 1])
                numbers[kept++] = numbers[i];
        return kept == numbers.length ? numbers : Arrays.copyOf(numbers, kept);
    }

    /** {@code null} when they can't be read. */
    private static <T> List<T> read(String what, Supplier<List<T>> decks) {
        try {
            return decks.get();
        } catch (RuntimeException exp) {
            LOG.error("The decks of the " + what + " can't be found for now", exp);
            return null;
        }
    }

    /** One deck that can't be read is left out; the others are still found. */
    private void add(List<Found> found, PublicDeckDAO.PublicDeck deck, String kind) {
        try {
            SwccgDeck cards = DeckSerialization.buildDeckFromContents(deck.name(), deck.contents(), _library);
            // A card that GEMP doesn't know is not in "cards"
            long written = Arrays.stream(deck.contents().split("[,|]")).filter(card -> !card.isEmpty()).count();
            boolean whole = written == cards.getCards().size() + cards.getCardsOutsideDeck().size();
            if (!cards.getCards().isEmpty())
                found.add(found(deck.id(), kind, deck.player(), deck.eventId(), deck.event(), deck.format() == null ? null : _formatCode.apply(deck.format()), deck.time(), deck.wins(), cards, whole));
        } catch (RuntimeException exp) {
            LOG.error("The deck " + deck.id() + " can't be read and is left out", exp);
        }
    }

    /** Saved decks of one player, by name. */
    public List<Found> own(Collection<SwccgDeck> decks, String kind) {
        List<Found> found = new ArrayList<>();
        for (SwccgDeck deck : decks)
            if (deck != null)
                found.add(found(kind + ":" + deck.getDeckName(), kind, null, null, null, null, 0, null, deck, true));
        found.sort(Comparator.comparing(Found::name, String.CASE_INSENSITIVE_ORDER));
        return found;
    }

    private Found found(String id, String kind, String player, String eventId, String event, String format, long time, Integer wins, SwccgDeck deck, boolean whole) {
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
        char[] numbers = new char[titles.size()];
        int i = 0;
        for (String title : titles)
            numbers[i++] = (char) number(title);
        Integer year = time <= 0 ? null : (Integer) Instant.ofEpochMilli(time).atZone(ZoneOffset.UTC).getYear();
        return new Found(id, kind, deck.getDeckName(), player, eventId, event, null, format, null, time, null, year, wins, null, deck.getSide(_library), start, sorted(numbers),
                deck.getCards().size(), whole, () -> deck, eventType(kind, null));
    }

    /** Events on GEMP are online; of the others the wiki knows it. */
    static String eventType(String kind, String known) {
        return kind.equals(TOURNAMENT) || kind.equals(LEAGUE) ? "online" : known;
    }

    /** The title without "(V)" and the like: every version of a card has it. Two cards with one title are told apart ({@link SameTitles}). */
    private String title(String id) {
        String title = _titles.computeIfAbsent(id, key -> {
            SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(key);
            return card == null || card.getTitle() == null ? "" : SameTitles.name(_library.getBaseBlueprintId(key), card.getTitle());
        });
        return title.isEmpty() ? null : title;
    }

    /** Only what is public now is found, whatever the catalogue has. */
    public Found byId(String id) {
        List<Found> all = all();
        String shown = _playedAgain.getOrDefault(id, id), now = _catalogued ? _catalog.id(shown) : shown;
        Found found = all.stream().filter(deck -> deck.id().equals(now)).findFirst().orElse(null);
        return found == null || !_catalogued ? found : _catalog.open(found);
    }

    /** The deck that a link on a wiki page names, when the catalogue has its cards; else {@code null}. */
    public WikiDeckFile wikiFile(String fileName) {
        try {
            return _catalogued ? _catalog.file(fileName) : null;
        } catch (RuntimeException exp) {
            LOG.error("A deck of the wiki can't be read from the catalogue", exp);
            return null;
        }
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
     * @return the decks, and for year, event, type, player, side, start and kind what each choice would leave, given the others
     */
    public Answer find(Question question, List<Found> own, Predicate<Found> playable) {
        List<Found> decks = new ArrayList<>(own);
        decks.addAll(all());

        // The cards first: a title is looked at once, however many decks have it
        List<String> cardWords = words(question.card()), words = words(question.words());
        BitSet wanted = null;
        if (!cardWords.isEmpty()) {
            String asked = question.card().strip();
            boolean whole = false;
            BitSet same = spelled(asked), some = new BitSet();
            synchronized (_named) {
                for (int i = 0; i < _named.size(); i++) {
                    whole |= _named.get(i).equals(asked) || SameTitles.title(_named.get(i)).equals(asked);
                    if (has(_named.get(i), cardWords))
                        some.set(i);
                }
            }
            // A whole title, as the list of cards has it, means that card and not also "Luke Skywalker's Lightsaber"; "luke" is
            // a word of many titles, though there is a card "Luke"
            wanted = whole && inAny(decks, same) ? same : some;
            // Nothing has all of the words: perhaps it is the name of a version, as the wiki and the lists of cards write it
            SameTitles.Card shared = SameTitles.ofPage(asked);
            if (!inAny(decks, wanted))
                for (String title : shared != null ? List.of(shared.name(), shared.title()) : WikiDecks.titlesIn(asked)) {
                    BitSet version = spelled(title);
                    if (inAny(decks, version)) {
                        wanted = version;
                        break;
                    }
                }
        }
        BitSet cards = wanted;

        Map<String, Predicate<Found>> filters = new LinkedHashMap<>();
        filters.put("year", deck -> question.year() == null || question.year().equals(deck.year()));
        filters.put("event", deck -> question.event() == null || question.event().equals(deck.eventId()));
        filters.put("type", deck -> question.eventType() == null || question.eventType().equals(deck.eventType()));
        filters.put("player", deck -> question.player() == null || question.player().equals(deck.player()));
        filters.put("side", deck -> question.side() == null || question.side() == deck.side());
        filters.put("start", deck -> question.start() == null || question.start().equals(deck.start()));
        filters.put("kind", deck -> question.kind() == null || question.kind().equals(deck.kind()));
        Predicate<Found> rest = deck -> (cards == null || hasAny(deck, cards))
                && (words.isEmpty() || has(String.join(" ", deck.kind(), deck.name(), text(deck.player()), text(deck.event()), text(deck.stage()), text(deck.source().page())), words))
                && (question.format() == null || (deck.format() != null ? deck.format().equals(question.format())
                : (deck.kind().equals(MINE) || deck.kind().equals(SAMPLE)) && playable.test(deck)));
        decks.removeIf(rest.negate());

        Map<String, Function<Found, String>> values = new LinkedHashMap<>();
        values.put("year", deck -> deck.year() == null ? null : String.valueOf(deck.year()));
        values.put("event", Found::eventId);
        values.put("type", deck -> _typed ? deck.eventType() : null);
        values.put("player", Found::player);
        values.put("side", deck -> deck.side() == null ? null : deck.side().name());
        values.put("start", Found::start);
        values.put("kind", Found::kind);
        Map<String, List<Choice>> choices = new LinkedHashMap<>();
        values.forEach((name, value) -> choices.put(name, count(decks.stream()
                .filter(deck -> filters.entrySet().stream().allMatch(filter -> filter.getKey().equals(name) || filter.getValue().test(deck))).toList(), name, value)));
        filters.values().forEach(filter -> decks.removeIf(filter.negate()));

        int[] named = new int[cards == null ? 0 : cards.length()];
        if (cards != null)
            for (Found deck : decks)
                for (char title : deck.titles())
                    if (cards.get(title))
                        named[title]++;
        List<Choice> best = new ArrayList<>();
        synchronized (_named) {
            for (int i = 0; i < named.length; i++)
                if (named[i] > 0)
                    best.add(new Choice(_named.get(i), _named.get(i), named[i]));
        }
        best.sort(Comparator.comparingInt(Choice::count).reversed().thenComparing(Choice::label));
        best = List.copyOf(best.subList(0, Math.min(CARDS_NAMED, best.size())));
        return new Answer(decks, choices, best);
    }

    /**
     * A title without capitals, accents and signs: GEMP has "Romas 'Lock' Navander" and "Romas \"Lock\" Navander", "There Is Another" and "There is
     * Another". Three dots count, because "Han Solo" and "Han... Solo" are two cards.
     */
    static String spelling(String title) {
        return Normalizer.normalize(title.replace("\u2026", "..."), Normalizer.Form.NFD).toLowerCase(Locale.ROOT).replace("...", "\u2026").replaceAll("[^\\p{L}\\p{N}\u2026]", "");
    }

    /** The numbers of the titles that are spelled like this one; for a title that two cards share, of both. */
    private BitSet spelled(String title) {
        String spelling = spelling(title);
        BitSet numbers = new BitSet();
        synchronized (_named) {
            for (int i = 0; i < _spelled.size(); i++)
                if (_spelled.get(i).equals(spelling) || !SameTitles.title(_named.get(i)).equals(_named.get(i)) && spelling(SameTitles.title(_named.get(i))).equals(spelling))
                    numbers.set(i);
        }
        return numbers;
    }

    private static boolean inAny(List<Found> decks, BitSet titles) {
        return !titles.isEmpty() && decks.stream().anyMatch(deck -> hasAny(deck, titles));
    }

    private static boolean hasAny(Found deck, BitSet titles) {
        for (char title : deck.titles())
            if (titles.get(title))
                return true;
        return false;
    }

    private static String text(String text) {
        return text == null ? "" : text;
    }

    /** Years and events the latest first, the kinds of events the largest first, everything else by its name. */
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
        else if (name.equals("type"))
            choices.sort(Comparator.comparingInt((Choice choice) -> EVENT_TYPES.contains(choice.value()) ? EVENT_TYPES.indexOf(choice.value()) : EVENT_TYPES.size()).thenComparing(Choice::value));
        else if (!name.equals("event"))
            choices.sort(Comparator.comparing(Choice::label, String.CASE_INSENSITIVE_ORDER));
        return choices;
    }

    /**
     * The public decks of the same side that are closest to this one ({@link SimilarDecks}). Only the ones in the answer are opened.
     *
     * @param deck one of the public decks as byId() has it, or a player's own from own(), which is not kept
     */
    public List<Similar> similar(Found deck, int most) {
        List<Found> all = all();
        // Numbers of this deck and of all others are there by now
        Map<String, Integer> numbers = new HashMap<>();
        int named;
        synchronized (_named) {
            named = _named.size();
            numbers.putAll(_numbers);
        }
        List<Found> closest = SimilarDecks.closest(deck, all, named, one -> one.start() == null ? -1 : numbers.getOrDefault(one.start(), -1), most);
        Map<String, Integer> here = counted(deck);
        List<Similar> similar = new ArrayList<>();
        for (Found one : closest) {
            Found open = _catalogued ? _catalog.open(one) : one;
            if (open == null)
                continue;
            int shared = 0;
            List<Extra> more = new ArrayList<>();
            for (Map.Entry<String, Integer> card : counted(open).entrySet()) {
                int both = Math.min(card.getValue(), here.getOrDefault(card.getKey(), 0));
                shared += both;
                if (card.getValue() > both)
                    more.add(new Extra(card.getKey(), card.getValue() - both));
            }
            similar.add(new Similar(one, shared, more));
        }
        return similar;
    }

    /** GEMP's title of a card as the wiki writes it: without its version, and of two sides the front. */
    private static String front(String card) {
        SameTitles.Card shared = SameTitles.ofPage(card);
        return shared != null ? shared.name() : WikiDecks.printedTitle(card).split(" / ")[0];
    }

    /** The cards in a deck by title, also those that GEMP lacks; not what is outside it. */
    private Map<String, Integer> counted(Found deck) {
        Map<String, Integer> counts = new java.util.TreeMap<>();
        WikiDeckFile opened = deck.source().opened();
        if (opened == null && !deck.source().ready())
            deck.source().lines().stream().filter(line -> !line.outside()).forEach(line -> counts.merge(front(line.title()), line.count(), Integer::sum));
        else {
            for (String card : opened == null ? deck.deck().getCards() : opened.cards)
                if (title(card) != null)
                    counts.merge(title(card), 1, Integer::sum);
            if (opened != null)
                opened.missing.forEach((title, count) -> counts.merge(front(title), count, Integer::sum));
        }
        return counts;
    }

    /** The public decks that start with this, all or those of a year with the one before and the one after it. */
    public List<Found> startingWith(String start, Integer year) {
        return all().stream().filter(deck -> start.equals(deck.start()) && deck.whole() && (!_catalogued || deck.source().ready()) && (year == null || deck.year() != null && Math.abs(deck.year() - year) <= 1)).toList();
    }

    /** What these decks have in them, the most played first. */
    public List<Played> played(List<Found> decks, int most) {
        Map<String, Integer> counts = new HashMap<>();
        Map<String, Map<String, Integer>> versions = new HashMap<>();
        Map<Found, SwccgDeck> cards = _catalog == null ? Map.of() : _catalog.cards(decks);
        for (Found deck : decks) {
            Set<String> titles = new HashSet<>();
            for (String card : new HashSet<>((cards.containsKey(deck) ? cards.get(deck) : deck.deck()).getCards())) {
                String title = title(card);
                if (title == null)
                    continue;
                titles.add(title);
                versions.computeIfAbsent(title, key -> new HashMap<>()).merge(_library.getBaseBlueprintId(card), 1, Integer::sum);
            }
            titles.forEach(title -> counts.merge(title, 1, Integer::sum));
        }
        return counts.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey())).limit(most)
                .map(entry -> new Played(entry.getKey(), versions.get(entry.getKey()).entrySet().stream()
                        .max(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey())).orElseThrow().getKey(), entry.getValue())).toList();
    }
}
