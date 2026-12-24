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
    public void InAFreeForAllEveryoneElseIsAnOpponentStartingWithTheNextPlayer() {
        //test2
        SeatPlan plan = SeatPlan.of(SeatPlan.Mode.FREE_FOR_ALL_3, Arrays.asList("a", "b", "c"), Arrays.asList(D, D, L));
        assertEquals(Arrays.asList("c", "a"), plan.getOpponents("b"));
        assertEquals(Collections.emptyList(), plan.getTeammates("b"));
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
