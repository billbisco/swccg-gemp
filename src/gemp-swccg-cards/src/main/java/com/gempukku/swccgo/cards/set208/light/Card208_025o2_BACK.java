package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.PeekAtTopCardsOfReserveDeckAndChooseCardsToTakeIntoHandEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Variable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromOffTableEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.RetrieveCardEffect;
import com.gempukku.swccgo.logic.effects.ShuffleReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.StackActionEffect;
import com.gempukku.swccgo.logic.effects.choose.StackCardFromHandEffect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 8
 * Text state: 208_25o2_BACK (docs/legacy-versions.md "Text states")
 * <p>
 * He Will Bring Balance before June 2023: the card opponent stacks on I Feel The Conflict is not face down, so both players
 * see it.
 */
public class Card208_025o2_BACK extends Card208_025_BACK {
    public Card208_025o2_BACK() {
        setGameText("While this side up, once during your control phase, may peek at up to X cards from the top of your Reserve Deck, where X = number of battlegrounds you occupy; take one into hand and shuffle your Reserve Deck. During your draw phase, may retrieve any one card; opponent may stack a card from hand on I Feel The Conflict to place that card out of play instead. Flip this card (unless Vader crossed over) if opponent's character of ability > 4 at a battleground site or you do not have Luke (or a Jedi) at a battleground site.");
        setTextState(new TextState("208_25_BACK", "PC-E5",
                "PC card image, 12 December 2022: 0 side only",
                LocalDate.of(2022, 12, 12), LocalDate.of(2023, 6, 18)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();

        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;

        // Check condition(s)
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.CONTROL)
                && GameConditions.hasReserveDeck(game, playerId)) {
            final int maxValueOfX = (int) Math.min(game.getModifiersQuerying().getVariableValue(game.getGameState(), self, Variable.X,
                    Filters.countTopLocationsOnTable(game, Filters.and(Filters.battleground, Filters.occupies(playerId)))),
                    game.getGameState().getReserveDeckSize(playerId));
            if (maxValueOfX > 0) {

                final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
                action.setText("Peek at top cards of Reserve Deck");
                // Update usage limit(s)
                action.appendUsage(
                        new OncePerPhaseEffect(action));
                // Perform result(s)
                action.appendEffect(
                        new PlayoutDecisionEffect(action, playerId,
                                new IntegerAwaitingDecision("Choose number of cards to peek at", 1, maxValueOfX, maxValueOfX) {
                                    @Override
                                    public void decisionMade(final int numToPeekAt) {
                                        action.appendEffect(
                                                new PeekAtTopCardsOfReserveDeckAndChooseCardsToTakeIntoHandEffect(action, playerId, numToPeekAt, 1, 1));
                                        action.appendEffect(
                                                new ShuffleReserveDeckEffect(action));
                                    }
                                }
                        ));
                actions.add(action);
            }
        }

        gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_2;

        // Check condition(s)
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.DRAW)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setOpponentMeant(game.getOpponent(playerId));
            action.setText("Retrieve a card");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new RetrieveCardEffect(action, playerId, Filters.any) {
                        @Override
                        protected void cardRetrieved(final PhysicalCard retrievedCard) {
                            final GameState gameState = game.getGameState();
                            final String opponent = game.getOpponent(playerId);
                            if (GameConditions.hasHand(game, opponent)
                                    && GameConditions.canBePlacedOutOfPlay(game, retrievedCard)) {
                                final PhysicalCard iFeelTheConflict = Filters.findFirstActive(game, self, Filters.I_Feel_The_Conflict);
                                if (iFeelTheConflict != null) {
                                    // Ask player to Use Force or retrieval is canceled
                                    action.appendEffect(
                                            new PlayoutDecisionEffect(action, opponent,
                                                    new YesNoDecision("Do you want to stack a card from hand on " + GameUtils.getCardLink(iFeelTheConflict) + " to place " + GameUtils.getCardLink(retrievedCard) + " out of play") {
                                                        @Override
                                                        protected void yes() {
                                                            SubAction subAction = new SubAction(action, opponent);
                                                            subAction.appendCost(
                                                                    new StackCardFromHandEffect(subAction, opponent, iFeelTheConflict, Filters.any, false, false, false, false, false));
                                                            subAction.appendEffect(
                                                                    new PlaceCardOutOfPlayFromOffTableEffect(subAction, retrievedCard));
                                                            action.appendEffect(
                                                                    new StackActionEffect(action, subAction));
                                                        }

                                                        @Override
                                                        protected void no() {
                                                            gameState.sendMessage(opponent + " chooses to not stack a card from hand on " + GameUtils.getCardLink(iFeelTheConflict));
                                                        }
                                                    }
                                            )
                                    );
                                }
                            }
                        }
                    }
            );
            actions.add(action);
        }
        return actions;
    }
}
