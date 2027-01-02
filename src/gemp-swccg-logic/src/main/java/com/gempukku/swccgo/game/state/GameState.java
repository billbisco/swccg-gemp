package com.gempukku.swccgo.game.state;

import com.gempukku.swccgo.logic.PlayOrder;
import com.gempukku.swccgo.game.seats.SideTurns;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.seats.OpponentChoice;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.*;
import com.gempukku.swccgo.game.layout.LocationGroup;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.game.layout.LocationsLayout;
import com.gempukku.swccgo.game.state.actions.GameTextActionState;
import com.gempukku.swccgo.game.state.actions.PlayCardState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.seats.OpponentChoice;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.PlayerOrder;
import com.gempukku.swccgo.logic.actions.GameTextAction;
import com.gempukku.swccgo.logic.actions.PlayCardAction;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.effects.*;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.GameStats;
import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// This class contains the state information for a
// game of Gemp-Swccg.
//
public class GameState implements Snapshotable<GameState> {
    private static Logger _log = LogManager.getLogger(GameState.class);
    private static final int LAST_MESSAGE_STORED_COUNT = 25000;
    private SwccgGame _game;
    private Random _shuffleRandom = GameUtils.createShuffleRandom();
    private PlayerOrder _playerOrder;

    private Map<String, List<PhysicalCard>> _reserveDecks = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _hands = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _sabaccHands = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _forcePiles = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _frozenPiles = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _usedPiles = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _lostPiles = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _unresolvedDestinyDraws = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _outOfPlayPiles = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _stacked = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _outsideOfDecks = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _sideOfTableNotInPlay = new HashMap<String, List<PhysicalCard>>();
    private Map<String, List<PhysicalCard>> _voids = new HashMap<String, List<PhysicalCard>>();
    private List<PhysicalCard> _inPlay = new LinkedList<PhysicalCard>();

    private Map<Integer, PhysicalCard> _allCards = new HashMap<Integer, PhysicalCard>();
    private Map<Integer, PhysicalCard> _allCardsByPermanentCardId = new HashMap<Integer, PhysicalCard>();
    private LocationsLayout _locationsLayout;

    private boolean _usedPilesTurnedOver;
    private boolean _tableChangedSinceStatsSent;
    private Map<Integer, Set<PhysicalCard>> _pileReveals = new HashMap<>();
    private int _nextPileRevealId;
    private boolean _skipListenerUpdateAllowed;
    private boolean _insertFound;

    /** What happens in a story campaign's game; null in any other. */
    private com.gempukku.swccgo.logic.story.StoryState _story;
    private PhysicalCard _podraceInitiatedByCard;
    private boolean _podraceFinishing;
    /** Whether the loser of the Podrace that is finishing is known; until then getPodraceLoser is the one of the race before. */
    private boolean _podraceLoserKnown;
    private String _podraceWinner;
    private String _podraceLoser;
    /** With more than two players: everybody who won or lost a Podrace so far. */
    private Set<String> _podraceWinners = new HashSet<String>();
    private Set<String> _podraceLosers = new HashSet<String>();
    private float _podraceWinnerRaceTotal;
    private float _podraceLoserRaceTotal;

    private String _darkSidePlayer;
    private String _lightSidePlayer;
    private String _currentPlayerId;
    private Map<String, PlayerState> _playerStates = new HashMap<String, PlayerState>();
    // Only in a game with more than two seats, otherwise null
    private SeatsInPlay _seatsInPlay;
    private Phase _currentPhase = Phase.PLAY_STARTING_CARDS;

    private Map<String, AwaitingDecision> _playerDecisions = new HashMap<String, AwaitingDecision>();

    // States of multi-step actions that can occur within a turn
    private AttackState _attackState;
    private BattleState _battleState;
    private DuelState _duelState;
    private LightsaberCombatState _lightsaberCombatState;
    private MoveAsReactState _moveAsReactState;
    // Set only while the movement options for a 'react' toward a battle or Force drain are being checked.
    private transient boolean _checkingMoveAsReactTowardBattle;
    private DeployAsReactState _deployAsReactState;
    private EpicEventState _epicEventState;
    private ForceDrainState _forceDrainState;
    private AsteroidDestinyDrawState _asteroidDestinyDrawState;
    private MovementDestinyDrawState _movementDestinyDrawState;
    private SabaccState _sabaccState;
    private SearchPartyState _searchPartyState;
    private WeaponFiringState _weaponFiringState;
    private SeparatelyOrCombinedFiringState _separatelyOrCombinedFiringState;
    private CombinedAttackFiringState _combinedAttackFiringState;
    private UsingTractorBeamState _usingTractorBeamState;
    private Stack<ForceLossState> _forceLossState = new Stack<ForceLossState>();
    private Stack<ForceRetrievalState> _forceRetrievalState = new Stack<ForceRetrievalState>();
    private Stack<PlayCardState> _playCardState = new Stack<PlayCardState>();
    private Stack<GameTextActionState> _gameTextActionState = new Stack<GameTextActionState>();
    private Stack<DrawDestinyState> _drawDestinyState = new Stack<DrawDestinyState>();
    private String _lastDestinyDrawPlayer;
    private com.gempukku.swccgo.logic.timing.Action _lastDestinyDrawRootAction;
    private Stack<EachDrawnDestinyState> _eachDrawnDestinyState = new Stack<EachDrawnDestinyState>();
    private Stack<BlowAwayState> _blowAwayState = new Stack<BlowAwayState>();
    private Set<String> _apprenticeTitles = new HashSet<String>();
    private Set<Persona> _apprenticePersonas = new HashSet<Persona>();

    private LinkedList<String> _lastMessages = new LinkedList<String>();



    private final Set<String> _playersWhoPlayedStartingEpicEvent = new HashSet<>();

    private String _renegadePlanet;
    private String _subjugatedPlanet;

    private int _nextCardId;
    // Recursion-safe query flag: extra regular moves may use location-text as if during Move phase.
    // Not snapshotted — a mid-query snapshot must not persist this bypass.
    private int _includeLocationTextAsRegularMove;

    /**
     * Needed to generate snapshot.
     */
    private int _startingCredits;
    // Not saved with the game: a game that goes on after a restart asks again (#2003)
    private transient Map<String, SeatLook> _looks;

    /** What the players wear, by player, before the game starts; whoever wears nothing is not in it. */
    public void setLooks(Map<String, SeatLook> looks) { _looks = looks; }
    /** What this player wears, or null. */
    public SeatLook getLook(String playerId) { return _looks == null ? null : _looks.get(playerId); }

    public int getStartingCredits() { return _startingCredits; }

    /** Game setup only: a bounded budget shared by both players, never a spendable in-game resource. */
    public void setStartingCredits(int credits) {
        if (credits < 0 || credits > com.gempukku.swccgo.game.StartingCredits.MAX_BUDGET || (credits != 0 && !_game.getFormat().supportsStartingCredits()))
            throw new IllegalArgumentException("Starting credits must be between 0 and 60 in a credit-enabled format");
        _startingCredits = credits;
    }

    // ticket 142 (game option "Starting: Objective optional"): at game start a deck's Objectives are a choice
    // alongside its starting locations instead of having to be played. Set at game setup only.
    private boolean _objectiveOptional;

    public boolean isObjectiveOptional() { return _objectiveOptional; }

    public void setObjectiveOptional(boolean objectiveOptional) { _objectiveOptional = objectiveOptional; }

    // ticket 145 (game option "Shields: no play limit"): Starting Effects play Defensive Shields with no
    // times-per-game limit and hold any number of them. Set at game setup only.
    private boolean _shieldsNoPlayLimit;

    public boolean isShieldsNoPlayLimit() { return _shieldsNoPlayLimit; }

    public void setShieldsNoPlayLimit(boolean shieldsNoPlayLimit) { _shieldsNoPlayLimit = shieldsNoPlayLimit; }

    // A missing flag in an older game state retains the operative rule.
    private boolean _noOperativeRule;

    public boolean isOperativeRuleEnabled() { return !_noOperativeRule; }

    /** Fixed from the game's saved setup before play starts. */
    public void setOperativeRuleEnabled(boolean enabled) { _noOperativeRule = !enabled; }

    // Game option "Rules: original persona rule"; off in an older saved game.
    private boolean _originalPersonaRule;

    /**
     * Decipher's rule: no more than one version of a unique persona on table, "even if they are on different sides of
     * the Force" (Glossary Supplement, 2002), instead of one for each player. Off while starting cards are played.
     */
    public boolean isOnePersonaForAll() {
        return _originalPersonaRule && getCurrentPhase() != Phase.PLAY_STARTING_CARDS;
    }

    /** Fixed from the game's saved setup before play starts. */
    public void setOriginalPersonaRule(boolean original) { _originalPersonaRule = original; }

    // Game option "Reverts: limit"; null is no limit, as in an older saved game.
    private Integer _mostReverts;

    /** @return how many times each player may take the game back, or null without a limit */
    public Integer getMostReverts() { return _mostReverts; }

    /** Fixed from the game's saved setup before play starts. */
    public void setMostReverts(Integer mostReverts) { _mostReverts = mostReverts; }

    // ticket 142 R2a (game option "Starting: locations/Objectives"): how many starting locations and
    // Objectives each player may choose at game start. 1 is the rules. Set at game setup only.
    private int _startingCardsCount = 1;

    public int getStartingCardsCount() { return _startingCardsCount; }

    public void setStartingCardsCount(int count) { _startingCardsCount = Math.max(1, count); }

    // #142 R2b/R2c (game options "Starting: Interrupts" / "Starting: Effects"): how many of each a player may play at
    // game start. 1 is the rules. Set at game setup only.
    private int _startingInterruptsCount = 1;
    private int _startingEffectsCount = 1;

    public int getStartingInterruptsCount() { return _startingInterruptsCount; }

    public void setStartingInterruptsCount(int count) { _startingInterruptsCount = Math.max(1, count); }

    public int getStartingEffectsCount() { return _startingEffectsCount; }

    public void setStartingEffectsCount(int count) { _startingEffectsCount = Math.max(1, count); }

    // ticket 143 (game option "Starting: Decipher location rules"): when both players choose the same unique
    // starting location, both set it aside and choose again, with no conversion offered (Decipher Glossary
    // Supplement 2002, p.19). Set at game setup only.
    private boolean _decipherLocationRules;

    public boolean isDecipherLocationRules() { return _decipherLocationRules; }

    public void setDecipherLocationRules(boolean decipherLocationRules) { _decipherLocationRules = decipherLocationRules; }

    // ticket 142 R3 (game option "Objectives: deploy from hand"): an Objective in hand may be deployed for free
    // during its owner's deploy phase when its required cards are in hand or on the table; its setup then takes them
    // from hand instead of Reserve Deck. Set at game setup only.
    private boolean _objectivesFromHand;

    public boolean isObjectivesFromHand() { return _objectivesFromHand; }

    // ticket 176: both decks are the same side of the Force; a coin toss decided the seats
    private boolean _sameSideGame;

    public boolean isSameSideGame() { return _sameSideGame; }

    public void setSameSideGame(boolean sameSideGame) { _sameSideGame = sameSideGame; }

    /**
     * In a same-side game one player sits in the seat of the other side of the Force. A location faces the player who
     * deployed it, so that player's locations have their printed Dark and Light halves swapped between the seats, and
     * their cards' "Dark Side" and "Light Side" Force icons mean the other seat's icons.
     * @param card the card
     * @return true if the card's owner is seated on the other side of the Force from the card, only in a same-side game
     */
    public boolean isOwnerInOppositeSeat(PhysicalCard card) {
        return _sameSideGame && card != null && card.getOwner() != null
                && card.getBlueprint().getSide() != null && card.getBlueprint().getSide() != getSide(card.getOwner());
    }

    /**
     * Gets which printed half of the location (Dark or Light) faces the seat, ignoring rotation by game text: the seat's
     * own side, except on a location whose owner is in the opposite seat (same-side game).
     * @param location the location
     * @param seat the seat
     * @return the printed side of the location that faces the seat
     */
    public Side getPrintedSideFacing(PhysicalCard location, Side seat) {
        if (!isOwnerInOppositeSeat(location))
            return seat;
        return seat == Side.DARK ? Side.LIGHT : Side.DARK;
    }

    /**
     * Gets the Force icon, by seat, that the source card means when it names a Dark Side or Light Side Force icon: the
     * card's own side means its player's icons, the other side means the opponent's icons.
     * @param source the card naming the icon, or null
     * @param icon the icon
     * @return the seat's Force icon; any other icon is returned unchanged
     */
    public Icon getForceIconNamedBy(PhysicalCard source, Icon icon) {
        if ((icon == Icon.DARK_FORCE || icon == Icon.LIGHT_FORCE) && isOwnerInOppositeSeat(source))
            return icon == Icon.DARK_FORCE ? Icon.LIGHT_FORCE : Icon.DARK_FORCE;
        return icon;
    }

    // ticket 176 (Bill 2026-11-07): in a same-side game whose first-turn claims tie, the winner of the coin
    // toss that decides who goes first; null until that toss is made (it is made at most once per game)
    private String _firstTurnCoinTossWinner;

    public String getFirstTurnCoinTossWinner() { return _firstTurnCoinTossWinner; }

    public void setFirstTurnCoinTossWinner(String playerId) { _firstTurnCoinTossWinner = playerId; }

    public void setObjectivesFromHand(boolean objectivesFromHand) { _objectivesFromHand = objectivesFromHand; }

    public GameState() {
    }

