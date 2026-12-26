package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.AllAbilityOnTableProvidedByCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.ReduceBattleDamageEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalAbilityModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Tusken Breath Mask (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * On any battleground location: +X ability everywhere you occupy, and ignore up to X battle damage once each turn. Creature vehicles and Independent starship pilots count as aliens.
 * Superseded by the Players Committee sheet of Virtual Set 8 (text of 17 September 2007).
 */
public class Card1108_022o extends Card1108_022 {
    public Card1108_022o() {
        super();
        setGameText("Deploy on a battleground location. X = the face-up destiny number of your Objective. While all your ability on table is provided only by aliens, creature vehicles, and Independent starship pilots, you are considered to have +X in total ability at locations you occupy, and once per turn you may ignore up to X in battle damage. Canceled if opponent controls this location. [Immune to Alter]");
        addImmuneToCardTitle(Title.Alter);
        setTextState(new TextState("1108_22", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2007, 9, 17)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.battleground;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        // X follows the face-up side of the Objective
        for (int side = 1; side <= 9; ++side) {
            final int x = side;
            final Condition faceUpDestiny = new Condition() {
                @Override
                public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                    PhysicalCard objective = gameState.getObjectivePlayed(self.getOwner());
                    return objective != null && objective.getDestinyValueToUse() != null && objective.getDestinyValueToUse().intValue() == x;
                }
            };
            modifiers.add(new TotalAbilityModifier(self, Filters.occupies(playerId), new AndCondition(faceUpDestiny, new AllAbilityOnTableProvidedByCondition(self, playerId, Filters.or(Filters.alien, Filters.creature_vehicle, Filters.and(Filters.starship, Icon.INDEPENDENT)))), x, playerId));
        }
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        PhysicalCard objective = game.getGameState().getObjectivePlayed(playerId);
        final int x = objective == null || objective.getDestinyValueToUse() == null ? 0 : objective.getDestinyValueToUse().intValue();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && x > 0 && TriggerConditions.isResolvingBattleDamageAndAttrition(game, effectResult, playerId) && GameConditions.isBattleDamageRemaining(game, playerId) && new AllAbilityOnTableProvidedByCondition(self, playerId, Filters.or(Filters.alien, Filters.creature_vehicle, Filters.and(Filters.starship, Icon.INDEPENDENT))).isFulfilled(game.getGameState(), game.getModifiersQuerying())) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Ignore battle damage");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendEffect(
                    new ReduceBattleDamageEffect(action1, playerId, x));
            actions.add(action1);
        }
        return actions;
    }
}
