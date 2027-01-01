package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.odds.OddsTable;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.senate.SenateTable;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardCounts;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.communication.InGameStatisticsListener;
import com.gempukku.swccgo.communication.UserFeedback;
import com.gempukku.swccgo.game.*;
import com.gempukku.swccgo.game.layout.LocationsLayout;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.SeparatelyOrCombinedFiringState;
import com.gempukku.swccgo.game.state.actions.DefaultActionsEnvironment;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.PlayerOrder;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersEnvironment;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersLogic;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.Collections;
import java.util.ArrayList;
import java.util.*;

/**
 * The implementation of an SwccgGame.
 */
public class DefaultSwccgGame implements SwccgGame {
    private GameState _gameState;
    private ModifiersLogic _modifiersLogic;
    private ActionsEnvironment _actionsEnvironment;
    /** Not saved. The mediator attaches a fresh watcher when a game is resumed. */
    private transient AchievementListener _achievementListener;
    private UserFeedback _userFeedback;
    private TurnProcedure _turnProcedure;

    private SwccgFormat _format;
    private boolean _useBonusAbilities;
    private Set<String> _allPlayers;
    private String _lightPlayerId;
    private String _darkPlayerId;
    // #176: both decks are the same side of the Force
    private boolean _sameSide;
    private Side _sameSideDeckSide;
    private SwccgCardBlueprintLibrary _library;
    private Map<String, String> _decks;
    private Map<String, List<String>> _cards;
    private Map<String, List<String>> _outSideOfDeckCards;
    private String _winnerPlayerId;
    private Map<String, String> _losers = new LinkedHashMap<String, String>();
    private List<String> _winners = Collections.emptyList();
    // More than two players: who gave up or ran out of time. A revert does not bring them back.
    private final Map<String, GameEndReason> _gaveUp = new LinkedHashMap<String, GameEndReason>();
    private boolean _cancelled;
    private Set<String> _requestedCancel = new HashSet<String>();
    private Map<String, Integer> _requestedExtendGameTimer = new HashMap<String, Integer>();
    private Set<String> _requestedDisableActionTimer = new HashSet<String>();
    private boolean _finished;
    private SabaccTable _sabaccTable;
    private PodraceTable _podraceTable;
    private LightsaberTable _lightsaberTable;
    private SenateTable _senateTable;
    private SenateBattleTable _senateBattleTable;
    private AsteroidTable _asteroidTable;
    private OddsTable _oddsTable;
    private Map<String, Integer> _playerClocks;

    private Map<String, Set<Phase>> _autoPassConfiguration = new HashMap<String, Set<Phase>>();
    private Set<GameStateListener> _gameStateListeners = new LinkedHashSet<GameStateListener>();
    private Set<GameResultListener> _gameResultListeners = new HashSet<GameResultListener>();
    private Set<InGameStatisticsListener> _inGameStatisticsListeners = new HashSet<InGameStatisticsListener>();

    // How often each player took the game back. Kept here and not in the game state, which a revert puts back.
    private Map<String, Integer> _revertsMade;
    private int _nextShapshotId;
    private GameSnapshot _snapshotToRestore;
    private List<GameSnapshot> _snapshots = new LinkedList<GameSnapshot>();
    private static final int NUM_PREV_TURN_SNAPSHOTS_TO_KEEPS = 1;
    // More than two players: a snapshot holds all their cards, so only the last steps can be reverted
    private static final int MOST_SNAPSHOTS_FOR_SEATS = 20;

    private boolean _testEnv = false;

    private transient boolean _holdsGameStats;
    private transient boolean _gameStatsDue;

    /**
     * Creates a game.
     * @param format the format of the game
     * @param decks the decks
     * @param userFeedback the user feedback
     * @param library the library of all cards
     */
    public DefaultSwccgGame(SwccgFormat format, Map<String, SwccgDeck> decks, UserFeedback userFeedback, final SwccgCardBlueprintLibrary library, Map<String, Integer> playerClocks, boolean useBonusAbilities) {
        this(format, null, decks, userFeedback, library, playerClocks, useBonusAbilities);
    }

