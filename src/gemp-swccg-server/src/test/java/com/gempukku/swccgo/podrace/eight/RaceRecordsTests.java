package com.gempukku.swccgo.podrace.eight;

import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.db.BigGameDAO;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.KeptGameNames;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.KeptDecisions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** The record, the replay and the history of a Podrace for up to eight (#2021). */
public class RaceRecordsTests {
    @TempDir
    File _root;

    private long _now = 1_800_000_000_000L;
    private final List<BigGameDAO.Game> _history = new ArrayList<>();
    private KeptDecisions _decisions;
    private RaceRecords _records;

    private RaceTables server() {
        BigGameDAO shelf = mock(BigGameDAO.class);
        when(shelf.isAvailable()).thenReturn(true);
        doAnswer(i -> _history.add(i.getArgument(0))).when(shelf).add(any());
        GameHistoryService history = new GameHistoryService(null);
        history.setBigGameDAO(shelf);
        _decisions = new KeptDecisions(() -> _root);
        _records = new RaceRecords(_decisions, () -> _root, history, name -> name.charAt(1) - '0');
        return new RaceTables(() -> _now, table -> _records.closed(table, _now), _records);
    }

    private void race(RaceTable table, int people, int legs, Random random) {
        for (int guard = 0; guard < 3000 && table.phase() != RaceTable.Phase.OVER && table.leg() < legs; guard++) {
            _now += 1100;
            for (int i = 1; i <= people; i++)
                if (table.isHere("P" + i))
                    RaceTableTests.answer(table, "P" + i, random, _now);
        }
    }

    private void everybodyLeaves(RaceTables tables, RaceTable table, int people) {
        for (int i = 1; i <= people; i++)
            table.leave("P" + i, _now);
        _now += 2 * RaceTable.AWAY_MS;
        assertNull(tables.find(table.code()));
    }

    private String[] ids() {
        String[] ids = new File(_root, "records").list((dir, name) -> name.endsWith(".header.json"));
        java.util.Arrays.sort(ids);
        return java.util.Arrays.stream(ids).map(name -> name.replace(".header.json", "")).toArray(String[]::new);
    }

    @Test
    public void aRaceGoesOnAfterARestartAndEachIsAGameOfItsOwn() throws Exception {
        //test1: the server stops in the third leg
        RaceTables tables = server();
        RaceTable before = tables.open("P1", "anakin", false, false, 7);
        before.sit("P2", _now);
        before.racer("P2", "ben", _now);
        before.paint("P2", "pod-hutt-slime", _now);
        before.paint("P1", "pod-red-five", _now);
        before.paint("P1", "", _now);
        before.start("P1", _now);
        race(before, 2, 3, new Random(1));
        String hash = before.hash();
        _now += 10 * RaceTable.AWAY_MS;
        tables = server();
        RaceTable after = tables.all().get(0);
        assertEquals(hash, after.hash());
        assertEquals(2, after.people());
        assertEquals("pod-hutt-slime", after.paintOf("P2"));
        assertEquals("", after.paintOf("P1"));
        assertEquals(before.leg(), after.leg());
        assertNotNull(tables.find(before.code()));
        race(after, 2, 99, new Random(2));
        assertEquals(RaceTable.Phase.OVER, after.phase());
        //test2: the next race is another game; the first is in the history at once, with places for all eight
        RaceTable next = tables.again(after, "P1");
        assertEquals(1, _history.size());
        BigGameDAO.Game game = _history.get(0);
        assertEquals("podrace-eight", game.mode());
        assertEquals("Casual (Private)", game.event());
        assertEquals("Boonta Eve Podrace", game.formatName());
        assertEquals(8, game.seats().size());
        assertEquals(36, game.seats().stream().mapToInt(BigGameDAO.Seat::place).sum());
        assertEquals(Integer.valueOf(1), game.seats().stream().filter(seat -> seat.player().equals("P1")).findFirst().orElseThrow().playerId());
        assertEquals(6, game.seats().stream().filter(BigGameDAO.Seat::bot).count());
        assertTrue(game.gameId().length() <= 45);
        assertEquals(2, ids().length);
        //test3: a race everybody leaves is called off
        race(next, 2, 3, new Random(3));
        everybodyLeaves(tables, next, 2);
        assertEquals("Casual (Private) (cancelled)", _history.get(1).event());
        assertEquals(0, server().all().size());
        //test4: the record makes the same race again
        for (String id : ids()) {
            GameSaveHeader header = _decisions.readHeader(id);
            DecisionLog log = _decisions.read(id);
            RaceTable again = RaceRecords.table(header);
            RaceRecords.replay(again, log.getEntries(), () -> {
            });
            assertEquals(log.getEntries().get(log.size() - 1).hash(), again.hash());
        }
    }

    @Test
    public void aReplayShowsEachSeatItsOwnHandAndNobodyTheSeed() throws Exception {
        RaceTables tables = server();
        RaceTable table = tables.open("P1", "teemto", false, true, 5);
        table.sit("P2", _now);
        table.start("P1", _now);
        race(table, 2, 99, new Random(4));
        String id = ids()[0];
        assertNull(_records.replay(id, null), "nobody watches a race that is on");
        everybodyLeaves(tables, table, 2);
        for (String viewer : new String[]{"P1", "P2", "~public"}) {
            JSONObject replay = _records.replay(id, viewer);
            assertEquals(viewer, replay.getString("view"));
            assertFalse(replay.toJSONString().contains(String.valueOf(_decisions.readHeader(id).seed)));
            int hands = 0, events = 0;
            for (Object each : replay.getJSONArray("frames")) {
                JSONObject frame = (JSONObject) each;
                for (Object one : frame.getJSONObject("seats").values())
                    if (one != null) {
                        JSONObject seat = (JSONObject) one;
                        assertEquals(viewer.equals(seat.getString("name")) && seat.containsKey("force"), seat.containsKey("hand"), viewer + " and " + seat.getString("name"));
                        assertEquals(seat.containsKey("hand"), seat.containsKey("options"));
                        if (seat.containsKey("hand"))
                            hands++;
                    }
                if (frame.getJSONObject("set").containsKey("events"))
                    events += frame.getJSONObject("set").getJSONArray("events").size();
            }
            assertEquals(!viewer.equals("~public"), hands > 0);
            assertEquals(table.field().events().size(), events, "each event once");
        }
        assertNull(_records.replay("sabacc-NONE22-abc", null));
        assertNull(_records.replay("../records/" + id, null));
        //test2: a closed account leaves no name behind
        KeptGameNames.rewrite(_root, 2, "P2", 2, "Mynock 2", List.<String[]>of(new String[]{"2", id}));
        assertFalse(_records.replay(id, "Mynock 2").toJSONString().matches("(?s).*\\bP2\\b.*"));
        assertFalse(Files.readString(new File(_root, "records/" + id + ".header.json").toPath()).contains("P2"));
        assertTrue(_decisions.read(id).getEntries().stream().noneMatch(step -> step.player().equals("P2")));
    }

    @Test
    public void aGridNobodyStartedIsNoGame() {
        RaceTables tables = server();
        RaceTable table = tables.open("P1", "dud", true, true, 7);
        everybodyLeaves(tables, table, 1);
        assertEquals(0, _history.size());
        assertNull(_records.replay(ids()[0], null));
    }
}
