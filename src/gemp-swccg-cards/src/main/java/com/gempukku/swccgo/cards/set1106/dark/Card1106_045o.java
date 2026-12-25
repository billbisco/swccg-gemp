package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.PreventEffectOnCardEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.CaptureCharacterFromLostPileEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.PutCardFromLostPileInUsedPileEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AboutToRemoveJustLostCardFromLostPileResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Title: Special Delivery (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * The character goes to a prison of your choice or to opponent's Used Pile.
 */
public class Card1106_045o extends Card1106_045 {
    public Card1106_045o() {
        super();
        setGameText("Deploy on table. If opponent's just lost character is about to be removed from the Lost Pile, you may lose 1 Force to imprison that character in any prison or place that character in opponent's Used Pile. If Carbonite Chamber Console on table, once per turn you may use 1 Force to [download] any Effect. [Immune to Alter]");
        setTextState(new TextState("1106_45", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__SPECIAL_DELIVERY_V__DEPLOY_EFFECT;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canSpot(game, self, Filters.Carbonite_Chamber_Console)
                && GameConditions.canUseForce(game, playerId, 1)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy an Effect from Reserve Deck");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.Effect, true));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        String opponent = game.getOpponent(playerId);
        if (TriggerConditions.isAboutToRemoveJustLostCardFromLostPile(game, effectResult, opponent,
                Filters.and(Filters.opponents(self), Filters.character))) {
            final AboutToRemoveJustLostCardFromLostPileResult result = (AboutToRemoveJustLostCardFromLostPileResult) effectResult;
            final PhysicalCard character = result.getCardToRemoveFromLostPile();
            final Collection<PhysicalCard> prisons = Filters.filterTopLocationsOnTable(game, Filters.prison);

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Imprison character or place in Used Pile");
            action.setActionMsg("Imprison " + GameUtils.getCardLink(character) + " or place it in Used Pile");
            // Pay cost(s)
            action.appendCost(
                    new LoseForceEffect(action, playerId, 1, true));
            // Perform result(s)
            action.appendEffect(
                    new PreventEffectOnCardEffect(action, result.getPreventableCardEffect(), character,
                            "Prevents " + GameUtils.getCardLink(character) + " from being removed from Lost Pile"));
            if (prisons.isEmpty()) {
                action.appendEffect(
                        new PutCardFromLostPileInUsedPileEffect(action, playerId, character, true));
            }
            else {
                action.appendEffect(
                        new PlayoutDecisionEffect(action, playerId,
                                new MultipleChoiceAwaitingDecision("Choose what to do with " + GameUtils.getCardLink(character), new String[]{"Imprison", "Place in Used Pile"}) {
                                    @Override
                                    protected void validDecisionMade(int index, String result) {
                                        if (index == 1) {
                                            action.appendEffect(
                                                    new PutCardFromLostPileInUsedPileEffect(action, playerId, character, true));
                                            return;
                                        }
                                        action.appendEffect(
                                                new ChooseCardOnTableEffect(action, playerId, "Choose prison", prisons) {
                                                    @Override
                                                    protected void cardSelected(PhysicalCard prison) {
                                                        action.appendEffect(
                                                                new CaptureCharacterFromLostPileEffect(action, character, prison).mayNotSeize());
                                                    }
                                                });
                                    }
                                }));
            }
            return Collections.singletonList(action);
        }
        return null;
    }
}