    @Override
    public void generateSnapshot(GameState selfSnapshot, SnapshotData snapshotData) {
        GameState snapshot = selfSnapshot;
        snapshot._startingCredits = _startingCredits;
        snapshot._looks = _looks;
        snapshot._objectiveOptional = _objectiveOptional;
        snapshot._shieldsNoPlayLimit = _shieldsNoPlayLimit;
        snapshot._noOperativeRule = _noOperativeRule;
        snapshot._mostReverts = _mostReverts;
        snapshot._originalPersonaRule = _originalPersonaRule;
        snapshot._startingCardsCount = _startingCardsCount;
        snapshot._startingInterruptsCount = _startingInterruptsCount;
        snapshot._startingEffectsCount = _startingEffectsCount;
        snapshot._decipherLocationRules = _decipherLocationRules;
        snapshot._objectivesFromHand = _objectivesFromHand;
        snapshot._sameSideGame = _sameSideGame;
        snapshot._firstTurnCoinTossWinner = _firstTurnCoinTossWinner;

        // Set each field
        snapshot._game = _game;
        // Revert keeps drawing from the same RNG, so a logged game replays the same way after a revert.
        snapshot._shuffleRandom = _shuffleRandom;
        snapshot._playerOrder = _playerOrder;
        for (String playerId : _reserveDecks.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._reserveDecks.put(playerId, snapshotList);
            for (PhysicalCard card : _reserveDecks.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _hands.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._hands.put(playerId, snapshotList);
            for (PhysicalCard card : _hands.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _sabaccHands.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._sabaccHands.put(playerId, snapshotList);
            for (PhysicalCard card : _sabaccHands.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _unresolvedDestinyDraws.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._unresolvedDestinyDraws.put(playerId, snapshotList);
            for (PhysicalCard card : _unresolvedDestinyDraws.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _voids.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._voids.put(playerId, snapshotList);
            for (PhysicalCard card : _voids.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _forcePiles.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._forcePiles.put(playerId, snapshotList);
            for (PhysicalCard card : _forcePiles.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _frozenPiles.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._frozenPiles.put(playerId, snapshotList);
            for (PhysicalCard card : _frozenPiles.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _usedPiles.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._usedPiles.put(playerId, snapshotList);
            for (PhysicalCard card : _usedPiles.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _lostPiles.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._lostPiles.put(playerId, snapshotList);
            for (PhysicalCard card : _lostPiles.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _outOfPlayPiles.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._outOfPlayPiles.put(playerId, snapshotList);
            for (PhysicalCard card : _outOfPlayPiles.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _stacked.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._stacked.put(playerId, snapshotList);
            for (PhysicalCard card : _stacked.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _outsideOfDecks.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._outsideOfDecks.put(playerId, snapshotList);
            for (PhysicalCard card : _outsideOfDecks.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (String playerId : _sideOfTableNotInPlay.keySet()) {
            List<PhysicalCard> snapshotList = new LinkedList<PhysicalCard>();
            snapshot._sideOfTableNotInPlay.put(playerId, snapshotList);
            for (PhysicalCard card : _sideOfTableNotInPlay.get(playerId)) {
                snapshotList.add(snapshotData.getDataForSnapshot(card));
            }
        }
        for (PhysicalCard card : _inPlay) {
            snapshot._inPlay.add(snapshotData.getDataForSnapshot(card));
        }
        for (Integer cardId : _allCards.keySet()) {
            PhysicalCard card = _allCards.get(cardId);
            snapshot._allCards.put(cardId, snapshotData.getDataForSnapshot(card));
        }
        for (Integer cardId : _allCardsByPermanentCardId.keySet()) {
            PhysicalCard card = _allCardsByPermanentCardId.get(cardId);
            snapshot._allCardsByPermanentCardId.put(cardId, snapshotData.getDataForSnapshot(card));
        }
        snapshot._locationsLayout = snapshotData.getDataForSnapshot(_locationsLayout);
        snapshot._usedPilesTurnedOver = _usedPilesTurnedOver;
        snapshot._story = snapshotData.getDataForSnapshot(_story);
        snapshot._tableChangedSinceStatsSent = _tableChangedSinceStatsSent;
        snapshot._nextPileRevealId = _nextPileRevealId;
        for (Map.Entry<Integer, Set<PhysicalCard>> reveal : _pileReveals.entrySet()) {
            Set<PhysicalCard> cards = new HashSet<>();
            for (PhysicalCard card : reveal.getValue()) cards.add(snapshotData.getDataForSnapshot(card));
            snapshot._pileReveals.put(reveal.getKey(), cards);
        }
        snapshot._skipListenerUpdateAllowed = _skipListenerUpdateAllowed;
        snapshot._insertFound = _insertFound;
        snapshot._podraceInitiatedByCard = snapshotData.getDataForSnapshot(_podraceInitiatedByCard);
        snapshot._podraceFinishing = _podraceFinishing;
        snapshot._podraceLoserKnown = _podraceLoserKnown;
        snapshot._podraceWinner = _podraceWinner;
        snapshot._podraceLoser = _podraceLoser;
        snapshot._podraceWinners.addAll(_podraceWinners);
        snapshot._podraceLosers.addAll(_podraceLosers);
        snapshot._podraceWinnerRaceTotal = _podraceWinnerRaceTotal;
        snapshot._podraceLoserRaceTotal = _podraceLoserRaceTotal;
        snapshot._darkSidePlayer = _darkSidePlayer;
        snapshot._lightSidePlayer = _lightSidePlayer;
        snapshot._currentPlayerId = _currentPlayerId;
        for (Map.Entry<String, PlayerState> state : _playerStates.entrySet())
            snapshot._playerStates.put(state.getKey(), snapshotData.getDataForSnapshot(state.getValue()));
        snapshot._seatsInPlay = snapshotData.getDataForSnapshot(_seatsInPlay);
        snapshot._currentPhase = _currentPhase;
        snapshot._playerDecisions.putAll(_playerDecisions);
        snapshot._attackState = snapshotData.getDataForSnapshot(_attackState);
        snapshot._battleState = snapshotData.getDataForSnapshot(_battleState);
        if (_duelState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with DuelState");
        }
        if (_lightsaberCombatState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with LightsaberCombatState");
        }
        if (_moveAsReactState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with MoveAsReactState");
        }
        if (_deployAsReactState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with DeployAsReactState");
        }
        if (_epicEventState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with EpicEventState");
        }
        if (_forceDrainState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with ForceDrainState");
        }
        if (_asteroidDestinyDrawState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with AsteroidDestinyDrawState");
        }
        if (_movementDestinyDrawState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with MovementDestinyDrawState");
        }
        if (_sabaccState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with SabaccState");
        }
        if (_searchPartyState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with SearchPartyState");
        }
        if (_weaponFiringState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with WeaponFiringState");
        }
        if (_separatelyOrCombinedFiringState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with SeparatelyOrCombinedFiringState");
        }
        if (_combinedAttackFiringState != null) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with CombinedAttackFiringState");
        }
        if (!_forceLossState.isEmpty()) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with ForceLossState");
        }
        if (!_forceRetrievalState.isEmpty()) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with ForceRetrievalState");
        }
        if (!_playCardState.isEmpty()) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with PlayCardState: " + GameUtils.getFullName(_playCardState.peek().getPlayCardAction().getPlayedCard()));
        }
        for (GameTextActionState gameTextActionStateInStack : _gameTextActionState) {
            snapshot._gameTextActionState.add(snapshotData.getDataForSnapshot(gameTextActionStateInStack));
        }
        if (!_drawDestinyState.isEmpty()) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with DrawDestinyState");
        }
        if (!_eachDrawnDestinyState.isEmpty()) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with EachDrawnDestinyState");
        }
        if (!_blowAwayState.isEmpty()) {
            throw new UnsupportedOperationException("Cannot generate snapshot of " + getClass().getSimpleName() + " with BlowAwayState");
        }
        snapshot._apprenticeTitles.addAll(_apprenticeTitles);
        snapshot._apprenticePersonas.addAll(_apprenticePersonas);
        snapshot._lastMessages.addAll(_lastMessages);
        snapshot._playersWhoPlayedStartingEpicEvent.addAll(_playersWhoPlayedStartingEpicEvent);
        snapshot._renegadePlanet = _renegadePlanet;
        snapshot._subjugatedPlanet = _subjugatedPlanet;
        snapshot._nextCardId = _nextCardId;
    }

    public GameState(SwccgGame game) {
        _game = game;
    }

    /** The story this game belongs to, or null. */
    public com.gempukku.swccgo.logic.story.StoryState getStory() {
        return _story;
    }

    /** Makes this a story campaign's game. Call before the game starts. */
    public void setStory(com.gempukku.swccgo.logic.story.StoryScenario scenario) {
        _story = new com.gempukku.swccgo.logic.story.StoryState(scenario);
    }

    /**
     * Gets the game's RNG, used for deck shuffles and random card picks.
     * @return the RNG
     */
    public Random getRandom() {
        return _shuffleRandom;
    }

    /**
     * Seeds the game's RNG. Call before the game starts so the opening shuffles use the seed.
     * @param seed the seed
     */
    public void setRandomSeed(long seed) {
        _shuffleRandom = new Random(seed);
    }

    public void init(PlayerOrder playerOrder, String darkSidePlayer, String lightSidePlayer, Map<String, List<String>> cards, Map<String, List<String>> outsideOfDeckCards, SwccgCardBlueprintLibrary library) {
        _playerOrder = playerOrder;
        _currentPlayerId = darkSidePlayer;
        _darkSidePlayer = darkSidePlayer;
        _lightSidePlayer = lightSidePlayer;

        for (GameStateListener listener : getAllGameStateListeners()) {
            tellSeats(listener);
        }

        for (Map.Entry<String, List<String>> stringListEntry : cards.entrySet()) {
            String playerId = stringListEntry.getKey();
            List<String> decks = stringListEntry.getValue();

            _reserveDecks.put(playerId, new LinkedList<PhysicalCard>());
            _hands.put(playerId, new LinkedList<PhysicalCard>());
            _sabaccHands.put(playerId, new LinkedList<PhysicalCard>());
            _unresolvedDestinyDraws.put(playerId, new LinkedList<PhysicalCard>());
            _voids.put(playerId, new LinkedList<PhysicalCard>());
            _forcePiles.put(playerId, new LinkedList<PhysicalCard>());
            _frozenPiles.put(playerId, new LinkedList<PhysicalCard>());
            _usedPiles.put(playerId, new LinkedList<PhysicalCard>());
            _lostPiles.put(playerId, new LinkedList<PhysicalCard>());
            _outOfPlayPiles.put(playerId, new LinkedList<PhysicalCard>());
            _stacked.put(playerId, new LinkedList<PhysicalCard>());
            _outsideOfDecks.put(playerId, new LinkedList<PhysicalCard>());
            _sideOfTableNotInPlay.put(playerId, new LinkedList<PhysicalCard>());

            addPlayerCards(playerId, decks, outsideOfDeckCards.get(playerId), library);
        }
    }

    public void setLocationsLayout(LocationsLayout locationsLayout) {
        _locationsLayout = locationsLayout;
    }

    public LocationsLayout getLocationsLayout() {
        return _locationsLayout;
    }

    /**
     * Reorders sites that already sit in the same LocationGroup so the given
     * top locations appear left-to-right in newTopOrder. Converted stacks stay
     * together. Cards at those sites are not moved. An empty order does nothing.
     * @param newTopOrder requested left-to-right order of top location cards
     * @return true if applied or already matched; false if invalid
     */
    public boolean reorderTopLocationsInGroup(List<? extends PhysicalCard> newTopOrder) {
        return reorderTopLocationsInGroup((Filter) null, newTopOrder);
    }

    /**
     * Reorders sites matching filter that already sit in the same LocationGroup.
     * @param filter location filter for the cards being rearranged, or null
     * @param newTopOrder requested left-to-right order of top location cards
     * @return true if applied or already matched; false if invalid
     */
    public boolean reorderTopLocationsInGroup(Filter filter, List<? extends PhysicalCard> newTopOrder) {
        if (newTopOrder == null || newTopOrder.isEmpty()) {
            return true;
        }
        boolean result = _locationsLayout.reorderTopLocationsInGroup(_game, filter, newTopOrder);
        if (result) {
            // Looked up after the reorder: a filtered rearrange can merge several groups into one.
            notifyLocationsReordered(_locationsLayout.findGroupContaining(newTopOrder.get(0)));
        }
        return result;
    }

    /**
     * Reorders sites in the LocationGroup for systemName whose top cards match siteFilter.
     * @param systemName the system title
     * @param siteFilter filter for the row to rearrange
     * @param newTopOrder requested left-to-right order of matching top locations
     * @return true if applied or already matched; false if invalid
     */
    public boolean reorderTopLocationsInGroup(String systemName, Filter siteFilter, List<? extends PhysicalCard> newTopOrder) {
        if (newTopOrder == null || newTopOrder.isEmpty()) {
            return true;
        }
        LocationGroup group = _locationsLayout.findGroupForSystemMatching(_game, systemName, siteFilter);
        boolean result = _locationsLayout.reorderTopLocationsInGroup(_game, group, newTopOrder);
        if (result) {
            notifyLocationsReordered(group);
        }
        return result;
    }

    /**
     * Reorders every stack in the matching LocationGroup by a permutation of current indexes.
     * An empty permutation does nothing. The same order is allowed.
     * @param systemName the system title
     * @param siteFilter filter for the row to rearrange
     * @param permutation new left-to-right stack indexes
     * @return true if applied or already matched; false if invalid
     */
    public boolean reorderTopLocationsInGroupByPermutation(String systemName, Filter siteFilter, List<Integer> permutation) {
        if (permutation == null || permutation.isEmpty()) {
            return true;
        }
        LocationGroup group = _locationsLayout.findGroupForSystemMatching(_game, systemName, siteFilter);
        boolean result = _locationsLayout.reorderStacksInGroup(group, permutation);
        if (result) {
            notifyLocationsReordered(group);
        }
        return result;
    }

    private void notifyLocationsReordered(LocationGroup group) {
        _locationsLayout.refreshLocationIndexes();
        keepBetweenSiteCardsBetweenSites(group);
        _tableChangedSinceStatsSent = true;
        if (group == null) {
            return;
        }
        for (List<PhysicalCard> stack : group.getCardsInGroup()) {
            for (PhysicalCard card : stack) {
                for (GameStateListener listener : getAllGameStateListeners()) {
                    listener.cardMoved(card, this);
                    // Each card at the site is drawn by its own location index, so it has to be told as well
                    for (PhysicalCard cardAtSite : getCardsAtLocation(card)) {
                        listener.cardMoved(cardAtSite, this);
                    }
                }
            }
        }
        for (PhysicalCard gate : group.getAllBetweenSiteCards()) {
            for (GameStateListener listener : getAllGameStateListeners()) {
                listener.cardMoved(gate, this);
            }
        }
    }

    /**
     * Cards that sit between two sites in this group (attached to one site and
     * targeting the other) stay between those same two sites after a reorder.
     * They are reattached to whichever of the pair is currently left-er so they
     * are not left hanging at an end of the row. No leave/move/deploy events.
     */
    private void keepBetweenSiteCardsBetweenSites(LocationGroup group) {
        if (group == null) {
            return;
        }
        Set<Integer> groupIds = new HashSet<Integer>();
        for (List<PhysicalCard> stack : group.getCardsInGroup()) {
            for (PhysicalCard loc : stack) {
                groupIds.add(loc.getCardId());
            }
        }

        List<PhysicalCard> betweenCards = new ArrayList<PhysicalCard>();
        for (List<PhysicalCard> stack : group.getCardsInGroup()) {
            for (PhysicalCard loc : stack) {
                for (PhysicalCard attached : getAttachedCards(loc, false)) {
                    if (otherGroupLocationTarget(attached, groupIds) != null) {
                        betweenCards.add(attached);
                    }
                }
            }
        }

        for (PhysicalCard card : betweenCards) {
            PhysicalCard formerAttached = card.getAttachedTo();
            PhysicalCard other = otherGroupLocationTarget(card, groupIds);
            if (formerAttached == null || other == null) {
                continue;
            }
            PhysicalCard left = leftSite(formerAttached, other);
            PhysicalCard right = (left.getCardId() == formerAttached.getCardId()) ? other : formerAttached;
            if (left.getCardId() == formerAttached.getCardId()) {
                continue;
            }
            card.attachTo(left, card.isPilotOf(), card.isPassengerOf(), card.isInCargoHoldAsVehicle(),
                    card.isInCargoHoldAsStarfighterOrTIE(), card.isInCargoHoldAsCapitalStarship());
            Map<TargetId, PhysicalCard> targets = card.getTargetedCards(this);
            if (targets == null) {
                continue;
            }
            for (Map.Entry<TargetId, PhysicalCard> entry : targets.entrySet()) {
                if (entry.getKey() == TargetId.DEPLOY_TARGET) {
                    continue;
                }
                PhysicalCard target = entry.getValue();
                if (target != null && target.getCardId() == left.getCardId()) {
                    card.setTargetedCard(entry.getKey(), card.getTargetGroupId(entry.getKey()), right, Filters.sameCardId(right));
                }
            }
        }
    }

    private PhysicalCard otherGroupLocationTarget(PhysicalCard card, Set<Integer> groupIds) {
        PhysicalCard attachedTo = card.getAttachedTo();
        if (attachedTo == null) {
            return null;
        }
        Map<TargetId, PhysicalCard> targets = card.getTargetedCards(this);
        if (targets == null) {
            return null;
        }
        for (Map.Entry<TargetId, PhysicalCard> entry : targets.entrySet()) {
            if (entry.getKey() == TargetId.DEPLOY_TARGET) {
                continue;
            }
            PhysicalCard target = entry.getValue();
            if (target != null && groupIds.contains(target.getCardId()) && target.getCardId() != attachedTo.getCardId()) {
                return target;
            }
        }
        return null;
    }

    private PhysicalCard leftSite(PhysicalCard a, PhysicalCard b) {
        if (a.getLocationZoneIndex() <= b.getLocationZoneIndex()) {
            return a;
        }
        return b;
    }
    private void addPlayerCards(String playerId, List<String> cards, List<String> outsideOfDeckCards, SwccgCardBlueprintLibrary library) {
        for (String blueprintId : outsideOfDeckCards) {
            PhysicalCard physicalCard = createPhysicalCard(playerId, library, blueprintId);
            physicalCard.setZone(Zone.OUTSIDE_OF_DECK);
            physicalCard.setZoneOwner(playerId);
            _outsideOfDecks.get(playerId).add(physicalCard);
            _game.getModifiersEnvironment().addCardSpecificAlwaysOnModifiers(_game, physicalCard);
        }
        for (String blueprintId : cards) {
            PhysicalCard physicalCard = createPhysicalCard(playerId, library, blueprintId);
            physicalCard.setZone(Zone.RESERVE_DECK);
            physicalCard.setZoneOwner(playerId);
            _reserveDecks.get(playerId).add(physicalCard);
            _game.getModifiersEnvironment().addCardSpecificAlwaysOnModifiers(_game, physicalCard);
        }

        // Shuffle the Reserve Deck and then make sure that top card is not a double-sided card
        List<PhysicalCard> reserveDeck = _reserveDecks.get(playerId);
        Collections.shuffle(reserveDeck, _shuffleRandom);
        PhysicalCard topCard = reserveDeck.get(0);
        for (int i=0; i < reserveDeck.size(); ++i) {
            if (!topCard.getBlueprint().isFrontOfDoubleSidedCard()) {
                break;
            }
            reserveDeck.remove(0);
            reserveDeck.add(topCard);
            topCard = reserveDeck.get(0);
        }
        topCard.setZone(Zone.TOP_OF_RESERVE_DECK);
        _tableChangedSinceStatsSent = true;

        // Tell game listener to create top card
        for (GameStateListener listener : getAllGameStateListeners()) {
            listener.cardCreated(topCard, this, false);
        }
    }

    /**
     * Create the physical card used in the game. If the card is two-sided, then it will also have a blueprint for the back side.
     * @param playerId the player
     * @param library the blueprint library
     * @param blueprintId the blueprint ID
     * @return the physical card
     */
    public PhysicalCard createPhysicalCard(String playerId, SwccgCardBlueprintLibrary library, String blueprintId) {
        SwccgCardBlueprint cardFront = library.getSwccgoCardBlueprint(blueprintId);
        String backBlueprintId = getSide(playerId) == Side.DARK ? "-1_2" : "-1_1";
        SwccgCardBlueprint cardBack = null;
        if (cardFront.isFrontOfDoubleSidedCard()) {
            backBlueprintId = library.stripBlueprintModifiers(blueprintId) + "_BACK" + BlueprintModifiers.of(blueprintId);
            cardBack = library.getSwccgoCardBlueprint(backBlueprintId);
        }

        int cardId = nextCardId();
        PhysicalCard result = new PhysicalCardImpl(cardId, blueprintId, backBlueprintId, playerId, cardFront, cardBack);
        // Set the physical card in the permanent weapons and permanents aboard
        result.getBlueprint().getPermanentWeapon(result);
        result.getBlueprint().getPermanentsAboard(result);

        _allCards.put(cardId, result);
        _allCardsByPermanentCardId.put(cardId, result);

        return result;
    }

    private int nextCardId() {
        return ++_nextCardId;
    }

    public SwccgGame getGame() {
        return _game;
    }

    public PlayerOrder getPlayerOrder() {
        return _playerOrder;
    }

    public void setFirstPlayer(String playerId) {
        if (_seatsInPlay != null) {
            _currentPlayerId = _seatsInPlay.getPlayerOrder().getPlayerBefore(playerId);
            return;
        }
        _currentPlayerId = getOpponent(playerId);
        _playerOrder = new PlayerOrder(new ArrayList<String>(Arrays.asList(playerId, _currentPlayerId)));
    }

    /**
     * Makes this a game with more than two seats. Call before the game starts.
     * @param plan who sits where
     */
    public void setSeatPlan(SeatPlan plan) {
        _seatsInPlay = new SeatsInPlay(plan);
    }

    /** The seats of a game with more than two players, or null in a game for two players. */
    public SeatsInPlay getSeatsInPlay() {
        return _seatsInPlay;
    }

    /**
     * With more than two players an opponent can convert Tatooine: Bluffs with their own. Then the 'bluff cards' of those who
     * may not bluff there any more go to their Used Piles: nobody could reveal them, and they would do nothing.
     */
    private void returnOpponentsBluffCards(PhysicalCard location, List<PhysicalCard> stackedCards) {
        if (_seatsInPlay == null)
            return;
        List<PhysicalCard> returned = new ArrayList<PhysicalCard>();
        for (PhysicalCard card : stackedCards)
            if (card.isBluffCard() && areOpponents(location.getOwner(), card.getOwner()))
                returned.add(card);
        if (returned.isEmpty())
            return;
        removeCardsFromZone(returned);
        for (PhysicalCard card : returned)
            addCardToTopOfZone(card, Zone.USED_PILE, card.getOwner());
        sendMessage("The 'bluff cards' of " + returned.get(0).getOwner() + "'s side go to Used Pile");
    }

    /** A player who is out leaves: all their cards that are not on table go to their Lost Pile. Locations stay on table. */
    public void playerLeavesTable(String playerId) {
        List<PhysicalCard> cards = new ArrayList<PhysicalCard>();
        for (PhysicalCard card : _inPlay) {
            if (playerId.equals(card.getOwner()) && card.getBlueprint().getCardCategory() != CardCategory.LOCATION)
                cards.add(card);
        }
        for (Map<String, List<PhysicalCard>> pile : Arrays.asList(_stacked, _hands, _reserveDecks, _forcePiles, _frozenPiles, _usedPiles, _unresolvedDestinyDraws, _sabaccHands))
            cards.addAll(pile.get(playerId));
        // Locations stay on table, with what others stacked on them (race destinies on the player's Podrace Arena)
        cards.removeIf(card -> card.getStackedOn() != null && !playerId.equals(card.getOwner()) && card.getStackedOn().getBlueprint().getCardCategory() == CardCategory.LOCATION);
        // Race destinies of the player are stacked on somebody's Podrace Arena, 'bluff cards' on a teammate's Bluffs
        for (List<PhysicalCard> stacked : _stacked.values())
            for (PhysicalCard card : stacked)
                if ((card.getRaceDestinyForPlayer() != null || card.isBluffCard()) && playerId.equals(card.getOwner()) && !cards.contains(card))
                    cards.add(card);
        // "Insert" cards (3,720 To 1) wait in somebody else's Reserve Deck
        for (Map.Entry<String, List<PhysicalCard>> reserveDeck : _reserveDecks.entrySet())
            for (PhysicalCard card : reserveDeck.getValue())
                if (!playerId.equals(reserveDeck.getKey()) && playerId.equals(card.getOwner()))
                    cards.add(card);
        if (!cards.isEmpty()) {
            removeCardsFromZone(cards);
            // Cards of others that were stacked here go to their owners' Lost Piles
            for (PhysicalCard card : cards)
                addCardToTopOfZone(card, Zone.LOST_PILE, card.getOwner());
        }
        endPodraceOf(playerId);
        _seatsInPlay.left(playerId);
        _playerOrder = _seatsInPlay.getPlayerOrder();
        // Lasting effects against the player who left go; what is left is built for the opponents who are still here
        for (PhysicalCard card : new ArrayList<PhysicalCard>(_inPlay)) {
            if (card.isAffectingGame())
                reapplyAffectingForCard(_game, card);
        }
        // Undercover spies and unattended captives of others lie on a player's side of a location
        for (PhysicalCard card : new ArrayList<PhysicalCard>(_inPlay)) {
            if (playerId.equals(card.getZoneOwner()) && !playerId.equals(card.getOwner())) {
                List<String> opponents = getOpponents(card.getOwner());
                card.setZoneOwner(opponents.isEmpty() ? card.getOwner() : opponents.get(0));
                for (GameStateListener listener : getAllGameStateListeners())
                    listener.cardMoved(card, this);
            }
        }
        sendMessage(playerId + " leaves the table");
    }

    private void tellSeats(GameStateListener listener) {
        if (_looks != null && !_looks.isEmpty())
            listener.setLooks(_looks);
        if (_seatsInPlay != null)
            listener.setSeats(_seatsInPlay.getPlan(), _seatsInPlay.getTableRules());
        else
            listener.setPlayerOrder(getSeatedPlayers());
    }

    private PlayerState playerState(String playerId) {
        return _playerStates.computeIfAbsent(playerId, player -> new PlayerState());
    }

    /**
     * Everyone who sat down, also players who are out by now: Dark, Light in a game for two players, otherwise in turn
     * order. Empty before the game starts.
     */
    public List<String> getSeatedPlayers() {
        if (_seatsInPlay != null)
            return _seatsInPlay.getPlan().getPlayers();
        return _darkSidePlayer == null ? Collections.<String>emptyList() : Arrays.asList(_darkSidePlayer, _lightSidePlayer);
    }

    /** The player whose turn comes after this player's. */
    public String getNextPlayer(String playerId) {
        return _seatsInPlay != null ? _seatsInPlay.getPlayerOrder().getPlayerAfter(playerId) : getOpponent(playerId);
    }

    /** Every player still in the game in turn order, starting with this one. */
    public List<String> getPlayersFrom(String playerId) {
        return _playerOrder.getPlayOrder(playerId, false).getPlayers();
    }

    /** Everyone still in the game with this side; with two players the one in that seat. */
    public List<String> getPlayersOnSide(Side side) {
        if (_seatsInPlay == null)
            return Collections.singletonList(getPlayer(side));
        List<String> players = _seatsInPlay.getPlayersIn();
        players.removeIf(player -> getSide(player) != side);
        return players;
    }

    /** "Dark Side cards in hand": the cards in the hands of every player of that side. */
    public int getCardsInHandsOfSide(Side side) {
        int cards = 0;
        for (String player : getPlayersOnSide(side))
            cards += getHand(player).size();
        return cards;
    }

    /**
     * Who pays when a card says "Dark Side loses" or "Light Side loses" because a location is blown away: the location's
     * owner when that is their side, else the player of that side who is involved.
     */
    public String getPlayerWhoLoses(Side side, PhysicalCard blownAway) {
        if (_sameSideGame)
            return getPlayerCalled(side, blownAway);
        return _seatsInPlay != null && getPlayersOnSide(side).contains(blownAway.getOwner()) ? blownAway.getOwner() : getPlayer(side);
    }

    /**
     * A location's text is for every player on that side of it. What it does no matter whose text it is happens once: for
     * the first of them.
     */
    public boolean isFirstOnTheirSide(String playerId) {
        return _seatsInPlay == null || getPlayersOnSide(getSide(playerId)).indexOf(playerId) == 0;
    }

    /** The Podrace ends without a winner when the owner of its Boonta Eve Podrace leaves: the card that would finish it is gone. */
    private void endPodraceOf(String playerId) {
        if (_podraceInitiatedByCard == null || !playerId.equals(_podraceInitiatedByCard.getOwner()))
            return;
        List<PhysicalCard> raceDestinies = new ArrayList<PhysicalCard>();
        for (List<PhysicalCard> stacked : _stacked.values())
            for (PhysicalCard card : stacked)
                if (card.getRaceDestinyForPlayer() != null)
                    raceDestinies.add(card);
        if (!raceDestinies.isEmpty()) {
            removeCardsFromZone(raceDestinies);
            for (PhysicalCard card : raceDestinies)
                addCardToTopOfZone(card, Zone.USED_PILE, card.getOwner());
        }
        setPodraceFinished();
        sendMessage("The Podrace ends without a winner");
    }

    /** With more than two players: whether this player lost and the others go on. */
    public boolean isOut(String playerId) {
        return _seatsInPlay != null && !_seatsInPlay.isIn(playerId);
    }

    /** Everyone else in the game, partners too, in turn order: with this player, "each player". */
    public List<String> getOtherPlayers(String playerId) {
        List<String> others = getPlayersFrom(playerId);
        others.remove(playerId);
        return others;
    }

    /** Every opponent still in the game, the next in turn order first. */
    public List<String> getOpponents(String playerId) {
        return _seatsInPlay != null ? _seatsInPlay.getOpponents(playerId) : Collections.singletonList(getOpponent(playerId));
    }

    /** Whether the two players are opponents, whoever they are facing now. */
    public boolean areOpponents(String playerId, String otherPlayerId) {
        return _seatsInPlay != null ? _seatsInPlay.areOpponents(playerId, otherPlayerId) : !playerId.equals(otherPlayerId);
    }

    /**
     * Whether a card is an opponent's card for this player. In a free-for-all two opponents can fight on one side of a
     * battle: what the ally has in the battle is no opponent's card then.
     */
    public boolean isOpponentsCard(String playerId, PhysicalCard card) {
        return areOpponents(playerId, card.getOwner())
                && !(areAlliesInBattle(playerId, card.getOwner()) && _battleState.isCardParticipatingInBattle(card));
    }

    public boolean areAlliesInBattle(String playerId, String otherPlayerId) {
        return _battleState != null && _battleState.getSides() != null && playerId != null && _battleState.getSides().areAllies(playerId, otherPlayerId);
    }

    /** With more than two players: whether there is a battle and this player is not in it. */
    public boolean isBystanderOfBattle(String playerId) {
        return _battleState != null && _battleState.getSides() != null && !_battleState.getSides().isIn(playerId);
    }

    /** Whether it is the turn of an opponent of this player. */
    public boolean isOpponentsTurn(String playerId) {
        return _seatsInPlay != null ? _seatsInPlay.isOpponentsTurn(this, playerId) : areOpponents(playerId, _currentPlayerId);
    }

    /** What a card calls "opponent's turn": only one player's when the card is about one ({@link OpponentChoice#getOpponentMeant}). */
    public boolean isOpponentsTurn(PhysicalCard card) {
        String meant = OpponentChoice.getOpponentMeant(this, card);
        return meant != null ? meant.equals(_currentPlayerId) : isOpponentsTurn(card.getOwner());
    }

    /** Whether these are two players of one team. */
    public boolean arePartners(String playerId, String otherPlayerId) {
        return !playerId.equals(otherPlayerId) && !areOpponents(playerId, otherPlayerId);
    }

    /**
     * Which side of a location a player uses: the side of their deck. At Tatooine: Bluffs with more than two players only
     * who played it, with their teammates, uses the Dark side, and everybody else the Light side.
     */
    public Side getSideOfLocation(String playerId, PhysicalCard location) {
        if (_seatsInPlay == null || !location.getBlueprint().isSpecialRuleInEffectHere(SpecialRule.BLUFF_RULES, location))
            return getSide(playerId);
        return areOpponents(location.getOwner(), playerId) ? Side.LIGHT : Side.DARK;
    }

    public String getPlayer(Side side) {
        if (_seatsInPlay != null)
            return _seatsInPlay.getPlayer(this, side);
        return side == Side.DARK ? _darkSidePlayer : _lightSidePlayer;
    }

    /**
     * Who a card means by "Dark Side" or "Light Side" when it names a player. In a same-side game the side printed on the
     * card is its own player and the other side is the opponent, whatever their seats; otherwise the player of that side.
     */
    public String getPlayerCalled(Side side, PhysicalCard card) {
        if (!_sameSideGame)
            return getPlayer(side);
        return card.getBlueprint().getSide() == side ? card.getOwner() : getOpponent(card.getOwner());
    }

    /** Everyone a card means by "Dark Side" or "Light Side": see {@link #getPlayerCalled} and {@link #getPlayersOnSide}. */
    public List<String> getPlayersCalled(Side side, PhysicalCard card) {
        return _sameSideGame ? Collections.singletonList(getPlayerCalled(side, card)) : getPlayersOnSide(side);
    }

    /** The Light Side players a Dark Side player is up against; in a same-side game the player's opponent. */
    public List<String> getLightPlayersAgainst(String playerId) {
        return _sameSideGame ? Collections.singletonList(getOpponent(playerId)) : getPlayersOnSide(Side.LIGHT);
    }

    /**
     * The player who attacks in an Attack Run or in an attempt to 'blow away' Death Star II: the Light Side player, or in
     * a same-side game whoever performs it.
     */
    public String getAttackingPlayer(String performingPlayerId) {
        return _sameSideGame ? performingPlayerId : getLightPlayer();
    }

    /** The player who defends against {@link #getAttackingPlayer}. */
    public String getDefendingPlayer(String performingPlayerId) {
        return _sameSideGame ? getOpponent(performingPlayerId) : getDarkPlayer();
    }

    /**
     * Whether the player attacks in the Attack Run, or would when it is made now: the Light Side player. In a same-side
     * game that is the player of the Attack Run, which can only be made in that player's own turn.
     */
    public boolean isAttackingInAttackRun(String playerId) {
        if (!_sameSideGame)
            return getSide(playerId) == Side.LIGHT;
        return playerId.equals(isDuringAttackRun() && _epicEventState.getEpicEvent() != null ? _epicEventState.getEpicEvent().getOwner() : _currentPlayerId);
    }

    /** The side of the player's deck. {@link #getSide} is the seat, which differs for one player of a same-side game. */
    public Side getDeckSide(String playerId) {
        return _sameSideGame ? _game.getSameSideDeckSide() : getSide(playerId);
    }

    /**
     * Whether the card is one that can be captured: a card of the Light Side player. In a game of two Dark decks that is
     * a card of the opponent of whoever captures it.
     * @param capturer the card that captures, or null
     */
    public boolean isCapturableBy(PhysicalCard card, PhysicalCard capturer) {
        if (!_sameSideGame)
            return getSide(card.getOwner()) == Side.LIGHT;
        return getDeckSide(card.getOwner()) == Side.DARK && (capturer == null || areOpponents(capturer.getOwner(), card.getOwner()));
    }

    /** The player who captures the card: the Dark Side player, or in a same-side game the opponent of its owner. */
    public String getCapturingPlayer(PhysicalCard captive) {
        return _sameSideGame ? getOpponent(captive.getOwner()) : getDarkPlayer();
    }

    /**
     * The captives that count as cards of this player on table when uniqueness is checked: every captive for the Light
     * Side player, the player's own in a same-side game.
     */
    public Filter getCaptivesCountedForUniqueness(String playerId) {
        if (_sameSideGame)
            return Filters.and(Filters.captive, Filters.owner(playerId));
        return getSide(playerId) == Side.LIGHT ? Filters.captive : Filters.none;
    }

    public String getLightPlayer() {
        return getPlayer(Side.LIGHT);
    }

    public String getDarkPlayer() {
        return getPlayer(Side.DARK);
    }

    /**
     * The opponent of a player. In a game with more than two players: the one the player is facing now
     * (docs/multiplayer.md); {@link #getOpponents} lists them all.
     */
    public String getOpponent(String playerId) {
        if (_seatsInPlay != null)
            return _seatsInPlay.getOpponent(this, playerId);
        return playerId.equals(_darkSidePlayer) ? _lightSidePlayer : _darkSidePlayer;
    }

    /** Who gets a card that changes sides: the opponent who makes it change, else the one its owner is facing. */
    public String getNewOwner(String oldOwner, String performingPlayer) {
        return _seatsInPlay != null && areOpponents(oldOwner, performingPlayer) ? performingPlayer : getOpponent(oldOwner);
    }

    /** The opponent this action of the player is about: the card's player, when that is an opponent. */
    public String getOpponentWithCard(String playerId, PhysicalCard card) {
        return _seatsInPlay != null && areOpponents(playerId, card.getOwner()) ? card.getOwner() : getOpponent(playerId);
    }

    /** Who responds first to something this player did: the other side of it, else the next opponent in turn order. */
    public String getFirstToRespond(String playerId) {
        return _seatsInPlay != null ? _seatsInPlay.getFirstToRespond(this, playerId) : getOpponent(playerId);
    }

    /**
     * In which order the players may respond to something. In a battle with sides (docs/multiplayer-battles.md): the other
     * side first, then the player's own side, then the rest of the table.
     * @param playerId who did it; null when nobody did, then the player whose turn it is comes first
     * @param playerFirst a card gives the player who did it the first response
     */
    public PlayOrder getResponseOrder(String playerId, boolean playerFirst) {
        BattleSides sides = _battleState == null || playerId == null ? null : _battleState.getSides();
        if (sides != null && sides.isIn(playerId))
            return new PlayOrder(SideTurns.responseOrder(sides.getAttackersInAskingOrder(), sides.getDefendersInAskingOrder(), playerId, playerFirst,
                    _playerOrder.getAllPlayers()), true);
        return _playerOrder.getPlayOrder(playerId == null ? _currentPlayerId : playerFirst ? playerId : getFirstToRespond(playerId), true);
    }

    /** The player's side: the seat's in a game for two players, the player's own deck's in a bigger game. */
    public Side getSide(String playerId) {
        if (_seatsInPlay != null)
            return _seatsInPlay.getSide(playerId);
        return playerId != null && playerId.equals(_darkSidePlayer) ? Side.DARK : Side.LIGHT;
    }

    private String getPhaseString() {
        int turnNumber = playerState(_currentPlayerId).turnNumber;
        if (turnNumber > 0)
            return _currentPhase.getHumanReadable() + " (turn #" + turnNumber + ")";
        else
            return _currentPhase.getHumanReadable();
    }

    public void sendStateToPlayer(String playerId, GameStateListener listener, GameStats gameStats, boolean restoreSnapshot) {
        if (_playerOrder != null) {

            tellSeats(listener);
            if (_currentPlayerId != null)
                listener.setCurrentPlayerId(_currentPlayerId);
            if (_currentPhase != null)
                listener.setCurrentPhase(getPhaseString());

            Set<PhysicalCard> cardsLeftToSent = new LinkedHashSet<PhysicalCard>(_inPlay);
            Set<PhysicalCard> sentCardsFromPlay = new HashSet<PhysicalCard>();

            // Send location-row columns in visual order (sites and between-sites cards)
            List<PhysicalCard> visualRow = getVisualRowCardsInOrder();
            for (PhysicalCard location : visualRow)
                listener.cardCreated(location, this, restoreSnapshot);

            // Send remaining cards in play
            int cardsToSendAtLoopStart;
            do {
                cardsToSendAtLoopStart = cardsLeftToSent.size();
                Iterator<PhysicalCard> cardIterator = cardsLeftToSent.iterator();
                while (cardIterator.hasNext()) {
                    PhysicalCard physicalCard = cardIterator.next();
                    if (physicalCard.getZone()!=Zone.LOCATIONS && physicalCard.getZone()!=Zone.BETWEEN_SITES) {
                        PhysicalCard attachedTo = physicalCard.getAttachedTo();
                        if (attachedTo == null || attachedTo.getZone()==Zone.LOCATIONS || sentCardsFromPlay.contains(attachedTo)) {
                            listener.cardCreated(physicalCard, this, restoreSnapshot);
                            sentCardsFromPlay.add(physicalCard);

                            cardIterator.remove();
                        }
                    }
                }
            } while (cardsToSendAtLoopStart != cardsLeftToSent.size() && !cardsLeftToSent.isEmpty());

            // Send side of table not in play cards
            for (List<PhysicalCard> physicalCards : _sideOfTableNotInPlay.values())
                for (PhysicalCard physicalCard : physicalCards)
                    listener.cardCreated(physicalCard, this, restoreSnapshot);

            // Send stacked cards
            for (List<PhysicalCard> physicalCards : _stacked.values())
                for (PhysicalCard physicalCard : physicalCards) {
                    listener.cardCreated(physicalCard, this, restoreSnapshot);
                }

            // Send top of card piles (reserve decks, force piles, used piles, lost piles, unresolved destiny draw)
            for (PhysicalCard physicalCard : getTopCardsOfPiles())
                listener.cardCreated(physicalCard, this, restoreSnapshot);

            // Send top of Frozen Piles (Frozen Assets sits there), so revert and reconnect still show it
            for (List<PhysicalCard> frozenPile : _frozenPiles.values())
                if (!frozenPile.isEmpty())
                    listener.cardCreated(frozenPile.get(0), this, restoreSnapshot);

            // Send out of play piles
            for (List<PhysicalCard> physicalCards : _outOfPlayPiles.values())
                for (PhysicalCard physicalCard : physicalCards)
                    listener.cardCreated(physicalCard, this, restoreSnapshot);

            // Send hand
            List<PhysicalCard> hand = _hands.get(playerId);
            if (hand != null) {
                for (PhysicalCard physicalCard : hand)
                    listener.cardCreated(physicalCard, this, restoreSnapshot);
            }

            // Send attack in progress
            if (_attackState != null && _attackState.isAttackStarted())
                sendAttack(listener);

            // Send battle in progress
            if (_battleState != null) {
                Collection<PhysicalCard> allCardsParticipating = new ArrayList<PhysicalCard>();
                allCardsParticipating.addAll(_battleState.getDarkCardsParticipating());
                allCardsParticipating.addAll(_battleState.getLightCardsParticipating());
                listener.startBattle(_battleState.getBattleLocation(), allCardsParticipating);
            }

            // Send duel in progress
            if (_duelState != null) {
                List<PhysicalCard> cardsToShowInDuel = new ArrayList<PhysicalCard>();
                for (PhysicalCard cardInDuel : _duelState.getDuelParticipants()) {
                    PhysicalCard cardToShowInDuel = cardInDuel.getCardAttachedToAtLocation();
                    if (cardToShowInDuel != null) {
                        cardsToShowInDuel.add(cardToShowInDuel);
                    }
                }
                listener.startDuel(_duelState.getLocation(), cardsToShowInDuel);
            }

            // Send sabacc in progress
            if (_sabaccState != null) {
                if (_sabaccState.isHandsRevealed())
                    listener.revealSabaccHands();
                else
                    listener.startSabacc();

                // Send sabacc hands
                for (List<PhysicalCard> physicalCards : _sabaccHands.values()) {
                    for (PhysicalCard physicalCard : physicalCards)
                        listener.cardCreated(physicalCard, this, restoreSnapshot);
                }
            }

            listener.sendGameStats(gameStats);
        }

        for (String lastMessage : _lastMessages)
            listener.sendMessage(lastMessage);

        final AwaitingDecision awaitingDecision = _playerDecisions.get(playerId);
        if (awaitingDecision != null)
            listener.decisionRequired(playerId, awaitingDecision);
    }

    /** "Dark side" and "Light side" tell the two players apart only when there are two, one of each side. */
    public boolean isNamedByPlayer() {
        return _seatsInPlay != null || _sameSideGame;
    }

    /** How the game log names this player in a fight: by the side, or by name where the side does not tell who it is. */
    public String getSideOrPlayer(String playerId) {
        return isNamedByPlayer() ? playerId : getSide(playerId) == Side.DARK ? "Dark side" : "Light side";
    }

    private static final Pattern SIDE = Pattern.compile("^(Each )?(?:Dark|Light|dark|light) [Ss]ide|(?<=against |not modify |not cancel )\\s*(?:dark|light) side");
    // After these the text goes on with what the player does; anything else belongs to the player
    private static final Pattern NOT_OWNED = Pattern.compile("^(?:'s| (?:may|must|ignores|initiates|requires|loses|draws|retrieves)\\b|:| ?[+=-]).*", Pattern.DOTALL);

    /**
     * What the card details say about a lasting effect on one player ("Dark side total power +2"), with the player's name
     * where the side does not tell who it is: "Bill's total power +2", "Bill: Add 1 battle destiny".
     */
    public String nameSide(String playerId, String text) {
        if (text == null || playerId == null || !isNamedByPlayer())
            return text;
        Matcher side = SIDE.matcher(text);
        if (!side.find())
            return text;
        String before = text.substring(0, side.start()), after = text.substring(side.end());
        if (side.group(1) != null)
            return "For " + playerId + ": each" + after;
        return before + (before.isEmpty() || before.endsWith(" ") ? "" : " ") + playerId + (NOT_OWNED.matcher(after).matches() ? "" : "'s") + after;
    }

    public void sendMessage(String message) {
        if (_seatsInPlay != null)
            message = _seatsInPlay.nameOpponent(this, message);
        _lastMessages.add(message);
        if (_lastMessages.size() > LAST_MESSAGE_STORED_COUNT)
            _lastMessages.removeFirst();
        for (GameStateListener listener : getAllGameStateListeners())
            listener.sendMessage(message);
    }

    public void achievementEarned(String playerId, String achievementId, String achievementName, int points, String metal) {
        for (GameStateListener listener : getAllGameStateListeners())
            listener.achievementEarned(playerId, achievementId, achievementName, points, metal);
    }

    public void achievementEarned(String playerId, String achievementId, String achievementName, String description, int points, String metal) {
        for (GameStateListener listener : getAllGameStateListeners())
            listener.achievementEarned(playerId, achievementId, achievementName, description, points, metal);
    }

    public java.util.List<String> getLastMessages() {
        return java.util.Collections.unmodifiableList(_lastMessages);
    }

    public void playerDecisionStarted(String playerId, AwaitingDecision awaitingDecision) {
        _playerDecisions.put(playerId, awaitingDecision);
        for (GameStateListener listener : getAllGameStateListeners())
            listener.decisionRequired(playerId, awaitingDecision);
    }

    public void playerDecisionFinished(String playerId) {
        _playerDecisions.remove(playerId);
    }


    /**
     * Sets the card as a 'collapsed' site.
     * @param card the card
     */
    public void collapseSite(PhysicalCard card) {
        card.setCollapsed(true);
        List<PhysicalCard> convertedSites = _game.getGameState().getConvertedLocationsUnderTopLocation(card);
        for (PhysicalCard convertedSite : convertedSites) {
            convertedSite.setCollapsed(true);
        }

        // Use cardRotated from listener since it just updates the image/overlays and doesn't move/replace the card
        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardRotated(card, this);
    }

    /**
     * Sets the card as a frozen captive.
     * @param card the card
     */
    public void freezeCharacter(PhysicalCard card) {
        card.setFrozen(true);
        //card.setCaptiveEscort(true);

        // Use cardRotated from listener since it just updates the image/overlays and doesn't move/replace the card
        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardRotated(card, this);
    }

    public void suspendCard(PhysicalCard card) {
        card.setSuspended(true);

        // Use cardRotated from listener since it just updates the image/overlays and doesn't move/replace the card
        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardRotated(card, this);
    }

    public void resumeCard(PhysicalCard card) {
        card.setSuspended(false);

        // Use cardRotated from listener since it just updates the image/overlays and doesn't move/replace the card
        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardRotated(card, this);
    }

    public void turnOffBinaryDroid(PhysicalCard card) {
        card.setBinaryOff(true);

        // Use cardRotated from listener since it just updates the image/overlays and doesn't move/replace the card
        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardRotated(card, this);
    }

    public void turnOnBinaryDroid(PhysicalCard card) {
        card.setBinaryOff(false);

        // Use cardRotated from listener since it just updates the image/overlays and doesn't move/replace the card
        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardRotated(card, this);
    }

    /**
     * Puts a card undercover.
     * @param card the card
     */
    public void putUndercover(PhysicalCard card) {
        card.setUndercover(true);
        moveCardToLocation(card, _game.getModifiersQuerying().getLocationThatCardIsAt(this, card), false);
    }

    /**
     * Breaks a card's cover.
     * @param card the card
     */
    public void breakCover(PhysicalCard card) {
        card.setUndercover(false);
        moveCardToLocation(card, _game.getModifiersQuerying().getLocationThatCardIsAt(this, card), true);
    }

    /**
     * Sets the card as 'missing', disembarks if needed, and frees captive if needed.
     * @param game the game
     * @param card the card
     */
    public void makeGoMissing(SwccgGame game, PhysicalCard card) {
        card.setMissing(true);
        if (!card.isFrozen()) {
            card.setCaptiveEscort(null);
        }
        moveCardToLocation(card, _game.getModifiersQuerying().getLocationThatCardIsAt(this, card), !card.isUndercover() && !card.isFrozen());
        if (!card.isInverted()) {
            invertCard(game, card, true);
        }
    }

    /**
     * Sets the card as no longer 'missing'.
     * @param game the game
     * @param card the card
     */
    public void findMissingCharacter(SwccgGame game, PhysicalCard card) {
        card.setMissing(false);
        if (card.isInverted()) {
            invertCard(game, card, false);
        }
    }

    /**
     * Sets the card as 'imprisoned' in the specified prison.
     * @param game the game
     * @param card the card
     * @param prison the prison
     */
    public void imprisonCharacter(SwccgGame game, PhysicalCard card, PhysicalCard prison) {
        // Move or attach card based on if card was already in play
        if (Filters.in_play.accepts(game.getGameState(), game.getModifiersQuerying(), card)) {
            card.setImprisoned(true);
            card.setCaptiveEscort(null);
            moveCardToAttached(card, prison);
        }
        else {
            game.getGameState().removeCardsFromZone(Collections.singleton(card));
            card.setImprisoned(true);
            card.setCaptiveEscort(null);
            attachCard(card, prison);
        }
    }

    /**
     * Sets the card as a 'captive' of the specified escort.
     * @param game the game
     * @param card the card
     * @param escort the escort
     */
    public void seizeCharacter(SwccgGame game, PhysicalCard card, PhysicalCard escort) {
        // Move or attach card based on if card was already in play
        if (Filters.in_play.accepts(game.getGameState(), game.getModifiersQuerying(), card)) {
            card.setCaptiveEscort(escort);
            card.setImprisoned(false);
            moveCardToAttached(card, escort);
        }
        else {
            game.getGameState().removeCardsFromZone(Collections.singleton(card));
            card.setCaptiveEscort(escort);
            card.setImprisoned(false);
            attachCard(card, escort);
        }
    }

    /**
     * Sets the card as a captured starship and attaches it to the specified card
     * @param game the game
     * @param starship the starship that is being captured
     * @param attachTo the card the starship will be attached to
     */
    public void captureStarship(SwccgGame game, PhysicalCard starship, PhysicalCard attachTo) {
        if (Filters.in_play.accepts(game.getGameState(), game.getModifiersQuerying(), starship)) {
            starship.setCapturedStarship(true);
            moveCardToAttached(starship, attachTo);
        }
    }

    /**
     * Puts the card (not already on table) on the specified player's side of the specified location.
     * @param card the card
     * @param atLocation the location
     * @param zoneOwner the side of the location
     */
    public void playCardToLocation(PhysicalCard card, PhysicalCard atLocation, String zoneOwner) {
        card.atLocation(atLocation);
        addCardToZone(card, Zone.AT_LOCATION, zoneOwner);
    }

    /**
     * Puts the card (already on table) on current side of the specified location.
     * @param card the card
     * @param moveTo the location
     */
    public void moveCardToLocation(PhysicalCard card, PhysicalCard moveTo) {
        moveCardToLocation(card, moveTo, card.getZoneOwner().equals(card.getOwner()));
    }

    /**
     * Puts the card (already on table) on the specified player's side of the specified location.
     * @param card the card
     * @param moveTo the location
     * @param ownerZone true if put on the card owner's side, otherwise false
     */
    public void moveCardToLocation(PhysicalCard card, PhysicalCard moveTo, boolean ownerZone) {
        if (getBattleLocation() != null
                && getBattleLocation().getCardId() != moveTo.getCardId()) {
            removeCardFromBattleGroup(card);
        }
        String newZoneOwner = ownerZone ? card.getOwner() : _game.getOpponent(card.getOwner());
        if (!getZoneCards(newZoneOwner, Zone.AT_LOCATION).contains(card)) {
            getZoneCards(card.getZoneOwner(), card.getZone()).remove(card);
            getZoneCards(newZoneOwner, Zone.AT_LOCATION).add(card);
        }
        card.atLocation(moveTo);
        card.attachTo(null, false, false, false, false, false);
        card.stackOn(null, false, false);
        card.setCaptiveEscort(null);
        card.setImprisoned(false);
        card.setZone(Zone.AT_LOCATION);
        card.setZoneOwner(newZoneOwner);

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardMoved(card, this);
    }

    /**
     * Attaches the card (not already on table) to another card.
     * @param card the card
     * @param attachTo the card to attach to
     */
    public void attachCard(PhysicalCard card, PhysicalCard attachTo) {
        card.attachTo(attachTo, false, false, false, false, false);
        card.stackOn(null, false, false);
        addCardToZone(card, Zone.ATTACHED, attachTo.getZoneOwner());
    }

    /**
     * Attaches the card (not already on table) to another card to be in pilot capacity slot.
     * @param card the card
     * @param attachTo the card to attach to
     */
    public void attachCardInPilotCapacitySlot(PhysicalCard card, PhysicalCard attachTo) {
        card.attachTo(attachTo, true, false, false, false, false);
        card.stackOn(null, false, false);
        addCardToZone(card, Zone.ATTACHED, attachTo.getZoneOwner());
    }

    /**
     * Attaches the card (not already on table) to another card to be in passenger capacity slot.
     * @param card the card
     * @param attachTo the card to attach to
     */
    public void attachCardInPassengerCapacitySlot(PhysicalCard card, PhysicalCard attachTo) {
        card.attachTo(attachTo, false, true, false, false, false);
        card.stackOn(null, false, false);
        addCardToZone(card, Zone.ATTACHED, attachTo.getZoneOwner());
    }

    /**
     * Attaches the card (not already on table) to another card to be in vehicle capacity slot of cargo bay.
     * @param card the card
     * @param attachTo the card to attach to
     */
    public void attachCardInVehicleCapacitySlot(PhysicalCard card, PhysicalCard attachTo) {
        card.attachTo(attachTo, false, false, true, false, false);
        card.stackOn(null, false, false);
        addCardToZone(card, Zone.ATTACHED, attachTo.getZoneOwner());
    }

    /**
     * Attaches the card (not already on table) to another card to be in starfighter or TIE capacity slot of cargo bay.
     * @param card the card
     * @param attachTo the card to attach to
     */
    public void attachCardInStarfighterOrTIECapacitySlot(PhysicalCard card, PhysicalCard attachTo) {
        card.attachTo(attachTo, false, false, false, true, false);
        card.stackOn(null, false, false);
        addCardToZone(card, Zone.ATTACHED, attachTo.getZoneOwner());
    }

    /**
     * Attaches the card (not already on table) to another card to be in capital starship capacity slot of cargo bay.
     * @param card the card
     * @param attachTo the card to attach to
     */
    public void attachCardInCapitalStarshipCapacitySlot(PhysicalCard card, PhysicalCard attachTo) {
        card.attachTo(attachTo, false, false, false, false, true);
        card.stackOn(null, false, false);
        addCardToZone(card, Zone.ATTACHED, attachTo.getZoneOwner());
    }

    /**
     * Attaches the card (already on table) to another card.
     * @param card the card
     * @param moveTo the card to attach to
     */
    public void moveCardToAttached(PhysicalCard card, PhysicalCard moveTo) {
        if (!getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).contains(card)) {
            getZoneCards(card.getZoneOwner(), card.getZone()).remove(card);
            getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).add(card);
        }
        card.atLocation(null);
        card.stackOn(null, false, false);
        card.attachTo(moveTo, false, false, false, false, false);
        card.setTargetedCard(TargetId.DEPLOY_TARGET, moveTo.getTargetGroupId(TargetId.DEPLOY_TARGET), moveTo, Filters.sameCardId(moveTo));
        card.setZone(Zone.ATTACHED);
        card.setZoneOwner(moveTo.getZoneOwner());

        // The modifiers of a device or weapon may refer to its bearer (and owner), so build them again for the new one
        if (card.isAffectingGame()
                && (card.getBlueprint().getCardCategory() == CardCategory.DEVICE || card.getBlueprint().getCardCategory() == CardCategory.WEAPON)) {
            reapplyAffectingForCard(getGame(), card);
        }

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardMoved(card, this);
    }

    /**
     * Attaches the card (already on table) to another card to be in pilot capacity slot.
     * @param card the card
     * @param moveTo the card to attach to
     */
    public void moveCardToAttachedInPilotCapacitySlot(PhysicalCard card, PhysicalCard moveTo) {
        if (!getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).contains(card)) {
            getZoneCards(card.getZoneOwner(), card.getZone()).remove(card);
            getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).add(card);
        }
        card.atLocation(null);
        card.stackOn(null, false, false);
        card.attachTo(moveTo, true, false, false, false, false);
        card.setZone(Zone.ATTACHED);
        card.setZoneOwner(moveTo.getZoneOwner());

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardMoved(card, this);
    }

    /**
     * Attaches the card (already on table) to another card to be in passenger capacity slot.
     * @param card the card
     * @param moveTo the card to attach to
     */
    public void moveCardToAttachedInPassengerCapacitySlot(PhysicalCard card, PhysicalCard moveTo) {
        if (!getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).contains(card)) {
            getZoneCards(card.getZoneOwner(), card.getZone()).remove(card);
            getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).add(card);
        }
        card.atLocation(null);
        card.stackOn(null, false, false);
        card.attachTo(moveTo, false, true, false, false, false);
        card.setZone(Zone.ATTACHED);
        card.setZoneOwner(moveTo.getZoneOwner());

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardMoved(card, this);
    }

    /**
     * Attaches the card (already on table) to another card to be in vehicle capacity slot of cargo bay.
     * @param card the card
     * @param moveTo the card to attach to
     */
    public void moveCardToAttachedInVehicleCapacitySlot(PhysicalCard card, PhysicalCard moveTo) {
        if (!getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).contains(card)) {
            getZoneCards(card.getZoneOwner(), card.getZone()).remove(card);
            getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).add(card);
        }
        card.atLocation(null);
        card.stackOn(null, false, false);
        card.attachTo(moveTo, false, false, true, false, false);
        card.setZone(Zone.ATTACHED);
        card.setZoneOwner(moveTo.getZoneOwner());

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardMoved(card, this);
    }

    /**
     * Attaches the card (already on table) to another card to be in starfighter or TIE capacity slot of cargo bay.
     * @param card the card
     * @param moveTo the card to attach to
     */
    public void moveCardToAttachedInStarfighterOrTIECapacitySlot(PhysicalCard card, PhysicalCard moveTo) {
        if (!getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).contains(card)) {
            getZoneCards(card.getZoneOwner(), card.getZone()).remove(card);
            getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).add(card);
        }
        card.atLocation(null);
        card.stackOn(null, false, false);
        card.attachTo(moveTo, false, false, false, true, false);
        card.setZone(Zone.ATTACHED);
        card.setZoneOwner(moveTo.getZoneOwner());

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardMoved(card, this);
    }

    /**
     * Attaches the card (already on table) to another card to be in capital starship slot of cargo bay.
     * @param card the card
     * @param moveTo the card to attach to
     */
    public void moveCardToAttachedInCapitalStarshipCapacitySlot(PhysicalCard card, PhysicalCard moveTo) {
        if (!getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).contains(card)) {
            getZoneCards(card.getZoneOwner(), card.getZone()).remove(card);
            getZoneCards(moveTo.getZoneOwner(), Zone.ATTACHED).add(card);
        }
        card.atLocation(null);
        card.stackOn(null, false, false);
        card.attachTo(moveTo, false, false, false, false, true);
        card.setZone(Zone.ATTACHED);
        card.setZoneOwner(moveTo.getZoneOwner());

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardMoved(card, this);
    }

    /**
     * Stacks the card on another card.
     * @param card the card
     * @param stackOn the card to stack on
     * @param faceDown true if stacked face down, otherwise false
     * @param asInactive true if card is stacked as inactive state, otherwise card is stacked as supporting state
     * @param fromJediTest5 true if stacked upside-down to be used as substitute destiny via Jedi Test #5, otherwise false
     */
    public void stackCard(PhysicalCard card, PhysicalCard stackOn, boolean faceDown, boolean asInactive, boolean fromJediTest5) {
        if (_game != null && card.getOwner() != null
                && _game.getModifiersQuerying().mayNotHaveCardsPlacedOn(this, stackOn, card.getOwner())) {
            sendMessage(card.getOwner() + " may not place cards on " + GameUtils.getCardLink(stackOn));
            return;
        }
        card.stackOn(stackOn, asInactive, fromJediTest5);
        addCardToZone(card, faceDown ? Zone.STACKED_FACE_DOWN : Zone.STACKED, stackOn.getZoneOwner());
    }

    /**
     * Stacks the card (already on table) to another card.
     * @param card the card
     * @param stackOn the card to stack on
     * @param faceDown true if stacked face down, otherwise false
     * @param asInactive true if card is stacked as inactive state, otherwise card is stacked as supporting state
     */
    public void relocateCardAsStacked(PhysicalCard card, PhysicalCard stackOn, boolean faceDown, boolean asInactive) {
        if (!getZoneCards(stackOn.getZoneOwner(), faceDown ? Zone.STACKED_FACE_DOWN : Zone.STACKED).contains(card)) {
            getZoneCards(card.getZoneOwner(), card.getZone()).remove(card);
            getZoneCards(stackOn.getZoneOwner(), faceDown ? Zone.STACKED_FACE_DOWN : Zone.STACKED).add(card);
        }
        card.atLocation(null);
        card.attachTo(null, false, false, false, false, false);
        card.stackOn(stackOn, asInactive, false);
        card.setZone(faceDown ? Zone.STACKED_FACE_DOWN : Zone.STACKED);
        card.setZoneOwner(stackOn.getZoneOwner());

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardMoved(card, this);
    }

    /**
     * Relocates the card (already on table) to specified player's side of table.
     * @param card the card
     * @param zoneOwner the player's whose side of table to relocate to
     */
    public void relocateCardToSideOfTable(PhysicalCard card, String zoneOwner) {
        if (!getZoneCards(zoneOwner, Zone.SIDE_OF_TABLE).contains(card)) {
            getZoneCards(card.getZoneOwner(), card.getZone()).remove(card);
            getZoneCards(zoneOwner, Zone.SIDE_OF_TABLE).add(card);
        }
        card.atLocation(null);
        card.attachTo(null, false, false, false, false, false);
        card.stackOn(null, false, false);
        card.setZone(Zone.SIDE_OF_TABLE);
        card.setZoneOwner(zoneOwner);

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardMoved(card, this);
    }

    /**
     * Notifies the user interface to show an animation of the card affecting another card.
     * @param playerPerforming the player performing the action
     * @param card the card
     * @param affectedCard the card being affected
     */
    public void cardAffectsCard(String playerPerforming, PhysicalCard card, PhysicalCard affectedCard) {
        cardAffectsCards(playerPerforming, card, Collections.singleton(affectedCard));
    }

    /**
     * Notifies the user interface to show an animation of the card affecting other cards.
     * @param playerPerforming the player performing the action
     * @param card the card
     * @param affectedCards the cards being affected
     */
    public void cardAffectsCards(String playerPerforming, PhysicalCard card, Collection<PhysicalCard> affectedCards) {
        if (card!=null && !affectedCards.isEmpty()) {
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardAffectedByCard(playerPerforming, card, affectedCards, this);
        }
    }

    /**
     * Notifies the user interface to show an interrupt being played.
     * @param card the interrupt
     */
    public void interruptPlayed(PhysicalCard card) {
        for (GameStateListener listener : getAllGameStateListeners())
            listener.interruptPlayed(card, this);
    }

    /**
     * Notifies the user interface to show an Epic Event being played.
     * @param card the interrupt
     */
    public void epicEventPlayed(PhysicalCard card) {
        for (GameStateListener listener : getAllGameStateListeners())
            listener.interruptPlayed(card, this);
    }

    /**
     * Notifies the user interface to shown a card on the screen.
     * @param card the card
     */
    public void showCardOnScreen(PhysicalCard card) {
        for (GameStateListener listener : getAllGameStateListeners())
            listener.interruptPlayed(card, this);
    }

    /**
     * Notifies the user interface to shown an animation of a destiny being drawn.
     * @param card the card drawn for destiny
     * @param destinyText the description text to show
     */
    public void destinyDrawn(PhysicalCard card, String destinyText) {
        for (GameStateListener listener : getAllGameStateListeners())
            listener.destinyDrawn(card, this, destinyText);
    }

    /**
     * Notifies the user interface to shown an animation that a card is being used.
     * @param playerPerforming the player performing the action
     * @param card the card
     */
    public void activatedCard(String playerPerforming, PhysicalCard card) {
        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardActivated(playerPerforming, card, this);
    }

    private List<PhysicalCard> getZoneCards(String playerId, Zone zone) {
        if (zone == Zone.RESERVE_DECK || zone == Zone.TOP_OF_RESERVE_DECK)
            return _reserveDecks.get(playerId);
        else if (zone == Zone.FORCE_PILE || zone == Zone.TOP_OF_FORCE_PILE)
            return _forcePiles.get(playerId);
        else if (zone == Zone.FROZEN_PILE || zone == Zone.TOP_OF_FROZEN_PILE)
            return _frozenPiles.get(playerId);
        else if (zone == Zone.USED_PILE || zone == Zone.TOP_OF_USED_PILE)
            return _usedPiles.get(playerId);
        else if (zone == Zone.LOST_PILE || zone == Zone.TOP_OF_LOST_PILE)
            return _lostPiles.get(playerId);
        else if (zone == Zone.HAND)
            return _hands.get(playerId);
        else if (zone == Zone.SABACC_HAND || zone == Zone.REVEALED_SABACC_HAND)
            return _sabaccHands.get(playerId);
        else if (zone == Zone.UNRESOLVED_DESTINY_DRAW || zone == Zone.TOP_OF_UNRESOLVED_DESTINY_DRAW)
            return _unresolvedDestinyDraws.get(playerId);
        else if (zone == Zone.VOID)
            return _voids.get(playerId);
        else if (zone == Zone.OUT_OF_PLAY)
            return _outOfPlayPiles.get(playerId);
        else if (zone == Zone.STACKED || zone == Zone.STACKED_FACE_DOWN)
            return _stacked.get(playerId);
        else if (zone == Zone.OUTSIDE_OF_DECK)
            return _outsideOfDecks.get(playerId);
        else if (zone == Zone.SIDE_OF_TABLE_NOT_IN_PLAY || zone == Zone.SIDE_OF_TABLE_FACE_DOWN_NOT_IN_PLAY)
            return _sideOfTableNotInPlay.get(playerId);
        else
            return _inPlay;
    }

    public boolean isZoneEmpty(String playerId, Zone zone) {
        return getZoneCards(playerId, zone).isEmpty();
    }

    // If something like an insert card triggers, the pile may change, so we cannot shortcut anymore.
    public void setInsertCardFound(boolean insertFound) {
        _insertFound = insertFound;
    }

    // If something like an insert card triggers, the pile may change, so we cannot shortcut anymore.
    public boolean isInsertCardFound() {
        return _insertFound;
    }

    /**
     * Sets if a Podrace has started.
     * @param sourceCard the card that started the Podrace
     */
    public void setPodraceStarted(PhysicalCard sourceCard) {
        _podraceInitiatedByCard = sourceCard;
    }

    /**
     * Determines if during a Podrace.
     * @return true or false
     */
    public boolean isDuringPodrace() {
        return _podraceInitiatedByCard != null;
    }

    /**
     * Determines if during a Podrace that was started by the specified card.
     * @param card the card
     * @return true or false
     */
    public boolean isDuringPodraceStartedByCard(PhysicalCard card) {
        return _podraceInitiatedByCard != null && card.getCardId() == _podraceInitiatedByCard.getCardId();
    }

    /**
     * Sets if a Podrace is finishing.
     */
    public void setPodraceFinishing() {
        _podraceFinishing = true;
    }

    /**
     * Determines if Podrace is finishing.
=     * @return true or false
     */
    public boolean isPodraceFinishing() {
        return _podraceFinishing;
    }

    /**
     * Sets if a Podrace has finished.
     */
    public void setPodraceFinished() {
        _game.getModifiersEnvironment().removeEndOfPodrace();
        _podraceInitiatedByCard = null;
        _podraceFinishing = false;
        _podraceLoserKnown = false;
    }

    /**
     * Sets the Podrace winner.
     * @param winner the winner
     */
    public void setPodraceWinner(String winner) {
        _podraceWinner = winner;
        _podraceWinners.add(winner);
    }

    /**
     * Gets the Podrace winner.
     * @return the winner, or null
     */
    public String getPodraceWinner() {
        return _podraceWinner;
    }

    /**
     * Sets the Podrace loser.
     * @param loser the loser
     */
    public void setPodraceLoser(String loser) {
        _podraceLoser = loser;
        _podraceLoserKnown = true;
        _podraceLosers.add(loser);
    }

    /**
     * Gets the Podrace loser.
     * @return the loser, or null
     */
    public String getPodraceLoser() {
        return _podraceLoser;
    }

    /** The card that started the Podrace that is going on, or null. */
    public PhysicalCard getPodraceInitiatedByCard() {
        return _podraceInitiatedByCard;
    }

    public boolean isPodraceLoserKnown() {
        return _podraceLoserKnown;
    }

    /**
     * With more than two players: in whose control phase everybody draws race destiny: the owner of the card ("your", Dark)
     * or the next opponent after them ("opponent's", Light). Null without a Podrace.
     */
    public String getPodraceControlOf() {
        if (_podraceInitiatedByCard == null)
            return null;
        String owner = _podraceInitiatedByCard.getOwner();
        List<String> opponents = getOpponents(owner);
        return _podraceInitiatedByCard.getBlueprint().getSide() == Side.DARK || opponents.isEmpty() ? owner : opponents.get(0);
    }

    /** Whether this player won a Podrace; in a game for two the last one that was finished. */
    public boolean hasWonPodrace(String playerId) {
        return _seatsInPlay == null ? playerId.equals(_podraceWinner) : _podraceWinners.contains(playerId);
    }

    /** Whether this player lost a Podrace. With more than two players not everybody who did not win has lost. */
    public boolean hasLostPodrace(String playerId) {
        return _seatsInPlay == null ? _podraceWinner != null && !playerId.equals(_podraceWinner) : _podraceLosers.contains(playerId);
    }

    /**
     * Sets the Podrace winner race total.
     * @param raceTotal the winner race total
     */
    public void setPodraceWinnerRaceTotal(float raceTotal) {
        _podraceWinnerRaceTotal = raceTotal;
    }

    /**
     * Gets the Podrace winner race total.
     * @return the winner race total
     */
    public float getWinnerRaceTotal() {
        return _podraceWinnerRaceTotal;
    }

    /**
     * Sets the Podrace loser race total.
     * @param raceTotal the loser race total
     */
    public void setPodraceLoserRaceTotal(float raceTotal) {
        _podraceLoserRaceTotal = raceTotal;
    }

    /**
     * Gets the Podrace loser race total.
     * @return the loser race total
     */
    public float getLoserRaceTotal() {
        return _podraceLoserRaceTotal;
    }

    // To minimize updates sent to listener and card pile actions (like activating multiple Force),
    // only the first remove and last add are send as updates.  However, if something like an insert card
    // triggers, the pile may change, so we cannot shortcut anymore.
    public void setSkipListenerUpdateAllowed(boolean allowed) {
        _skipListenerUpdateAllowed = allowed;
    }

    // To minimize updates sent to listener and card pile actions (like activating multiple Force),
    // only the first remove and last add are send as updates.  However, if something like an insert card
    // triggers, the pile may change, so we cannot shortcut anymore.
    public boolean isSkipListenerUpdateAllowed() {
        return _skipListenerUpdateAllowed;
    }

    public void removeCardFromZone(PhysicalCard card) {
        removeCardsFromZone(Collections.singleton(card));
    }

    public void removeCardFromZone(PhysicalCard card, boolean skipListenerUpdateOnRemove, boolean skipListenerUpdateOnAdd) {
        removeCardsFromZone(Collections.singleton(card), skipListenerUpdateOnRemove, skipListenerUpdateOnAdd);
    }

    public void removeCardsFromZone(Collection<PhysicalCard> cards) {
        removeCardsFromZone(cards, false, false);
    }

    public void removeCardsFromZone(Collection<PhysicalCard> cards, boolean skipListenerUpdateOnRemove, boolean skipListenerUpdateOnAdd) {
        if (cards.isEmpty())
            return;

        setInsertCardFound(false);
        setSkipListenerUpdateAllowed(skipListenerUpdateOnAdd || skipListenerUpdateOnRemove);

        // Cards to remove from user interface
        List<PhysicalCard> cardsToRemove = new ArrayList<PhysicalCard>();

        for (Set<PhysicalCard> reveal : _pileReveals.values()) reveal.removeAll(cards);

        for (PhysicalCard card : cards) {
            if (card.getZone().isPublic() || card.getZone().isVisibleByOwner()) {
                cardsToRemove.add(card);
            }
            List<PhysicalCard> zoneCards = getZoneCards(card.getZoneOwner(), card.getZone());
            if (!zoneCards.contains(card)) {
                throw new UnsupportedOperationException(GameUtils.getFullName(card) + " was not found in " + card.getZone());
            }
        }

        // List of "top of pile" cards to tell listener about
        Collection<PhysicalCard> cardsToAdd = new ArrayList<PhysicalCard>();
        Set<Integer> locationIndexesToRemove = new HashSet<Integer>();
        boolean needToRefreshLocationIndexes = false;

        for (PhysicalCard card : cards) {
            Zone zone = card.getZone();

            // Any "while active in play" modifiers are removed
            stopAffecting(card);

            List<PhysicalCard> zoneCards = getZoneCards(card.getZoneOwner(), zone);
            zoneCards.remove(card);

            // Special case for "location" and "converted location" zone, need to remove from location layout too
            if (zone == Zone.LOCATIONS) {
                List<PhysicalCard> convertedLocations = _locationsLayout.getConvertedLocationsOfTopLocation(card);
                Integer locationZoneIndexToRemove = card.getLocationZoneIndex();
                _locationsLayout.removeLocationFromLayout(_game, _game.getModifiersQuerying(), card, false);
                // The location that was converted by the removed location (if any) is the top location again
                if (!convertedLocations.isEmpty()) {
                    PhysicalCard newTopLocation = convertedLocations.get(0);
                    if (!cardsToRemove.contains(newTopLocation)) {
                        newTopLocation.setZone(Zone.LOCATIONS);
                        startAffecting(_game, newTopLocation);
                        cardsToAdd.add(newTopLocation);
                        locationZoneIndexToRemove = null;
                    }
                }
                if (locationZoneIndexToRemove != null) {
                    locationIndexesToRemove.add(locationZoneIndexToRemove);
                    needToRefreshLocationIndexes = true;
                }
            }
            else if (zone == Zone.CONVERTED_LOCATIONS) {
                _locationsLayout.removeLocationFromLayout(_game, _game.getModifiersQuerying(), card, false);
            }
            else if (zone == Zone.BETWEEN_SITES) {
                _locationsLayout.removeBetweenSiteCard(card);
                locationIndexesToRemove.add(card.getLocationZoneIndex());
                needToRefreshLocationIndexes = true;
            }

            // Special case for "top of pile" card
            if (!zoneCards.isEmpty() &&
                (zone == Zone.TOP_OF_RESERVE_DECK || zone == Zone.TOP_OF_FORCE_PILE || zone == Zone.TOP_OF_FROZEN_PILE || zone == Zone.TOP_OF_USED_PILE || zone == Zone.TOP_OF_LOST_PILE || zone == Zone.TOP_OF_UNRESOLVED_DESTINY_DRAW))
            {
                // set zone of new "top of pile" card
                zoneCards.get(0).setZone(zone);
                cardsToAdd.add(zoneCards.get(0));

                // if card, or new top card, is an 'insert' card or face-up in Reserve then disallow shortcut
                if (card.isInserted() || zoneCards.get(0).isInserted()
                        || card.isFaceUpInReserveDeck() || zoneCards.get(0).isFaceUpInReserveDeck()) {
                    setInsertCardFound(true);
                    setSkipListenerUpdateAllowed(false);
                }
            }

            card.atLocation(null);
            card.attachTo(null, false, false, false, false, false);
            card.stackOn(null, false, false);
        }

        if (needToRefreshLocationIndexes) {
            List<PhysicalCard> orphans = new ArrayList<PhysicalCard>();
            for (PhysicalCard inPlay : new ArrayList<PhysicalCard>(_inPlay)) {
                if (inPlay.getZone() == Zone.BETWEEN_SITES) {
                    LocationGroup containing = _locationsLayout.findGroupContaining(inPlay);
                    if (containing == null || !containing.containsBetweenSiteCard(inPlay)) {
                        orphans.add(inPlay);
                    }
                }
            }
            for (PhysicalCard orphan : orphans) {
                stopAffecting(orphan);
                getZoneCards(orphan.getZoneOwner(), Zone.BETWEEN_SITES).remove(orphan);
                cardsToRemove.add(orphan);
                locationIndexesToRemove.add(orphan.getLocationZoneIndex());
                clearCardStats(orphan);
            }
            _locationsLayout.refreshLocationIndexes();
        }
        removeLocationIndexesFromTable(locationIndexesToRemove);

        if (!skipListenerUpdateOnRemove || !isSkipListenerUpdateAllowed()) {
            for (GameStateListener listener : getAllGameStateListeners()) {
                listener.cardsRemoved(null, cardsToRemove);
            }
        }

        for (PhysicalCard card : cards) {
            clearCardStats(card);
            cardsToAdd.remove(card);
        }

        _tableChangedSinceStatsSent = true;

        // tell listener about new "top of pile cards" or "top locations"
        for (PhysicalCard card : cardsToAdd) {
            if (!skipListenerUpdateOnAdd || !isSkipListenerUpdateAllowed()) {
                for (GameStateListener listener : getAllGameStateListeners())
                    listener.cardCreated(card, this, false);
            }
        }
    }

    public void copyCardStats(PhysicalCard fromCard, PhysicalCard toCard) {
        toCard.setZone(fromCard.getZone());
        toCard.setFlipped(fromCard.isFlipped());
        toCard.setInverted(fromCard.isInverted());
        toCard.setSideways(fromCard.isSideways());
        toCard.setBlownAway(fromCard.isBlownAway());
        toCard.setInserted(fromCard.isInserted());
        toCard.setFaceUpInReserveDeck(fromCard.isFaceUpInReserveDeck());
        toCard.setInsertCardRevealed(fromCard.isInsertCardRevealed());
        toCard.setHit(fromCard.isHit());
        toCard.setDisarmed(fromCard.isDisarmed());
        toCard.setDamaged(fromCard.isDamaged());
        toCard.setConcealed(fromCard.isConcealed());
        toCard.setCollapsed(fromCard.isCollapsed());
        toCard.setCrashed(fromCard.isCrashed());
        toCard.setIonization(fromCard.getIonization());
        toCard.setLeavingTable(fromCard.isLeavingTable());
        toCard.setGameTextCanceled(fromCard.isGameTextCanceled());
        for (String player : getSeatedPlayers())
            toCard.setLocationGameTextCanceledForPlayer(fromCard.isLocationGameTextCanceledForPlayer(player), player);
        toCard.setSuspended(fromCard.isSuspended());
        toCard.setBinaryOff(fromCard.isBinaryOff());
        toCard.setMouthClosed(fromCard.isMouthClosed());
        toCard.setUndercover(fromCard.isUndercover());
        toCard.setMissing(fromCard.isMissing());
        toCard.setCapturedStarship(fromCard.isCapturedStarship());
        toCard.setCaptiveEscort(fromCard.getEscort());
        toCard.setImprisoned(fromCard.isImprisoned());
        toCard.setFrozen(fromCard.isFrozen());
        toCard.setProbeCard(fromCard.isProbeCard());
        toCard.setHatredCard(fromCard.isHatredCard());
        toCard.setJamCard(fromCard.isJamCard());
        toCard.setEnslavedCard(fromCard.isEnslavedCard());
        toCard.setCoaxiumCard(fromCard.isCoaxiumCard());
        toCard.setLiberationCard(fromCard.isLiberationCard());
        toCard.setBluffCard(fromCard.isBluffCard());
        toCard.setCombatCard(fromCard.isCombatCard());
        toCard.setSpaceSlugBelly(fromCard.isSpaceSlugBelly());
        toCard.setMakingBombingRun(fromCard.isMakingBombingRun());
        toCard.setDejarikHologramAtHolosite(fromCard.isDejarikHologramAtHolosite());
        toCard.setPlayCardOptionId(fromCard.getPlayCardOptionId());
        toCard.setLatestInPlayForfeitValue(fromCard.getLatestInPlayForfeitValue());
        toCard.setMovementDirection(fromCard.getMovementDirection());
        toCard.setRaceDestinyForPlayer(fromCard.getRaceDestinyForPlayer());
    }

    public void clearCardStats(PhysicalCard card) {
        card.setZone(null);
        card.setFlipped(false);
        card.setInverted(false);
        card.setSideways(false);
        card.setBlownAway(false);
        card.setInserted(false);
        card.setFaceUpInReserveDeck(false);
        card.setInsertCardRevealed(false);
        card.setHit(false);
        card.setDisarmed(false);
        card.setDamaged(false);
        card.setConcealed(false);
        card.setCollapsed(false);
        card.setCrashed(false);
        card.resetIonization();
        card.setLeavingTable(false);
        card.setGameTextCanceled(false);
        for (String player : getSeatedPlayers())
            card.setLocationGameTextCanceledForPlayer(false, player);
        card.setSuspended(false);
        card.setBinaryOff(false);
        card.setMouthClosed(false);
        card.setUndercover(false);
        card.setMissing(false);
        card.setCapturedStarship(false);
        card.setCaptiveEscort(null);
        card.setImprisoned(false);
        card.setFrozen(false);
        card.setProbeCard(false);
        card.setHatredCard(false);
        card.setJamCard(false);
        card.setEnslavedCard(false);
        card.setLiberationCard(false);
        card.setBluffCard(false);
        card.setCombatCard(false);
        card.setSpaceSlugBelly(false);
        card.setMakingBombingRun(false);
        card.setDejarikHologramAtHolosite(false);
        card.setPlayCardOptionId(null);
        card.setLatestInPlayForfeitValue(0);
        card.setMovementDirection(MovementDirection.NONE);
        card.setJediTestStatus(null);
        card.setUtinniEffectStatus(null);
        card.setRaceDestinyForPlayer(null);
    }

    /**
     * Recirculates the Used Pile under the Reserved Deck for the specified player.
     * @param player the player
     */
    public void recirculate(String player) {
        List<PhysicalCard> usedPile = getZoneCards(player, Zone.USED_PILE);
        List<PhysicalCard> cardsToRecirculate = new ArrayList<PhysicalCard>(usedPile);

        // Remove cards from the bottom (so user interface is only updated once when top card is reached
        while (!usedPile.isEmpty()) {
            removeCardFromZone(usedPile.get(usedPile.size() - 1), usedPile.size() > 1, false);
        }

        // Reverse order if Used Pile was face up
        if (_usedPilesTurnedOver) {
            Collections.reverse(cardsToRecirculate);
        }

        boolean firstCard = true;
        while (!cardsToRecirculate.isEmpty()) {
            PhysicalCard card = cardsToRecirculate.get(0);

            // Add card to bottom of Reserve Deck
            addCardToZone(card, Zone.RESERVE_DECK, player, true, false, !firstCard);
            cardsToRecirculate.remove(card);
            firstCard = false;
        }
    }

    /**
     * Places the cards from a card pile on top of another card pile for the specified player.
     * @param player the player
     * @param fromPile the card pile to place on the other card pile
     * @param toPile the card pile to move the cards to
     */
    public void placeCardPileOnCardPile(String player, Zone fromPile, Zone toPile) {
        List<PhysicalCard> fromPileCards = getZoneCards(player, fromPile);
        boolean firstCard = true;
        while (!fromPileCards.isEmpty()) {
            boolean lastCard = fromPileCards.size()==1;

            // Remove bottom card of "from pile"
            PhysicalCard card = fromPileCards.get(fromPileCards.size()-1);
            removeCardsFromZone(Collections.singleton(card), !lastCard, !lastCard);
            fromPileCards = getZoneCards(player, fromPile);

            // Add card to top of "top pile"
            addCardToTopOfZone(card, toPile, player, true, !firstCard, !lastCard);
            firstCard = false;
        }
    }


    public void turnOverLostPile(String playerId, boolean upsideDown) {
        if (playerState(playerId).lostPileTurnedOver == upsideDown)
            return;
        playerState(playerId).lostPileTurnedOver = upsideDown;

        List<PhysicalCard> lostPile = _lostPiles.get(playerId);
        if (!lostPile.isEmpty()) {
            // Tell game listener to remove top card before turning over
            PhysicalCard card = lostPile.get(0);
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardsRemoved(playerId, Collections.singleton(card));

            card.setZone(Zone.LOST_PILE);
            Collections.reverse(lostPile);
            card = lostPile.get(0);
            lostPile.get(0).setZone(Zone.TOP_OF_LOST_PILE);
            _tableChangedSinceStatsSent = true;

            // Tell game listener to create top card after turning pile over
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardCreated(card, this, false);
        }
    }

    public boolean isLostPileTurnedOver(String playerId) {
        return playerState(playerId).lostPileTurnedOver;
    }

    public void turnOverUsedPiles(boolean faceUp) {
        if (_usedPilesTurnedOver == faceUp)
            return;

        _usedPilesTurnedOver = faceUp;
        for (String player : getSeatedPlayers())
            turnOverUsedPile(player);
    }

    private void turnOverUsedPile(String playerId) {

        List<PhysicalCard> usedPile = _usedPiles.get(playerId);
        if (!usedPile.isEmpty()) {
            // Tell game listener to remove top card before turning over
            PhysicalCard card = usedPile.get(0);
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardsRemoved(playerId, Collections.singleton(card));

            card.setZone(Zone.USED_PILE);
            Collections.reverse(usedPile);
            card = usedPile.get(0);
            usedPile.get(0).setZone(Zone.TOP_OF_USED_PILE);
            _tableChangedSinceStatsSent = true;

            // Tell game listener to create top card after turning pile over
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardCreated(card, this, false);
        }
    }

    public boolean isTopCardOfReserveDeckRevealed(String playerId) {
        return playerState(playerId).topOfReserveDeckTurnedOver;
    }

    public void turnOverTopCardOfReserveDeck(String playerId, boolean faceUp) {
        if (playerState(playerId).topOfReserveDeckTurnedOver == faceUp)
            return;
        playerState(playerId).topOfReserveDeckTurnedOver = faceUp;

        _tableChangedSinceStatsSent = true;
        List<PhysicalCard> reserveDeck = _reserveDecks.get(playerId);
        PhysicalCard card = reserveDeck.isEmpty() ? null : reserveDeck.get(0);
        if (card != null) {
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardTurnedOver(card, this);
        }
    }


    public boolean isCardPileFaceUp(String playerId, Zone cardPile) {
        if (cardPile == Zone.USED_PILE) {
            return isUsedPilesTurnedOver();
        }
        else if (cardPile == Zone.LOST_PILE) {
            return !isLostPileTurnedOver(playerId);
        }
        else if (cardPile == Zone.TOP_OF_RESERVE_DECK) {
            return isTopCardOfReserveDeckRevealed(playerId);
        }
        else {
            return false;
        }
    }

    public boolean isUsedPilesTurnedOver() {
        return _usedPilesTurnedOver;
    }

    public void invertCard(SwccgGame game, PhysicalCard card, boolean upsideDown) {
        if (card.isInverted()==upsideDown)
            return;

        card.setInverted(upsideDown);
        if (card.getBlueprint().getCardCategory() == CardCategory.LOCATION) {
            game.getGameState().reapplyAffectingForCard(game, card);
        }

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardRotated(card, this);
    }

    public void flipCard(SwccgGame game, PhysicalCard card, boolean toBack) {
        if (card.getZone() != Zone.STACKED && card.getZone() != Zone.STACKED_FACE_DOWN
                && card.getZone() != Zone.SIDE_OF_TABLE_NOT_IN_PLAY && card.getZone() != Zone.SIDE_OF_TABLE_FACE_DOWN_NOT_IN_PLAY
                && card.isFlipped() == toBack)
            return;

        // Update zone if needed
        if (card.getZone() == Zone.STACKED || card.getZone() == Zone.STACKED_FACE_DOWN) {
            card.setZone(toBack ? Zone.STACKED_FACE_DOWN : Zone.STACKED);
        }
        else if (card.getZone() == Zone.SIDE_OF_TABLE_NOT_IN_PLAY || card.getZone() == Zone.SIDE_OF_TABLE_FACE_DOWN_NOT_IN_PLAY) {
            card.setZone(toBack ? Zone.SIDE_OF_TABLE_FACE_DOWN_NOT_IN_PLAY : Zone.SIDE_OF_TABLE_NOT_IN_PLAY);
        }
        else {
            card.setFlipped(toBack);
        }

        game.getGameState().reapplyAffectingForCard(game, card);

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardFlipped(card, this);
    }

    public void flipBlownAwayLocations(SwccgGame game, Collection<PhysicalCard> locations) {
        for (PhysicalCard location : locations) {

            location.setBlownAway(true);
            location.setCollapsed(false);
            location.setSideways(location.getBlueprint().getCardSubtype() == CardSubtype.SITE);
            game.getGameState().stopAffecting(location);

            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardFlipped(location, this);
        }
    }

    public void turnCardSideways(SwccgGame game, PhysicalCard card, boolean restore) {
        if (card.isSideways()!=restore)
            return;

        card.setSideways(!restore);

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardRotated(card, this);
    }

    /**
     * This is much faster since it doesn't figure out the orders, etc.
     * @return the top locations
     */
    public List<PhysicalCard> getTopLocations() {
        List<PhysicalCard> topLocations = new ArrayList<PhysicalCard>();
        for (PhysicalCard physicalCard : _inPlay) {
            if (physicalCard.getZone() == Zone.LOCATIONS)
                topLocations.add(physicalCard);
        }

        return topLocations;
    }

    public List<PhysicalCard> getLocationsInOrder() {
        return _locationsLayout.getTopLocationsInOrder();
    }

    public PhysicalCard getLocationAtTopOfConvertedLocation(PhysicalCard location) {
        if (location.getZone()!=Zone.CONVERTED_LOCATIONS)
            return null;

        return _locationsLayout.getTopLocationOfConvertedLocation(location);
    }

    public List<PhysicalCard> getConvertedLocationsUnderTopLocation(PhysicalCard topLocation) {
        if (topLocation.getZone() != Zone.LOCATIONS)
            return Collections.emptyList();

        return _locationsLayout.getConvertedLocationsOfTopLocation(topLocation);
    }

    public PhysicalCard getLocationFromMovementDirection(PhysicalCard location, MovementDirection movementDirection) {
        if (movementDirection == MovementDirection.LEFT)
            return getLocationToLeftOf(location);
        else if (movementDirection == MovementDirection.RIGHT)
            return getLocationToRightOf(location);
        else
            return null;
    }

    public PhysicalCard getLocationToLeftOf(PhysicalCard location) {
        List<PhysicalCard> locationsInOrder = getLocationsInOrder();
        for (int i=1; i<locationsInOrder.size(); i++) {
            if (locationsInOrder.get(i).getCardId()==location.getCardId()) {
                return locationsInOrder.get(i-1);
            }
        }
        return null;
    }

    public PhysicalCard getLocationToRightOf(PhysicalCard location) {
        List<PhysicalCard> locationsInOrder = getLocationsInOrder();
        for (int i=0; i<locationsInOrder.size()-1; i++) {
            if (locationsInOrder.get(i).getCardId()==location.getCardId()) {
                return locationsInOrder.get(i+1);
            }
        }
        return null;
    }

    public List<PhysicalCard> getVisualRowCardsInOrder() {
        return _locationsLayout.getVisualRowCardsInOrder();
    }

    public PhysicalCard getBetweenSiteLeft(PhysicalCard card) {
        LocationGroup group = _locationsLayout.findGroupContaining(card);
        if (group == null) {
            return null;
        }
        return group.getLeftSiteOfBetweenCard(card);
    }

    public PhysicalCard getBetweenSiteRight(PhysicalCard card) {
        LocationGroup group = _locationsLayout.findGroupContaining(card);
        if (group == null) {
            return null;
        }
        PhysicalCard right = group.getRightSiteOfBetweenCard(card);
        PhysicalCard left = group.getLeftSiteOfBetweenCard(card);
        if (right == null && left != null) {
            // The card sits between two location groups
            List<PhysicalCard> locations = getLocationsInOrder();
            int index = locations.indexOf(left);
            if (index + 1 < locations.size()) {
                return locations.get(index + 1);
            }
        }
        return right;
    }

    /**
     * Between-sites cards in visual columns strictly between fromSite and toSite.
     */
    public List<PhysicalCard> getBetweenSiteCardsCrossed(PhysicalCard fromSite, PhysicalCard toSite) {
        List<PhysicalCard> crossed = new ArrayList<PhysicalCard>();
        if (fromSite == null || toSite == null) {
            return crossed;
        }
        List<PhysicalCard> visual = getVisualRowCardsInOrder();
        int i1 = -1;
        int i2 = -1;
        for (int i = 0; i < visual.size(); i++) {
            if (visual.get(i).getCardId() == fromSite.getCardId()) {
                i1 = i;
            }
            if (visual.get(i).getCardId() == toSite.getCardId()) {
                i2 = i;
            }
        }
        if (i1 < 0 || i2 < 0) {
            return crossed;
        }
        int lo = Math.min(i1, i2);
        int hi = Math.max(i1, i2);
        for (int i = lo + 1; i < hi; i++) {
            PhysicalCard card = visual.get(i);
            if (card.getZone() == Zone.BETWEEN_SITES) {
                crossed.add(card);
            }
        }
        return crossed;
    }

    /**
     * Places a non-location card in the location row between two adjacent sites.
     */
    public void addBetweenSiteCardToTable(PhysicalCard card, PhysicalCard site1, PhysicalCard site2) {
        LocationGroup group = _locationsLayout.findGroupContaining(site1);
        PhysicalCard left = leftSite(site1, site2);
        PhysicalCard right = (left.getCardId() == site1.getCardId()) ? site2 : site1;
        if (group != null && _locationsLayout.findGroupContaining(site2) != group) {
            // Adjacent sites of two location groups, such as an interior Death Star site and Docking Bay 327
            List<PhysicalCard> locations = getLocationsInOrder();
            if (locations.indexOf(right) != locations.indexOf(left) + 1) {
                throw new UnsupportedOperationException(GameUtils.getFullName(card) + " sites are not adjacent");
            }
            _locationsLayout.findGroupContaining(left).addCardAfterLastSite(card);
        }
        else if (group == null || !group.addBetweenSiteCard(left, right, card)) {
            throw new UnsupportedOperationException(GameUtils.getFullName(card) + " sites are not adjacent");
        }
        _locationsLayout.refreshLocationIndexes();
        addCardToZone(card, Zone.BETWEEN_SITES, card.getOwner());
    }

    /**
     * Moves a between-sites card already on table to between two other adjacent sites. Not a leave/move/deploy event.
     */
    public void relocateBetweenSiteCard(PhysicalCard card, PhysicalCard site1, PhysicalCard site2) {
        PhysicalCard left = leftSite(site1, site2);
        PhysicalCard right = (left.getCardId() == site1.getCardId()) ? site2 : site1;
        _locationsLayout.removeBetweenSiteCard(card);
        LocationGroup group = _locationsLayout.findGroupContaining(left);
        if (!group.addBetweenSiteCard(left, right, card)) {
            group.addCardAfterLastSite(card);
        }
        _locationsLayout.refreshLocationIndexes();
        _tableChangedSinceStatsSent = true;
        for (PhysicalCard shown : getVisualRowCardsInOrder()) {
            for (GameStateListener listener : getAllGameStateListeners()) {
                listener.cardMoved(shown, this);
            }
        }
    }

    /**
     * Gets the deployment options for deploying the specified location.
     * @param game the game
     * @param card the location
     * @param targetSystem the system the card must be deployed to
     * @param specialLocationConditions a filter for special conditions that deployed location must satisfy, or null
     * @return the list of deployment options
     */
    public List<LocationPlacement> getLocationPlacement(SwccgGame game, PhysicalCard card, String targetSystem, Filter specialLocationConditions) {
        return _locationsLayout.getPlacesToDeployLocation(game, game.getModifiersQuerying(), card, targetSystem, specialLocationConditions);
    }

    /**
     * Places the location on the table according to the specified placement.
     * @param game the game
     * @param card the location
     * @param placement the placement
     */
    public void addLocationToTable(SwccgGame game, PhysicalCard card, LocationPlacement placement) {

        if (placement.getDirection() == LocationPlacementDirection.REPLACE) {
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardsRemoved(card.getOwner(), Collections.singleton(placement.getOtherCard()));

            stopAffecting(placement.getOtherCard());
            placement.getOtherCard().setZone(Zone.CONVERTED_LOCATIONS);
            placement.getOtherCard().setWhileInPlayData(null);
            // Give new location the card ID of the converted location
            int prevCardId = placement.getOtherCard().getCardId();
            assignNewCardId(placement.getOtherCard());
            assignCardId(card, prevCardId);
            // Set whether Space Slug Belly to same as converted location
            card.setSpaceSlugBelly(placement.getOtherCard().isSpaceSlugBelly());
        }
        else {
            // Set to new card ID
            assignNewCardId(card);
        }

        // Set parent info for generic locations and non-unique starship/vehicle sites
        if (Filters.or(Filters.asteroid_sector, Filters.Big_One_Asteroid_Cave_Or_Space_Slug_Belly).accepts(game.getGameState(), game.getModifiersQuerying(), card))
            card.setSystemOrbited(placement.getParentSystem());
        else
            card.setPartOfSystem(placement.getParentSystem());
        card.setRelatedStarshipOrVehicle(placement.getParentStarshipOrVehicleCard());

        // If system, set the parsec and orbited planet
        if (card.getBlueprint().getCardSubtype() == CardSubtype.SYSTEM) {
            if (placement.getDirection() == LocationPlacementDirection.REPLACE) {
                card.setParsec(placement.getOtherCard().getParsec());
                card.setSystemOrbited(placement.getOtherCard().getSystemOrbited());
            }
            else {
                String orbitingSystem = card.getBlueprint().getDeploysOrbitingSystem();
                if (orbitingSystem != null) {
                    PhysicalCard systemOrbited = Filters.findFirstFromTopLocationsOnTable(game, Filters.and(Filters.system, Filters.title(orbitingSystem)));
                    card.setParsec(systemOrbited.getParsec());
                }
                else {
                    card.setParsec(card.getBlueprint().getParsec());
                }
                card.setSystemOrbited(orbitingSystem);
            }
        }

        // Add location to the layout map
        _locationsLayout.deployLocationToLayout(game, game.getModifiersQuerying(), card, placement, false);
        _locationsLayout.refreshLocationIndexes();
        card.setZone(Zone.LOCATIONS);

        // Add card to "in play"
        List<PhysicalCard> zoneCards = getZoneCards(card.getZoneOwner(), Zone.LOCATIONS);
        zoneCards.add(card);

        if (placement.getDirection() == LocationPlacementDirection.REPLACE) {
            List<PhysicalCard> attachedCardList = getAttachedCards(placement.getOtherCard(), true);
            List<PhysicalCard> stackedCardList = getStackedCards(placement.getOtherCard());
            List<PhysicalCard> atLocationCardList = getCardsAtLocation(placement.getOtherCard());

            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardReplaced(card, this);

            // Transfer attached cards to the converted location
            for (PhysicalCard attachedCard : attachedCardList) {
                moveCardToAttached(attachedCard, card);
            }

            // Transfer stacked cards to the converted location
            for (PhysicalCard stackedCard : stackedCardList) {
                stackedCard.stackOn(card, stackedCard.isStackedAsInactive(), stackedCard.isStackedAsViaJediTest5());
            }
            returnOpponentsBluffCards(card, stackedCardList);

            // Update cards at location to the converted location
            for (PhysicalCard cardAtLocation : atLocationCardList) {
                cardAtLocation.atLocation(card);
            }
        }
        else {
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardCreated(card, this, false);
        }

        startAffecting(_game, card);
    }

    /**
     * Temporarily places the location on the table (but not shown in the User Interface) according to the specified placement,
     * checks if the location fulfills special conditions, and then removes the location from the table. This is needed,
     * for example, when checking if a location can be deployed as a battleground, since it needs to be checked if the
     * location would be a battleground when it is actually on the table.
     * @param game the game
     * @param card the location
     * @param placement the placement
     */
    public boolean checkLocationConditionsWithLocationAddedToTable(SwccgGame game, PhysicalCard card, LocationPlacement placement, Filter specialLocationConditions) {
        // Remember things about the locations
        int originalCardId = card.getCardId();
        Zone originalZone = card.getZone();
        String originalPartOfSystem = card.getPartOfSystem();
        String originalSystemOrbited = card.getSystemOrbited();
        PhysicalCard otherCard = placement.getOtherCard();
        int otherCardPrevCardId = otherCard != null ? otherCard.getCardId() : -1;
        WhileInPlayData otherCardWhileInPlayData = null;

        // Temp values (do not increment id counters)
        int nextCardId = _nextCardId + 1;

        if (placement.getDirection() == LocationPlacementDirection.REPLACE && otherCard != null) {
            stopAffecting(otherCard);
            otherCard.setZone(Zone.CONVERTED_LOCATIONS);
            otherCardWhileInPlayData = otherCard.getWhileInPlayData();
            otherCard.setWhileInPlayData(null);
            // Give new location the card ID of the converted location
            assignCardId(placement.getOtherCard(), nextCardId);
            assignCardId(card, otherCardPrevCardId);
            // Set whether Space Slug Belly to same as converted location
            card.setSpaceSlugBelly(otherCard.isSpaceSlugBelly());
        }
        else {
            // Set to new location id
            assignCardId(card, nextCardId);
        }

        // Set parent info for generic locations and non-unique starship/vehicle sites
        if (Filters.or(Filters.asteroid_sector, Filters.Big_One_Asteroid_Cave_Or_Space_Slug_Belly).accepts(game.getGameState(), game.getModifiersQuerying(), card))
            card.setSystemOrbited(placement.getParentSystem());
        else
            card.setPartOfSystem(placement.getParentSystem());
        card.setRelatedStarshipOrVehicle(placement.getParentStarshipOrVehicleCard());

        // If system, set the parsec and orbited planet
        if (card.getBlueprint().getCardSubtype() == CardSubtype.SYSTEM) {
            if (placement.getDirection() == LocationPlacementDirection.REPLACE && otherCard != null) {
                card.setParsec(otherCard.getParsec());
                card.setSystemOrbited(otherCard.getSystemOrbited());
            }
            else {
                String orbitingSystem = card.getBlueprint().getDeploysOrbitingSystem();
                if (orbitingSystem != null) {
                    PhysicalCard systemOrbited = Filters.findFirstFromTopLocationsOnTable(game, Filters.and(Filters.system, Filters.title(orbitingSystem)));
                    card.setParsec(systemOrbited.getParsec());
                }
                else {
                    card.setParsec(card.getBlueprint().getParsec());
                }
                card.setSystemOrbited(orbitingSystem);
            }
        }

        // Add location to the layout map
        _locationsLayout.deployLocationToLayout(game, game.getModifiersQuerying(), card, placement, true);
        _locationsLayout.refreshLocationIndexes();
        card.setZone(Zone.LOCATIONS);

        // Add card to "in play". (It is not removed from original zone cards list, so we do not need to try to put it back in the same place.)
        boolean addedToInPlayZone = false;
        List<PhysicalCard> zoneCards = getZoneCards(card.getZoneOwner(), Zone.LOCATIONS);
        if (!zoneCards.contains(card)) {
            zoneCards.add(card);
            addedToInPlayZone = true;
        }

        if (placement.getDirection() == LocationPlacementDirection.REPLACE) {
            List<PhysicalCard> attachedCardList = getAttachedCards(otherCard, true);
            List<PhysicalCard> stackedCardList = getStackedCards(otherCard);
            List<PhysicalCard> atLocationCardList = getCardsAtLocation(otherCard);

            // Transfer attached cards to the converted location
            for (PhysicalCard attachedCard : attachedCardList) {
                attachedCard.atLocation(null);
                attachedCard.setZone(Zone.ATTACHED);
                attachedCard.attachTo(card, false, false, false, false, false);
                attachedCard.stackOn(null, false, false);
                attachedCard.setZoneOwner(card.getZoneOwner());
            }

            // Transfer stacked cards to the converted location
            for (PhysicalCard stackedCard : stackedCardList) {
                stackedCard.stackOn(card, stackedCard.isStackedAsInactive(), stackedCard.isStackedAsViaJediTest5());
            }

            // Update cards at location to the converted location
            for (PhysicalCard cardAtLocation : atLocationCardList) {
                cardAtLocation.atLocation(card);
            }
        }

        startAffecting(_game, card);

        // Check if the location fulfills the special conditions
        boolean retVal = specialLocationConditions.accepts(game, card);

        // Put everything back the way it was
        stopAffecting(card);
        assignCardId(card, originalCardId);
        card.setLocationZoneIndex(0);
        if (placement.getDirection() == LocationPlacementDirection.REPLACE && otherCard != null) {
            _allCards.remove(otherCard.getCardId());
            assignCardId(otherCard, otherCardPrevCardId);
            otherCard.setZone(Zone.LOCATIONS);
            otherCard.setWhileInPlayData(otherCardWhileInPlayData);
        }
        if (card.getBlueprint().getCardSubtype() == CardSubtype.SYSTEM) {
            card.setParsec(card.getBlueprint().getParsec());
        }
        card.setPartOfSystem(originalPartOfSystem);
        card.setSystemOrbited(originalSystemOrbited);

        // Remove the location from the layout
        _locationsLayout.removeLocationFromLayout(game, game.getModifiersQuerying(), card, true);
        _locationsLayout.refreshLocationIndexes();
        card.setZone(originalZone);
        if (addedToInPlayZone) {
            zoneCards.remove(card);
        }

        if (placement.getDirection() == LocationPlacementDirection.REPLACE && otherCard != null) {
            List<PhysicalCard> attachedCardList = getAttachedCards(card, true);
            List<PhysicalCard> stackedCardList = getStackedCards(card);
            List<PhysicalCard> atLocationCardList = getCardsAtLocation(card);

            // Transfer attached cards to the converted location
            for (PhysicalCard attachedCard : attachedCardList) {
                attachedCard.atLocation(null);
                attachedCard.setZone(Zone.ATTACHED);
                attachedCard.attachTo(otherCard, false, false, false, false, false);
                attachedCard.stackOn(null, false, false);
                attachedCard.setZoneOwner(otherCard.getZoneOwner());
            }

            // Transfer stacked cards to the converted location
            for (PhysicalCard stackedCard : stackedCardList) {
                stackedCard.stackOn(otherCard, stackedCard.isStackedAsInactive(), stackedCard.isStackedAsViaJediTest5());
            }

            // Update cards at location to the converted location
            for (PhysicalCard cardAtLocation : atLocationCardList) {
                cardAtLocation.atLocation(otherCard);
            }
            startAffecting(_game, otherCard);
        }

        return retVal;
    }

    /**
     * Removes the location indexes from the table. This is for when locations (and all cards at those locations) are actually
     * removed from the table. Example: When a planet is 'blown away' related sites, etc. are completely removed from the table.
     * @param locationIndexes the location indexes to lose from table
     */
    private void removeLocationIndexesFromTable(Set<Integer> locationIndexes) {
        if (locationIndexes.isEmpty())
            return;

        // Updates the location indexes and removes any empty starship/vehicle layouts in the location layout now that
        // locations were removed.
        _locationsLayout.removeEmptyStarshipOrVehicleLayouts();

        // Tell the user interface to remove the specified location indexes (in descending order), which should not
        // contain any cards at this point.
        for (GameStateListener listener : getAllGameStateListeners())
            listener.locationsRemoved(locationIndexes);
    }

    public void addCardToZone(PhysicalCard card, Zone zone, String zoneOwner) {
        addCardToZone(card, zone, zoneOwner, false, false, false, false, null);
    }

    public void addCardToZone(PhysicalCard card, Zone zone, String zoneOwner, boolean skipListenerUpdateOnRemove, boolean skipListenerUpdateOnAdd) {
        addCardToZone(card, zone, zoneOwner, false, false, skipListenerUpdateOnRemove, skipListenerUpdateOnAdd, null);
    }

    public void addCardToZone(PhysicalCard card, Zone zone, String zoneOwner, boolean skipNewCardId, boolean skipListenerUpdateOnRemove, boolean skipListenerUpdateOnAdd) {
        addCardToZone(card, zone, zoneOwner, skipNewCardId, false, skipListenerUpdateOnRemove, skipListenerUpdateOnAdd, null);
    }

    public void addCardToSpecificPositionInZone(PhysicalCard card, Zone zone, String zoneOwner, Integer indexOf) {
        addCardToZone(card, zone, zoneOwner, false, indexOf == 0, false, false, indexOf);
    }

    public void addCardToTopOfZone(PhysicalCard card, Zone zone, String zoneOwner) {
        addCardToZone(card, zone, zoneOwner, false, true, false, false, null);
    }

    public void addCardToTopOfZone(PhysicalCard card, Zone zone, String zoneOwner, boolean skipNewCardId, boolean skipListenerUpdateOnRemove, boolean skipListenerUpdateOnAdd) {
        addCardToZone(card, zone, zoneOwner, skipNewCardId, true, skipListenerUpdateOnRemove, skipListenerUpdateOnAdd, null);
    }

    private void addCardToZone(PhysicalCard card, Zone zone, String zoneOwner, boolean skipNewCardId, boolean top, boolean skipListenerUpdateOnRemove, boolean skipListenerUpdateOnAdd, Integer indexOf) {
        // Cards that come back later (race destinies, cards stacked on a location) have no pile or hand of an absent player to go to
        if ((zone == Zone.HAND || zone == Zone.RESERVE_DECK || zone == Zone.FORCE_PILE || zone == Zone.USED_PILE) && isOut(zoneOwner) && !_seatsInPlay.isLeaving(zoneOwner))
            zone = Zone.LOST_PILE;
        if (!zone.isInPlay() && !card.isInserted() && zone != Zone.VOID) {
            card.setWhileInPlayData(null);
            card.clearTargetedCards();
        }
        if (zone != Zone.VOID && !skipNewCardId) {
            assignNewCardId(card);
        }

        List<PhysicalCard> zoneCards = getZoneCards(zoneOwner, zone);
        Zone cardZone = zone;
        Zone topZone = GameUtils.getZoneTopFromZone(zone);
        boolean skipCreateCard = false;

        // Special case for top of each pile
        if (zone != topZone) {
            if (zoneCards.isEmpty()) {
                cardZone = topZone;
            }
            else if (top) {
                if (!skipListenerUpdateOnRemove || !isSkipListenerUpdateAllowed()) {
                    // Tell listener about card that is no longer "top of pile"
                    for (GameStateListener listener : getAllGameStateListeners())
                        listener.cardsRemoved(null, Collections.singleton(zoneCards.get(0)));
                }

                zoneCards.get(0).setZone(zone);
                cardZone = topZone;
            }
            else {
                skipCreateCard = true;
            }
        }

        if (top)
            zoneCards.add(0, card);
        else if (indexOf != null)
            zoneCards.add(indexOf, card);
        else
            zoneCards.add(card);

        if (card.getZone() != null) {
            throw new UnsupportedOperationException(GameUtils.getFullName(card) + " was in " + card.getZone() + " when tried to add to " + zone);
        }

        card.setZone(cardZone);
        card.setZoneOwner(zoneOwner);

        _tableChangedSinceStatsSent = true;

        if (!skipCreateCard && (!skipListenerUpdateOnAdd || !isSkipListenerUpdateAllowed())) {
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardCreated(card, this, false);
        }

        // If the card is now "in play", "inserted", "stacked", or "out of play" then turn on its "while active in play", "while stacked" or "while out of play" modifiers.
        if (zone.isInPlay() || card.isInserted() || card.getZone() == Zone.STACKED || card.getZone() == Zone.OUT_OF_PLAY) {
            startAffecting(_game, card);
        }
    }

    /**
     * Replaces a character on table with another character, placing the replaced character in Lost Pile.
     * This is used for character persona replacement.
     * @param oldCard the old card
     * @param newCard the new card
     * @return cards to place in Lost Pile
     */
    public Collection<PhysicalCard> replaceCharacterOnTable(PhysicalCard oldCard, PhysicalCard newCard) {
        List<PhysicalCard> cardsToPlaceInLostPile = new ArrayList<PhysicalCard>();
        int prevCardId = oldCard.getCardId();
        String newOwner = newCard.getOwner();
        boolean isConversion = !oldCard.getOwner().equals(newOwner);

        // Remove new card from zone
        removeCardFromZone(newCard);

        // Put the card were the old card was
        copyCardStats(oldCard, newCard);
        if (isConversion) {
            newCard.atLocation(_game.getModifiersQuerying().getLocationThatCardIsAt(this, oldCard));
            newCard.setZone(Zone.AT_LOCATION);
            newCard.setZoneOwner(newOwner);
        }
        else {
            newCard.setZoneOwner(oldCard.getZoneOwner());
            newCard.atLocation(oldCard.getAtLocation());
            newCard.attachTo(oldCard.getAttachedTo(), oldCard.isPilotOf(), oldCard.isPassengerOf(), oldCard.isInCargoHoldAsVehicle(), oldCard.isInCargoHoldAsStarfighterOrTIE(), oldCard.isInCargoHoldAsCapitalStarship());
        }

        // If character only deploys as undercover spy, set it as undercover
        if (newCard.getBlueprint().isOnlyDeploysAsUndercoverSpy(_game, newCard)) {
            newCard.setZone(Zone.AT_LOCATION);
            newCard.setZoneOwner(_game.getOpponent(newOwner));
            newCard.setUndercover(true);
        }

        // Remove old card from zone
        cardsToPlaceInLostPile.add(oldCard);
        removeCardFromZone(oldCard);
        addCardToTopOfZone(oldCard, Zone.VOID, oldCard.getOwner());
        assignNewCardId(oldCard);

        // Give new card the card ID of the replaced card
        assignCardId(newCard, prevCardId);

        // Add new card to zone
        getZoneCards(newCard.getZoneOwner(), newCard.getZone()).add(newCard);

        List<PhysicalCard> attachedCardList = getAttachedCards(oldCard, true);
        List<PhysicalCard> captivesCardList = getCaptivesOfEscort(oldCard);
        List<PhysicalCard> stackedCardList = getStackedCards(oldCard);

        for (GameStateListener listener : getAllGameStateListeners())
            listener.cardReplaced(newCard, this);

        // Transfer attached cards to the new card (if allowed)
        for (PhysicalCard attachedCard : attachedCardList) {
            if (attachedCard.getBlueprint().getValidTransferDuringCharacterReplacementTargetFilter(_game, attachedCard).accepts(_game, newCard)) {
                //Only change owners if the persona replacement is a conversion
                if (isConversion) {
                    attachedCard.setOwner(newOwner);
                }
                moveCardToAttached(attachedCard, newCard);
            }
            else {
                cardsToPlaceInLostPile.add(attachedCard);
                removeCardFromZone(attachedCard);
                addCardToTopOfZone(attachedCard, Zone.VOID, attachedCard.getOwner());
            }
        }

        // Transfer captive cards to the new card (if allowed)
        for (PhysicalCard captiveCard : captivesCardList) {
            captiveCard.setCaptiveEscort(newCard);
        }

        // Transfer stacked cards to the new card
        for (PhysicalCard stackedCard : stackedCardList) {
            stackedCard.setOwner(newOwner);
            stackedCard.stackOn(newCard, stackedCard.isStackedAsInactive(), stackedCard.isStackedAsViaJediTest5());
        }

        startAffecting(_game, newCard);
        for (PhysicalCard attachedCard : getAttachedCards(newCard, true)) {
            reapplyAffectingForCard(_game, attachedCard);
        }

        return cardsToPlaceInLostPile;
    }

    public Collection<PhysicalCard> crossOverCharacterOnTable(PhysicalCard character) {
        return crossOverCharacterOnTable(character, getOpponent(character.getOwner()));
    }

    /**
     * Crosses over a character on table.
     * @param character the character
     * @param newOwner the player who has it from now on
     * @return cards to place in Lost Pile
     */
    public Collection<PhysicalCard> crossOverCharacterOnTable(PhysicalCard character, String newOwner) {
        List<PhysicalCard> cardsToPlaceInLostPile = new ArrayList<PhysicalCard>();

        String oldOwner = character.getOwner();
        character.setOwner(newOwner);
        character.setZoneOwner(newOwner);
        character.setCrossedOver(true);
        moveCardToLocation(character, _game.getModifiersQuerying().getLocationThatCardIsAt(this, character));

        List<PhysicalCard> attachedCardList = getAttachedCards(character, true);
        List<PhysicalCard> stackedCardList = getStackedCards(character);

        // Change owner of attached cards (if allowed)
        for (PhysicalCard attachedCard : attachedCardList) {
            if (attachedCard.getBlueprint().getValidTargetFilterToRemainAttachedToAfterCrossingOver(_game, attachedCard).accepts(_game, character)) {
                attachedCard.setOwner(newOwner);
            }
            else {
                cardsToPlaceInLostPile.add(attachedCard);
                removeCardFromZone(attachedCard);
                addCardToTopOfZone(attachedCard, Zone.VOID, attachedCard.getOwner());
            }
        }

        // Change owner of stacked cards
        for (PhysicalCard stackedCard : stackedCardList) {
            stackedCard.setOwner(newOwner);
            stackedCard.setZoneOwner(newOwner);
        }

        // Change owner and move jedi tests
        Collection<PhysicalCard> jediTestsToMove = Filters.filterAllOnTable(_game, Filters.and(Filters.jediTestTargetingApprentice(Filters.sameCardId(character)), Filters.zoneOfPlayer(Zone.SIDE_OF_TABLE, oldOwner)));
        for (PhysicalCard jediTestToMove : jediTestsToMove) {
            jediTestToMove.setOwner(newOwner);
            relocateCardToSideOfTable(jediTestToMove, newOwner);
        }

        reapplyAffectingForCard(_game, character);
        for (PhysicalCard attachedCard : getAttachedCards(character, true)) {
            reapplyAffectingForCard(_game, attachedCard);
        }
        for (PhysicalCard jediTestToMove : jediTestsToMove) {
            reapplyAffectingForCard(_game, jediTestToMove);
        }

        return cardsToPlaceInLostPile;
    }

    // Call listeners so the card is now shown in the battle group
    public void addCardToBattleGroup(PhysicalCard card) {
        if (isDuringBattle()) {
            for (GameStateListener listener : getAllGameStateListeners()) {
                listener.addToBattle(card, this);
            }
        }
    }

    // Call listeners so the card is now shown not in the battle group
    public void removeCardFromBattleGroup(PhysicalCard card) {
        if (isDuringBattle()) {
            for (GameStateListener listener : getAllGameStateListeners()) {
                listener.removeFromBattle(card, this);
            }
        }
    }

    public void assignNewCardId(PhysicalCard card) {
        int newCardId = nextCardId();
        card.setCardId(newCardId);
        _allCards.put(newCardId, card);
        assignAdditionalCardIds(card, Collections.<Integer>emptyList());
    }

    public void assignCardId(PhysicalCard card, int newCardId) {
        card.setCardId(newCardId);
        _allCards.put(newCardId, card);
        assignAdditionalCardIds(card, Collections.<Integer>emptyList());
    }

    public void assignAdditionalCardIds(PhysicalCard card, List<Integer> additionalCardIds) {
        card.setAdditionalCardIds(additionalCardIds);
        for (Integer additionalCardId : additionalCardIds) {
            _allCards.put(additionalCardId, card);
        }
    }

    /**
     * This method will iterate through each of the cards that are "in play" (regardless of card state) right now.
     * Optionally 'insert' cards and/or converted locations can be included in the search.
     * This is primarily used to look for cards on the table.
     *
     * @param physicalCardVisitor the card visitor
     * @param includeInactiveStackedCards true if 'inactive' stacked cards are included, otherwise false
     * @param includeInsertCards true if 'insert' cards are included, otherwise false
     * @param includeConvertedLocations true if converted locations are included, otherwise false
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateAllCardsOnTable(PhysicalCardVisitor physicalCardVisitor, boolean includeInactiveStackedCards, boolean includeInsertCards, boolean includeConvertedLocations) {
        for (PhysicalCard physicalCard : _inPlay) {
            if (includeConvertedLocations || physicalCard.getZone() != Zone.CONVERTED_LOCATIONS) {
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
            }
        }

        // Include "stacked" cards that are inactive state
        if (includeInactiveStackedCards) {
            for (List<PhysicalCard> stacked : _stacked.values()) {
                for (PhysicalCard physicalCard : stacked) {
                    if (physicalCard.isStackedAsInactive()) {
                        if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                            return true;
                    }
                }
            }
        }

        // Include "insert" cards in Reserve Decks
        if (includeInsertCards) {
            for (List<PhysicalCard> reserveDeck : _reserveDecks.values()) {
                for (PhysicalCard physicalCard : reserveDeck) {
                    if (physicalCard.isInserted())
                        if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                            return true;
                }
            }
        }

        return false;
    }

    /**
     * This method will iterate through each of the locations that are "on table" right now. Either top locations or
     * converted locations can be included in the search.
     * Note: Cards in the "in play" zone that have not completed deployment are not considered "in play".
     * This is primarily used to look for locations on the table.
     *
     * @param physicalCardVisitor the card visitor
     * @param convertedLocations true if converted locations are searched, false if top locations are searched
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateLocationsOnTable(PhysicalCardVisitor physicalCardVisitor, boolean convertedLocations) {
        for (PhysicalCard physicalCard : _inPlay) {
            if ((!convertedLocations && physicalCard.getZone() == Zone.LOCATIONS)
                        || (convertedLocations && physicalCard.getZone() == Zone.CONVERTED_LOCATIONS)) {
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
            }
        }

        return false;
    }

    /**
     * This method will iterate through each of the cards that are considered "active" right now.
     * This is primarily used to look if particular cards can be spotted on the table.
     *
     * @param physicalCardVisitor the card visitor
     * @param modifiersQuerying the modifiers querying
     * @param source the card performing the search, or null if the game itself is performing the search
     * @param spotOverrides the spot overrides to determine which "inactive" cards can also be seen
     * @param targetFiltersMap map of targeting reason to filter
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateActiveCards(PhysicalCardVisitor physicalCardVisitor, ModifiersQuerying modifiersQuerying, PhysicalCard source,
                                      Map<InactiveReason, Boolean> spotOverrides, Map<TargetingReason, Filterable> targetFiltersMap) {
        boolean includeExcludedFromBattle = false;
        boolean includeUndercover = false;
        boolean includeCaptives = false;
        boolean includeMissing = false;
        boolean includeConcealed = false;
        boolean includeSuspended = false;
        boolean includeLocalTroubleNonParticipant = false;

        // If any spotOverrides were supplied, then apply them
        if (spotOverrides != null) {
            if (spotOverrides.get(InactiveReason.EXCLUDED_FROM_BATTLE) != null) {
                includeExcludedFromBattle = spotOverrides.get(InactiveReason.EXCLUDED_FROM_BATTLE);
            }
            if (spotOverrides.get(InactiveReason.LOCAL_TROUBLE_NON_PARTICIPANT) != null) {
                includeLocalTroubleNonParticipant = spotOverrides.get(InactiveReason.LOCAL_TROUBLE_NON_PARTICIPANT);
            }
            if (spotOverrides.get(InactiveReason.UNDERCOVER) != null) {
                includeUndercover = spotOverrides.get(InactiveReason.UNDERCOVER);
            }
            if (spotOverrides.get(InactiveReason.CAPTIVE) != null) {
                includeCaptives = spotOverrides.get(InactiveReason.CAPTIVE);
            }
            if (spotOverrides.get(InactiveReason.MISSING) != null) {
                includeMissing = spotOverrides.get(InactiveReason.MISSING);
            }
            if (spotOverrides.get(InactiveReason.CONCEALED) != null) {
                includeConcealed = spotOverrides.get(InactiveReason.CONCEALED);
            }
            if (spotOverrides.get(InactiveReason.SUSPENDED) != null) {
                includeSuspended = spotOverrides.get(InactiveReason.SUSPENDED);
            }
        }

        for (PhysicalCard physicalCard : _inPlay) {

            // Special rule:
            // For 'undercover' if source card of an Interrupt or if targeting reason is "to be dueled, hit, or lost (include 'choked');
            // if during a battle (by checking "isBattleStarted", which checks that initial battle participants have been added),
            // then 'undercover' cards cannot be spotted, otherwise they can be spotted
            boolean includeUndercoverForThisCard = includeUndercover;
            if ((source != null && source.getBlueprint().getCardCategory() == CardCategory.INTERRUPT)
                    || (targetFiltersMap != null && targetFiltersMap.get(TargetingReason.TO_BE_DUELED) != null && Filters.and(targetFiltersMap.get(TargetingReason.TO_BE_DUELED)).accepts(this, modifiersQuerying, physicalCard))
                    || (targetFiltersMap != null && targetFiltersMap.get(TargetingReason.TO_BE_HIT) != null && Filters.and(targetFiltersMap.get(TargetingReason.TO_BE_HIT)).accepts(this, modifiersQuerying, physicalCard))
                    || (targetFiltersMap != null && targetFiltersMap.get(TargetingReason.TO_BE_CHOKED) != null && Filters.and(targetFiltersMap.get(TargetingReason.TO_BE_CHOKED)).accepts(this, modifiersQuerying, physicalCard))
                    || (targetFiltersMap != null && targetFiltersMap.get(TargetingReason.TO_BE_LOST) != null && Filters.and(targetFiltersMap.get(TargetingReason.TO_BE_LOST)).accepts(this, modifiersQuerying, physicalCard))) {
                includeUndercoverForThisCard = !_game.getGameState().isBattleStarted();
            }

            // Special rule:
            // For 'undercover' if source card is owner's card and targeting reason includes TO_BE_DEPLOYED_ON,
            // then 'undercover' cards can be spotted.
            if (source != null
                    && targetFiltersMap != null && targetFiltersMap.get(TargetingReason.TO_BE_DEPLOYED_ON) != null && Filters.and(targetFiltersMap.get(TargetingReason.TO_BE_DEPLOYED_ON)).accepts(this, modifiersQuerying, physicalCard)
                    && Filters.owner(physicalCard.getOwner()).accepts(this, modifiersQuerying, source)) {
                includeUndercoverForThisCard = true;
            }

            // Special rule:
            // If a character weapon, or a device that may deploy on (or be carried by) a character, is being targeted
            // "to be stolen", include it even if the holder cannot use it. Other devices may not be stolen (AR, Stealing).
            boolean includeWeaponsAndDevicesForStealingForThisCard = false;
            CardCategory spottedCategory = physicalCard.getBlueprint().getCardCategory();
            PhysicalCard spottedAttachedTo = physicalCard.getAttachedTo();
            boolean characterDevice = spottedCategory == CardCategory.DEVICE
                    && (physicalCard.getBlueprint().hasKeyword(Keyword.DEPLOYS_ON_CHARACTERS)
                    || (spottedAttachedTo != null && spottedAttachedTo.getBlueprint().getCardCategory() == CardCategory.CHARACTER));
            if (((spottedCategory == CardCategory.WEAPON && physicalCard.getBlueprint().getCardSubtype() == CardSubtype.CHARACTER)
                    || characterDevice)
                    && targetFiltersMap != null && (targetFiltersMap.get(TargetingReason.TO_BE_STOLEN) != null && Filters.and(targetFiltersMap.get(TargetingReason.TO_BE_STOLEN)).accepts(this, modifiersQuerying, physicalCard))) {
                includeWeaponsAndDevicesForStealingForThisCard = true;
            }

            //Captive Fury requires that the targeted captives be treated as active for most purposes
            boolean treatCaptiveAsActive = false;
            if(includeCaptives || modifiersQuerying.captiveMayParticipateInBattle(_game.getGameState(), physicalCard)) {
                treatCaptiveAsActive = true;
            }

            // Check if the card can be spotted as "active" and include it if it can be.
            if (isCardInPlayActive(physicalCard, includeExcludedFromBattle, includeUndercoverForThisCard, treatCaptiveAsActive,
                    includeConcealed, includeWeaponsAndDevicesForStealingForThisCard, includeMissing, false, includeSuspended, includeLocalTroubleNonParticipant)) {
                if (physicalCardVisitor.visitPhysicalCard(physicalCard)) {
                    return true;
                }
            }

        }

        // Frozen Assets on a Frozen Pile is Active like an Effect on table (it may be targeted, e.g. by Alter).
        for (String playerId : getSeatedPlayers()) {
            List<PhysicalCard> frozenPile = playerId != null ? _frozenPiles.get(playerId) : null;
            if (frozenPile != null) {
                for (PhysicalCard frozenCard : new ArrayList<PhysicalCard>(frozenPile)) {
                    if (isFrozenAssets(frozenCard) && physicalCardVisitor.visitPhysicalCard(frozenCard)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * This method will iterate through each of the stacked on other cards right now.
     * This is primarily used to look for stacked cards.
     *
     * @param physicalCardVisitor the card visitor
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateStackedCards(PhysicalCardVisitor physicalCardVisitor) {
        for (List<PhysicalCard> stacked : _stacked.values()) {
            for (PhysicalCard physicalCard : stacked) {
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
            }
        }

        return false;
    }

    /**
     * This method will iterate through each of the 'insert' cards right now.
     * This is primarily used to look for 'insert' cards.
     *
     * @param physicalCardVisitor the card visitor
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateInsertCards(PhysicalCardVisitor physicalCardVisitor) {
        // Include "insert" cards in Reserve decks and Force piles
        for (List<PhysicalCard> reserveDeck : _reserveDecks.values()) {
            for (PhysicalCard physicalCard : reserveDeck) {
                if (physicalCard.isInserted())
                    if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                        return true;
            }
        }

        return false;
    }

    /**
     * This method will iterate through each of the cards that may contain an action that is required to be performed right now.
     * This includes cards in the following states:
     * 1) Any "active" cards in play.
     * 2) Any Undercover spies in play.
     * 3) Any "insert" cards inserted in Reserve Decks.
     *
     * @param physicalCardVisitor the card visitor
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateCardsWithRequiredActions(PhysicalCardVisitor physicalCardVisitor) {
        for (PhysicalCard physicalCard : _inPlay) {
            if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                return true;
        }


        //need to visit stacked cards for Communing
        for (String player : getSeatedPlayers()) {
            for (PhysicalCard physicalCard : _stacked.get(player)) {
                if (physicalCard.getZone() == Zone.STACKED
                        && physicalCard.getBlueprint().getCardCategory() != CardCategory.INTERRUPT
                        && physicalCard.getBlueprint().getCardCategory() != CardCategory.LOCATION
                        && physicalCard.getBlueprint().getCardCategory() != CardCategory.EPIC_EVENT) {
                    if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                        return true;
                }
            }
        }

        // Include "insert" cards and face-up Reserve tops on top of reserve decks
        for (PhysicalCard topOfReserveDeck : getTopCardsOfReserveDecks()) {
            if (topOfReserveDeck.isInserted() || topOfReserveDeck.isFaceUpInReserveDeck())
                if (physicalCardVisitor.visitPhysicalCard(topOfReserveDeck))
                    return true;
        }

        // Frozen Assets is Active on Frozen Pile (not in _inPlay). Visit it so thaw / end-of-turn lose can fire.
        for (String player : getSeatedPlayers()) {
            for (PhysicalCard frozenCard : getFrozenPile(player)) {
                if (isFrozenAssets(frozenCard) && physicalCardVisitor.visitPhysicalCard(frozenCard))
                    return true;
            }
        }

        return false;
    }

    /**
     * This method will iterate through each of the 'outside of deck' cards that may contain an action that is required
     * to be performed right now.
     *
     * @param physicalCardVisitor the card visitor
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateOutsideOfDeckCardsWithRequiredActions(PhysicalCardVisitor physicalCardVisitor) {
        for (List<PhysicalCard> outsideOfDeckCards : _outsideOfDecks.values()) {
            for (PhysicalCard physicalCard : outsideOfDeckCards) {
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
            }
        }

        return false;
    }

    /**
     * This method will iterate through each of the cards that may contain a card pile action that the player may optionally perform right now.
     * This includes cards in the following states:
     * 1) The top card of player's Reserve Deck (for the purpose of activating a Force by clicking on that card,
     *    or for downloading a battleground if the rule is being used).
     * 2) The top card of player's Force Pile (for the purpose of drawing a card by clicking on that card).
     *
     * @param physicalCardVisitor the card visitor
     * @param playerId the player
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateCardsWithCardPileActions(PhysicalCardVisitor physicalCardVisitor, String playerId) {
        if (getCurrentPlayerId().equals(playerId)) {
            PhysicalCard topOfReserveDeck = getTopOfReserveDeck(playerId);
            if (topOfReserveDeck != null) {

                // During the player's activate phase, the player may click on the top card of Reserve Deck to activate a Force.
                if (getCurrentPhase() == Phase.ACTIVATE) {
                    if (physicalCardVisitor.visitPhysicalCard(topOfReserveDeck))
                        return true;
                }

                // During the player's deploy phase, the player may click on the top card of Reserve Deck to download a
                // battleground in games where the rule is in use.
                if (_game.getFormat().hasDownloadBattlegroundRule()) {
                    if (getCurrentPhase() == Phase.DEPLOY) {
                        if (physicalCardVisitor.visitPhysicalCard(topOfReserveDeck))
                            return true;
                    }
                }
            }
            PhysicalCard topOfForcePile = getTopOfForcePile(playerId);
            if (topOfForcePile != null) {

                // During the player's draw phase, the player may click on the top card of Force Pile to draw a card.
                if (getCurrentPhase() == Phase.DRAW) {
                    if (physicalCardVisitor.visitPhysicalCard(topOfForcePile))
                        return true;
                }
            }
        }

        // Check for top level actions from the top card of Lost Pile (unless it is face down)
        PhysicalCard topOfLostPile = getTopOfLostPile(playerId);
        if (topOfLostPile != null
                && !_game.getModifiersQuerying().hasFlagActive(this, ModifierFlag.LOST_PILE_FACE_DOWN, playerId)) {
            if (physicalCardVisitor.visitPhysicalCard(topOfLostPile))
                return true;
        }
        return false;
    }

    /**
     * This method will iterate through each of the cards that may contain an action that the player may optionally perform right now.
     * This includes cards in the following states:
     * 1) Any "active" cards in play either owned by player or locations.
     * 2) Any Undercover spies in play owned by player.
     * 3) Any cards in the player's hand. (For "optionalActions" but not for "optionalTriggers")
     *
     * @param physicalCardVisitor the card visitor
     * @param playerId the player
     * @param includeInHand true if cards in hand are included, otherwise false
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateCardsWithOptionalActions(PhysicalCardVisitor physicalCardVisitor, String playerId, boolean includeInHand) {
        // The player may use the "active" card in play if the player owns the card
        // or if the card is a location.
        for (PhysicalCard physicalCard : _inPlay) {
            if ((physicalCard.getOwner().equals(playerId) || physicalCard.getZone() == Zone.LOCATIONS)
                    && physicalCard.getZone().isInPlay())
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
        }
        if (includeInHand) {
            // The player may use any cards in hand.
            for (PhysicalCard physicalCard : _hands.get(playerId)) {
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
            }
/*
            // Visit stacked cards to check for any actions, either whileStacked actions or any stacked cards that may deploy "as if from hand"
            for (PhysicalCard physicalCard : _stacked.get(playerId)) {
                if (physicalCard.getZone() == Zone.STACKED) {
                    if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                        return true;
                }
            }
*/
        }
        // Visit stacked cards to check for any actions, either whileStacked actions or any stacked cards that may deploy "as if from hand"
        for (PhysicalCard physicalCard : getAllStackedCards()) {
            if (physicalCard.getZone() == Zone.STACKED
                    && physicalCard.getOwner().equals(playerId)
                    && physicalCard.getBlueprint().getCardCategory() != CardCategory.INTERRUPT
                    && physicalCard.getBlueprint().getCardCategory() != CardCategory.LOCATION
                    && physicalCard.getBlueprint().getCardCategory() != CardCategory.EPIC_EVENT) {
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
            }
        }

        // Thin hook: face-down stacked cards (and stacked Interrupts) that may play/deploy as if from hand
        // (Cyborg Construct / same MayDeployAsIfFromHandModifier flag). Owner only; opponent does not see titles.
        for (PhysicalCard physicalCard : getAllStackedCards()) {
            if (physicalCard.getOwner().equals(playerId)
                    && _game.getModifiersQuerying().mayDeployAsIfFromHand(this, physicalCard)
                    && (physicalCard.getZone() == Zone.STACKED_FACE_DOWN
                        || (physicalCard.getZone() == Zone.STACKED
                            && physicalCard.getBlueprint().getCardCategory() == CardCategory.INTERRUPT))) {
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
            }
        }

        // Face-down stacked cards are visited only when the blueprint opts in (e.g. The Ebb Of Battle).
        for (PhysicalCard physicalCard : getAllStackedCards()) {
            if (physicalCard.getZone() == Zone.STACKED_FACE_DOWN
                    && physicalCard.getOwner().equals(playerId)
                    && physicalCard.getBlueprint().visitCardWhenStackedFaceDown()) {
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
            }
        }

        return false;
    }

    /**
     * This method will iterate through each of the cards that may contain an action that the player may optionally perform right now.
     * This includes cards in the following states:
     * 1) Any "active" cards or Undercover spies in play that the player does not own and are not locations.
     *
     * @param physicalCardVisitor the card visitor
     * @param playerId the player
     * @param teammatesToo also a teammate's cards that offer something to "each player"
     * @return true if visitor did not need to visit all cards, otherwise false
     */
    public boolean iterateOpponentsCardsWithOptionalActions(PhysicalCardVisitor physicalCardVisitor, String playerId, boolean teammatesToo) {
        // The player may use the "active" card in play if the player does not own the card and
        // the card is not a location.
        for (PhysicalCard physicalCard : _inPlay) {
            boolean offered = areOpponents(playerId, physicalCard.getOwner())
                    || teammatesToo && physicalCard.getBlueprint().isForEveryPlayer() && arePartners(playerId, physicalCard.getOwner());
            if (offered && physicalCard.getBlueprint().getCardCategory() != CardCategory.LOCATION
                    && physicalCard.getZone().isInPlay())
                if (physicalCardVisitor.visitPhysicalCard(physicalCard))
                    return true;
        }
        return false;
    }

    public PhysicalCard findCardById(Integer cardId) {
        if (cardId == null) {
            return null;
        }
        return _allCards.get(cardId);
    }

    public PhysicalCard findCardByPermanentId(Integer permanentCardId) {
        if (permanentCardId == null) {
            return null;
        }
        return _allCardsByPermanentCardId.get(permanentCardId);
    }


    public List<PhysicalCard> getCardPile(String playerId, Zone zone) {
        return getCardPile(playerId, zone, true);
    }

    public List<PhysicalCard> getCardPile(String playerId, Zone zone, boolean skipInsertedCards) {
        if (zone == Zone.RESERVE_DECK)
            return getReserveDeck(playerId, skipInsertedCards);
        if (zone == Zone.FORCE_PILE)
            return getForcePile(playerId);
        if (zone == Zone.FROZEN_PILE)
            return getFrozenPile(playerId);
        if (zone == Zone.USED_PILE)
            return getUsedPile(playerId);
        if (zone == Zone.LOST_PILE)
            return getLostPile(playerId);
        if (zone == Zone.UNRESOLVED_DESTINY_DRAW)
            return getUnresolvedDestinyDraw(playerId);
        if (zone == Zone.OUTSIDE_OF_DECK)
            return getOutsideOfDeck(playerId);
        // #142 R3: an Objective deployed from hand takes its setup cards from hand
        if (zone == Zone.HAND)
            return getHand(playerId);
        return null;
    }

    public List<PhysicalCard> getAllPermanentCards() {
        return _allCardsByPermanentCardId.values().stream().toList();
    }

    public List<PhysicalCard> getHand(String playerId) {
        return Collections.unmodifiableList(_hands.get(playerId));
    }

    /** Cards currently on the table. Read-only. */
    public List<PhysicalCard> getCardsInPlay() {
        return Collections.unmodifiableList(_inPlay);
    }

    public List<PhysicalCard> getSabaccHand(String playerId) {
        return Collections.unmodifiableList(_sabaccHands.get(playerId));
    }

    public List<PhysicalCard> getVoid(String playerId) {
        return Collections.unmodifiableList(_voids.get(playerId));
    }

    public List<PhysicalCard> getUnresolvedDestinyDraw(String playerId) {
        return Collections.unmodifiableList(_unresolvedDestinyDraws.get(playerId));
    }

    public List<PhysicalCard> getAllStackedCards() {
        List<PhysicalCard> stackedCards = new LinkedList<PhysicalCard>();
        for (String player : getSeatedPlayers())
            stackedCards.addAll(_stacked.get(player));
        return Collections.unmodifiableList(stackedCards);
    }

    public List<PhysicalCard> getOutOfPlayPile(String playerId) {
        return Collections.unmodifiableList(_outOfPlayPiles.get(playerId));
    }

    public List<PhysicalCard> getAllOutOfPlayCards() {
        List<PhysicalCard> outOfPlayCards = new LinkedList<PhysicalCard>();
        for (String player : getSeatedPlayers())
            outOfPlayCards.addAll(_outOfPlayPiles.get(player));
        outOfPlayCards.addAll(_game.getModifiersQuerying().getCardsConsideredOutOfPlay(this));
        return Collections.unmodifiableList(outOfPlayCards);
    }

    public List<PhysicalCard> getOutsideOfDeck(String playerId) {
        return Collections.unmodifiableList(_outsideOfDecks.get(playerId));
    }

    public List<PhysicalCard> getSideOfTableFaceDown(String playerId) {
        return Collections.unmodifiableList(_sideOfTableNotInPlay.get(playerId));
    }

    public List<PhysicalCard> getReserveDeck(String playerId) {
        return getReserveDeck(playerId, true);
    }

    public List<PhysicalCard> getReserveDeck(String playerId, boolean skipInsertedCards) {
        if (!skipInsertedCards)
            return Collections.unmodifiableList(_reserveDecks.get(playerId));

        List<PhysicalCard> cards = new LinkedList<PhysicalCard>();
        for (PhysicalCard card : _reserveDecks.get(playerId))
            if (!card.isInserted())
                cards.add(card);

        return Collections.unmodifiableList(cards);
    }

    public List<PhysicalCard> getForcePile(String playerId) {
        return Collections.unmodifiableList(_forcePiles.get(playerId));
    }

    public List<PhysicalCard> getFrozenPile(String playerId) {
        return Collections.unmodifiableList(_frozenPiles.get(playerId));
    }

    public List<PhysicalCard> getUsedPile(String playerId) {
        return Collections.unmodifiableList(_usedPiles.get(playerId));
    }

    public List<PhysicalCard> getLostPile(String playerId) {
        return Collections.unmodifiableList(_lostPiles.get(playerId));
    }

    // Get sizes of card piles
    public int getCardPileSize(String playerId, Zone zone) {
        if (zone == Zone.RESERVE_DECK)
            return getReserveDeckSize(playerId);
        if (zone == Zone.FORCE_PILE)
            return getForcePile(playerId).size();
        if (zone == Zone.FROZEN_PILE)
            return getFrozenPile(playerId).size();
        if (zone == Zone.USED_PILE)
            return getUsedPile(playerId).size();
        if (zone == Zone.LOST_PILE)
            return getLostPile(playerId).size();

        return 0;
    }

    public int getReserveDeckSize(String playerId) {
        return getReserveDeckSize(playerId, true);
    }

    private int getReserveDeckSize(String playerId, boolean skipInsertedCards) {
        List<PhysicalCard> reserveDeck = _reserveDecks.get(playerId);
        int retVal = reserveDeck.size();
        if (skipInsertedCards)
            for (PhysicalCard card : reserveDeck)
                if (card.isInserted())
                    retVal--;

        return retVal;
    }

    public int getForcePileSize(String playerId) {
        return getCardPileSize(playerId, Zone.FORCE_PILE);
    }

    public int getFrozenPileSize(String playerId) {
        return getCardPileSize(playerId, Zone.FROZEN_PILE);
    }

    private static boolean isFrozenAssets(PhysicalCard card) {
        return card != null && Title.Frozen_Assets.equals(card.getTitle());
    }

    /**
     * True when Frozen Assets is sitting as the marker at top of FROZEN_PILE.
     */
    public boolean hasFrozenAssetsMarker(String playerId) {
        return isFrozenAssets(getTopOfFrozenPile(playerId));
    }

    /**
     * Frozen Force only — excludes Frozen Assets marker sitting at top of FROZEN_PILE.
     * Same idea as getReserveDeckSize (inserts are not counted).
     */
    public int getFrozenForceSize(String playerId) {
        int count = 0;
        for (PhysicalCard c : getFrozenPile(playerId)) {
            if (!isFrozenAssets(c))
                count++;
        }
        return count;
    }

    /**
     * Topmost frozen Force card (skips Frozen Assets marker at top of FROZEN_PILE).
     */
    public PhysicalCard getTopFrozenForce(String playerId) {
        for (PhysicalCard c : getFrozenPile(playerId)) {
            if (!isFrozenAssets(c))
                return c;
        }
        return null;
    }

    /**
     * Gets the card a player chooses to lose Force from Force Pile. Frozen Force is lost only when no other Force
     * remains in Force Pile, and is chosen by choosing Frozen Assets, which lies face up on top of it.
     */
    public PhysicalCard getForcePileCardToChooseForLoss(String playerId) {
        PhysicalCard topOfForcePile = getTopOfForcePile(playerId);
        if (topOfForcePile != null)
            return topOfForcePile;
        return getTopFrozenForce(playerId) != null ? getTopOfFrozenPile(playerId) : null;
    }

    /**
     * Gets the Force actually lost for the card chosen (the topmost frozen Force if Frozen Assets was chosen).
     */
    public PhysicalCard getForceLostForChosenCard(PhysicalCard chosenCard) {
        if (chosenCard.getZone() == Zone.TOP_OF_FROZEN_PILE && isFrozenAssets(chosenCard))
            return getTopFrozenForce(chosenCard.getZoneOwner());
        return chosenCard;
    }

    public PhysicalCard getBottomOfCardPile(String playerId, Zone zone) {
        List<? extends PhysicalCard> cards = getCardPile(playerId, zone);
        if (cards==null || cards.isEmpty())
            return null;
        return cards.get(cards.size() - 1);
    }

    public PhysicalCard getTopOfCardPile(String playerId, Zone zone) {
        List<? extends PhysicalCard> cards = getCardPile(playerId, zone);
        if (cards==null || cards.isEmpty())
            return null;
        return cards.get(0);
    }

    public PhysicalCard getTopOfReserveDeck(String playerId) {
        if (_reserveDecks.get(playerId).isEmpty())
            return null;
        return _reserveDecks.get(playerId).get(0);
    }

    public PhysicalCard getTopOfForcePile(String playerId) {
        if (_forcePiles.get(playerId).isEmpty())
            return null;
        return _forcePiles.get(playerId).get(0);
    }

    public PhysicalCard getTopOfFrozenPile(String playerId) {
        if (_frozenPiles.get(playerId).isEmpty())
            return null;
        return _frozenPiles.get(playerId).get(0);
    }

    public PhysicalCard getTopOfUsedPile(String playerId) {
        if (_usedPiles.get(playerId).isEmpty())
            return null;
        return _usedPiles.get(playerId).get(0);
    }

    public PhysicalCard getTopOfLostPile(String playerId) {
        if (_lostPiles.get(playerId).isEmpty())
            return null;
        return _lostPiles.get(playerId).get(0);
    }

    public PhysicalCard getTopOfUnresolvedDestinyDraws(String playerId) {
        if (_unresolvedDestinyDraws.get(playerId).isEmpty())
            return null;
        return _unresolvedDestinyDraws.get(playerId).get(0);
    }

    public List<PhysicalCard> getTopCardsOfReserveDecks() {
        List<PhysicalCard> cards = new LinkedList<PhysicalCard>();
        for (List<PhysicalCard> pile : _reserveDecks.values())
            if (!pile.isEmpty())
                cards.add(pile.get(0));
        return cards;
    }

    public List<PhysicalCard> getTopCardsOfLostPiles() {
        List<PhysicalCard> cards = new LinkedList<PhysicalCard>();
        for (List<PhysicalCard> pile : _lostPiles.values())
            if (!pile.isEmpty())
                cards.add(pile.get(0));
        return cards;
    }

    public List<PhysicalCard> getTopCardsOfPiles() {
        List<PhysicalCard> cards = new LinkedList<PhysicalCard>();
        for (List<PhysicalCard> pile : _reserveDecks.values())
            if (!pile.isEmpty())
                cards.add(pile.get(0));
        for (List<PhysicalCard> pile : _forcePiles.values())
            if (!pile.isEmpty())
                cards.add(pile.get(0));
        for (List<PhysicalCard> pile : _usedPiles.values())
            if (!pile.isEmpty())
                cards.add(pile.get(0));
        for (List<PhysicalCard> pile : _lostPiles.values())
            if (!pile.isEmpty())
                cards.add(pile.get(0));
        for (List<PhysicalCard> pile : _unresolvedDestinyDraws.values())
            if (!pile.isEmpty())
                cards.add(pile.get(0));

        return cards;
    }

    public List<PhysicalCard> getTopCardsOfPiles(String playerId) {
        if (playerId==null)
            return getTopCardsOfPiles();

        List<PhysicalCard> cards = new LinkedList<PhysicalCard>();
        List<PhysicalCard> reserveDeck = _reserveDecks.get(playerId);
        if (!reserveDeck.isEmpty())
            cards.add(reserveDeck.get(0));
        List<PhysicalCard> forcePile = _forcePiles.get(playerId);
        if (!forcePile.isEmpty())
            cards.add(forcePile.get(0));
        List<PhysicalCard> usedPile = _usedPiles.get(playerId);
        if (!usedPile.isEmpty())
            cards.add(usedPile.get(0));
        List<PhysicalCard> lostPile = _lostPiles.get(playerId);
        if (!lostPile.isEmpty())
            cards.add(lostPile.get(0));
        List<PhysicalCard> unresolvedDestinyDraws = _unresolvedDestinyDraws.get(playerId);
        if (!unresolvedDestinyDraws.isEmpty())
            cards.add(unresolvedDestinyDraws.get(0));

        return cards;
    }

    public String getCurrentPlayerId() {
        return _currentPlayerId;
    }

    public int incrementAndGetCurrentTurnNumber() {
        return ++playerState(_currentPlayerId).turnNumber;
    }

    public int getPlayersLatestTurnNumber(String playerId) {
        return playerState(playerId).turnNumber;
    }

    public void setPlayersTotalForceGeneration(String playerId, float totalForceGeneration) {
        playerState(playerId).totalForceGeneration = totalForceGeneration;
    }

    public float getPlayersTotalForceGeneration(String playerId) {
        return playerState(playerId).totalForceGeneration;
    }

    public void lifeForceDepleted(String playerId) {
        playerState(playerId).lifeForceDepleted = true;
    }

    /** Same as getPlayerLifeForce(playerId) > 0, but it does not count: after every step of the game this is asked of everybody. */
    public boolean hasLifeForce(String playerId) {
        if (playerState(playerId).lifeForceDepleted)
            return false;
        if (!_forcePiles.get(playerId).isEmpty() || !_usedPiles.get(playerId).isEmpty() || !_unresolvedDestinyDraws.get(playerId).isEmpty()
                || !_sabaccHands.get(playerId).isEmpty())
            return true;
        for (PhysicalCard card : _reserveDecks.get(playerId))
            if (!card.isInserted())
                return true;
        return getFrozenForceSize(playerId) > 0;
    }

    public int getPlayerLifeForce(String playerId) {
        if (playerState(playerId).lifeForceDepleted) {
            return 0;
        }
        // Frozen Force counts as life; Frozen Assets marker on FROZEN_PILE does not
        return getReserveDeckSize(playerId) + _forcePiles.get(playerId).size() + getFrozenForceSize(playerId)
                + _usedPiles.get(playerId).size() + _unresolvedDestinyDraws.get(playerId).size()
                + _sabaccHands.get(playerId).size();
    }

    public List<PhysicalCard> getCaptivesOfEscort(PhysicalCard card) {
        return card.getCardsEscorting();
    }

    public List<PhysicalCard> getInactiveCaptivesOfEscort(SwccgGame game, PhysicalCard card) {
        return card.getCardsEscorting().stream().filter(captive -> {
            return !game.getModifiersQuerying().captiveMayParticipateInBattle(game.getGameState(), captive);
        }).toList();
    }

    public List<PhysicalCard> getCaptivesInPrison(PhysicalCard prison) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        for (PhysicalCard physicalCard : getAttachedCards(prison, false)) {
            if (physicalCard.isCaptive() && physicalCard.isImprisoned()) {
                result.add(physicalCard);
            }
        }
        return result;
    }

    public List<PhysicalCard> getNonCaptiveCharactersCarried(PhysicalCard card) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        if (card.getBlueprint().getCardCategory() != CardCategory.STARSHIP && card.getBlueprint().getCardCategory() != CardCategory.VEHICLE) {
            for (PhysicalCard physicalCard : getAllAttachedRecursively(card)) {
                if (physicalCard.getBlueprint().getCardCategory() == CardCategory.CHARACTER && !physicalCard.isCaptive()) {
                    result.add(physicalCard);
                }
            }
        }
        return result;
    }

    public List<PhysicalCard> getAttachedCards(PhysicalCard card) {
        return getAttachedCards(card, false);
    }

    public List<PhysicalCard> getAttachedCards(PhysicalCard card, boolean includeAboard) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        for (PhysicalCard attachedCard : card.getCardsAttached()) {
            if (includeAboard || (!attachedCard.isPilotOf() && !attachedCard.isPassengerOf() && !attachedCard.isInCargoHoldAsVehicle() && !attachedCard.isInCargoHoldAsStarfighterOrTIE())) {
                result.add(attachedCard);
            }
        }
        return result;
    }


    public List<PhysicalCard> getAllAttachedRecursively(PhysicalCard card) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        for (PhysicalCard attachedCard : card.getCardsAttached()) {
            result.add(attachedCard);
            result.addAll(getAllAttachedRecursively(attachedCard));
        }
        return result;
    }

    public List<PhysicalCard> getAboardCards(PhysicalCard card, boolean includeAboardCargoOf) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        for (PhysicalCard attachedCard : card.getCardsAttached()) {
            if (attachedCard.isPilotOf() || attachedCard.isPassengerOf() || attachedCard.isInCargoHoldAsVehicle() || attachedCard.isInCargoHoldAsStarfighterOrTIE()) {
                result.add(attachedCard);
                if (attachedCard.isPilotOf() || attachedCard.isPassengerOf()) {
                    result.addAll(getAttachedCards(attachedCard));
                }
                if (includeAboardCargoOf && (attachedCard.isInCargoHoldAsVehicle() || attachedCard.isInCargoHoldAsStarfighterOrTIE())) {
                    result.addAll(getAboardCards(attachedCard, true));
                }
            }
        }
        return result;
    }

    // TODO: Move some of this to modifiersquerying
    public List<PhysicalCard> getPilotCardsAboard(ModifiersQuerying modifiersQuerying, PhysicalCard card, boolean skipPilotsUnableToPilot) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        for (PhysicalCard attachedCard : card.getCardsAttached()) {
            if (attachedCard.isPilotOf()) {
                if (!skipPilotsUnableToPilot || !modifiersQuerying.cannotDriveOrPilot(this, attachedCard)) {
                    result.add(attachedCard);
                }
            }
        }
        return result;
    }

    public List<PhysicalCard> getDriverCardsAboard(ModifiersQuerying modifiersQuerying, PhysicalCard card, boolean skipPilotsUnableToDrive) {
        return getPilotCardsAboard(modifiersQuerying, card, skipPilotsUnableToDrive);
    }

    /**
     * Gets the number of pilot capacity slots available.
     * @param modifiersQuerying the modifiers querying
     * @param card the card with the capacity slots
     * @param cardToCheckFor the card to check capacity slot for, or null
     * @return the number of available slots
     */
    public int getAvailablePilotCapacity(ModifiersQuerying modifiersQuerying, PhysicalCard card, PhysicalCard cardToCheckFor) {
        SwccgCardBlueprint blueprint = card.getBlueprint();
        if (modifiersQuerying.getPilotCapacity(this, card)==Integer.MAX_VALUE || blueprint.getPilotOrPassengerCapacity()==Integer.MAX_VALUE)
            return Integer.MAX_VALUE;

        if(cardToCheckFor != null && cardToCheckFor.getBlueprint().isMovesLikeCharacter()) {
            return 0; // Cards that only "move like characters" are never pilots
        }

        List<PhysicalCard> pilots = getPilotCardsAboard(modifiersQuerying, card, false);
        List<PhysicalCard> passengers = getPassengerCardsAboard(card);
        int astromechOnly = modifiersQuerying.getAstromechCapacity(this, card);
        int passengerOnly = blueprint.getPassengerCapacity();
        int pilotOrPassSlotsFilledByPass = 0;
        boolean isCardAlreadyAboard = cardToCheckFor != null && (pilots.contains(cardToCheckFor) || passengers.contains(cardToCheckFor));

        for (PhysicalCard pilot : pilots) {
            // Passenger slots are also filled by captives, so count any captives that are escorted by pilots or passengers.
            if (!isCardAlreadyAboard || cardToCheckFor.getCardId() != pilot.getCardId()) {
                int numCaptives = getCaptivesOfEscort(pilot).size();
                if (numCaptives > passengerOnly) {
                    pilotOrPassSlotsFilledByPass += (numCaptives - passengerOnly);
                    passengerOnly = 0;
                }
                else {
                    passengerOnly -= numCaptives;
                }
            }
        }

        for (PhysicalCard passengerCard : passengers) {
            if (!isCardAlreadyAboard || cardToCheckFor.getCardId() != passengerCard.getCardId()) {

                if (passengerCard.getBlueprint().isMovesLikeCharacter())
                    ; // Cards that only "move like characters" do not count toward capacity
                else if (Filters.astromech_droid.accepts(this, modifiersQuerying, passengerCard) && astromechOnly > 0)
                    astromechOnly--;
                else if (passengerOnly > 0)
                    passengerOnly--;
                else
                    pilotOrPassSlotsFilledByPass++;

                // Passenger slots are also filled by captives, so count any captives that are escorted by pilots or passengers.
                int numCaptives = getCaptivesOfEscort(passengerCard).size();
                if (numCaptives > passengerOnly) {
                    pilotOrPassSlotsFilledByPass += (numCaptives - passengerOnly);
                    passengerOnly = 0;
                }
                else {
                    passengerOnly -= numCaptives;
                }
            }
        }

        // Check if not enough room when considering captives take up passenger slots
        if (passengerOnly < 0 || astromechOnly < 0 || pilotOrPassSlotsFilledByPass > blueprint.getPilotOrPassengerCapacity()) {
            return 0;
        }

        int pilotCapacity = modifiersQuerying.getPilotCapacity(this, card) + Math.max(0, blueprint.getPilotOrPassengerCapacity() - pilotOrPassSlotsFilledByPass);

        return Math.max(0, pilotCapacity - pilots.size());
    }

    public List<PhysicalCard> getPassengerCardsAboard(PhysicalCard card) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        for (PhysicalCard attachedCard : card.getCardsAttached()) {
            if (attachedCard.isPassengerOf()) {
                result.add(attachedCard);
            }
        }
        return result;
    }

    /**
     * Gets the number of passenger capacity slots available.
     * @param modifiersQuerying the modifiers querying
     * @param card the card with the capacity slots
     * @param cardToCheckFor the card to check capacity slot for, or null
     * @return the number of available slots
     */
    public int getAvailablePassengerCapacity(ModifiersQuerying modifiersQuerying, PhysicalCard card, PhysicalCard cardToCheckFor) {
        SwccgCardBlueprint blueprint = card.getBlueprint();

        // Check if card can specifically carry a passenger as if a creature vehicle
        if (blueprint.getCardCategory() != CardCategory.VEHICLE
                && blueprint.getCardCategory() != CardCategory.STARSHIP) {
            if (cardToCheckFor != null && cardToCheckFor.getBlueprint().isMovesLikeCharacter()) {
                return 0;
            }
            if (!modifiersQuerying.canCarryPassengerAsIfCreatureVehicle(this, card, cardToCheckFor)) {
                return 0;
            }
            List<PhysicalCard> nonCaptivesCarried = getNonCaptiveCharactersCarried(card);
            if (!nonCaptivesCarried.isEmpty() && (cardToCheckFor == null || !nonCaptivesCarried.contains(cardToCheckFor))) {
                return 0;
            }
            PhysicalCard carriedBy = card;
            while (carriedBy != null && carriedBy.getBlueprint().getCardCategory() != CardCategory.CHARACTER) {
                carriedBy = carriedBy.getAttachedTo();
            }
            if (carriedBy != null && carriedBy.getAttachedTo() != null && cardToCheckFor != null
                    && Filters.or(Filters.starship, Filters.vehicle).accepts(this, modifiersQuerying, carriedBy.getAttachedTo())) {
                return (getAvailablePassengerCapacity(modifiersQuerying, carriedBy.getAttachedTo(), cardToCheckFor) >= 1) ? 1 : 0;
            }
            return 1;
        }

        // Check if unlimited capacity
        if (blueprint.getPassengerCapacity()==Integer.MAX_VALUE || blueprint.getPilotOrPassengerCapacity()==Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }

        // If moves like a character, then card does not require an open passenger slot (but does require capacity to exist)
        if (cardToCheckFor != null && cardToCheckFor.getBlueprint().isMovesLikeCharacter()) {
            if (blueprint.getPassengerCapacity() > 0 || blueprint.getPilotOrPassengerCapacity() > 0) {
                return 1;
            }
            else return 0;
        }

        List<PhysicalCard> pilots = getPilotCardsAboard(modifiersQuerying, card, false);
        List<PhysicalCard> passengers = getPassengerCardsAboard(card);
        int pilotOnly = modifiersQuerying.getPilotCapacity(this, card);
        int astromechOnly = modifiersQuerying.getAstromechCapacity(this, card);
        int passengerCapacity = blueprint.getPassengerCapacity();
        boolean isCardAlreadyAboard = cardToCheckFor != null && (pilots.contains(cardToCheckFor) || passengers.contains(cardToCheckFor));

        if (blueprint.getPilotOrPassengerCapacity() > 0) {
            int pilotOrPassSlotsFilledByPilot = pilots.size() - pilotOnly;
            for (PhysicalCard pilot : pilots) {
                if (isCardAlreadyAboard && cardToCheckFor.getCardId() == pilot.getCardId()) {
                    pilotOrPassSlotsFilledByPilot--;
                }
            }
            passengerCapacity += Math.max(0, blueprint.getPilotOrPassengerCapacity() - Math.max(0, pilotOrPassSlotsFilledByPilot));
        }

        // Passenger slots are also filled by captives, so count any captives that are escorted by the card if not already aboard.
        if (!isCardAlreadyAboard && cardToCheckFor != null) {
            passengerCapacity -= getInactiveCaptivesOfEscort(_game, cardToCheckFor).size();
            passengerCapacity -= getNonCaptiveCharactersCarried(cardToCheckFor).size();
        }

        for (PhysicalCard pilot : pilots) {
            if(cardToCheckFor == null)
                continue;
            // Passenger slots are also filled by captives, so count any captives that are escorted by pilots or passengers.
            if (!isCardAlreadyAboard || cardToCheckFor.getCardId() != pilot.getCardId()) {
                passengerCapacity -= getInactiveCaptivesOfEscort(_game, pilot).size();
                passengerCapacity -= getNonCaptiveCharactersCarried(pilot).size();
            }
        }

        for (PhysicalCard passengerCard : passengers) {
            // Passenger slots are also filled by captives, so count any captives that are escorted by pilots or passengers.
            if (!isCardAlreadyAboard || cardToCheckFor.getCardId() != passengerCard.getCardId()) {
                passengerCapacity -= getInactiveCaptivesOfEscort(_game, passengerCard).size();
                passengerCapacity -= getNonCaptiveCharactersCarried(passengerCard).size();
            }

            if (passengerCard.getBlueprint().isMovesLikeCharacter())
                ; // Cards that only "move like characters" do not count toward capacity
            else if (Filters.astromech_droid.accepts(this, modifiersQuerying, passengerCard) && astromechOnly>0)
                astromechOnly--;
            else
                passengerCapacity--;
        }

        // Check if not enough room when considering captives take up passenger slots
        if (passengerCapacity < 0 || astromechOnly < 0) {
            return 0;
        }

        return Math.max(0, passengerCapacity);
    }

    /**
     * Gets the number of passenger capacity slots for an astromech are available.
     * @param modifiersQuerying the modifiers querying
     * @param card the card with the capacity slots
     * @param cardToCheckFor the card to check capacity slot for, or null
     * @return the number of available slots
     */
    public int getAvailablePassengerCapacityForAstromech(ModifiersQuerying modifiersQuerying, PhysicalCard card, PhysicalCard cardToCheckFor) {
        SwccgCardBlueprint blueprint = card.getBlueprint();

        // Check if card can specifically carry a passenger as if a creature vehicle
        if (blueprint.getCardCategory() != CardCategory.VEHICLE
                && blueprint.getCardCategory() != CardCategory.STARSHIP) {
            if (cardToCheckFor != null && cardToCheckFor.getBlueprint().isMovesLikeCharacter()) {
                return 0;
            }
            if (!modifiersQuerying.canCarryPassengerAsIfCreatureVehicle(this, card, cardToCheckFor)) {
                return 0;
            }
            List<PhysicalCard> nonCaptivesCarried = getNonCaptiveCharactersCarried(card);
            if (!nonCaptivesCarried.isEmpty() && (cardToCheckFor == null || !nonCaptivesCarried.contains(cardToCheckFor))) {
                return 0;
            }
            PhysicalCard carriedBy = card;
            while (carriedBy != null && carriedBy.getBlueprint().getCardCategory() != CardCategory.CHARACTER) {
                carriedBy = carriedBy.getAttachedTo();
            }
            if (carriedBy != null && carriedBy.getAttachedTo() != null && cardToCheckFor != null
                    && Filters.or(Filters.starship, Filters.vehicle).accepts(this, modifiersQuerying, carriedBy.getAttachedTo())) {
                return (getAvailablePassengerCapacity(modifiersQuerying, carriedBy.getAttachedTo(), cardToCheckFor) >= 1) ? 1 : 0;
            }
            return 1;
        }

        // Check if unlimited capacity
        if (blueprint.getPassengerCapacity()==Integer.MAX_VALUE || blueprint.getPilotOrPassengerCapacity()==Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }

        // If moves like a character, then card does not require an open passenger slot
        if (cardToCheckFor != null && cardToCheckFor.getBlueprint().isMovesLikeCharacter()) {
            return 1;
        }

        List<PhysicalCard> pilots = getPilotCardsAboard(modifiersQuerying, card, false);
        List<PhysicalCard> passengers = getPassengerCardsAboard(card);

        int pilotOnly = modifiersQuerying.getPilotCapacity(this, card);
        int astromechOnly = modifiersQuerying.getAstromechCapacity(this, card);
        int anyPassenger = blueprint.getPassengerCapacity();
        boolean isCardAlreadyAboard = cardToCheckFor != null && (pilots.contains(cardToCheckFor) || passengers.contains(cardToCheckFor));

        // Check if card can specifically carry a passenger as if a creature vehicle
        if (anyPassenger == 0) {
            if (modifiersQuerying.canCarryPassengerAsIfCreatureVehicle(this, card, cardToCheckFor)) {
                PhysicalCard carriedBy = card;
                while (carriedBy != null && carriedBy.getBlueprint().getCardCategory() != CardCategory.CHARACTER) {
                    carriedBy = carriedBy.getAttachedTo();
                }
                if (carriedBy != null && carriedBy.getAttachedTo() != null && cardToCheckFor != null
                        && Filters.or(Filters.starship, Filters.vehicle).accepts(this, modifiersQuerying, carriedBy.getAttachedTo())) {
                    anyPassenger = (getAvailablePassengerCapacity(modifiersQuerying, carriedBy.getAttachedTo(), cardToCheckFor) >= 1) ? 1 : 0;
                }
                else {
                    anyPassenger = 1;
                }
            }
            else {
                if (cardToCheckFor != null && cardToCheckFor.getBlueprint().isMovesLikeCharacter()) {
                    return 0;
                }
            }
        }

        if (blueprint.getPilotOrPassengerCapacity() > 0) {
            int pilotOrPassSlotsFilledByPilot = pilots.size() - pilotOnly;
            for (PhysicalCard pilot : pilots) {
                if (isCardAlreadyAboard && cardToCheckFor.getCardId() == pilot.getCardId()) {
                    pilotOrPassSlotsFilledByPilot--;
                }
            }
            anyPassenger += Math.max(0, blueprint.getPilotOrPassengerCapacity() - Math.max(0, pilotOrPassSlotsFilledByPilot));
        }

        // Passenger slots are also filled by captives, so count any captives that are escorted by the card if not already aboard.
        if (!isCardAlreadyAboard && cardToCheckFor != null) {
            anyPassenger -= getCaptivesOfEscort(cardToCheckFor).size();
            anyPassenger -= getNonCaptiveCharactersCarried(cardToCheckFor).size();
        }

        for (PhysicalCard pilot : pilots) {
            // Passenger slots are also filled by captives, so count any captives that are escorted by pilots or passengers.
            if (!isCardAlreadyAboard || cardToCheckFor.getCardId() != pilot.getCardId()) {
                anyPassenger -= getCaptivesOfEscort(pilot).size();
                anyPassenger -= getNonCaptiveCharactersCarried(pilot).size();
            }
        }

        for (PhysicalCard passengerCard : passengers) {
            // Passenger slots are also filled by captives, so count any captives that are escorted by pilots or passengers.
            if (!isCardAlreadyAboard || cardToCheckFor.getCardId() != passengerCard.getCardId()) {
                anyPassenger -= getCaptivesOfEscort(passengerCard).size();
                anyPassenger -= getNonCaptiveCharactersCarried(passengerCard).size();
            }

            if (passengerCard.getBlueprint().isMovesLikeCharacter())
                ; // Cards that only "move like characters" do not count toward capacity
            else if (Filters.astromech_droid.accepts(this, modifiersQuerying, passengerCard) && astromechOnly>0)
                astromechOnly--;
            else
                anyPassenger--;
        }

        // Check if not enough room when considering captives take up passenger slots
        if (anyPassenger < 0 || astromechOnly < 0) {
            return 0;
        }

        return Math.max(0, anyPassenger + astromechOnly);
    }

    public List<PhysicalCard> getCardsInVehicleCapacitySlots(PhysicalCard card) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        for (PhysicalCard attachedCard : card.getCardsAttached()) {
            if (attachedCard.isInCargoHoldAsVehicle()) {
                result.add(attachedCard);
            }
        }
        return result;
    }

    /**
     * Gets the number of vehicle capacity slots that are available.
     * @param card the card with the capacity slots
     * @return the number of available slots
     */
    public int getAvailableVehicleCapacity(PhysicalCard card) {
        if (card.getBlueprint().getVehicleCapacity() == Integer.MAX_VALUE)
            return Integer.MAX_VALUE;

        return Math.max(0, card.getBlueprint().getVehicleCapacity() - getCardsInVehicleCapacitySlots(card).size());
    }

    public List<PhysicalCard> getCardsInStarfighterOrTIECapacitySlots(PhysicalCard card) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        for (PhysicalCard attachedCard : card.getCardsAttached()) {
            if (attachedCard.isInCargoHoldAsStarfighterOrTIE())
                result.add(attachedCard);
        }
        return result;
    }

    /**
     * Gets the number of starfighter or TIE capacity slots for a specified starfighter or TIE that are available.
     * @param card the card with the capacity slots
     * @param cardToCheckFor the card to check capacity slot for, or null
     * @return the number of available slots
     */
    public int getAvailableStarfighterOrTIECapacity(PhysicalCard card, PhysicalCard cardToCheckFor) {
        if (card.getBlueprint().getStarfighterOrTIECapacity() == Integer.MAX_VALUE)
            return Integer.MAX_VALUE;

        int starfighterOrTIECapacity = card.getBlueprint().getStarfighterOrTIECapacity();
        List<PhysicalCard> cardsInStarfighterOrTIESlots = getCardsInStarfighterOrTIECapacitySlots(card);
        boolean isCardAlreadyAboard = cardToCheckFor != null && cardsInStarfighterOrTIESlots.contains(cardToCheckFor);
        Filter starfighterOrTIECapacityFilter = card.getBlueprint().getStarfighterOrTIECapacityFilter();

        for (PhysicalCard cardInStarfighterOrTIESlot : cardsInStarfighterOrTIESlots) {
            if (!isCardAlreadyAboard || cardToCheckFor.getCardId() != cardInStarfighterOrTIESlot.getCardId()) {
                starfighterOrTIECapacity -= starfighterOrTIECapacityFilter.acceptsCount(this, _game.getModifiersQuerying(), cardInStarfighterOrTIESlot);
            }
        }

        return Math.max(0, starfighterOrTIECapacity);
    }

    public List<PhysicalCard> getCardsInCapitalStarshipCapacitySlots(PhysicalCard card) {
        List<PhysicalCard> result = new LinkedList<PhysicalCard>();
        for (PhysicalCard attachedCard : card.getCardsAttached()) {
            if (attachedCard.isInCargoHoldAsCapitalStarship())
                result.add(attachedCard);
        }
        return result;
    }

    /**
     * Gets the number of capital starship capacity slots for a specified capital starship that are available.
     * @param card the card with the capacity slots
     * @param cardToCheckFor the card to check capacity slot for, or null
     * @return the number of available slots
     */
    public int getAvailableCapitalStarshipCapacity(PhysicalCard card, PhysicalCard cardToCheckFor) {
        if (card.getBlueprint().getCapitalStarshipCapacity() == Integer.MAX_VALUE)
            return Integer.MAX_VALUE;

        int capitalStarshipCapacity = card.getBlueprint().getCapitalStarshipCapacity();
        List<PhysicalCard> cardsInCapitalStarshipSlots = getCardsInCapitalStarshipCapacitySlots(card);
        boolean isCardAlreadyAboard = cardToCheckFor != null && cardsInCapitalStarshipSlots.contains(cardToCheckFor);
        Filter capitalStarshipCapacityFilter = card.getBlueprint().getCapitalStarshipCapacityFilter();

        for (PhysicalCard cardInCapitalStarshipSlot : cardsInCapitalStarshipSlots) {
            if (!isCardAlreadyAboard || cardToCheckFor.getCardId() != cardInCapitalStarshipSlot.getCardId()) {
                capitalStarshipCapacity -= capitalStarshipCapacityFilter.acceptsCount(this, _game.getModifiersQuerying(), cardInCapitalStarshipSlot);
            }
        }

        return Math.max(0, capitalStarshipCapacity);
    }

    // This should only be used to get cards that are physically at the location and not attached to anything
    // else at that location.
    public List<PhysicalCard> getCardsAtLocation(PhysicalCard card) {
        return new ArrayList<PhysicalCard>(card.getCardsAtLocation());
    }

    public List<PhysicalCard> getStackedCards(PhysicalCard card) {
        return new ArrayList<PhysicalCard>(card.getCardsStacked());
    }

    public void startPlayerTurn(String playerId) {
        if (_seatsInPlay != null)
            _seatsInPlay.turnPasses(_currentPlayerId, playerId);
        _currentPlayerId = playerId;
        incrementAndGetCurrentTurnNumber();

        for (GameStateListener listener : getAllGameStateListeners())
            listener.setCurrentPlayerId(_currentPlayerId);
    }

    public boolean isCardInPlayActive(PhysicalCard card) {
        return isCardInPlayActive(card, false, false, false, false, false, false, false, false);
    }

    public boolean isCardInPlayActive(PhysicalCard card, boolean includeExcludedFromBattle, boolean includeUndercover, boolean includeCaptives, boolean includeConcealed, boolean includeWeaponsForStealing, boolean includeMissing, boolean includeBinaryOff, boolean includeSuspended) {
        return isCardInPlayActive(card, includeExcludedFromBattle, includeUndercover, includeCaptives, includeConcealed, includeWeaponsForStealing, includeMissing, includeBinaryOff, includeSuspended, false);
    }

    public boolean isCardInPlayActive(PhysicalCard card, boolean includeExcludedFromBattle, boolean includeUndercover, boolean includeCaptives, boolean includeConcealed, boolean includeWeaponsForStealing, boolean includeMissing, boolean includeBinaryOff, boolean includeSuspended, boolean includeLocalTroubleNonParticipant) {
        return getGame().getModifiersQuerying().getCardState(this, card, includeExcludedFromBattle, includeUndercover, includeCaptives, includeConcealed, includeWeaponsForStealing, includeMissing, includeBinaryOff, includeSuspended, includeLocalTroubleNonParticipant)==CardState.ACTIVE;
    }

    public void reapplyAffectingForCard(SwccgGame game, PhysicalCard card) {
        card.stopAffectingGame();
        card.startAffectingGame(game);
    }

    private void startAffecting(SwccgGame game, PhysicalCard card) {
        card.startAffectingGame(game);
    }

    private void stopAffecting(PhysicalCard card) {
        card.stopAffectingGame();
    }

    public void setCurrentPhase(Phase phase) {
        _currentPhase = phase;
        for (GameStateListener listener : getAllGameStateListeners())
            listener.setCurrentPhase(getPhaseString());
    }

    public Phase getCurrentPhase() {
        return _currentPhase;
    }

    /**
     * While collecting location-text options for an extra regular move, treat "during your move phase"
     * as true so location game text can offer those moves outside Move phase.
     */
    public void beginIncludeLocationTextAsRegularMove() {
        _includeLocationTextAsRegularMove++;
    }

    public void endIncludeLocationTextAsRegularMove() {
        if (_includeLocationTextAsRegularMove > 0) {
            _includeLocationTextAsRegularMove--;
        }
    }

    public boolean isIncludeLocationTextAsRegularMove() {
        return _includeLocationTextAsRegularMove > 0;
    }


    //
    // Attack state info
    //

    /**
     * Creates the state information for an attack, records the attack participants, and tells the user interface to display
     * the attack information.
     * @param playerId the player initiating attack
     * @param location the attack location
     * @param cardBeingAttacked the card being attacked
     * @param creatureAttacking the creature attacking, otherwise null if non-creature is attacking a creature
     * @param packBeingAttacked the pack led by the creature being attacked, or null
     * @param packAttacking the pack led by the creature attacking, or null
     */
    public void beginAttack(String playerId, PhysicalCard location, PhysicalCard cardBeingAttacked, PhysicalCard creatureAttacking,
                            Collection<PhysicalCard> packBeingAttacked, Collection<PhysicalCard> packAttacking) {
        _attackState = new AttackState(_game, playerId, location);

        if (creatureAttacking == null) {
            _attackState.addParticipantsForNonCreatureAttackOnCreature(Filters.filterActive(_game, null,
                    Filters.initiallyParticipatesInAttackOnCreature(playerId, cardBeingAttacked, false)), cardBeingAttacked);
        }
        else if (!Filters.creature.accepts(_game, cardBeingAttacked)) {
            _attackState.addParticipantsForCreatureAttackOnNonCreature(creatureAttacking, cardBeingAttacked);
        }
        else {
            _attackState.addParticipantsForCreaturesAttackingEachOther(creatureAttacking, cardBeingAttacked);
        }
        if (packBeingAttacked != null)
            _attackState.addPack(packBeingAttacked, true);
        if (packAttacking != null)
            _attackState.addPack(packAttacking, false);

        _attackState.attackStarted();

        if (_attackState.isNonCreatureAttackingCreature()) {
            _game.getModifiersQuerying().attackOnCreatureInitiatedAtLocation(location);
            Collection<PhysicalCard> allCardsAttacking = _attackState.getCardsAttacking();
            for (PhysicalCard cardAttacking : allCardsAttacking) {
                _game.getModifiersQuerying().participatedInAttackOnCreature(cardAttacking);
            }
        }
        else if (_attackState.isCreatureAttackingNonCreature()) {
            Collection<PhysicalCard> allCardsAttacking = _attackState.getCardsAttacking();
            for (PhysicalCard cardAttacking : allCardsAttacking) {
                if(_game.getGameState().getCurrentPhase() == Phase.BATTLE) {
                    _game.getModifiersQuerying().participatedInBattlePhaseAttackOnNonCreature(cardAttacking);
                }
            }
        }

        for (GameStateListener listener : getAllGameStateListeners())
            sendAttack(listener);
    }

    /** Tells a listener about the attack in progress. */
    private void sendAttack(GameStateListener listener) {
        List<PhysicalCard> attackingCardsToShowInAttack = new ArrayList<>();
        for (PhysicalCard cardAttacking : _attackState.getCardsAttacking()) {
            PhysicalCard cardToShowAttacking = cardAttacking.getCardAttachedToAtLocation();
            if (cardToShowAttacking != null
                    && !attackingCardsToShowInAttack.contains(cardToShowAttacking)) {
                attackingCardsToShowInAttack.add(cardToShowAttacking);
            }
        }

        List<PhysicalCard> defendingCardsToShowInAttack = new ArrayList<PhysicalCard>();
        for (PhysicalCard cardDefending : _attackState.getCardsDefending()) {
            PhysicalCard cardToShowDefending = cardDefending.getCardAttachedToAtLocation();
            if (cardToShowDefending != null
                    && !defendingCardsToShowInAttack.contains(cardToShowDefending)
                    && !attackingCardsToShowInAttack.contains(cardToShowDefending)) {
                defendingCardsToShowInAttack.add(cardToShowDefending);
            }
        }

        listener.startAttack(_attackState.getAttackLocation(), _attackState.getAttackerOwner(), _attackState.getDefenderOwner(), attackingCardsToShowInAttack, defendingCardsToShowInAttack);
    }

    public boolean isParticipatingInAttack(PhysicalCard physicalCard) {
        return (_attackState != null
                && _attackState.canContinue()
                && (_attackState.isCardParticipatingInAttack(physicalCard)));
    }

    public AttackState getAttackState() {
        return _attackState;
    }

    public boolean isDuringAttack() {
        return (_attackState != null);
    }

    public boolean isDuringNonCreatureAttackOnCreature() {
        return (_attackState != null && _attackState.isNonCreatureAttackingCreature());
    }

    public PhysicalCard getAttackLocation() {
        return (_attackState != null ? _attackState.getAttackLocation() : null);
    }

    public boolean isAttackStarted() {
        return (_attackState !=null && _attackState.isAttackStarted());
    }

    public void endAttack() {
        if (_attackState != null) {
            _attackState = null;

            _game.getModifiersEnvironment().removeEndOfAttack();

            for (GameStateListener listener : getAllGameStateListeners())
                listener.finishAttack();
        }
    }

    //
    // Battle state info
    //

    /**
     * Creates the state information for a battle, records the battle participants, and tells the user interface to display
     * the battle information.
     * @param playerId the player initiating battle
     * @param location the battle location
     * @param isLocalTrouble true if battle is a Local Trouble battle, otherwise false
     * @param localTroubleParticipants the Local Trouble battle participants, or null if not a Local Trouble battle
     */
    public void beginBattle(String playerId, PhysicalCard location, boolean isLocalTrouble, Collection<PhysicalCard> localTroubleParticipants, Collection<Modifier> extraModifiers) {
        beginBattle(playerId, location, isLocalTrouble, localTroubleParticipants, false, null, extraModifiers);
    }

    public void beginBattle(String playerId, PhysicalCard location, boolean isLocalTrouble, Collection<PhysicalCard> localTroubleParticipants, boolean isBesieged, Collection<PhysicalCard> besiegedParticipants, Collection<Modifier> extraModifiers) {
        beginBattle(playerId, location, isLocalTrouble, localTroubleParticipants, isBesieged, besiegedParticipants, extraModifiers, null);
    }

    /** @param sides who fights whom when the game has more than two players; null for the player and the opponent they face */
    public void beginBattle(String playerId, PhysicalCard location, boolean isLocalTrouble, Collection<PhysicalCard> localTroubleParticipants, boolean isBesieged, Collection<PhysicalCard> besiegedParticipants, Collection<Modifier> extraModifiers, BattleSides sides) {
        _battleState = new BattleState(getGame(), playerId, location, isLocalTrouble, isBesieged);
        if (sides != null)
            _battleState.setSides(sides);

        if (isLocalTrouble) {
            _battleState.setLocalTroubleParticipants(localTroubleParticipants);
            _battleState.addParticipants(this, localTroubleParticipants);
        }
        else if (isBesieged) {
            _battleState.setBesiegedParticipants(besiegedParticipants);
            _battleState.addParticipants(this, besiegedParticipants);
        }
        else {
            //Initial non-captive participants
            _battleState.addParticipants(this, Filters.filterActive(_game, null, Filters.initiallyParticipatesInBattle(location)));

            //Adding captives enabled by Captive Fury, but ignoring others
            _battleState.addParticipants(this, Filters.filterActive(_game, null, SpotOverride.INCLUDE_CAPTIVE,
                    Filters.and(Filters.initiallyParticipatesInBattle(location), Filters.battlingCaptive)));
        }

        if (extraModifiers != null) {
            for (Modifier modifier: extraModifiers) {
                _game.getModifiersEnvironment().addUntilEndOfBattleModifier(modifier);
            }
        }

        Collection<PhysicalCard> allCardsParticipating = _battleState.getAllCardsParticipating();

        _battleState.battleStarted();

        // A Besieged battle aboard a starship is not a battle at the system the starship is at
        PhysicalCard battlePlace = isBesieged ? getBesiegedBattlePlace(location, besiegedParticipants) : location;
        _game.getModifiersQuerying().battleInitiatedAtLocation(playerId, battlePlace);

        for (PhysicalCard currentParticipant : allCardsParticipating)
            _game.getModifiersQuerying().participatedInBattle(currentParticipant, location);
        if (battlePlace != location)
            _battleState.setBesiegedAboard(battlePlace);

        for (GameStateListener listener : getAllGameStateListeners())
            listener.startBattle(location, allCardsParticipating);
    }

    /**
     * Gets where a Besieged battle takes place for the limit of one battle per turn: the site holding the captured
     * starship, or the captured starship itself if a starship at a system or sector holds it.
     */
    private PhysicalCard getBesiegedBattlePlace(PhysicalCard location, Collection<PhysicalCard> participants) {
        if (Filters.site.accepts(_game, location))
            return location;
        for (PhysicalCard participant : participants) {
            PhysicalCard aboard = participant.getAttachedTo();
            if (aboard != null && aboard.isCapturedStarship())
                return aboard;
        }
        return location;
    }

    public boolean isParticipatingInBattle(PhysicalCard physicalCard) {
        // #136: membership first (a set lookup); the battle check is far costlier and only matters for participants
        return (_battleState !=null
                && (_battleState.getDarkCardsParticipating().contains(physicalCard)
                    || _battleState.getLightCardsParticipating().contains(physicalCard))
                && _battleState.canContinue(_game));
    }

    public BattleState getBattleState() {
        return _battleState;
    }

    public boolean isDuringBattle() {
        return (_battleState != null);
    }

    public boolean isDuringDamageSegmentOfBattle() {
        return (_battleState != null && _battleState.isReachedDamageSegment());
    }

    public boolean isDuringBombingRunBattle() {
        return (_battleState != null && _battleState.isBombingRun());
    }

    public boolean isDuringBesiegedBattle() {
        return (_battleState != null && _battleState.isBesieged());
    }

    public boolean isDuringLocalTroubleBattle() {
        return (_battleState != null && _battleState.isLocalTrouble());
    }

    public boolean isDuringBattleInitiatedBy(String playerId) {
        return (_battleState != null && _battleState.getPlayerInitiatedBattle().equals(playerId));
    }

    public PhysicalCard getBattleLocation() {
        return (_battleState != null ? _battleState.getBattleLocation() : null);
    }

    public PhysicalCard getBattleOrForceDrainLocation() {
        return (_battleState != null ? _battleState.getBattleLocation() : (_forceDrainState != null ? _forceDrainState.getLocation() : null));
    }

    public boolean isBattleStarted() {
        return (_battleState !=null && _battleState.isBattleStarted());
    }

    public void endBattle() {
        if (_battleState != null) {
            // Those who fought a Besieged battle aboard a starship may not be in a battle at the system as well this turn
            PhysicalCard besiegedAboard = _battleState.getBesiegedAboard();
            if (besiegedAboard != null) {
                for (PhysicalCard participant : _battleState.getBesiegedParticipants()) {
                    _game.getModifiersQuerying().clearBattleParticipation(participant);
                    _game.getModifiersQuerying().participatedInBattle(participant, besiegedAboard);
                }
            }
            _battleState = null;

            _game.getModifiersEnvironment().removeEndOfBattle();
            _game.getActionsEnvironment().removeEndOfBattleActionProxies();

            for (GameStateListener listener : getAllGameStateListeners())
                listener.finishBattle();
        }
    }

    //
    // Duel state info
    //

    /**
     * Creates the state information for a duel and tells the user interface to display the duel information.
     * @param playerId the player initiating duel
     * @param cardToInitiateDuel the card that initiated the duel
     * @param location the duel location
     * @param darkSideCharacter the dark side character to duel
     * @param lightSideCharacter the light side character to duel
     * @param duelDirections the duel directions
     */
    public void beginDuel(String playerId, PhysicalCard cardToInitiateDuel, PhysicalCard location, PhysicalCard darkSideCharacter, PhysicalCard lightSideCharacter, DuelDirections duelDirections) {
        _duelState = new DuelState(_game, playerId, cardToInitiateDuel, location, darkSideCharacter, lightSideCharacter, duelDirections);

        List<PhysicalCard> cardsToShowInDuel = new ArrayList<PhysicalCard>();
        PhysicalCard cardToShowInDuel = darkSideCharacter.getCardAttachedToAtLocation();
        if (cardToShowInDuel != null) {
            cardsToShowInDuel.add(cardToShowInDuel);
        }
        cardToShowInDuel = lightSideCharacter.getCardAttachedToAtLocation();
        if (cardToShowInDuel != null) {
            cardsToShowInDuel.add(cardToShowInDuel);
        }

        for (GameStateListener listener : getAllGameStateListeners())
            listener.startDuel(location, cardsToShowInDuel);
    }

    public boolean isParticipatingInDuel(PhysicalCard physicalCard) {
        return (_duelState !=null && _duelState.getDuelParticipants().contains(physicalCard));
    }

    public DuelState getDuelState() {
        return _duelState;
    }

    public boolean isDuringDuel() {
        return (_duelState != null);
    }

    public PhysicalCard getDuelLocation() {
        return (_duelState != null ? _duelState.getLocation() : null);
    }

    public void endDuel() {
        if (_duelState != null) {
            _duelState = null;

            _game.getModifiersEnvironment().removeEndOfDuel();
            _game.getActionsEnvironment().removeEndOfDuelActionProxies();

            // The stats object is only recomputed when the engine stops for a decision, so refresh
            // it before resending it here; the duel that just ended may have changed the battle.
            if (isDuringBattle())
                getGame().getGameStats().updateGameStats(getGame());

            for (GameStateListener listener : getAllGameStateListeners()) {
                listener.finishDuel();

                if (isDuringBattle()) {
                    // Send the game stats so the battle stats are shown again
                    listener.sendGameStats(getGame().getGameStats());
                }
            }
        }
    }

    //
    // Lightsaber Combat state info
    //

    /**
     * Creates the state information for lightsaber combat and tells the user interface to display the lightsaber combat information.
     * @param playerId the player initiating lightsaber combat
     * @param location the lightsaber combat location
     * @param darkSideCharacter the dark side character to participate in lightsaber combat
     * @param lightSideCharacter the light side character to participate in lightsaber combat
     * @param lightsaberCombatDirections the lightsaber combat directions
     */
    public void beginLightsaberCombat(String playerId, PhysicalCard location, PhysicalCard darkSideCharacter, PhysicalCard lightSideCharacter, LightsaberCombatDirections lightsaberCombatDirections) {
        _lightsaberCombatState = new LightsaberCombatState(_game, playerId, location, darkSideCharacter, lightSideCharacter, lightsaberCombatDirections);

        List<PhysicalCard> cardsToShowInLightsaberCombat = new ArrayList<PhysicalCard>();
        cardsToShowInLightsaberCombat.add(darkSideCharacter.getCardAttachedToAtLocation());
        cardsToShowInLightsaberCombat.add(lightSideCharacter.getCardAttachedToAtLocation());

        for (GameStateListener listener : getAllGameStateListeners())
            listener.startLightsaberCombat(location, cardsToShowInLightsaberCombat);
    }

    public boolean isParticipatingInLightsaberCombat(PhysicalCard physicalCard) {
        return (_lightsaberCombatState !=null && _lightsaberCombatState.getLightsaberCombatParticipants().contains(physicalCard));
    }

    public LightsaberCombatState getLightsaberCombatState() {
        return _lightsaberCombatState;
    }

    public boolean isDuringLightsaberCombat() {
        return (_lightsaberCombatState != null);
    }

    public PhysicalCard getLightsaberCombatLocation() {
        return (_lightsaberCombatState != null ? _lightsaberCombatState.getLocation() : null);
    }

    public void endLightsaberCombat() {
        if (_lightsaberCombatState != null) {
            _lightsaberCombatState = null;

            _game.getModifiersEnvironment().removeEndOfLightsaberCombat();
            _game.getActionsEnvironment().removeEndOfLightsaberCombatActionProxies();

            for (GameStateListener listener : getAllGameStateListeners()) {
                listener.finishLightsaberCombat();
            }
        }
    }

    //
    // Deploy as react state info
    //
    public void beginDeployAsReact(RespondableDeployAsReactEffect effect) {
        _deployAsReactState = new DeployAsReactState(effect);
    }

    public DeployAsReactState getDeployAsReactState() {
        return _deployAsReactState;
    }

    public boolean isDuringDeployAsReact() {
        return (_deployAsReactState != null);
    }

    public void finishDeployAsReact() {
        if (_deployAsReactState != null) {
            _deployAsReactState = null;
        }
    }

    //
    // Move as react state info
    //
    public void beginMoveAsReact(PhysicalCard cardReacting, ReactActionOption reactActionOption) {
        _moveAsReactState = new MoveAsReactState(cardReacting, reactActionOption);
    }

    public MoveAsReactState getMoveAsReactState() {
        return _moveAsReactState;
    }

    public boolean isDuringMoveAsReact() {
        return (_moveAsReactState != null);
    }

    public void finishMoveAsReact() {
        if (_moveAsReactState != null)
            _moveAsReactState = null;
    }

    /**
     * Sets whether the movement options for a 'react' toward a battle or Force drain (not away) are being checked.
     * @param checking true while checking, otherwise false
     */
    public void setCheckingMoveAsReactTowardBattle(boolean checking) {
        _checkingMoveAsReactTowardBattle = checking;
    }

    /**
     * @return true while the movement options for a 'react' toward a battle or Force drain are being checked
     */
    public boolean isCheckingMoveAsReactTowardBattle() {
        return _checkingMoveAsReactTowardBattle;
    }

    /**
     * Determines if the card is being checked for, or is performing, movement as a 'react' that is not
     * a 'react' away from a battle or Force drain.
     * @param card the card
     * @return true or false
     */
    public boolean isMovingAsReactTowardBattle(PhysicalCard card) {
        if (_checkingMoveAsReactTowardBattle) {
            return true;
        }
        if (_moveAsReactState == null || _moveAsReactState.getReactActionOption() == null
                || _moveAsReactState.getReactActionOption().isReactAway()) {
            return false;
        }
        for (PhysicalCard reacting : _moveAsReactState.getCardsParticipatingInReact()) {
            if (reacting.getCardId() == card.getCardId()) {
                return true;
            }
        }
        return false;
    }

    //
    // Force drain state info
    //
    public void beginForceDrain(String playerId, PhysicalCard location) {
        _forceDrainState = new ForceDrainState(_game, playerId, location);
    }

    public ForceDrainState getForceDrainState() {
        return _forceDrainState;
    }

    public boolean isDuringForceDrain() {
        return (_forceDrainState != null);
    }

    public boolean isDuringForceDrainInitiatedBy(String playerId) {
        return (_forceDrainState != null && _forceDrainState.getPlayerId().equals(playerId));
    }

    public PhysicalCard getForceDrainLocation() {
        return (_forceDrainState != null ? _forceDrainState.getLocation() : null);
    }

    public void endForceDrain() {
        _game.getModifiersEnvironment().removeEndOfForceDrain();
        _forceDrainState = null;
    }

    //
    // Play card state info
    //
    public void beginPlayCard(PlayCardAction action) {
        int id = _playCardState.size();
        _playCardState.push(new PlayCardState(id, action));
    }

    /**
     * Gets the top play card state, or the 2nd to top play card state if the source card is the top.
     * @param sourceCardToSkip the sourceCard of the top play card state to skip, or null
     * @return the current top play card state, or null
     */
    public PlayCardState getTopPlayCardState(PhysicalCard sourceCardToSkip) {
        if (_playCardState.isEmpty())
            return null;

        PlayCardState topPlayCardState = _playCardState.peek();
        if (sourceCardToSkip != null
                && topPlayCardState != null
                && topPlayCardState.getPlayCardAction().getPlayedCard().getPermanentCardId() == sourceCardToSkip.getPermanentCardId()) {
            int numPlayCardStates = _playCardState.size();
            return (numPlayCardStates > 1 ? _playCardState.subList(numPlayCardStates - 2, numPlayCardStates - 1).get(0) : null);
        }
        return topPlayCardState;
    }

    /**
     * Gets all the play card states.
     * @return the play card states
     */
    public List<PlayCardState> getPlayCardStates() {
        if (_playCardState.isEmpty())
            return Collections.emptyList();

        return _playCardState.subList(0, _playCardState.size());
    }

    public void endPlayCard() {
        PlayCardState state = getTopPlayCardState(null);
        if (state == null) {
            return;
        }
        PlayCardAction action = state.getPlayCardAction();
        _game.getModifiersEnvironment().removeEndOfCardPlayed(action.getPlayedCard());
        if (action.getOtherPlayedCard() != null) {
            _game.getModifiersEnvironment().removeEndOfCardPlayed(action.getOtherPlayedCard());
        }
        _playCardState.pop();
    }

    //
    // Game text action state info
    //
    public void beginGameTextAction(GameTextAction action) {
        int id = _gameTextActionState.size();
        _gameTextActionState.push(new GameTextActionState(id, action));
    }

    /**
     * Gets the top game text action state.
     * @return the current game text action state, or null
     */
    public GameTextActionState getTopGameTextActionState() {
        if (_gameTextActionState.isEmpty())
            return null;

        return _gameTextActionState.peek();
    }

    /**
     * True if a game-text action from this card is still on the stack.
     * Targeting Computer uses this so -1 still applies if separately-or-combined state was cleared too soon.
     */
    public boolean isDuringGameTextActionFrom(PhysicalCard card) {
        if (card == null) {
            return false;
        }
        for (GameTextActionState state : _gameTextActionState) {
            GameTextAction action = state.getGameTextAction();
            if (action != null && action.getActionSource() != null
                    && action.getActionSource().getCardId() == card.getCardId()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gets the game text action state for the specific game text action.
     * @return the current game text action state, or null
     */
    public GameTextActionState getGameTextActionState(GameTextAction gameTextAction) {
        for (GameTextActionState state : _gameTextActionState) {
            if (state.getGameTextAction().equals(gameTextAction)) {
                return state;
            }
        }
        return null;
    }

    public void endGameTextAction() {
        _game.getModifiersEnvironment().removeEndOfGameTextAction();
        _gameTextActionState.pop();
    }

    //
    // Force loss state info
    //
    public void beginForceLoss(LoseForceEffect loseForceEffect) {
        int id = _forceLossState.size();
        _forceLossState.push(new ForceLossState(id, loseForceEffect));
    }

    /**
     * Gets the top Force loss state (not including Force loss due to battle damage).
     * @return the current Force loss state, or null
     */
    public ForceLossState getTopForceLossState() {
        if (_forceLossState.isEmpty())
            return null;

        return _forceLossState.peek();
    }

    public void endForceLoss() {
        _game.getModifiersEnvironment().removeEndOfForceLoss();
        _forceLossState.pop();
    }

    //
    // Force retrieval state info
    //
    public void beginForceRetrieval(ForceRetrievalEffect forceRetrievalEffect) {
        int id = _forceRetrievalState.size();
        _forceRetrievalState.push(new ForceRetrievalState(id, forceRetrievalEffect));
    }

    /**
     * Gets the top Force retrieval state.
     * @return the current Force retrieval state, or null
     */
    public ForceRetrievalState getTopForceRetrievalState() {
        if (_forceRetrievalState.isEmpty())
            return null;

        return _forceRetrievalState.peek();
    }

    public void endForceRetrieval() {
        _game.getModifiersEnvironment().removeEndOfForceRetrieval();
        _forceRetrievalState.pop();
    }


    //
    // Draw destiny state info
    //
    public void beginDrawDestiny(DrawDestinyEffect drawDestinyEffect) {
        int id = _drawDestinyState.size();
        _drawDestinyState.push(new DrawDestinyState(id, drawDestinyEffect));
    }

    /**
     * Records that the specified player just drew destiny during the specified action (the draw's results are about to
     * be applied by that action).
     * @param playerId the player who drew destiny
     * @param action the action drawing destiny
     */
    public void destinyJustDrawnDuringAction(String playerId, com.gempukku.swccgo.logic.timing.Action action) {
        _lastDestinyDrawPlayer = playerId;
        _lastDestinyDrawRootAction = rootAction(action);
    }

    /**
     * Determines if the most recent destiny draw was drawn by the specified player during the same top-level action as
     * the specified action (for example "opponent's just drawn destiny result about to make your starship 'hit' or lost").
     * @param playerId the player
     * @param action the action (or sub-action) causing the result
     * @return true or false
     */
    public boolean isDestinyJustDrawnDuringAction(String playerId, com.gempukku.swccgo.logic.timing.Action action) {
        return action != null && _lastDestinyDrawRootAction != null && playerId != null
                && playerId.equals(_lastDestinyDrawPlayer) && _lastDestinyDrawRootAction == rootAction(action);
    }

    private static com.gempukku.swccgo.logic.timing.Action rootAction(com.gempukku.swccgo.logic.timing.Action action) {
        com.gempukku.swccgo.logic.timing.Action root = action;
        while (root instanceof com.gempukku.swccgo.logic.actions.SubAction
                && ((com.gempukku.swccgo.logic.actions.SubAction) root).getParentAction() != null) {
            root = ((com.gempukku.swccgo.logic.actions.SubAction) root).getParentAction();
        }
        return root;
    }

    public DrawDestinyState getTopDrawDestinyState() {
        if (_drawDestinyState.isEmpty())
            return null;

        return _drawDestinyState.peek();
    }

    public void endDrawDestiny() {
        _game.getModifiersEnvironment().removeEndOfDrawDestiny();
        _game.getActionsEnvironment().removeEndOfDrawDestinyActionProxies();
        _drawDestinyState.pop();
    }

    public void beginEachDrawnDestiny(DrawDestinyEffect drawDestinyEffect) {
        int id = _eachDrawnDestinyState.size();
        _eachDrawnDestinyState.push(new EachDrawnDestinyState(id, drawDestinyEffect));
    }

    public EachDrawnDestinyState getTopEachDrawnDestinyState() {
        if (_eachDrawnDestinyState.isEmpty())
            return null;

        return _eachDrawnDestinyState.peek();
    }

    public void endEachDrawnDestiny() {
        _game.getModifiersEnvironment().removeEndOfEachDrawnDestiny();
        _eachDrawnDestinyState.pop();
    }

    //
    // Epic Event state info
    //
    public void beginEpicEvent(EpicEventState epicEventState) {
        _epicEventState = epicEventState;
        if (epicEventState == null || epicEventState.getEpicEventType() != EpicEventState.Type.ATTACK_RUN)
            return;
        PhysicalCard event = epicEventState.getEpicEvent();
        if (event == null || _game == null || _game.getAchievementListener() == null)
            return;
        _game.getAchievementListener().onFact(_game, event.getOwner(), "attack-run");
    }

    public EpicEventState getEpicEventState() {
        return _epicEventState;
    }

    public boolean isDuringEpicEvent() {
        return _epicEventState != null;
    }

    public boolean isDuringAttackRun() {
        return _epicEventState != null && _epicEventState.getEpicEventType() == EpicEventState.Type.ATTACK_RUN;
    }

    public void finishEpicEvent() {
        if (_epicEventState != null) {
            _epicEventState = null;

            _game.getModifiersEnvironment().removeEndOfEpicEvent();
        }
    }

    //
    // Blow away info
    //
    public void beginBlowAway(BlowAwayEffect blowAwayEffect) {
        int id = _blowAwayState.size();
        _blowAwayState.push(new BlowAwayState(id, blowAwayEffect));
    }

    public BlowAwayState getTopBlowAwayState() {
        if (_blowAwayState.isEmpty())
            return null;

        return _blowAwayState.peek();
    }

    public void endBlowAway() {
        _game.getModifiersEnvironment().removeEndOfBlowAway();
        _game.getActionsEnvironment().removeEndOfBlowAwayActionProxies();
        _blowAwayState.pop();
    }

    //
    // Sabacc state info
    //
    public void beginSabacc(PhysicalCard sabaccInterrupt, PhysicalCard sabaccPlayer1, PhysicalCard sabaccPlayer2) {
        _sabaccState = new SabaccState(getDarkPlayer(), getLightPlayer(), sabaccInterrupt, sabaccPlayer1, sabaccPlayer2);

        // Tell user interface to show sabacc area
        for (GameStateListener listener : getAllGameStateListeners())
            listener.startSabacc();
    }

    public SabaccState getSabaccState() {
        return _sabaccState;
    }

    public boolean isDuringSabacc() {
        return (_sabaccState !=null);
    }

    public void revealSabaccHands() {
        if (_sabaccState != null) {
            _sabaccState.setHandsRevealed(true);

            List<PhysicalCard> darkSabaccHand = getSabaccHand(getDarkPlayer());
            List<PhysicalCard> lightSabaccHand = getSabaccHand(getLightPlayer());

            // Tell user interface to remove cards from sabacc hands
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardsRemoved(getDarkPlayer(), darkSabaccHand);

            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardsRemoved(getLightPlayer(), lightSabaccHand);

            // The stats object is only recomputed when the engine stops for a decision, so refresh
            // it before resending it here, otherwise the totals just revealed could be stale.
            getGame().getGameStats().updateGameStats(getGame());

            // Tell user interface to hide sabacc hands area and show revealed sabacc hands area
            for (GameStateListener listener : getAllGameStateListeners()) {
                listener.revealSabaccHands();
                // Send the game stats since each players revealed sabacc hands are now visible
                listener.sendGameStats(getGame().getGameStats());
            }

            // Change zone of cards in sabacc hands to revealed sabacc hands
            for (PhysicalCard sabaccCard : darkSabaccHand)
                sabaccCard.setZone(Zone.REVEALED_SABACC_HAND);

            for (PhysicalCard sabaccCard : lightSabaccHand)
                sabaccCard.setZone(Zone.REVEALED_SABACC_HAND);

            // Tell user interface to add cards to revealed sabacc hands
            for (GameStateListener listener : getAllGameStateListeners())
                for (PhysicalCard sabaccCard : darkSabaccHand)
                    listener.cardCreated(sabaccCard, this, false);

            for (GameStateListener listener : getAllGameStateListeners())
                for (PhysicalCard sabaccCard : lightSabaccHand)
                    listener.cardCreated(sabaccCard, this, false);
        }
    }

    public void endSabacc() {
        if (_sabaccState != null) {
            _game.getModifiersEnvironment().removeEndOfSabacc();
            _sabaccState = null;
            // Tell user interface to hide sabacc area
            for (GameStateListener listener : getAllGameStateListeners())
                listener.finishSabacc();
        }
    }

    //
    // Asteroid destiny draw state info
    //
    public void beginAsteroidDestinyDraw(PhysicalCard starship, PhysicalCard location) {
        _asteroidDestinyDrawState = new AsteroidDestinyDrawState(starship, location);
    }

    public PhysicalCard getStarshipDrawingAsteroidDestinyAgainst() {
        return (_asteroidDestinyDrawState != null ? _asteroidDestinyDrawState.getStarship() : null);
    }

    public PhysicalCard getLocationDrawingAsteroidDestinyAt() {
        return (_asteroidDestinyDrawState != null ? _asteroidDestinyDrawState.getLocation() : null);
    }

    public void endAsteroidDestinyDraw() {
        _asteroidDestinyDrawState = null;
    }

    //
    // Movement destiny draw state info
    //
    public void beginMovementDestinyDraw(PhysicalCard starship, PhysicalCard location) {
        _movementDestinyDrawState = new MovementDestinyDrawState(starship, location);
    }

    public PhysicalCard getStarshipDrawingMovementDestinyAgainst() {
        return (_movementDestinyDrawState != null ? _movementDestinyDrawState.getStarship() : null);
    }

    public PhysicalCard getLocationDrawingMovementDestinyAt() {
        return (_movementDestinyDrawState != null ? _movementDestinyDrawState.getLocation() : null);
    }

    public void endMovementDestinyDraw() {
        _movementDestinyDrawState = null;
    }


    //
    // Search party state info
    //
    public void beginSearchParty(Collection<PhysicalCard> searchParty, PhysicalCard location) {
        _searchPartyState = new SearchPartyState(searchParty, location);
    }

    public List<PhysicalCard> getSearchParty() {
        return (_searchPartyState != null ? _searchPartyState.getSearchParty() : Collections.<PhysicalCard>emptyList());
    }

    public PhysicalCard getSearchPartyLocation() {
        return (_searchPartyState != null ? _searchPartyState.getLocation() : null);
    }

    public boolean isDuringSearchParty() {
        return (_searchPartyState !=null);
    }

    public void finishSearchParty() {
        if (_searchPartyState != null)
            _searchPartyState = null;
    }

    //
    // Weapon firing state info
    //
    public void beginWeaponFiring(PhysicalCard weaponFiring, SwccgBuiltInCardBlueprint permanentWeapon) {
        _weaponFiringState = new WeaponFiringState(_game, weaponFiring, permanentWeapon);
        if (_separatelyOrCombinedFiringState != null) {
            _separatelyOrCombinedFiringState.markFiringInitiated();
        }
    }

    public void beginCombinedWeaponFiring() {
        // _weaponFiringState = new WeaponFiringState(true);
    }

    public WeaponFiringState getWeaponFiringState() {
        return _weaponFiringState;
    }

    public boolean isDuringWeaponFiring() {
        return (_weaponFiringState != null);
    }

    public void finishWeaponFiring() {
        if (_weaponFiringState != null) {
            _game.getModifiersEnvironment().removeEndOfWeaponFiring();
            _game.getActionsEnvironment().removeEndOfWeaponFiringActionProxies();
            _weaponFiringState = null;
        }
    }

    /**
     * Begins a Targeting Computer-style fire-twice separately-or-combined action.
     * Both shots are one overall action (no top-level actions between shots).
     */
    public void beginSeparatelyOrCombinedFiring(PhysicalCard device, PhysicalCard weapon, boolean combined) {
        _separatelyOrCombinedFiringState = new SeparatelyOrCombinedFiringState(device, weapon, combined);
    }

    public SeparatelyOrCombinedFiringState getSeparatelyOrCombinedFiringState() {
        return _separatelyOrCombinedFiringState;
    }

    public void finishSeparatelyOrCombinedFiring() {
        _separatelyOrCombinedFiringState = null;
    }

    /**
     * Begins Premiere Combined Attack (1_75): two or more starship weapons fire as one interrupt action.
     * Destiny DRAWS are added together; each weapon then applies that shared total with its own
     * total-weapon-destiny modifiers. Results are applied only after all participating weapons have fired.
     */
    public void beginCombinedAttackFiring(PhysicalCard source, PhysicalCard target, java.util.List<PhysicalCard> weaponsInOrder) {
        _combinedAttackFiringState = new CombinedAttackFiringState(source, target, weaponsInOrder);
    }

    public CombinedAttackFiringState getCombinedAttackFiringState() {
        return _combinedAttackFiringState;
    }

    public void finishCombinedAttackFiring() {
        _combinedAttackFiringState = null;
    }

    //
    // Tractor beam state info
    //
    public void beginUsingTractorBeam(PhysicalCard tractorBeam) {
        _usingTractorBeamState = new UsingTractorBeamState(_game, tractorBeam);
    }

    public UsingTractorBeamState getUsingTractorBeamState() {
        return _usingTractorBeamState;
    }

    public boolean isDuringUsingTractorBeam() {
        return (_usingTractorBeamState != null);
    }

    public void finishUsingTractorBeam() {
        if (_usingTractorBeamState != null) {
            _game.getModifiersEnvironment().removeEndOfTractorBeam();
            _usingTractorBeamState = null;
        }
    }

    /**
     * Determines if the specified player as deployed any Death Star location or Death Star II location this game.
     * @param playerId the player
     * @return true or false
     */
    public boolean isDeployedDeathStarLocation(String playerId) {
        return playerState(playerId).deployedDeathStarLocation;
    }

    /**
     * Sets that the specified player has deployed a Death Star location or Death Star II location this game.
     * @param playerId the player
     */
    public void setDeployedDeathStarLocation(String playerId) {
        playerState(playerId).deployedDeathStarLocation = true;
    }

    /**
     * Determines if the specified player as deployed any Ahch-To location or Dagobah location this game.
     * @param playerId the player
     * @return true or false
     */
    public boolean isDeployedAhchToDagobahLocation(String playerId) {
        return playerState(playerId).deployedAhchToDagobahLocation;
    }

    /**
     * Sets that the specified player has deployed an Ahch-To location or Dagobah location this game.
     * @param playerId the player
     */
    public void setDeployedAhchToDagobahLocation(String playerId) {
        playerState(playerId).deployedAhchToDagobahLocation = true;
    }

    public boolean hasPlayedCriticalMission(String playerId) {
        return playerState(playerId).playedCriticalMission;
    }

    public void setPlayedCriticalMission(String playerId) {
        playerState(playerId).playedCriticalMission = true;
    }

    public PhysicalCard getObjectivePlayed(String playerId) {
        return playerState(playerId).objective;
    }

    public void setObjectivePlayed(String playerId, PhysicalCard objective) {
        playerState(playerId).objective = objective;
    }

    public PhysicalCard getStartingInterruptPlayed(String playerId) {
        return playerState(playerId).startingInterrupt;
    }

    /** Returns whether the player successfully played an Epic Event during starting-card setup. */
    public boolean hasPlayedStartingEpicEvent(String playerId) {
        return _playersWhoPlayedStartingEpicEvent.contains(playerId);
    }

    public void recordStartingEpicEventPlayed(String playerId) {
        _playersWhoPlayedStartingEpicEvent.add(playerId);
    }

    public void setStartingInterruptPlayed(String playerId, PhysicalCard startingInterrupt) {
        playerState(playerId).startingInterrupt = startingInterrupt;
    }

    public PhysicalCard getRep(String playerId) {
        return playerState(playerId).rep;
    }

    public void setRep(String playerId, PhysicalCard rep) {
        playerState(playerId).rep = rep;
    }

    /**
     * Gets the card's revealed by the specified player after deploying Starting Effect.
     * @param playerId the player
     * @return the revealed cards
     */
    public List<PhysicalCard> getCardsRevealedAfterStartingEffect(String playerId) {
        return playerState(playerId).revealedAfterStartingEffect;
    }

    /**
     * Gets the Renegade planet, or null if there is none.
     * @return the Renegade planet, or null
     */
    public String getRenegadePlanet() {
        return _renegadePlanet;
    }

    /**
     * Sets the Renegade planet.
     * @param renegadePlanet the Renegade planet
     */
    public void setRenegadePlanet(String renegadePlanet) {
        _renegadePlanet = renegadePlanet;
    }

    /**
     * Gets the Subjugated planet, or null if there is none.
     * @return the Subjugated planet, or null
     */
    public String getSubjugatedPlanet() {
        return _subjugatedPlanet;
    }

    /**
     * Sets the Subjugated planet.
     * @param subjugatedPlanet the Subjugated planet
     */
    public void setSubjugatedPlanet(String subjugatedPlanet) {
        _subjugatedPlanet = subjugatedPlanet;
    }

    /**
     * Adds a card as being an apprentice.
     */
    public void addApprentice(PhysicalCard card) {
        Set<Persona> personas = card.getBlueprint().getPersonas();
        if (!personas.isEmpty()) {
            _apprenticePersonas.addAll(card.getBlueprint().getPersonas());
        }
        else if (card.getBlueprint().getUniqueness() == Uniqueness.UNIQUE) {
            _apprenticeTitles.addAll(card.getBlueprint().getTitles());
        }
    }

    /**
     * Adds a card as being an apprentice.
     */
    public boolean isApprentice(PhysicalCard card) {
        if (card.getBlueprint().getCardCategory() != CardCategory.CHARACTER)
            return false;

        for (Persona persona : card.getBlueprint().getPersonas()) {
            if (_apprenticePersonas.contains(persona)) {
                return true;
            }
        }
        if (card.getBlueprint().getUniqueness() == Uniqueness.UNIQUE) {
            for (String title : card.getBlueprint().getTitles()) {
                if (_apprenticeTitles.contains(title)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Removes a card as being an apprentice.
     */
    public void removeApprentice(PhysicalCard card) {
        Set<Persona> personas = card.getBlueprint().getPersonas();
        if (!personas.isEmpty()) {
            _apprenticePersonas.removeAll(card.getBlueprint().getPersonas());
        }
        else if (card.getBlueprint().getUniqueness() == Uniqueness.UNIQUE) {
            _apprenticeTitles.removeAll(card.getBlueprint().getTitles());
        }
    }

    public void playerDrawsCardsIntoStartingHandFromReserveDeck(String player, int openingHandSize) {
        // Make sure no 'insert' card is revealed during drawing of starting hand
        for (int i = 0; i < openingHandSize; ++i) {
            List<PhysicalCard> reserveDeck = getReserveDeck(player, true);
            if (reserveDeck.size() < 2) {
                return;
            }
            PhysicalCard card = reserveDeck.get(reserveDeck.size() - 1);
            removeCardsFromZone(Collections.singleton(card));
            addCardToZone(card, Zone.HAND, player);
        }
        shuffleReserveDeck(player);
    }

    public void playerActivatesForce(String player, boolean firstActivated, boolean lastActivated) {
        boolean doNotSkipListenerUpdates = _game.getModifiersQuerying().hasFlagActive(this, ModifierFlag.DO_NOT_SKIP_LISTENER_UPDATES_DURING_FORCE_ACTIVATION, player);

        List<PhysicalCard> deck = _reserveDecks.get(player);
        if (!deck.isEmpty()) {
            PhysicalCard card = deck.get(0);
            removeCardsFromZone(Collections.singleton(card), !doNotSkipListenerUpdates && !firstActivated, !doNotSkipListenerUpdates && !lastActivated);
            boolean insertCardFound = isInsertCardFound();
            addCardToTopOfZone(card, Zone.FORCE_PILE, player, true, !doNotSkipListenerUpdates && !firstActivated, !doNotSkipListenerUpdates && !lastActivated && !insertCardFound);
        }
    }

    public void playerUsesForce(String player, boolean firstUsed, boolean lastUsed) {
        List<PhysicalCard> forcePile = _forcePiles.get(player);
        if (!forcePile.isEmpty()) {
            PhysicalCard card = forcePile.get(0);
            removeCardsFromZone(Collections.singleton(card), !firstUsed, !lastUsed);
            addCardToTopOfZone(card, Zone.USED_PILE, player, true, !firstUsed, !lastUsed);
        }
    }

    public void shuffleReserveDeck(String player) {
        shufflePile(player, Zone.RESERVE_DECK);
    }

    /**
     * Cards currently being revealed from a deck, pile, or stack (AR: they remain in that pile
     * until moved, shuffled, etc.). Shuffle and leaving the pile end revealed-state.
     */
    public int markCardsRevealedFromPile(Collection<? extends PhysicalCard> cards) {
        int id = ++_nextPileRevealId;
        _pileReveals.put(id, new HashSet<>(cards));
        return id;
    }

    /** Ends only this reveal; a containing reveal can still identify the same card. */
    public void endPileReveal(int id) {
        _pileReveals.remove(id);
    }

    public boolean isCardRevealedFromPile(PhysicalCard card) {
        return card != null && _pileReveals.values().stream().anyMatch(cards -> cards.contains(card));
    }


    /**
     * Moves all cards from Force Pile into Frozen Pile (order preserved). Used by Frozen Assets.
     */
    public void moveForcePileToFrozenPile(String playerId) {
        List<PhysicalCard> forcePile = new LinkedList<PhysicalCard>(_forcePiles.get(playerId));
        for (PhysicalCard card : forcePile) {
            removeCardFromZone(card);
            addCardToZone(card, Zone.FROZEN_PILE, playerId);
        }
    }

    /**
     * Moves frozen Force from Frozen Pile onto Force Pile (order preserved). Skips Frozen Assets marker.
     */
    public void moveFrozenPileToForcePile(String playerId) {
        List<PhysicalCard> frozenPile = new LinkedList<PhysicalCard>(_frozenPiles.get(playerId));
        for (PhysicalCard card : frozenPile) {
            if (isFrozenAssets(card))
                continue;
            removeCardFromZone(card);
            addCardToZone(card, Zone.FORCE_PILE, playerId);
        }
    }



    public void shufflePile(String player, Zone zone) {
        if (zone!=Zone.RESERVE_DECK && zone!=Zone.FORCE_PILE
                && zone!=Zone.USED_PILE && zone!=Zone.LOST_PILE)
            return;

        List<PhysicalCard> cardsInPile = getZoneCards(player, zone);
        // Shuffling ends reveals even when the pile contains only one card.
        for (Set<PhysicalCard> reveal : _pileReveals.values()) reveal.removeAll(cardsInPile);
        if (cardsInPile.size() > 1) {
            // Tell game listener to remove top card before shuffling
            PhysicalCard topCard = cardsInPile.get(0);
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardsRemoved(player, Collections.singleton(topCard));

            topCard.setZone(zone);
            // Keep shuffling until top card in pile is not an "inserted" card,
            // or minimum times to shuffle reached.
            int minTimesToShuffle = (cardsInPile.size() / 30) + 1;
            int timesShuffled = 0;
            do {
                Collections.shuffle(cardsInPile, _shuffleRandom);
                timesShuffled++;
                topCard = cardsInPile.get(0);
            } while (timesShuffled < minTimesToShuffle || topCard.isInserted());

            Zone topZone = GameUtils.getZoneTopFromZone(zone);
            cardsInPile.get(0).setZone(topZone);
            _tableChangedSinceStatsSent = true;
            // AR: the act of shuffling ends revealed-state for every card in the pile.


            // Tell game listener to create top card after shuffling
            for (GameStateListener listener : getAllGameStateListeners())
                listener.cardCreated(cardsInPile.get(0), this, false);
        }
    }
    public void shuffleCardsIntoPile(Collection<? extends PhysicalCard> cards, String zoneOwner, Zone zone) {
        if (zone!=Zone.RESERVE_DECK && zone!=Zone.FORCE_PILE
                && zone!=Zone.USED_PILE && zone!=Zone.LOST_PILE)
            return;

        for (PhysicalCard card : cards) {
            addCardToZone(card, zone, zoneOwner);
        }

        shufflePile(zoneOwner, zone);
    }

    private Collection<GameStateListener> getAllGameStateListeners() {
        return _game.getAllGameStateListeners();
    }

    public boolean isTableChangedSinceStatsSent() {
        return _tableChangedSinceStatsSent;
    }

    public void sendGameStats(GameStats gameStats) {
        for (GameStateListener listener : getAllGameStateListeners())
            listener.sendGameStats(gameStats);

        _tableChangedSinceStatsSent = false;
    }
}
