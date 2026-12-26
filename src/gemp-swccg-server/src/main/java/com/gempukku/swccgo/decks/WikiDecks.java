package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

/**
 * The decklists of the wiki, from the wiki's own index of them (decks.jsonl.gz of authoring/decks in the wiki's repository; what
 * GEMP reads of it is in docs/find-a-deck.md). Without the file there are none. It is read again when it has changed; one that
 * can't be read leaves the decks as they were.
 * <p>
 * The index names the cards by their wiki pages. That is enough to find a deck and to list it. To open it, the player gets the
 * deck file of the wiki, as from a wiki page.
 * <p>
 * There are about 18,000 decks, so the cards of each are kept as numbers.
 */
final class WikiDecks {
    private static final Logger LOG = LogManager.getLogger(WikiDecks.class);
    private static final Pattern LAST_BRACKETS = Pattern.compile("\\s*\\([^()]*(?:\\([^()]*\\)[^()]*)*\\)$");

    private final Path _file;
    private final SwccgCardBlueprintLibrary _library;
    private final Supplier<? extends Collection<String>> _cardsOfGemp;
    private final ToIntFunction<String> _titleNumber;
    private final UnaryOperator<String> _formatCode;
    private FileTime _read;
    private List<DeckFinder.Found> _decks = List.of();
    private Map<String, String> _ids;

    /** @param cardsOfGemp the ids of all cards; @param titleNumber the number of a card title in the finder; @param formatCode GEMP's code for the wiki's name of a format, or the name */
    WikiDecks(Path file, SwccgCardBlueprintLibrary library, Supplier<? extends Collection<String>> cardsOfGemp, ToIntFunction<String> titleNumber, UnaryOperator<String> formatCode) {
        _file = file;
        _library = library;
        _cardsOfGemp = cardsOfGemp;
        _titleNumber = titleNumber;
        _formatCode = formatCode;
    }

    synchronized List<DeckFinder.Found> decks() {
        try {
            if (_file == null || !Files.isRegularFile(_file)) {
                _read = null;
                _decks = List.of();
                return _decks;
            }
            FileTime changed = Files.getLastModifiedTime(_file);
            if (changed.equals(_read))
                return _decks;
            _read = changed;
            List<DeckFinder.Found> decks = new ArrayList<>();
            read(_file, (deck, more) -> decks.add(deck));
            _decks = List.copyOf(decks);
            LOG.info(_decks.size() + " decks of the wiki can be found");
        } catch (IOException | RuntimeException exp) {
            LOG.error("The decks of the wiki in " + _file + " can't be read; there are " + _decks.size() + " from before", exp);
        }
        return _decks;
    }

    /** What only the deck catalogue takes from the file. deckFile: the deck as GEMP imports it, word for word, or {@code null}; uploaded: the name of the
     *  file that was uploaded, or {@code null} */
    record More(String strategy, String deckFile, String uploaded) {
    }

    /** Every deck of a file, one after the other. */
    void read(Path file, BiConsumer<DeckFinder.Found, More> decks) throws IOException {
        new Reading().all(file, decks);
    }

    /** The decks are found elsewhere now. */
    synchronized void forget() {
        _read = null;
        _decks = List.of();
    }

    /**
     * A line of a deck.
     *
     * @param text  the title as the wiki shows it
     * @param page  its wiki page, or {@code null} when nobody could tell which card the player wrote
     * @param title GEMP's title of it, or the printed one when GEMP has no such card; of two cards with one title the finder's name ({@link SameTitles})
     * @param id    a card of GEMP with that title, of the same side, Virtual or not as the page; its version can be another. {@code null}: none
     */
    record Card(String text, String page, String title, String id) {
    }

    /** "Darth Vader (Premiere)" is titled "Darth Vader", and so is "Darth Vader (V)". */
    static String printedTitle(String page) {
        String title = page.replaceAll("\\s*\\([^()]*(?:\\([^()]*\\)[^()]*)*\\)", "").replace("\u2022", "").strip();
        return title.isEmpty() ? page : title;
    }

    private static String key(String title, Side side, boolean virtual) {
        // Without accents: GEMP has "Padme Naberrie"
        return DeckFinder.spelling(title) + "|" + side + "|" + virtual;
    }

    /** The first printing of every title of a side, by key(). */
    private Map<String, String> ids() {
        if (_ids != null)
            return _ids;
        Map<String, String> ids = new HashMap<>();
        _cardsOfGemp.get().stream().map(_library::getBaseBlueprintId).distinct()
                .sorted(Comparator.comparingInt((String id) -> Integer.parseInt(id.substring(0, id.indexOf('_')))).thenComparingInt(String::length).thenComparing(Comparator.naturalOrder())).forEach(id -> {
                    SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(id);
                    if (card != null && card.getTitle() != null)
                        ids.putIfAbsent(key(card.getTitle(), card.getSide(), card.hasVirtualSuffix()), id);
                });
        return _ids = ids;
    }

