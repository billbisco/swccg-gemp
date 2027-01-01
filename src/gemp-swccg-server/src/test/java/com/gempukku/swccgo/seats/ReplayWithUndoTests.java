package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.framework.WholeGame;
import org.junit.Test;

import java.util.List;
import java.util.TreeMap;

import static org.junit.Assert.*;

/** Whole games in which battles are undone, and their replays. */
public class ReplayWithUndoTests {
    private static void same(String when, TreeMap<String, String> expected, TreeMap<String, String> actual) {
        List<String> differences = WholeGame.differences(expected, actual);
        assertTrue(when + ": " + differences.size() + " differences\n" + String.join("\n", differences.subList(0, Math.min(Integer.getInteger("differences", 60), differences.size()))),
                differences.isEmpty());
    }

    private int play(String pack, int seed, int least, int undos) throws Exception {
        GameWithUndos game = new GameWithUndos(pack, seed);
        //test1: after each undo everything is as in a game that has the same answers and stops before that step
        game.play(undos, moves -> {
            GameWithUndos never = new GameWithUndos(pack, seed);
            never.answer(game.table.moves.subList(0, moves));
            same("undo " + game.undone, never.everything(), game.everything());
        });
        assertTrue("undos: " + game.undone, game.undone >= least);
        assertTrue(game.table.game.isFinished());
        //test2: the replay, played to the end, shows the table the game ended with, and tells the same about its cards
        TreeMap<String, String> pages = game.pages();
        assertTrue(pages.keySet().stream().filter(what -> what.startsWith("page of p1 info ")).count() > 5);
        same("replay", game.newPages(), pages);
        assertTrue(game.events.get("p1").stream().filter(event -> event.getType() == com.gempukku.swccgo.game.state.GameEvent.Type.P).count() == game.undone + 1);
        //test3: the answers, given again, undos and all, lead to the same end; so a saved or captured game can hold an undo
        GameWithUndos again = new GameWithUndos(pack, seed);
        again.answer(game.table.moves);
        same("played again", game.everything(), again.everything());
        return game.undone;
    }

    @Test
    public void championshipDecks() throws Exception {
        play("wc96", 1, 4, 4);
    }

    @Test
    public void beginnerDecks() throws Exception {
        play("open40", 2, 1, 1);
    }

    @Test
    public void coursesThatShowedMore() throws Exception {
        play("open40", 7, 1, 2); // a lasting effect that holds the card it targeted
        play("wc96", 3, 1, 2); // the game ends in a battle that cards had left
    }

    /** Other courses, for a longer look by hand: -Dcourses=3-20 plays these seeds with both kinds of decks. */
    @Test
    public void otherCourses() throws Exception {
        String[] seeds = System.getProperty("courses", "").split("-");
        org.junit.Assume.assumeTrue(seeds.length == 2);
        StringBuilder wrong = new StringBuilder();
        for (int seed = Integer.parseInt(seeds[0]); seed <= Integer.parseInt(seeds[1]); seed++) {
            for (String pack : List.of("wc96", "open40")) {
                try {
                    int undone = play(pack, seed, 0, 4);
                    System.out.println("course " + pack + " " + seed + ": right, " + undone + " undos");
                } catch (AssertionError | RuntimeException e) {
                    System.out.println("course " + pack + " " + seed + ": WRONG " + e);
                    wrong.append(pack).append(' ').append(seed).append(": ").append(e.getMessage()).append('\n');
                }
            }
        }
        assertEquals("", wrong.toString());
    }
}
