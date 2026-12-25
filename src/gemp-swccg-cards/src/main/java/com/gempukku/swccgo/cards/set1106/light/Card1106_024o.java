package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.NumTimesPerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.StackCardFromLostPileEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromLostPileEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Weapons Display (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Only during your turn; the end-of-turn card is stacked here or taken into hand, and each stacked card lets you relocate one card in your move phase.
 */
public class Card1106_024o extends Card1106_024 {
    public Card1106_024o() {
        super();
        setGameText("Plays on table. During your turn, opponent loses 2 Force each time they exclude any character(s) from battle. At end of opponent's turn, if you control two battlegrounds (a site and a system), and your opponent deployed a card with ability this turn and did not battle, randomly select a card from your Lost Pile and then place it here or take it into hand. During your move phase, you may relocate X characters, ships, and vehicles for free to locations the opponent occupies, where X = the number of cards stacked here.");
        setTextState(new TextState("1106_24", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        String opponent = game.getOpponent(self.getOwner());
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;

        // Check condition(s)
        if (GameConditions.isDuringYourTurn(game, self)
                && TriggerConditions.justExcludedFromBattle(game, effectResult, opponent, Filters.character)) {

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Make " + opponent + " lose 2 Force");
            // Perform result(s)
            action.appendEffect(
                    new LoseForceEffect(action, opponent, 2));
            return Collections.singletonList(action);
        }
        return selectFromLostPile(game, effectResult, self, gameTextSourceCardId);
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    private List<RequiredGameTextTriggerAction> selectFromLostPile(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        final String playerId = self.getOwner();

        // "Randomly select a card from your Lost Pile and then place it here or take it into hand": not a "may"
        if (TriggerConditions.isEndOfOpponentsTurn(game, effectResult, self)
                && GameConditions.hasDeployedAtLeastXCardsWithAbilityThisTurn(game, game.getOpponent(self.getOwner()), 1, Filters.any)
                && !GameConditions.hasInitiatedBattleThisTurn(game, game.getOpponent(self.getOwner()))
                && GameConditions.controls(game, playerId, Filters.battleground_site)
                && GameConditions.controls(game, playerId, Filters.battleground_system)
                && GameConditions.hasLostPile(game, playerId)) {
            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
            action.setPerformingPlayer(playerId);
            action.setText("Randomly select card from Lost Pile");
            action.setActionMsg("Randomly select a card from Lost Pile to stack here or take into hand");
            final PhysicalCard selected = GameUtils.getRandomCards(game, game.getGameState().getLostPile(playerId), 1).get(0);
            action.appendEffect(
                    new PlayoutDecisionEffect(action, playerId,
                            new MultipleChoiceAwaitingDecision("Choose where to place " + GameUtils.getCardLink(selected), new String[]{"Stack here", "Take into hand"}) {
                                @Override
                                protected void validDecisionMade(int index, String result) {
                                    if (index == 0)
                                        action.appendEffect(
                                                new StackCardFromLostPileEffect(action, self, Filters.sameCardId(selected), false));
                                    else
                                        action.appendEffect(
                                                new TakeCardIntoHandFromLostPileEffect(action, playerId, selected, false, true));
                                }
                            }));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_2;
        int x = game.getGameState().getStackedCards(self).size();
        final Filter opponentOccupies = Filters.and(Filters.location, Filters.occupies(game.getOpponent(playerId)));
        final Filter yourCard = Filters.and(Filters.your(self), Filters.or(Filters.character, Filters.starship, Filters.vehicle), Filters.canBeRelocatedToLocation(opponentOccupies, true, 0));
        // Check condition(s)
        if (x > 0
                && GameConditions.isDuringYourPhase(game, self, Phase.MOVE)
                && GameConditions.isNumTimesPerTurn(game, self, playerId, x, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canTarget(game, self, yourCard)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Relocate card to location opponent occupies");
            action.appendUsage(
                    new NumTimesPerTurnEffect(action, x));
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose character, starship, or vehicle", yourCard) {
                        @Override
                        protected void cardTargeted(int targetGroupId, final PhysicalCard cardToRelocate) {
                            action.appendTargeting(
                                    new ChooseCardOnTableEffect(action, playerId, "Choose location", Filters.and(opponentOccupies, Filters.locationCanBeRelocatedTo(cardToRelocate, true, false, false, 0, false))) {
                                        @Override
                                        protected void cardSelected(final PhysicalCard location) {
                                            action.addAnimationGroup(cardToRelocate);
                                            action.allowResponses("Relocate " + GameUtils.getCardLink(cardToRelocate) + " to " + GameUtils.getCardLink(location),
                                                    new UnrespondableEffect(action) {
                                                        @Override
                                                        protected void performActionResults(Action targetingAction) {
                                                            action.appendEffect(
                                                                    new RelocateBetweenLocationsEffect(action, cardToRelocate, location));
                                                        }
                                                    });
                                        }
                                    });
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }
}
