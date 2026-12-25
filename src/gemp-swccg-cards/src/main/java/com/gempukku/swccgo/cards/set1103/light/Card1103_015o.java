package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.ReduceForceLossEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.PlaceCardsOutOfPlayFromLostPileEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AboutToLoseForceResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Merc Sunlet (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Needs more cards in your Lost Pile than opponent has (equal is not enough). You may not play Out Of Commission; opponent still may.
 */
public class Card1103_015o extends Card1103_015 {
    public Card1103_015o() {
        super();
        setGameText("Deploy on table. While you have more cards in your Lost Pile than your opponent, and you are about to lose Force, you may use X Force and place X cards of your choice from your Lost Pile out of play to reduce Force loss by X. You may not play Out Of Commission. [Immune to Alter]");
        setTextState(new TextState("1103_15", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isAboutToLoseForce(game, effectResult, playerId)
                && GameConditions.canReduceForceLoss(game)
                && GameConditions.isTrueForNoOpponent(game, playerId, opponent -> GameConditions.numCardsInLostPile(game, opponent) >= GameConditions.numCardsInLostPile(game, playerId))) {
            AboutToLoseForceResult result = (AboutToLoseForceResult) effectResult;
            if (!result.isCannotBeReduced(game)) {
                final int lostPileSize = GameConditions.numCardsInLostPile(game, playerId);
                final int maxForceToUse = GameConditions.forceAvailableToUse(game, playerId);
                final int maxX = Math.min(lostPileSize, maxForceToUse);
                if (maxX > 0) {
                    final int defaultX = Math.min(maxX, (int) Math.ceil(result.getForceLossAmount(game)));
                    final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
                    action.setText("Reduce Force loss");
                    action.appendCost(
                            new PlayoutDecisionEffect(action, playerId,
                                    new IntegerAwaitingDecision("Choose X (use X Force and place X Lost Pile cards out of play)", 1, maxX, defaultX) {
                                        @Override
                                        public void decisionMade(final int x) throws DecisionResultInvalidException {
                                            action.appendCost(
                                                    new UseForceEffect(action, playerId, x));
                                            action.appendCost(
                                                    new PlaceCardsOutOfPlayFromLostPileEffect(action, playerId, playerId, x, x, false));
                                            action.appendEffect(
                                                    new ReduceForceLossEffect(action, playerId, x));
                                        }
                                    }
                            ));
                    return Collections.singletonList(action);
                }
            }
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(final SwccgGame game, Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotPlayModifier(self, Filters.Out_Of_Commission, self.getOwner()));
        return modifiers;
    }
}
