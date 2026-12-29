package com.gempukku.swccgo.game;

import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** One link per game opens every view that was recorded: each seat, and the public view. */
public class GameLinkReplayTests {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void ALeagueGameOpensEveryView() throws Exception {
        var mediator = mock(SwccgGameMediator.class);
        when(mediator.getGameId()).thenReturn("league-1");
        when(mediator.getLeague()).thenReturn(mock(com.gempukku.swccgo.db.vo.League.class));
        when(mediator.getPlayersPlaying()).thenReturn(java.util.List.of(
                new SwccgGameParticipant("Light", GuestDecks.deck(PlayNowSide.LIGHT)),
                new SwccgGameParticipant("Dark", GuestDecks.deck(PlayNowSide.DARK))));
        var recorder = new GameRecorder(mock(GameHistoryService.class), null, null, tmp.getRoot());
        recorder.recordGame(mediator, "Open", "Test League", Map.of()).finishRecording("Light", "Won", "Dark", "Lost");
        assertTrue(recorder.getGameViews("league-1").contains(GameRecorder.ALL_VIEW));
        assertNotNull(recorder.getRecordedGame(GameRecorder.GAME_LINK, "league-1", GameRecorder.ALL_VIEW));
        assertNotNull("the seats are still open", recorder.getRecordedGame(GameRecorder.GAME_LINK, "league-1", "Light"));
    }

    @Test
    public void ATournamentStillBeingPlayedKeepsTheOtherSeatClosed() throws Exception {
        var tournament = mock(com.gempukku.swccgo.tournament.Tournament.class);
        when(tournament.getTournamentName()).thenReturn("Cup");
        when(tournament.getTournamentId()).thenReturn("cup-1");
        when(tournament.getTournamentStage()).thenReturn(com.gempukku.swccgo.tournament.Tournament.Stage.PLAYING_GAMES);
        var tournaments = mock(com.gempukku.swccgo.tournament.TournamentService.class);
        when(tournaments.getLiveTournaments()).thenReturn(java.util.List.of(tournament));
        when(tournaments.getTournamentById("cup-1")).thenReturn(tournament);
        var mediator = mock(SwccgGameMediator.class);
        when(mediator.getGameId()).thenReturn("cup-game");
        when(mediator.getPlayersPlaying()).thenReturn(java.util.List.of(
                new SwccgGameParticipant("Light", GuestDecks.deck(PlayNowSide.LIGHT)),
                new SwccgGameParticipant("Dark", GuestDecks.deck(PlayNowSide.DARK))));
        var recorder = new GameRecorder(mock(GameHistoryService.class), null, null, tmp.getRoot());
        recorder.setTournaments(tournaments);
        recorder.recordGame(mediator, "Open", "Cup", Map.of()).finishRecording("Light", "Won", "Dark", "Lost");

        String views = recorder.getGameViews("cup-game");
        assertTrue(views, views.contains(GameRecorder.PUBLIC_VIEW));
        assertFalse(views, views.contains("\"Light\"") || views.contains("\"Dark\"") || views.contains(GameRecorder.ALL_VIEW));
        assertNull(recorder.getRecordedGame(GameRecorder.GAME_LINK, "cup-game", "Dark"));
        assertNull("the game id does not open a seat", recorder.getRecordedGame("Light", "cup-game"));
        assertNotNull(recorder.getRecordedGame(GameRecorder.GAME_LINK, "cup-game", null));
        String light = java.nio.file.Files.list(tmp.getRoot().toPath().resolve("Light")).findFirst().orElseThrow().getFileName().toString().split("\\.")[0];
        String dark = java.nio.file.Files.list(tmp.getRoot().toPath().resolve("Dark")).findFirst().orElseThrow().getFileName().toString().split("\\.")[0];
        assertFalse(light.equals(dark) || light.equals("cup-game"));
        assertNotNull(recorder.getRecordedGame("Light", light));
        assertEquals("Light$" + light, recorder.ownReplayLink("Light", light));

        when(tournament.getTournamentStage()).thenReturn(com.gempukku.swccgo.tournament.Tournament.Stage.FINISHED);
        assertTrue(recorder.getGameViews("cup-game").contains(GameRecorder.ALL_VIEW));
        assertNotNull(recorder.getRecordedGame(GameRecorder.GAME_LINK, "cup-game", "Dark"));
    }

