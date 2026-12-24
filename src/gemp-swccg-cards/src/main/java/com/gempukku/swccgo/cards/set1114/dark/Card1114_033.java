package com.gempukku.swccgo.cards.set1114.dark;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.CantSpotCondition;
import com.gempukku.swccgo.cards.conditions.GameTextModificationCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.OrCondition;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 14: Armed & Operational
 * Type: Effect
 * Title: Where Are Those Droidekas?!
 */
public class Card1114_033 extends AbstractNormalEffect {
    public Card1114_033() {
        super(Side.DARK, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, "Where Are Those Droidekas?!", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_14, Rarity.V);
        setVirtualSuffix(true);
        setLore("When two Jedi are attempting to breach your bridge, even a destroyer droid's response time seems far too slow.");
        setGameText("Deploy on table. Scum And Villainy is canceled. Non-unique destroyer droids are deploy -1 and forfeit +1. While all your characters at sites are destroyer droids, opponent's characters are defense value -1 for each destroyer droid present. Immune to Alter.");
        addIcons(Icon.REFLECTIONS_III, Icon.EPISODE_I);
        addImmuneToCardTitle(Title.Alter);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostModifier(self, Filters.and(Filters.destroyer_droid, Filters.non_unique), -1));
        modifiers.add(new ForfeitModifier(self, Filters.and(Filters.destroyer_droid, Filters.non_unique), 1));
        modifiers.add(new DefenseValueModifier(self, Filters.and(Filters.opponents(self), Filters.character),
                allYourCharactersAtSitesAreDestroyerDroids(self), new PresentDestroyerDroids(self)));
        return modifiers;
    }

    /**
     * "While all your characters at sites are destroyer droids". When this card's game text is modified to ignore
     * Neimoidians (e.g. by Droid Racks (V)), your Neimoidians at sites do not break the condition.
     */
    protected static Condition allYourCharactersAtSitesAreDestroyerDroids(PhysicalCard self) {
        Filter nonDestroyers = Filters.and(Filters.your(self), Filters.character, Filters.at(Filters.site), Filters.not(Filters.destroyer_droid));
        return new OrCondition(new CantSpotCondition(self, nonDestroyers),
                new AndCondition(new GameTextModificationCondition(self, ModifyGameTextType.LEGACY__DROID_RACKS__WHERE_ARE_THOSE_DROIDEKAS_IGNORES_NEIMOIDIANS),
                        new CantSpotCondition(self, Filters.and(nonDestroyers, Filters.not(Filters.Neimoidian)))));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isPlayingCard(game, effect, Filters.Scum_And_Villainy)
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.canTargetToCancel(game, self, Filters.Scum_And_Villainy)) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            CancelCardActionBuilder.buildCancelCardAction(action, Filters.Scum_And_Villainy, "Scum And Villainy");
            return Collections.singletonList(action);
        }
        return null;
    }

    /**
     * "-1 for each destroyer droid present": the destroyer droids present where the affected character is present.
     */
    private static class PresentDestroyerDroids extends BaseEvaluator {
        private final PhysicalCard _self;

        private PresentDestroyerDroids(PhysicalCard self) {
            _self = self;
        }

        @Override
        public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard cardAffected) {
            return -Filters.countActive(gameState.getGame(), _self, Filters.and(Filters.destroyer_droid, Filters.presentAt(Filters.wherePresent(cardAffected))));
        }
    }
}
