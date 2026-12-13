package com.gempukku.swccgo.sabacc;

import org.junit.Test;

import java.util.List;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SabaccTableTest {
    @Test
    public void aBetMayBeTheWholeBalanceAndNothingPastIt() {
        assertNull(SabaccTable.betProblem(10, 10));
        assertEquals("That bet is more silver than you have.", SabaccTable.betProblem(10, 11));
        assertEquals("You have no silver left.", SabaccTable.betProblem(0, 1));
    }

    @Test
    public void perfectSabaccEndsOnTheDeal() {
        List<SabaccCard> player = List.of(card("A", 4), card("B", 7));
        List<SabaccCard> dealer = List.of(card("C", 6), card("D", 4));
        SabaccTable table = new SabaccTable(player, dealer, new Random(1));
        table.deal();
        assertTrue(table.settled());
        assertTrue(table.perfect());
        assertEquals(SabaccTable.Outcome.PLAYER, table.outcome());
        assertEquals(3, SabaccTable.payout(table.outcome(), true, 2));
    }

    @Test
    public void theSixthCardEndsTheHand() {
        List<SabaccCard> player = List.of(card("a", 1), card("b", 1), card("c", 1), card("d", 1), card("e", 1), card("f", 1));
        List<SabaccCard> dealer = List.of(card("g", 5), card("h", 5));
        SabaccTable table = new SabaccTable(player, dealer, new Random(1));
        table.deal();
        assertEquals(SabaccTable.Outcome.PLAYING, table.outcome());
        table.hit();
        table.hit();
        table.hit();
        table.hit();
        assertTrue(table.settled());
        assertEquals(6, table.playerCards().size());
    }

    private static SabaccCard card(String name, int destiny) {
        return new SabaccCard(name, destiny);
    }
}
