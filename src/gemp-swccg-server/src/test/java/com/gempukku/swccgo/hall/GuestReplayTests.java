package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.bugreport.BugReports;
import com.gempukku.swccgo.bugreport.InMemoryBugReportDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.save.SavedGameManager;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.guest.PlayNowSide;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** A guest's Play now game leaves a replay only with a report about it. */
public class GuestReplayTests {
    @TempDir
    Path _folder;
    private final InMemoryBugReportDAO _reports = new InMemoryBugReportDAO();
    private final GameHistoryService _history = mock(GameHistoryService.class);
    private PlayNowTestServer _server;
    private GameRecorder _recorder;
    private BugReports _bugReports;
    private long _now = 1_800_000_000_000L;

    @BeforeEach
    public void setUp() {
        _server = new PlayNowTestServer();
        _bugReports = new BugReports(_reports, _server.playerDAO, VirtualTableScenario._cardLibrary);
        _recorder = recorder();
        doAnswer(call -> {
            _recorder.recordForReports(call.getArgument(0));
            return null;
        }).when(_server.gameRecorder).recordForReports(any());
    }

    private GameRecorder recorder() {
        GameRecorder recorder = new GameRecorder(_history, null, _server.playerDAO, _folder.toFile());
        recorder.setBugReports(_bugReports);
        return recorder;
    }

    private SwccgGameMediator game() throws Exception {
        return _server.swccgoServer.getGameById(_server.hallServer.startPlayNowGame("guest-abc", null, PlayNowSide.LIGHT, PlayNowBot.OZZEL, "10.0.0.1"));
    }

    private void report(SwccgGameMediator game) {
        assertEquals(BugReports.Answer.SAVED, _bugReports.report(game, null, "guest-abc", "The card did nothing", null));
    }

    private static void concede(SwccgGameMediator game) {
        game.concede(PlayNowTestServer.seat("Light Side"));
        assertTrue(game.isFinished());
    }

    private List<String> files() throws Exception {
        try (Stream<Path> all = Files.walk(_folder)) {
            return all.filter(Files::isRegularFile).map(file -> _folder.relativize(file).toString()).sorted().toList();
        }
    }

