package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory awards, for tests. The unique key matches achievement_award_once. */
public final class MemoryAchievementAwardDAO implements AchievementAwardDAO {
    private final Map<String, AchievementAward> _rows = new LinkedHashMap<>();

    @Override
    public void insertIgnore(List<AchievementAward> awards) {
        if (awards == null)
            return;
        for (AchievementAward award : awards)
            _rows.putIfAbsent(key(award), award);
    }

    public List<AchievementAward> rows() {
        return new ArrayList<>(_rows.values());
    }

    private static String key(AchievementAward award) {
        return award.playerId() + "\0" + award.achievementId() + "\0" + award.gameId();
    }
}
