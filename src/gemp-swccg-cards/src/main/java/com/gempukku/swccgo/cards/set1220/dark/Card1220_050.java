package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.effects.ModifyTotalWeaponDestinyEffect;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.PlaceCardInLostPileFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeExcludedFromBattle;
import com.gempukku.swccgo.logic.modifiers.MayNotTargetToBeLostModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 2
 * Type: Effect
 * Title: Vader's Bounty
 */
public class Card1220_050 extends AbstractNormalEffect {
    public Card1220_050() {
        super(Side.DARK, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Vaders_Bounty, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_BLOCK_2, Rarity.V);
        setVirtualSuffix(true);
        setLore("'We would be honored if you would join us.'");
        setGameText("Deploy on table. Slave I is destiny +2 when drawn for weapon or battle destiny. During battle: while non-[Reflections 3] Boba Fett with Vader, neither may be excluded or lost until the damage segment, and may place this Effect in Lost Pile to make Boba Fett's total weapon destiny +3.");
        addKeyword(Keyword.BOUNTY);
        addIcons(Icon.CLOUD_CITY);
    }

    private static Filter nonReflections3BobaWithVader(PhysicalCard self) {
        return Filters.and(Filters.Boba_Fett, Filters.not(Icon.REFLECTIONS_III), Filters.participatingInBattle, Filters.with(self, Filters.Vader));
    }

    /**
     * "During battle, while non-[Reflections 3] Boba Fett with Vader, neither may be excluded or lost until the damage
     * segment", also when they come together in the course of the battle.
     */
    public static List<Modifier> bobaAndVaderStayInBattle(final PhysicalCard self) {
        Filter bobaAndVader = Filters.or(nonReflections3BobaWithVader(self),
                Filters.and(Filters.Vader, Filters.participatingInBattle, Filters.with(self, Filters.and(Filters.Boba_Fett, Filters.not(Icon.REFLECTIONS_III)))));
        Condition beforeDamageSegment = new Condition() {
            @Override
            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                return gameState.isDuringBattle() && !gameState.getBattleState().isReachedDamageSegment();
            }
        };
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotBeExcludedFromBattle(self, bobaAndVader));
        modifiers.add(new MayNotTargetToBeLostModifier(self, bobaAndVader, beforeDamageSegment));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DestinyWhenDrawnForWeaponDestinyModifier(self, Filters.Slave_I, 2));
        modifiers.add(new DestinyWhenDrawnForBattleDestinyModifier(self, Filters.Slave_I, 2));
        modifiers.addAll(bobaAndVaderStayInBattle(self));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // One total weapon destiny, so it is used while Boba Fett's weapon destiny is being drawn
        if (TriggerConditions.isAboutToCompleteWeaponDestinyDraw(game, effectResult)
                && GameConditions.isDuringWeaponFiringAtTarget(game, Filters.weaponBeingFiredBy(nonReflections3BobaWithVader(self)), Filters.any)
                && GameConditions.isDuringBattle(game)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Place in Lost Pile to add 3 to Boba Fett's total weapon destiny");
            action.appendCost(
                    new PlaceCardInLostPileFromTableEffect(action, self));
            action.appendEffect(
                    new ModifyTotalWeaponDestinyEffect(action, 3));
            return Collections.singletonList(action);
        }
        return null;
    }
}
