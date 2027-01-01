package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.decks.DeckCatalogDAO.Row;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * How a deck is written in the catalogue.
 * <p>
 * cards: "1_168:2,7_297|13_54": each card of GEMP once, with its number when there are more, then those outside the deck.
 * notes: a list of [kind, number, words, more]: "name" (what the deck file calls the deck), "missing", "unread" and "other" (cards that are not
 * in it, as {@link WikiDeckFile} has them), "standin" (words: the card that was played; more: the id of the one in its place), "text" (words: the card with the older
 * text that the file has; more: the id it is read as, with the text of the deck's day), and for
 * a deck without cards of GEMP "listed" and "outside": the lines of the wiki page (more: the wiki page of the card).
 */
final class CatalogDeck implements DeckFinder.Source {
    private final Row _row;
    private final Predicate<String> _isCard;

    CatalogDeck(Row row, Predicate<String> isCard) {
        _row = row;
        _isCard = isCard;
    }

    static String letter(Side side) {
        return side == null ? null : side == Side.DARK ? "D" : "L";
    }

    static Side side(String letter) {
        return letter == null ? null : letter.equals("D") ? Side.DARK : Side.LIGHT;
    }

    static String cards(List<String> inDeck, List<String> outside) {
        return inDeck.isEmpty() && outside.isEmpty() ? "" : counted(inDeck) + "|" + counted(outside);
    }

    private static String counted(List<String> cards) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        cards.forEach(card -> counts.merge(card, 1, Integer::sum));
        return String.join(",", counts.entrySet().stream().map(card -> card.getValue() == 1 ? card.getKey() : card.getKey() + ":" + card.getValue()).toList());
    }

    private static void note(JsonArray notes, String kind, int count, String words, String more) {
        JsonArray note = new JsonArray();
        note.add(kind);
        note.add(count);
        note.add(words);
        if (more != null)
            note.add(more);
        notes.add(note);
    }

    static String notes(WikiDeckFile file) {
        JsonArray notes = new JsonArray();
        if (file.name != null)
            note(notes, "name", 1, file.name, null);
        file.missing.forEach((title, count) -> note(notes, "missing", count, title, null));
        file.notIdentified.forEach((title, count) -> note(notes, "unread", count, title, null));
        file.otherSide.forEach((title, count) -> note(notes, "other", count, title, null));
        file.standIns.forEach((id, played) -> played.forEach(title -> note(notes, "standin", 1, title, id)));
        file.newerTexts.forEach((id, listed) -> note(notes, "text", 1, listed, id));
        return notes.isEmpty() ? null : notes.toString();
    }

    static String notes(List<DeckFinder.Line> lines) {
        JsonArray notes = new JsonArray();
        lines.forEach(line -> note(notes, line.outside() ? "outside" : "listed", line.count(), line.title(), line.page()));
        return notes.toString();
    }

    private interface Note {
        void read(String kind, int count, String words, String more);
    }

    private void notes(Note reader) {
        if (_row.notes() != null)
            for (JsonElement one : JsonParser.parseString(_row.notes()).getAsJsonArray()) {
                JsonArray note = one.getAsJsonArray();
                reader.read(note.get(0).getAsString(), note.get(1).getAsInt(), note.get(2).getAsString(), note.size() > 3 ? note.get(3).getAsString() : null);
            }
    }

    /** The cards that GEMP knows; those it doesn't know (any more) are named as missing. */
    private static WikiDeckFile read(String cards, UnaryOperator<String> known) {
        WikiDeckFile deck = new WikiDeckFile();
        String[] parts = cards.split("\\|", -1);
        for (int part = 0; part < parts.length; part++)
            for (String card : parts[part].split(",")) {
                if (card.isEmpty())
                    continue;
                int colon = card.indexOf(':'), count = colon < 0 ? 1 : Integer.parseInt(card.substring(colon + 1));
                String written = colon < 0 ? card : card.substring(0, colon), id = known.apply(written);
                if (id == null)
                    deck.missing.merge(written, count, Integer::sum);
                else
                    for (int i = 0; i < count; i++)
                        (part == 0 ? deck.cards : deck.cardsOutsideDeck).add(id);
            }
        return deck;
    }

    /** @param known the id as this GEMP has the card, or {@code null} */
    static SwccgDeck deck(String name, String cards, UnaryOperator<String> known) {
        SwccgDeck deck = new SwccgDeck(name);
        WikiDeckFile read = read(cards, known);
        read.cards.forEach(deck::addCard);
        read.cardsOutsideDeck.forEach(deck::addCardOutsideDeck);
        return deck;
    }

    @Override
    public WikiDeckFile opened() {
        if (!ready())
            return null;
        WikiDeckFile deck = read(_row.cards(), id -> WikiDeckFile.knownId(id, _isCard));
        deck.date = _row.date() != null && _row.date().length() >= 7 ? _row.date() : null;
        deck.format = _row.format();
        notes((kind, count, words, more) -> {
            switch (kind) {
                case "name" -> deck.name = words;
                case "missing" -> deck.missing.merge(words, count, Integer::sum);
                case "unread" -> deck.notIdentified.merge(words, count, Integer::sum);
                case "other" -> deck.otherSide.merge(words, count, Integer::sum);
                case "standin" -> deck.standIns.computeIfAbsent(more, id -> new LinkedHashSet<>()).add(words);
                case "text" -> deck.newerTexts.put(more, words);
                default -> {
                }
            }
        });
        return deck;
    }

    @Override
    public SwccgDeck deck() {
        return deck(_row.name(), _row.cards(), id -> WikiDeckFile.knownId(id, _isCard));
    }

    @Override
    public boolean ready() {
        return !_row.cards().isEmpty();
    }

    static String link(Row row) {
        return switch (row.source()) {
            case DeckFinder.WIKI -> "wiki:" + row.key();
            case DeckFinder.TOURNAMENT -> "t" + row.key();
            case DeckFinder.LEAGUE -> row.alias();
            default -> null;
        };
    }

    @Override
    public String link() {
        return link(_row);
    }

    @Override
    public String page() {
        return _row.page();
    }

    @Override
    public String file() {
        return !_row.source().equals(DeckFinder.WIKI) ? null : _row.alias() != null ? _row.alias() : _row.whole() ? "deck-" + _row.key() + ".txt" : null;
    }

    @Override
    public List<DeckFinder.Line> lines() {
        List<DeckFinder.Line> lines = new ArrayList<>();
        notes((kind, count, words, more) -> {
            if (kind.equals("listed") || kind.equals("outside"))
                lines.add(new DeckFinder.Line(words, more, count, kind.equals("outside")));
        });
        return lines;
    }
}
