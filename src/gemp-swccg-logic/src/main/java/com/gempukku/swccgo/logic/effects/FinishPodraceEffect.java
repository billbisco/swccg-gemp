package com.gempukku.swccgo.logic.effects;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.StandardEffect;
import com.gempukku.swccgo.logic.timing.results.PodraceFinishedResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


/**
 * An effect that finishes the current Podrace.
 */
public class FinishPodraceEffect extends AbstractSubActionEffect {
    private int _forceRetrievedByWinner;
    private int _forceLostByLoser;
    private boolean _takeRetrievedForceIntoHand;

    /**
     * Creates an effect that finishes the current Podrace
     * @param action the action performing this effect
     * @param forceRetrievedByWinner the amount of Force retrieved by winner
     * @param forceRetrievedByWinner the amount of Force lost by loser
     */
    public FinishPodraceEffect(Action action, int forceRetrievedByWinner, int forceLostByLoser, boolean takeRetrievedForceIntoHand) {
        super(action);
        _forceRetrievedByWinner = forceRetrievedByWinner;
        _forceLostByLoser = forceLostByLoser;
        _takeRetrievedForceIntoHand = takeRetrievedForceIntoHand;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(final SwccgGame game) {
        final GameState gameState = game.getGameState();
        final ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

        final SubAction subAction = new SubAction(_action);

        // Set winner loser
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        // Set Podrace has finishing
                        gameState.setPodraceFinishing();

                        // Set winner/loser
                        String leader = modifiersQuerying.getPlayerLeadingPodrace(gameState);
                        String winner = leader != null ? leader : game.getLightPlayer();
                        String loser = modifiersQuerying.getPlayerLastInPodrace(gameState, winner);
                        gameState.setPodraceWinner(winner);
                        gameState.setPodraceLoser(loser);
                        gameState.setPodraceWinnerRaceTotal(modifiersQuerying.getHighestRaceTotal(gameState, winner));
                        gameState.setPodraceLoserRaceTotal(modifiersQuerying.getHighestRaceTotal(gameState, loser));

                        // Force retrieval/loss for winner/loser
                        SubAction retrieveOrLoseForceAction = new SubAction(subAction);
                        List<StandardEffect> effectsToOrder = new ArrayList<>();
                        float winnersForceRetrieval = modifiersQuerying.getPodraceForceRetrieval(gameState, _forceRetrievedByWinner);
                        if (winnersForceRetrieval > 0) {
                            effectsToOrder.add(new RetrieveForceEffect(retrieveOrLoseForceAction, gameState.getPodraceWinner(), winnersForceRetrieval) {
                                @Override
                                public boolean mayBeTakenIntoHand() {
                                    return _takeRetrievedForceIntoHand;
                                }
                            });

                        }
                        float losersForceLoss = modifiersQuerying.getPodraceForceLoss(gameState, _forceLostByLoser);
                        if (losersForceLoss > 0) {
                            effectsToOrder.add(new LoseForceEffect(retrieveOrLoseForceAction, gameState.getPodraceLoser(), losersForceLoss));
                        }
                        if (!effectsToOrder.isEmpty()) {
                            retrieveOrLoseForceAction.appendEffect(
                                    new ChooseEffectOrderEffect(retrieveOrLoseForceAction, effectsToOrder));
                        }

                        // Stack sub-action
                        subAction.stackSubAction(retrieveOrLoseForceAction);
                    }
                }
        );

        // Place all race destinies in owner's Used Piles and all Podracers are lost
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        Set<String> racers = new LinkedHashSet<>(Arrays.asList(gameState.getPodraceWinner(), gameState.getPodraceLoser()));
                        racers.addAll(gameState.getSeatedPlayers());

                        SubAction raceDestinyAndPodraceAction = new SubAction(subAction);

                        // Place all race destinies to place in Used Piles
                        for (String racer : racers) {
                            Collection<PhysicalCard> raceDestinies = Filters.filterStacked(game, Filters.and(Filters.raceDestiny, Filters.owner(racer)));
                            raceDestinyAndPodraceAction.appendEffect(
                                    new PutStackedCardsInUsedPileEffect(raceDestinyAndPodraceAction, racer, raceDestinies, false));
                        }

                        // All Podracers are lost
                        for (String racer : racers) {
                            Collection<PhysicalCard> podracers = Filters.filterAllOnTable(game, Filters.and(Filters.Podracer, Filters.owner(racer)));
                            raceDestinyAndPodraceAction.appendEffect(
                                    new LoseCardsFromTableEffect(raceDestinyAndPodraceAction, podracers));
                        }

                        // Stack sub-action
                        subAction.stackSubAction(raceDestinyAndPodraceAction);
                    }
                }
        );

        // Podrace finished
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        gameState.setPodraceFinished();
                        game.getActionsEnvironment().emitEffectResult(new PodraceFinishedResult(_action));
                    }
                }
        );

        return subAction;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return true;
    }
}
