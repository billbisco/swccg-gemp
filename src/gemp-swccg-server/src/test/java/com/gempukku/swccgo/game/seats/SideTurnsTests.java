package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.logic.PlayOrder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** The order of asking in a battle with several players on a side (docs/multiplayer-battles.md). */
public class SideTurnsTests {
    private static SideTurns sides(String first, String second) {
        return new SideTurns(Arrays.asList(first.split(" ")), Arrays.asList(second.split(" ")));
    }

    /** Plays "A pass, D1 acts, ..." and checks before each answer that this player is asked. */
    private static void play(SideTurns turns, String script) {
        for (String step : script.split(", ")) {
            String[] parts = step.split(" ");
            assertEquals("before \"" + step + "\" of: " + script, parts[0], turns.next());
            if (parts[1].equals("acts"))
                turns.acted();
            else if (parts[1].equals("again"))
                turns.askAgain();
            else
                turns.passed();
        }
    }

    @Test
    public void billsExamples() {
        //test1: the examples of 24 December: one attacker, two defenders
        SideTurns turns = sides("A", "D1 D2");
        play(turns, "A acts, D1 pass, D2 pass");
        assertEquals("both passed: the attacker again", "A", turns.next());
        turns = sides("A", "D1 D2");
        play(turns, "A acts, D1 pass, D2 acts, D1 acts");
        assertEquals("both acted: nobody gets a second action", "A", turns.next());
        turns = sides("A", "D1 D2");
        play(turns, "A acts, D1 pass, D2 acts, D1 pass");
        assertEquals("A", turns.next());
        turns = sides("A", "D1 D2");
        play(turns, "A acts, D1 acts, D2 pass");
        assertEquals("A", turns.next());
    }

    @Test
    public void theSegmentEndsAfterTwoGoesWithoutAction() {
        //test2: the defenders pass, the attacker passes: over; an action in between starts the count again
        SideTurns turns = sides("A", "D1 D2");
        play(turns, "A acts, D1 pass, D2 pass, A pass");
        assertTrue(turns.isFinished());
        assertNull(turns.next());
        turns = sides("A", "D1 D2");
        play(turns, "A pass, D1 pass, D2 acts, D1 pass, A pass, D1 pass");
        assertFalse(turns.isFinished());
        play(turns, "D2 pass");
        assertTrue(turns.isFinished());
    }

    @Test
    public void threeOnASide() {
        //test3: 1 against 3 and 3 against 2: after an action those who passed are asked again, after those not asked yet
        SideTurns turns = sides("A", "D1 D2 D3");
        play(turns, "A pass, D1 pass, D2 acts, D3 pass, D1 acts, D3 acts, A pass, D1 pass, D2 pass, D3 pass");
        assertTrue(turns.isFinished());
        turns = sides("A1 A2 A3", "D1 D2");
        play(turns, "A1 acts, A2 acts, A3 acts, D1 pass, D2 pass, A1 pass, A2 pass, A3 acts, A1 pass, A2 pass, D1 pass, D2 acts, D1 pass, A1 pass, A2 pass, A3 pass, D1 pass, D2 pass");
        assertTrue(turns.isFinished());
    }

    @Test
    public void twoAgainstTwo() {
        //test4: both sides work alike
        SideTurns turns = sides("A1 A2", "D1 D2");
        play(turns, "A1 pass, A2 acts, A1 acts, D1 acts, D2 pass, A1 pass, A2 pass, D1 pass, D2 acts, D1 acts, A1 pass, A2 pass, D1 pass, D2 pass");
        assertTrue(turns.isFinished());
    }

    @Test
    public void anActionThatCameToNothingIsAskedAgain() {
        //test5: the same player is asked again, and nothing else changes
        SideTurns turns = sides("A", "D1 D2");
        play(turns, "A again, A again, A acts, D1 pass, D2 again, D2 acts, D1 again, D1 pass, A pass, D1 pass, D2 again, D2 pass");
        assertTrue(turns.isFinished());
    }

