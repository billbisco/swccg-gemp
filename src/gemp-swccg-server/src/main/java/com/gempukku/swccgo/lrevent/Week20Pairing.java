package com.gempukku.swccgo.lrevent;

import java.util.ArrayList;
import java.util.List;

/**
 * The open week. Seeds are already ordered. Pair 1 vs 2, 3 vs 4, and so on.
 * When both need the same side, slide down to the first opponent who needs the other side.
 */
public final class Week20Pairing {
    public record Seed(int playerId, int wins, int losses, int lightGames, int darkGames) {
    }

    public record Paired(int playerA, int playerB, int lightPlayerId) {
    }

    private Week20Pairing() {
    }

    public static List<Paired> pair(List<Seed> standings) {
        if (standings == null)
            throw new IllegalArgumentException("No standings");
        List<Seed> left = new ArrayList<>(standings);
        List<Paired> paired = new ArrayList<>();
        while (left.size() >= 2) {
            Seed home = left.remove(0);
            int index = 0;
            for (int i = 0; i < left.size(); i++) {
                if (!sameSide(home, left.get(i))) {
                    index = i;
                    break;
                }
            }
            Seed away = left.remove(index);
            paired.add(new Paired(home.playerId(), away.playerId(), lightPlayer(home, away)));
        }
        return paired;
    }

    static boolean sameSide(Seed a, Seed b) {
        if (flexible(a) || flexible(b))
            return false;
        return needsLight(a) == needsLight(b);
    }

    private static boolean flexible(Seed seed) {
        return seed.lightGames() == seed.darkGames();
    }

    private static boolean needsLight(Seed seed) {
        return seed.lightGames() < seed.darkGames();
    }

    private static int lightPlayer(Seed home, Seed away) {
        boolean homeLight = needsLight(home);
        boolean awayLight = needsLight(away);
        if (homeLight && !awayLight)
            return home.playerId();
        if (awayLight && !homeLight)
            return away.playerId();
        if (homeLight)
            return home.playerId();
        if (awayLight)
            return away.playerId();
        return Math.min(home.playerId(), away.playerId());
    }
}
