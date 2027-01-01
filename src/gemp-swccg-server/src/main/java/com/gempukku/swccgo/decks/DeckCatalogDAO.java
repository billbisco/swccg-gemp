package com.gempukku.swccgo.decks;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collection;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/** The catalogue of the decks that everybody may read (db-scripts/update_add_deck_catalog.sql, docs/deck-catalogue.md). */
public interface DeckCatalogDAO {
    /**
     * One deck, as the table has it.
     *
     * @param playedAt 0 when unknown
     * @param side     "L", "D" or {@code null}
     * @param cards    see {@link CatalogDeck}; empty when GEMP can't tell the cards
     * @param titles   of all of its cards, also those that GEMP lacks; not filled in for a deck that was read
     * @param eventType the wiki's kind of event (DeckFinder.EVENT_TYPES); {@code null} for a deck that is not of the wiki, where the table has no column for it yet, and for one deck
     *                  that was read alone
     */
    record Row(String source, String key, String alias, String name, String page, String player, String eventId, String event, String stage, String format, String formatName, long playedAt,
               String date, Integer year, String side, String finish, Integer wins, String start, String archetype, int size, boolean whole, String cards, String notes, List<String> titles, String eventType) {
        /** To be raised when the same deck has to be written differently. */
        private static final String FORM = "1";

        public Row {
            alias = cut(alias, 190);
            name = cut(name, 190);
            page = cut(page, 255);
            player = cut(player, 190);
            eventId = cut(eventId, 190);
            event = cut(event, 190);
            stage = cut(stage, 60);
            format = cut(format, 100);
            formatName = cut(formatName, 100);
            finish = cut(finish, 60);
            start = cut(start, 190);
            archetype = cut(archetype, 120);
            eventType = cut(eventType, 20);
            titles = titles.stream().map(title -> cut(title, 190)).distinct().sorted().toList();
        }

        public Row(String source, String key, String alias, String name, String page, String player, String eventId, String event, String stage, String format, String formatName, long playedAt,
                   String date, Integer year, String side, String finish, Integer wins, String start, String archetype, int size, boolean whole, String cards, String notes, List<String> titles) {
            this(source, key, alias, name, page, player, eventId, event, stage, format, formatName, playedAt, date, year, side, finish, wins, start, archetype, size, whole, cards, notes, titles, null);
        }

        private static String cut(String text, int most) {
            return text == null || text.codePointCount(0, text.length()) <= most ? text : text.substring(0, text.offsetByCodePoints(0, most)).strip();
        }

        /** The same for the same deck, and another one when anything about it has changed. Without a kind of event it is what it was before there were any. */
        public String revision() {
            return sha1(FORM + (eventType == null ? toString().replaceFirst(", eventType=null]$", "]") : this));
        }

        static String sha1(String text) {
            try {
                return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(text.getBytes(StandardCharsets.UTF_8)));
            } catch (NoSuchAlgorithmException exp) {
                throw new IllegalStateException(exp);
            }
        }
    }

    record Stored(int id, Row row) {
    }

    /** @param cards whether the deck can be opened */
    record State(int id, String revision, boolean cards) {
    }

    /** Whether the tables are there. When they are not, it looks again each time. */
    boolean isAvailable();

    boolean has(String source);

    /** Whether the table has the column for the kind of event (db-scripts/update_deck_catalog_event_type.sql). Everything else works without it. */
    boolean hasEventTypes();

    /** By source_key. */
    Map<String, State> states(String source);

    /** Writes the new and the changed decks and takes the others away, a few at a time; each deck is there as a whole or not at all. */
    void apply(String source, Collection<Row> put, Collection<String> removed);

    Stored byId(int id);

    Stored byKey(String source, String key);

    Stored byAlias(String source, String alias);

    /** Another one when any deck has changed, come or gone. */
    String stamp();

    /** Every title of a card, by its number. */
    Map<Integer, String> titles();

    interface Reader {
        /** @param titles the numbers of the titles of the deck's cards */
        void read(Stored deck, int[] titles);
    }

    /** All decks of these sources, a few at a time. Without cards and notes: {@link Row#cards} is only empty or not. */
    void read(Collection<String> sources, Reader reader);

    /** {@link Row#cards} of these decks. */
    Map<Integer, String> cards(Collection<Integer> ids);
}
