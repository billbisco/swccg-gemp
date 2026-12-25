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
    /** Playoff games carry "playoff:" and the first place their tie decides (#1434 R2). */
    public static final String PLAYOFF = "playoff:";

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
                if (isPlayoff(pairing))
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

    /** A tie-break playoff game: it orders a tied group and is not part of the season record. */
    public static boolean isPlayoff(EventPairing pairing) {
        return pairing != null && pairing.reason() != null && pairing.reason().startsWith(PLAYOFF);
    }

    /** The first place a playoff game's tie decides, or -1. */
    public static int playoffPlace(EventPairing pairing) {
        if (!isPlayoff(pairing))
            return -1;
        try {
            return Integer.parseInt(pairing.reason().substring(PLAYOFF.length()));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    /**
     * Orders each tied group that played playoffs by its playoff games (rules doc): playoff wins, then the playoff
     * games' differential, then their lost-pile differential, then the event's randomizer. Groups still playing
     * keep the season order. {@code playoffScores} holds each seat's {differential, lost-pile} from playoff games.
     */
    public static List<Week20Pairing.Seed> applyPlayoffs(List<Week20Pairing.Seed> ranked, List<EventPairing> pairings,
                                                          Map<Integer, int[]> playoffScores, long seed) {
        Map<Integer, List<EventPairing>> byPlace = new LinkedHashMap<>();
        if (pairings != null) {
            for (EventPairing pairing : pairings) {
                int place = playoffPlace(pairing);
                if (place > 0 && pairing.state() != PairingState.VOID)
                    byPlace.computeIfAbsent(place, p -> new ArrayList<>()).add(pairing);
            }
        }
        List<Week20Pairing.Seed> result = new ArrayList<>(ranked);
        Map<Integer, int[]> tie = playoffScores == null ? Map.of() : playoffScores;
        for (Map.Entry<Integer, List<EventPairing>> group : byPlace.entrySet()) {
            boolean done = true;
            Map<Integer, Integer> wins = new LinkedHashMap<>();
            for (EventPairing game : group.getValue()) {
                wins.putIfAbsent(game.playerA(), 0);
                wins.putIfAbsent(game.playerB(), 0);
                if (game.state() == PairingState.PLAYED || game.state() == PairingState.FORFEIT) {
                    if (game.winnerId() != null)
                        wins.merge(game.winnerId(), 1, Integer::sum);
                } else {
                    done = false;
                }
            }
            if (!done)
                continue;
            List<Integer> slots = new ArrayList<>();
            List<Week20Pairing.Seed> members = new ArrayList<>();
            for (int i = 0; i < result.size(); i++) {
                if (wins.containsKey(result.get(i).playerId())) {
                    slots.add(i);
                    members.add(result.get(i));
                }
            }
            members.sort(Comparator.comparingInt((Week20Pairing.Seed s) -> wins.getOrDefault(s.playerId(), 0)).reversed()
                    .thenComparing(Comparator.comparingInt((Week20Pairing.Seed s) -> score(tie, s.playerId(), 0)).reversed())
                    .thenComparing(Comparator.comparingInt((Week20Pairing.Seed s) -> score(tie, s.playerId(), 1)).reversed())
                    .thenComparingLong(s -> tieKey(seed, s.playerId())));
            for (int i = 0; i < slots.size(); i++)
                result.set(slots.get(i), members.get(i));
        }
        return result;
    }

    /**
     * The tied groups whose order matters (#1434 R2): seats with the same record that share any of the top three
     * places, or, when {@code relegated} &gt; 0, that straddle the line above the bottom {@code relegated} places.
     * Only seats in {@code active} play; places are counted over the whole table. Each group lists seat ids in
     * table order; the map key is the first place (1-based) the group covers.
     */
    public static Map<Integer, List<Integer>> tiesThatMatter(List<Week20Pairing.Seed> ranked, java.util.Set<Integer> active,
                                                             int relegated) {
        Map<Integer, List<Integer>> groups = new LinkedHashMap<>();
        int n = ranked.size();
        int i = 0;
        while (i < n) {
            int j = i;
            while (j + 1 < n && ranked.get(j + 1).wins() == ranked.get(i).wins()
                    && ranked.get(j + 1).losses() == ranked.get(i).losses())
                j++;
            List<Integer> playing = new ArrayList<>();
            for (int k = i; k <= j; k++) {
                if (active.contains(ranked.get(k).playerId()))
                    playing.add(ranked.get(k).playerId());
            }
            int firstPlace = i + 1;
            int lastPlace = j + 1;
            boolean top = firstPlace <= 3;
            int line = n - relegated; // the last safe place
            boolean straddles = relegated > 0 && line >= 1 && firstPlace <= line && lastPlace > line;
            if (playing.size() >= 2 && (top || straddles))
                groups.put(firstPlace, playing);
            i = j + 1;
        }
        return groups;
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
