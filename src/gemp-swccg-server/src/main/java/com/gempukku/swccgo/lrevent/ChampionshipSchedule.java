package com.gempukku.swccgo.lrevent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Players Championship round robin, one game a week, for any field of 2 to 20 (swccg-guild/work#1430).
 * <p>
 * Rules doc: with fewer than 21 entrants the season is shortened by 20 - N weeks, so it lasts N weeks,
 * one Series week at a time, starting with Series 5 down to Series 1 and cycling back to Series 5.
 * An even field plays N - 1 round-robin weeks and then the final (standings) week, which is the last
 * week of the season. An odd field plays N round-robin weeks with one bye a week and has no final week.
 */
public final class ChampionshipSchedule {
    public static final int FULL_FIELD = 20;
    public static final List<String> FORMATS = List.of(
            "premiere_cc_m",
            "premiere_ejp",
            "premiere_ds2",
            "classic_no_virtual",
            "premiere_reflections_gold");

    public record Game(int playerA, int playerB, int lightPlayerId, int roundIndex, int formatIndex) {
    }

    private ChampionshipSchedule() {
    }

    /** An even field ends with the final (standings) week; an odd field does not. */
    public static boolean hasOpenWeek(int players) {
        requireField(players);
        return players % 2 == 0;
    }

    /** Round-robin weeks a field plays: N - 1 for an even field, N (one bye each) for an odd one. */
    public static int roundRobinWeeks(int players) {
        requireField(players);
        return players % 2 == 0 ? players - 1 : players;
    }

    /**
     * Calendar weeks of each Series. Four each for 20 players; the season loses 20 - N weeks,
     * Series 5 first, then 4, 3, 2, 1, and back to 5. The sum is N.
     */
    public static int[] calendarWeeks(int players) {
        requireField(players);
        int[] weeks = {4, 4, 4, 4, 4};
        int drops = FULL_FIELD - players;
        int series = weeks.length - 1;
        while (drops > 0) {
            if (weeks[series] > 0) {
                weeks[series]--;
                drops--;
            }
            series = series == 0 ? weeks.length - 1 : series - 1;
        }
        return weeks;
    }

    /**
     * Round-robin weeks in each Series. The same as {@link #calendarWeeks(int)}, except that an even
     * field keeps the season's last week (in the last Series that has weeks) for the final week.
     */
    public static int[] formatWeeks(int players) {
        int[] weeks = calendarWeeks(players);
        if (hasOpenWeek(players)) {
            for (int series = weeks.length - 1; series >= 0; series--) {
                if (weeks[series] > 0) {
                    weeks[series]--;
                    break;
                }
            }
        }
        int sum = 0;
        for (int week : weeks)
            sum += week;
        if (sum != roundRobinWeeks(players))
            throw new IllegalStateException("Season weeks " + sum);
        return weeks;
    }

    public static List<Game> schedule(List<Integer> players) {
        return schedule(players, null);
    }

    /**
     * The round robin. With a seed (the event's stored seed) the order of opponents is shuffled, so the
     * schedule is random but can be rebuilt; without one the players keep the order given.
     */
    public static List<Game> schedule(List<Integer> players, Long seed) {
        if (players == null)
            throw new IllegalArgumentException("No players");
        int n = players.size();
        requireField(n);
        List<Integer> order = new ArrayList<>(players);
        if (seed != null)
            java.util.Collections.shuffle(order, new java.util.Random(seed));
        List<List<int[]>> rounds = circle(order);
        int[] formats = formatWeeks(n);
        Map<Integer, Integer> lightGames = new HashMap<>();
        for (int player : players)
            lightGames.put(player, 0);
        List<Seat> seats = new ArrayList<>();
        int round = 0;
        for (int format = 0; format < formats.length; format++) {
            for (int week = 0; week < formats[format]; week++) {
                for (int[] pair : rounds.get(round)) {
                    int light = round % 2 == 0 ? pair[0] : pair[1];
                    seats.add(new Seat(pair[0], pair[1], light, round, format));
                    lightGames.merge(light, 1, Integer::sum);
                }
                round++;
            }
        }
        if (round != rounds.size())
            throw new IllegalStateException("Rounds " + round);
        balance(seats, lightGames, n);
        List<Game> games = new ArrayList<>();
        for (Seat seat : seats)
            games.add(new Game(seat.playerA, seat.playerB, seat.light, seat.round, seat.format));
        return games;
    }

    /** Each player ends on 9 or 10 Light games in a 19-game season, and the same split for a shorter one. */
    private static void balance(List<Seat> seats, Map<Integer, Integer> lightGames, int players) {
        int gamesEach = players - 1;
        int high = (gamesEach + 1) / 2;
        int low = gamesEach / 2;
        boolean moved = true;
        while (moved) {
            moved = false;
            for (Seat seat : seats) {
                int dark = other(seat);
                int lightCount = lightGames.getOrDefault(seat.light, 0);
                int darkCount = lightGames.getOrDefault(dark, 0);
                if (lightCount >= high && darkCount < low) {
                    lightGames.put(seat.light, lightCount - 1);
                    lightGames.put(dark, darkCount + 1);
                    seat.light = dark;
                    moved = true;
                }
            }
        }
        for (int pass = 0; pass < players * players && !within(lightGames, low, high); pass++) {
            Integer start = firstOver(lightGames, high);
            boolean anyUnder = firstUnder(lightGames, low) != null;
            if (start == null && anyUnder)
                start = firstAtLeast(lightGames, high);
            if (start == null || !flipPath(seats, lightGames, start, anyUnder ? low : high))
                return;
        }
    }

    private static boolean within(Map<Integer, Integer> lightGames, int low, int high) {
        for (int count : lightGames.values()) {
            if (count < low || count > high)
                return false;
        }
        return true;
    }

    private static Integer firstOver(Map<Integer, Integer> lightGames, int high) {
        for (Map.Entry<Integer, Integer> entry : lightGames.entrySet()) {
            if (entry.getValue() > high)
                return entry.getKey();
        }
        return null;
    }

    private static Integer firstUnder(Map<Integer, Integer> lightGames, int low) {
        for (Map.Entry<Integer, Integer> entry : lightGames.entrySet()) {
            if (entry.getValue() < low)
                return entry.getKey();
        }
        return null;
    }

    private static Integer firstAtLeast(Map<Integer, Integer> lightGames, int high) {
        for (Map.Entry<Integer, Integer> entry : lightGames.entrySet()) {
            if (entry.getValue() >= high)
                return entry.getKey();
        }
        return null;
    }

    /** Turn Light seats along a path so the heavy end loses one and the light end gains one. */
    private static boolean flipPath(List<Seat> seats, Map<Integer, Integer> lightGames, int start, int wantBelow) {
        Map<Integer, List<Integer>> byLight = new HashMap<>();
        for (int index = 0; index < seats.size(); index++)
            byLight.computeIfAbsent(seats.get(index).light, id -> new ArrayList<>()).add(index);
        Map<Integer, Integer> previousSeat = new HashMap<>();
        previousSeat.put(start, -1);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        Integer found = null;
        while (!queue.isEmpty() && found == null) {
            int player = queue.removeFirst();
            for (int index : byLight.getOrDefault(player, List.of())) {
                Seat seat = seats.get(index);
                int opponent = other(seat);
                if (previousSeat.containsKey(opponent))
                    continue;
                previousSeat.put(opponent, index);
                if (lightGames.getOrDefault(opponent, 0) < wantBelow) {
                    found = opponent;
                    break;
                }
                queue.add(opponent);
            }
        }
        if (found == null)
            return false;
        int node = found;
        while (node != start) {
            Seat seat = seats.get(previousSeat.get(node));
            int wasLight = seat.light;
            int wasDark = other(seat);
            lightGames.put(wasLight, lightGames.get(wasLight) - 1);
            lightGames.put(wasDark, lightGames.get(wasDark) + 1);
            seat.light = wasDark;
            node = wasLight;
        }
        return true;
    }

    private static int other(Seat seat) {
        return seat.light == seat.playerA ? seat.playerB : seat.playerA;
    }

    private static void requireField(int players) {
        if (players < 2 || players > FULL_FIELD)
            throw new IllegalArgumentException("The Championship holds 2 to 20 players");
    }

    /**
     * Fix the first seat and rotate the rest. An odd field adds an empty seat: whoever faces it
     * has the bye that week, so each player sits out exactly once.
     */
    private static List<List<int[]>> circle(List<Integer> players) {
        List<Integer> ring = new ArrayList<>(players);
        if (ring.size() % 2 != 0)
            ring.add(null);
        int n = ring.size();
        List<List<int[]>> rounds = new ArrayList<>();
        for (int round = 0; round < n - 1; round++) {
            List<int[]> games = new ArrayList<>();
            for (int i = 0; i < n / 2; i++) {
                Integer a = ring.get(i);
                Integer b = ring.get(n - 1 - i);
                if (a != null && b != null)
                    games.add(new int[]{a, b});
            }
            rounds.add(games);
            ring.add(1, ring.remove(n - 1));
        }
        return rounds;
    }

    private static final class Seat {
        private final int playerA;
        private final int playerB;
        private int light;
        private final int round;
        private final int format;

        private Seat(int playerA, int playerB, int light, int round, int format) {
            this.playerA = playerA;
            this.playerB = playerB;
            this.light = light;
            this.round = round;
            this.format = format;
        }
    }
}
