package com.gempukku.swccgo.logic.effects.choose;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.AbstractAction;
import com.gempukku.swccgo.logic.actions.AbstractRespondableAction;
import com.gempukku.swccgo.logic.actions.SpecialBattlegroundDownloadAction;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.timing.Action;

/**
 * "Each time a player attempts to [download] or [upload] a card for free (except their first time per game) they must
 * first use 1 Force", as printed on Anger, Fear, Aggression (V) and Knowledge And Defense (V) of Virtual Set 15.
 *
 * An attempt is free if the player neither uses nor loses Force as a cost of the action that makes it. Attempts made
 * while starting cards are played do not count.
 *
 * Also "opponent must first use 2 Force to [upload] or [download]", as printed on Green Squadron 1 (V) and Sim Aloo (V)
 * of Virtual Set 11: that cost is separate from any other cost of the action.
 */
public final class LegacyFreeSearchCost {
    private static final int COST = 1;
    private static final int ALWAYS_COST = 2;

    private LegacyFreeSearchCost() {
    }

    /**
     * Begins an attempt to take a card into hand or deploy a card from own Reserve Deck: counts it if it is free, and
     * makes the player first use 1 Force if required.
     * @param game the game
     * @param subAction the sub-action that performs the search, without any effects yet
     * @param playerId the player
     * @param zone the card pile
     * @param cardPileOwner the card pile owner
     * @return false if the player is not able to use the Force, so the attempt may not be made, otherwise true
     */
    static boolean beginSearch(SwccgGame game, SubAction subAction, String playerId, Zone zone, String cardPileOwner) {
        if (zone != Zone.RESERVE_DECK || !playerId.equals(cardPileOwner)
                || game.getGameState().getCurrentPhase() == Phase.PLAY_STARTING_CARDS)
            return true;

        if (isAlwaysRequired(game, playerId)) {
            if (!canPay(game, playerId, ALWAYS_COST)) {
                game.getGameState().sendMessage(playerId + " is unable to use " + ALWAYS_COST + " Force to search Reserve Deck");
                return false;
            }
            subAction.appendCost(
                    new UseForceEffect(subAction, playerId, ALWAYS_COST));
        }

        if (hasForceCost(subAction.getParentAction(), playerId))
            return true;

        if (isRequired(game, playerId)) {
            if (!canPay(game, playerId, COST)) {
                game.getGameState().sendMessage(playerId + " is unable to use " + COST + " Force to search Reserve Deck");
                return false;
            }
            subAction.appendCost(
                    new UseForceEffect(subAction, playerId, COST));
        }
        game.getModifiersQuerying().reserveDeckSearchedForFree(playerId);
        return true;
    }

    /**
     * Determines if an action that attempts to take a card into hand or deploy a card from own Reserve Deck may not be
     * performed, since the player is not able to use the Force required first.
     * @param game the game
     * @param action the action
     * @param playerId the player
     * @return true or false
     */
    public static boolean isUnaffordable(SwccgGame game, Action action, String playerId) {
        if (isAlwaysRequired(game, playerId) && !canPay(game, playerId, ALWAYS_COST))
            return true;

        return isRequired(game, playerId) && !canPay(game, playerId, COST) && !hasForceCost(action, playerId);
    }

    /**
     * Determines if the action deploys a card from Reserve Deck by game rule instead of by a card's game text.
     * @param action the action
     * @return true or false
     */
    public static boolean isSearchByRule(Action action) {
        return action instanceof SpecialBattlegroundDownloadAction;
    }

    private static boolean isRequired(SwccgGame game, String playerId) {
        return game.getModifiersQuerying().getReserveDeckSearchesForFree(playerId) > 0
                && game.getGameState().getCurrentPhase() != Phase.PLAY_STARTING_CARDS
                && game.getModifiersQuerying().hasFlagActive(game.getGameState(), ModifierFlag.LEGACY__REPEATED_FREE_RESERVE_DECK_SEARCHES_COST_FORCE);
    }

    private static boolean isAlwaysRequired(SwccgGame game, String playerId) {
        return game.getGameState().getCurrentPhase() != Phase.PLAY_STARTING_CARDS
                && game.getModifiersQuerying().hasFlagActive(game.getGameState(), ModifierFlag.LEGACY__RESERVE_DECK_SEARCHES_COST_TWO_FORCE, playerId);
    }

    private static boolean canPay(SwccgGame game, String playerId, int cost) {
        return game.getModifiersQuerying().getForceAvailableToUse(game.getGameState(), playerId) >= cost;
    }

    private static boolean hasForceCost(Action action, String playerId) {
        while (action != null) {
            if (action instanceof AbstractAction && ((AbstractAction) action).hasForceCost(playerId))
                return true;
            action = action instanceof AbstractRespondableAction ? ((AbstractRespondableAction) action).getParentAction() : null;
        }
        return false;
    }
}
