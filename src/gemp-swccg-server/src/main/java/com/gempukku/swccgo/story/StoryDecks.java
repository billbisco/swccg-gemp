package com.gempukku.swccgo.story;

import com.gempukku.swccgo.logic.story.StoryScenario;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The decks of a story campaign's games: the player's own with what a game needs lent, and an enemy's of the same size. */
public final class StoryDecks {
    /** The smallest deck, and the one a campaign starts with; each Force Link lets it grow by a card, up to the largest. */
    public static final int SIZE = 25;
    public static final int LARGEST = 60;
    public static final int SLOTS = 3;

    private StoryDecks() {
    }

    static int size(Map<String, Integer> deck) {
        return deck.values().stream().mapToInt(Integer::intValue).sum();
    }

    static SwccgDeck toDeck(String name, Map<String, Integer> cards) {
        SwccgDeck deck = new SwccgDeck(name);
        cards.forEach((card, copies) -> {
            for (int i = 0; i < copies; i++)
                deck.addCard(card);
        });
        return deck;
    }

    /** How many copies of each card this side needs at the start of a game (on the table and in the opening hand). */
    static Map<String, Integer> needed(StoryScenario scenario, String side, List<String> essential) {
        Map<String, Integer> needed = new LinkedHashMap<>();
        for (StoryScenario.Site site : scenario.sites)
            if (site.side.equals(side))
                needed.merge(site.card, 1, Integer::sum);
        for (StoryScenario.Placement placement : scenario.start) {
            if (placement.side.equals(side)) {
                needed.merge(placement.card, 1, Integer::sum);
                placement.with.forEach(card -> needed.merge(card, 1, Integer::sum));
            }
        }
        scenario.hands.getOrDefault(side, List.of()).forEach(card -> needed.merge(card, 1, Integer::sum));
        if (scenario.ship != null && scenario.ship.side.equals(side))
            needed.merge(scenario.ship.card, 1, Integer::sum);
        if (essential != null)
            essential.forEach(card -> needed.putIfAbsent(card, 1));
        return needed;
    }

    /** A card lent for one game. */
    public record Loan(String card, int copies) {
    }

    /** Puts what a game needs into the deck, on top of its own cards. @return what was lent */
    static List<Loan> lend(Map<String, Integer> deck, Map<String, Integer> needed) {
        List<Loan> loans = new ArrayList<>();
        needed.forEach((card, copies) -> {
            int more = copies - deck.getOrDefault(card, 0);
            if (more > 0) {
                deck.put(card, copies);
                loans.add(new Loan(card, more));
            }
        });
        return loans;
    }

    /** "1_194*2", "7_201": card, copies. */
    static Map<String, Integer> read(List<String> cards) {
        Map<String, Integer> deck = new LinkedHashMap<>();
        for (String one : cards) {
            String[] parts = one.split("\\*");
            deck.merge(parts[0], parts.length > 1 ? Integer.parseInt(parts[1]) : 1, Integer::sum);
        }
        return deck;
    }

    /** An enemy's deck of this size: what the game needs, then the cards of the list from the top until it is full. */
    static Map<String, Integer> sized(List<String> cards, Map<String, Integer> needed, int size) {
        Map<String, Integer> deck = new LinkedHashMap<>(needed), spare = new LinkedHashMap<>(needed);
        int room = size - size(deck);
        for (int round = 0; room > 0 && round < 10; round++) {
            for (String one : cards) {
                String[] parts = one.split("\\*");
                for (int i = parts.length > 1 ? Integer.parseInt(parts[1]) : 1; i > 0 && room > 0; i--) {
                    // a card the game needs is one of the list's
                    if (spare.getOrDefault(parts[0], 0) > 0) {
                        spare.merge(parts[0], -1, Integer::sum);
                        continue;
                    }
                    deck.merge(parts[0], 1, Integer::sum);
                    room--;
                }
            }
        }
        return deck;
    }

    static List<String> swapped(List<String> cards, List<String> swaps) {
        List<String> result = new ArrayList<>();
        read(cards).forEach((card, copies) -> {
            for (int i = 0; i < copies; i++)
                result.add(card);
        });
        for (String swap : swaps) {
            String[] parts = swap.split(">");
            int at = result.indexOf(parts[0]);
            if (at < 0)
                throw new IllegalArgumentException("There is no " + parts[0] + " in the deck");
            result.set(at, parts[1]);
        }
        return result;
    }
}
