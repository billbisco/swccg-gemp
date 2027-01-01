package com.gempukku.swccgo.logic.timing.actions.attack;

import com.gempukku.swccgo.game.asking.Happening;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.OpponentChoice;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.PlayOrder;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.List;

/**
 * An effect that asks a player to choose an action or pass.
 */
class AttackPlayerPlaysNextActionEffect extends AbstractSuccessfulEffect {

    /**
     * Creates an effect that asks a player to choose an action or pass.
     * @param action the action performing this effect
     */
    AttackPlayerPlaysNextActionEffect(AttackWeaponsSegmentAction action) {
        super(action);
    }

    @Override
    protected void doPlayEffect(final SwccgGame game) {
        final AttackWeaponsSegmentAction attackWeaponsSegmentAction = (AttackWeaponsSegmentAction) _action;

        // Whose turn it is now, for an undo and for asking the same player again: getNextPlayer moves on to the next one
        final PlayOrder orderBeforeAsking = attackWeaponsSegmentAction.getPlayOrder().copy();
        final String playerId = attackWeaponsSegmentAction.getPlayOrder().getNextPlayer();

        // Get the top-level actions that the player can perform
        final List<Action> playableActions = game.getActionsEnvironment().getTopLevelActions(playerId);

        game.getUserFeedback().sendAwaitingDecision(playerId,
                new CardActionSelectionDecision(1, "Choose weapons segment action to play or Pass", playableActions, playerId.equals(game.getGameState().getCurrentPlayerId()), false, false, false, game.mayRevert(playerId)) {
                    @Override
                    public void decisionMade(String result) throws DecisionResultInvalidException {
                        // Check if revert to previous game state was chosen
                        if ("revert".equalsIgnoreCase(result)) {
                            game.requestRevert(playerId,
                                    () -> checkPlayerAgain(game, attackWeaponsSegmentAction, orderBeforeAsking),
                                    () -> {
                                        attackWeaponsSegmentAction.appendEffect(new AttackCheckIfWeaponsSegmentFinishedEffect(attackWeaponsSegmentAction));
                                        checkPlayerAgain(game, attackWeaponsSegmentAction, orderBeforeAsking);
                                    });
                        } else {
                            attackWeaponsSegmentAction.appendEffect(
                                    new AttackCheckIfWeaponsSegmentFinishedEffect(attackWeaponsSegmentAction));

                            final Action picked = getSelectedAction(result);
                            if (picked != null) {
                                OpponentChoice.choose(game, picked, action -> {
                                    // Take game snapshot before top-level action performed
                                    String snapshotSourceCardInfo = action.getActionSource() != null ? (": " + GameUtils.getCardLink(action.getActionSource())) : "";
                                    takeSnapshot(game, attackWeaponsSegmentAction, orderBeforeAsking, playerId + " (weapons segment): " + action.getText() + snapshotSourceCardInfo);

                                    action.appendAfterEffect(new PassthruEffect(action) {
                                        @Override
                                        protected void doPlayEffect(SwccgGame game) {
                                            if (action.isChoosingTargetsComplete() || action.wasCarriedOut()) {
                                                attackWeaponsSegmentAction.setConsecutivePasses(0);
                                                attackWeaponsSegmentAction.setFirstAction(false);
                                            }
                                            // Action was aborted, check with same player again
                                            else {
                                                checkPlayerAgain(game, attackWeaponsSegmentAction, orderBeforeAsking);
                                            }
                                        }
                                    });
                                    // Add the action to the stack
                                    game.getActionsEnvironment().addActionToStack(action);
                                });
                            } else {
                                playerPassed(game, playerId, attackWeaponsSegmentAction, orderBeforeAsking);
                            }
                        }
                    }
                }.about(Happening.FIGHT)
        );
    }

    /** Takes a snapshot in which this player has not been asked yet: after an undo it is their turn again. */
    private static void takeSnapshot(SwccgGame game, AttackWeaponsSegmentAction attackWeaponsSegmentAction, PlayOrder orderBeforeAsking, String description) {
        PlayOrder orderAfterAsking = attackWeaponsSegmentAction.getPlayOrder();
        if (orderBeforeAsking != null)
            attackWeaponsSegmentAction.setPlayOrder(orderBeforeAsking);
        game.takeSnapshot(description);
        attackWeaponsSegmentAction.setPlayOrder(orderAfterAsking);
    }

    /**
     * This method is called when the player passes.
     * @param game the game
     * @param playerId the player that passed
     * @param attackWeaponsSegmentAction the weapon segment action
     * @param orderBeforeAsking the play order from before the player was asked
     */
    private void playerPassed(SwccgGame game, String playerId, AttackWeaponsSegmentAction attackWeaponsSegmentAction, PlayOrder orderBeforeAsking) {
        // Take game snapshot before player passed
        takeSnapshot(game, attackWeaponsSegmentAction, orderBeforeAsking, playerId + " (weapons segment): Pass");

        attackWeaponsSegmentAction.setConsecutivePasses(attackWeaponsSegmentAction.getConsecutivePasses() + 1);
        attackWeaponsSegmentAction.setFirstAction(false);
    }

    /**
     * This method if the same player should be asked again to choose an action or pass.
     * @param attackWeaponsSegmentAction the weapon segment action
     * @param orderBeforeAsking the play order from before the player was asked
     */
    private void checkPlayerAgain(SwccgGame game, AttackWeaponsSegmentAction attackWeaponsSegmentAction, PlayOrder orderBeforeAsking) {
        game.getUserFeedback().askAgain();
        attackWeaponsSegmentAction.setPlayOrder(orderBeforeAsking.copy());
    }
}
