package com.gempukku.swccgo.odds;

import org.junit.Test;

import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Computer against computer, for the shape of the game: who wins, how long it takes and what takes the Force. A few games
 * every time; for tuning the decks ODDS_GAMES=1000.
 */
public class OddsBalanceTests {
    private static final int GAMES = Integer.parseInt(System.getenv().getOrDefault("ODDS_GAMES", "6"));

    @Test
    public void howTheSidesFare() {
        Map<String, Integer> causes = new TreeMap<>();
        long turns = 0, decisions = 0, light = 0, drains = 0, inserts = 0, pops = 0, lost = 0, missing = 0, planted = 0, mines = 0, popSize = 0, longest = 0, margin = 0, shots = 0, deployed = 0, drawn = 0;
        for (int i = 0; i < GAMES; i++) {
            OddsGame game = new OddsGame(1000L * i + 7);
            game.playOut();
            assertNotNull(game.table.getWinner());
            light += OddsGame.LIGHT.equals(game.table.getWinner()) ? 1 : 0;
            causes.merge(game.table.getCause(), 1, Integer::sum);
            turns += game.table.getTurn();
            longest = Math.max(longest, game.table.getTurn());
            decisions += game.decisions;
            for (String seat : new String[]{OddsGame.LIGHT, OddsGame.DARK}) {
                drains += game.table.getLost(seat, "drain");
                inserts += game.table.getLost(seat, "insert");
            }
            for (var event : game.table.getEvents()) {
                pops += event.getType().equals("insert") ? 1 : 0;
                popSize += event.getType().equals("insert") ? ((Number) event.getExtra().get("amount")).intValue() : 0;
                planted += event.getType().equals("insertIn") ? 1 : 0;
                mines += event.getType().equals("explode") && event.getExtra().containsKey("mine") ? 1 : 0;
                lost += event.getType().equals("characterLost") ? 1 : 0;
                missing += event.getType().equals("missing") ? 1 : 0;
                shots += event.getType().equals("fire") ? 1 : 0;
                deployed += event.getType().equals("deploy") ? 1 : 0;
                drawn += event.getType().equals("drawCard") ? 1 : 0;
            }
            margin += Math.abs(game.life(OddsGame.LIGHT) - game.life(OddsGame.DARK));
        }
        System.out.println(String.format(Locale.ROOT, "Never Tell Me The Odds, %d games: Light wins %.1f%%; turns %.1f (longest %d); decisions %.0f; Force lost to drains %.1f, to inserts %.1f; "
                        + "inserts played %.2f, came up %.2f for %.1f Force each; mines exploded %.2f; characters lost %.2f, missing %.2f; shots %.2f; deployed %.1f; cards drawn %.1f; Life Force apart at the end %.1f; ended by %s",
                GAMES, 100.0 * light / GAMES, (double) turns / GAMES, longest, (double) decisions / GAMES, (double) drains / GAMES, (double) inserts / GAMES, (double) planted / GAMES, (double) pops / GAMES, pops == 0 ? 0 : (double) popSize / pops, (double) mines / GAMES,
                (double) lost / GAMES, (double) missing / GAMES, (double) shots / GAMES, (double) deployed / GAMES, (double) drawn / GAMES, (double) margin / GAMES, causes));
        assertTrue(turns > 0);
    }

    @Test
    public void carefulAgainstCareless() {
        int careful = 0, played = 0, per = Math.max(2, GAMES / 2);
        for (int i = 0; i < per; i++)
            for (boolean lightCareful : new boolean[]{true, false}) {
                OddsGame game = new OddsGame(500L * i + 3, lightCareful, !lightCareful, false);
                game.playOut();
                careful += OddsGame.LIGHT.equals(game.table.getWinner()) == lightCareful ? 1 : 0;
                played++;
            }
        System.out.println("Whoever plays around the insert wins " + 100.0 * careful / played + "% of " + played);
        assertTrue(played > 0);
    }

    @Test
    public void randomAnswersPlayToTheEnd() {
        for (int i = 0; i < Math.max(6, GAMES / 10); i++) {
            OddsGame game = new OddsGame(31L * i + 1);
            game.playRandomly(new Random(i));
            assertNotNull(game.table.getWinner());
            assertEquals(0, game.life(game.table.getOther(game.side(game.table.getWinner())).getSeat()) > 0 && !"time".equals(game.table.getCause()) ? 1 : 0);
        }
    }
}
