package com.gempukku.swccgo.logic.timing.actions.battle;

import com.gempukku.swccgo.game.asking.Happening;
import com.gempukku.swccgo.game.seats.SideTurns;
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
class BattlePlayerPlaysNextActionEffect extends AbstractSuccessfulEffect {

    /**
     * Creates an effect that asks a player to choose an action or pass.
     * @param action the action performing this effect
     */
    BattlePlayerPlaysNextActionEffect(BattleWeaponsSegmentAction action) {
        super(action);
    }

    @Override
    protected void doPlayEffect(final SwccgGame game) {
        final BattleWeaponsSegmentAction battleWeaponsSegmentAction = (BattleWeaponsSegmentAction) _action;

        final SideTurns sideTurns = battleWeaponsSegmentAction.getSideTurns();
        // Whose turn it is now, for an undo and for asking the same player again: getNextPlayer moves on to the next one
        final PlayOrder orderBeforeAsking = sideTurns != null ? null : battleWeaponsSegmentAction.getPlayOrder().copy();
        final String playerId = sideTurns != null ? sideTurns.next() : battleWeaponsSegmentAction.getPlayOrder().getNextPlayer();
        // If this is the first weapons segment action, check if the same player performs the second weapons segment action
        if (sideTurns == null && battleWeaponsSegmentAction.isFirstAction() && game.getGameState().getBattleState().isTakingFirstTwoWeaponsSegmentActions(playerId)) {
            battleWeaponsSegmentAction.getPlayOrder().askSamePlayerAgain();
        }

        if (sideTurns != null)
            game.getGameState().getBattleState().setAsked(playerId, sideTurns.getActed(), sideTurns.getPassed());

        // Get the top-level actions that the player can perform
        final List<Action> playableActions = game.getActionsEnvironment().getTopLevelActions(playerId);

        game.getUserFeedback().sendAwaitingDecision(playerId,
                new CardActionSelectionDecision(1, "Choose weapons segment action to play or Pass", playableActions, playerId.equals(game.getGameState().getCurrentPlayerId()), false, false, false, game.mayRevert(playerId)) {
                    @Override
                    public void decisionMade(String result) throws DecisionResultInvalidException {
                        // Check if revert to previous game state was chosen
                        if ("revert".equalsIgnoreCase(result)) {
                            game.requestRevert(playerId,
                                    () -> checkPlayerAgain(game, battleWeaponsSegmentAction, orderBeforeAsking),
                                    () -> {
                                        battleWeaponsSegmentAction.appendEffect(new BattleCheckIfWeaponsSegmentFinishedEffect(battleWeaponsSegmentAction));
                                        checkPlayerAgain(game, battleWeaponsSegmentAction, orderBeforeAsking);
                                    });
                        } else {
                            battleWeaponsSegmentAction.appendEffect(
                                    new BattleCheckIfWeaponsSegmentFinishedEffect(battleWeaponsSegmentAction));

                            final Action picked = getSelectedAction(result);
                            if (picked != null) {
                                OpponentChoice.choose(game, picked, action -> {
                                    // Take game snapshot before top-level action performed
                                    String snapshotSourceCardInfo = action.getActionSource() != null ? (": " + GameUtils.getCardLink(action.getActionSource())) : "";
                                    takeSnapshot(game, battleWeaponsSegmentAction, orderBeforeAsking, playerId + " (weapons segment): " + action.getText() + snapshotSourceCardInfo);

                                    action.appendAfterEffect(new PassthruEffect(action) {
                                        @Override
                                        protected void doPlayEffect(SwccgGame game) {
                                            if (action.isChoosingTargetsComplete() || action.wasCarriedOut()) {
                                                if (battleWeaponsSegmentAction.getSideTurns() != null)
                                                    battleWeaponsSegmentAction.getSideTurns().acted();
                                                battleWeaponsSegmentAction.setConsecutivePasses(0);
                                                battleWeaponsSegmentAction.setFirstAction(false);
                                            }
                                            // Action was aborted, check with same player again
                                            else {
                                                checkPlayerAgain(game, battleWeaponsSegmentAction, orderBeforeAsking);
                                            }
                                        }
                                    });
                                    // Add the action to the stack
                                    game.getActionsEnvironment().addActionToStack(action);
                                });
                            } else {
                                playerPassed(game, playerId, battleWeaponsSegmentAction, orderBeforeAsking);
                            }
                        }
                    }
                }.about(Happening.FIGHT)
        );
    }

    /** Takes a snapshot in which this player has not been asked yet: after an undo it is their turn again. */
    private static void takeSnapshot(SwccgGame game, BattleWeaponsSegmentAction battleWeaponsSegmentAction, PlayOrder orderBeforeAsking, String description) {
        PlayOrder orderAfterAsking = battleWeaponsSegmentAction.getPlayOrder();
        if (orderBeforeAsking != null)
            battleWeaponsSegmentAction.setPlayOrder(orderBeforeAsking);
        game.takeSnapshot(description);
        battleWeaponsSegmentAction.setPlayOrder(orderAfterAsking);
    }

    /**
     * This method is called when the player passes.
     * @param game the game
     * @param playerId the player that passed
     * @param battleWeaponsSegmentAction the weapon segment action
     * @param orderBeforeAsking the play order from before the player was asked
     */
    private void playerPassed(SwccgGame game, String playerId, BattleWeaponsSegmentAction battleWeaponsSegmentAction, PlayOrder orderBeforeAsking) {
        // Take game snapshot before player passed
        takeSnapshot(game, battleWeaponsSegmentAction, orderBeforeAsking, playerId + " (weapons segment): Pass");

        if (battleWeaponsSegmentAction.getSideTurns() != null)
            battleWeaponsSegmentAction.getSideTurns().passed();
        battleWeaponsSegmentAction.setConsecutivePasses(battleWeaponsSegmentAction.getConsecutivePasses() + 1);
        battleWeaponsSegmentAction.setFirstAction(false);
    }

    /**
     * This method if the same player should be asked again to choose an action or pass.
     * @param battleWeaponsSegmentAction the weapon segment action
     * @param orderBeforeAsking the play order from before the player was asked
     */
    private void checkPlayerAgain(SwccgGame game, BattleWeaponsSegmentAction battleWeaponsSegmentAction, PlayOrder orderBeforeAsking) {
        game.getUserFeedback().askAgain();
        if (battleWeaponsSegmentAction.getSideTurns() != null)
            battleWeaponsSegmentAction.getSideTurns().askAgain();
        else
            battleWeaponsSegmentAction.setPlayOrder(orderBeforeAsking.copy());
    }
}
