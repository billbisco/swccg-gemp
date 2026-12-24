package com.gempukku.swccgo.logic.timing.processes.pregame;

import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SystemQueueAction;
import com.gempukku.swccgo.logic.decisions.ArbitraryCardsSelectionDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromOffTableEffect;
import com.gempukku.swccgo.logic.effects.StackActionEffect;
import com.gempukku.swccgo.logic.effects.TriggeringResultEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;
import com.gempukku.swccgo.logic.timing.results.StartingLocationsAndObjectivesStepCompleteResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The start of a game with more than two players: starting Effects, then Objectives and starting locations, then
 * starting Interrupts, each in turn order; then everyone draws a starting hand. Everyone chooses at the same time.
 * <p>
 * A unique starting location is used once: when two players choose the same one, the earlier seat has it and the other
 * chooses again. The rules options for starting cards (several Objectives, Decipher location rules, ...) are for games
 * for two players.
 */
public class StartSeatsGameProcess implements GameProcess {
    private enum Step { READY, EFFECTS, OBJECTIVES, LOCATIONS, PLAY_LOCATIONS, INTERRUPTS, PLAY_INTERRUPTS, HANDS }

    private Step _step = Step.READY;
    private GameProcess _next = this;
    private final Map<String, PhysicalCard> _objectives = new LinkedHashMap<>();
    private final Map<String, PhysicalCard> _locations = new LinkedHashMap<>();
    private final Map<String, PhysicalCard> _interrupts = new LinkedHashMap<>();
    private final Set<String> _withoutLocation = new HashSet<>();
    private final Map<String, String> _takenLocations = new HashMap<>();

    @Override
    public void process(SwccgGame game) {
        List<String> players = game.getGameState().getSeatsInPlay().getPlayersIn();
        switch (_step) {
            case READY:
                for (String player : players)
                    game.getUserFeedback().sendAwaitingDecision(player,
                            new MultipleChoiceAwaitingDecision("Select OK to start game", new String[]{"OK"}) {
                                @Override
                                protected void validDecisionMade(int index, String result) {
                                }
                            });
                _step = Step.EFFECTS;
                break;
            case EFFECTS:
                playStartingEffects(game, players);
                _step = Step.OBJECTIVES;
                break;
            case OBJECTIVES:
                for (String player : players)
                    ask(game, player, "Choose Objective", inReserveDeck(game, player, Filters.Objective), 1, _objectives);
                _step = Step.LOCATIONS;
                break;
            case LOCATIONS:
                chooseLocations(game, players);
                break;
            case PLAY_LOCATIONS:
                playObjectivesAndLocations(game, players);
                _step = Step.INTERRUPTS;
                break;
            case INTERRUPTS:
                for (String player : players)
                    ask(game, player, "Choose starting interrupt", inReserveDeck(game, player, Filters.playableAsStartingInterrupt), 0, _interrupts);
                _step = Step.PLAY_INTERRUPTS;
                break;
            case PLAY_INTERRUPTS:
                playInterrupts(game, players);
                _step = Step.HANDS;
                break;
            default:
                _next = new PlayersShuffleAndDrawStartingHandGameProcess(game);
        }
    }

    private void playStartingEffects(SwccgGame game, List<String> players) {
        SystemQueueAction action = new SystemQueueAction();
        for (String player : players) {
            for (PhysicalCard effect : inReserveDeck(game, player, Filters.Starting_Effect)) {
                action.appendEffect(play(game, action, player, effect, Filters.none));
                break;
            }
        }
        game.getActionsEnvironment().addActionToStack(action);
    }

    private void chooseLocations(SwccgGame game, List<String> players) {
        // Settle what was chosen, the earlier seat first
        for (String player : players) {
            PhysicalCard location = _locations.get(player);
            if (location == null || !Filters.unique.accepts(game, location))
                continue;
            String takenBy = _takenLocations.putIfAbsent(location.getTitle(), player);
            if (takenBy != null && !takenBy.equals(player)) {
                _locations.remove(player);
                game.getGameState().sendMessage(player + " chooses another starting location: " + takenBy + " has " + GameUtils.getCardLink(location));
            }
        }
        boolean asked = false;
        for (String player : players) {
            if (_objectives.containsKey(player) || _locations.containsKey(player) || _withoutLocation.contains(player))
                continue;
            List<PhysicalCard> choices = new ArrayList<>();
            for (PhysicalCard location : inReserveDeck(game, player, Filters.deployableAsStartingLocation)) {
                if (!Filters.unique.accepts(game, location) || !_takenLocations.containsKey(location.getTitle()))
                    choices.add(location);
            }
            if (choices.isEmpty())
                _withoutLocation.add(player);
            else {
                ask(game, player, "Choose starting location", choices, 1, _locations);
                asked = true;
            }
        }
        if (!asked)
            _step = Step.PLAY_LOCATIONS;
    }

