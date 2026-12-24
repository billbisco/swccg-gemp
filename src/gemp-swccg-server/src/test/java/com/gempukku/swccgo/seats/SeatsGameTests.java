package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.seats.SeatPlan;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** The table of a game for more than two players: seats, turns, rounds (docs/multiplayer.md). */
public class SeatsGameTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;

    @Test
    public void ThreePlayersStartAndTakeTurnsInSeatOrder() {
        //test1: everyone deploys starting cards and draws a hand, then turns go p1, p2, p3 and a round ends
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", D, D, L);
        table.game.startGame();
        List<String> turns = new ArrayList<>();
        assertTrue(table.playUntil(() -> table.state().getCurrentPhase() == Phase.ACTIVATE, 200));
        for (String player : table.plan.getPlayers())
            assertEquals(8, table.state().getHand(player).size());
        for (int turn = 0; turn < 7; turn++) {
            String player = table.state().getCurrentPlayerId();
            turns.add(player + " " + table.state().getPlayersLatestTurnNumber(player) + " round " + table.state().getSeatsInPlay().getRound());
            table.playUntil(() -> !table.state().getCurrentPlayerId().equals(player), 500);
        }
        assertEquals(Arrays.asList("p1 1 round 1", "p2 1 round 1", "p3 1 round 1", "p1 2 round 2", "p2 2 round 2", "p3 2 round 2", "p1 3 round 3"), turns);
    }

    @Test
    public void EveryPlayerHasTheSideOfTheirOwnDeck() {
        //test2: two Dark players and one Light player; the pair that faces each other has one player on each side
        SeatsTable table = SeatsTable.withStockDecks(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", D, D, L);
        table.game.startGame();
        assertTrue(table.playUntil(() -> table.state().getCurrentPhase() == Phase.ACTIVATE, 200));
        assertEquals(D, table.game.getSide("p1"));
        assertEquals(D, table.game.getSide("p2"));
        assertEquals(L, table.game.getSide("p3"));
        assertEquals("p1", table.game.getDarkPlayer());
        assertEquals("p2", table.game.getLightPlayer());
        assertEquals("p2", table.game.getOpponent("p1"));
        assertEquals("p1", table.game.getOpponent("p3"));
        assertEquals(Arrays.asList("p2", "p3"), table.state().getOpponents("p1"));
    }
}
