package com.gempukku.swccgo.communication;

import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

public interface UserFeedback {
    void sendAwaitingDecision(String playerId, AwaitingDecision awaitingDecision);

    void sendWarning(String playerId, String warning);

    boolean hasPendingDecisions();

    /** The decision this player has to make now, or null. */
    AwaitingDecision getAwaitingDecision(String playerId);

    /**
     * The next question with optional actions is one that somebody had on their page already, and did not answer: it comes
     * back to them whatever their passes in advance say. They have seen its options, so it would look like nothing new.
     */
    void askAgain();

    /** The player's decision is made: takes it away before its answer is processed. */
    void participantDecided(String playerId);
}
