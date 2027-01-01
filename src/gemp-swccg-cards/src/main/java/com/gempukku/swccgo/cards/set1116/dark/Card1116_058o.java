package com.gempukku.swccgo.cards.set1116.dark;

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
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Myn Kyneugh (V)
 * Text state: o (Original Virtual Set 16 slip (26 July 2008); docs/legacy-versions.md "Text states")
 * <p>
 * A Force Pike may also deploy on him from under your Starting Effect.
 */
public class Card1116_058o extends Card1116_058 {
    public Card1116_058o() {
        super();
        setGameText("Heroic. When deployed, may play a Defensive Shield (and/or deploy a Force Pike) from under your Starting Effect (as if from hand). When using a Force Pike, it fires for free and his total weapon destiny is +1. Immune to attrition < 4.");
        setMatchingWeaponFilter(Filters.none);
        setTextState(new TextState("1116_58", "Printed",
                "Original Virtual Set 16 slip (26 July 2008)",
                LocalDate.of(2008, 7, 26), LocalDate.of(2008, 12, 31)));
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
        if (TriggerConditions.justDeployed(game, effectResult, self) && GameConditions.canDeployStackedCardToTarget(game, self, startingEffect, Filters.Force_pike, Filters.sameCardId(self), false)) {
            final OptionalGameTextTriggerAction action2 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Deploy Force Pike from under Starting Effect");
            action2.appendEffect(
                    new DeployStackedCardToTargetEffect(action2, startingEffect, Filters.Force_pike, Filters.sameCardId(self), false));
            actions.add(action2);
        }
        return actions;
    }
}
