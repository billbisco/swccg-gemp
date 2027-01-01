package com.gempukku.swccgo.sabacc.full;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sabacc for up to eight (#91). */
@SuppressWarnings("unchecked")
public class FullTableTests {
    private static final String[] HOUSES = {"rkik", "doallyn", "hollis", "lando-light"};
    private long _now = 1_000_000;

    private FullTable table(String house, int people, int gamblers, long seed) {
        FullTable table = new FullTable("ABC234", SabaccValues.of(house), "P0", true, gamblers, new Random(seed), _now);
        for (int i = 1; i < people; i++)
            assertNotNull(table.sit("P" + i, _now));
        return table;
    }

    private Map<String, Object> view(FullTable table, String who) {
        return table.view(who, _now);
    }

    private static List<Map<String, Object>> seats(Map<String, Object> view) {
        return (List<Map<String, Object>>) view.get("seats");
    }

    /** Everybody at the table plays until this many hands are over. */
    private void play(FullTable table, int people, int hands, Random random) {
        for (int guard = 0; guard < 40_000 && table.handNumber() < hands; guard++) {
            _now += 1_500;
            for (int i = 0; i < people; i++) {
                String me = "P" + i;
                Map<String, Object> view = view(table, me);
                checkNothingLeaks(view, me);
                if (view.get("me") == null)
                    continue;
                if (((Number) seats(view).stream().filter(s -> me.equals(s.get("name"))).findFirst().orElseThrow().get("points")).intValue() == 0)
                    table.buyBack(me, _now);
                if (view.get("turn") != null && view.get("turn").equals(view.get("me"))) {
                    if ("bet".equals(view.get("phase")))
                        assertTrue(table.bet(me, 1 + random.nextInt((int) view.get("most")), _now));
                    else
                        table.draw(me, random.nextInt(3) > 0, _now);
                }
            }
        }
        assertTrue(table.handNumber() >= hands, "the table goes on");
    }

    private static void checkNothingLeaks(Map<String, Object> view, String me) {
        for (Map<String, Object> seat : seats(view))
            if (!me.equals(seat.get("name"))) {
                assertNull(seat.get("cards"), "nobody sees another hand");
                assertNull(seat.get("total"));
                if (Boolean.TRUE.equals(seat.get("in")))
                    assertNull(seat.get("shown"));
            }
    }

    @Test
    public void twoToEightPeoplePlayAndPointsOnlyChangeHands() {
        for (String house : HOUSES)
            for (int people = 2; people <= FullTable.SEATS; people++) {
                FullTable table = table(house, people, 0, people);
                play(table, people, 60, new Random(people));
                assertEquals(0, table.balance(), house + " with " + people);
            }
    }

    @Test
    public void theHouseKeepsSeatsWarmAndGetsUpForPeople() {
        FullTable table = table("rkik", 1, 7, 5);
        play(table, 1, 25, new Random(1));
        assertEquals(0, table.balance());
        assertTrue(table.hasRoom());
        for (int i = 1; i < FullTable.SEATS; i++) {
            assertNotNull(table.sit("P" + i, _now), "a gambler gets up");
            assertNotNull(table.seatOf("P" + i));
            _now += 700;
        }
        assertFalse(table.hasRoom());
        assertNull(table.sit("Late", _now));
        play(table, FullTable.SEATS, table.handNumber() + 20, new Random(2));
        table.leave("P3", _now);
        play(table, FullTable.SEATS, table.handNumber() + 2, new Random(3));
        assertNotNull(table.sit("Late", _now));
    }

    @Test
    public void everyoneDrawsOrPassesInTurnAndAPassIsFinal() {
        FullTable table = table("rkik", 4, 0, 11);
        for (int hands = 0; hands < 30; hands++) {
            Map<String, Object> view = view(table, "P0");
            int bettor = (int) view.get("turn");
            assertEquals("bet", view.get("phase"));
            String name = table.seats()[bettor].name;
            assertFalse(table.bet("Nobody", 5, _now));
            assertFalse(table.bet(table.seats()[bettor].name, 0, _now));
            assertFalse(table.bet(table.seats()[bettor].name, 1000, _now));
            assertTrue(table.bet(name, 1, _now));
            if (table.phase() != FullTable.Phase.DRAW)
                continue; // a perfect sabacc
            assertEquals(bettor, (int) view(table, "P0").get("turn"), "whoever bets draws first");
            List<Integer> passed = new ArrayList<>();
            for (int step = 0; table.phase() == FullTable.Phase.DRAW; step++) {
                int turn = (int) view(table, "P0").get("turn");
                assertFalse(passed.contains(turn), "a pass is final");
                boolean draws = step % 3 == 0;
                int before = table.seats()[turn].hand.size();
                assertTrue(table.draw(table.seats()[turn].name, draws, _now));
                if (!draws)
                    passed.add(turn);
                else if (table.phase() == FullTable.Phase.DRAW)
                    assertEquals(before + 1, table.seats()[turn].hand.size());
            }
            int shown = 0, change = 0;
            for (Map<String, Object> seat : seats(view(table, "P2"))) {
                Map<String, Object> hand = (Map<String, Object>) seat.get("shown");
                shown += hand != null ? 1 : 0;
                change += hand != null ? (int) hand.get("change") : 0;
            }
            assertEquals(4, shown, "all hands are turned over together");
            assertEquals(0, change);
        }
    }

    @Test
    public void closestToElevenThenFewerCards() {
        assertEquals(1, FullTable.compare(11, 4, 10, 2));
        assertEquals(1, FullTable.compare(5, 2, 12, 2));
        assertEquals(1, FullTable.compare(12, 3, 14, 2), "all over: the lowest");
        assertEquals(1, FullTable.compare(9, 2, 9, 3));
        assertEquals(0, FullTable.compare(9, 2, 9, 2));
        assertEquals(-1, FullTable.compare(9, 3, 9, 2));
    }

    @Test
    public void aPerfectSabaccEndsTheHandAndPaysDouble() {
        int perfects = 0;
        for (long seed = 0; seed < 400 && perfects < 10; seed++) {
            FullTable table = table("rkik", 5, 0, seed);
            String bettor = table.seats()[(int) view(table, "P0").get("turn")].name;
            table.bet(bettor, 10, _now);
            if (table.phase() == FullTable.Phase.DRAW)
                continue;
            perfects++;
            int winners = 0;
            for (Map<String, Object> seat : seats(view(table, "P0"))) {
                Map<String, Object> hand = (Map<String, Object>) seat.get("shown");
                assertEquals(2, ((List<?>) hand.get("cards")).size());
                assertEquals(hand.get("perfect"), hand.get("won"));
                if ((boolean) hand.get("won"))
                    winners++;
                else
                    assertTrue((int) hand.get("change") <= -18, "double the bet of 10");
            }
            assertTrue(winners > 0);
        }
        assertEquals(10, perfects);
    }

    @Test
    public void nobodyWaitsForeverForSomebodyWhoIsGone() {
        FullTable table = table("doallyn", 3, 0, 4);
        int hands = 0;
        for (int i = 0; i < 400; i++) {
            _now += 2_000;
            view(table, "P0"); // the others' pages are closed
            hands = Math.max(hands, table.handNumber());
        }
        assertEquals(1, table.people(), "P0 is alone now, or has been asked to get up too");
        FullTable other = table("doallyn", 2, 0, 4);
        for (int i = 0; i < 400 && other.people() == 2; i++) {
            _now += 2_000;
            view(other, "P0");
            view(other, "P1"); // open, but nobody is there
        }
        assertTrue(other.people() < 2, "whoever lets three turns go by gets up");
    }

    @Test
    public void leavingInTheMiddleOfAHandCostsTheBet() {
        FullTable table = table("hollis", 4, 0, 8);
        while (table.phase() != FullTable.Phase.DRAW)
            table.bet(table.seats()[(int) view(table, "P0").get("turn")].name, 10, _now);
        int turn = (int) view(table, "P0").get("turn");
        String leaver = table.seats()[turn].name, rest = "P0".equals(leaver) ? "P1" : "P0";
        table.leave(leaver, _now);
        assertEquals(3, table.people());
        assertFalse(table.draw(leaver, true, _now));
        for (int i = 0; i < 40 && table.phase() == FullTable.Phase.DRAW; i++)
            table.draw(table.seats()[(int) view(table, rest).get("turn")].name, false, _now);
        assertNull(table.seatOf(leaver));
        int others = 0;
        for (Map<String, Object> seat : seats(view(table, rest)))
            others += (int) ((Map<String, Object>) seat.get("shown")).get("change");
        assertEquals(10, others, "their 10 stayed on the table");
        assertNotNull(table.host());
    }

    @Test
    public void theHostInvitesTheHouse() {
        FullTable table = table("lando-light", 1, 0, 3);
        assertEquals(FullTable.Phase.WAITING, table.phase());
        assertFalse(table.gambler("Nobody", true, _now));
        assertTrue(table.gambler("P0", true, _now));
        assertEquals(FullTable.Phase.BET, table.phase());
        assertTrue(table.gambler("P0", false, _now));
        assertFalse(table.gambler("P0", false, _now));
        assertEquals(FullTable.Phase.WAITING, table.phase());
    }

    @Test
    public void theHostOfTheHouseGreetsAndOnlyOneTalksAtATime() {
        for (String house : HOUSES) {
            FullTable table = table(house, 1, 5, 9);
            List<Map<String, Object>> talking = seats(view(table, "P0")).stream().filter(s -> s.get("says") != null).toList();
            assertEquals(1, talking.size());
            assertEquals(table.house().getName(), talking.get(0).get("name"));
            _now += 60_000;
            for (int hand = 1; hand < 20; hand++) {
                play(table, 1, hand, new Random(hand));
                assertTrue(seats(view(table, "P0")).stream().filter(s -> s.get("says") != null).count() <= 1);
                _now += 6_000;
            }
        }
    }

    @Test
    public void tablesAreFoundByTheirCodeUntilEverybodyIsGone() {
        AtomicLong now = new AtomicLong(1000);
        List<String> closed = new ArrayList<>();
        FullTables tables = new FullTables(now::get, table -> closed.add(table.code()));
        assertNull(tables.open("P0", "nobody", true, 0));
        FullTable open = tables.open("P0", "rkik", true, 2), hidden = tables.open("P1", "rkik", false, 2);
        assertEquals(List.of(open), tables.waiting());
        assertEquals(hidden, tables.find(hidden.code().toLowerCase()));
        now.addAndGet(FullTable.AWAY_MS * 3);
        assertNull(tables.find(open.code()) == null ? null : tables.find(open.code()).host());
        now.addAndGet(FullTable.AWAY_MS * 3);
        assertNull(tables.find(open.code()));
        assertEquals(2, closed.size());
    }

    @Test
    public void aHandCountsAtItsBest() {
        SabaccValues values = SabaccValues.of("doallyn");
        SabaccValues.Card seven = new SabaccValues.Card("x", "Seven", SabaccValues.Kind.FIXED, 7), clone = new SabaccValues.Card("c", "Clone", SabaccValues.Kind.CLONE, 0),
                wild = new SabaccValues.Card("w", "Wild", SabaccValues.Kind.WILD, 0), two = new SabaccValues.Card("t", "Two", SabaccValues.Kind.FIXED, 2), nine = new SabaccValues.Card("n", "Nine", SabaccValues.Kind.FIXED, 9);
        assertEquals(11, values.best(List.of(seven, clone)).total(), "a gambler may clone 4 here");
        assertEquals(11, values.best(List.of(seven, wild)).total());
        assertEquals(8, values.best(List.of(clone, clone)).total());
        assertEquals(18, values.best(List.of(nine, seven, two)).total());
        assertTrue(values.isPerfect(List.of(nine, two)));
        assertFalse(values.isPerfect(List.of(seven, wild)));
        assertFalse(values.isPerfect(List.of(seven, two, two)));
        assertEquals(0, SabaccValues.of("lando-light").best(List.of(clone, clone)).total());
    }
}
