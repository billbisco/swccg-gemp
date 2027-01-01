package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.effects.usage.ForcePerTurnEffect;
import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.ForceDrainState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Set 9
 * Type: Effect
 * Title: The Planet That It's Farthest From
 */
public class Card1109_021 extends AbstractNormalEffect {
    public Card1109_021() {
        super(Side.LIGHT, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.The_Planet_That_Its_Farthest_From, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_9, Rarity.V);
        setVirtualSuffix(true);
        setLore("The Rebellion operates freely in many Outer Rim territories, allowing them to ignore Imperial activities in the core systems.");
        setGameText("Deploy on table. Once per turn, if you control more battlegrounds than opponent, when you lose Force to a Force drain, may retrieve X Force (may not be canceled), where X = all bonuses to that Force drain.");
        addIcons(Icon.SPECIAL_EDITION);
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__THE_PLANET_THAT_ITS_FARTHEST_FROM_V__RETRIEVE_FORCE_DRAIN_BONUSES;

        if (TriggerConditions.isAboutToLoseForceFromForceDrainAt(game, effectResult, playerId, Filters.any)
                && GameConditions.isOncePerTurnForForce(game, self, playerId, gameTextSourceCardId, gameTextActionId)) {
            int yours = Filters.countTopLocationsOnTable(game, Filters.and(Filters.battleground, Filters.controls(playerId)));
            if (!GameConditions.isTrueForNoOpponent(game, playerId, opponent ->
                    yours <= Filters.countTopLocationsOnTable(game, Filters.and(Filters.battleground, Filters.controls(opponent))))) {
                return null;
            }

            ForceDrainState forceDrainState = game.getGameState().getForceDrainState();
            PhysicalCard location = forceDrainState != null ? forceDrainState.getLocation() : null;
            if (location == null) {
                return null;
            }

            Icon icon = Icon.DARK_FORCE;
            int icons = game.getModifiersQuerying().getForceIconCount(game.getGameState(), self, location, icon);
            float amount = game.getModifiersQuerying().getForceDrainAmount(game.getGameState(), location, game.getOpponent(playerId));
            final int x = (int) amount - icons;
            if (x <= 0) {
                return null;
            }

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Retrieve " + x + " Force");
            action.appendUsage(
                    new ForcePerTurnEffect(action));
            action.appendEffect(
                    new RetrieveForceEffect(action, playerId, x) {
                        @Override
                        public boolean mayNotBeCanceled() {
                            return true;
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }
}
