package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.SabaccState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardsFromSabaccHandEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardsFromSabaccHandOrFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.*;
import com.gempukku.swccgo.logic.timing.results.SabaccTotalCalculatedResult;
import com.gempukku.swccgo.logic.timing.results.SabaccWinnerDeterminedResult;

import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccShownCard;

import java.util.*;
import java.util.function.Consumer;


/**
 * An effect that causes a game of sabacc to be played.
 */
public class PlaySabaccEffect extends AbstractSubActionEffect {
    private PhysicalCard _sabaccInterrupt;
    private String _playerId;
    private String _opponent;
    private PhysicalCard _sabaccPlayer;
    private PhysicalCard _opponentSabaccPlayer;
    private Filterable _wildCardsForPlayer;
    private Filterable _wildCardsForOpponent;
    private int _wildCardLowestValue;
    private int _wildCardHighestValue;
    private Map<Filterable, Filterable> _wildCardPerks;
    private Filterable _cloneCards;
    private Map<Filterable, Integer> _cloneCardPerks;
    private Filterable _stakes;
    private boolean _sabaccInitiated;
    // Sabacc table mode (swccg-guild/work#89): no stakes cards change hands; the table settles the bet instead.
    private Consumer<SabaccHandResult> _tableHandListener;
    private com.gempukku.swccgo.logic.sabacc.SabaccHandHook _tableHandHook;
    private String _handWinner;
    private List<SabaccShownCard> _shownPlayers;
    private List<SabaccShownCard> _shownOpponents;
    private Float _shownPlayersTotal;
    private Float _shownOpponentsTotal;
    private boolean _handPerfect;
    private boolean _handWinsDouble;
    private boolean _handClone;

    /**
     * Creates an effect that causes a game of sabacc to be played.
     * @param action the action performing this effect
     * @param sabaccPlayer the sabacc player
     * @param opponentSabaccPlayer the opponent sabacc player, or null
     * @param wildCards the wildcard filter
     * @param wildCardLowestValue the lowest wildcard value
     * @param wildCardHighestValue the highest wildcard value
     * @param cloneCards the clone cards filter
     * @param stakes the stakes filter
     */
    public PlaySabaccEffect(Action action, PhysicalCard sabaccPlayer, PhysicalCard opponentSabaccPlayer, Filterable wildCards, int wildCardLowestValue, int wildCardHighestValue, Filterable cloneCards, Filterable stakes) {
        this(action, sabaccPlayer, opponentSabaccPlayer, wildCards, wildCardLowestValue, wildCardHighestValue, null, cloneCards, null, stakes);
    }

    /**
     * Creates an effect that causes a game of sabacc to be played.
     * @param action the action performing this effect
     * @param sabaccPlayer the sabacc player
     * @param opponentSabaccPlayer the opponent sabacc player, or null
     * @param wildCards the wildcard filter
     * @param wildCardLowestValue the lowest wildcard value
     * @param wildCardHighestValue the highest wildcard value
     * @param wildCardPerks the map of sabacc player filter to cards treated as wild cards filter
     * @param cloneCards the clone cards filter
     * @param stakes the stakes filter
     */
    public PlaySabaccEffect(Action action, PhysicalCard sabaccPlayer, PhysicalCard opponentSabaccPlayer, Filterable wildCards, int wildCardLowestValue, int wildCardHighestValue, Map<Filterable, Filterable> wildCardPerks, Filterable cloneCards, Filterable stakes) {
        this(action, sabaccPlayer, opponentSabaccPlayer, wildCards, wildCardLowestValue, wildCardHighestValue, wildCardPerks, cloneCards, null, stakes);
    }

    /**
     * Creates an effect that causes a game of sabacc to be played.
     * @param action the action performing this effect
     * @param sabaccPlayer the sabacc player
     * @param opponentSabaccPlayer the opponent sabacc player, or null
     * @param wildCards the wildcard filter
     * @param wildCardLowestValue the lowest wildcard value
     * @param wildCardHighestValue the highest wildcard value
     * @param cloneCards the clone cards filter
     * @param cloneCardPerks the map of sabacc player filter to the optional value that clone cards can take on
     * @param stakes the stakes filter
     */
    public PlaySabaccEffect(Action action, PhysicalCard sabaccPlayer, PhysicalCard opponentSabaccPlayer, Filterable wildCards, int wildCardLowestValue, int wildCardHighestValue, Filterable cloneCards, Map<Filterable, Integer> cloneCardPerks, Filterable stakes) {
        this(action, sabaccPlayer, opponentSabaccPlayer, wildCards, wildCardLowestValue, wildCardHighestValue, null, cloneCards, cloneCardPerks, stakes);
    }

    /**
     * Creates an effect that causes a game of sabacc to be played.
     * @param action the action performing this effect
     * @param sabaccPlayer the sabacc player
     * @param opponentSabaccPlayer the opponent sabacc player, or null
     * @param wildCards the wildcard filter
     * @param wildCardLowestValue the lowest wildcard value
     * @param wildCardHighestValue the highest wildcard value
     * @param wildCardPerks the map of sabacc player filter to cards treated as wild cards filter
     * @param cloneCards the clone cards filter
     * @param cloneCardPerks the map of sabacc player filter to the optional value that clone cards can take on
     * @param stakes the stakes filter
     */
    private PlaySabaccEffect(Action action, PhysicalCard sabaccPlayer, PhysicalCard opponentSabaccPlayer, Filterable wildCards, int wildCardLowestValue, int wildCardHighestValue, Map<Filterable, Filterable> wildCardPerks, Filterable cloneCards, Map<Filterable, Integer> cloneCardPerks, Filterable stakes) {
        super(action);
        _sabaccInterrupt = action.getActionSource();
        _sabaccPlayer = sabaccPlayer;
        _opponentSabaccPlayer = opponentSabaccPlayer;
        _wildCardsForPlayer = wildCards;
        _wildCardsForOpponent = wildCards;
        _wildCardLowestValue = wildCardLowestValue;
        _wildCardHighestValue = wildCardHighestValue;
        if (wildCardPerks != null)
            _wildCardPerks = Collections.unmodifiableMap(wildCardPerks);
        _cloneCards = cloneCards;
        if (cloneCardPerks != null)
            _cloneCardPerks = Collections.unmodifiableMap(cloneCardPerks);
        _stakes = stakes;
    }

    /**
     * Plays this sabacc game as a hand at a sabacc table: the winner takes no cards from the loser's hand, and when the
     * hand is over (both hands back in the Used Piles) the result goes to the listener.
     * @param handListener told how the hand ended
     * @return this effect
     */
    public PlaySabaccEffect atSabaccTable(Consumer<SabaccHandResult> handListener) {
        return atSabaccTable(handListener, null);
    }

