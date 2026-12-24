package com.gempukku.swccgo.logic.timing.rules;

import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.ActionsEnvironment;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.OperativeRuleEnabledCondition;
import com.gempukku.swccgo.logic.actions.RequiredRuleTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardToLoseFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotApplyAbilityForBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployOrMoveOperativeToLocationsRuleModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersEnvironment;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Enforces the game rules for Operatives.
 */
public class OperativesRule implements Rule {
    private ActionsEnvironment _actionsEnvironment;
    private ModifiersEnvironment _modifiersEnvironment;
    private Rule _that;

    /**
     * Creates the game rules for Operatives.
     * @param actionsEnvironment the actions environment
     * @param modifiersEnvironment the modifiers environment
     */
    public OperativesRule(ActionsEnvironment actionsEnvironment, ModifiersEnvironment modifiersEnvironment) {
        _actionsEnvironment = actionsEnvironment;
        _modifiersEnvironment = modifiersEnvironment;
        _that = this;
    }

    public void applyRule() {
        Condition enabled = new OperativeRuleEnabledCondition();
        _modifiersEnvironment.addAlwaysOnModifier(new MayNotDeployOrMoveOperativeToLocationsRuleModifier(null, enabled));
        _modifiersEnvironment.addAlwaysOnModifier(new MayNotApplyAbilityForBattleDestinyModifier(null, Filters.operativeOnMatchingPlanet, enabled));
        _actionsEnvironment.addUntilEndOfGameActionProxy(
                new AbstractActionProxy() {
                    @Override
                    public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                        // Check condition(s)
                        if (game.getGameState().isOperativeRuleEnabled() && TriggerConditions.isTableChanged(game, effectResult)) {

                            List<TriggerAction> triggerActions = new LinkedList<TriggerAction>();

                            // Check all the cards in play to see if any matching Operatives owned by same player exist at the same location
                            for (String playerId : game.getGameState().getSeatedPlayers()) {
                                Filter filter = Filters.and(Filters.owner(playerId), Filters.operativeOnMatchingPlanet);
                                Collection<PhysicalCard> operatives = Filters.filterAllOnTable(game, Filters.and(filter, Filters.with(null, SpotOverride.INCLUDE_ALL, filter)));
                                if (!operatives.isEmpty()) {

                                    RequiredRuleTriggerAction action = new RequiredRuleTriggerAction(_that);
                                    action.setText(playerId + "'s operative lost");
                                    action.setMessage(playerId + " must choose operative to be lost");
                                    action.appendEffect(
                                            new ChooseCardToLoseFromTableEffect(action, playerId, null,true, Filters.in(operatives), SpotOverride.INCLUDE_ALL));
                                    triggerActions.add(action);
                                }
                            }

                            return triggerActions;
                        }
                        return null;
                    }
                }
        );
    }
}