    private String read(String replay) throws Exception {
        String[] parts = replay.split("\\$");
        try (InputStream in = _recorder.getRecordedGame(parts[0], parts[1])) {
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    @Test
    public void WithoutAReportNothingStays() throws Exception {
        //test1: after the end of the game a report may still come, so nothing is deleted yet, and no replay is named
        SwccgGameMediator game = game();
        concede(game);
        assertEquals(List.of(), game.getReplayIds());
        //test2: the game leaves the server
        _server.swccgoServer.removeGame(game.getGameId());
        assertEquals(List.of(), files());
        //test3: a report that comes too late finds nothing and breaks nothing
        report(game);
        assertEquals(List.of(), files());
        verifyNoInteractions(_history);
    }

    @Test
    public void AReportDuringTheGameHasBothReplaysFromTheStartToTheEnd() throws Exception {
        SwccgGameMediator game = game();
        report(game);
        assertEquals(List.of(), _reports.reports.get(0).replays());
        concede(game);
        //test1: one for each seat, with the start and the end of the game
        List<String> replays = _reports.reports.get(0).replays();
        assertEquals(2, replays.size());
        assertEquals(replays, game.getReplayIds());
        assertTrue(replays.stream().anyMatch(id -> id.matches("Light Side\\$reported-[a-z0-9]{16}")), replays.toString());
        for (String replay : replays) {
            String xml = read(replay);
            assertTrue(xml.startsWith("<?xml") && xml.endsWith("</gameReplay>"));
            assertTrue(xml.contains("Players in the game are") || xml.contains("type=\"P\""), "the start is in it");
            assertTrue(xml.toLowerCase().contains("concede"), "the end is in it");
        }
        //test2: they stay when the game leaves the server, and nothing goes to the history or an account
        _server.swccgoServer.removeGame(game.getGameId());
        assertEquals(2, files().size());
        assertTrue(mockingDetails(_history).getInvocations().stream().noneMatch(call -> call.getMethod().getName().startsWith("add")));
        //test3: the file goes with the last report that names it
        report(game);
        _reports.setReplays(game.getGameId(), replays);
        _reports.reports.remove(0);
        _recorder.deleteReported(replays);
        assertEquals(2, files().size());
        _reports.reports.clear();
        _recorder.deleteReported(replays);
        assertEquals(List.of(), files());
    }

    @Test
    public void AReportAfterTheGameHasThemAtOnce() throws Exception {
        SwccgGameMediator game = game();
        concede(game);
        report(game);
        assertEquals(2, _reports.reports.get(0).replays().size());
        report(game);
        assertEquals(_reports.reports.get(0).replays(), _reports.reports.get(1).replays());
        assertEquals(2, files().size());
    }

    @Test
    public void AReportDeletedDuringTheGameLeavesNothing() throws Exception {
        SwccgGameMediator game = game();
        report(game);
        _reports.reports.clear();
        concede(game);
        assertEquals(List.of(), files());
    }

    @Test
    public void AnotherPlayersReplayIsNeverDeletedHere() throws Exception {
        for (String name : List.of("12/abcdefghijklmnop", "~OzzelBot/abcdefghijklmnop")) {
            File file = _folder.resolve(name + ".xml.gz").toFile();
            assertTrue(file.getParentFile().mkdirs() && file.createNewFile());
        }
        _recorder.deleteReported(List.of("12$abcdefghijklmnop", "~OzzelBot$abcdefghijklmnop", "../x$reported-abcdefghijklmnop"));
        assertEquals(2, files().size());
    }

    @Test
    public void AfterAStartReplaysWithoutAReportAreDeleted() throws Exception {
        SwccgGameMediator game = game();
        report(game);
        concede(game);
        _server.swccgoServer.removeGame(game.getGameId());
        //test1: the report is there: the replays stay; a database that can't be asked deletes nothing
        _recorder = recorder();
        _server.swccgoServer.removeGame(game().getGameId());
        assertEquals(2, files().size());
        InMemoryBugReportDAO.Report kept = _reports.reports.remove(0);
        _reports.available = false;
        _recorder = recorder();
        _server.swccgoServer.removeGame(game().getGameId());
        assertEquals(2, files().size());
        //test2: the report went with an account
        _reports.available = true;
        _recorder = recorder();
        _server.swccgoServer.removeGame(game().getGameId());
        assertEquals(List.of(), files());
        assertNotNull(kept);
    }

    @Test
    public void AGamePutAwayAndResumedHasAReplayOfEachPart() throws Exception {
        Clock clock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneId.of("UTC");
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return Instant.ofEpochMilli(_now);
            }
        };
        _server.hallServer.enablePlayNowSaves(new InMemoryGameSaveDAO(), new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, SaveBuild.current()),
                clock, new SavedGameManager.Settings(20, Duration.ofMinutes(15), Duration.ofMinutes(30), Duration.ofDays(15)));
        SwccgGameMediator game = game();
        String gameId = game.getGameId();
        report(game);
        //test1: put away: the report has the first part
        _now += Duration.ofMinutes(40).toMillis();
        _server.hallServer.tickPlayNowSaves();
        assertNull(_server.swccgoServer.getGameById(gameId));
        List<String> first = _reports.reports.get(0).replays();
        assertEquals(2, first.size());
        //test2: it goes on, is reported again, and ends: now it has both parts
        _server.hallServer.resumePlayNowGame("guest-abc", gameId, "10.0.0.1");
        game = _server.swccgoServer.getGameById(gameId);
        report(game);
        concede(game);
        assertEquals(4, _reports.reports.get(0).replays().size());
        assertEquals(first, _reports.reports.get(0).replays().subList(0, 2));
        assertEquals(4, files().size());
    }
}