    /**
     * Creates a game for the players of a seat plan (docs/multiplayer.md). With two seats it is the same game as without a
     * plan: the decks decide who is Dark and who is Light.
     * @param seatPlan who sits where; null for a game for two players
     * @param decks the deck of every player in the plan
     */
    public DefaultSwccgGame(SwccgFormat format, SeatPlan seatPlan, Map<String, SwccgDeck> decks, UserFeedback userFeedback, final SwccgCardBlueprintLibrary library, Map<String, Integer> playerClocks, boolean useBonusAbilities) {
        boolean moreThanTwo = seatPlan != null && seatPlan.getSeats().size() > 2;
        if (seatPlan != null && !decks.keySet().equals(new HashSet<String>(seatPlan.getPlayers())))
            throw new IllegalArgumentException("Every seat needs a deck, and only the seats: " + seatPlan.getPlayers() + ", decks of " + decks.keySet());
        if (moreThanTwo) {
            for (SeatPlan.Seat seat : seatPlan.getSeats()) {
                if (decks.get(seat.getPlayerId()).getSide(library) != seat.getDeckSide())
                    throw new IllegalArgumentException("The deck of " + seat.getPlayerId() + " is not a " + seat.getDeckSide().getHumanReadable() + " deck");
            }
        }
        _format = format;
        _library = library;
        _allPlayers = decks.keySet();
        _playerClocks = playerClocks;
        _useBonusAbilities = useBonusAbilities;

        // Sets the "cards in deck" and "cards outside of deck" for each player
        _cards = new HashMap<String, List<String>>();
        _outSideOfDeckCards = new HashMap<String, List<String>>();
        _decks = new HashMap<String, String>();
        for (String playerId : _allPlayers) {
            List<String> deck = new LinkedList<String>();
            List<String> outsideOfDeck = new LinkedList<String>();

            SwccgDeck swccgDeck = decks.get(playerId);

            // if this is a playtesting game, add in any playtesting defensive shields that are not in the deck
            if ("Playtesting".equals(format.getName())) {
                loadPlaytestingShields(swccgDeck);
            }


            _decks.put(playerId, swccgDeck.toString());
            deck.addAll(swccgDeck.getCards());
            outsideOfDeck.addAll(swccgDeck.getCardsOutsideDeck());

            if (swccgDeck.getSide(library)==(Side.DARK))
                _darkPlayerId = playerId;
            else
                _lightPlayerId = playerId;

            _cards.put(playerId, deck);
            _outSideOfDeckCards.put(playerId, outsideOfDeck);
        }

        // #176 same-side game: both decks are one side of the Force. Seat the players in name order for now; the coin
        // toss at game start decides who takes the Light Side seat.
        if (_allPlayers.size() == 2 && (_darkPlayerId == null || _lightPlayerId == null)) {
            List<String> names = new ArrayList<String>(_allPlayers);
            Collections.sort(names);
            _darkPlayerId = names.get(0);
            _lightPlayerId = names.get(1);
            _sameSide = true;
            _sameSideDeckSide = decks.get(names.get(0)).getSide(library);
        }

        _gameState = new GameState(this);
        if (moreThanTwo)
            _gameState.setSeatPlan(seatPlan);
        _gameState.setStartingCredits(format.getDefaultStartingCredits());
        _modifiersLogic = new ModifiersLogic(this);
        _userFeedback = userFeedback;

        ActionStack actionStack = new ActionStack();
        _turnProcedure = new TurnProcedure(this, userFeedback, actionStack);
        _actionsEnvironment = new DefaultActionsEnvironment(this, actionStack);

        // Apply any additional rules
        RuleSet ruleSet = new RuleSet(_actionsEnvironment, _modifiersLogic);
        ruleSet.applyRuleSet(this);
    }

    /** Restore the header's effective setup before a resumed snapshot is published, without changing its base format. */
    public void restoreGameFormat(SwccgFormat format) {
        if (format == null || !Objects.equals(_format.getBaseCode(), format.getBaseCode()))
            throw new IllegalArgumentException("A resumed setup must keep the saved game's base format");
        _format = format;
    }

    @Override
    public SwccgFormat getFormat() {
        return _format;
    }

    @Override
    public void startGame() {
        if (!_cancelled) {
            // #176: in a same-side game, a coin toss decides who takes the Light Side seat
            // (parity of a whole 64-bit draw: the first nextBoolean() of nearby seeds is nearly constant)
            if (_sameSide && Long.bitCount(_gameState.getRandom().nextLong()) % 2 == 1) {
                String dark = _darkPlayerId;
                _darkPlayerId = _lightPlayerId;
                _lightPlayerId = dark;
            }
            if (_gameState.getSeatsInPlay() != null) {
                String first = _gameState.getSeatsInPlay().getPlan().getPlayers().get(0);
                _gameState.init(_gameState.getSeatsInPlay().getPlayerOrder(), first, null, _cards, _outSideOfDeckCards, _library);
                _gameState.setLocationsLayout(new LocationsLayout(_library));
                _turnProcedure.carryOutPendingActionsUntilDecisionNeeded();
                return;
            }
            // Initially set dark side to go first
            List<String> orderedPlayers = new LinkedList<String>();
            orderedPlayers.add(_darkPlayerId);
            orderedPlayers.add(_lightPlayerId);
            _gameState.init(new PlayerOrder(orderedPlayers), _darkPlayerId, _lightPlayerId, _cards, _outSideOfDeckCards, _library);
            if (_sameSide) {
                _gameState.setSameSideGame(true);
                _gameState.sendMessage("Both decks are " + _sameSideDeckSide.getHumanReadable() + "; coin toss: "
                        + _lightPlayerId + " takes the Light Side seat and " + _darkPlayerId + " the Dark Side seat. Each location's Force icons face the player who deployed it, whatever their color.");
            }

            // Generate locations layout
            _gameState.setLocationsLayout(new LocationsLayout(_library));

            // begin the game
            _turnProcedure.carryOutPendingActionsUntilDecisionNeeded();
        }
    }

