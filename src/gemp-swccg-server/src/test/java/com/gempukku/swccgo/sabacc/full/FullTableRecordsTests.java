package com.gempukku.swccgo.sabacc.full;

import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.db.BigGameDAO;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.KeptDecisions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** The record, the replay and the history of a sabacc table for up to eight (#1902). */
@SuppressWarnings("unchecked")
public class FullTableRecordsTests {
    @TempDir
    File _root;

    private long _now = 1_800_000_000_000L;
    private final List<BigGameDAO.Game> _history = new ArrayList<>();
    private KeptDecisions _decisions;
    private FullTableRecords _records;

    /** A server that starts, with what is on disk. */
    private FullTables server() {
        BigGameDAO shelf = mock(BigGameDAO.class);
        when(shelf.isAvailable()).thenReturn(true);
        doAnswer(i -> _history.add(i.getArgument(0))).when(shelf).add(any());
        GameHistoryService history = new GameHistoryService(null);
        history.setBigGameDAO(shelf);
        _decisions = new KeptDecisions(() -> _root);
        _records = new FullTableRecords(_decisions, () -> _root, history, name -> name.charAt(1) - '0');
        return new FullTables(() -> _now, table -> _records.closed(table, _now), _records);
    }

    private String onlyId() {
        String[] headers = new File(_root, "records").list((dir, name) -> name.endsWith(".header.json"));
        assertEquals(1, headers.length);
        return headers[0].replace(".header.json", "");
    }

    /** What each of these people saw, by time, as it will have to be in the replay. */
    private final Map<Long, Map<String, Map<String, Object>>> _seen = new TreeMap<>();

    private void play(FullTable table, int people, int hands, Random random) {
        for (int guard = 0; guard < 40_000 && table.handNumber() < hands; guard++) {
            _now += 1_500;
            for (int i = 1; i <= people; i++) {
                String me = "P" + i;
                Map<String, Object> view = table.view(me, _now);
                _seen.computeIfAbsent(_now, at -> new TreeMap<>()).put(me, view);
                if (view.get("me") == null)
                    continue;
                if (table.seatOf(me).points == 0)
                    table.buyBack(me, _now);
                if (view.get("me").equals(view.get("turn"))) {
                    if ("bet".equals(view.get("phase")))
                        assertTrue(table.bet(me, 1 + random.nextInt((int) view.get("most")), _now));
                    else
                        table.draw(me, random.nextInt(3) > 0, _now);
                }
            }
        }
        assertTrue(table.handNumber() >= hands);
    }

    private void everybodyLeaves(FullTables tables, FullTable table, int people) {
        for (int i = 1; i <= people; i++)
            table.leave("P" + i, _now);
        _now += 2 * FullTable.AWAY_MS;
        assertNull(tables.find(table.code()));
    }

    /** The views of a replay one after the other, put together as the page does. */
    private static List<JSONObject> views(JSONObject replay) {
        List<JSONObject> views = new ArrayList<>();
        JSONObject view = new JSONObject();
        TreeMap<String, Object> seats = new TreeMap<>();
        for (Object each : replay.getJSONArray("frames")) {
            JSONObject frame = (JSONObject) each;
            view.putAll((Map<String, Object>) frame.get("set"));
            ((Map<String, Object>) frame.get("seats")).forEach((seat, now) -> {
                if (now == null)
                    seats.remove(seat);
                else
                    seats.put(seat, now);
            });
            JSONObject whole = new JSONObject(new java.util.HashMap<>(view));
            whole.put("at", frame.get("at"));
            whole.put("seats", new ArrayList<>(seats.values()));
            views.add(whole);
        }
        return views;
    }

    @Test
    public void everySeatAndThePublicCanWatchIt() throws Exception {
        //test1: four people and three gamblers; one comes late, one leaves in a hand, and one is away
        FullTables tables = server();
        FullTable table = tables.open("P1", "doallyn", true, 5);
        table.sit("P2", _now);
        table.sit("P3", _now);
        assertTrue(table.chooseFace("P2", (String) table.faces("P2").stream().filter(face -> !(boolean) face.get("taken")).findFirst().orElseThrow().get("id")));
        assertTrue(table.gambler("P1", false, _now));
        play(table, 3, 12, new Random(1));
        table.sit("P4", _now);
        play(table, 4, 20, new Random(2));
        while (table.phase() != FullTable.Phase.DRAW)
            play(table, 4, table.handNumber() + 1, new Random(3));
        table.leave("P3", _now);
        play(table, 2, 40, new Random(4)); // P4 does not look any more
        assertNull(table.seatOf("P4"));
        String id = onlyId();
        assertNull(_records.replay(id, null), "nobody watches a table that goes on");
        List<FullTable.Standing> standings = table.standings().stream().filter(one -> one.hands() > 0).toList();
        everybodyLeaves(tables, table, 4);

        //test2: the record makes the same table again, step by step
        GameSaveHeader header = _decisions.readHeader(id);
        DecisionLog log = _decisions.read(id);
        FullTable again = FullTableRecords.table(header);
        FullTableRecords.replay(again, log.getEntries(), () -> {
        });
        assertEquals(log.getEntries().get(log.size() - 1).hash(), again.hash());
        assertTrue(log.getEntries().stream().filter(step -> step.hash() != null).count() >= log.size() / 10);
        assertEquals(0, new File(_root, "~sabacc/open").list().length);

        //test3: everybody has it in their history, the best first
        assertEquals(1, _history.size());
        BigGameDAO.Game game = _history.get(0);
        assertEquals(id, game.gameId());
        assertTrue(id.length() <= 45, "fits the column");
        assertEquals("Casual", game.event());
        for (int i = 1; i <= 4; i++) {
            String name = "P" + i;
            BigGameDAO.Seat seat = game.seats().stream().filter(one -> one.player().equals(name)).findFirst().orElseThrow();
            assertEquals(Integer.valueOf(i), seat.playerId());
            assertEquals(id, seat.recordingId());
            int net = standings.stream().filter(one -> one.name().equals(name)).findFirst().orElseThrow().net();
            assertEquals(1 + standings.stream().filter(one -> one.net() > net).count(), seat.place());
        }
        assertTrue(game.seats().stream().anyMatch(BigGameDAO.Seat::bot));

        //test4: in each view there are this seat's cards and nobody else's; decks and the seed are in none
        Set<String> names = new HashSet<>();
        _records.replay(id, null).getJSONArray("views").forEach(name -> names.add((String) name));
        assertTrue(names.containsAll(Set.of("P1", "P2", "P3", "P4")) && names.size() > 5, names.toString());
        names.add(FullTableRecords.PUBLIC_VIEW);
        for (String viewer : names) {
            JSONObject replay = _records.replay(id, viewer);
            assertEquals(viewer, replay.get("view"));
            assertFalse(replay.toJSONString().contains(String.valueOf(header.seed)));
            int own = 0;
            List<JSONObject> views = views(replay);
            for (JSONObject view : views) {
                for (Object one : view.getJSONArray("seats")) {
                    JSONObject seat = (JSONObject) one;
                    boolean mine = viewer.equals(seat.getString("name"));
                    assertEquals(mine, seat.containsKey("deck"));
                    assertTrue(mine || !seat.containsKey("cards") && !seat.containsKey("total"), viewer + " sees a hand of " + seat.getString("name"));
                    assertFalse(Boolean.TRUE.equals(seat.get("in")) && seat.containsKey("shown"), "only hands that are over lie open");
                    if (seat.containsKey("cards"))
                        own++;
                }
            }
            assertEquals(!viewer.equals(FullTableRecords.PUBLIC_VIEW), own > 0, viewer);
            assertTrue((int) views.get(views.size() - 1).get("hand") >= 40, "to the end");
        }
        assertEquals(FullTableRecords.PUBLIC_VIEW, _records.replay(id, "Somebody").get("view"));

        //test5: it shows what they saw then
        int compared = 0;
        for (JSONObject view : views(_records.replay(id, "P1"))) {
            Map<String, Map<String, Object>> then = _seen.get(header.createdAt + view.getLongValue("at"));
            Map<String, Object> mine = then == null ? null : then.get("P1");
            if (mine == null || !mine.get("version").equals(view.get("version")))
                continue;
            compared++;
            for (String part : List.of("phase", "hand", "bet", "turn", "me", "seats"))
                assertEquals(com.alibaba.fastjson.JSON.parse(com.alibaba.fastjson.JSON.toJSONString(mine.get(part))), com.alibaba.fastjson.JSON.parse(com.alibaba.fastjson.JSON.toJSONString(view.get(part))), part);
        }
        assertTrue(compared > 20, compared + " moments");
        assertNull(_records.replay("../records/" + id, null));
        assertNull(_records.replay("sabacc-NONE22-abc", null));
    }

    @Test
    public void ATableGoesOnAfterARestart() {
        //test1: eight people; the server stops in the middle of a hand, for longer than anybody may think
        FullTables tables = server();
        FullTable before = tables.open("P1", "rkik", false, 0);
        for (int i = 2; i <= 8; i++)
            before.sit("P" + i, _now);
        play(before, 8, 6, new Random(5));
        while (before.phase() != FullTable.Phase.DRAW)
            play(before, 8, before.handNumber() + 1, new Random(6));
        Map<String, Object> seen = before.view("P5", _now);
        String hash = before.hash();
        _now += 10 * FullTable.AWAY_MS;
        tables = server();
        assertEquals(1, tables.all().size());
        FullTable after = tables.find(before.code());
        assertNotNull(after);
        assertEquals(hash, after.hash());
        assertEquals(8, after.people());
        assertFalse(after.isOpen());
        Map<String, Object> now = after.view("P5", _now);
        for (String part : List.of("phase", "hand", "bet", "turn", "last", "me"))
            assertEquals(seen.get(part), now.get(part), part);
        //test2: and again; the replay has it all, from the first hand to the last
        play(after, 8, 12, new Random(7));
        tables = server();
        after = tables.find(before.code());
        play(after, 8, 15, new Random(8));
        everybodyLeaves(tables, after, 8);
        List<JSONObject> views = views(_records.replay(onlyId(), "P8"));
        assertEquals(0, (int) views.get(0).get("hand"));
        assertTrue((int) views.get(views.size() - 1).get("hand") >= 15);
        assertEquals("Casual (Private)", _history.get(0).event());
        assertEquals(1, _history.size());
        assertEquals(0, server().all().size());
    }

    @Test
    public void ATableThatPlaysAnotherWayNowIsStoppedAndSaysSo() throws Exception {
        //test1: a card counts differently since: the record stays as it is, and the replay goes up to there
        FullTables tables = server();
        FullTable table = tables.open("P1", "hollis", true, 3);
        play(table, 1, 8, new Random(9));
        String id = onlyId();
        DecisionLog log = _decisions.read(id), other = new DecisionLog();
        for (DecisionLog.Entry step : log.getEntries())
            other.add(step.player(), step.answer(), other.size() < log.size() / 2 ? step.hash() : "0000000000000000");
        File kept = new File(_root, "records/" + id + ".log.gz");
        Files.write(kept.toPath(), other.toBytes());
        tables = server();
        assertNull(tables.find(table.code()));
        assertTrue(_records.isStopped(table.code()));
        org.junit.jupiter.api.Assertions.assertArrayEquals(other.toBytes(), Files.readAllBytes(kept.toPath()));
        assertEquals("Casual (cancelled)", _history.get(0).event());
        assertEquals(0, _history.get(0).seats().get(0).place());
        JSONObject replay = _records.replay(id, "P1");
        assertEquals(true, replay.get("cancelled"));
        assertTrue(replay.getJSONArray("frames").size() > 5);
        //test2: it is not tried again at every start
        _history.clear();
        assertEquals(0, server().all().size());
        assertEquals(0, _history.size());
    }

    @Test
    public void AClosedAccountLeavesNoNameBehind() throws Exception {
        //test1: neither the host nor somebody who came later is in the record or the replay any more, and it still plays
        FullTables tables = server();
        FullTable table = tables.open("P1", "rkik", true, 0);
        table.sit("P2", _now);
        play(table, 2, 6, new Random(10));
        everybodyLeaves(tables, table, 2);
        String id = onlyId();
        for (int i = 1; i <= 2; i++)
            com.gempukku.swccgo.game.KeptGameNames.rewrite(_root, i, "P" + i, i, "Mynock " + i, List.<String[]>of(new String[]{String.valueOf(i), id}));
        String header = Files.readString(new File(_root, "records/" + id + ".header.json").toPath());
        assertFalse(header.contains("P1"));
        DecisionLog log = _decisions.read(id);
        assertTrue(log.getEntries().stream().noneMatch(step -> step.player().matches("P[12]")));
        FullTableRecords.replay(FullTableRecords.table(_decisions.readHeader(id)), log.getEntries(), () -> {
        });
        JSONObject replay = _records.replay(id, "Mynock 2");
        assertEquals("Mynock 2", replay.get("view"));
        assertFalse(replay.toJSONString().matches("(?s).*\\bP[12]\\b.*"));
    }

    @Test
    public void ATableWhereNobodyPlayedIsNoGame() {
        FullTables tables = server();
        FullTable table = tables.open("P1", "rkik", true, 0);
        everybodyLeaves(tables, table, 1);
        assertEquals(0, _history.size());
        assertNull(_records.replay(onlyId(), null));
    }
}