    @Test
    public void takingTheFirstAction() {
        //test6: a card lets a defender take the first action: their side begins, with them
        SideTurns turns = sides("A", "D1 D2");
        turns.takesFirstAction("D2");
        play(turns, "D2 acts, D1 pass, A pass, D2 pass, D1 pass");
        assertTrue(turns.isFinished());
    }

    @Test
    public void takingTheFirstTwoActions() {
        //test7: the first two actions are the same player's, then the segment goes on as always; a pass gives up neither the
        // partners' turn nor the other side's
        SideTurns turns = sides("A", "D1 D2");
        turns.takesFirstTwoActions("A");
        play(turns, "A acts, A acts, D1 pass, D2 pass, A pass");
        assertTrue(turns.isFinished());
        turns = sides("A", "D1 D2");
        turns.takesFirstTwoActions("D2");
        play(turns, "D2 acts, D2 again, D2 acts, D1 acts, A pass, D2 pass, D1 pass");
        assertTrue(turns.isFinished());
        turns = sides("A", "D1 D2");
        turns.takesFirstTwoActions("A");
        play(turns, "A pass, A pass, D1 pass, D2 pass");
        assertTrue(turns.isFinished());
    }

    @Test
    public void oneAgainstOneIsTheOrderOfAGameForTwo() {
        //test8: 2,000 random segments, with and without "takes the first two actions", against the present code's rule
        Random random = new Random(1);
        for (int game = 0; game < 2000; game++) {
            boolean firstTwo = game % 4 == 0;
            SideTurns turns = sides("A", "D");
            if (firstTwo)
                turns.takesFirstTwoActions("A");
            // BattleWeaponsSegmentAction, BattlePlayerPlaysNextActionEffect and BattleCheckIfWeaponsSegmentFinishedEffect
            PlayOrder order = new PlayOrder(Arrays.asList("A", "D"), true);
            int passes = 0;
            boolean first = true;
            for (int step = 0; passes < order.getPlayerCount(); step++) {
                String player = order.getNextPlayer();
                assertEquals("game " + game + ", step " + step, player, turns.next());
                if (first && firstTwo && player.equals("A"))
                    order.askSamePlayerAgain();
                int answer = random.nextInt(first && firstTwo ? 2 : 3);   // an action that comes to nothing there is asked of the other player today
                if (answer == 0) {
                    turns.acted();
                    passes = 0;
                } else if (answer == 1) {
                    turns.passed();
                    passes++;
                } else {
                    turns.askAgain();
                    order.askSamePlayerAgain();
                }
                if (answer != 2)
                    first = false;
            }
            assertTrue("game " + game, turns.isFinished());
        }
    }

    @Test
    public void somebodyLeavesInTheMiddle() {
        //test9: whoever leaves is not asked again, the one after them is; an empty side ends the segment
        SideTurns turns = sides("A", "D1 D2 D3");
        play(turns, "A acts, D1 pass");
        turns.leaves("D2");   // about to be asked
        play(turns, "D3 acts, D1 acts, A acts");
        assertEquals("D1", turns.next());
        turns.leaves("D1");   // being asked
        play(turns, "D3 pass, A pass");
        assertTrue(turns.isFinished());
        turns = sides("A", "D1 D2 D3");
        play(turns, "A acts, D1 acts, D2 pass");
        turns.leaves("D2");   // the last one asked
        play(turns, "D3 pass");
        assertEquals("A", turns.next());
        turns.leaves("A");
        assertTrue(turns.isFinished());
        assertNull(turns.next());
    }

    @Test
    public void whoIsInTheBattleChanges() {
        //test10: update takes out who is gone and puts who is new at the end of their side, whichever side is named first
        SideTurns turns = sides("A", "D1 D2");
        play(turns, "A acts, D1 pass");
        turns.update(Arrays.asList("D2", "D3"), Collections.singletonList("A"));
        play(turns, "D2 pass, D3 pass, A pass");
        assertTrue(turns.isFinished());
    }

