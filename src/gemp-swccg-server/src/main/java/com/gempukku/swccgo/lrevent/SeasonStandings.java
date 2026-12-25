package com.gempukku.swccgo.lrevent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The one win-loss table of a league (swccg-guild/work#1434). Every seat is listed, withdrawn
 * seats included, and every week counts, the final week included. Seats with the same record
 * are ordered by the event's stored random seed, as the rules call for a randomizer.
 */
public final class SeasonStandings {
    public static final String WEEK_20 = "week-20";

    private SeasonStandings() {
    }

    /** The table shown to players: all weeks. */
    public static List<Week20Pairing.Seed> rank(List<Integer> seats, List<EventPairing> pairings, long seed) {
        return rank(seats, pairings, seed, true);
    }

    /**
     * @param countFinalWeek false only when seeding the final week itself, whose games are not
     *                       played yet.
     */
    public static List<Week20Pairing.Seed> rank(List<Integer> seats, List<EventPairing> pairings, long seed,
                                                boolean countFinalWeek) {
        return rank(seats, pairings, seed, countFinalWeek, null);
    }

    /**
     * As above, with each seat's {differential, lost-pile differential} (#1433 R1). Equal records are ordered by
     * differential, then lost-pile differential, then the event's random seed, as the rules doc breaks ties.
     */
    public static List<Week20Pairing.Seed> rank(List<Integer> seats, List<EventPairing> pairings, long seed,
                                                boolean countFinalWeek, Map<Integer, int[]> scores) {
        Map<Integer, int[]> tie = scores == null ? Map.of() : scores;
        Map<Integer, int[]> table = new LinkedHashMap<>();
        if (seats != null) {
            for (Integer seatId : seats) {
                if (seatId != null)
                    table.put(seatId, new int[4]);
            }
        }
        if (pairings != null) {
            for (EventPairing pairing : pairings) {
                if (!countFinalWeek && isFinalWeek(pairing))
                    continue;
                count(table, pairing);
            }
        }
        List<Week20Pairing.Seed> seeds = new ArrayList<>();
        for (Map.Entry<Integer, int[]> entry : table.entrySet()) {
            int[] count = entry.getValue();
            seeds.add(new Week20Pairing.Seed(entry.getKey(), count[0], count[1], count[2], count[3]));
        }
        seeds.sort(Comparator.comparingInt(Week20Pairing.Seed::wins).reversed()
                .thenComparingInt(Week20Pairing.Seed::losses)
                .thenComparing(Comparator.comparingInt((Week20Pairing.Seed s) -> score(tie, s.playerId(), 0)).reversed())
                .thenComparing(Comparator.comparingInt((Week20Pairing.Seed s) -> score(tie, s.playerId(), 1)).reversed())
                .thenComparingLong(s -> tieKey(seed, s.playerId())));
        return seeds;
    }

    private static int score(Map<Integer, int[]> scores, int seatId, int column) {
        int[] values = scores.get(seatId);
        return values == null ? 0 : values[column];
    }

    public static boolean isFinalWeek(EventPairing pairing) {
        return pairing != null && WEEK_20.equals(pairing.reason());
    }

    /** A fixed pseudo-random order for one event: the same seed always gives the same order. */
    static long tieKey(long seed, int seatId) {
        long z = seed + 0x9E3779B97F4A7C15L * (seatId + 1L);
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static void count(Map<Integer, int[]> table, EventPairing pairing) {
        if (pairing == null || pairing.state() == PairingState.VOID)
            return;
        if (pairing.lightPlayerId() != null) {
            int light = pairing.lightPlayerId();
            int dark = light == pairing.playerA() ? pairing.playerB() : pairing.playerA();
            add(table, light, 2);
            add(table, dark, 3);
        }
        if (pairing.state() != PairingState.PLAYED && pairing.state() != PairingState.FORFEIT)
            return;
        if (pairing.winnerId() == null)
            return;
        int winner = pairing.winnerId();
        int loser = winner == pairing.playerA() ? pairing.playerB() : pairing.playerA();
        add(table, winner, 0);
        add(table, loser, 1);
    }

    private static void add(Map<Integer, int[]> table, int seatId, int column) {
        int[] count = table.get(seatId);
        if (count != null)
            count[column]++;
    }
}
