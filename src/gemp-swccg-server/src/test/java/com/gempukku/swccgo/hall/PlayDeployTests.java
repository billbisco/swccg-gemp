package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PlayDeployTests {
    @Test
    public void PauseRefusesANewTableAndShowsTheRestartTime() throws Exception {
        PlayNowTestServer server = new PlayNowTestServer();
        server.hallServer.setOperational();
        server.hallServer.pauseForDeploy();
        Player leia = server.member(1, "Leia");
        HallException refused = assertThrows(HallException.class, () ->
                server.hallServer.createNewTable("open", leia, "light", false, "", false, null, false, null, null, false));
        assertTrue(refused.getMessage().contains("shutdown mode") || refused.getMessage().contains("paused"));
        assertTrue(server.hallServer.deployNotice().get("paused").equals(true));
        String message = (String) server.hallServer.deployNotice().get("message");
        assertTrue(message.contains("UTC"));
        assertTrue(message.contains("will restart at"));
        server.hallServer.setOperational();
        assertEquals(Boolean.FALSE, server.hallServer.deployNotice().get("paused"));
    }

    @Test
    public void ATableIsLiveUntilEverySeatedPlayerHasBeenSilentForFifteenMinutes() {
        SwccgGameMediator mediator = mock(SwccgGameMediator.class);
        when(mediator.getGameId()).thenReturn("g1");
        when(mediator.isDestroyed()).thenReturn(false);
        when(mediator.isFinished()).thenReturn(false);
        com.gempukku.swccgo.game.SwccgGameParticipant leia = mock(com.gempukku.swccgo.game.SwccgGameParticipant.class);
        when(leia.getPlayerId()).thenReturn("Leia");
        when(mediator.getPlayersPlaying()).thenReturn(java.util.List.of(leia));
        when(mediator.isPlayerStillIn("Leia")).thenReturn(true);
        long now = 1_000_000L;
        when(mediator.getLastSeen("Leia")).thenReturn(now - PlayDeploy.STUCK_AFTER_MS + 1);
        assertTrue(PlayDeploy.tableLive(mediator, now));
        assertFalse(PlayDeploy.tableStuck(mediator, now));
        when(mediator.getLastSeen("Leia")).thenReturn(now - PlayDeploy.STUCK_AFTER_MS);
        assertFalse(PlayDeploy.tableLive(mediator, now));
        assertTrue(PlayDeploy.tableStuck(mediator, now));
    }

    @Test
    public void RestartClearsThePause() {
        PlayNowTestServer server = new PlayNowTestServer();
        server.hallServer.pauseForDeploy();
        assertEquals(true, server.hallServer.deployNotice().get("paused"));
        PlayNowTestServer restarted = new PlayNowTestServer();
        restarted.hallServer.setOperational();
        assertEquals(Boolean.FALSE, restarted.hallServer.deployNotice().get("paused"));
    }
}
