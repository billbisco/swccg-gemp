package com.gempukku.swccgo.tournament;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * How a tournament that a player has made went: its standings and its games, without decks. One that is over is kept this way, as JSON beside those that are
 * running. There the players are the numbers of their accounts and not their names, so it always shows the name of today, and a closed account leaves
 * none behind.
 */
public class MadeEventResult {
    /** Another one than {@link PlayerMadeEventState} has: a server never takes this for a tournament that goes on. */
    static final int VERSION = 100;
    /** What the ids of the kept ones start with. */
    public static final String KEPT = "done:";
    private static final Gson GSON = new Gson();

    public static class Standing {
        public String player;
        public int standing;
        public int points;
        public int gamesPlayed;
        public int differential;
        public int lostPile;
        public boolean dropped;
    }

    public static class Game {
        public int round;
        /** For a bye the one who had it. */
        public String dark;
        /** {@code null} for a bye. */
        public String light;
        /** {@code null} while it is played, or when it was never finished. */
        public String winner;
        public String winReason;
        public long finished;
    }

    int v = VERSION;
    public String id;
    public String name;
    public String format;
    public String options;
    public boolean elimination;
    public boolean over;
    public long started;
    public long finished;
    public int round;
    public List<Standing> standings = new ArrayList<>();
    public List<Game> games = new ArrayList<>();

    /** The same with other names. A name without an account stays out. */
    MadeEventResult named(Function<String, String> name, String without) {
        MadeEventResult copy = GSON.fromJson(GSON.toJson(this), MadeEventResult.class);
        Map<String, String> known = new HashMap<>();
        Function<String, String> now = player -> player == null ? null : known.computeIfAbsent(player, key -> {
            String found = name.apply(key);
            return found == null ? without : found;
        });
        copy.standings.forEach(row -> row.player = now.apply(row.player));
        copy.games.forEach(game -> {
            game.dark = now.apply(game.dark);
            game.light = now.apply(game.light);
            game.winner = now.apply(game.winner);
        });
        return copy;
    }

    /** @param account the number of a player's account, or {@code null} */
    String toJson(Function<String, Integer> account) {
        int[] unknown = {0};
        return PlayerMadeEventState.ascii(GSON.toJson(named(player -> {
            Integer number = account.apply(player);
            return number == null ? "?" + ++unknown[0] : String.valueOf(number);
        }, "?")));
    }

    /**
     * @param name the name of an account today, or {@code null}
     * @return {@code null} when it can't be read
     */
    public static MadeEventResult fromJson(String json, Function<Integer, String> name) {
        try {
            MadeEventResult result = GSON.fromJson(json, MadeEventResult.class);
            if (result == null || result.v != VERSION)
                return null;
            int[] unknown = {0};
            return result.named(number -> {
                String now = number.matches("\\d{1,9}") ? name.apply(Integer.valueOf(number)) : null;
                return now != null ? now : "Former player " + ++unknown[0];
            }, "");
        } catch (JsonParseException exp) {
            return null;
        }
    }
}
