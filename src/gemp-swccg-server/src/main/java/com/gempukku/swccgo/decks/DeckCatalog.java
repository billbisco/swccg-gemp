package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.decks.DeckCatalogDAO.Row;
import com.gempukku.swccgo.decks.DeckCatalogDAO.State;
import com.gempukku.swccgo.decks.DeckCatalogDAO.Stored;
import com.gempukku.swccgo.decks.DeckFinder.Found;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * The deck catalogue as "Find a deck" uses it. The decks of the wiki come from {@link DeckCatalogImport}; the decks of events and the sample
 * decks are kept in step by the finder, which reads them where they are public and hands all of them over here.
 */
final class DeckCatalog {
    private final DeckCatalogDAO _dao;
    private final Predicate<String> _isCard;
    private final ToIntFunction<String> _titleNumber;
    private String _stamp;
    private List<Found> _read = List.of();

    /** @param titleNumber the number of a card title in the finder */
    DeckCatalog(DeckCatalogDAO dao, Predicate<String> isCard, ToIntFunction<String> titleNumber) {
        _dao = dao;
        _isCard = isCard;
        _titleNumber = titleNumber;
    }

    /** Without the decks of the wiki the catalogue is not in use. */
    boolean isFilled() {
        return _dao.isAvailable() && _dao.has(DeckFinder.WIKI);
    }

    /**
     * Brings the catalogue in step with these decks and answers with all that is to be found: the latest first, the sample decks last. A source
     * that is not named could not be read; its decks are not in the answer, though they stay in the table.
     *
     * @param sources all decks of each source other than the wiki, as they are now
     * @param samples the sample decks among them. They are few and stay in memory: only the saved deck itself knows in which formats it is legal
     */
    List<Found> decks(Map<String, List<Row>> sources, List<Found> samples) {
        sources.forEach(this::keep);
        List<String> shown = new ArrayList<>(List.of(DeckFinder.WIKI));
        sources.keySet().stream().filter(source -> !source.equals(DeckFinder.SAMPLE)).sorted().forEach(shown::add);
        String stamp = shown + " " + _dao.stamp();
        if (!stamp.equals(_stamp)) {
            _read = read(shown);
            _stamp = stamp;
        }
        List<Found> all = new ArrayList<>(_read);
        Map<String, State> written = samples.isEmpty() ? Map.of() : _dao.states(DeckFinder.SAMPLE);
        for (Found sample : samples)
            if (written.containsKey(sample.name()))
                all.add(copy(sample, "c" + written.get(sample.name()).id(), sample.source()));
        return all;
    }

    private void keep(String source, List<Row> rows) {
        Map<String, State> before = _dao.states(source);
        Map<String, Row> now = new LinkedHashMap<>();
        rows.forEach(row -> now.putIfAbsent(row.key(), row));
        Set<String> gone = new HashSet<>(before.keySet());
        gone.removeAll(now.keySet());
        now.values().removeIf(row -> before.containsKey(row.key()) && before.get(row.key()).revision().equals(row.revision()));
        _dao.apply(source, now.values(), gone);
    }

    private List<Found> read(List<String> sources) {
        Map<Integer, String> titles = _dao.titles();
        Map<Integer, Integer> numbers = new HashMap<>();
        // Players, events and the like are named by many decks: each is kept once
        Map<String, String> same = new HashMap<>();
        List<Found> decks = new ArrayList<>();
        _dao.read(sources, (stored, ids) -> {
            char[] all = new char[ids.length];
            int count = 0;
            for (int id : ids)
                if (titles.containsKey(id))
                    all[count++] = (char) (int) numbers.computeIfAbsent(id, key -> _titleNumber.applyAsInt(titles.get(key)));
            decks.add(found(stored, DeckFinder.sorted(Arrays.copyOf(all, count)), same));
        });
        decks.sort(Comparator.comparingLong(Found::time).reversed());
        return decks;
    }

    private static String once(Map<String, String> same, String text) {
        if (text == null)
            return null;
        String before = same.putIfAbsent(text, text);
        return before == null ? text : before;
    }

    private Found found(Stored stored, char[] titles, Map<String, String> same) {
        Row row = stored.row();
        boolean ready = !row.cards().isEmpty();
        return new Found("c" + stored.id(), once(same, row.source()), once(same, row.name()), once(same, row.player()), once(same, row.eventId()), once(same, row.event()), once(same, row.stage()),
                once(same, row.format()), once(same, row.formatName()), row.playedAt(), once(same, row.date()), row.year(), row.wins(), once(same, row.finish()), CatalogDeck.side(row.side()), once(same, row.start()),
                titles, row.size(), row.whole(), new Kept(stored.id(), CatalogDeck.link(row), row.page(), new CatalogDeck(row, _isCard).file(), ready),
                DeckFinder.eventType(row.source(), once(same, row.eventType())));
    }

