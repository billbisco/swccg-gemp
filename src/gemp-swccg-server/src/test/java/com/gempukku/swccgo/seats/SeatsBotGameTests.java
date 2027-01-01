package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.seats.SeatPlan;
import org.junit.Test;

import java.lang.management.ManagementFactory;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Whole games for 3 to 8 bots. More games or bigger limits: -Dseats.games=5 -Dseats.maxDecisions=40000. */
public class SeatsBotGameTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;

    @Test
    public void ThreePlayers() {
        //test1: a free-for-all for three is played by bots
        play(SeatPlan.Mode.FREE_FOR_ALL_3, D, L, D);
    }

    @Test
    public void FourPlayers() {
        //test2: a free-for-all for four is played by bots
        play(SeatPlan.Mode.FREE_FOR_ALL_4, D, L, D, L);
    }

    @Test
    public void TwoAgainstTwo() {
        //test3: 2 against 2 is played by bots, and a whole team wins
        play(SeatPlan.Mode.TWO_ON_TWO, D, L, D, L);
    }

    @Test
    public void EightPlayers() {
        //test4: a free-for-all for eight is played by bots
        play(SeatPlan.Mode.FREE_FOR_ALL_8, D, L, D, L, D, L, D, L);
    }

    @Test
    public void ThreeAgainstThree() {
        //test5: 3 against 3 is played by bots, and a whole team wins
        play(SeatPlan.Mode.THREE_ON_THREE, D, L, D, L, D, L);
    }

    @Test
    public void FourAgainstFour() {
        //test6: the same for 4 against 4
        play(SeatPlan.Mode.FOUR_ON_FOUR, D, L, D, L, D, L, D, L);
    }

    @Test
    public void ThreeTeamsOfTwo() {
        //test7: three teams of two, whose decks are of any side; the last team wins
        play(SeatPlan.Mode.THREE_TEAMS_OF_TWO, D, L, D, L, D, L);
    }

    private static long usedMegabytes() {
        System.gc();
        return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed() >> 20;
    }

    private static void play(SeatPlan.Mode mode, Side... sides) {
        int games = Integer.getInteger("seats.games", 1);
        int maxDecisions = Integer.getInteger("seats.maxDecisions", 6000);
        for (String pack : new String[]{"wc96", "open40"}) {
            for (int i = 1; i <= games; i++) {
                SeatsTable table = SeatsTable.withStockDecks(mode, pack, sides);
                table.state().setRandomSeed(i);
                table.seatBots();
                long start = ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
                table.game.startGame();
                table.playUntil(() -> false, maxDecisions);
                System.out.println("[seats] " + mode.getId() + " " + pack + " seed " + i + ": "
                        + (table.game.isFinished() ? "won by " + table.game.getWinners() : "not finished") + ", round " + table.state().getSeatsInPlay().getRound()
                        + ", " + table.decisions + " decisions, " + (ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime() - start) / 1000000 + " ms CPU, " + usedMegabytes() + " MB after the game, out: " + table.state().getSeatsInPlay().getLostBecause()
                        + ", trouble: " + table.trouble.size());
                assertEquals(Collections.emptyList(), table.trouble);
                assertTrue(table.state().getSeatsInPlay().getRound() >= 2);
                if (table.game.isFinished())
                    assertEquals(mode.getSeats() / mode.getTeams(), table.game.getWinners().size());
            }
        }
    }
}
