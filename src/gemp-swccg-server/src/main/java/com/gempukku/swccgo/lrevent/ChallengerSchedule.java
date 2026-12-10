package com.gempukku.swccgo.lrevent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One Challenger format. Whoever entered plays one game a week for up to four weeks.
 * An odd field gives one player a bye each week. Opponents are not repeated.
 */
public final class ChallengerSchedule {
    public static final int WEEKS = 4;
    private static final int BYE = -1;

    public record Game(int playerA, int playerB, int lightPlayerId) {
    }

    private ChallengerSchedule() {
    }

    public static List<List<Game>> weeks(List<Integer> players) {
        return weeks(players, WEEKS);
    }

    public static List<List<Game>> weeks(List<Integer> players, int weekCount) {
        if (players == null)
            throw new IllegalArgumentException("No players");
        if (weekCount < 1)
            throw new IllegalArgumentException("No weeks");
        List<List<Game>> result = new ArrayList<>();
        for (int i = 0; i < weekCount; i++)
            result.add(new ArrayList<>());
        if (players.size() < 2)
            return result;
        List<Integer> ring = new ArrayList<>(players);
        if (ring.size() % 2 != 0)
            ring.add(BYE);
        int n = ring.size();
        int rounds = Math.min(weekCount, n - 1);
        Map<Integer, int[]> sides = new HashMap<>();
        for (int round = 0; round < rounds; round++) {
            for (int i = 0; i < n / 2; i++) {
                int a = ring.get(i);
                int b = ring.get(n - 1 - i);
                if (a == BYE || b == BYE)
                    continue;
                int light = lightSeat(a, b, sides);
                int dark = light == a ? b : a;
                bump(sides, light, dark);
                result.get(round).add(new Game(a, b, light));
            }
            ring.add(1, ring.remove(n - 1));
        }
        return result;
    }

    private static int lightSeat(int a, int b, Map<Integer, int[]> sides) {
        int aLight = sides.computeIfAbsent(a, id -> new int[2])[0];
        int bLight = sides.computeIfAbsent(b, id -> new int[2])[0];
        if (aLight != bLight)
            return aLight < bLight ? a : b;
        return Math.min(a, b);
    }

    private static void bump(Map<Integer, int[]> sides, int light, int dark) {
        sides.computeIfAbsent(light, id -> new int[2])[0]++;
        sides.computeIfAbsent(dark, id -> new int[2])[1]++;
    }
}