    @Override
    public void carryOutPendingActionsUntilDecisionNeeded() {
        if (!_cancelled) {
           _turnProcedure.carryOutPendingActionsUntilDecisionNeeded();
            while (!_finished && answerForLeavingPlayers())
                _turnProcedure.carryOutPendingActionsUntilDecisionNeeded();

            // Restore snapshot if it was requested
            while (_snapshotToRestore != null) {
                restoreSnapshot();
                carryOutPendingActionsUntilDecisionNeeded();
            }
        }
    }

    @Override
    public String getLightPlayer() {
        return getPlayer(Side.LIGHT);
    }

    @Override
    public String getDarkPlayer() {
        return getPlayer(Side.DARK);
    }

    @Override
    public String getPlayer(Side side) {
        if (_gameState != null && _gameState.getSeatsInPlay() != null)
            return _gameState.getPlayer(side);
        if (side==Side.DARK)
            return _darkPlayerId;
        else
            return _lightPlayerId;
    }

    @Override
    public Side getSameSideDeckSide() {
        return _sameSideDeckSide;
    }

    @Override
    public Side getSide(String playerId) {
        if (_gameState != null && _gameState.getSeatsInPlay() != null)
            return _gameState.getSide(playerId);
        if (playerId != null && playerId.equals(_darkPlayerId))
            return Side.DARK;
        else
            return Side.LIGHT;
    }

    @Override
    public String getOpponent(String playerId) {
        if (_gameState != null && _gameState.getSeatsInPlay() != null) {
            _gameState.getSeatsInPlay().cardAsksForOpponent(playerId);
            return _gameState.getOpponent(playerId);
        }
        if (playerId.equals(_darkPlayerId))
            return _lightPlayerId;
        else
            return _darkPlayerId;
    }

    @Override
    public PhysicalCard findCardByPermanentId(Integer permanentCardId) {
        return _gameState.findCardByPermanentId(permanentCardId);
    }

    @Override
    public String getWinner() {
        return _winnerPlayerId;
    }

    @Override
    public boolean isFinished() {
        return _finished;
    }

    @Override
    public void abortGame() {
        if (!_finished) {
            _cancelled = true;

            if (_gameState != null) {
                _gameState.sendMessage("Game was canceled due to an error. Please report this error.");
            }

            for (GameResultListener gameResultListener : _gameResultListeners)
                gameResultListener.gameCancelled();

            for(InGameStatisticsListener gameStatisticsListener: _inGameStatisticsListeners) {
                gameStatisticsListener.writePileCounts(this,true);
            }

            _finished = true;
        }
    }

    @Override
    public void performAutoCancelGame() {
        performCancelGameByRequest(true);
    }

    private void performCancelGameByRequest(boolean automatically) {
        if (!_finished) {
            _cancelled = true;

            if (_gameState != null) {
                if (automatically)
                    _gameState.sendMessage("Game was cancelled, since not all players performed at least one action.");
                else
                    _gameState.sendMessage("Game was cancelled, as requested by all parties.");
            }

            for (GameResultListener gameResultListener : _gameResultListeners)
                gameResultListener.gameCancelled();

            for(InGameStatisticsListener gameStatisticsListener: _inGameStatisticsListeners) {
                gameStatisticsListener.writePileCounts(this,true);
            }

            _finished = true;
        }
    }

    @Override
    public boolean isCancelled() {
        return _cancelled;
    }

    @Override
    public List<String> getWinners() {
        return _winners;
    }

    /** More than two players: this player is out. The game goes on until one team is left. */
    private void playerIsOut(String playerId, GameEndReason reason) {
        SeatsInPlay seats = _gameState.getSeatsInPlay();
        if (!seats.isIn(playerId))
            return;
        seats.startLeaving(playerId, reason.getHumanReadable());
        _gameState.sendMessage(playerId + " is out of the game due to: " + reason.getHumanReadable());
        if (seats.getTeamsIn().size() == 1)
            teamWon(seats.getTeamsIn().iterator().next(), GameEndReason.getOpponentsReason(reason).getHumanReadable());
    }

    private void teamWon(int team, String reason) {
        SeatsInPlay seats = _gameState.getSeatsInPlay();
        // A teammate who is out wins too; the players still in are named first
        List<String> winners = seats.getTeam(team);
        winners.sort(Comparator.comparing(player -> !seats.isIn(player)));
        _winners = Collections.unmodifiableList(winners);
        _winnerPlayerId = winners.get(0);
        _losers.putAll(seats.getLostBecause());
        _losers.keySet().removeAll(winners);
        _gameState.sendMessage(String.join(" and ", winners) + (winners.size() == 1 ? " is the winner" : " are the winners") + " due to: everybody else is out of the game");
        _gameState.sendMessage(seats.describeFinish(winners));

        for (GameResultListener gameResultListener : _gameResultListeners)
            gameResultListener.gameFinishedForSeats(seats.getPlan(), _winners, reason, Collections.unmodifiableMap(_losers));

        for (InGameStatisticsListener gameStatisticsListener : _inGameStatisticsListeners)
            gameStatisticsListener.writePileCounts(this, true);

        _finished = true;
    }