    /** What the title in "Hoth: North Ridge (4th Marker) (V) (Virtual Block 6)" can be, the longest first; of two sides also the front. */
    static List<String> titlesIn(String page) {
        List<String> titles = new ArrayList<>();
        String title = page.replaceAll("(?i)\\s*\\(V\\)", "").strip();
        for (String before = ""; !title.equals(before) && !title.isEmpty(); title = LAST_BRACKETS.matcher(before).replaceFirst("")) {
            titles.add(title);
            titles.add(title.split(" / ")[0]);
            before = title;
        }
        return titles;
    }

    Card card(String page, String label, Side side) {
        if (page == null) {
            String text = label == null || label.isBlank() ? "?" : label;
            return new Card(text, null, printedTitle(text), null);
        }
        boolean virtual = page.contains("(V)");
        SameTitles.Card shared = SameTitles.ofPage(page);
        if (shared != null && (side == null || side == shared.side())) {
            // A printing of this card, and not of the other one with its title
            List<String> known = shared.ids().stream().filter(one -> _library.getSwccgoCardBlueprint(one) != null).toList();
            return new Card(page, page, shared.name(), known.stream().filter(one -> _library.getSwccgoCardBlueprint(one).hasVirtualSuffix() == virtual).findFirst()
                    .orElse(known.isEmpty() ? null : known.get(0)));
        }
        // "Hoth: North Ridge (4th Marker) (V) (Virtual Block 6)": what is in brackets at the end can be the version or the title's own
        String id = null;
        for (String one : titlesIn(page))
            for (boolean version : new boolean[]{virtual, !virtual})
                for (Side of : side == null ? new Side[]{Side.LIGHT, Side.DARK} : new Side[]{side})
                    if (id == null)
                        id = ids().get(key(one, of, version));
        return new Card(page, page, id == null ? printedTitle(page) : _library.getSwccgoCardBlueprint(id).getTitle(), id);
    }

