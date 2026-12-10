package com.gempukku.swccgo.achievements;

/** One stored earn of an achievement during an event. {@code metal} is {@code silver} or {@code gold}. */
public record EventEarn(int playerId, String achievementId, String metal, long earnedAt) {
}