    /**
     * Someone who is out while an action is in progress still has to answer what the action asks: answer for them, so the
     * others can finish it.
     * @return true if there was something to answer
     */
    private boolean answerForLeavingPlayers() {
        if (_gameState.getSeatsInPlay() == null || _snapshotToRestore != null)
            return false;
        boolean answered = false;
        for (String playerId : _gameState.getSeatedPlayers()) {
            AwaitingDecision decision = _userFeedback.getAwaitingDecision(playerId);
            if (decision == null || _gameState.getSeatsInPlay().isIn(playerId))
                continue;
            _userFeedback.participantDecided(playerId);
            ForcedAnswers.answer(decision);
            answered = true;
        }
        return answered;
    }

    private void gameWon(String winner, String reason) {
        _winnerPlayerId = winner;
        _winners = Collections.singletonList(winner);

        if (_gameState != null)
            _gameState.sendMessage(_winnerPlayerId + " is the winner due to: " + reason);

        if (_achievementListener != null)
            _achievementListener.onGameFinished(this, winner, reason);

        String winnerSide = (getSide(winner)==Side.DARK) ? "Dark" : "Light";
        String loserSide = (getSide(winner)==Side.DARK) ? "Light" : "Dark";

        for (GameResultListener gameResultListener : _gameResultListeners)
            gameResultListener.gameFinished(_winnerPlayerId, reason, _losers, winnerSide, loserSide);

        for(InGameStatisticsListener gameStatisticsListener: _inGameStatisticsListeners) {
            gameStatisticsListener.writePileCounts(this, true);
        }

        _finished = true;
    }

    @Override
    public void playerLost(String playerId, GameEndReason reason) {
        if (!_finished) {
            if (_gameState.getSeatsInPlay() != null) {
                if (reason != GameEndReason.LOSS__FORCE_DEPLETED)
                    _gaveUp.put(playerId, reason);
                playerIsOut(playerId, reason);
            }
            else if (_losers.get(playerId) == null) {
                _losers.put(playerId, reason.getHumanReadable());
                if (_gameState != null) {
                    _gameState.sendMessage(playerId + " lost due to: " + reason.getHumanReadable());
                }
                gameWon(getOpponent(playerId), GameEndReason.getOpponentsReason(reason).getHumanReadable());
            }
        }
    }

    /** Players who are out do not count. */
    private boolean isRequestedByAll(Set<String> players) {
        if (_gameState.getSeatsInPlay() != null)
            return players.containsAll(_gameState.getSeatsInPlay().getPlayersIn());
        return players.size() >= _allPlayers.size();
    }

    @Override
    public void requestCancel(String playerId) {
        // Ignore if game is already finished
        if (_finished)
             return;

        _gameState.sendMessage(playerId + " has requested the game to be canceled. Game will be canceled if requested by all players");
        _requestedCancel.add(playerId);
        if (isRequestedByAll(_requestedCancel)) {
            performCancelGameByRequest(false);
        }
    }

    @Override
    public void requestExtendGameTimer(String playerId, int minutes) {
        _gameState.sendMessage(playerId + " has requested the game timer to be extended by " + minutes + " minutes. The game timer will be extended if requested by all players");
        Integer currentPlayerTimer = _requestedExtendGameTimer.get(playerId);
        if (currentPlayerTimer == null) {
            currentPlayerTimer = 0;
        }
        _requestedExtendGameTimer.put(playerId, currentPlayerTimer + minutes);
    }

    @Override
    public int getGameTimerExtendedInMinutes() {
        if (isRequestedByAll(_requestedExtendGameTimer.keySet())) {
            return Collections.min(_requestedExtendGameTimer.values());
        }
        return 0;
    }

    @Override
    public void requestDisableActionTimer(String playerId) {
        _gameState.sendMessage(playerId + " has requested the action timer to be disabled. The action timer will be disabled if requested by all players.");
        _requestedDisableActionTimer.add(playerId);
    }

    @Override
    public boolean isActionTimerDisabled() {
        return isRequestedByAll(_requestedDisableActionTimer);
    }


    @Override
    public GameState getGameState() {
        return _gameState;
    }

    @Override
    public void holdGameStats(boolean hold) {
        _holdsGameStats = hold;
        if (!hold && _gameStatsDue) {
            _gameStatsDue = false;
            _turnProcedure.refreshGameStats();
        }
    }

    @Override
    public void dropHeldGameStats() {
        _holdsGameStats = _gameStatsDue = false;
    }

    @Override
    public boolean isHoldingGameStats() {
        if (_holdsGameStats)
            _gameStatsDue = true;
        return _holdsGameStats;
    }

    @Override
    public GameStats getGameStats() {
        return _turnProcedure.getGameStats();
    }

    @Override
    public ActionsEnvironment getActionsEnvironment() {
        return _actionsEnvironment;
    }

    @Override
    public AchievementListener getAchievementListener() {
        return _achievementListener;
    }

    @Override
    public void setAchievementListener(AchievementListener listener) {
        _achievementListener = listener;
    }

    @Override
    public ModifiersEnvironment getModifiersEnvironment() {
        return _modifiersLogic;
    }

