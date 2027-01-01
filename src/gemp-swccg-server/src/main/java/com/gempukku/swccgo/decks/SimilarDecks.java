package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.decks.DeckFinder.Found;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Which decks are closest to one deck, by the numbers of the card titles that the finder has in memory anyway. No cards are read for it, and
 * nothing is kept: the deck in question can be a player's own.
 * <p>
 * A title counts by how few decks of its side have it, so a card that everybody plays says next to nothing. What a deck starts with counts more
 * than any other card. The result is the part that two decks have in common of all that is in either of them.
 */
final class SimilarDecks {
    /** An Objective or a starting location counts as much as this many other cards that are as rare. */
    static final int START = 4;

    private record Close(Found deck, double part) {
    }

    private SimilarDecks() {
    }

    /**
     * @param named   how many titles have a number
     * @param startOf the number of the title that a deck starts with, or -1
     * @return the closest first; the same cards by the same player are there once, as in the first of the decks
     */
    static List<Found> closest(Found to, List<Found> all, int named, java.util.function.ToIntFunction<Found> startOf, int most) {
        if (to.side() == null || to.titles().length == 0)
            return List.of();
        List<Found> decks = new ArrayList<>();
        int[] have = new int[named];
        for (Found deck : all)
            if (deck.side() == to.side() && !deck.id().equals(to.id())) {
                decks.add(deck);
                for (char title : deck.titles())
                    have[title]++;
            }
        double[] worth = new double[named];
        for (int i = 0; i < named; i++)
            worth[i] = Math.log((decks.size() + 1.0) / Math.max(1, have[i]));
        boolean[] mine = new boolean[named];
        double own = 0;
        for (char title : to.titles()) {
            mine[title] = true;
            own += worth[title];
        }
        int start = startOf.applyAsInt(to);
        List<Close> close = new ArrayList<>();
        for (Found deck : decks) {
            double shared = 0, theirs = 0;
            for (char title : deck.titles()) {
                theirs += worth[title];
                if (mine[title])
                    shared += worth[title];
            }
            int theirStart = startOf.applyAsInt(deck);
            // Without an Objective GEMP can't tell what a player's own deck starts with: whatever the other one starts with, if it is there
            int ourStart = start >= 0 ? start : theirStart >= 0 && mine[theirStart] ? theirStart : -1;
            double either = own + theirs - shared;
            if (ourStart >= 0)
                either += (START - 1) * worth[ourStart];
            if (theirStart >= 0 && theirStart == ourStart)
                shared += (START - 1) * worth[theirStart];
            else if (theirStart >= 0)
                either += (START - 1) * worth[theirStart];
            if (shared > 0)
                close.add(new Close(deck, shared / either));
        }
        // Stable: of decks that are equally close, the latest comes first
        close.sort((a, b) -> Double.compare(b.part(), a.part()));
        List<Found> best = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Close one : close) {
            if (best.size() == most)
                break;
            if (seen.add(one.deck().player() + Arrays.toString(one.deck().titles())))
                best.add(one.deck());
        }
        return best;
    }
}
