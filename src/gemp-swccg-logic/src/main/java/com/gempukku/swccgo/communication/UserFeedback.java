package com.gempukku.swccgo.communication;

import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

public interface UserFeedback {
    void sendAwaitingDecision(String playerId, AwaitingDecision awaitingDecision);

    void sendWarning(String playerId, String warning);

    boolean hasPendingDecisions();

    /** The decision this player has to make now, or null. */
    AwaitingDecision getAwaitingDecision(String playerId);

    /** The player's decision is made: takes it away before its answer is processed. */
    void participantDecided(String playerId);
}
