package com.gempukku.swccgo.game.state;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Snapshot of a battle that occurred this turn, retained for cards that care about
 * battles after the BattleState has been cleared (e.g. Apology Accepted).
 */
public class BattleThisTurnRecord {
    private final int _locationCardId;
    private final List<String> _winners;
    private final List<String> _losers;
    private final Map<String, Float> _battleDamageByPlayer;
    private final Set<Integer> _participantCardIds;

    /**
     * @param winners everybody on the winning side, empty if there is none
     * @param losers everybody on the losing side, empty if there is none
     */
    public BattleThisTurnRecord(int locationCardId, List<String> winners, List<String> losers,
                                Map<String, Float> battleDamageByPlayer, Set<Integer> participantCardIds) {
        _locationCardId = locationCardId;
        _winners = new ArrayList<String>(winners);
        _losers = new ArrayList<String>(losers);
        _battleDamageByPlayer = new HashMap<String, Float>(battleDamageByPlayer);
        _participantCardIds = new HashSet<Integer>(participantCardIds);
    }

    public int getLocationCardId() {
        return _locationCardId;
    }

    public boolean wasWonBy(String playerId) {
        return _winners.contains(playerId);
    }

    public boolean wasLostBy(String playerId) {
        return _losers.contains(playerId);
    }

    public float getBattleDamageFor(String playerId) {
        Float damage = _battleDamageByPlayer.get(playerId);
        return damage != null ? damage : 0f;
    }

    public boolean wasParticipant(int cardId) {
        return _participantCardIds.contains(cardId);
    }

    public Set<Integer> getParticipantCardIds() {
        return Collections.unmodifiableSet(_participantCardIds);
    }
}