    @Override
    public ModifiersQuerying getModifiersQuerying() {
        return _modifiersLogic;
    }

    @Override
    public UserFeedback getUserFeedback() {
        return _userFeedback;
    }

    /**
     * Makes this game a sabacc table (swccg-guild/work#89). Call before {@link #startGame()}.
     * @param sabaccTable the table's settings
     */
    public void setSabaccTable(SabaccTable sabaccTable) {
        _sabaccTable = sabaccTable;
    }

    @Override
    public SabaccTable getSabaccTable() {
        return _sabaccTable;
    }

    @Override
    public void endSabaccTable(String winner, String reason) {
        if (_finished)
            return;
        if (_gameState != null)
            _gameState.sendMessage(reason);
        String loser = getOpponent(winner);
        if (_losers.get(loser) == null)
            _losers.put(loser, "Sabacc table closed");
        gameWon(winner, reason);
    }

    @Override
    public void endStoryGame(String winner, String reason) {
        if (_finished)
            return;
        String loser = getOpponent(winner);
        _losers.putIfAbsent(loser, reason);
        gameWon(winner, reason);
    }

    /**
     * Makes this game a single Podrace. Call before {@link #startGame()}.
     * @param podraceTable the race's settings
     */
    public void setPodraceTable(PodraceTable podraceTable) {
        _podraceTable = podraceTable;
    }

    @Override
    public PodraceTable getPodraceTable() {
        return _podraceTable;
    }

    @Override
    public void endPodraceTable(String winner, String reason) {
        if (_finished)
            return;
        if (_gameState != null)
            _gameState.sendMessage(reason);
        String loser = getOpponent(winner);
        if (_losers.get(loser) == null)
            _losers.put(loser, "Lost the Podrace");
        gameWon(winner, reason);
    }

    /**
     * Makes this game a lightsaber match. Call before {@link #startGame()}.
     * @param lightsaberTable the match's settings
     */
    public void setLightsaberTable(LightsaberTable lightsaberTable) {
        _lightsaberTable = lightsaberTable;
    }

    @Override
    public LightsaberTable getLightsaberTable() {
        return _lightsaberTable;
    }

    @Override
    public void endLightsaberTable(String winner, String reason) {
        if (_finished)
            return;
        if (_gameState != null)
            _gameState.sendMessage(reason);
        String loser = getOpponent(winner);
        if (_losers.get(loser) == null)
            _losers.put(loser, "Lost the match");
        gameWon(winner, reason);
    }

    /**
     * Makes this game a Senate debate. Call before {@link #startGame()}.
     * @param senateTable the debate's settings
     */
    public void setSenateTable(SenateTable senateTable) {
        _senateTable = senateTable;
    }

    @Override
    public SenateTable getSenateTable() {
        return _senateTable;
    }

    @Override
    public void endSenateTable(String winner, String reason) {
        if (_finished)
            return;
        if (_gameState != null)
            _gameState.sendMessage(reason);
        String loser = getOpponent(winner);
        if (_losers.get(loser) == null)
            _losers.put(loser, "Lost the debate");
        gameWon(winner, reason);
    }

    /**
     * Makes this game a Senate Battle. Call before {@link #startGame()}.
     * @param table the battle's settings
     */
    public void setSenateBattleTable(SenateBattleTable table) {
        _senateBattleTable = table;
    }

    @Override
    public SenateBattleTable getSenateBattleTable() {
        return _senateBattleTable;
    }

    @Override
    public void endSenateBattleTable(String winner, String reason) {
        if (_finished)
            return;
        if (_gameState != null)
            _gameState.sendMessage(reason);
        String loser = getOpponent(winner);
        if (_losers.get(loser) == null)
            _losers.put(loser, "Lost the Senate Battle");
        gameWon(winner, reason);
    }

    /**
     * Makes this game an asteroid dogfight. Call before {@link #startGame()}.
     * @param table the dogfight's settings
     */
    public void setAsteroidTable(AsteroidTable table) {
        _asteroidTable = table;
    }

    @Override
    public AsteroidTable getAsteroidTable() {
        return _asteroidTable;
    }

    @Override
    public void endAsteroidTable(String winner, String reason) {
        if (_finished)
            return;
        if (_gameState != null)
            _gameState.sendMessage(reason);
        String loser = getOpponent(winner);
        if (_losers.get(loser) == null)
            _losers.put(loser, "Lost the dogfight");
        gameWon(winner, reason);
    }

    /**
     * Makes this game Never Tell Me The Odds. Call before {@link #startGame()}.
     * @param table the game's settings
     */
    public void setOddsTable(OddsTable table) {
        _oddsTable = table;
    }

    @Override
    public OddsTable getOddsTable() {
        return _oddsTable;
    }

    @Override
    public void endOddsTable(String winner, String reason) {
        if (_finished)
            return;
        if (_gameState != null)
            _gameState.sendMessage(reason);
        String loser = getOpponent(winner);
        if (_losers.get(loser) == null)
            _losers.put(loser, "Lost Never Tell Me The Odds");
        gameWon(winner, reason);
    }

