package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.effects.UseForceEffect;

/**
 * Cards that let you use the opponent's Force (Beggar) with more than two players: one payment takes Force from one
 * opponent only. With two players nothing here says no.
 */
public class OpponentsForce {
    private OpponentsForce() {
    }

    /**
     * Whether this card can take Force of this opponent for the payment, so that the payment can still be made in full.
     */
    public static boolean canBeUsed(SwccgGame game, PhysicalCard card, UseForceEffect payment, String playerId, String opponent) {
        GameState gameState = game.getGameState();
        if (gameState.getSeatsInPlay() == null)
            return true;
        if (!payment.canUseForceOf(opponent))
            return false;
        int needed = payment.getTotalAmountOfForceToUse() - gameState.getForcePile(playerId).size() - payment.getSubstitutesStillAvailable(game);
        return needed <= payment.getAmountForOpponentToUse()
                || needed <= game.getModifiersQuerying().getOpponentsForceAvailableToUse(gameState, playerId, opponent);
    }

    /** The one opponent whose Force this card uses, chosen the first time; null while nobody is chosen. */
    public static String getChosen(GameState gameState, PhysicalCard card) {
        String chosen = gameState.getSeatsInPlay() == null || card.getWhileInPlayData() == null ? null : card.getWhileInPlayData().getTextValue();
        return chosen == null || gameState.isOut(chosen) ? null : chosen;
    }
}
