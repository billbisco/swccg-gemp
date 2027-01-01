package com.gempukku.swccgo.logic.timing.processes.turn.general;

import com.gempukku.swccgo.game.asking.Happening;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.OpponentChoice;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.PlayOrder;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;

import java.util.ArrayList;
import java.util.List;

/**
 * The game process for allowing players to perform phase actions during a phase.
 */
public class PlayersPlayPhaseActionsInOrderGameProcess implements GameProcess {
    private PlayOrder _playOrder;
    private int _consecutivePasses;
    private GameProcess _followingGameProcess;
    private GameProcess _nextProcess;
    private String _playerAsked;
    private String _playerAfter;
    private GameProcess _askingAgain;

    /**
     * Creates a game process for allowing players to perform phase actions during a phase.
     * @param playOrder the player order
     * @param consecutivePasses the current number of consecutive passes
     * @param followingGameProcess the game process to perform after this game process completes
     */
    public PlayersPlayPhaseActionsInOrderGameProcess(PlayOrder playOrder, int consecutivePasses, GameProcess followingGameProcess) {
        _playOrder = playOrder;
        _consecutivePasses = consecutivePasses;
        _followingGameProcess = followingGameProcess;
    }

    @Override
    public void process(final SwccgGame game) {
        final String playerId = _playOrder.getNextPlayer();
        _playerAsked = playerId;
        _playerAfter = _playOrder.getNextPlayer();
        _askingAgain = samePlayerAgain(game);
        _nextProcess = samePlayerAgain(game);

        // Gather any top-level actions the player can perform
        final List<Action> playableActions = game.getActionsEnvironment().getTopLevelActions(playerId);

        // Ask the player to choose an action or pass
        game.getUserFeedback().sendAwaitingDecision(playerId,
                new CardActionSelectionDecision(1, "Choose " + game.getGameState().getCurrentPhase().getHumanReadable() + " action or Pass" + whyNoForceDrain(game, playerId), playableActions, playerId.equals(game.getGameState().getCurrentPlayerId()), true, false, false, game.mayRevert(playerId)) {
                    @Override
                    public void decisionMade(String result) throws DecisionResultInvalidException {
                        // Check if revert to previous game state was chosen
                        if ("revert".equalsIgnoreCase(result)) {
                            game.requestRevert(playerId, () -> checkPlayerAgain(game));
                        }
                        else {
                            final Action picked = getSelectedAction(result);
                            if (picked != null) {
                                OpponentChoice.choose(game, picked, action -> {

                                    // Take game snapshot before top-level action performed
                                    String snapshotSourceCardInfo = action.getActionSource() != null ? (": " + GameUtils.getCardLink(action.getActionSource())) : "";
                                    game.takeSnapshot(playerId + ": " + action.getText() + snapshotSourceCardInfo);

                                    action.appendAfterEffect(new PassthruEffect(action) {
                                        @Override
                                        protected void doPlayEffect(SwccgGame game) {
                                            if (action.isChoosingTargetsComplete() || action.wasCarriedOut()) {
                                                _nextProcess = new PlayersPlayPhaseActionsInOrderGameProcess(game.getGameState().getPlayerOrder().getPlayOrder(_playerAfter, true), 0, _followingGameProcess);
                                            }
                                            // Action was aborted, check with same player again
                                            else {
                                                checkPlayerAgain(game);
                                            }
                                        }
                                    });
                                    game.getActionsEnvironment().addActionToStack(action);
                                });
                            } else {
                                // If this is the player's Activate phase, and no Force was activated (but could have been),
                                // check if the player meant to click Pass.
                                if (game.getGameState().getCurrentPlayerId().equals(playerId) && game.getGameState().getCurrentPhase() == Phase.ACTIVATE
                                        && !game.getModifiersQuerying().isActivatingForceProhibited(game.getGameState(), playerId) && game.getGameState().getReserveDeckSize(playerId) > 0
                                        && game.getModifiersQuerying().getForceActivatedThisTurn(playerId, false) == 0) {

                                    game.getUserFeedback().sendAwaitingDecision(playerId,
                                            new YesNoDecision("You have not activated Force. Do you want to Pass?") {
                                                @Override
                                                protected void yes() {
                                                    playerPassed(game, playerId);
                                                }

                                                @Override
                                                protected void no() {
                                                    checkPlayerAgain(game);
                                                }
                                            });
                                } else {
                                    playerPassed(game, playerId);
                                }
                            }
                        }
                    }
                }.about(Happening.PHASE)
        );
    }

    /** Names the locations where the player could drain, if a partner had not drained every opponent there this round. */
    private static String whyNoForceDrain(SwccgGame game, String playerId) {
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        if (seats == null || game.getGameState().getCurrentPhase() != Phase.CONTROL || !playerId.equals(game.getGameState().getCurrentPlayerId()))
            return "";
        List<String> locations = new ArrayList<>();
        for (PhysicalCard location : game.getGameState().getTopLocations()) {
            if (!seats.canBeForceDrained(location, playerId) && !game.getModifiersQuerying().isForceDrainAttemptedThisTurn(location)
                    && Filters.controlsForForceDrain(playerId).accepts(game, location))
                locations.add(GameUtils.getCardLink(location));
        }
        return locations.isEmpty() ? "" : " (your team already drained every opponent this round at " + String.join(", ", locations) + ")";
    }

    /**
     * This method is called if the player passed.
     * @param game the game
     * @param playerId the player that passed
     */
    private void playerPassed(SwccgGame game, String playerId) {
        // Take game snapshot before player passed
        // (with more than two players there would soon be nothing but passes to revert to)
        if (game.getGameState().getSeatsInPlay() == null || playerId.equals(game.getGameState().getCurrentPlayerId()))
            game.takeSnapshot(playerId + ": Pass");

        if (_consecutivePasses + 1 >= _playOrder.getPlayerCount())
            _nextProcess = _followingGameProcess;
        else
            _nextProcess = new PlayersPlayPhaseActionsInOrderGameProcess(game.getGameState().getPlayerOrder().getPlayOrder(_playerAfter, true), _consecutivePasses + 1, _followingGameProcess);
    }

    /**
     * This method if the same player should be asked again to choose an action or pass.
     * @param game the game
     */
    private void checkPlayerAgain(SwccgGame game) {
        game.getUserFeedback().askAgain();
        _nextProcess = samePlayerAgain(game);
    }

    private GameProcess samePlayerAgain(SwccgGame game) {
        return new PlayersPlayPhaseActionsInOrderGameProcess(game.getGameState().getPlayerOrder().getPlayOrder(_playerAsked, true), _consecutivePasses, _followingGameProcess);
    }

    @Override
    public GameProcess askingAgain() {
        return _askingAgain;
    }

    @Override
    public GameProcess getNextProcess() {
        return _nextProcess;
    }
}
