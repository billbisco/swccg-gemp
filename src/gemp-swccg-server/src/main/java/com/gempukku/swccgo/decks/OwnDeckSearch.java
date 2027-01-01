package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.game.CardItem;
import com.gempukku.swccgo.game.SortAndFilterCards;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Finds cards in decks that are nobody else's business: the deck a player is building, and their saved ones. The words are those of the deck builder's card
 * search ({@link SortAndFilterCards}). It keeps nothing: the decks come with the question and are gone with the answer.
 */
public final class OwnDeckSearch {
    /** Any version of one card: "title:darthvader", by its spelling. One version: "id:1_168". The first by one of its versions: "card:1_168". */
    static final String TITLE = "title:", ID = "id:", CARD = "card:";

    /** A card that was found, or one of its versions, and how many of the decks have it. */
    public record Version(String value, String label, int decks) {
    }

    /** @param cards the names of the cards found in it, each once */
    public record Hit(String deck, int inDeck, int outside, List<String> cards) {
    }

    /** @param version  what was asked for, as one of versions; {@code null}: every card that the words find
     *  @param versions what the words found in all of the decks, whatever version was asked for */
    public record Answer(List<Hit> decks, String version, List<Version> versions) {
    }

    private final SwccgCardBlueprintLibrary _library;

    public OwnDeckSearch(SwccgCardBlueprintLibrary library) {
        _library = library;
    }

    /** Whether this only looks for words in the title, the game text or the lore. The other filters of the language are for the whole card pool. */
    public static boolean isWords(String filter) {
        return filter != null && !filter.isBlank() && filter.length() <= 500 && Stream.of(filter.strip().split(" ")).allMatch(word -> word.matches("(?s)(name|gametext|lore):.+"));
    }

    /** Which of these cards the search finds, by the ids as they were given. */
    public Set<String> matching(String filter, Collection<String> ids) {
        List<CardItem> cards = new HashSet<>(ids).stream().filter(id -> _library.getSwccgoCardBlueprint(id) != null).map(id -> (CardItem) () -> id).toList();
        return new SortAndFilterCards().process(filter.strip(), cards, _library, null, Map.of()).stream().map(CardItem::getBlueprintId).collect(Collectors.toSet());
    }

    /** The name of a card, with "(V)" and the like. */
    public String name(String id) {
        return GameUtils.getFullName(_library.getSwccgoCardBlueprint(id));
    }

    /** Every version of a card has it; two cards that share a title are told apart. */
    private String title(String id) {
        return SameTitles.name(_library.getBaseBlueprintId(id), _library.getSwccgoCardBlueprint(id).getTitle());
    }

    /** GEMP writes one title in two ways here and there: "There Is Another" and "There is Another". */
    private String spelling(String id) {
        return DeckFinder.spelling(title(id));
    }

    /** A foil, another picture or another printing with the same text is the same version. */
    private String version(String id) {
        return _library.getBaseBlueprintId(id);
    }

    private String versionLabel(String id) {
        SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(id);
        return GameUtils.getFullName(card) + (card.getExpansionSet() == null ? "" : ", " + card.getExpansionSet().getHumanReadable());
    }

    /** @param version one of the versions of an answer, or {@code null} for every card that the words find */
    public Answer find(String filter, String version, Collection<SwccgDeck> decks) {
        boolean byCard = version != null && version.startsWith(CARD) && _library.getSwccgoCardBlueprint(version.substring(CARD.length())) != null;
        String asked = byCard ? TITLE + spelling(version.substring(CARD.length())) : version;
        List<SwccgDeck> all = decks.stream().filter(deck -> deck != null).toList();
        Set<String> found = matching(filter, all.stream().flatMap(OwnDeckSearch::cards).collect(Collectors.toSet()));
        Map<String, Integer> titles = new HashMap<>(), versions = new HashMap<>();
        List<Hit> hits = new ArrayList<>();
        for (SwccgDeck deck : all) {
            Set<String> here = cards(deck).filter(found::contains).collect(Collectors.toSet());
            here.stream().map(this::spelling).distinct().forEach(title -> titles.merge(title, 1, Integer::sum));
            here.stream().map(this::version).distinct().forEach(id -> versions.merge(id, 1, Integer::sum));
            here.removeIf(id -> asked != null && !asked.equals(TITLE + spelling(id)) && !asked.equals(ID + version(id)));
            if (!here.isEmpty())
                hits.add(new Hit(deck.getDeckName(), count(deck.getCards(), here), count(deck.getCardsOutsideDeck(), here), List.copyOf(here.stream().map(this::name).collect(Collectors.toCollection(TreeSet::new)))));
        }
        List<Version> choices = new ArrayList<>();
        Map<String, List<String>> versionsOf = versions.keySet().stream().collect(Collectors.groupingBy(this::spelling));
        versionsOf.entrySet().stream().sorted(Comparator.comparing(one -> title(Collections.min(one.getValue())), String.CASE_INSENSITIVE_ORDER)).forEach(one -> {
            choices.add(new Version(TITLE + one.getKey(), title(Collections.min(one.getValue())), titles.get(one.getKey())));
            one.getValue().stream().map(id -> new Version(ID + id, versionLabel(id), versions.get(id))).sorted(Comparator.comparing(Version::label).thenComparing(Version::value)).forEach(choices::add);
        });
        return new Answer(hits, asked, choices);
    }

    private static Stream<String> cards(SwccgDeck deck) {
        return Stream.concat(deck.getCards().stream(), deck.getCardsOutsideDeck().stream());
    }

    private static int count(List<String> cards, Set<String> wanted) {
        return (int) cards.stream().filter(wanted::contains).count();
    }
}
