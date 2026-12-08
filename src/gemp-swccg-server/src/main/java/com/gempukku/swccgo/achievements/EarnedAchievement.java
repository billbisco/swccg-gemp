package com.gempukku.swccgo.achievements;

/**
 * One achievement a seat earned during a game, before it is saved.
 * {@code playerId} is the seat id at the table. swccg-guild/work#1447.
 */
public record EarnedAchievement(String playerId, String achievementId, String detail) {
}
