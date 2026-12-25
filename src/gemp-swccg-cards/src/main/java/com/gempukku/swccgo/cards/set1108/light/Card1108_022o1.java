package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.AllAbilityOnTableProvidedByCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.ReduceBattleDamageEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.TotalAbilityModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Tusken Breath Mask (V)
 * Text state: o1 (Original Virtual Set 8 slip (by 3 December 2007); docs/legacy-versions.md "Text states")
 * <p>
 * Deploys on table; +X ability is at any location you occupy, or ignore up to X battle damage instead.
 */
public class Card1108_022o1 extends AbstractNormalEffect {
    public Card1108_022o1() {
        this(ExpansionSet.VIRTUAL_ORIGINAL_SET_8);
    }

    /** For the Original Virtual printing, which prints the same text. */
    protected Card1108_022o1(ExpansionSet expansionSet) {
        super(Side.LIGHT, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Tusken_Breath_Mask, Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("Sand People use a special mask to reclaim exhaled moisture in the hot, harsh environment of Tatooine. Protects by filtering blowing sand and dispersing excess heat.");
        setGameText("Deploy on table. X = the face-up destiny number of your Objective. Once per turn during battle, if all your ability on table is provided by aliens, may choose: Your total ability is +X at a location you occupy for remainder of turn. OR Ignore up to X in battle damage.");
        
        setTextState(new TextState("1108_22", "PC-E1",
                "Original Virtual Set 8 slip (by 3 December 2007)",
                LocalDate.of(2007, 12, 3), LocalDate.of(2007, 12, 31)));
    }



    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        PhysicalCard objective = game.getGameState().getObjectivePlayed(playerId);
        final int x = objective == null || objective.getDestinyValueToUse() == null ? 0 : objective.getDestinyValueToUse().intValue();
        // one choice each turn
        boolean mayChoose = new AllAbilityOnTableProvidedByCondition(self, playerId, Filters.alien).isFulfilled(game.getGameState(), game.getModifiersQuerying())
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && x > 0 && mayChoose && GameConditions.isDuringBattle(game)
                && GameConditions.canTarget(game, self, Filters.and(Filters.location, Filters.occupies(playerId)))) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Add X to total ability");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            // "at a location you occupy for remainder of turn": any such location, not only the battle's
            action1.appendTargeting(
                    new ChooseCardOnTableEffect(action1, playerId, "Choose location you occupy", Filters.and(Filters.location, Filters.occupies(playerId))) {
                        @Override
                        protected void cardSelected(PhysicalCard location) {
                            action1.addAnimationGroup(location);
                            action1.appendEffect(
                                    new AddUntilEndOfTurnModifierEffect(action1,
                                            new TotalAbilityModifier(self, Filters.sameCardId(location), x, playerId),
                                            "Total ability +" + x + " at " + GameUtils.getCardLink(location)));
                        }
                    });
            actions.add(action1);
        }
        return actions;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        PhysicalCard objective = game.getGameState().getObjectivePlayed(playerId);
        final int x = objective == null || objective.getDestinyValueToUse() == null ? 0 : objective.getDestinyValueToUse().intValue();
        // one choice each turn
        boolean mayChoose = new AllAbilityOnTableProvidedByCondition(self, playerId, Filters.alien).isFulfilled(game.getGameState(), game.getModifiersQuerying())
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id2)
                && x > 0 && mayChoose && TriggerConditions.isResolvingBattleDamageAndAttrition(game, effectResult, playerId) && GameConditions.isBattleDamageRemaining(game, playerId)) {
            final OptionalGameTextTriggerAction action2 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Ignore battle damage");
            action2.appendUsage(
                    new OncePerTurnEffect(action2));
            action2.appendEffect(
                    new ReduceBattleDamageEffect(action2, playerId, x));
            actions.add(action2);
        }
        return actions;
    }
}
