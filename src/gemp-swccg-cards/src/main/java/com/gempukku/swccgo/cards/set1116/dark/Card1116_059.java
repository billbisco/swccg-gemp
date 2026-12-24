package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.cards.AbstractPermanentAboard;
import com.gempukku.swccgo.cards.AbstractPermanentPilot;
import com.gempukku.swccgo.cards.AbstractStarfighter;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.choose.ChooseStackedCardEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployStackedCardToTargetEffect;
import com.gempukku.swccgo.logic.effects.choose.PlayStackedDefensiveShieldEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Starship
 * Subtype: Starfighter
 * Title: Onyx 2 (V)
 */
public class Card1116_059 extends AbstractStarfighter {
    public Card1116_059() {
        super(Side.DARK, 2, 2, 4, null, 4, 3, 4, Title.Onyx_2, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_16, Rarity.V);
        setVirtualSuffix(true);
        setLore("Part of limited production run of TIE defenders. Testing of the prototype defender indicated the need for a more powerful hyperdrive, which was added for this production model.");
        setGameText("Heroic. Permanent pilot provides ability of 2. When deployed, may play a Defensive Shield (and/or deploy a non-cannon weapon on this starship) from under your Starting Effect (as if from hand).");
        addIcons(Icon.DEATH_STAR_II, Icon.PILOT, Icon.NAV_COMPUTER);
        addKeywords(Keyword.ONYX_SQUADRON, Keyword.HEROIC);
        addModelType(ModelType.TIE_DEFENDER);
    }

    @Override
    protected List<? extends AbstractPermanentAboard> getGameTextPermanentsAboard() {
        return Collections.singletonList(new AbstractPermanentPilot(2) {});
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggersEvenIfUnpiloted(String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (!TriggerConditions.justDeployed(game, effectResult, self)) {
            return null;
        }
        PhysicalCard startingEffect = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Starting_Effect));
        if (startingEffect == null) {
            return null;
        }

        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();

        Filter shieldFilter = Filters.and(Filters.Defensive_Shield, Filters.playable(self));
        if (GameConditions.hasStackedCards(game, startingEffect, shieldFilter)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
            action.setText("Play a Defensive Shield");
            // Choose target(s)
            action.appendTargeting(
                    new ChooseStackedCardEffect(action, playerId, startingEffect, shieldFilter) {
                        @Override
                        protected void cardSelected(PhysicalCard selectedCard) {
                            // Perform result(s)
                            action.appendEffect(
                                    new PlayStackedDefensiveShieldEffect(action, self, selectedCard));
                        }
                    }
            );
            actions.add(action);
        }

        Filter weaponFilter = Filters.and(Filters.weapon, Filters.not(Filters.cannon));
        if (GameConditions.hasStackedCards(game, startingEffect, Filters.and(weaponFilter, Filters.deployableToTarget(self, Filters.sameCardId(self), false, 0)))) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
            action.setText("Deploy a non-cannon weapon on this starship");
            // Perform result(s)
            action.appendEffect(
                    new DeployStackedCardToTargetEffect(action, startingEffect, weaponFilter, Filters.sameCardId(self), false));
            actions.add(action);
        }
        return actions;
    }
}
