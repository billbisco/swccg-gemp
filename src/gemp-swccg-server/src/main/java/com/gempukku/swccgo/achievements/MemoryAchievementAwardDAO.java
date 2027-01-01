package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    @Override
    public List<PlayerEarn> listForPlayer(int playerId) {
        List<PlayerEarn> earns = new ArrayList<>();
        for (AchievementAward award : _rows.values()) {
            if (award.playerId() == playerId)
                earns.add(new PlayerEarn(award.achievementId(), award.metal(), award.earnedAt(), award.eventKey(), null));
        }
        return earns;
    }

    @Override
    public List<EventEarn> listForEvent(String eventKey) {
        if (eventKey == null || eventKey.isBlank())
            return List.of();
        List<EventEarn> earns = new ArrayList<>();
        for (AchievementAward award : _rows.values()) {
            if (eventKey.equals(award.eventKey()))
                earns.add(new EventEarn(award.playerId(), award.achievementId(), award.metal(), award.earnedAt()));
        }
        return earns;
    }

    @Override
    public List<TournamentEarn> listForEvents(Collection<String> eventKeys) {
        List<TournamentEarn> earns = new ArrayList<>();
        if (eventKeys == null || eventKeys.isEmpty())
            return earns;
        Set<String> wanted = new HashSet<>(eventKeys);
        for (AchievementAward award : _rows.values()) {
            if (award.eventKey() != null && wanted.contains(award.eventKey()))
                earns.add(new TournamentEarn(award.playerId(), award.achievementId(), award.metal(), award.earnedAt(),
                        award.gameId(), null, award.eventKey()));
        }
        return earns;
    }

    @Override
    public Set<String> ownedAchievementIds(int playerId) {
        Set<String> ids = new HashSet<>();
        for (AchievementAward award : _rows.values()) {
            if (award.playerId() == playerId)
                ids.add(award.achievementId());
        }
        return ids;
    }

    public List<AchievementAward> rows() {
        return new ArrayList<>(_rows.values());
    }

    private static String key(AchievementAward award) {
        return award.playerId() + "\0" + award.achievementId() + "\0" + award.gameId();
    }

    private final Map<String, Map<String, Long>> _guests = new LinkedHashMap<>();

    @Override
    public void keepForGuest(String guestId, Collection<String> achievementIds, long now) {
        for (String id : achievementIds)
            _guests.computeIfAbsent(guestId, k -> new LinkedHashMap<>()).putIfAbsent(id, now);
    }

    @Override
    public List<String> waitingForGuest(String guestId) {
        return new ArrayList<>(_guests.getOrDefault(guestId, Map.of()).keySet());
    }

    @Override
    public void adoptGuest(String guestId, int playerId) {
        Map<String, Long> waiting = _guests.remove(guestId);
        if (waiting != null)
            waiting.forEach((id, at) -> insertIgnore(List.of(new AchievementAward(playerId, id, 0, null, AchievementGrants.metal(null, null), null, at))));
    }
}
