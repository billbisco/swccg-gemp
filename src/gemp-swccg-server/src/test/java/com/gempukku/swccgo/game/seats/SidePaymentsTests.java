package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.game.seats.SidePayments.Order;
import com.gempukku.swccgo.game.seats.SidePayments.Owes;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.Assert.*;

/** The order in which a side of several players pays attrition and battle damage (docs/multiplayer-battles.md). */
public class SidePaymentsTests {
    private static final List<String> A = Collections.singletonList("A"), D = Arrays.asList("D1", "D2");
    /** Cards that may be forfeited, one for each payment. */
    private final Map<String, Integer> _cards = new HashMap<>();
    /** Payments due from the side, by the first letter of its players. */
    private final Map<String, Integer> _due = new HashMap<>();
    private boolean _ignorable;
    private SidePayments _payments;

    private Owes owes(String player) {
        if (_due.getOrDefault(player.substring(0, 1), 0) <= 0 || _cards.getOrDefault(player, 0) <= 0)
            return Owes.NOTHING;
        return _ignorable ? Owes.MAY : Owes.MUST;
    }

    private void start(List<String> first, List<String> second, int dueFirst, int dueSecond, int cardsEach) {
        _payments = new SidePayments(first, second, Order.FIXED);
        _due.put(first.get(0).substring(0, 1), dueFirst);
        _due.put(second.get(0).substring(0, 1), dueSecond);
        for (String player : first)
            _cards.put(player, cardsEach);
        for (String player : second)
            _cards.put(player, cardsEach);
    }

    private void pays(String player) {
        assertEquals(_payments.toString(), player, _payments.next(this::owes));
        _cards.merge(player, -1, Integer::sum);
        _due.merge(player.substring(0, 1), -1, Integer::sum);
        _payments.paid(1);
    }

    private void passes(String player) {
        assertEquals(_payments.toString(), player, _payments.next(this::owes));
        assertTrue(_payments.toString(), _payments.mayPass(this::owes));
        _payments.passed();
    }

    private void mustPay(String player) {
        assertEquals(_payments.toString(), player, _payments.next(this::owes));
        assertFalse(_payments.toString(), _payments.mayPass(this::owes));
        pays(player);
    }

    private void over() {
        assertNull(_payments.toString(), _payments.next(this::owes));
    }

    @Test
    public void OneAgainstOneIsTheOrderOfAGameForTwo() {
        //test1: the players alternate, nobody may pass, and whoever still owes goes on alone
        start(A, Collections.singletonList("D1"), 1, 3, 5);
        mustPay("A");
        mustPay("D1");
        mustPay("D1");
        mustPay("D1");
        over();
    }

    @Test
    public void AfterOnePaymentTheOtherSideIsNext() {
        //test2: the first may pass, the last one must, one payment ends the go, and the next go begins with the first again
        start(Arrays.asList("A1", "A2"), D, 2, 2, 5);
        passes("A1");
        mustPay("A2");
        passes("D1");
        mustPay("D2");
        pays("A1");
        pays("D1");
        over();
    }

    @Test
    public void NobodyPassesToATeammateWithNothingToPayWith() {
        //test3: all cards of the second defender are forfeited (or may not be): the first one must pay
        start(A, D, 0, 3, 3);
        _cards.put("D2", 1);
        passes("D1");
        mustPay("D2");
        mustPay("D1");
        mustPay("D1");
        over();
    }

    @Test
    public void ThreeOnASide() {
        //test4: passing goes on to the next one who can pay, and only the last of those must
        start(A, Arrays.asList("D1", "D2", "D3"), 0, 2, 2);
        passes("D1");
        passes("D2");
        mustPay("D3");
        _cards.put("D2", 0);
        passes("D1");
        mustPay("D3");
        over();
    }

    @Test
    public void WhatMayBeIgnoredMayBeDeclinedByAll() {
        //test5: attrition with only immune cards left: everybody may pass, and then the side is finished for good
        start(A, D, 1, 1, 2);
        _ignorable = true;
        pays("A");
        passes("D1");
        passes("D2");
        over();
    }

    @Test
    public void TheOneWhoPassedMustPayAfterAllWhenTheOthersCannot() {
        //test6: the teammate loses the last card before paying
        start(A, D, 0, 1, 1);
        passes("D1");
        assertEquals("D2", _payments.next(this::owes));
        _cards.put("D2", 0);
        mustPay("D1");
        over();
    }

    @Test
    public void NothingDueOrNothingToPayWithEndsIt() {
        //test7: a side without anything to pay is passed over
        start(A, D, 0, 0, 3);
        over();
        start(A, D, 4, 4, 0);
        over();
        start(A, D, 0, 1, 1);
        pays("D1");
        over();
    }

