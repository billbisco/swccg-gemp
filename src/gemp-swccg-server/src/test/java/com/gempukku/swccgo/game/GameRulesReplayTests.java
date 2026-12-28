package com.gempukku.swccgo.game;

import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.setup.GameOption;
import com.gempukku.swccgo.game.setup.GameOptions;
import com.gempukku.swccgo.game.setup.GameSetup;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Files;
import java.util.Map;
import java.util.zip.InflaterInputStream;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class GameRulesReplayTests {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void GameRulesReplayStoresTheExactSetupAlongsidePlayableEvents() throws Exception {
        var format = VirtualTableScenario._formatLibrary.getFormat("open");
        var setup = GameSetup.of(format, Map.of(GameOptions.OPERATIVE_RULE, "false"), GameOption.Scope.CASUAL);
        checkReplay(setup);
    }

    @Test
    public void ProjectiveTelepathyGameRulesReplayRetainsTheDeliberatelySelectedText() throws Exception {
        var format = VirtualTableScenario._formatLibrary.getFormat("open");
        var setup = GameSetup.of(format, Map.of(GameOptions.PROJECTIVE_TELEPATHY, "printed"), GameOption.Scope.CASUAL);
        assertTrue(setup.summaryJson(format).contains("Printed text"));
        checkReplay(setup);
    }

    @Test
    public void PartialEarlyOperativeBundleReplayFreezesItsQualificationAndActualChoices() throws Exception {
        var preset = com.gempukku.swccgo.game.setup.GameRulePresets.all().get(0);
        var format = VirtualTableScenario._formatLibrary.getFormat(preset.formatCode());
        var setup = preset.setup(format, GameOption.Scope.CASUAL);
        assertTrue(setup.summaryJson(format).contains(com.gempukku.swccgo.game.setup.GameRulePresets.LIMITATION));
        checkReplay(setup);
    }

    @Test
    public void PartialMayCheckpointBundleReplayFreezesItsQualificationAndActualChoices() throws Exception {
        var preset = com.gempukku.swccgo.game.setup.GameRulePresets.all().get(1);
        var format = VirtualTableScenario._formatLibrary.getFormat(preset.formatCode());
        var setup = preset.setup(format, GameOption.Scope.CASUAL);
        assertTrue(setup.summaryJson(format).contains(com.gempukku.swccgo.game.setup.GameRulePresets.LIMITATION));
        checkReplay(setup);
    }

    /** Recordings from before the rules were saved, a real gzip file and one that is not there. */
    @Test
    public void ARecordingWithoutRulesSaysSo() throws Exception {
        var folder = tmp.newFolder("Light").toPath();
        var recorder = new GameRecorder(mock(GameHistoryService.class), null, null, tmp.getRoot());
        try (var out = new java.util.zip.GZIPOutputStream(Files.newOutputStream(folder.resolve("old.xml.gz")))) {
            out.write("<?xml version=\"1.0\"?><gameReplay><ge type=\"P\"/></gameReplay>".getBytes());
        }
        assertEquals("", recorder.getRecordedRules("Light", "old"));
        assertThrows(java.io.FileNotFoundException.class, () -> recorder.getRecordedRules("Light", "gone"));
    }

    private void checkReplay(GameSetup setup) throws Exception {
        var format = VirtualTableScenario._formatLibrary.getFormat(setup.getFormatCode());
        String summary = setup.summaryJson(format);
        var mediator = mock(SwccgGameMediator.class);
        when(mediator.getPlayersPlaying()).thenReturn(java.util.List.of(
                new SwccgGameParticipant("Light", GuestDecks.deck(PlayNowSide.LIGHT)),
                new SwccgGameParticipant("Dark", GuestDecks.deck(PlayNowSide.DARK))));
        when(mediator.getGameSetup()).thenReturn(setup);
        when(mediator.getGameRulesSummary()).thenReturn(summary);
        doAnswer(call -> {
            ((GameStateListener) call.getArgument(1)).sendMessage("Game started");
            return null;
        }).when(mediator).addGameStateListener(anyString(), any(GameStateListener.class));
        var recorder = new GameRecorder(mock(GameHistoryService.class), null, null, tmp.getRoot());
        recorder.recordGame(mediator, "Open", "", Map.of("Light", "light", "Dark", "dark"))
                .finishRecording("Light", "Won", "Dark", "Lost");
        try (var files = Files.walk(tmp.getRoot().toPath())) {
            var recordings = files.filter(Files::isRegularFile).toList();
            assertEquals(3, recordings.size());
            assertTrue(recordings.stream().anyMatch(path -> GameRecorder.PUBLIC_VIEW.equals(path.getParent().getFileName().toString())));
            for (var file : recordings) {
                try (var input = new InflaterInputStream(Files.newInputStream(file))) {
                    var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(input);
                    assertEquals("gameReplay", doc.getDocumentElement().getTagName());
                    assertEquals(summary, doc.getDocumentElement().getAttribute("rules"));
                    assertEquals(1, doc.getElementsByTagName("ge").getLength());
                }
                String owner = file.getParent().getFileName().toString(), id = file.getFileName().toString().split("\\.")[0];
                assertEquals("the history reads the same", summary, recorder.getRecordedRules(owner, id));
            }
        }
    }
}
