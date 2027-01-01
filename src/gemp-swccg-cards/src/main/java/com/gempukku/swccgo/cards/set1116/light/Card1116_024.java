package com.gempukku.swccgo.cards.set1116.light;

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
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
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
 * Title: Blue Squadron 5
 */
public class Card1116_024 extends AbstractStarfighter {
    public Card1116_024() {
        super(Side.LIGHT, 2, 2, 4, null, 2, 4, 4, "Blue Squadron 5", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_16, Rarity.V);
        setVirtualSuffix(true);
        setLore("Blue Squadron B-wing. Ordered to lead attack on Executor. Drew enemy fighters away from strike force led by General Calrissian and Commander Antilles.");
        setGameText("Heroic. Permanent pilot provides ability of 2. When deployed, may play a Defensive Shield (and/or deploy a weapon on this starship) from under your Starting Effect (as if from hand).");
        addIcons(Icon.DEATH_STAR_II, Icon.PILOT, Icon.NAV_COMPUTER, Icon.SCOMP_LINK);
        addKeywords(Keyword.HEROIC, Keyword.BLUE_SQUADRON);
        addModelType(ModelType.B_WING);
    }

    @Override
    protected List<? extends AbstractPermanentAboard> getGameTextPermanentsAboard() {
        return Collections.singletonList(new AbstractPermanentPilot(2) {});
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();

        // Check condition(s)
        if (TriggerConditions.justDeployed(game, effectResult, self)) {
            final PhysicalCard startingEffect = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Starting_Effect));
            if (startingEffect != null) {

                Filter shield = Filters.and(Filters.Defensive_Shield, Filters.deployable(self, true, null, true, 0, null, null, null, null));
                if (GameConditions.hasStackedCards(game, startingEffect, shield)) {

                    final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OVS__BLUE_SQUADRON_5__PLAY_SHIELD);
                    action.setText("Play a Defensive Shield");
                    // Perform result(s)
                    action.appendEffect(
                            new PlayStackedDefensiveShieldEffect(action, startingEffect));
                    actions.add(action);
                }

                Filter weapon = Filters.and(Filters.weapon, Filters.deployableToTarget(self, Filters.sameCardId(self), false, 0));
                if (GameConditions.hasStackedCards(game, startingEffect, weapon)) {

                    final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OVS__BLUE_SQUADRON_5__DEPLOY_WEAPON);
                    action.setText("Deploy a weapon from under Starting Effect");
                    // Perform result(s)
                    action.appendEffect(
                            new DeployStackedCardToTargetEffect(action, startingEffect, Filters.weapon, Filters.sameCardId(self), false));
                    actions.add(action);
                }
            }
        }
        return actions;
    }
}
