package com.gempukku.swccgo.ai.common;

import com.gempukku.swccgo.game.state.GameState;

/**
 * Keeps bots from drawing themselves out of the game. Whoever has no Life Force left (Reserve Deck, Force Pile and Used
 * Pile) has lost, and a card drawn into the hand is not Life Force any more.
 */
public final class DrawLimit {
    /** In any game: no draw that leaves less Life Force than this. */
    public static final int LEAST = 3;
    private static final String DRAW = "draw card into hand from force pile";

    private DrawLimit() {
    }

    /** Whether this is the draw everybody may do in their draw phase. What cards do is not looked at. */
    public static boolean isDraw(String actionText) {
        return DRAW.equalsIgnoreCase(actionText);
    }

    public static boolean leavesTooLittle(GameState gameState, String playerId) {
        return gameState != null && playerId != null && leavesTooLittle(gameState.getPlayerLifeForce(playerId), LEAST);
    }

    /** @param reserve the Life Force to keep */
    public static boolean leavesTooLittle(int lifeForce, int reserve) {
        return lifeForce - 1 < reserve;
    }
}
