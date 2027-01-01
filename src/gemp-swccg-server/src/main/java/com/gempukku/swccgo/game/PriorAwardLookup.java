package com.gempukku.swccgo.game;

import com.gempukku.swccgo.achievements.AchievementAwardDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * The achievements an account already has, loaded once per player for this game.
 * A lookup that fails is treated as none, so the notice still plays.
 */
public final class PriorAwardLookup implements SwccgGameMediator.PriorAwards {
    private static final Logger LOG = LogManager.getLogger(PriorAwardLookup.class);

    private final PlayerDAO _players;
    private final AchievementAwardDAO _awards;
    private final Map<String, Set<String>> _owned = new HashMap<>();

    public PriorAwardLookup(PlayerDAO players, AchievementAwardDAO awards) {
        _players = players;
        _awards = awards;
    }

    @Override
    public boolean alreadyOwned(String playerId, String achievementId) {
        if (playerId == null || achievementId == null || _awards == null)
            return false;
        return ids(playerId).contains(achievementId);
    }

    private Set<String> ids(String playerId) {
        Set<String> cached = _owned.get(playerId);
        if (cached != null)
            return cached;
        Set<String> ids = new HashSet<>();
        try {
            Integer accountId = accountId(playerId);
            if (com.gempukku.swccgo.guest.GuestIdentity.isGuestId(playerId))
                ids.addAll(_awards.waitingForGuest(playerId));
            else if (accountId != null)
                ids.addAll(_awards.ownedAchievementIds(accountId));
        } catch (RuntimeException ex) {
            LOG.warn("Could not read prior achievements for {}", playerId, ex);
        }
        ids = Collections.unmodifiableSet(ids);
        _owned.put(playerId, ids);
        return ids;
    }

    private Integer accountId(String name) {
        if (_players == null || name == null)
            return null;
        Player player = _players.getPlayer(name, true);
        return player != null && name.equals(player.getName()) ? player.getId() : null;
    }
}
