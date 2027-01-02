package com.gempukku.swccgo.podrace.eight;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.crowd.CrowdRecords;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** People, clocks and secrets at a Podrace for up to eight (#2021). */
@SuppressWarnings("unchecked")
public class RaceTableTests {
    private long _now = 1_800_000_000_000L;
    private final List<RaceTable> _closed = new ArrayList<>();
    private final RaceTables _tables = new RaceTables(() -> _now, _closed::add, null);

    private RaceTable table(int people, int house) {
        RaceTable table = _tables.open("P1", "sebulba", false, true, house);
        for (int i = 2; i <= people; i++)
            assertTrue(table.sit("P" + i, _now));
        return table;
    }

    private static List<Map<String, Object>> seats(Map<String, Object> view) {
        return (List<Map<String, Object>>) view.get("seats");
    }

    private static Map<String, Object> mine(Map<String, Object> view) {
        return seats(view).stream().filter(seat -> seat.get("seat").equals(view.get("me"))).findFirst().orElseThrow();
    }

    /** Something this person may do, by lot, or no pit stop. */
    static void answer(RaceTable table, String name, Random random, long now) {
        Map<String, Object> view = table.view(name, 0, now);
        if (!"pits".equals(view.get("phase")) || mine(view).get("choice") != null)
            return;
        List<Map<String, Object>> options = (List<Map<String, Object>>) mine(view).get("options");
        int option = random.nextInt(options.size() + 1) - 1;
        List<Map<String, Object>> targets = option < 0 ? List.of() : (List<Map<String, Object>>) options.get(option).get("targets");
        assertTrue(table.pit(name, option, targets.isEmpty() ? null : (Integer) targets.get(random.nextInt(targets.size())).get("seat"), now));
    }

    private void race(RaceTable table, int people, Random random) {
        for (int guard = 0; guard < 3000 && table.phase() != RaceTable.Phase.OVER; guard++) {
            _now += 1100;
            for (int i = 1; i <= people; i++)
                if (table.isHere("P" + i) && table.view("P" + i, 0, _now).get("me") != null)
                    answer(table, "P" + i, random, _now);
        }
        assertEquals(RaceTable.Phase.OVER, table.phase());
    }

    @Test
    public void everyFieldFromTwoToEightGetsToTheFinish() {
        for (int people = 1; people <= 8; people++) {
            RaceTable table = table(people, 1);
            assertTrue(table.start("P1", _now));
            long began = _now;
            race(table, people, new Random(people));
            assertEquals(Math.max(2, people), table.played().size());
            assertTrue(_now - began < 400_000, "a race of " + (_now - began) / 1000 + " seconds");
            Map<String, Object> view = table.view("P1", 0, _now);
            assertEquals(Math.max(2, people), seats(view).stream().map(seat -> seat.get("place")).collect(Collectors.toSet()).size());
        }
    }

    @Test
    public void nobodyIsSentWhatIsNotTheirs() {
        RaceTable table = table(4, 7);
        assertTrue(table.start("P1", _now));
        table.sit("Late", _now);
        Random random = new Random(7);
        int looked = 0;
        for (int guard = 0; guard < 3000 && table.phase() != RaceTable.Phase.OVER; guard++) {
            _now += 1100;
            for (String viewer : List.of("P1", "P2", "P3", "P4", "Late", "Nobody")) {
                Map<String, Object> view = table.view(viewer, 0, _now);
                String json = JSON.toJSONString(view, SerializerFeature.DisableCircularReferenceDetect);
                for (Map<String, Object> seat : seats(view)) {
                    boolean own = seat.get("seat").equals(view.get("me"));
                    for (String secret : List.of("hand", "options", "choice", "target", "note", "seen"))
                        assertEquals(own && table.leg() + 1 > 0, seat.containsKey(secret), viewer + " and " + secret + " of " + seat.get("name"));
                    // no card that lies in a hand, a Reserve Deck or a Force Pile is named in any way
                    if (!own) {
                        RaceField.Racer racer = table.field().racer((int) seat.get("seat"));
                        List<RaceCards.Card> hidden = new ArrayList<>(racer.reserve);
                        hidden.addAll(racer.force);
                        if (racer.prepared != null)
                            hidden.add(racer.prepared);
                        if (table.leg() == 1)
                            hidden.addAll(racer.hand);
                        String now = JSON.toJSONString(Map.of("seats", seats(view)), SerializerFeature.DisableCircularReferenceDetect);
                        for (RaceCards.Card card : hidden) {
                            assertFalse(now.contains("\"cardId\":" + card.id() + ","), viewer + " sees " + card);
                            if (table.leg() == 1 && table.phase() == RaceTable.Phase.PITS)
                                assertFalse(json.contains("\"cardId\":" + card.id() + ","), viewer + " is told of " + card);
                        }
                        looked++;
                    }
                }
                if (view.get("me") != null)
                    answer(table, viewer, random, _now);
            }
        }
        assertTrue(looked > 500);
    }

    @Test
    public void nobodyWaitsForSomebodyWhoSleeps() {
        //test1: P2 never answers: the first two legs wait for the clock, the others do not
        RaceTable table = table(2, 3);
        table.start("P1", _now);
        long[] took = new long[40];
        while (table.phase() != RaceTable.Phase.OVER) {
            _now += 500;
            answer(table, "P1", new Random(1), _now);
            table.view("P2", 0, _now);
            if (table.phase() == RaceTable.Phase.PITS)
                took[table.leg()] += 500;
        }
        assertTrue(took[1] > RaceTable.PITS_MS && took[2] > RaceTable.PITS_MS, "twenty seconds to think");
        assertTrue(took[3] < 2 * RaceTable.DRAWS_MS, "leg 3 took " + took[3]);
        assertTrue(table.isHere("P2"), "and nobody is thrown out for it");
    }

    @Test
    public void whoLeavesHandsThePodracerToTheHouse() {
        RaceTable table = table(3, 2);
        table.start("P1", _now);
        while (table.phase() != RaceTable.Phase.PITS)
            table.view("P1", 0, _now += 500);
        //test1: the seat races on as one of the house's, and the next one is host
        int seat = (int) table.view("P1", 0, _now).get("me");
        table.leave("P1", _now);
        assertEquals("P2", table.host());
        assertTrue(table.seats()[seat].house);
        assertFalse(table.seats()[seat].name.startsWith("P"));
        assertFalse(table.isHere("P1"));
        race(table, 3, new Random(3));
        List<CrowdRecords.Played> played = table.played();
        CrowdRecords.Played left = played.get(played.size() - 1);
        assertEquals("P1", left.name());
        assertEquals("Left the race", left.outBecause());
        assertEquals(3, left.place());
        //test2: whose page is closed is gone after a while, and a race without people stops
        table = table(2, 4);
        table.start("P1", _now);
        _now += RaceTable.AWAY_MS + 1;
        table.tick(_now);
        assertEquals(0, table.people());
        int leg = table.leg();
        table.tick(_now + 60_000);
        assertEquals(leg, table.leg());
        _now += RaceTable.AWAY_MS + 1;
        assertNull(_tables.find(table.code()));
        assertTrue(_closed.contains(table));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void newcomersWatchAndAreInTheNextRace() {
        RaceTable table = table(2, 7);
        assertEquals(8, table.size());
        assertFalse(table.start("P2", _now), "the host starts");
        table.start("P1", _now);
        //test1: whoever comes now watches
        assertTrue(table.sit("P3", _now));
        assertNull(table.view("P3", 0, _now).get("me"));
        assertTrue(table.racer("P3", "ben", _now));
        assertFalse(table.pit("P3", -1, null, _now));
        for (int i = 4; i <= 8; i++)
            assertTrue(table.sit("P" + i, _now));
        assertFalse(table.sit("P9", _now), "eight is the most");
        for (int i = 4; i <= 8; i++)
            table.leave("P" + i, _now);
        // the paint somebody bought (#2003) is on their Podracer, also while they wait, and on nobody else's
        assertTrue(table.paint("P3", "pod-red-five", _now) && table.paint("P2", "pod-hyperspace", _now));
        assertFalse(table.paint("P3", "pod-red-five", _now) || table.paint("P9", "pod-red-five", _now));
        List<Map<String, Object>> shown = (List<Map<String, Object>>) table.view("P1", 0, _now).get("seats");
        assertEquals(List.of("pod-hyperspace"), shown.stream().map(seat -> seat.get("paint")).filter(java.util.Objects::nonNull).toList());
        race(table, 3, new Random(4));
        //test2: after the race one may take another Podracer; the podium still shows the old one
        assertTrue(table.racer("P2", "anakin", _now));
        assertTrue(table.length("P1", true, _now));
        assertEquals(24, table.target());
        assertNull(_tables.again(table, "P2"), "the host first");
        RaceTable next = _tables.again(table, "P1");
        assertEquals(table.code(), next.code());
        assertSame(next, _tables.find(table.code()));
        assertEquals(49, next.target());
        assertEquals(8, next.size());
        assertEquals(RaceTable.Phase.DRAW, next.phase());
        assertNotEquals(table.race(), next.race());
        Map<String, String> racers = new HashMap<>();
        for (RaceTable.Seat seat : next.seats())
            racers.put(seat.name, seat.racer.getId());
        assertEquals("sebulba", racers.get("P1"));
        assertEquals("anakin", racers.get("P2"));
        assertEquals("ben", racers.get("P3"));
        assertEquals(List.of(table), _closed);
        for (Map<String, Object> seat : (List<Map<String, Object>>) next.view("P1", 0, _now).get("seats"))
            assertEquals("P2".equals(seat.get("name")) ? "pod-hyperspace" : "P3".equals(seat.get("name")) ? "pod-red-five" : null, seat.get("paint"));
        //test3: when the host sleeps, somebody else starts it
        race(next, 3, new Random(5));
        _now += RaceTable.HOST_FIRST_MS + 1;
        assertTrue((boolean) next.view("P2", 0, _now).get("mayGo"));
        assertEquals(8, _tables.again(next, "P2").size());
    }

    @Test
    public void theGridBelongsToTheHost() {
        RaceTable table = table(1, 1);
        assertEquals(2, table.size());
        assertFalse(table.house("P1", false, _now), "two are the least");
        assertTrue(table.house("P1", true, _now));
        assertTrue(table.sit("P2", _now));
        assertEquals(3, table.size(), "a racer of the house makes room");
        assertFalse(table.house("P2", true, _now));
        //test1: as many different Podracers as there are
        while (table.house("P1", true, _now))
            assertTrue(table.size() <= 8);
        for (String id : List.of("sebulba", "anakin", "ben")) {
            table.racer("P2", id, _now);
            Map<String, Long> used = new java.util.ArrayList<>(List.of(table.seats())).stream().collect(Collectors.groupingBy(seat -> seat.racer.getId(), Collectors.counting()));
            assertEquals(5, used.size());
            assertTrue(used.values().stream().allMatch(n -> n <= 2), used.toString());
        }
        assertEquals(8, List.of(table.seats()).stream().map(seat -> seat.name).distinct().count(), "no two are called the same");
    }

    @Test
    public void thePageGetsOnlyWhatIsNew() {
        RaceTable table = table(1, 7);
        table.start("P1", _now);
        int since = 0, events = 0;
        while (table.phase() != RaceTable.Phase.OVER) {
            _now += 1100;
            List<Map<String, Object>> news = (List<Map<String, Object>>) table.view("P1", since, _now).get("events");
            for (Map<String, Object> event : news) {
                assertEquals(++since, event.get("id"));
                events++;
            }
            answer(table, "P1", new Random(1), _now);
        }
        events += ((List<?>) table.view("P1", since, _now).get("events")).size();
        assertEquals(table.field().events().size(), events);
    }
}
