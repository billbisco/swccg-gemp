package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.choose.ChooseStackedCardEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployStackedCardToTargetEffect;
import com.gempukku.swccgo.logic.effects.choose.PlayStackedDefensiveShieldEffect;
import com.gempukku.swccgo.logic.modifiers.FiresForFreeModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Sergeant Doallyn (V)
 * Text state: o (Original Virtual Set 16 slip (by 18 August 2008); docs/legacy-versions.md "Text states")
 * <p>
 * A Vibro-Ax may also deploy on him from under your Starting Effect. Otherwise it does not deploy free.
 */
public class Card1116_036o extends Card1116_036 {
    public Card1116_036o() {
        super();
        setGameText("Heroic. Smuggler. When deployed, may play a Defensive Shield (and/or deploy a Vibro-Ax on him for free) from under your Starting Effect (as if from hand). When using a Vibro-Ax, it fires for free. Immune to attrition < 4.");
        setMatchingWeaponFilter(Filters.none);
        setTextState(new TextState("1116_36", "Printed",
                "Original Virtual Set 16 slip (by 18 August 2008)",
                LocalDate.of(2008, 8, 18), LocalDate.of(2008, 12, 31)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        final PhysicalCard startingEffect = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Starting_Effect));
        if (startingEffect == null)
            return actions;
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.justDeployed(game, effectResult, self) && GameConditions.hasStackedCards(game, startingEffect, Filters.and(Filters.Defensive_Shield, Filters.playable(self)))) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Play a Defensive Shield");
            action1.appendTargeting(
                    new ChooseStackedCardEffect(action1, playerId, startingEffect, Filters.and(Filters.Defensive_Shield, Filters.playable(self))) {
                        @Override
                        protected void cardSelected(PhysicalCard selectedCard) {
                            action1.appendEffect(
                                    new PlayStackedDefensiveShieldEffect(action1, self, selectedCard));
                        }
                    });
            actions.add(action1);
        }
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (TriggerConditions.justDeployed(game, effectResult, self) && GameConditions.canDeployStackedCardToTarget(game, self, startingEffect, Filters.Vibro_Ax, Filters.sameCardId(self), true)) {
            final OptionalGameTextTriggerAction action2 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Deploy Vibro-Ax from under Starting Effect");
            action2.appendEffect(
                    new DeployStackedCardToTargetEffect(action2, startingEffect, Filters.Vibro_Ax, Filters.sameCardId(self), true));
            actions.add(action2);
        }
        return actions;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 4));
        modifiers.add(new FiresForFreeModifier(self, Filters.and(Filters.Vibro_Ax, Filters.attachedTo(self))));
        return modifiers;
    }
}
