package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/** Pause, wait, and restart rules for a Play deploy. */
public final class PlayDeploy {
    public static final long STUCK_AFTER_MS = 15 * 60_000L;
    public static final long WAIT_MS = 60 * 60_000L;
    public static final long EVENT_WARN_MS = 2 * 60 * 60_000L;
    private static final DateTimeFormatter UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'")
            .withZone(ZoneOffset.UTC);

    private PlayDeploy() {
    }

    public static String utc(long millis) {
        return UTC.format(Instant.ofEpochMilli(millis));
    }

    public static String notice(long restartAt) {
        String when = restartAt > 0
                ? "The server will restart at " + utc(restartAt) + "."
                : "The server will be restarted after current games have finished.";
        return "New games are paused. " + when
                + " Games in progress may finish until then."
                + " A saved game goes on after the restart."
                + " A two-player Create Table game against a bot is not saved and ends at restart.";
    }

    /** Live while a seated player's page has asked for news in the last 15 minutes. Spectators and bots do not count. */
    public static boolean tableLive(SwccgGameMediator mediator, long now) {
        if (mediator == null || mediator.isDestroyed() || mediator.isFinished())
            return false;
        for (SwccgGameParticipant participant : mediator.getPlayersPlaying()) {
            String player = participant.getPlayerId();
            if (AiRegistry.isAi(mediator.getGameId(), player) || !mediator.isPlayerStillIn(player))
                continue;
            if (now - mediator.getLastSeen(player) < STUCK_AFTER_MS)
                return true;
        }
        return false;
    }

    public static boolean tableStuck(SwccgGameMediator mediator, long now) {
        return mediator != null && !mediator.isDestroyed() && !mediator.isFinished() && !tableLive(mediator, now);
    }
}