    private GameRecorder record(String gameId) throws Exception {
        var mediator = mock(SwccgGameMediator.class);
        when(mediator.getGameId()).thenReturn(gameId);
        when(mediator.getPlayersPlaying()).thenReturn(java.util.List.of(
                new SwccgGameParticipant("Light", GuestDecks.deck(PlayNowSide.LIGHT)),
                new SwccgGameParticipant("Dark", GuestDecks.deck(PlayNowSide.DARK))));
        when(mediator.getGameRulesSummary()).thenReturn("{\"format\":\"Open\"}");
        doAnswer(call -> {
            // Each view hears its own line, so the recordings can be told apart
            ((GameStateListener) call.getArgument(1)).sendMessage("Seen by " + call.getArgument(0));
            return null;
        }).when(mediator).addGameStateListener(anyString(), any(GameStateListener.class));
        var recorder = new GameRecorder(mock(GameHistoryService.class), null, null, tmp.getRoot());
        recorder.recordGame(mediator, "Open", "", Map.of("Light", "light", "Dark", "dark"))
                .finishRecording("Light", "Won", "Dark", "Lost");
        return recorder;
    }

    private static String text(InputStream in) throws Exception {
        assertNotNull(in);
        try (in) {
            var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in);
            return doc.getElementsByTagName("ge").item(0).getAttributes().getNamedItem("message").getNodeValue();
        }
    }

    @Test
    public void AGameLinkOpensEachSeatAndThePublicView() throws Exception {
        GameRecorder recorder = record("game-1");
        assertEquals("Seen by Light", text(recorder.getRecordedGame(GameRecorder.GAME_LINK, "game-1", "Light")));
        assertEquals("Seen by Dark", text(recorder.getRecordedGame(GameRecorder.GAME_LINK, "game-1", "Dark")));
        assertEquals("Seen by ~public", text(recorder.getRecordedGame(GameRecorder.GAME_LINK, "game-1", null)));
        assertEquals("{\"format\":\"Open\"}", recorder.getRecordedRules(GameRecorder.GAME_LINK, "game-1", "Dark"));
    }

    @Test
    public void TheViewsAreListedAndAnUnknownOneIsNotFound() throws Exception {
        GameRecorder recorder = record("game-2");
        String views = recorder.getGameViews("game-2");
        assertTrue(views, views.contains("\"Light\"") && views.contains("\"Dark\"") && views.contains("\"~public\""));
        // A name that is no seat of the game, such as a player renamed since, sees the public view
        assertEquals("Seen by ~public", text(recorder.getRecordedGame(GameRecorder.GAME_LINK, "game-2", "Somebody")));
        // A casual game: the all-hands view is recorded and offered
        assertTrue(new java.io.File(new java.io.File(tmp.getRoot(), GameRecorder.ALL_VIEW), "game-2.xml.gz").isFile());
        assertTrue(views, views.contains(GameRecorder.ALL_VIEW));
        assertNotNull(recorder.getRecordedGame(GameRecorder.GAME_LINK, "game-2", GameRecorder.ALL_VIEW));
        assertNull(recorder.getGameViews("no-such-game"));
        assertNull(recorder.getRecordedGame(GameRecorder.GAME_LINK, "no-such-game", null));
    }

    @Test
    public void EachSeatsOwnLinkStillOpensItsView() throws Exception {
        GameRecorder recorder = record("game-3");
        String light = java.nio.file.Files.list(tmp.getRoot().toPath().resolve("Light")).findFirst().orElseThrow()
                .getFileName().toString().split("\\.")[0];
        assertEquals("the recording is named by its game", "game-3", light);
        assertEquals("Seen by Light", text(recorder.getRecordedGame("Light", light)));
    }
}
