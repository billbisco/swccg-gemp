package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.common.Side;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

public class SeatPlanTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;

    @Test
    public void TeamsAlternateInTurnOrder() {
        //test1: Dark 1, Light 1, Dark 2, Light 2
        SeatPlan plan = SeatPlan.of(SeatPlan.Mode.TWO_ON_TWO, Arrays.asList("d1", "l1", "d2", "l2"), Arrays.asList(D, L, D, L));
        assertEquals(Arrays.asList("l1", "l2"), plan.getOpponents("d1"));
        assertEquals(Arrays.asList("l2", "l1"), plan.getOpponents("d2"));
        assertEquals(Collections.singletonList("d2"), plan.getTeammates("d1"));
    }

    @Test
    public void BiggerTeamsAndThreeTeamsAlternateToo() {
        //test1: 3 against 3: opponents and partners take turns one after the other
        SeatPlan three = SeatPlan.of(SeatPlan.Mode.THREE_ON_THREE, Arrays.asList("d1", "l1", "d2", "l2", "d3", "l3"), Arrays.asList(D, L, D, L, D, L));
        assertEquals(Arrays.asList("l2", "l3", "l1"), three.getOpponents("d2"));
        assertEquals(Arrays.asList("d1", "d3"), three.getTeammates("d2"));
        //test2: 4 against 4
        assertEquals(8, SeatPlan.Mode.of("4v4").getSeats());
        assertEquals(2, SeatPlan.Mode.of("4v4").getTeams());
        //test3: three teams of two: the partner sits three seats on, the four others are opponents
        SeatPlan teams = SeatPlan.of(SeatPlan.Mode.of("2v2v2"), Arrays.asList("a1", "b1", "c1", "a2", "b2", "c2"), Arrays.asList(D, L, D, D, L, L));
        assertEquals(Arrays.asList("c1", "a2", "c2", "a1"), teams.getOpponents("b1"));
        assertEquals(Collections.singletonList("b2"), teams.getTeammates("b1"));
    }

    @Test
    public void InAFreeForAllEveryoneElseIsAnOpponentStartingWithTheNextPlayer() {
        //test2
        SeatPlan plan = SeatPlan.of(SeatPlan.Mode.FREE_FOR_ALL_3, Arrays.asList("a", "b", "c"), Arrays.asList(D, D, L));
        assertEquals(Arrays.asList("c", "a"), plan.getOpponents("b"));
        assertEquals(Collections.emptyList(), plan.getTeammates("b"));
    }

    @Test
    public void TheOrderOfFinish() {
        //test1: alone: the winner, then who stayed longest
        SeatPlan alone = SeatPlan.of(SeatPlan.Mode.FREE_FOR_ALL_4, Arrays.asList("a", "b", "c", "d"), Arrays.asList(D, L, D, L));
        assertEquals("[[c], [a], [d], [b]]", places(alone, Arrays.asList("c"), Arrays.asList("b", "d", "a")));
        //test2: a team has the place of its last player; the winners' teammate who was out is named after the one left
        SeatPlan teams = SeatPlan.of(SeatPlan.Mode.THREE_TEAMS_OF_TWO, Arrays.asList("a1", "b1", "c1", "a2", "b2", "c2"), Arrays.asList(D, L, D, L, D, L));
        assertEquals("[[b2, b1], [a1, a2], [c2, c1]]", places(teams, Arrays.asList("b2", "b1"), Arrays.asList("b1", "c1", "a2", "c2", "a1")));
    }

    private static String places(SeatPlan plan, java.util.List<String> winners, java.util.List<String> left) {
        java.util.List<java.util.List<String>> places = new java.util.ArrayList<>();
        for (FinishOrder.Place place : FinishOrder.of(plan, winners, left)) {
            places.add(place.players());
            assertEquals(places.size(), place.place());
        }
        return places.toString();
    }

    @Test
    public void EverySeatNeedsItsOwnPlayer() {
        //test3
        assertThrows(IllegalArgumentException.class, () -> SeatPlan.of(SeatPlan.Mode.ONE_ON_ONE, Arrays.asList("a", "a"), Arrays.asList(D, L)));
        assertThrows(IllegalArgumentException.class, () -> SeatPlan.of(SeatPlan.Mode.TWO_ON_TWO, Arrays.asList("a", "b"), Arrays.asList(D, L)));
    }

    @Test
    public void ModesAreFoundByTheirSetupValue() {
        //test4
        assertEquals(8, SeatPlan.Mode.of("ffa8").getSeats());
        assertNull(SeatPlan.Mode.of("ffa9"));
    }
}
