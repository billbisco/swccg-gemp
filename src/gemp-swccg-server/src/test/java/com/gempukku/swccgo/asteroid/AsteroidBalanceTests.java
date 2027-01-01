package com.gempukku.swccgo.asteroid;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.common.Side;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.assertTrue;

/**
 * Computer against computer, for the balance of the ships. Every pairing is played now and then; for tuning the decks and
 * for odds.json: ASTEROID_GAMES=1000.
 */
public class AsteroidBalanceTests {
    private static final int GAMES = Integer.parseInt(System.getenv().getOrDefault("ASTEROID_GAMES", "4"));

    @Test
    public void howTheShipsFare() {
        Map<String, Map<String, Double>> odds = new TreeMap<>();
        Map<String, Integer> causes = new TreeMap<>(), coreCauses = new TreeMap<>();
        StringBuilder out = new StringBuilder();
        long turns = 0, decisions = 0, games = 0, darkFirstWins = 0, core = 0, early = 0;
        for (AsteroidShips.Entry light : AsteroidShips.get().all()) {
            if (light.getSide() != Side.LIGHT)
                continue;
            out.append(String.format(Locale.ROOT, "%-8s", light.getId()));
            for (AsteroidShips.Entry dark : AsteroidShips.get().opponentsOf(light)) {
                int wins = 0;
                for (int i = 0; i < GAMES; i++) {
                    Dogfight game = new Dogfight(light.getId(), dark.getId(), 1000L * i + 7);
                    game.playOut();
                    wins += Dogfight.LIGHT.equals(game.table.getWinner()) ? 1 : 0;
                    causes.merge(game.table.getCause(), 1, Integer::sum);
                    if (!dark.isUnderdog()) {
                        coreCauses.merge(game.table.getCause(), 1, Integer::sum);
                        turns += game.table.getTurn();
                        decisions += game.decisions;
                        early += game.table.getTurn() <= 2 ? 1 : 0;
                        core++;
                    }
                    games++;
                }
                double percent = Math.round(1000.0 * wins / GAMES) / 10.0;
                odds.computeIfAbsent(light.getId(), id -> new TreeMap<>()).put(dark.getId(), percent);
                odds.computeIfAbsent(dark.getId(), id -> new TreeMap<>()).put(light.getId(), Math.round(1000 - 10 * percent) / 10.0);
                out.append(String.format(Locale.ROOT, " %s %.1f", dark.getId(), percent));
            }
            out.append('\n');
        }
        System.out.println(out + "ended by " + causes + "; without underdogs " + coreCauses + ", turns " + (double) turns / core + ", over in the first round "
                + 100.0 * early / core + "%, decisions " + (double) decisions / core);
        if (GAMES >= 100)
            System.out.println("odds.json " + JSON.toJSONString(Map.of("1", odds)));
        assertTrue(games > 0);
    }

    @Test
    public void whoeverTracksWinsMoreOften() {
        int tracking = 0, played = 0, per = Math.max(2, GAMES / 4);
        for (AsteroidShips.Entry light : AsteroidShips.get().all()) {
            if (light.getSide() != Side.LIGHT)
                continue;
            for (AsteroidShips.Entry dark : AsteroidShips.get().opponentsOf(light)) {
                if (dark.isUnderdog())
                    continue;
                for (int i = 0; i < per; i++)
                    for (boolean lightTracks : new boolean[]{true, false}) {
                        Dogfight game = new Dogfight(light.getId(), dark.getId(), 500L * i + 3, lightTracks, !lightTracks, false);
                        game.playOut();
                        tracking += Dogfight.LIGHT.equals(game.table.getWinner()) == lightTracks ? 1 : 0;
                        played++;
                    }
            }
        }
        System.out.println("whoever tracks wins " + 100.0 * tracking / played + "% of " + played);
        if (GAMES >= 100)
            assertTrue(tracking > 0.5 * played);
    }
}