    /**
     * As {@link #atSabaccTable(Consumer)}, with something the house does once both players have finished drawing.
     * @param handHook called after drawing and before values are chosen and hands revealed, or null
     * @return this effect
     */
    public PlaySabaccEffect atSabaccTable(Consumer<SabaccHandResult> handListener, com.gempukku.swccgo.logic.sabacc.SabaccHandHook handHook) {
        _tableHandListener = handListener;
        _tableHandHook = handHook;
        return this;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(final SwccgGame game) {
        final GameState gameState = game.getGameState();
        final ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        _playerId = _action.getPerformingPlayer();
        _opponent = game.getOpponent(_playerId);
        final List<StandardEffect> drawSabaccHandsEffects = new ArrayList<StandardEffect>();

        final SubAction subAction = new SubAction(_action);

        // 1) Verify that both players still have 2 cards in Reserve Deck, otherwise sabacc ends immediately.
        if (!canSabaccBeInitiated(game)) {
            subAction.appendEffect(
                    new SendMessageEffect(subAction, "Unable to initiate sabacc since both players cannot draw two cards from Reserve Deck"));
            return subAction;
        }

        // 2a) At a sabacc table the house may stack the shoe before the deal (a scripted table)
        if (_tableHandListener != null && _tableHandHook != null)
            subAction.appendEffect(
                    new PassthruEffect(subAction) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            _tableHandHook.beforeDeal(game, _playerId, _opponent);
                        }
                    });

        // 2) Start sabacc and each player draws sabacc hand
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        // Start sabacc game state
                        gameState.beginSabacc(_sabaccInterrupt, _sabaccPlayer, _opponentSabaccPlayer);
                        gameState.sendMessage(GameUtils.getFullName(_sabaccInterrupt) + " game begins");

                        // Check which players are allowed to use wild cards
                        if (game.getModifiersQuerying().hasFlagActive(game.getGameState(), ModifierFlag.MAY_NOT_USE_WILD_CARDS_IN_SABACC, _playerId)) {
                            _wildCardsForPlayer = Filters.none;
                        }
                        if (game.getModifiersQuerying().hasFlagActive(game.getGameState(), ModifierFlag.MAY_NOT_USE_WILD_CARDS_IN_SABACC, _opponent)) {
                            _wildCardsForOpponent = Filters.none;
                        }

