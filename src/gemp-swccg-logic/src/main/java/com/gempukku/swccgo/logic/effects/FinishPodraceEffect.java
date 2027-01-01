package com.gempukku.swccgo.logic.effects;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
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
                        gameState.setPodraceWinner(winner);
                        gameState.setPodraceWinnerRaceTotal(modifiersQuerying.getHighestRaceTotal(gameState, winner));
                        chooseLoser(game, subAction, winner);
                    }
                }
        );

        // Force retrieval/loss for winner/loser
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        SeatsInPlay seats = gameState.getSeatsInPlay();
                        if (seats != null && seats.isEverybodyElseLosesPodrace()) {
                            subAction.stackSubAction(getEverybodyElseLosesAction(game, subAction));
                            return;
                        }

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
                        if (losersForceLoss > 0 && gameState.getPodraceLoser() != null) {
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
                        racers.remove(null);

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

    private static void setLoser(SwccgGame game, String loser) {
        game.getGameState().setPodraceLoser(loser);
        game.getGameState().setPodraceLoserRaceTotal(game.getModifiersQuerying().getHighestRaceTotal(game.getGameState(), loser));
    }

    /** The last of the winner's opponents. If several are last, the winner chooses among them. */
    private static void chooseLoser(final SwccgGame game, SubAction subAction, final String winner) {
        final List<String> last = game.getModifiersQuerying().getPlayersLastInPodrace(game.getGameState(), winner);
        SeatsInPlay seats = game.getGameState().getSeatsInPlay();
        // Every opponent just went out
        if (last.isEmpty())
            return;
        if (last.size() == 1 || seats == null || seats.isEverybodyElseLosesPodrace()) {
            setLoser(game, last.get(0));
            return;
        }
        subAction.insertEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(final SwccgGame game) {
                        game.getUserFeedback().sendAwaitingDecision(winner,
                                new MultipleChoiceAwaitingDecision("You won the Podrace. Choose which player loses it", last.toArray(new String[0])) {
                                    @Override
                                    protected void validDecisionMade(int index, String result) {
                                        game.getGameState().sendMessage(winner + " chooses " + result + " to lose the Podrace");
                                        setLoser(game, result);
                                    }
                                });
                    }
                });
    }

    /** Table option: the winner retrieves Force, then every opponent loses Force in turn order, each by their own race total. */
    private SubAction getEverybodyElseLosesAction(SwccgGame game, SubAction subAction) {
        final SubAction action = new SubAction(subAction);
        GameState gameState = game.getGameState();
        final String lastOfAll = gameState.getPodraceLoser();
        float retrieved = game.getModifiersQuerying().getPodraceForceRetrieval(gameState, _forceRetrievedByWinner);
        if (retrieved > 0) {
            action.appendEffect(
                    new RetrieveForceEffect(action, gameState.getPodraceWinner(), retrieved) {
                        @Override
                        public boolean mayBeTakenIntoHand() {
                            return _takeRetrievedForceIntoHand;
                        }
                    });
        }
        List<String> losers = new ArrayList<>(gameState.getOpponents(gameState.getPodraceWinner()));
        for (final String loser : losers) {
            action.appendEffect(
                    new PassthruEffect(action) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            if (game.getGameState().isOut(loser))
                                return;
                            setLoser(game, loser);
                            float lost = game.getModifiersQuerying().getPodraceForceLoss(game.getGameState(), _forceLostByLoser);
                            if (lost > 0)
                                action.insertEffect(new LoseForceEffect(action, loser, lost));
                        }
                    });
        }
        action.appendEffect(
                new PassthruEffect(action) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        setLoser(game, lastOfAll);
                    }
                });
        return action;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return true;
    }
}
