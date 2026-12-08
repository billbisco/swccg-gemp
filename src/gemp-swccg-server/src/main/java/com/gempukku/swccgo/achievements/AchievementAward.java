package com.gempukku.swccgo.achievements;

/**
 * One saved award. {@code eventKey} is null on a hall game. {@code metal} is {@code silver} or {@code gold}.
 * swccg-guild/work#1447.
 */
public record AchievementAward(int playerId, String achievementId, int gameId, String eventKey, String metal, String detail, long earnedAt) {
}