    @Override
    public void checkLifeForceDepleted() {
        // Force is only the fuel in a Podrace, a lightsaber match, a Senate debate or a dogfight; nobody is out for want of it
        if (_podraceTable != null || _lightsaberTable != null || _senateTable != null || _senateBattleTable != null || _asteroidTable != null)
            return;
        // Never Tell Me The Odds ends its own game when the last Life Force is lost
        if (_oddsTable != null)
            return;
        // A sabacc table has no Life Force to lose: cards only move between the Reserve Deck, sabacc hand and Used Pile
        if (_sabaccTable != null)
            return;
        GameState gameState = getGameState();
        if (gameState != null) {
            if (gameState.getSeatsInPlay() != null) {
                for (String playerId : gameState.getSeatsInPlay().getPlayersIn()) {
                    if (!_finished && !gameState.hasLifeForce(playerId))
                        playerLost(playerId, GameEndReason.LOSS__FORCE_DEPLETED);
                }
                return;
            }
            // No remaining life force
            if (!gameState.hasLifeForce(_darkPlayerId))
                playerLost(_darkPlayerId, GameEndReason.LOSS__FORCE_DEPLETED);
            else if (!gameState.hasLifeForce(_lightPlayerId))
                playerLost(_lightPlayerId, GameEndReason.LOSS__FORCE_DEPLETED);
        }
    }

    @Override
    public boolean shouldAutoPass(String playerId, Phase phase) {
        final Set<Phase> passablePhases = _autoPassConfiguration.get(playerId);
        return passablePhases != null && passablePhases.contains(phase);
    }


    @Override
    public void setPlayerAutoPassSettings(String playerId, Set<Phase> phases) {
        _autoPassConfiguration.put(playerId, phases);
    }

    @Override
    public void addGameResultListener(GameResultListener listener) {
        _gameResultListeners.add(listener);
    }

    @Override
    public void removeGameResultListener(GameResultListener listener) {
        _gameResultListeners.remove(listener);
    }

    @Override
    public void addGameStateListener(String playerId, GameStateListener gameStateListener) {
        _gameStateListeners.add(gameStateListener);
        _gameState.sendStateToPlayer(playerId, gameStateListener, getGameStats(), false);
    }

    @Override
    public void removeGameStateListener(GameStateListener gameStateListener) {
        _gameStateListeners.remove(gameStateListener);
    }

    @Override
    public Collection<GameStateListener> getAllGameStateListeners() {
        return Collections.unmodifiableSet(_gameStateListeners);
    }

    @Override
    public boolean mayRevert(String playerId) {
        Integer most = getGameState().getMostReverts();
        return most == null || getRevertsMade(playerId) < most;
    }

    private int getRevertsMade(String playerId) {
        return _revertsMade == null ? 0 : _revertsMade.getOrDefault(playerId, 0);
    }

    private void countRevert(String playerId) {
        if (_revertsMade == null)
            _revertsMade = new HashMap<>();
        _revertsMade.put(playerId, getRevertsMade(playerId) + 1);
    }

    @Override
    public void requestRevert(final String playerId, Runnable onAbort) {
        this.requestRevert(playerId, onAbort, onAbort);
    }

    @Override
    public void requestRevert(final String playerId, Runnable onInvalid, Runnable onRejected) {
        if (!mayRevert(playerId)) {
            onInvalid.run();
            return;
        }
        final List<Integer> snapshotIds = new ArrayList<Integer>();
        final List<String> snapshotDescriptions = new ArrayList<String>();
        for (GameSnapshot gameSnapshot : getSnapshots()) {
            snapshotIds.add(gameSnapshot.getId());
            snapshotDescriptions.add(gameSnapshot.getDescription());
        }
        int numSnapshots = snapshotDescriptions.size();
        if (numSnapshots == 0) {
            onInvalid.run();
            return;
        }
        snapshotIds.add(-1);
        snapshotDescriptions.add("Do not revert");

        // Ask player to choose snapshot to revert back to
        getUserFeedback().sendAwaitingDecision(playerId,
                new MultipleChoiceAwaitingDecision("Choose game state to revert prior to", snapshotDescriptions.toArray(new String[0]), snapshotDescriptions.size() - 1) {
                    @Override
                    public void validDecisionMade(int index, String result) {
                        final int snapshotIdChosen = snapshotIds.get(index);
                        if (snapshotIdChosen == -1) {
                            onRejected.run();
                            return;
                        }

                        getGameState().sendMessage(playerId + " attempts to revert game to a previous state");

                        // Confirm with the other player if it is acceptable to revert to the game state
                        List<String> others = getGameState().getPlayersFrom(playerId);
                        others.remove(playerId);
                        StringBuilder snapshotDescMsg = new StringBuilder("</br>");
                        for (int i=0; i<snapshotDescriptions.size() - 1; ++i) {
                            if (i == index) {
                                snapshotDescMsg.append("</br>").append(">>> Revert to here <<<");
                            }
                            if ((index - i) < 3) {
                                snapshotDescMsg.append("</br>").append(snapshotDescriptions.get(i));
                            }
                        }
                        snapshotDescMsg.append("</br>");

                        askToAllowRevert(playerId, others, snapshotDescMsg.toString(), snapshotIdChosen, onRejected);
                    }
                });
    }

