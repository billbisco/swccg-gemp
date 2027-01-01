package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.SwccgGame;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Sabacc tables of the Hall for tests in other packages. */
public final class SabaccTestTables {
    private SabaccTestTables() {
    }

    /** A table of two people, "Host" and "Guest", waiting for the first bet: no card is dealt yet. */
    public static SwccgGame forTwo(String dealer) throws Exception {
        PlayNowTestServer server = new PlayNowTestServer();
        when(server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        when(server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        return server.swccgoServer.getGameById(server.hallServer.createSabaccTableForTwo(server.member(61, "Host"), server.member(62, "Guest"), dealer, true)).getSwccgGame();
    }
}
