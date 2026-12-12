package com.gempukku.swccgo.achievements;

/** One stored earn, with the game and that player's replay id when one was kept. */
public record TournamentEarn(int playerId, String achievementId, String metal, long earnedAt, int gameId,
                             String recordingId, String eventKey) {
}