    /** Asks one player after the other; the game is reverted when everyone allows it. */
    private void askToAllowRevert(final String playerId, final List<String> players, final String snapshotDescMsg, final int snapshotId, final Runnable onRejected) {
        final String player = players.get(0);
        getUserFeedback().sendAwaitingDecision(player,
                new YesNoDecision("Do you want to allow game to be reverted to the following game state?" + snapshotDescMsg) {
                    @Override
                    protected void yes() {
                        getGameState().sendMessage(player + " allows game to revert to a previous state");
                        if (players.size() == 1) {
                            requestRestoreSnapshot(snapshotId);
                            if (!isRestoreSnapshotPending()) {
                                getGameState().sendMessage("That game state is no longer kept, so the game goes on from here");
                                onRejected.run();
                            }
                            else
                                countRevert(playerId);
                        }
                        else
                            askToAllowRevert(playerId, players.subList(1, players.size()), snapshotDescMsg, snapshotId, onRejected);
                    }
                    @Override
                    protected void no() {
                        getGameState().sendMessage(player + " denies attempt to revert game to a previous state");
                        onRejected.run();
                    }
                });
    }

    /**
     * Gets the game snapshots.
     * @return the game snapshots
     */
    @Override
    public List<GameSnapshot> getSnapshots() {
        return Collections.unmodifiableList(_snapshots);
    }

    /**
     * Requests a game snapshot to be restored as current state of the game.
     * @param snapshotId the snapshot ID
     */
    @Override
    public void requestRestoreSnapshot(int snapshotId) {
        if (_snapshotToRestore == null) {
            for (Iterator<GameSnapshot> iterator = _snapshots.iterator(); iterator.hasNext();) {
                GameSnapshot gameSnapshot = iterator.next();
                if (gameSnapshot.getId() == snapshotId) {
                    _snapshotToRestore = gameSnapshot;
                }
                // After snapshot to restore is found, remove any snapshots after it from list
                if (_snapshotToRestore != null) {
                    // Remove the current snapshot from the iterator and the list.
                    iterator.remove();
                }
            }
        }
    }

    /**
     * Determines if a snapshot is pending to be restored.
     * @return true or false
     */
    @Override
    public boolean isRestoreSnapshotPending() {
        return _snapshotToRestore != null;
    }

    /**
     * Restores the snapshot as the current state of the game.
     */
    private void restoreSnapshot() {
        if (_snapshotToRestore != null) {
            _snapshotToRestore = _snapshotToRestore.putBack(_gameState);
            _gameState = _snapshotToRestore.getGameState();
            _modifiersLogic = _snapshotToRestore.getModifiersLogic();
            _actionsEnvironment = _snapshotToRestore.getActionsEnvironment();
            _turnProcedure = _snapshotToRestore.getTurnProcedure();
            _gameState.sendMessage("Reverted to previous game state" + tellRevertsMade());
            _snapshotToRestore = null;
            // Back at a choice somebody had: they get it again, although they have seen it
            _userFeedback.askAgain();
            for (Map.Entry<String, GameEndReason> gaveUp : _gaveUp.entrySet())
                playerIsOut(gaveUp.getKey(), gaveUp.getValue());

            // Send game state to all listeners
            for (GameStateListener gameStateListener : _gameStateListeners) {
                _gameState.sendStateToPlayer(gameStateListener.getPlayerId(), gameStateListener, getGameStats(), true);
            }
        }
    }

