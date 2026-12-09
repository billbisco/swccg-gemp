package com.gempukku.swccgo.achievements;

/**
 * One stored earn for the board. {@code recordingId} is that player's replay id for the game, or null when none was kept.
 * {@code eventKey} is null on a hall game.
 */
public record PlayerEarn(String achievementId, String metal, long earnedAt, String eventKey, String recordingId) {
}
