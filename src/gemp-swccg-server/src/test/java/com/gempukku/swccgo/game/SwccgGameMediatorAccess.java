package com.gempukku.swccgo.game;

import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

/** Test access to SwccgGameMediator's package-private helpers. */
public final class SwccgGameMediatorAccess {
    private SwccgGameMediatorAccess() {
    }

    public static String suggestedCards(AwaitingDecision decision) {
        return SwccgGameMediator.suggestedCards(decision);
    }
}