    /** With a limit: ", 1 of 3 reverts by Ann" for everybody who took the game back. */
    private String tellRevertsMade() {
        Integer most = _gameState.getMostReverts();
        if (most == null || _revertsMade == null)
            return "";
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, Integer> made : new TreeMap<>(_revertsMade).entrySet())
            text.append(", ").append(made.getValue()).append(" of ").append(most).append(" reverts by ").append(made.getKey());
        return text.toString();
    }

    /**
     * Gets the next ID to use for a snapshot.
     * @return the ID
     */
    private int getNextSnapshotId() {
        return ++_nextShapshotId;
    }

    /**
     * Creates a snapshot of the current state of the game.
     * @param description the description
     */
    @Override
    public void takeSnapshot(String description) {
        pruneSnapshots();
        // After a fire-twice shot has started, clear leaked separately-or-combined state before snapshot.
        // Do not clear during destinies (weapon firing is open) or before the first shot (targeting).
        SeparatelyOrCombinedFiringState soc = _gameState.getSeparatelyOrCombinedFiringState();
        if (soc != null && soc.getCurrentFiringNumber() > 0 && !_gameState.isDuringWeaponFiring()) {
            _gameState.finishSeparatelyOrCombinedFiring();
        }
        // Skip snapshot while play-card or firing sub-states are open. generateSnapshot throws on those
        // fields; playCardStates must stay skipped so interrupt-initiated battles still work. Skipping a
        // leaked SeparatelyOrCombinedFiringState / CombinedAttackFiringState / WeaponFiringState also prevents weapons-segment Pass
        // from aborting the game.
        if (_gameState.getPlayCardStates().isEmpty()
                && _gameState.getSeparatelyOrCombinedFiringState() == null
                && _gameState.getCombinedAttackFiringState() == null
                && !_gameState.isDuringWeaponFiring())
            _snapshots.add(GameSnapshot.createGameSnapshot(getNextSnapshotId(), description, _gameState, _modifiersLogic, _actionsEnvironment, _turnProcedure));
    }

    /** After a load from a save: there is nothing earlier to revert to. */
    public void forgetSnapshots() {
        _snapshots.clear();
    }

    /**
     * Prunes older snapshots.
     */
    private void pruneSnapshots() {
        if (_gameState.getSeatsInPlay() != null) {
            while (_snapshots.size() >= MOST_SNAPSHOTS_FOR_SEATS)
                _snapshots.remove(0);
            return;
        }
        // Remove old snapshots until reaching snapshots to keep
        for (Iterator<GameSnapshot> iterator = _snapshots.iterator(); iterator.hasNext();) {
            GameSnapshot gameSnapshot = iterator.next();
            String snapshotCurrentPlayer = gameSnapshot.getCurrentPlayerId();
            int snapshotCurrentTurnNumber = gameSnapshot.getCurrentTurnNumber();
            if (snapshotCurrentTurnNumber <= 1 && _gameState.getPlayersLatestTurnNumber(snapshotCurrentPlayer) <= 1) {
                break;
            }
            int pruneOlderThanTurn = _gameState.getPlayersLatestTurnNumber(snapshotCurrentPlayer) - (NUM_PREV_TURN_SNAPSHOTS_TO_KEEPS / 2);
            if (snapshotCurrentTurnNumber >= pruneOlderThanTurn) {
                break;
            }
            // Remove the current snapshot from the iterator and the list.
            iterator.remove();
        }
    }

    @Override
    public String getDeckString(String playerId) {
        return _decks.get(playerId);
    }

    public String getDeckString(Side side) {
        if (_gameState.getSeatsInPlay() != null)
            throw new UnsupportedOperationException("With more than two players a side is not one player: use getDeckString(playerId)");
        if(side.equals(Side.DARK)) {
            return _decks.get(_darkPlayerId);
        } else if(side.equals(Side.LIGHT)) {
            return _decks.get(_lightPlayerId);
        }

        return "";
    }

    @Override
    public void addInGameStatisticsListener(InGameStatisticsListener listener) {
        _inGameStatisticsListeners.add(listener);
    }

    @Override
    public void removeInGameStatisticsListener(InGameStatisticsListener listener) {
        _inGameStatisticsListeners.remove(listener);
    }

    @Override
    public Collection<InGameStatisticsListener> getAllInGameStatisticsListeners() {
        return Collections.unmodifiableSet(_inGameStatisticsListeners);
    }

    @Override
    public void removeAllInGameStatisticsListeners() {
        _inGameStatisticsListeners.clear();
    }

    public Integer getSecondsElapsed(String player) {
        return _playerClocks.get(player);
    }

    /** The players' game clocks (seconds used), shared with the mediator. */
    public Map<String, Integer> getPlayerClocks() {
        return _playerClocks;
    }

    public boolean useBonusAbilities() {
        return _useBonusAbilities;
    }

    private void loadPlaytestingShields(SwccgDeck swccgDeck) {
        List<String> playtestingShields = findPlaytestingDefensiveShields(_library, CardCounts.PLAYTESTING_SETS_CARD_COUNTS, 501, swccgDeck.getSide(_library));
        for(String shield:playtestingShields) {
            if (!swccgDeck.getCardsOutsideDeck().contains(shield)) {
                swccgDeck.addCardOutsideDeck(shield);
            }
        }
    }

    private List<String> findPlaytestingDefensiveShields(SwccgCardBlueprintLibrary library, int[] cardSetCounts, int setIndexOffset, Side side) {
        List<String> defensiveShields = new LinkedList<>();
        for (int i = 0; i < cardSetCounts.length; i++) {
            int setNum = setIndexOffset + i;
            for (int j = 1; j <= cardSetCounts[i]; j++) {
                String blueprintId = setNum + "_" + j;
                try {
                    if (library.getBaseBlueprintId(blueprintId).equals(blueprintId)) {
                        SwccgCardBlueprint cardBlueprint = library.getSwccgoCardBlueprint(blueprintId);
                        if (cardBlueprint != null
                                && !cardBlueprint.excludeFromDeckBuilder()
                                && cardBlueprint.getSide().equals(side)) {
                            CardCategory cardCategory = cardBlueprint.getCardCategory();
                            if (cardCategory == CardCategory.DEFENSIVE_SHIELD) {
                                defensiveShields.add(blueprintId);
                            }
                        }
                    }
                } catch (IllegalArgumentException exp) {
                }
            }
        }

        return defensiveShields;
    }

    public void setTestEnvironment(boolean value) { _testEnv = value; }

    @Override
    public boolean isTestEnvironment() { return _testEnv; }
}
