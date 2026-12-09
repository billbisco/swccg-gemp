package com.gempukku.swccgo.lrevent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Wins, then losses, then player id. Week-20 games are not counted here. */
public final class SeasonStandings {
    public static final String WEEK_20 = "week-20";

    private SeasonStandings() {
    }

    public static List<Week20Pairing.Seed> rank(List<Integer> players, List<EventPairing> pairings) {
        Map<Integer, int[]> table = new LinkedHashMap<>();
        if (players != null) {
            for (Integer playerId : players) {
                if (playerId != null)
                    table.put(playerId, new int[4]);
            }
        }
        if (pairings != null) {
            for (EventPairing pairing : pairings)
                count(table, pairing);
        }
        List<Week20Pairing.Seed> seeds = new ArrayList<>();
        for (Map.Entry<Integer, int[]> entry : table.entrySet()) {
            int[] count = entry.getValue();
            seeds.add(new Week20Pairing.Seed(entry.getKey(), count[0], count[1], count[2], count[3]));
        }
        seeds.sort(Comparator.comparingInt(Week20Pairing.Seed::wins).reversed()
                .thenComparingInt(Week20Pairing.Seed::losses)
                .thenComparingInt(Week20Pairing.Seed::playerId));
        return seeds;
    }

    private static void count(Map<Integer, int[]> table, EventPairing pairing) {
        if (pairing == null || pairing.state() == PairingState.VOID || WEEK_20.equals(pairing.reason()))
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

    private static void add(Map<Integer, int[]> table, int playerId, int column) {
        int[] count = table.get(playerId);
        if (count != null)
            count[column]++;
    }
}
