package com.gempukku.swccgo.sabacc.full;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.sabacc.SabaccDealers;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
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
                assertFalse(seat.containsKey("deck"));
                if (Boolean.TRUE.equals(seat.get("in")))
                    assertNull(seat.get("shown"));
            }
        Map<String, Object> last = (Map<String, Object>) view.get("last");
        if (last != null)
            assertEquals((int) view.get("hand") - ("draw".equals(view.get("phase")) ? 1 : 0), last.get("hand"), "only a hand that is over");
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

    /** Seven gamblers of the house take as long as one: a person waits for a round of them once, not seven times. */
    @Test
    public void theHouseThinksAllAtOnce() {
        for (long seed = 1; seed <= 20; seed++) {
            FullTable table = table("rkik", 1, 7, seed);
            long waited = 0, rounds = 0, hands = 0;
            for (int step = 0; step < 4_000 && hands < 12; step++) {
                _now += 50;
                Map<String, Object> view = view(table, "P0");
                Object turn = view.get("turn");
                if (turn != null && turn.equals(view.get("me"))) {
                    if (waited > 0)
                        rounds++;
                    assertTrue(waited <= FullTable.HOUSE_MS + 50, "waited " + waited);
                    waited = 0;
                    if ("bet".equals(view.get("phase"))) {
                        assertTrue(table.bet("P0", 1, _now));
                        hands++;
                    } else
                        table.draw("P0", ((Number) seats(view).stream().filter(s -> "P0".equals(s.get("name"))).findFirst().orElseThrow().get("count")).intValue() < 4, _now);
                } else if ("draw".equals(view.get("phase")) && seats(view).stream().anyMatch(s -> "P0".equals(s.get("name")) && Boolean.FALSE.equals(s.get("passed")) && Boolean.TRUE.equals(s.get("in"))))
                    waited += 50;
                else
                    waited = 0;
            }
            assertTrue(rounds > 0);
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

    private static Map<String, Object> dealer(Map<String, Object> view) {
        return (Map<String, Object>) view.get("dealer");
    }

    private static List<Map<String, Object>> lastSeats(Map<String, Object> view) {
        return (List<Map<String, Object>>) ((Map<String, Object>) view.get("last")).get("seats");
    }

    private static Map<String, Object> seat(Map<String, Object> view, String who) {
        return seats(view).stream().filter(s -> who.equals(s.get("name"))).findFirst().orElseThrow();
    }

    @Test
    public void theDealerGreetsAndDealsAndOneGamblerTalksAtATime() {
        for (String house : HOUSES) {
            FullTable table = table(house, 1, 5, 9);
            Map<String, Object> view = view(table, "P0");
            assertEquals(house, dealer(view).get("id"));
            assertEquals("images/sabacc/" + table.house().getArt(), dealer(view).get("portrait"));
            assertNotNull(dealer(view).get("says"));
            assertTrue(seats(view).stream().noneMatch(s -> s.get("says") != null));
            _now += 10_000;
            assertNull(dealer(view(table, "P0")).get("says"));
            int dealt = 0, dealerSpoke = 0;
            for (int hand = table.handNumber() + 1; hand < 60; hand++) {
                play(table, 1, hand, new Random(hand));
                view = view(table, "P0");
                long gamblers = seats(view).stream().filter(s -> s.get("says") != null).count();
                assertTrue(gamblers <= 1);
                if ("draw".equals(view.get("phase"))) {
                    dealt++;
                    assertTrue(gamblers == 0 || dealer(view).get("says") == null, "one voice while the cards are dealt");
                    dealerSpoke += dealer(view).get("says") != null ? 1 : 0;
                }
                _now += 6_000;
            }
            assertTrue(dealerSpoke > dealt / 5 && dealerSpoke < dealt, house + ": the dealer spoke " + dealerSpoke + " times in " + dealt);
        }
    }

    @Test
    public void winnersSayItAndTheDealerPraisesSpecialHands() {
        int gamblers = 0, praised = 0;
        for (long seed = 0; seed < 12; seed++) {
            FullTable table = table(HOUSES[(int) seed % 4], 1, 5, seed);
            for (int guard = 0, seen = 0; guard < 4_000 && seen < 40; guard++) {
                _now += 1_000;
                Map<String, Object> view = view(table, "P0");
                if (view.get("me").equals(view.get("turn")))
                    if ("bet".equals(view.get("phase")))
                        table.bet("P0", 1, _now);
                    else
                        table.draw("P0", false, _now);
                if ((int) seat(view, "P0").get("points") == 0)
                    table.buyBack("P0", _now);
                view = view(table, "P0");
                if (view.get("last") == null || (int) ((Map<String, Object>) view.get("last")).get("hand") == seen || !"bet".equals(view.get("phase")))
                    continue;
                seen = (int) ((Map<String, Object>) view.get("last")).get("hand");
                List<Map<String, Object>> winners = seats(view).stream().filter(s -> s.get("shown") != null && (boolean) ((Map<String, Object>) s.get("shown")).get("won")).toList();
                if (winners.stream().anyMatch(s -> (boolean) s.get("house"))) {
                    gamblers++;
                    assertTrue(winners.stream().anyMatch(s -> s.get("says") != null), "a gambler who wins says so");
                }
                if (winners.size() > 1 || winners.stream().anyMatch(s -> s.get("streak").equals(3)) || (boolean) ((Map<String, Object>) view.get("last")).get("perfect")) {
                    praised++;
                    assertNotNull(dealer(view).get("says"));
                }
            }
        }
        assertTrue(gamblers > 100 && praised > 20, gamblers + " " + praised);
    }

    @Test
    public void theDealerNeverSitsAndNoTwoLookAlike() {
        Set<String> cast = new HashSet<>();
        for (String house : HOUSES)
            for (long seed = 0; seed < 40; seed++) {
                FullTable table = table(house, 1 + (int) seed % 4, 7, seed);
                table.leave("P0", _now);
                table.sit("P9", _now);
                table.sit("P0", _now);
                Set<String> names = new HashSet<>(Set.of(table.house().getName())), faces = new HashSet<>(Set.of(house));
                Set<Object> portraits = new HashSet<>();
                List<Map<String, Object>> seats = seats(view(table, "P0"));
                assertEquals(FullTable.SEATS, seats.size());
                boolean other = false;
                for (Map<String, Object> seat : seats) {
                    SabaccDealers.Dealer face = SabaccDealers.get().byId((String) seat.get("face"));
                    assertTrue(names.add(face.getName()), house + ": two of " + face.getName());
                    assertTrue(faces.add(face.getId()));
                    assertTrue(portraits.add(seat.get("portrait")));
                    other |= face.getVariant() != table.house().getVariant();
                    cast.add(face.getId());
                }
                long fits = SabaccDealers.get().everyone().stream().filter(d -> d.getVariant() == table.house().getVariant()).count();
                if (fits < FullTable.SEATS)
                    assertTrue(other, "the others fill the table");
            }
        assertFalse(cast.contains("cc-technician") || cast.contains("ootoo") || cast.contains("tiree"));
        assertTrue(cast.size() > 15, "a cast with more than the Hall's dealers: " + cast);
        FullTable small = table("hollis", 1, 2, 3);
        for (Map<String, Object> seat : seats(view(small, "P0")))
            assertEquals(small.house().getVariant(), SabaccDealers.get().byId((String) seat.get("face")).getVariant(), "those of the house's sabacc first");
    }

    @Test
    public void peopleChooseTheirFaceAndKeepIt() {
        FullTable table = table("lando-light", 2, 2, 6);
        List<Map<String, Object>> faces = table.faces("P0");
        assertEquals(faces, table.faces("P0"), "the same order");
        assertTrue(faces.stream().noneMatch(f -> f.get("name").equals(table.house().getName())), "neither the dealer nor a namesake");
        assertEquals(3, faces.stream().filter(f -> (boolean) f.get("taken")).count(), "P1 and two gamblers");
        assertEquals(4, table.faces(null).stream().filter(f -> (boolean) f.get("taken")).count());
        String had = (String) seat(view(table, "P0"), "P0").get("face");
        for (Map<String, Object> seat : seats(view(table, "P0")))
            if (!"P0".equals(seat.get("name")))
                assertFalse(table.chooseFace("P0", (String) seat.get("face")));
        for (String no : new String[]{"lando-light", "lando-dark", "tiree", "nobody", null})
            assertFalse(table.chooseFace("P0", no));
        assertFalse(table.chooseFace("Nobody", "jabba"));
        assertEquals(had, seat(view(table, "P0"), "P0").get("face"));
        String free = (String) faces.stream().filter(f -> !(boolean) f.get("taken") && !had.equals(f.get("id"))).reduce((a, b) -> b).orElseThrow().get("id");
        assertTrue(table.chooseFace("P0", free));
        assertEquals("images/sabacc/" + SabaccDealers.get().byId(free).getArt(), seat(view(table, "P0"), "P0").get("portrait"));
        assertFalse(table.chooseFace("P1", free));
        table.leave("P0", _now);
        for (int i = 0; i < 5; i++)
            table.gambler("P1", true, _now);
        table.sit("P0", _now);
        assertEquals(free, seat(view(table, "P0"), "P0").get("face"));
    }

    @Test
    public void theLastHandsStayFromTheWorstToTheWinners() {
        int perfects = 0, shared = 0, kept = 0;
        for (long seed = 0; seed < 60; seed++) {
            FullTable table = table("rkik", 5, 0, seed);
            assertNull(view(table, "P0").get("last"));
            play(table, 5, 2, new Random(seed));
            Map<String, Object> view = view(table, "P0"), last = (Map<String, Object>) view.get("last");
            List<Map<String, Object>> seats = lastSeats(view);
            assertEquals(5, seats.size());
            perfects += (boolean) last.get("perfect") ? 1 : 0;
            assertTrue((boolean) seats.get(4).get("won"));
            int change = 0, winners = 0;
            for (int i = 0; i < 5; i++) {
                change += (int) seats.get(i).get("change");
                winners += (boolean) seats.get(i).get("won") ? 1 : 0;
                assertTrue(i == 0 || (boolean) seats.get(i).get("won") || !(boolean) seats.get(i - 1).get("won"), "the winners are last");
                if (i > 0 && !(boolean) last.get("perfect"))
                    assertTrue(FullTable.compare((int) seats.get(i).get("total"), ((List<?>) seats.get(i).get("cards")).size(),
                            (int) seats.get(i - 1).get("total"), ((List<?>) seats.get(i - 1).get("cards")).size()) >= 0, "each is at least as good as the one before");
            }
            assertEquals(0, change);
            shared += winners > 1 ? 1 : 0;
            if (table.phase() != FullTable.Phase.BET)
                continue;
            String before = JSON.toJSONString(last);
            table.leave("P2", _now);
            table.leave("P3", _now);
            table.gambler(table.host(), true, _now);
            assertEquals(before, JSON.toJSONString(view(table, "P0").get("last")), "it stays when they get up");
            kept++;
        }
        assertTrue(perfects > 0 && shared > 0 && kept > 0, perfects + " " + shared + " " + kept);
    }

    @Test
    public void whoeverLeavesInTheMiddleComesFirst() {
        FullTable table = table("doallyn", 4, 0, 8);
        while (table.phase() != FullTable.Phase.DRAW)
            table.bet(table.seats()[(int) view(table, "P0").get("turn")].name, 10, _now);
        table.leave("P1", _now);
        for (int i = 0; i < 40 && table.phase() == FullTable.Phase.DRAW; i++)
            table.draw(table.seats()[(int) view(table, "P0").get("turn")].name, false, _now);
        List<Map<String, Object>> seats = lastSeats(view(table, "P0"));
        assertEquals(4, seats.size());
        assertEquals("P1", seats.get(0).get("name"));
        assertEquals(true, seats.get(0).get("leaving"));
        assertEquals(-10, seats.get(0).get("change"));
        assertEquals(40, ((Map<String, Object>) view(table, "P0").get("last")).get("pot"));
        assertEquals(3, seats(view(table, "P0")).size());
    }

    @Test
    public void moreHandsLieOpenLonger() {
        for (int people : new int[]{2, 8}) {
            FullTable table = table("hollis", people, 0, 2);
            _now += 20_000;
            play(table, people, 1, new Random(4));
            for (int i = 0; i < 80 && table.phase() == FullTable.Phase.DRAW; i++)
                table.draw(table.seats()[(int) view(table, "P0").get("turn")].name, false, _now);
            long look = 5_000 + 450 * people + (people > 2 ? 1_500 : 0);
            assertEquals((look + FullTable.BET_MS) / 1000, view(table, "P0").get("seconds"));
            assertTrue(table.bet(table.seats()[(int) view(table, "P0").get("turn")].name, 1, _now), "a person may bet at once");
        }
    }

    @Test
    public void streaksBettorAndDeck() {
        FullTable table = table("hollis", 3, 0, 12);
        int[] streaks = new int[FullTable.SEATS];
        for (int hand = 0; hand < 40; hand++) {
            Map<String, Object> view = view(table, "P0");
            List<Map<String, Object>> bettor = seats(view).stream().filter(s -> (boolean) s.get("bettor")).toList();
            assertEquals(1, bettor.size());
            assertEquals(view.get("turn"), bettor.get(0).get("seat"));
            table.bet((String) bettor.get(0).get("name"), 1, _now);
            if (table.phase() == FullTable.Phase.DRAW)
                assertEquals(table.seatOf("P0").shoe.size(), seat(view(table, "P0"), "P0").get("deck"));
            while (table.phase() == FullTable.Phase.DRAW)
                table.draw(table.seats()[(int) view(table, "P0").get("turn")].name, false, _now);
            for (Map<String, Object> seat : lastSeats(view(table, "P0"))) {
                int number = (int) seat.get("seat");
                streaks[number] = (boolean) seat.get("won") ? streaks[number] + 1 : 0;
                assertEquals(streaks[number], seat(view(table, "P0"), (String) seat.get("name")).get("streak"));
            }
        }
        assertEquals(SabaccValues.of("hollis").deck().size(), seat(view(table("hollis", 1, 0, 1), "P0"), "P0").get("deck"));
    }

    @Test
    public void everybodyHasSomethingToSayAndNobodySpeaksOfCredits() throws Exception {
        for (String house : HOUSES)
            for (Map<String, Object> face : table(house, 1, 0, 1).faces(null)) {
                for (String event : new String[]{"dealerWins", "dealerPerfect", "dealerBust", "punterWins"})
                    assertFalse(HouseLines.gamblerLines((String) face.get("id"), event).isEmpty(), face.get("id") + " has a line for " + event);
                for (String event : HouseLines.GAMBLER_EVENTS)
                    for (Map<String, Object> line : HouseLines.gamblerLines((String) face.get("id"), event))
                        assertFalse((line.get("say") + " " + line.get("means")).toLowerCase(Locale.ROOT).contains("credit"), line.toString());
            }
        assertNull(HouseLines.gambler("nobody", "bet", new Random(1)));
        JSONObject jawaese = read("dealer-lines.json").getJSONObject("languages").getJSONObject("jawaese"), dealers = read("table-lines.json").getJSONObject("dealers");
        assertEquals(Set.of(HOUSES), dealers.keySet());
        for (String house : HOUSES)
            for (String event : new String[]{"open", "bet", "bigBet", "showdown", "perfect", "shared", "streak"}) {
                List<JSONObject> lines = dealers.getJSONObject(house).getJSONArray(event).toJavaList(JSONObject.class);
                assertTrue(lines.size() >= 2 && lines.size() <= 4, house + " " + event);
                for (JSONObject line : lines) {
                    String say = line.getString("say"), all = (say + " " + line.getString("means")).toLowerCase(Locale.ROOT);
                    assertTrue(say.length() < 60, say);
                    assertFalse(all.contains("credit") || all.matches(".*\\bfair.*"), say);
                    assertTrue(Set.of("happy", "angry", "smug", "bored", "surprised", "neutral").contains(line.getString("mood")), say);
                    assertEquals("rkik".equals(house), line.getString("means") != null, say);
                    if ("rkik".equals(house))
                        for (String word : say.toLowerCase(Locale.ROOT).split("[^a-z'-]+"))
                            assertTrue(jawaese.getJSONArray("words").contains(word) || Set.of("r'kik", "sabacc").contains(word), word);
                }
            }
    }

    private static JSONObject read(String file) throws Exception {
        try (var in = FullTableTests.class.getResourceAsStream("/sabacc/" + file)) {
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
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
