package com.gempukku.swccgo.game;

import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

/**
 * Checks a person's answer before the game takes it (the Sabacc campaign's tutorial prologue, swccg-guild/work#1802:
 * only the move the coach asks for is allowed). A refused answer is sent back with the reason, and the same decision
 * is asked again.
 */
public interface DecisionGuard {
    /**
     * @param game     the game
     * @param playerId who answered
     * @param decision the decision answered
     * @param answer   the answer as the page sent it
     * @return null to accept the answer, or the reason it is refused (shown to the player)
     */
    String refuse(SwccgGame game, String playerId, AwaitingDecision decision, String answer);
}