    @Test
    public void copiesAndSavedStatesGoOnAlike() throws Exception {
        //test11: a copy (for a revert) and a serialized state continue exactly as the original, at any point
        Random random = new Random(7);
        SideTurns turns = sides("A1 A2", "D1 D2 D3");
        turns.takesFirstTwoActions("D2");
        for (int step = 0; step < 12; step++) {
            turns.next();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            new ObjectOutputStream(bytes).writeObject(turns);
            SideTurns saved = (SideTurns) new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())).readObject();
            long seed = random.nextLong();
            String expected = rest(turns.copy(), seed);
            assertEquals(expected, rest(turns.copy(), seed));
            assertEquals(expected, rest(saved, seed));
            if (random.nextBoolean())
                turns.acted();
            else
                turns.passed();
            if (turns.isFinished())
                break;
        }
    }

    private static String rest(SideTurns turns, long seed) {
        Random random = new Random(seed);
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 30 && turns.next() != null; i++) {
            boolean acts = random.nextInt(3) == 0;
            text.append(turns.next()).append(acts ? " acts, " : " pass, ");
            if (acts)
                turns.acted();
            else
                turns.passed();
        }
        return text.toString();
    }

    @Test
    public void nobodyActsTwiceInAGoAndEverySegmentEnds() {
        //test12: 3,000 random battles up to 4 against 4, with players leaving: at most one action each in a go, the sides take
        // turns, and it ends once nobody acts any more
        Random random = new Random(3);
        for (int battle = 0; battle < 3000; battle++) {
            List<String> attackers = new ArrayList<>(), defenders = new ArrayList<>();
            for (int i = 0; i <= random.nextInt(4); i++)
                attackers.add("A" + i);
            for (int i = 0; i <= random.nextInt(4); i++)
                defenders.add("D" + i);
            SideTurns turns = new SideTurns(attackers, defenders);
            char side = 'A';
            Map<String, Integer> actions = new HashMap<>();
            int answers = 0;
            while (turns.next() != null) {
                String player = turns.next();
                if (player.charAt(0) != side) {
                    side = player.charAt(0);
                    actions.clear();
                }
                if (random.nextInt(25) == 0) {
                    turns.leaves(player);
                    continue;
                }
                if (answers++ < 60 && random.nextInt(2) == 0) {
                    turns.acted();
                    boolean oneSideLeft = actions.merge(player, 1, Integer::sum) > 1;
                    assertFalse("battle " + battle + ": " + player + " acted twice in a go, " + turns, oneSideLeft);
                } else
                    turns.passed();
                if (answers > 200)
                    fail("battle " + battle + " does not end: " + turns);
            }
        }
    }

    @Test
    public void whoRespondsFirst() {
        //test13: the other side first, then the own side after the player, the player, and the others at the table
        List<String> everybody = Arrays.asList("A", "B", "C", "D", "E", "F");
        assertEquals(Arrays.asList("D", "C", "B", "E", "A", "F"),
                SideTurns.responseOrder(Arrays.asList("E", "A", "B"), Arrays.asList("D", "C"), "A", false, everybody));
        assertEquals(Arrays.asList("E", "A", "B", "D", "C", "F"),
                SideTurns.responseOrder(Arrays.asList("E", "A", "B"), Arrays.asList("D", "C"), "C", false, everybody));
        assertEquals("a card gives A the first response", Arrays.asList("A", "B", "E", "D", "C", "F"),
                SideTurns.responseOrder(Arrays.asList("E", "A", "B"), Arrays.asList("D", "C"), "A", true, everybody));
        assertEquals("somebody who is out of the game is not asked", Arrays.asList("D", "A"),
                SideTurns.responseOrder(Arrays.asList("A", "B"), Collections.singletonList("D"), "A", false, Arrays.asList("A", "D")));
    }
}