    /** The year, month and day as far as they are known: "2001", "2001-07" or "2001-07-14". */
    private static long time(String date, Integer year) {
        if (date == null)
            return year == null ? 0 : LocalDate.of(year, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        String[] parts = date.split("-");
        return LocalDate.of(Integer.parseInt(parts[0]), parts.length > 1 ? Integer.parseInt(parts[1]) : 1, parts.length > 2 ? Integer.parseInt(parts[2]) : 1)
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    /** One look at the file. */
    private final class Reading {
        private final List<Card> _cards = new ArrayList<>();
        private final Map<String, Integer> _known = new HashMap<>();
        private final Map<String, String> _same = new HashMap<>();
        private char[] _titles = new char[1024];

        private More _more;

        private void all(Path file, BiConsumer<DeckFinder.Found, More> decks) throws IOException {
            try (JsonReader json = new JsonReader(new InputStreamReader(new GZIPInputStream(new BufferedInputStream(Files.newInputStream(file))), StandardCharsets.UTF_8))) {
                // One deck on each line
                json.setLenient(true);
                while (json.peek() != JsonToken.END_DOCUMENT) {
                    DeckFinder.Found deck = deck(json);
                    if (deck != null)
                        decks.accept(deck, _more);
                }
            }
        }

        /** Players, events and the like are named by many decks: each is kept once. */
        private String text(JsonReader json) throws IOException {
            if (json.peek() == JsonToken.NULL) {
                json.nextNull();
                return null;
            }
            String text = json.nextString().strip();
            if (text.isEmpty())
                return null;
            String before = _same.putIfAbsent(text, text);
            return before == null ? text : before;
        }

        /** {"name": .., "page": ..}: the first of these names that has a value. */
        private String one(JsonReader json, String first, String second) throws IOException {
            if (json.peek() == JsonToken.NULL) {
                json.nextNull();
                return null;
            }
            String best = null, other = null;
            json.beginObject();
            while (json.hasNext()) {
                String name = json.nextName();
                if (name.equals(first))
                    best = text(json);
                else if (name.equals(second))
                    other = text(json);
                else
                    json.skipValue();
            }
            json.endObject();
            return best == null ? other : best;
        }

        /** [[page, count, section, label]], as it stands: what a card is depends on the side, which can come later. */
        private List<String[]> lines(JsonReader json) throws IOException {
            List<String[]> lines = new ArrayList<>();
            json.beginArray();
            while (json.hasNext()) {
                json.beginArray();
                String page = text(json);
                int count = json.nextInt();
                json.skipValue();
                lines.add(new String[]{page, text(json), String.valueOf(count)});
                while (json.hasNext())
                    json.skipValue();
                json.endArray();
            }
            json.endArray();
            return lines;
        }

        private int number(String page, String label, Side side) throws IOException {
            String key = side + "\n" + (page == null ? "\n" + label : page);
            Integer known = _known.get(key);
            if (known == null) {
                known = _cards.size();
                if (known > Character.MAX_VALUE)
                    throw new IOException("Too many cards");
                Card card = card(page, label, side);
                _cards.add(card);
                _known.put(key, known);
                if (known == _titles.length)
                    _titles = Arrays.copyOf(_titles, 2 * known);
                _titles[known] = (char) _titleNumber.applyAsInt(card.title);
            }
            return known;
        }

        /** The number of a card and how many copies, one after the other. */
        private char[] pairs(List<String[]> lines, Side side) throws IOException {
            char[] pairs = new char[2 * lines.size()];
            int i = 0;
            for (String[] line : lines) {
                pairs[i++] = (char) number(line[0], line[1], side);
                pairs[i++] = (char) Math.max(0, Math.min(Integer.parseInt(line[2]), 999));
            }
            return pairs;
        }

        private DeckFinder.Found deck(JsonReader json) throws IOException {
            String page = null, event = null, stage = null, date = null, format = null, finish = null, start = null, title = null, strategy = null, gemp = null, side = null, deckFile = null, eventType = null;
            long id = 0;
            Integer year = null;
            boolean whole = true;
            List<String> players = new ArrayList<>(1);
            List<String[]> cards = List.of(), outside = List.of();
            json.beginObject();
            while (json.hasNext()) {
                switch (json.nextName()) {
                    case "id" -> id = json.nextLong();
                    case "page" -> page = json.nextString();
                    case "players" -> {
                        json.beginArray();
                        while (json.hasNext()) {
                            String player = one(json, "name", "page");
                            if (player != null)
                                players.add(player);
                        }
                        json.endArray();
                    }
                    case "event" -> event = one(json, "name", "page");
                    case "event_type" -> eventType = text(json);
                    case "date" -> date = text(json);
                    case "year" -> {
                        String text = text(json);
                        year = text == null ? null : Integer.valueOf(text);
                    }
                    case "format" -> format = one(json, "page", "name");
                    case "side" -> side = text(json);
                    case "stage" -> stage = text(json);
                    case "finish" -> finish = text(json);
                    case "starting" -> start = one(json, "page", "label");
                    case "strategy" -> strategy = text(json);
                    case "title" -> title = text(json);
                    case "cards" -> cards = lines(json);
                    case "outside" -> outside = lines(json);
                    case "complete" -> whole = json.nextBoolean();
                    case "gemp" -> gemp = text(json);
                    case "deck_file" -> {
                        if (json.peek() == JsonToken.NULL)
                            json.nextNull();
                        else
                            deckFile = json.nextString();
                    }
                    default -> json.skipValue();
                }
            }
            json.endObject();
            if (page == null || id <= 0)
                throw new IOException("A deck without its page: is this the index of the wiki's decks?");
            if (cards.isEmpty())
                return null;

            _more = new More(strategy, deckFile, gemp);
            Side of = "Light".equals(side) ? Side.LIGHT : "Dark".equals(side) ? Side.DARK : null;
            char[] deck = pairs(cards, of), beside = pairs(outside, of);
            char[] all = new char[(deck.length + beside.length) / 2];
            int size = 0;
            for (int i = 0; i < all.length; i++)
                all[i] = _titles[i < deck.length / 2 ? deck[2 * i] : beside[2 * i - deck.length]];
            for (int i = 1; i < deck.length; i += 2)
                size += deck[i];
            // A whole deck has a file: one that was uploaded, or the one that is made each night from the page
            String file = gemp != null ? gemp : whole ? "deck-" + id + ".txt" : null;
            return new DeckFinder.Found("wiki:" + id, DeckFinder.WIKI, title != null ? title : strategy != null ? strategy : page,
                    players.isEmpty() ? null : players.size() == 1 ? players.get(0) : String.join(" & ", players), event, event, stage, format == null ? null : _formatCode.apply(format), format,
                    time(date, year), date, year, null, finish, of, start == null ? null : _cards.get(number(start, start, of)).title, DeckFinder.sorted(all), size, whole,
                    new Lines(page, file, _cards, deck, beside), eventType);
        }
    }

    private record Lines(String page, String file, List<Card> cards, char[] inDeck, char[] outside) implements DeckFinder.Source {
        @Override
        public SwccgDeck deck() {
            SwccgDeck deck = new SwccgDeck(page);
            for (int i = 0; i < inDeck.length; i += 2)
                for (int copy = 0; copy < inDeck[i + 1] && cards.get(inDeck[i]).id != null; copy++)
                    deck.addCard(cards.get(inDeck[i]).id);
            return deck;
        }

        @Override
        public List<DeckFinder.Line> lines() {
            List<DeckFinder.Line> lines = new ArrayList<>();
            for (char[] part : List.of(inDeck, outside))
                for (int i = 0; i < part.length; i += 2)
                    lines.add(new DeckFinder.Line(cards.get(part[i]).text, cards.get(part[i]).page, part[i + 1], part == outside));
            return lines;
        }
    }
}