                        // Players draw sabacc hands
                        final SubAction drawHandsAction = new SubAction(subAction);
                        drawSabaccHandsEffects.add(new DrawSabaccCardsEffect(subAction, _playerId, 2) {
                            @Override
                            public String getText(SwccgGame game) {
                                return "You";
                            }
                        });
                        drawSabaccHandsEffects.add(new DrawSabaccCardsEffect(subAction, _opponent, 2) {
                            @Override
                            public String getText(SwccgGame game) {
                                return "Opponent";
                            }
                        });
                        drawHandsAction.appendEffect(
                                new ChooseEffectOrderEffect(drawHandsAction, drawSabaccHandsEffects, true) {
                                    @Override
                                    protected String getChoiceText() {
                                        return "Choose player to draw sabacc hand first";
                                    }
                                });
                        subAction.stackSubAction(drawHandsAction);
                    }
                }
        );

        // 3) Verify that both players were able to draw 2 cards
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        boolean bothPlayersDrewTwoCards = !drawSabaccHandsEffects.isEmpty();
                        for (StandardEffect drawSabaccCardsEffect : drawSabaccHandsEffects) {
                            if (!drawSabaccCardsEffect.wasCarriedOut()) {
                                bothPlayersDrewTwoCards = false;
                                game.getGameState().sendMessage("Unable to initiate sabacc since both players cannot draw two cards from Reserve Deck");
                                break;
                            }
                        }
                        // Skip to end if both players did not draw two cards
                        gameState.getSabaccState().setInitialCardsDrawn(bothPlayersDrewTwoCards);
                        gameState.getSabaccState().setSkipToEnd(!bothPlayersDrewTwoCards);
                        _sabaccInitiated = bothPlayersDrewTwoCards;
                    }
                }
        );

        // 4) Check for perfect sabacc
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        final SabaccState sabaccState = gameState.getSabaccState();
                        if (sabaccState.isSkipToEnd())
                            return;

                        final SubAction checkForPerfectAction = new SubAction(subAction);
                        final Collection<PhysicalCard> playersInitialSabaccHand = gameState.getSabaccHand(_playerId);
                        // Determine sabacc value of each card in sabacc hand
                        if (!Filters.canSpot(playersInitialSabaccHand, game, Filters.or(_wildCardsForPlayer, _cloneCards))) {
                            checkForPerfectAction.appendEffect(
                                    new RefreshPrintedDestinyValuesEffect(checkForPerfectAction, playersInitialSabaccHand) {
                                        @Override
                                        protected void refreshedPrintedDestinyValues() {
                                            // Set the sabacc value for each card
                                            for (PhysicalCard sabaccCard : playersInitialSabaccHand) {
                                                sabaccCard.setSabaccValue(modifiersQuerying.getDestiny(gameState, sabaccCard));
                                            }
                                        }
                                    }
                            );
                        }
                        final Collection<PhysicalCard> opponentsInitialSabaccHand = gameState.getSabaccHand(_opponent);
                        // Determine sabacc value of each card in sabacc hand
                        if (!Filters.canSpot(opponentsInitialSabaccHand, game, Filters.or(_wildCardsForOpponent, _cloneCards))) {
                            checkForPerfectAction.appendEffect(
                                    new RefreshPrintedDestinyValuesEffect(checkForPerfectAction, opponentsInitialSabaccHand) {
                                        @Override
                                        protected void refreshedPrintedDestinyValues() {
                                            // Set the sabacc value for each card
                                            for (PhysicalCard sabaccCard : opponentsInitialSabaccHand) {
                                                sabaccCard.setSabaccValue(modifiersQuerying.getDestiny(gameState, sabaccCard));
                                            }
                                        }
                                    }
                            );
                        }
                        checkForPerfectAction.appendEffect(
                                new PassthruEffect(checkForPerfectAction) {
                                    @Override
                                    protected void doPlayEffect(SwccgGame game) {
                                        // Check if player has perfect sabacc
                                        boolean playerHasPerfectSabacc = false;
                                        // May not have any wild cards (not counting optional wild cards) or clone cards
                                        if (!Filters.canSpot(playersInitialSabaccHand, game, Filters.or(_wildCardsForPlayer, _cloneCards))) {
                                            float playersSabaccTotal = modifiersQuerying.getSabaccTotal(gameState, _playerId);
                                            playerHasPerfectSabacc = (playersSabaccTotal == 11);
                                        }
                                        // Check if opponent has perfect sabacc
                                        boolean opponentHasPerfectSabacc = false;
                                        // May not have any wild cards (not counting optional wild cards) or clone cards
                                        if (!Filters.canSpot(opponentsInitialSabaccHand, game, Filters.or(_wildCardsForOpponent, _cloneCards))) {
                                            float opponentsSabaccTotal = modifiersQuerying.getSabaccTotal(gameState, _opponent);
                                            opponentHasPerfectSabacc = (opponentsSabaccTotal == 11);
                                        }

                                        // If either player has a perfect sabacc, then reveal sabacc hands immediately
                                        if (playerHasPerfectSabacc || opponentHasPerfectSabacc) {

                                            gameState.revealSabaccHands();
                                            sabaccState.setFinalSabaccTotal(_playerId, playerHasPerfectSabacc ? 11 : -1);
                                            sabaccState.setFinalSabaccTotal(_opponent, opponentHasPerfectSabacc ? 11 : -1);
                                            if (_tableHandListener != null) {
                                                _shownPlayers = shown(game, _playerId);
                                                _shownOpponents = shown(game, _opponent);
                                                _shownPlayersTotal = shownTotal(game, _playerId, _shownPlayers);
                                                _shownOpponentsTotal = shownTotal(game, _opponent, _shownOpponents);
                                            }

                                            // If both players have perfect sabacc, then game is a draw
                                            if (playerHasPerfectSabacc && opponentHasPerfectSabacc) {
                                                gameState.sendMessage("Both players have perfect sabacc, so sabacc game is a draw");
                                            }
                                            // If one player has perfect sabacc, that player wins double.
                                            else {
                                                String winner = playerHasPerfectSabacc ? _playerId : _opponent;
                                                PhysicalCard winningCharacter = playerHasPerfectSabacc ? _sabaccPlayer : _opponentSabaccPlayer;
                                                gameState.sendMessage(winner + " 'wins double' with a perfect sabacc!");
                                                noteSabacc(game, winner, true, false);
                                                _handWinner = winner;
                                                _handPerfect = true;
                                                _handWinsDouble = true;

                                                checkForPerfectAction.appendEffect(
                                                        new SabaccVictoryEffect(checkForPerfectAction, winner, winningCharacter, true));
                                            }
                                            sabaccState.setSkipToEnd(true);
                                        }
                                        else {
                                            gameState.sendMessage("Neither player has a perfect sabacc");
                                        }
                                    }
                                }
                        );
                        subAction.stackSubAction(checkForPerfectAction);
                    }
                }
        );

        // 5) Players may draw more sabacc cards
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        final SabaccState sabaccState = gameState.getSabaccState();
                        if (sabaccState.isSkipToEnd())
                            return;

                        // Reset the sabacc value for each card
                        final Collection<PhysicalCard> playersSabaccHand = gameState.getSabaccHand(_playerId);
                        for (PhysicalCard sabaccCard : playersSabaccHand) {
                            sabaccCard.setSabaccValue(-1);
                        }
                        final Collection<PhysicalCard> playersCardsWithFixedValue = Filters.filter(playersSabaccHand, game, Filters.not(Filters.or(Filters.multipleDestinyValues, _wildCardsForPlayer, _cloneCards, getWildCardsFilterAsPerk(game, _playerId))));
                        for (PhysicalCard sabaccCard : playersCardsWithFixedValue) {
                            sabaccCard.setSabaccValue(modifiersQuerying.getDestiny(gameState, sabaccCard));
                        }

                        final Collection<PhysicalCard> opponentsSabaccHand = gameState.getSabaccHand(_opponent);
                        for (PhysicalCard sabaccCard : opponentsSabaccHand) {
                            sabaccCard.setSabaccValue(-1);
                        }
                        final Collection<PhysicalCard> opponentsCardsWithFixedValue = Filters.filter(opponentsSabaccHand, game, Filters.not(Filters.or(Filters.multipleDestinyValues, _wildCardsForOpponent, _cloneCards, getWildCardsFilterAsPerk(game, _opponent))));
                        for (PhysicalCard sabaccCard : opponentsCardsWithFixedValue) {
                            sabaccCard.setSabaccValue(modifiersQuerying.getDestiny(gameState, sabaccCard));
                        }

                        // Take turns (starting with opponent) drawing additional sabacc cards
                        final SubAction drawAdditionCardsAction = new SubAction(subAction);
                        drawAdditionCardsAction.appendEffect(
                                new TakeTurnsDrawingCardsEffect(drawAdditionCardsAction, _opponent, false));
                        subAction.stackSubAction(drawAdditionCardsAction);
                    }
                }
        );

        // 5) Players choose values for any wild cards and clone cards
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        final SabaccState sabaccState = gameState.getSabaccState();
                        if (sabaccState.isSkipToEnd())
                            return;

                        // At a sabacc table the house may act now that drawing is over (Lando's sleight of hand)
                        if (_tableHandListener != null && _tableHandHook != null)
                            _tableHandHook.afterDrawing(game, _playerId, _opponent);

                        final SubAction chooseCardValuesAction = new SubAction(subAction);
                        chooseCardValuesAction.appendEffect(
                                new PassthruEffect(chooseCardValuesAction) {
                                    @Override
                                    protected void doPlayEffect(SwccgGame game) {
                                        final Collection<PhysicalCard> playersSabaccHand = gameState.getSabaccHand(_playerId);
                                        gameState.sendMessage(_playerId + " examines sabacc hand to determine sabacc card values");

                                        // Check if all cards are clone cards (if so, then all cards are 0, unless they may be used as another value)
                                        if (!Filters.canSpot(playersSabaccHand, game, Filters.not(Filters.and(_cloneCards)))
                                                && !mayUseCloneCardsAsNonZeroValue(game, _playerId)) {
                                            for (PhysicalCard sabaccCard : playersSabaccHand) {
                                                sabaccCard.setSabaccValue(0);
                                            }
                                        }
                                        else {
                                            final Collection<PhysicalCard> playersCardsWithFixedValue = Filters.filter(playersSabaccHand, game, Filters.not(Filters.or(Filters.multipleDestinyValues, _wildCardsForPlayer, _cloneCards, getWildCardsFilterAsPerk(game, _playerId))));
                                            for (PhysicalCard sabaccCard : playersCardsWithFixedValue) {
                                                sabaccCard.setSabaccValue(modifiersQuerying.getDestiny(gameState, sabaccCard));
                                            }
                                            final Collection<PhysicalCard> playersCardsWithVariableValue = Filters.filter(playersSabaccHand, game, Filters.not(Filters.in(playersCardsWithFixedValue)));

                                            final SubAction playerChooseCardValuesAction = new SubAction(chooseCardValuesAction);
                                            playerChooseCardValuesAction.appendEffect(
                                                    new ChooseSabaccValuesEffect(playerChooseCardValuesAction, _playerId, playersCardsWithVariableValue,
                                                            cloneOnlyCards(game, _playerId, playersCardsWithVariableValue)));
                                            chooseCardValuesAction.stackSubAction(playerChooseCardValuesAction);
                                        }
                                    }
                                }
                        );
                        chooseCardValuesAction.appendEffect(
                                new PassthruEffect(chooseCardValuesAction) {
                                    @Override
                                    protected void doPlayEffect(SwccgGame game) {
                                        final Collection<PhysicalCard> opponentsSabaccHand = gameState.getSabaccHand(_opponent);
                                        gameState.sendMessage(_opponent + " examines sabacc hand to determine sabacc card values");

                                        // Check if all cards are clone cards (if so, then all cards are 0, unless they may be used as another value)
                                        if (!Filters.canSpot(opponentsSabaccHand, game, Filters.not(Filters.and(_cloneCards)))
                                                && !mayUseCloneCardsAsNonZeroValue(game, _opponent)) {
                                            for (PhysicalCard sabaccCard : opponentsSabaccHand) {
                                                sabaccCard.setSabaccValue(0);
                                            }
                                        }
                                        else {
                                            final Collection<PhysicalCard> opponentsCardsWithFixedValue = Filters.filter(opponentsSabaccHand, game, Filters.not(Filters.or(Filters.multipleDestinyValues, _wildCardsForOpponent, _cloneCards, getWildCardsFilterAsPerk(game, _opponent))));
                                            for (PhysicalCard sabaccCard : opponentsCardsWithFixedValue) {
                                                sabaccCard.setSabaccValue(modifiersQuerying.getDestiny(gameState, sabaccCard));
                                            }
                                            final Collection<PhysicalCard> opponentsCardsWithVariableValue = Filters.filter(opponentsSabaccHand, game, Filters.not(Filters.in(opponentsCardsWithFixedValue)));

                                            final SubAction opponentChooseCardValuesAction = new SubAction(chooseCardValuesAction);
                                            opponentChooseCardValuesAction.appendEffect(
                                                    new ChooseSabaccValuesEffect(opponentChooseCardValuesAction, _opponent, opponentsCardsWithVariableValue,
                                                            cloneOnlyCards(game, _opponent, opponentsCardsWithVariableValue)));
                                            chooseCardValuesAction.stackSubAction(opponentChooseCardValuesAction);
                                        }
                                    }
                                }
                        );
                        subAction.stackSubAction(chooseCardValuesAction);
                    }
                }
        );

        // 6) Players reveal sabacc hands and trigger to perform any adjustments to sabacc totals.
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        final SabaccState sabaccState = gameState.getSabaccState();
                        if (sabaccState.isSkipToEnd())
                            return;

                        // At a sabacc table the house's last chance to change a card before the reveal (a scripted cheat)
                        if (_tableHandListener != null && _tableHandHook != null)
                            _tableHandHook.beforeReveal(game, _playerId, _opponent);

                        // Reveal sabacc hands
                        gameState.revealSabaccHands();

                        // Trigger to perform any adjustments to sabacc totals.
                        game.getActionsEnvironment().emitEffectResult(new SabaccTotalCalculatedResult(subAction));
                    }
                }
        );

        // 7) Determine winner
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        final SabaccState sabaccState = gameState.getSabaccState();
                        if (sabaccState.isSkipToEnd())
                            return;

                        // Determine player totals
                        float playersTotal = modifiersQuerying.getSabaccTotal(gameState, _playerId);
                        int playersHandSize = gameState.getSabaccHand(_playerId).size();
                        float opponentsTotal = modifiersQuerying.getSabaccTotal(gameState, _opponent);
                        int opponentsHandSize = gameState.getSabaccHand(_opponent).size();
                        String winningPlayer = null;

                        sabaccState.setFinalSabaccTotal(_playerId, playersTotal);
                        sabaccState.setFinalSabaccTotal(_opponent, opponentsTotal);

                        // Check if one player is closer to 11, without going over
                        if (playersTotal <= 11 && (opponentsTotal > 11 || opponentsTotal < playersTotal)) {
                            winningPlayer = _playerId;
                        }
                        else if (opponentsTotal <= 11 && (playersTotal > 11 || playersTotal < opponentsTotal)) {
                            winningPlayer = _opponent;
                        }
                        // Check if both players are over 11, but one player is closer to 11
                        else if (playersTotal > 11 && opponentsTotal > 11 && playersTotal < opponentsTotal) {
                            winningPlayer = _playerId;
                        }
                        else if (opponentsTotal > 11 && playersTotal > 11 && opponentsTotal < playersTotal) {
                            winningPlayer = _opponent;
                        }
                        // Check if one player has fewer sabacc cards in hand
                        else if (playersHandSize < opponentsHandSize) {
                            winningPlayer = _playerId;
                        }
                        else if (opponentsHandSize < playersHandSize) {
                            winningPlayer = _opponent;
                        }
                        // Otherwise sabacc game ends in tie

                        // A sabacc table shows the revealed hands after they go back to the Used Piles
                        if (_tableHandListener != null) {
                            _shownPlayers = shown(game, _playerId);
                            _shownOpponents = shown(game, _opponent);
                        }

                        if (winningPlayer != null) {
                            if (winningPlayer.equals(_playerId)) {

                                gameState.sendMessage(_playerId + " wins sabacc game with " + playersHandSize + " card" + GameUtils.s(playersHandSize) + " totaling "
                                        + GuiUtils.formatAsString(playersTotal) + " against " + _opponent + "'s " + opponentsHandSize + " card" + GameUtils.s(opponentsHandSize) + " totaling " + GuiUtils.formatAsString(opponentsTotal));
                            }
                            else {
                                gameState.sendMessage(_opponent + " wins sabacc game with " + opponentsHandSize + " card" + GameUtils.s(opponentsHandSize) + " totaling "
                                        + GuiUtils.formatAsString(opponentsTotal) + " against " + _playerId + "'s " + playersHandSize + " card" + GameUtils.s(playersHandSize) + " totaling " + GuiUtils.formatAsString(playersTotal));
                            }
                            PhysicalCard winningCharacter = winningPlayer.equals(_playerId) ? _sabaccPlayer : _opponentSabaccPlayer;

                            boolean winsDouble = false;
                            if(winningCharacter != null) {
                                winsDouble = modifiersQuerying.winsDoubleAtSabacc(gameState, winningCharacter);
                                if(winsDouble) gameState.sendMessage(winningPlayer + " 'wins double' using " + GameUtils.getCardLink(winningCharacter));
                            }

                            boolean clone = false;
                            Collection<PhysicalCard> winningHand = game.getGameState().getSabaccHand(winningPlayer);
                            if (winningHand != null) {
                                for (PhysicalCard sabaccCard : winningHand) {
                                    if (sabaccCard != null && sabaccCard.getSabaccCardCloned() != null)
                                        clone = true;
                                }
                            }
                            noteSabacc(game, winningPlayer, false, clone);
                            _handWinner = winningPlayer;
                            _handWinsDouble = winsDouble;
                            _handClone = clone;

                            final SubAction determineWinnerAction = new SubAction(subAction);
                            determineWinnerAction.appendEffect(
                                    new SabaccVictoryEffect(determineWinnerAction, winningPlayer, winningCharacter, winsDouble));
                            subAction.stackSubAction(determineWinnerAction);
                        }
                        else {
                            gameState.sendMessage("Both players have same sabacc total, " + GuiUtils.formatAsString(playersTotal) + ", and hand size, " + playersHandSize + ", so sabacc game is a draw");
                        }
                    }
                }
        );

        // 8) Put sabacc hands back in Used Piles and finish sabacc game.
        subAction.appendEffect(
                new PassthruEffect(subAction) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {

                        // Place sabacc hands in Used Piles
                        final SubAction endSabaccAction = new SubAction(subAction);
                        if (_tableHandListener != null) {
                            // At a sabacc table the order does not matter (the shoe is reshuffled), so nobody is asked
                            for (String handOwner : new String[]{_opponent, _playerId}) {
                                // one card at a time, so no one is asked what order they go in
                                for (PhysicalCard card : new ArrayList<PhysicalCard>(gameState.getSabaccHand(handOwner)))
                                    endSabaccAction.appendEffect(new PlaceCardsInCardPileFromOffTableSimultaneouslyEffect(endSabaccAction, Collections.singletonList(card), Zone.USED_PILE, handOwner, false));
                            }
                        }
                        else {
                            endSabaccAction.appendEffect(new PlaceSabaccHandInUsedPileEffect(endSabaccAction, _opponent, game));
                            endSabaccAction.appendEffect(new PlaceSabaccHandInUsedPileEffect(endSabaccAction, _playerId, game));
                        }

                        // Finish game
                        endSabaccAction.appendEffect(
                                new PassthruEffect(endSabaccAction) {
                                    @Override
                                    protected void doPlayEffect(SwccgGame game) {
                                        gameState.sendMessage(GameUtils.getFullName(_sabaccInterrupt) + " game ends");
                                        SabaccHandResult result = null;
                                        if (_tableHandListener != null) {
                                            SabaccState sabaccState = gameState.getSabaccState();
                                            Float playersTotal = sabaccState != null ? sabaccState.getFinalSabaccTotal(_playerId) : null;
                                            Float opponentsTotal = sabaccState != null ? sabaccState.getFinalSabaccTotal(_opponent) : null;
                                            result = new SabaccHandResult(_sabaccInitiated, _handWinner, _handPerfect, _handWinsDouble, _handClone,
                                                    _playerId, playersTotal != null && playersTotal < 0 ? _shownPlayersTotal : playersTotal,
                                                    _opponent, opponentsTotal != null && opponentsTotal < 0 ? _shownOpponentsTotal : opponentsTotal,
                                                    _shownPlayers != null ? _shownPlayers : shown(game, _playerId),
                                                    _shownOpponents != null ? _shownOpponents : shown(game, _opponent));
                                        }
                                        gameState.endSabacc();
                                        if (result != null)
                                            _tableHandListener.accept(result);
                                    }
                                }
                        );
                        subAction.stackSubAction(endSabaccAction);
                    }
                }
        );

        return subAction;
    }


    /**
     * A private effect that causes players to take turns drawing sabacc cards until both have 6 cards or both have passed.
     */
    private class TakeTurnsDrawingCardsEffect extends AbstractSuccessfulEffect {
        private SubAction _subAction;
        private String _currentPlayerToDraw;
        private boolean _otherPlayerDone;

        /**
         * Creates an effect that causes players to take turns drawing sabacc cards until both have 6 cards or both have passed.
         * @param subAction the action performing this effect
         * @param currentPlayerToDraw the current player to draw
         * @param otherPlayerDone true if other player has passed or cannot draw more cards
         */
        public TakeTurnsDrawingCardsEffect(SubAction subAction, String currentPlayerToDraw, boolean otherPlayerDone) {
            super(subAction);
            _subAction = subAction;
            _currentPlayerToDraw = currentPlayerToDraw;
            _otherPlayerDone = otherPlayerDone;
        }

        @Override
        protected void doPlayEffect(final SwccgGame game) {
            // Check if the specified player can draw a card (limit 6 cards in sabacc hand)
            List<PhysicalCard> sabaccHand = game.getGameState().getSabaccHand(_currentPlayerToDraw);
            boolean canDrawCard = !game.getGameState().getReserveDeck(_currentPlayerToDraw).isEmpty() && sabaccHand.size() < 6;

            if (canDrawCard) {
                // SubAction to carry out drawing a card
                final SubAction chooseToDrawCardAction = new SubAction(_subAction);
                chooseToDrawCardAction.appendEffect(
                        new PlayoutDecisionEffect(chooseToDrawCardAction, _currentPlayerToDraw,
                                new YesNoDecision("Do you want to draw another sabacc card?") {
                                    @Override
                                    protected void yes() {
                                        chooseToDrawCardAction.appendEffect(
                                                new DrawSabaccCardsEffect(chooseToDrawCardAction, _currentPlayerToDraw, 1));
                                        chooseToDrawCardAction.appendEffect(
                                                new PassthruEffect(chooseToDrawCardAction) {
                                                    @Override
                                                    protected void doPlayEffect(SwccgGame game) {
                                                        Filterable wildCards = _currentPlayerToDraw.equals(_playerId) ? _wildCardsForPlayer : _wildCardsForOpponent;

                                                        // Update the sabacc value for each card with fixed value
                                                        final Collection<PhysicalCard> playersCardsWithFixedValue = Filters.filter(game.getGameState().getSabaccHand(_currentPlayerToDraw), game,
                                                                Filters.not(Filters.or(Filters.multipleDestinyValues, wildCards, _cloneCards, getWildCardsFilterAsPerk(game, _currentPlayerToDraw))));
                                                        for (PhysicalCard sabaccCard : playersCardsWithFixedValue) {
                                                            sabaccCard.setSabaccValue(game.getModifiersQuerying().getDestiny(game.getGameState(), sabaccCard));
                                                        }
                                                    }
                                                }
                                        );

                                        if (!_otherPlayerDone) {
                                            _subAction.appendEffect(
                                                    new TakeTurnsDrawingCardsEffect(_subAction, game.getOpponent(_currentPlayerToDraw), false));
                                        }
                                        else {
                                            _subAction.appendEffect(
                                                    new TakeTurnsDrawingCardsEffect(_subAction, _currentPlayerToDraw, true));
                                        }
                                    }
                                    @Override
                                    protected void no() {
                                        game.getGameState().sendMessage(_currentPlayerToDraw + " chooses to 'pass' on drawing another sabacc card");
                                        if (!_otherPlayerDone) {
                                            _subAction.appendEffect(
                                                    new TakeTurnsDrawingCardsEffect(_subAction, game.getOpponent(_currentPlayerToDraw), true));
                                        }
                                    }
                                }
                        ));
                _subAction.stackSubAction(chooseToDrawCardAction);
            }
            else if (!_otherPlayerDone) {
                _subAction.appendEffect(
                        new TakeTurnsDrawingCardsEffect(_subAction, game.getOpponent(_currentPlayerToDraw), true));
            }
        }
    }

    /**
     * A private effect that causes the player to choose the values of each sabacc card that does not have a fixed value.
     */
    private class ChooseSabaccValuesEffect extends ChooseCardsFromSabaccHandEffect {
        private SubAction _subAction;
        private String _currentPlayerId;
        private Collection<PhysicalCard> _cardsWithVariableValue;
        private Collection<PhysicalCard> _cloneOnlyCards;

        /**
         * Creates an effect that causes the player to choose the values of each sabacc card that does not have a fixed value.
         *
         * @param subAction the action
         * @param playerId the sabacc hand owner
         * @param cardsWithVariableValue the sabacc cards with variable values
         * @param cloneOnlyCards those of them that can only be clone cards (offered last, see {@link #cardsToOfferNow})
         */
        public ChooseSabaccValuesEffect(SubAction subAction, String playerId, Collection<PhysicalCard> cardsWithVariableValue,
                                        Collection<PhysicalCard> cloneOnlyCards) {
            // Only prompt for cards that still need a value. Once a value is set, do not re-offer that card
            // (avoids Done-button confusion and bot infinite reassignment loops). Wild cards come before clone cards.
            super(subAction, playerId, playerId, 1, 1, false, Filters.in(cardsToOfferNow(cardsWithVariableValue, cloneOnlyCards)));
            _subAction = subAction;
            _currentPlayerId = playerId;
            _cardsWithVariableValue = cardsWithVariableValue;
            _cloneOnlyCards = cloneOnlyCards;
        }

        @Override
        public String getChoiceText(int numCardsToChoose) {
            return "Choose card to set sabacc value";
        }

        @Override
        protected void cardsSelected(final SwccgGame game, final Collection<PhysicalCard> selectedCards) {
            for (final PhysicalCard selectedCard : selectedCards) {

                // SubAction to carry out updating the value
                final SubAction chooseValueSubAction = new SubAction(_subAction);

                Filterable wildCards = _currentPlayerId.equals(_playerId) ? _wildCardsForPlayer : _wildCardsForOpponent;

                // Check if the card selected is an optional wildcard
                if (Filters.and(getWildCardsFilterAsPerk(game, _currentPlayerId)).accepts(game.getGameState(), game.getModifiersQuerying(), selectedCard)) {
                    // Ask if player wants to use card as wildcard
                    chooseValueSubAction.appendEffect(
                            new PlayoutDecisionEffect(chooseValueSubAction, _currentPlayerId,
                                    new YesNoDecision("Do you want use " + GameUtils.getCardLink(selectedCard) + " as a wild card?") {
                                        @Override
                                        protected void yes() {
                                            // Ask player to choose wildcard value
                                            int defaultValue = Math.min(_wildCardHighestValue, Math.max(_wildCardLowestValue, (int) selectedCard.getSabaccValue()));
                                            chooseValueSubAction.appendEffect(
                                                    new PlayoutDecisionEffect(chooseValueSubAction, _currentPlayerId,
                                                            new IntegerAwaitingDecision("Choose wild card value ", _wildCardLowestValue, _wildCardHighestValue, defaultValue) {
                                                                @Override
                                                                public void decisionMade(int result) throws DecisionResultInvalidException {
                                                                    selectedCard.setSabaccValue(result);

                                                                    // Choose next card
                                                                    appendChooseNextSabaccValueIfNeeded(_subAction, _currentPlayerId, _cardsWithVariableValue, _cloneOnlyCards);
                                                                }
                                                            }
                                                    ));
                                        }
                                        @Override
                                        protected void no() {
                                            // Refresh the destiny value and use that
                                            chooseValueSubAction.appendEffect(
                                                    new RefreshPrintedDestinyValuesEffect(chooseValueSubAction, selectedCards) {
                                                        @Override
                                                        protected void refreshedPrintedDestinyValues() {
                                                            selectedCard.setSabaccValue(game.getModifiersQuerying().getDestiny(game.getGameState(), selectedCard));

                                                            // Choose next card
                                                            appendChooseNextSabaccValueIfNeeded(_subAction, _currentPlayerId, _cardsWithVariableValue, _cloneOnlyCards);

                                                        }
                                                    }
                                            );
                                        }
                                    }
                            ));
                }
                // Check if the card selected is a wildcard
                else if (Filters.and(wildCards).accepts(game.getGameState(), game.getModifiersQuerying(), selectedCard)) {
                    // Ask player to choose wildcard value
                    int defaultValue = Math.min(_wildCardHighestValue, Math.max(_wildCardLowestValue, (int) selectedCard.getSabaccValue()));
                    chooseValueSubAction.appendEffect(
                            new PlayoutDecisionEffect(chooseValueSubAction, _currentPlayerId,
                                    new IntegerAwaitingDecision("Choose wild card value ", _wildCardLowestValue, _wildCardHighestValue, defaultValue) {
                                        @Override
                                        public void decisionMade(int result) throws DecisionResultInvalidException {
                                            selectedCard.setSabaccValue(result);

                                            // Choose next card
                                            appendChooseNextSabaccValueIfNeeded(_subAction, _currentPlayerId, _cardsWithVariableValue, _cloneOnlyCards);
                                        }
                                    }
                            ));
                }
                // Check if the card selected if a clone card
                else if (Filters.and(_cloneCards).accepts(game.getGameState(), game.getModifiersQuerying(), selectedCard)) {
                    final Integer optionalCloneValue = getCloneCardValueAsPerk(game, _currentPlayerId);
                    if (optionalCloneValue != null) {
                        // Ask if player wants to use the optional clone card value
                        chooseValueSubAction.appendEffect(
                                new PlayoutDecisionEffect(chooseValueSubAction, _currentPlayerId,
                                        new YesNoDecision("Do you want use " + optionalCloneValue + " as the clone card value?") {
                                            @Override
                                            protected void yes() {
                                                selectedCard.setSabaccValue(optionalCloneValue);

                                                // Choose next card
                                                appendChooseNextSabaccValueIfNeeded(_subAction, _currentPlayerId, _cardsWithVariableValue, _cloneOnlyCards);
                                            }
                                            @Override
                                            protected void no() {
                                                // With only clone cards in hand there is no value to clone, so the card is 0
                                                if (!Filters.canSpot(game.getGameState().getSabaccHand(_currentPlayerId), game, Filters.not(Filters.and(_cloneCards)))) {
                                                    selectedCard.setSabaccValue(0);
                                                    appendChooseNextSabaccValueIfNeeded(_subAction, _currentPlayerId, _cardsWithVariableValue, _cloneOnlyCards);
                                                    return;
                                                }
                                                // Ask player to choose another card to clone its value
                                                chooseValueSubAction.appendEffect(
                                                        new ChooseCardsFromSabaccHandOrFromTableEffect(chooseValueSubAction, _currentPlayerId, _currentPlayerId, 1, 1, false,
                                                                Filters.or(Filters.and(Filters.inSabaccHand(_currentPlayerId), Filters.not(Filters.and(_cloneCards))),
                                                                           Filters.and(Filters.in_play, Filters.mayBeClonedInSabacc(_currentPlayerId)))) {
                                                            @Override
                                                            protected void cardsSelected(final SwccgGame game, Collection<PhysicalCard> nonCloneSelectedCards) {
                                                                PhysicalCard selectedNonClone = nonCloneSelectedCards.iterator().next();
                                                                cloneSabaccValue(game, selectedCard, selectedNonClone);

                                                                // Choose next card
                                                                appendChooseNextSabaccValueIfNeeded(_subAction, _currentPlayerId, _cardsWithVariableValue, _cloneOnlyCards);
                                                            }
                                                            @Override
                                                            public String getChoiceText(int numCardsToChoose) {
                                                                return "Choose card to clone value";
                                                            }
                                                        }
                                                );
                                            }
                                        }
                                ));
                    }
                    else {
                        // Ask player to choose another card to clone its value
                        chooseValueSubAction.appendEffect(
                                new ChooseCardsFromSabaccHandOrFromTableEffect(chooseValueSubAction, _currentPlayerId, _currentPlayerId, 1, 1, false,
                                        Filters.or(Filters.and(Filters.inSabaccHand(_currentPlayerId), Filters.not(Filters.and(_cloneCards))),
                                                   Filters.and(Filters.in_play, Filters.mayBeClonedInSabacc(_currentPlayerId)))) {
                                    @Override
                                    protected void cardsSelected(final SwccgGame game, Collection<PhysicalCard> nonCloneSelectedCards) {
                                        PhysicalCard selectedNonClone = nonCloneSelectedCards.iterator().next();
                                        cloneSabaccValue(game, selectedCard, selectedNonClone);

                                        // Choose next card
                                        appendChooseNextSabaccValueIfNeeded(_subAction, _currentPlayerId, _cardsWithVariableValue, _cloneOnlyCards);
                                    }
                                    @Override
                                    public String getChoiceText(int numCardsToChoose) {
                                        return "Choose card to clone value";
                                    }
                                }
                        );
                    }
                }
                else {
                    // Refresh the destiny value and use that
                    chooseValueSubAction.appendEffect(
                            new RefreshPrintedDestinyValuesEffect(chooseValueSubAction, selectedCards) {
                                @Override
                                protected void refreshedPrintedDestinyValues() {
                                    selectedCard.setSabaccValue(game.getModifiersQuerying().getDestiny(game.getGameState(), selectedCard));

                                    // Choose next card
                                    appendChooseNextSabaccValueIfNeeded(_subAction, _currentPlayerId, _cardsWithVariableValue, _cloneOnlyCards);

                                }
                            }
                    );
                }
                _subAction.stackSubAction(chooseValueSubAction);
            }
        }

        /**
         * Makes the clone card take on the value of the other card. A card on table (e.g. Devaronian) is not in a
         * sabacc hand, so its value is its destiny number.
         */
        private void cloneSabaccValue(SwccgGame game, PhysicalCard cloneCard, PhysicalCard clonedCard) {
            if (!Filters.inSabaccHand(_currentPlayerId).accepts(game, clonedCard)) {
                clonedCard.setSabaccValue(game.getModifiersQuerying().getDestiny(game.getGameState(), clonedCard));
            }
            cloneCard.setSabaccCardCloned(clonedCard);
        }

        /**
         * Continues prompting only while clone/wild (variable) cards still need a sabacc value.
         * When every card has a value, play continues automatically — no Done click required.
         */
        private void appendChooseNextSabaccValueIfNeeded(SubAction subAction, String playerId, Collection<PhysicalCard> cardsWithVariableValue,
                                                         Collection<PhysicalCard> cloneOnlyCards) {
            if (!cardsStillNeedingSabaccValue(cardsWithVariableValue).isEmpty()) {
                subAction.appendEffect(
                        new ChooseSabaccValuesEffect(subAction, playerId, cardsWithVariableValue, cloneOnlyCards));
            }
        }

        /**
         * The cards to offer now: wild cards (and other cards still needing a value) first, clone cards only once those
         * all have a value. A clone copies its card's value as it stands, so cloning a wild card that has no value yet
         * would leave the clone without one too (swccg-guild/work#89).
         */
        static List<PhysicalCard> cardsToOfferNow(Collection<PhysicalCard> cardsWithVariableValue, Collection<PhysicalCard> cloneOnlyCards) {
            List<PhysicalCard> unset = cardsStillNeedingSabaccValue(cardsWithVariableValue);
            List<PhysicalCard> first = new ArrayList<PhysicalCard>();
            for (PhysicalCard card : unset)
                if (cloneOnlyCards == null || !cloneOnlyCards.contains(card))
                    first.add(card);
            return first.isEmpty() ? unset : first;
        }

        /**
         * Cards among the variable sabacc cards that still need a value assigned.
         */
        private static List<PhysicalCard> cardsStillNeedingSabaccValue(Collection<PhysicalCard> cardsWithVariableValue) {
            List<PhysicalCard> unset = new ArrayList<PhysicalCard>();
            for (PhysicalCard card : cardsWithVariableValue) {
                if (card.getSabaccValue() == -1) {
                    unset.add(card);
                }
            }
            return unset;
        }

    }

    /**
     * A private effect that performs the steps for a sabacc victory.
     */
    /** A player's sabacc hand as it stands at the end of the hand, for a sabacc table to show the showdown. */
    private List<SabaccShownCard> shown(SwccgGame game, String playerId) {
        List<SabaccShownCard> cards = new ArrayList<SabaccShownCard>();
        for (PhysicalCard card : game.getGameState().getSabaccHand(playerId)) {
            PhysicalCard cloned = card.getSabaccCardCloned();
            float value = cloned != null ? cloned.getSabaccValue() : card.getSabaccValue();
            String kind = cloned != null || Filters.and(_cloneCards).accepts(game.getGameState(), game.getModifiersQuerying(), card) ? "clone"
                    : Filters.and(Filters.or(_wildCardsForPlayer, _wildCardsForOpponent, getWildCardsFilterAsPerk(game, playerId))).accepts(game.getGameState(), game.getModifiersQuerying(), card) ? "wild" : "fixed";
            // A perfect sabacc ends the hand before values are chosen: a plain card still counts its destiny, a card that
            // needed a choice has no value
            if (value < 0 && "fixed".equals(kind) && !Filters.multipleDestinyValues.accepts(game.getGameState(), game.getModifiersQuerying(), card))
                value = game.getModifiersQuerying().getDestiny(game.getGameState(), card);
            cards.add(new SabaccShownCard(card.getBlueprintId(true), card.getBlueprint().getTitle(), value < 0 ? null : Math.round(value), kind));
        }
        return cards;
    }

    /** The total of a hand revealed by a perfect sabacc, or null if one of its cards never got a value. */
    private Float shownTotal(SwccgGame game, String playerId, List<SabaccShownCard> cards) {
        for (SabaccShownCard card : cards)
            if (card.value() == null)
                return null;
        return game.getModifiersQuerying().getSabaccTotal(game.getGameState(), playerId);
    }

    private void noteSabacc(SwccgGame game, String winner, boolean perfect, boolean clone) {
        if (winner == null)
            return;
        AchievementListener listener = game.getAchievementListener();
        if (listener != null)
            listener.onFact(game, winner, "sabacc-win|" + (perfect ? "1" : "0") + "|" + (clone ? "1" : "0"));
    }

    private class SabaccVictoryEffect extends AbstractSubActionEffect {
        private String _winningPlayerId;
        private PhysicalCard _characterToWin;
        private boolean _winsDouble;

        /**
         * Creates an effect that performs the steps for a sabacc victory.
         * @param action the action performing this effect
         * @param winningPlayerId the sabacc winner
         * @param characterToWin the sabacc winning character, or null
         * @param winsDouble true if 'wins double' (typically, from a perfect sabacc), otherwise false
         */
        public SabaccVictoryEffect(Action action, String winningPlayerId, PhysicalCard characterToWin, boolean winsDouble) {
            super(action);
            _winningPlayerId = winningPlayerId;
            _characterToWin = characterToWin;
            _winsDouble = winsDouble;
        }

        @Override
        public boolean isPlayableInFull(SwccgGame game) {
            return true;
        }

        @Override
        protected SubAction getSubAction(SwccgGame game) {
            final SubAction subAction = new SubAction(_action);

            // Record sabacc victory
            subAction.appendEffect(
                    new RecordSabaccVictoryEffect(subAction, _characterToWin));
            // Trigger to perform any responses to winning/losing a game of sabacc.
            subAction.appendEffect(
                    new TriggeringResultEffect(subAction, new SabaccWinnerDeterminedResult(subAction, _characterToWin)));

            // Determine cards to place in Used Pile or be lost
            subAction.appendEffect(
                    new PassthruEffect(subAction) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            // At a sabacc table the bet is the stake: no cards are taken or lost
                            if (_tableHandListener != null)
                                return;
                            final String losingPlayerId = game.getOpponent(_winningPlayerId);
                            Collection<PhysicalCard> losersSabaccHand = game.getGameState().getSabaccHand(losingPlayerId);
                            int numberOfCardsAffected = _winsDouble ? 2 : 1;
                            // Cards that may never be won in sabacc are never stakes (they may still be chosen to be lost)
                            Filter stakesFilter = Filters.and(_stakes, Filters.not(Filters.mayNeverBeWonInSabacc));
                            Collection<PhysicalCard> cardsToStealFrom = Filters.filter(losersSabaccHand, game, stakesFilter);
                            Collection<PhysicalCard> cardsToLoseFrom = Filters.filter(losersSabaccHand, game, Filters.not(stakesFilter));

                            int numberOfCardsToSteal = Math.min(numberOfCardsAffected, cardsToStealFrom.size());
                            int numberOfCardsToLose = Math.min(numberOfCardsAffected - numberOfCardsToSteal, cardsToLoseFrom.size());

                            // Winner chooses cards to put to Used Pile and/or be lost from opponent's sabacc hand
                            final SubAction collectWinningsAction = new SubAction(subAction);
                            if (numberOfCardsToSteal > 0) {
                                collectWinningsAction.appendEffect(
                                        new ChooseCardsFromSabaccHandEffect(collectWinningsAction, _winningPlayerId, losingPlayerId, numberOfCardsToSteal, numberOfCardsToSteal, Filters.in(cardsToStealFrom)) {
                                            @Override
                                            protected void cardsSelected(SwccgGame game, Collection<PhysicalCard> selectedCards) {
                                                game.getGameState().sendMessage(_winningPlayerId + " chooses to place " + GameUtils.getAppendedNames(selectedCards) + " as stakes won to Used Pile");

                                                collectWinningsAction.appendEffect(
                                                        new PlaceCardsInCardPileFromSabaccHandEffect(collectWinningsAction, _winningPlayerId, losingPlayerId, selectedCards, Zone.USED_PILE, _winningPlayerId));
                                            }
                                            @Override
                                            public String getChoiceText(int numCardsToChoose) {
                                                return "Choose card" + GameUtils.s(numCardsToChoose) + " to place in your Used Pile";
                                            }
                                        }
                                );
                            }
                            if (numberOfCardsToLose > 0) {
                                collectWinningsAction.appendEffect(
                                        new ChooseCardsFromSabaccHandEffect(collectWinningsAction, _winningPlayerId, losingPlayerId, numberOfCardsToLose, numberOfCardsToLose, Filters.in(cardsToLoseFrom)) {
                                            @Override
                                            protected void cardsSelected(SwccgGame game, Collection<PhysicalCard> selectedCards) {
                                                game.getGameState().sendMessage(_winningPlayerId + " chooses " + GameUtils.getAppendedNames(selectedCards) + " to be lost");

                                                collectWinningsAction.appendEffect(
                                                        new LoseCardsFromSabaccHandEffect(collectWinningsAction, losingPlayerId, selectedCards));
                                            }
                                            @Override
                                            public String getChoiceText(int numCardsToChoose) {
                                                return "Choose card" + GameUtils.s(numCardsToChoose) + " to be lost";
                                            }
                                        }
                                );
                            }
                            subAction.stackSubAction(collectWinningsAction);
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

    /**
     * Determines if sabacc can be initiated.
     * @param game the game
     * @return true or false
     */
    private boolean canSabaccBeInitiated(SwccgGame game) {
        return !game.getGameState().isDuringBattle()
                && game.getGameState().getReserveDeckSize(game.getDarkPlayer())>=2 && game.getGameState().getReserveDeckSize(game.getLightPlayer())>=2;
    }

    /**
     * Gets the additional wild card filter for the player.
     * @param game the game
     * @param playerId the player
     * @return additional wild card filter
     */
    /**
     * The variable cards in a hand that can only be clone cards: clone cards that are not also wild (or wild by a
     * perk) for this player, as the value step treats them (wild comes first there).
     */
    private Collection<PhysicalCard> cloneOnlyCards(SwccgGame game, String playerId, Collection<PhysicalCard> cardsWithVariableValue) {
        Filterable wild = playerId.equals(_playerId) ? _wildCardsForPlayer : _wildCardsForOpponent;
        return Filters.filter(cardsWithVariableValue, game,
                Filters.and(_cloneCards, Filters.not(Filters.or(wild, getWildCardsFilterAsPerk(game, playerId)))));
    }

    private Filterable getWildCardsFilterAsPerk(SwccgGame game, String playerId) {
        if (!game.getModifiersQuerying().hasFlagActive(game.getGameState(), ModifierFlag.MAY_NOT_USE_WILD_CARDS_IN_SABACC, playerId)) {
            // At a sabacc table both players play by the Interrupt's rules, perks included, whoever is seated
            if (_tableHandListener != null && _wildCardPerks != null && !_wildCardPerks.isEmpty())
                return _wildCardPerks.values().iterator().next();
            PhysicalCard cardPlayingSabacc = playerId.equals(_action.getPerformingPlayer()) ? _sabaccPlayer : _opponentSabaccPlayer;
            if (cardPlayingSabacc != null && _wildCardPerks != null) {
                for (Filterable key : _wildCardPerks.keySet()) {
                    if (Filters.and(key).accepts(game.getGameState(), game.getModifiersQuerying(), cardPlayingSabacc))
                        return _wildCardPerks.get(key);
                }
            }
        }
        return Filters.none;
    }

    /**
     * Determines if the player's sabacc character may use clone cards as a value above 0 (a gambler or Jabba, as 4's).
     */
    private boolean mayUseCloneCardsAsNonZeroValue(SwccgGame game, String playerId) {
        Integer cloneValue = getCloneCardValueAsPerk(game, playerId);
        return cloneValue != null && cloneValue > 0;
    }

    /**
     * Gets the optional clone card value for the player.
     * @param game the game
     * @param playerId the player
     * @return optional clone card value, or null
     */
    private Integer getCloneCardValueAsPerk(SwccgGame game, String playerId) {
        // At a sabacc table both players play by the Interrupt's rules, perks included, whoever is seated
        if (_tableHandListener != null && _cloneCardPerks != null && !_cloneCardPerks.isEmpty())
            return _cloneCardPerks.values().iterator().next();
        PhysicalCard cardPlayingSabacc = playerId.equals(_action.getPerformingPlayer()) ? _sabaccPlayer : _opponentSabaccPlayer;
        if (cardPlayingSabacc != null && _cloneCardPerks != null) {
            for (Filterable key : _cloneCardPerks.keySet()) {
                if (Filters.and(key).accepts(game.getGameState(), game.getModifiersQuerying(), cardPlayingSabacc))
                    return _cloneCardPerks.get(key);
            }
        }
        return null;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return _sabaccInitiated;
    }
}
