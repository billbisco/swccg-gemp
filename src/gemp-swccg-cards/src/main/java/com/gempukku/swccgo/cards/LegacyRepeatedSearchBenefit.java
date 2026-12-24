package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.choose.DrawCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * "Each player's [upload] or [download] attempt (after the first in a turn) allows their opponent to draw top card from
 * Reserve Deck and/or activate 1 Force", as printed on Thrown Back (V) and Drop! (V).
 */
public final class LegacyRepeatedSearchBenefit {
    private static final String BOTH = "Both";
    private static final String DRAW = "Only draw top card";
    private static final String ACTIVATE = "Only activate 1 Force";

    // Knowledge And Defense (V): "Players do not draw or activate using Thrown Back."
    private static final Filter STOPS_THROWN_BACK = Filters.and(Filters.title("Knowledge And Defense"), new Filter() {
        @Override
        public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
            return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_15;
        }
    });

    // Anger, Fear, Aggression (V): "Players do not draw or activate using Drop!."
    private static final Filter STOPS_DROP = Filters.and(Filters.title(Title.Anger_Fear_Aggression), new Filter() {
        @Override
        public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
            return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_15;
        }
    });

    private LegacyRepeatedSearchBenefit() {
    }

    /**
     * Determines if a card on table stops players from drawing or activating with Thrown Back.
     * @param game the game
     * @param self the Thrown Back
     * @return true or false
     */
    public static boolean isStoppedForThrownBack(SwccgGame game, PhysicalCard self) {
        return GameConditions.canSpot(game, self, STOPS_THROWN_BACK);
    }

    /**
     * Determines if a card on table stops players from drawing or activating with Drop!.
     * @param game the game
     * @param self the Drop!
     * @return true or false
     */
    public static boolean isStoppedForDrop(SwccgGame game, PhysicalCard self) {
        return GameConditions.canSpot(game, self, STOPS_DROP);
    }

    /**
     * Gets the action that the clause gives the player when the opponent just attempted a repeated search.
     * @param playerId the player who may draw and/or activate
     * @param game the game
     * @param effectResult the effect result
     * @param self the card with the clause
     * @param gameTextSourceCardId the card id of the game text
     * @return the action, or null
     */
    public static List<OptionalGameTextTriggerAction> getActions(final String playerId, final SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        if (effectResult.getType() != EffectResult.Type.LEGACY__REPEATED_RESERVE_DECK_SEARCH
                || !game.getOpponent(playerId).equals(effectResult.getPerformingPlayerId())
                || !GameConditions.hasReserveDeck(game, playerId))
            return null;

        final List<String> options = new ArrayList<String>();
        if (GameConditions.canActivateForce(game, playerId)) {
            options.add(BOTH);
            options.add(DRAW);
            options.add(ACTIVATE);
        }
        else {
            options.add(DRAW);
        }

        final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_DEFAULT);
        action.setText("Draw top card and/or activate 1 Force");
        // Perform result(s)
        action.appendEffect(
                new PlayoutDecisionEffect(action, playerId,
                        new MultipleChoiceAwaitingDecision("Choose what to do", options.toArray(new String[0])) {
                            @Override
                            protected void validDecisionMade(int index, String result) {
                                if (!ACTIVATE.equals(result)) {
                                    action.appendEffect(
                                            new DrawCardIntoHandFromReserveDeckEffect(action, playerId));
                                }
                                if (!DRAW.equals(result)) {
                                    action.appendEffect(
                                            new ActivateForceEffect(action, playerId, 1));
                                }
                            }
                        }
                ));
        return Collections.singletonList(action);
    }
}