    @Test
    public void WhoPaidLastIsAskedFirstUnlessTheTableSaysOtherwise() {
        //test8: by default whoever paid is asked first the next time, so with everybody passing the cost goes round the whole side
        List<String> three = Arrays.asList("D1", "D2", "D3");
        start(A, three, 0, 4, 5);
        _payments = new SidePayments(A, three);
        for (String payer : Arrays.asList("D3", "D2", "D1", "D3"))
            passUntil(payer);
        over();
    }

    /** Everybody who may pass does; the one who may not is this player and pays. */
    private void passUntil(String payer) {
        String asked = _payments.next(this::owes);
        while (_payments.mayPass(this::owes)) {
            passes(asked);
            asked = _payments.next(this::owes);
        }
        mustPay(payer);
    }

    @Test
    public void WhoPaidMostIsAskedFirst() {
        //test12: sizes count, not payments: after paying 8, somebody has the first choice until the other one has paid as much
        start(A, D, 0, 5, 9);
        _payments = new SidePayments(A, D, Order.MOST_PAID_FIRST);
        passes("D1");
        paysAmount("D2", 8);
        passes("D2");
        paysAmount("D1", 1);
        passes("D2");
        paysAmount("D1", 7);
        assertEquals("equal: who paid last", "D1", _payments.next(this::owes));
        paysAmount("D1", 2);
        passes("D1");
        paysAmount("D2", 1);
        over();
    }

    private void paysAmount(String player, float amount) {
        assertEquals(_payments.toString(), player, _payments.next(this::owes));
        _cards.merge(player, -1, Integer::sum);
        _due.merge(player.substring(0, 1), -1, Integer::sum);
        _payments.paid(amount);
    }

    @Test
    public void WhoJoinedCanBeAskedLast() {
        //test13: in a free-for-all the chosen defenders come before those who joined, a bot too; within each group people come first
        Random random = new Random(1);
        for (int game = 0; game < 50; game++) {
            BattleSides sides = new BattleSides("Ann", Arrays.asList("~YodaBot", "Bill"));
            sides.join("Cleo", false);
            sides.join("~OzzelBot", false);
            sides.drawOrder(random, true);
            assertEquals(Arrays.asList("Bill", "~YodaBot", "Cleo", "~OzzelBot"), sides.getDefendersInAskingOrder());
        }
    }

    @Test
    public void ASnapshotGoesOnWhereItWas() {
        //test9: the copy does not change with the original
        start(A, D, 0, 1, 1);
        passes("D1");
        SidePayments copy = new SidePayments();
        _payments.generateSnapshot(copy, null);
        mustPay("D2");
        over();
        _due.put("D", 1);
        _cards.put("D2", 1);
        _payments = copy;
        mustPay("D2");
        over();
    }

    @Test
    public void RandomPaymentsAlwaysEndPaid() {
        //test10: whatever the players do, it ends, and nothing stays due that somebody of the side could pay
        for (int seed = 0; seed < 2000; seed++) {
            Random random = new Random(seed);
            _cards.clear();
            List<String> attackers = Arrays.asList("A1", "A2", "A3").subList(0, 1 + random.nextInt(3));
            List<String> defenders = Arrays.asList("D1", "D2", "D3", "D4").subList(0, 1 + random.nextInt(4));
            start(attackers, defenders, random.nextInt(8), random.nextInt(8), 0);
            _payments = new SidePayments(attackers, defenders, Order.values()[seed % 3]);
            for (String player : Arrays.asList("A1", "A2", "A3", "D1", "D2", "D3", "D4"))
                if (_cards.containsKey(player))
                    _cards.put(player, random.nextInt(4));
            int questions = 0;
            for (String asked = _payments.next(this::owes); asked != null; asked = _payments.next(this::owes)) {
                assertTrue("seed " + seed, ++questions < 200);
                if (_payments.mayPass(this::owes) && random.nextBoolean())
                    passes(asked);
                else
                    pays(asked);
            }
            for (String player : _cards.keySet())
                assertEquals("seed " + seed + ": " + _payments, Owes.NOTHING, owes(player));
        }
    }

    @Test
    public void PeopleAreAskedBeforeBots() {
        //test11: the drawn order of a side has people first, in either order, then bots, in either order
        HashSet<List<String>> orders = new HashSet<>();
        Random random = new Random(1);
        for (int game = 0; game < 100; game++) {
            BattleSides sides = new BattleSides("Ann", Arrays.asList("~YodaBot", "Bill", "~OzzelBot", "Cleo"));
            sides.drawOrder(random);
            List<String> order = sides.getDefendersInAskingOrder();
            assertEquals(new HashSet<>(Arrays.asList("Bill", "Cleo")), new HashSet<>(order.subList(0, 2)));
            orders.add(order);
        }
        assertEquals(4, orders.size());
    }
}