    private void playObjectivesAndLocations(SwccgGame game, List<String> players) {
        SystemQueueAction action = new SystemQueueAction();
        for (String player : players) {
            final PhysicalCard objective = _objectives.get(player);
            if (objective != null)
                action.appendEffect(reveal(action, player, "Objective", objective));
        }
        for (final String player : players) {
            final PhysicalCard card = _objectives.containsKey(player) ? _objectives.get(player) : _locations.get(player);
            if (card == null)
                continue;
            if (_locations.containsKey(player))
                card.startingLocation(true, game.getModifiersQuerying().isBattleground(game.getGameState(), card, null));
            action.appendEffect(play(game, action, player, card, Filters.any));
        }
        action.appendEffect(new TriggeringResultEffect(action, new StartingLocationsAndObjectivesStepCompleteResult()));
        game.getActionsEnvironment().addActionToStack(action);
    }

    private void playInterrupts(SwccgGame game, List<String> players) {
        SystemQueueAction action = new SystemQueueAction();
        for (String player : players) {
            if (_interrupts.containsKey(player))
                action.appendEffect(reveal(action, player, "Starting Interrupt", _interrupts.get(player)));
        }
        for (final String player : players) {
            final PhysicalCard interrupt = _interrupts.get(player);
            if (interrupt == null)
                continue;
            action.appendEffect(new PassthruEffect(action) {
                @Override
                protected void doPlayEffect(SwccgGame game) {
                    game.getActionsEnvironment().addActionToStack(interrupt.getBlueprint().getStartingInterruptAction(player, game, interrupt));
                }
            });
        }
        game.getActionsEnvironment().addActionToStack(action);
    }

    /** Plays the card when its turn comes: what the players before put on table can change how, or that, it is played. */
    private static PassthruEffect play(SwccgGame game, final SystemQueueAction action, final String player, final PhysicalCard card, final Filter targets) {
        return new PassthruEffect(action) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                Action playCard = card.getBlueprint().getPlayCardAction(player, game, card, card, false, 0, null, null, null, null, null, false, 0, targets, null);
                action.insertEffect(playCard != null ? new StackActionEffect(action, playCard) : new PlaceCardOutOfPlayFromOffTableEffect(action, card));
            }
        };
    }

    private static PassthruEffect reveal(SystemQueueAction action, final String player, final String kind, final PhysicalCard card) {
        return new PassthruEffect(action) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                GameState gameState = game.getGameState();
                gameState.sendMessage(player + " reveals " + kind + " " + GameUtils.getCardLink(card));
                gameState.showCardOnScreen(card);
                if (Filters.Objective.accepts(game, card))
                    gameState.setObjectivePlayed(player, card);
                else
                    gameState.setStartingInterruptPlayed(player, card);
            }
        };
    }

    private static Collection<PhysicalCard> inReserveDeck(SwccgGame game, String player, Filter filter) {
        return Filters.filter(game.getGameState().getReserveDeck(player), game, filter);
    }

    /** Asks for one of the cards; the only card there is, when one is needed, is taken without asking. */
    private static void ask(SwccgGame game, final String player, String text, Collection<PhysicalCard> cards, int minimum, final Map<String, PhysicalCard> chosen) {
        if (cards.isEmpty())
            return;
        if (minimum == 1 && cards.size() == 1) {
            chosen.put(player, cards.iterator().next());
            return;
        }
        game.getUserFeedback().sendAwaitingDecision(player,
                new ArbitraryCardsSelectionDecision(text, new ArrayList<>(cards), minimum, 1) {
                    @Override
                    public void decisionMade(String result) throws DecisionResultInvalidException {
                        for (PhysicalCard card : getSelectedCardsByResponse(result))
                            chosen.put(player, card);
                    }
                });
    }

    @Override
    public GameProcess getNextProcess() {
        return _next;
    }
}
