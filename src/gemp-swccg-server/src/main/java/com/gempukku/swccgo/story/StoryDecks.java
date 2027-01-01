package com.gempukku.swccgo.story;

import com.gempukku.swccgo.logic.story.StoryScenario;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The decks of a story campaign's games: the book's decks with a game's changes, or the player's own with what it lacks lent. */
public final class StoryDecks {
    public static final int SIZE = 60;

    private StoryDecks() {
    }

    static Map<String, Integer> swapped(Map<String, Integer> deck, List<String> swaps) {
        Map<String, Integer> result = new LinkedHashMap<>(deck);
        if (swaps != null) {
            for (String swap : swaps) {
                String[] cards = swap.split(">");
                remove(result, cards[0]);
                result.merge(cards[1], 1, Integer::sum);
            }
        }
        return result;
    }

    private static void remove(Map<String, Integer> deck, String card) {
        Integer copies = deck.get(card);
        if (copies == null)
            throw new IllegalArgumentException("There is no " + card + " in the deck");
        if (copies == 1)
            deck.remove(card);
        else
            deck.put(card, copies - 1);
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

    /** A card lent for one game, and the card that made room for it. */
    public record Loan(String card, String instead) {
    }

    /**
     * Puts what a game needs into the deck, in place of its last cards that the game does not need.
     * @param isObjective Objectives are never taken out
     * @return what was lent
     */
    static List<Loan> lend(Map<String, Integer> deck, Map<String, Integer> needed, java.util.function.Predicate<String> isObjective) {
        List<Loan> loans = new ArrayList<>();
        for (Map.Entry<String, Integer> need : needed.entrySet()) {
            while (deck.getOrDefault(need.getKey(), 0) < need.getValue()) {
                List<String> cards = new ArrayList<>(deck.keySet());
                String instead = null;
                for (int i = cards.size() - 1; i >= 0 && instead == null; i--) {
                    String card = cards.get(i);
                    if (deck.get(card) > needed.getOrDefault(card, 0) && !isObjective.test(card))
                        instead = card;
                }
                if (instead == null)
                    throw new IllegalStateException("No room in the deck for " + need.getKey());
                remove(deck, instead);
                deck.merge(need.getKey(), 1, Integer::sum);
                loans.add(new Loan(need.getKey(), instead));
            }
        }
        return loans;
    }
}