    private static Found copy(Found deck, String id, DeckFinder.Source source) {
        return new Found(id, deck.kind(), deck.name(), deck.player(), deck.eventId(), deck.event(), deck.stage(), deck.format(), deck.formatName(), deck.time(), deck.date(), deck.year(), deck.wins(), deck.finish(),
                deck.side(), deck.start(), deck.titles(), deck.size(), deck.whole(), source, deck.eventType());
    }

    /** A deck whose cards are in its row. */
    private final class Kept implements DeckFinder.Source {
        private final int _id;
        /** Of a deck of the wiki, whose link is made from it: a text for each of 18,000 decks would be 1 MB. */
        private final int _pageNumber;
        private final String _link, _page, _file;
        private final boolean _ready;

        private Kept(int id, String link, String page, String file, boolean ready) {
            _id = id;
            _pageNumber = link != null && link.matches("wiki:[1-9]\\d{0,8}") ? Integer.parseInt(link.substring(5)) : 0;
            _link = _pageNumber == 0 ? link : null;
            _page = page;
            _file = file;
            _ready = ready;
        }

        @Override
        public SwccgDeck deck() {
            Stored stored = _dao.byId(_id);
            return stored == null ? new SwccgDeck("") : new CatalogDeck(stored.row(), _isCard).deck();
        }

        @Override
        public String link() {
            return _pageNumber == 0 ? _link : "wiki:" + _pageNumber;
        }

        @Override
        public String page() {
            return _page;
        }

        @Override
        public String file() {
            return _file;
        }

        @Override
        public boolean ready() {
            return _ready;
        }
    }

    /** The deck with what its row has of it; {@code null} when it has gone meanwhile. */
    Found open(Found deck) {
        if (!(deck.source() instanceof Kept kept))
            return deck;
        Stored stored = _dao.byId(kept._id);
        return stored == null ? null : copy(deck, deck.id(), new CatalogDeck(stored.row(), _isCard));
    }

    /** The cards of many decks at once, for those whose cards are in the table. */
    Map<Found, SwccgDeck> cards(List<Found> decks) {
        Map<Integer, Found> asked = new HashMap<>();
        for (Found deck : decks)
            if (deck.source() instanceof Kept kept)
                asked.put(kept._id, deck);
        Map<Found, SwccgDeck> all = new IdentityHashMap<>();
        // Most cards are in many of them
        Map<String, String> known = new HashMap<>();
        _dao.cards(asked.keySet()).forEach((id, cards) -> all.put(asked.get(id), CatalogDeck.deck("", cards, card -> known.computeIfAbsent(card, key -> WikiDeckFile.knownId(key, _isCard)))));
        return all;
    }

    /** The id of today for what the finder called a deck without the catalogue: "t12", "g34d", "sample:name", "wiki:12345". */
    String id(String id) {
        Stored stored = id.matches("t\\d{1,10}") ? _dao.byKey(DeckFinder.TOURNAMENT, id.substring(1)) : id.matches("g\\d{1,10}[dl]") ? _dao.byAlias(DeckFinder.LEAGUE, id)
                : id.startsWith("sample:") ? _dao.byKey(DeckFinder.SAMPLE, id.substring(7)) : id.matches("wiki:\\d{1,10}") ? _dao.byKey(DeckFinder.WIKI, id.substring(5)) : null;
        return stored == null ? id : "c" + stored.id();
    }

    /** One upload can be written with spaces or underscores, and with a small first letter. */
    static String alias(String fileName) {
        String name = fileName.replaceAll("[ _]+", " ").strip();
        int first = name.isEmpty() ? 0 : name.offsetByCodePoints(0, 1);
        return name.substring(0, first).toUpperCase(Locale.ROOT) + name.substring(first);
    }

    /** The deck that a link on a wiki page names, by the number of the page or by the uploaded file. */
    WikiDeckFile file(String fileName) {
        Stored stored = WikiDeckFile.isPageDeck(fileName) ? _dao.byKey(DeckFinder.WIKI, fileName.substring(5, fileName.length() - 4)) : _dao.byAlias(DeckFinder.WIKI, alias(fileName));
        return stored == null ? null : new CatalogDeck(stored.row(), _isCard).opened();
    }

    /** A deck that GEMP itself has, as the catalogue keeps it. */
    static Row row(Found deck, String key, String alias, Collection<String> titles) {
        return new Row(deck.kind(), key, alias, deck.name(), null, deck.player(), deck.eventId(), deck.event(), deck.stage(), deck.format(), deck.formatName(), deck.time(), deck.date(), deck.year(),
                CatalogDeck.letter(deck.side()), deck.finish(), deck.wins(), deck.start(), null, deck.size(), deck.whole(), CatalogDeck.cards(deck.deck().getCards(), deck.deck().getCardsOutsideDeck()), null, List.copyOf(titles));
    }
}
