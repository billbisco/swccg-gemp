package com.gempukku.swccgo.game;

import com.gempukku.swccgo.achievements.AchievementAnnounce;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.AchievementGrants;
import com.gempukku.swccgo.achievements.AchievementSwitch;
import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.achievements.EarnedAchievement;
import com.gempukku.swccgo.PrivateInformationException;
import com.gempukku.swccgo.SubscriptionConflictException;
import com.gempukku.swccgo.SubscriptionExpiredException;
import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.chat.ChatCommandErrorException;
import com.gempukku.swccgo.chat.ChatRoomMediator;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.seats.BotLoopGuard;
import com.gempukku.swccgo.ai.seats.BotThreads;
import com.gempukku.swccgo.ai.seats.MultiSeatAi;
import com.gempukku.swccgo.ai.seats.SafeAnswers;
import com.gempukku.swccgo.ai.seats.SeatPace;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.MovementDirection;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierCollector;
import com.gempukku.swccgo.logic.modifiers.ModifierCollectorImpl;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.game.save.DecisionApplier;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.DecisionRecords;
import com.gempukku.swccgo.game.capture.GameCapture;
import com.gempukku.swccgo.game.capture.GameCaptures;
import com.gempukku.swccgo.game.capture.GameTape;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.google.common.base.Objects;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class SwccgGameMediator {
    private static final Logger LOG = LogManager.getLogger(SwccgGameMediator.class);
    private BotLoopGuard _botLoopGuard;
    /** The players in the order they were given: the order in which bots are asked. */
    private final List<String> _seatOrder = new ArrayList<String>();
    /** More than two seats: bots answer on their own threads, one answer at a time (docs/multiplayer-bots.md). */
    private boolean _manySeats;
    private final Map<String, SwccgAiController> _manySeatBots = new HashMap<String, SwccgAiController>();
    private final Set<String> _botsGivenUp = new HashSet<String>();
    private String _lastBot;
    private int _botFailures;
    private boolean _botsScheduled;
    private boolean _waitsForOtherBots;
    private static final int BOTS_ONLY_ROUNDS = Integer.getInteger("gemp.botsOnlyRounds", 80);
    private final java.util.function.BooleanSupplier _isOver = this::isOver;
    private static final long BOTS_TURN_NANOS = 15_000_000L;
    /** Real time spent on bots and people, only with more than two seats. */
    private SeatPace _pace;
    private long _botsScheduledAt;
    private final Map<String, Long> _askedAt = new HashMap<String, Long>();
    // Any single decision that holds the game's write lock longer than this is logged with
    // enough context (game, player, decision, answer, phase) to find it in the replay.
    private static final long SLOW_ACTION_THRESHOLD_MS = 1000;

    private Map<String, GameCommunicationChannel> _communicationChannels = Collections.synchronizedMap(new HashMap<String, GameCommunicationChannel>());
    /** When the page of someone whose channel was dropped last asked for news. */
    private final Map<String, Long> _lastSeen = new java.util.concurrent.ConcurrentHashMap<>();
    private final long _onServerSince = System.currentTimeMillis();
    private DefaultUserFeedback _userFeedback;
    private SwccgGame _swccgoGame;
    /** The setup the game was created with (#116), recorded with its history. */
    private volatile com.gempukku.swccgo.game.setup.GameSetup _gameSetup;
    private volatile String _gameRulesSummary;
    private Map<String, Integer> _playerClocks = new HashMap<String, Integer>();
    private Map<String, Long> _decisionQuerySentTimes = new HashMap<String, Long>();
    private Set<SwccgGameParticipant> _playersPlaying = new java.util.LinkedHashSet<SwccgGameParticipant>();

    private String _gameId;
    private int _maxSecondsForGamePerPlayer;
    private boolean _allowSpectators;
    private boolean _cancelIfNoActions;
    private boolean _cancellable;
    private boolean _allowExtendGameTimer;
    private int _playerDecisionTimeoutPeriod; // in milliseconds
    private boolean _disablePlayerDecisionTimer;
    private int _secondsGameTimerExtended;
    private boolean _isPrivate;
    private League _league;
    private String _tournamentName;
    private Integer _leaguePairingId;
    private ChatRoomMediator _chatRoom;  // For AI player messages

    private ReentrantReadWriteLock _lock = new ReentrantReadWriteLock(true);
    private ReentrantReadWriteLock.ReadLock _readLock = _lock.readLock();
    private ReentrantReadWriteLock.WriteLock _writeLock = _lock.writeLock();
    private int _channelNextIndex;
    private final Object _signingUp = new Object();
    private volatile boolean _destroyed;
    private volatile SaveHooks _saveHooks;
    /** Set after a restart: nobody's time runs before this moment. */
    private long _clocksStandUntil;
    /** What the pages were told last about who is asked: player, and since when. More than two players only. */
    private volatile Map<String, Long> _waitsFor = Collections.emptyMap();
    /** Shorter questions are not told, so that nothing flickers and passes made for a player do not show. */
    private static final long WAIT_TOLD_AFTER_MILLIS = 500;
    private Long _randomSeed;
    private GameCaptures _captures;
    private DecisionRecords _decisions;
    private boolean _decisionFinishHooked;
    /** How the game came here, for a capture; null for a game that can't be played again from its answers. */
    private volatile GameTape _tape;
    private final Map<String, String> _autoPass = new HashMap<String, String>();

    /**
     * Keeps a saved copy of the game up to date (Play now games). Every call is made while this game's write lock
     * (or, for {@link #touched}, its read lock) is held.
     */
    public interface SaveHooks {
        /** The engine has set the game up; no answer has been made yet. */
        void started();

        /** An answer was applied and the game has run on to the next decision. */
        void answered(String playerId, String answer);

        /** A player looked at the game. */
        void touched();
    }

    public SwccgGameMediator(String gameId, SwccgFormat swccgFormat, League league, SwccgGameParticipant[] participants, SwccgCardBlueprintLibrary library, int maxSecondsForGamePerPlayer,
                             boolean allowSpectators, boolean cancelIfNoActions, boolean cancellable, boolean allowExtendGameTimer, int decisionTimeoutSeconds, boolean isPrivate, boolean useBonusAbilities) {
        this(gameId, swccgFormat, null, league, participants, library, maxSecondsForGamePerPlayer, allowSpectators, cancelIfNoActions,
                cancellable, allowExtendGameTimer, decisionTimeoutSeconds, isPrivate, useBonusAbilities);
    }

    /** @param seatPlan who sits where in a game with more than two seats (docs/multiplayer.md); null for a game for two */
    public SwccgGameMediator(String gameId, SwccgFormat swccgFormat, SeatPlan seatPlan, League league, SwccgGameParticipant[] participants, SwccgCardBlueprintLibrary library, int maxSecondsForGamePerPlayer,
                             boolean allowSpectators, boolean cancelIfNoActions, boolean cancellable, boolean allowExtendGameTimer, int decisionTimeoutSeconds, boolean isPrivate, boolean useBonusAbilities) {
        _gameId = gameId;
        _maxSecondsForGamePerPlayer = maxSecondsForGamePerPlayer;
        _allowSpectators = allowSpectators;
        _cancelIfNoActions = cancelIfNoActions;
        _cancellable = cancellable;
        _allowExtendGameTimer = allowExtendGameTimer;
        _playerDecisionTimeoutPeriod = decisionTimeoutSeconds * 1000;
        _league = league;
        _isPrivate = isPrivate;
        if (participants.length < 1)
            throw new IllegalArgumentException("Game can't have less than one participant");

        Map<String, SwccgDeck> decks = new HashMap<String, SwccgDeck>();

        for (SwccgGameParticipant participant : participants) {
            String participantId = participant.getPlayerId();
            decks.put(participantId, participant.getDeck());
            _playerClocks.put(participantId, 0);
            _playersPlaying.add(participant);
        }

        seatBots(participants);
        _userFeedback = new DefaultUserFeedback();
        _userFeedback.setPassWithoutChoice(_manySeats);
        _swccgoGame = new DefaultSwccgGame(swccgFormat, seatPlan, decks, _userFeedback, library, _playerClocks, useBonusAbilities);
        _userFeedback.setGame(_swccgoGame);
        attachBattleAwards();
    }

    /** A mediator for a game for more than two players (docs/multiplayer.md): no league, saves, bonus abilities or achievements. */
    public SwccgGameMediator(String gameId, SwccgFormat swccgFormat, SeatPlan seatPlan, SwccgGameParticipant[] participants, SwccgCardBlueprintLibrary library,
                             int maxSecondsForGamePerPlayer, boolean allowSpectators, int decisionTimeoutSeconds, boolean isPrivate) {
        _gameId = gameId;
        _maxSecondsForGamePerPlayer = maxSecondsForGamePerPlayer;
        _allowSpectators = allowSpectators;
        _cancelIfNoActions = true;
        _cancellable = true;
        _allowExtendGameTimer = true;
        _playerDecisionTimeoutPeriod = decisionTimeoutSeconds * 1000;
        _isPrivate = isPrivate;
        Map<String, SwccgDeck> decks = new LinkedHashMap<String, SwccgDeck>();
        for (SwccgGameParticipant participant : participants) {
            decks.put(participant.getPlayerId(), participant.getDeck());
            _playerClocks.put(participant.getPlayerId(), 0);
            _playersPlaying.add(participant);
        }
        seatBots(participants);
        _userFeedback = new DefaultUserFeedback();
        _userFeedback.setPassWithoutChoice(_manySeats);
        _swccgoGame = new DefaultSwccgGame(swccgFormat, seatPlan, decks, _userFeedback, library, _playerClocks, false);
        _userFeedback.setGame(_swccgoGame);
    }

    /**
     * A mediator for a game loaded from a save. The game is already under way; call {@link #resumeGame()} instead
     * of {@link #startGame()}.
     */
    public SwccgGameMediator(String gameId, League league, SwccgGameParticipant[] participants, SaveRoot root, int maxSecondsForGamePerPlayer,
                             boolean allowSpectators, boolean cancelIfNoActions, boolean cancellable, boolean allowExtendGameTimer, int decisionTimeoutSeconds, boolean isPrivate) {
        _gameId = gameId;
        _maxSecondsForGamePerPlayer = maxSecondsForGamePerPlayer;
        _allowSpectators = allowSpectators;
        _cancelIfNoActions = cancelIfNoActions;
        _cancellable = cancellable;
        _allowExtendGameTimer = allowExtendGameTimer;
        _playerDecisionTimeoutPeriod = decisionTimeoutSeconds * 1000;
        _league = league;
        _isPrivate = isPrivate;
        _playersPlaying.addAll(Arrays.asList(participants));
        seatBots(participants);
        _userFeedback = root.feedback();
        _userFeedback.setPassWithoutChoice(_manySeats);
        _swccgoGame = root.game();
        _playerClocks = root.game().getPlayerClocks();
        if (!_manySeats)
            attachBattleAwards();
    }

    private void seatBots(SwccgGameParticipant[] participants) {
        for (SwccgGameParticipant participant : participants)
            _seatOrder.add(participant.getPlayerId());
        _manySeats = participants.length > 2;
        _botLoopGuard = new BotLoopGuard(participants.length);
        _pace = _manySeats ? new SeatPace() : null;
    }

    /** Tests: treat this game as one with more than two seats, whatever it has. */
    void playBotsOnTheirThreads() {
        _manySeats = true;
        _pace = new SeatPace();
    }

    /** One watcher per game, only while achievements are switched on (achievements.enabled). */
    private void attachBattleAwards() {
        if (_swccgoGame != null && AchievementSwitch.enabled())
            _swccgoGame.setAchievementListener(new BattleAchievementWatcher(this));
    }

    /**
     * More than two seats, after a server restart: carries on the time the save says was used, and gives everyone a while
     * to come back before their time runs again.
     */
    public void restoreClocks(Map<String, Integer> clocks, int extendedMinutes, boolean actionTimerOff, long graceMillis) {
        if (clocks != null)
            _playerClocks.putAll(clocks);
        _secondsGameTimerExtended = extendedMinutes * 60;
        _disablePlayerDecisionTimer = actionTimerOff;
        _clocksStandUntil = System.currentTimeMillis() + graceMillis;
    }

    public void setSaveHooks(SaveHooks saveHooks) {
        _saveHooks = saveHooks;
    }

    /** Makes this game a sabacc table (ticket 89). Call before {@link #startGame()}. */
    public void setSabaccTable(com.gempukku.swccgo.logic.sabacc.SabaccTable sabaccTable) {
        ((com.gempukku.swccgo.logic.timing.DefaultSwccgGame) _swccgoGame).setSabaccTable(sabaccTable);
    }

    private String _campaignPage;

    /**
     * The page of the campaign this game belongs to ("campaign.html"), or null for a game on its own. The campaign's page
     * shows the game inside itself (campaignHost.js), so the Hall never announces it as a new game and its link in the
     * Hall opens the campaign (ticket 1849). For any kind of game a campaign starts.
     */
    public String getCampaignPage() {
        return _campaignPage;
    }

    /** Makes this a campaign's game. Call before {@link #startGame()}, so that no Hall page hears of it first. */
    public void setCampaignPage(String campaignPage) {
        _campaignPage = campaignPage;
    }

    private String _sabaccTableInfo;

    /** What the game page needs to dress a sabacc table (dealer, variant, art), as JSON; null for a normal game. */
    public String getSabaccTableInfo() {
        return _sabaccTableInfo;
    }

    public void setSabaccTableInfo(String sabaccTableInfo) {
        _sabaccTableInfo = sabaccTableInfo;
    }

    /** The game itself (for the sabacc table page, ticket 89). Read it under {@link #readSabaccTable}. */
    public SwccgGame getSwccgGame() {
        return _swccgoGame;
    }

    /** Runs a read of the game under the game's read lock, so the game does not change while it is read. */
    public <T> T readSabaccTable(java.util.function.Supplier<T> reader) {
        _readLock.lock();
        try {
            return reader.get();
        } finally {
            _readLock.unlock();
        }
    }

    /**
     * What a page with an open question asks about it.
     * @param question the id of the question the game waits for from this player; null when there is none or the game is over
     * @param in whether the player is still in the game
     * @param mayEndWithoutThem whether somebody else can end the question: another person, or a clock
     */
    public record QuestionStatus(Integer question, boolean in, boolean mayEndWithoutThem) {
    }

    /** The status of this player's question, or null when the game is busy just now: never waits for it. */
    public QuestionStatus getQuestionStatus(String playerName) {
        if (!_readLock.tryLock())
            return null;
        try {
            AwaitingDecision decision = _swccgoGame.isFinished() ? null : _userFeedback.getAwaitingDecision(playerName);
            return new QuestionStatus(decision == null ? null : decision.getAwaitingDecisionId(), isPlayerStillIn(playerName), _manySeats || !isUntimed());
        } finally {
            _readLock.unlock();
        }
    }

    /** The last lines of the game's log, or null when the game stays busy for this long: it may be stuck. */
    public List<String> getLastMessages(int count, long waitMillis) {
        try {
            if (!_readLock.tryLock(waitMillis, java.util.concurrent.TimeUnit.MILLISECONDS))
                return null;
        } catch (InterruptedException exp) {
            Thread.currentThread().interrupt();
            return null;
        }
        try {
            List<String> all = _swccgoGame.getGameState().getLastMessages();
            return new ArrayList<>(all.subList(Math.max(0, all.size() - count), all.size()));
        } finally {
            _readLock.unlock();
        }
    }

    private final Map<String, Map<String, Object>> _creditLines = new java.util.concurrent.ConcurrentHashMap<>();

    /** What the finished game paid this player in credits, or why it paid nothing (#2001); null when there is nothing to say. */
    public Map<String, Object> getCreditLine(String playerId) {
        return _creditLines.get(playerId);
    }

    public void setCreditLine(String playerId, Map<String, Object> line) {
        _creditLines.put(playerId, line);
    }

    private volatile List<String> _replayIds = Collections.emptyList();

    /** The replays of this game, as the page game.html takes them. Empty until the game has ended, and when none is kept. */
    public List<String> getReplayIds() {
        return _replayIds;
    }

    public void setReplayIds(List<String> replayIds) {
        _replayIds = List.copyOf(replayIds);
    }

    /** Replays that are kept only when somebody reports a problem in the game (GameRecorder.recordForReports). */
    public interface ReportReplays {
        /** They are wanted: kept at the end of the game, or now if it is over. */
        void keep();

        /** The game leaves the server: what nobody wanted is deleted. */
        void close();
    }

    private volatile ReportReplays _reportReplays;

    public void setReportReplays(ReportReplays replays) {
        _reportReplays = replays;
    }

    /** Somebody reports a problem in this game. Does nothing in a game whose replays are kept anyway. */
    public void keepReplaysForReport() {
        ReportReplays replays = _reportReplays;
        if (replays != null)
            replays.keep();
    }

    /** The decision a player is being asked, or null. Call under {@link #readSabaccTable}. */
    public AwaitingDecision getAwaitingDecision(String playerName) {
        return _userFeedback.getAwaitingDecision(playerName);
    }

    /**
     * Lets an AI answer a player's decisions for as long as they pass the test, as the player ("Best values" at a
     * sabacc table: the sabacc AI sets the player's wild and clone cards). Stops at the first decision that fails
     * the test, or after 30 answers.
     * @return how many decisions were answered
     */
    public int answerWithAi(Player player, com.gempukku.swccgo.ai.SwccgAiController ai,
                            java.util.function.Predicate<AwaitingDecision> which) {
        String playerName = player.getName();
        int answered = 0;
        _writeLock.lock();
        try {
            ai.setGame(_swccgoGame);
            while (answered < 30 && !_swccgoGame.isFinished()) {
                AwaitingDecision decision = _userFeedback.getAwaitingDecision(playerName);
                if (decision == null || !which.test(decision))
                    break;
                String answer = ai.decide(playerName, decision, _swccgoGame.getGameState());
                try {
                    _userFeedback.participantDecided(playerName);
                    decision.decisionMade(answer);
                    addTimeSpentOnDecisionToUserClock(playerName);
                    _swccgoGame.carryOutPendingActionsUntilDecisionNeeded();
                    answered(playerName, answer);
                    startClocksForUsersPendingDecision();
                    answered++;
                } catch (DecisionResultInvalidException e) {
                    _userFeedback.sendAwaitingDecision(playerName, decision);
                    break;
                }
            }
        } finally {
            _writeLock.unlock();
        }
        return answered;
    }

    /** The sabacc table this game is played as, or null for a normal game. */
    public com.gempukku.swccgo.logic.sabacc.SabaccTable getSabaccTable() {
        return _swccgoGame != null ? _swccgoGame.getSabaccTable() : null;
    }

    /** Makes this game a Podrace. Call before {@link #startGame()}. */
    public void setPodraceTable(com.gempukku.swccgo.logic.podrace.PodraceTable podraceTable) {
        ((com.gempukku.swccgo.logic.timing.DefaultSwccgGame) _swccgoGame).setPodraceTable(podraceTable);
    }

    /** The Podrace this game is played as, or null for a normal game. */
    public com.gempukku.swccgo.logic.podrace.PodraceTable getPodraceTable() {
        return _swccgoGame != null ? _swccgoGame.getPodraceTable() : null;
    }

    private String _podraceInfo;

    /** What the race page needs to draw the race (racers, target, course), as JSON; null for a normal game. */
    public String getPodraceInfo() {
        return _podraceInfo;
    }

    public void setPodraceInfo(String podraceInfo) {
        _podraceInfo = podraceInfo;
    }

    /** Makes this game a Lightsaber Combat Dueling match. Call before {@link #startGame()}. */
    public void setLightsaberTable(com.gempukku.swccgo.logic.lightsaber.LightsaberTable lightsaberTable) {
        ((com.gempukku.swccgo.logic.timing.DefaultSwccgGame) _swccgoGame).setLightsaberTable(lightsaberTable);
    }

    /** The lightsaber match this game is played as, or null for a normal game. */
    public com.gempukku.swccgo.logic.lightsaber.LightsaberTable getLightsaberTable() {
        return _swccgoGame != null ? _swccgoGame.getLightsaberTable() : null;
    }

    private String _lightsaberInfo;

    /** What the match page needs to draw the match (duelists, target, sites), as JSON; null for a normal game. */
    public String getLightsaberInfo() {
        return _lightsaberInfo;
    }

    public void setLightsaberInfo(String lightsaberInfo) {
        _lightsaberInfo = lightsaberInfo;
    }

    /** Makes this game a Senate debate. Call before {@link #startGame()}. */
    public void setSenateTable(com.gempukku.swccgo.logic.senate.SenateTable senateTable) {
        ((com.gempukku.swccgo.logic.timing.DefaultSwccgGame) _swccgoGame).setSenateTable(senateTable);
    }

    /** The Senate debate this game is played as, or null for a normal game. */
    public com.gempukku.swccgo.logic.senate.SenateTable getSenateTable() {
        return _swccgoGame != null ? _swccgoGame.getSenateTable() : null;
    }

    private String _senateInfo;

    /** What the debate's page needs besides the debate itself (leaders, target), as JSON; null for a normal game. */
    public String getSenateInfo() {
        return _senateInfo;
    }

    public void setSenateInfo(String senateInfo) {
        _senateInfo = senateInfo;
    }

    /** Makes this game a Senate battle. Call before {@link #startGame()}. */
    public void setSenateBattleTable(com.gempukku.swccgo.logic.senatebattle.SenateBattleTable senateBattleTable) {
        ((com.gempukku.swccgo.logic.timing.DefaultSwccgGame) _swccgoGame).setSenateBattleTable(senateBattleTable);
    }

    /** The Senate battle this game is played as, or null for a normal game. */
    public com.gempukku.swccgo.logic.senatebattle.SenateBattleTable getSenateBattleTable() {
        return _swccgoGame != null ? _swccgoGame.getSenateBattleTable() : null;
    }

    private String _senateBattleInfo;

    /** What the page of a Senate battle needs besides the battle itself (leaders, target), as JSON; null for a normal game. */
    public String getSenateBattleInfo() {
        return _senateBattleInfo;
    }

    public void setSenateBattleInfo(String senateBattleInfo) {
        _senateBattleInfo = senateBattleInfo;
    }

    /** Makes this game an asteroid dogfight. Call before {@link #startGame()}. */
    public void setAsteroidTable(com.gempukku.swccgo.logic.asteroid.AsteroidTable asteroidTable) {
        ((com.gempukku.swccgo.logic.timing.DefaultSwccgGame) _swccgoGame).setAsteroidTable(asteroidTable);
    }

    /** The asteroid dogfight this game is played as, or null for a normal game. */
    public com.gempukku.swccgo.logic.asteroid.AsteroidTable getAsteroidTable() {
        return _swccgoGame != null ? _swccgoGame.getAsteroidTable() : null;
    }

    private String _asteroidInfo;

    /** What the page of a dogfight needs besides the dogfight itself (ships), as JSON; null for a normal game. */
    public String getAsteroidInfo() {
        return _asteroidInfo;
    }

    public void setAsteroidInfo(String asteroidInfo) {
        _asteroidInfo = asteroidInfo;
    }

    /** Makes this game Never Tell Me The Odds. Call before {@link #startGame()}. */
    public void setOddsTable(com.gempukku.swccgo.logic.odds.OddsTable oddsTable) {
        ((com.gempukku.swccgo.logic.timing.DefaultSwccgGame) _swccgoGame).setOddsTable(oddsTable);
    }

    /** The game of Never Tell Me The Odds this game is played as, or null for a normal game. */
    public com.gempukku.swccgo.logic.odds.OddsTable getOddsTable() {
        return _swccgoGame != null ? _swccgoGame.getOddsTable() : null;
    }

    private String _oddsInfo;

    /** What the page of Never Tell Me The Odds needs besides the game itself (who plays which side), as JSON; null for a normal game. */
    public String getOddsInfo() {
        return _oddsInfo;
    }

    public void setOddsInfo(String oddsInfo) {
        _oddsInfo = oddsInfo;
    }

    /** Where this game is kept when something goes wrong in it. Call before {@link #startGame()} or {@link #resumeGame()}. */
    public void setCaptures(GameCaptures captures) {
        _captures = captures;
    }

    /** Where the decision record is kept. Call before {@link #startGame()} or {@link #continueTape}. */
    public void setDecisionRecords(DecisionRecords records) {
        _decisions = records;
    }

    private GameSaveHeader.MiniGame _miniGame;

    /** What this mini-game was set up with, for the decision record's header. Call before {@link #startGame()}. */
    public void setMiniGame(GameSaveHeader.MiniGame miniGame) {
        _miniGame = miniGame;
    }

    /** What this mini-game was set up with, or null. */
    public GameSaveHeader.MiniGame getMiniGame() {
        return _miniGame;
    }

    private java.util.Date _started = new java.util.Date();

    /** When the game began, also before a restart. */
    public java.util.Date getStarted() {
        return _started;
    }

    /** A game that goes on from its save: what was played before. */
    public void continueTape(GameSaveHeader header, DecisionLog log) {
        if (header.createdAt > 0)
            _started = new java.util.Date(header.createdAt);
        if (_swccgoGame.useBonusAbilities())
            header.bonusAbilities = true;
        _tape = new GameTape(header, log.getEntries());
        rememberDecisions(header, log);
    }

    /** From its first answer on, a game is remembered. The decision record is written as it goes and kept after the end. */
    private void startTape() {
        if (_captures == null && _decisions == null)
            return;
        if (_randomSeed == null)
            setRandomSeed(new java.util.Random().nextLong());
        GameSaveHeader header = new GameSaveHeader();
        header.gameId = _gameId;
        header.formatCode = _gameSetup != null ? _gameSetup.getFormatCode() : getFormat().getCode();
        header.gameSetup = _gameSetup != null ? _gameSetup.toJson() : null;
        header.seed = _randomSeed;
        header.startingCredits = _swccgoGame.getGameState().getStartingCredits();
        header.bonusAbilities = _swccgoGame.useBonusAbilities() ? true : null;
        header.buildCommit = SaveBuild.current().getBuildCommit();
        header.createdAt = System.currentTimeMillis();
        SeatPlan plan = _swccgoGame.getGameState().getSeatsInPlay() == null ? null : _swccgoGame.getGameState().getSeatsInPlay().getPlan();
        header.mode = plan == null ? null : plan.getMode().getId();
        for (String player : _seatOrder)
            for (SwccgGameParticipant participant : _playersPlaying)
                if (participant.getPlayerId().equals(player)) {
                    GameSaveHeader.Seat seat = GameSaveHeader.seat(player, player, Player.isBot(player) ? player : null, participant.getDeck());
                    seat.side = plan == null || plan.getSeat(player) == null || plan.getSeat(player).getDeckSide() == null
                            ? null : plan.getSeat(player).getDeckSide().name();
                    header.seats.add(seat);
                }
        header.table = _miniGame;
        boolean canBeMadeAgain = _miniGame != null ? _miniGame.canBeMadeAgain() : getSabaccTable() == null;
        if (_captures != null && canBeMadeAgain)
            _tape = new GameTape(header);
        rememberDecisions(header, null);
    }

    /** Opens the decision record and keeps it when the game ends. A campaign's sabacc table has one, but no tape. */
    private void rememberDecisions(GameSaveHeader header, DecisionLog existing) {
        DecisionRecords records = _decisions;
        if (records == null)
            return;
        try {
            if (existing == null)
                records.begin(header);
            else
                records.continueFrom(header, existing);
        } catch (RuntimeException e) {
            LOG.error("Game " + _gameId + " has no decision record", e);
            return;
        }
        if (_decisionFinishHooked)
            return;
        _decisionFinishHooked = true;
        addGameResultListener(new GameResultListener() {
            private boolean _done;

            @Override
            public void gameFinished(String winner, String winReason, Map<String, String> losers, String winnerSide, String loserSide) {
            }

            @Override
            public void gameFinishedForSeats(SeatPlan seats, java.util.List<String> winners, String winReason, Map<String, String> losers) {
            }

            @Override
            public void gameCancelled() {
                end();
            }

            private void end() {
                if (_done)
                    return;
                _done = true;
                try {
                    records.finish(_gameId, _swccgoGame);
                } catch (RuntimeException e) {
                    LOG.error("Game " + _gameId + " decision record was not closed", e);
                }
            }
        });
    }

    private void trying(String playerId, String answer, AwaitingDecision decision) {
        GameTape tape = _tape;
        if (tape != null)
            tape.trying(playerId, answer, decision);
    }

    /**
     * Keeps this game as it is now, so that it can be played again. Needs no lock: a stuck game can be captured too.
     * @return the capture's id, or null when there is none
     */
    public String capture(String kind, Throwable failure) {
        return capture(null, kind, failure);
    }

    /** @param id the id to keep it under, or null for a new one */
    public String capture(String id, String kind, Throwable failure) {
        return capture(id, kind, failure, null);
    }

    /** @param moment the place in the log that it is about (BugReports.moment), or null */
    public String capture(String id, String kind, Throwable failure, String moment) {
        return _captures == null ? null : _captures.keep(_tape, id, kind, failure, moment);
    }

    /** The seed set with {@link #setRandomSeed}, or null. */
    public Long getRandomSeed() {
        return _randomSeed;
    }

    /** Sets the game's random seed. Call before {@link #startGame()}. */
    public void setRandomSeed(long seed) {
        _randomSeed = seed;
        _swccgoGame.getGameState().setRandomSeed(seed);
    }

    /** The game, its decisions and its bots, for saving. Call with the write lock held. */
    public SaveRoot getSaveRoot() {
        Map<String, SwccgAiController> bots = new HashMap<String, SwccgAiController>();
        for (SwccgGameParticipant participant : _playersPlaying) {
            SwccgAiController ai = AiRegistry.get(_gameId, participant.getPlayerId());
            if (ai != null)
                bots.put(participant.getPlayerId(), ai);
        }
        return new SaveRoot((DefaultSwccgGame) _swccgoGame, _userFeedback, bots);
    }

    /** This game's write lock: held while the game changes. */
    public ReentrantReadWriteLock.WriteLock getWriteLock() {
        return _writeLock;
    }

    /** Not everybody may watch: only its players, those named by the host, and administrators. */
    public boolean isPrivate() { return _isPrivate;};

    private volatile Set<String> _watchers = Set.of();

    /** Who may watch a private game, by name. */
    public void setWatchers(Collection<String> names) {
        Set<String> watchers = new HashSet<String>();
        for (String name : names)
            watchers.add(name.toLowerCase(Locale.ROOT));
        _watchers = watchers;
    }

    /** Whether this player may see the game: everything that shows a game asks this. */
    public boolean canWatch(Player player) {
        return isPlayerPlaying(player.getName()) || maySpectate(player);
    }

    /** Whether this player may watch a game that they don't play in. */
    public boolean maySpectate(Player player) {
        if (player.hasType(Player.Type.ADMIN))
            return true;
        if (_swccgoGame.getFormat().isPlaytesting() && !player.hasType(Player.Type.PLAYTESTER))
            return false;
        if (_isPrivate)
            return _watchers.contains(player.getName().toLowerCase(Locale.ROOT));
        return _allowSpectators || player.hasType(Player.Type.COMMENTATOR);
    }

    public boolean isDestroyed() {
        return _destroyed;
    }

    public void destroy() {
        if (!_destroyed && _pace != null)
            LOG.info("Pace of game " + _gameId + " with " + _seatOrder.size() + " seats: " + getPace());
        _destroyed = true;
        ReportReplays replays = _reportReplays;
        if (replays != null)
            replays.close();
    }

    public String getGameId() {
        return _gameId;
    }

    /**
     * Set the chat room for AI player messages.
     * When set, AI chat messages will appear as player messages (blue) instead of system messages.
     *
     * @param chatRoom the chat room mediator for this game
     */
    public void setChatRoom(ChatRoomMediator chatRoom) {
        _chatRoom = chatRoom;
    }

    public boolean isAllowSpectators() {
        return _allowSpectators;
    }

    public String getGameRulesSummary() {
        return _gameRulesSummary;
    }

    public void setGameRulesSummary(String summary) {
        _gameRulesSummary = summary;
    }

    public com.gempukku.swccgo.game.setup.GameSetup getGameSetup() {
        return _gameSetup;
    }

    public void setGameSetup(com.gempukku.swccgo.game.setup.GameSetup gameSetup) {
        _gameSetup = gameSetup;
    }

    public SwccgFormat getFormat() {
        return _swccgoGame.getFormat();
    }

    public League getLeague() {
        return _league;
    }

    public void setTournamentName(String tournamentName) {
        _tournamentName = tournamentName;
    }

    public void setLeaguePairingId(Integer leaguePairingId) {
        _leaguePairingId = leaguePairingId;
    }

    public Integer getLeaguePairingId() {
        return _leaguePairingId;
    }

    /** Tells this player's page how their passes in advance are now. Needs no lock. */
    public void tellPassing(String playerId) {
        com.gempukku.swccgo.game.asking.AskingSettings asking = getPassing(playerId);
        GameCommunicationChannel channel = _communicationChannels.get(playerId);
        if (asking == null || channel == null)
            return;
        Map<String, String> settings = new LinkedHashMap<>();
        settings.put("preset", asking.getPreset().name());
        settings.put("until", asking.getUntil().name());
        settings.put("next", String.valueOf(asking.isNext()));
        settings.put("passed", String.valueOf(asking.getPassedCount()));
        channel.passing(settings);
    }

    /** From now on the pages hear when a setting passed or ended by itself. */
    private void watchPassing() {
        for (SwccgGameParticipant participant : _playersPlaying) {
            String player = participant.getPlayerId();
            if (!Player.isBot(player))
                getPassing(player).setListener(() -> tellPassing(player));
        }
    }

    /** After a load from a save: everybody's settings as they were. Null for a save without any. */
    public void restorePassing(Map<String, String> saved) {
        if (saved == null)
            return;
        saved.forEach((player, text) -> {
            com.gempukku.swccgo.game.asking.AskingSettings asking = getPassing(player);
            try {
                if (asking != null)
                    asking.fromText(text);
            } catch (RuntimeException exp) {
                LOG.warn("The passing settings of " + player + " in game " + _gameId + " can't be read", exp);
            }
        });
    }

    /** When this player is asked, and what was passed for them (docs/passing.md); null for somebody who does not play here. Needs no lock. */
    public com.gempukku.swccgo.game.asking.AskingSettings getPassing(String playerId) {
        return isPlayerPlaying(playerId) ? _userFeedback.getAsking(playerId) : null;
    }

    public void setPlayerAutoPassSettings(String playerId, Set<Phase> phases) {
        if (!isPlayerPlaying(playerId))
            return;
        Set<Phase> passed = _stopsAtEveryPhase ? Collections.<Phase>emptySet() : phases;
        if (!_manySeats) {
            _swccgoGame.setPlayerAutoPassSettings(playerId, passed);
            return;
        }
        // it changes what the player is asked, so a saved game has to know when it changed
        _writeLock.lock();
        try {
            String text = DecisionApplier.phasesText(passed);
            if (text.equals(_autoPass.put(playerId, text)))
                return;
            _swccgoGame.setPlayerAutoPassSettings(playerId, passed);
            answered(DecisionLog.Mark.AUTO.of(playerId), text);
        } finally {
            _writeLock.unlock();
        }
    }

    private volatile boolean _stopsAtEveryPhase;

    /** Asks the players in every phase, whatever their own auto-pass settings: a look check must not run past the moment to look at. */
    public void stopAtEveryPhase() {
        _stopsAtEveryPhase = true;
        _userFeedback.setAskEverybody(true);
        _userFeedback.setPassWithoutChoice(false);
    }

    public void sendMessageToPlayers(String message) {
        _swccgoGame.getGameState().sendMessage(message);
    }

    public void addGameStateListener(String playerId, GameStateListener listener) {
        _swccgoGame.addGameStateListener(playerId, listener);
    }

    public void removeGameStateListener(GameStateListener listener) {
        _swccgoGame.removeGameStateListener(listener);
    }

    public void addGameResultListener(GameResultListener listener) {
        _swccgoGame.addGameResultListener(listener);
    }

    public void removeGameResultListener(GameResultListener listener) {
        _swccgoGame.removeGameResultListener(listener);
    }

    public String getWinner() {
        return _swccgoGame.getWinner();
    }

    /** Everyone who won, as the lists show it: "Leia" or "Leia, Han"; null while there is no winner. */
    public String getWinnerNames() {
        return _manySeats && !_swccgoGame.getWinners().isEmpty() ? String.join(", ", _swccgoGame.getWinners()) : getWinner();
    }

    /** Who came in which place, once a game for more than two players is won. */
    public List<com.gempukku.swccgo.game.seats.FinishOrder.Place> getFinishOrder() {
        return _swccgoGame.getGameState().getSeatsInPlay().getFinishOrder(_swccgoGame.getWinners());
    }

    /** Why this player went out of a game for more than two players; null while they are in. */
    public String getOutBecause(String playerId) {
        return _swccgoGame.getGameState().getSeatsInPlay().getLostBecause().get(playerId);
    }

    /** Whether this player plays here and is not out. In a game for more than two, a player who is out may go on watching. */
    public boolean isPlayerStillIn(String playerId) {
        if (!isPlayerPlaying(playerId))
            return false;
        SeatsInPlay seats = _swccgoGame.getGameState().getSeatsInPlay();
        return seats == null || seats.isIn(playerId);
    }

    public String getWinningSideString() {
        if(_swccgoGame.isCancelled()||_swccgoGame.getWinner()==null||_swccgoGame.getSide(_swccgoGame.getWinner())==null)
            return "None";

        return _swccgoGame.getSide(_swccgoGame.getWinner()).getHumanReadable();
    }

    /**
     * Get the game state for accessing game data.
     * @return the game state, or null if game not started
     */
    public GameState getGameState() {
        return _swccgoGame != null ? _swccgoGame.getGameState() : null;
    }

    public List<SwccgGameParticipant> getPlayersPlaying() {
        return new LinkedList<SwccgGameParticipant>(_playersPlaying);
    }

    public boolean isPlayerPlaying(String playerId) {
        List<SwccgGameParticipant> players = getPlayersPlaying();
        for (SwccgGameParticipant player : players)
        {
            if (player.getPlayerId().equals(playerId))
            {
                return true;
            }
        }

        return false;
    }

    /**
     * True while this player still has a game client polling.
     * Channels are dropped after {@code _playerDecisionTimeoutPeriod} (5 minutes by default)
     * of no poll, including when action timers are paused. Rejoin creates a new channel.
     */
    public boolean hasLiveClientConnection(String playerId) {
        GameCommunicationChannel channel = _communicationChannels.get(playerId);
        if (channel == null) {
            return false;
        }
        return System.currentTimeMillis() <= channel.getLastAccessed() + _playerDecisionTimeoutPeriod;
    }

    /** When this player's page last asked for news; the start of the game (or its return after a restart) when it never did. */
    public long getLastSeen(String playerId) {
        long last = _lastSeen.getOrDefault(playerId, _onServerSince);
        GameCommunicationChannel channel = _communicationChannels.get(playerId);
        return channel == null ? last : Math.max(last, channel.getLastAccessed());
    }

    /** The people still in this game whose page has not asked for news for so long, and since when. */
    public Map<String, Long> getPeopleAway(long millis) {
        long before = System.currentTimeMillis() - millis;
        Map<String, Long> away = new LinkedHashMap<>();
        for (SwccgGameParticipant participant : _playersPlaying) {
            String player = participant.getPlayerId();
            if (!AiRegistry.isAi(_gameId, player) && isPlayerStillIn(player) && getLastSeen(player) < before)
                away.put(player, getLastSeen(player));
        }
        return away;
    }

    /**
     * Calls off a game that only waits for its one person, when none of its people has been here for so long. A game that several
     * people play has its clocks for that, and a Play now game is saved and unloaded by itself ({@link SaveHooks}).
     * @return whether it was called off now; the caller takes it off the server
     */
    boolean callOffIfLeft(long millis) {
        if (!isLeft(millis) || !_writeLock.tryLock())
            return false;
        try {
            if (!isLeft(millis))
                return false;
            callOff("Nobody has been here for " + millis / 60_000 + " minutes. The game is called off.");
            return true;
        } finally {
            _writeLock.unlock();
        }
    }

    /** Ends the game without a winner. */
    public void callOff(String why) {
        _writeLock.lock();
        try {
            _swccgoGame.getGameState().sendMessage(why);
            _swccgoGame.performAutoCancelGame();
        } finally {
            _writeLock.unlock();
        }
    }

    /**
     * A mini-game against the computer is short: when its one person has been away for so long, that counts as leaving it, as
     * in the page's menu, and a bet on it is lost (docs/idle-tables.md).
     * @return whether it was ended now; the result stands in the hall like any other
     */
    boolean loseIfLeft(long millis) {
        if (_miniGame == null || !isLeft(millis) || !_writeLock.tryLock())
            return false;
        try {
            if (!isLeft(millis))
                return false;
            for (SwccgGameParticipant participant : _playersPlaying) {
                String player = participant.getPlayerId();
                if (!AiRegistry.isAi(_gameId, player) && isPlayerStillIn(player)) {
                    _swccgoGame.getGameState().sendMessage(player + " has been away for " + millis / 60_000 + " minutes. That counts as leaving the game.");
                    playerDropsOut(player, GameEndReason.LOSS__GAME_TIMEOUT);
                }
            }
            return true;
        } finally {
            _writeLock.unlock();
        }
    }

    private boolean isLeft(long millis) {
        if (_swccgoGame.isFinished() || _swccgoGame.getGameState() == null || !isUntimed() || _saveHooks != null && !_manySeats)
            return false;
        long before = System.currentTimeMillis() - millis;
        for (SwccgGameParticipant participant : _playersPlaying) {
            if (!AiRegistry.isAi(_gameId, participant.getPlayerId()) && getLastSeen(participant.getPlayerId()) >= before)
                return false;
        }
        return true;
    }

    /**
     * Gets the players and spectators whose game client is still polling this game (see hasLiveClientConnection).
     */
    public Set<String> getConnectedPlayers() {
        Set<String> connectedPlayers;
        synchronized (_communicationChannels) {
            connectedPlayers = new HashSet<>(_communicationChannels.keySet());
        }
        connectedPlayers.removeIf(playerId -> !hasLiveClientConnection(playerId));
        return connectedPlayers;
    }

    private final List<EarnedAchievement> _earnedAchievements = new ArrayList<>();
    private final Set<String> _earnedKeys = new HashSet<>();
    private PriorAwards _priorAwards;

    /**
     * Achievements this account already has from earlier games. Unset means none are known,
     * so the first earn in the game still shows a notice.
     */
    public interface PriorAwards {
        boolean alreadyOwned(String playerId, String achievementId);
    }

    public void setPriorAwards(PriorAwards priorAwards) {
        _priorAwards = priorAwards;
    }

    /**
     * Notes an achievement earned in this game. Cards, Force, and the winner are unchanged.
     * The notice plays the first time, and again in a tournament or league, once per game.
     * A later hall game and a second hit in the same game stay quiet. The earn is still stored.
     * ticket 1447. Notice rule: ticket 1448.
     */
    public void earnAchievement(String playerId, String achievementId, String detail) {
        if (playerId == null || achievementId == null || achievementId.isEmpty())
            return;
        // A sabacc table gives only the sabacc achievements, and only to the punter (ticket 1670)
        if (!com.gempukku.swccgo.achievements.PlaysGroupAwards.atSabaccTable(getSabaccTable(), playerId, achievementId))
            return;
        // A Podrace gives only its win and loss achievements, and only to the person who races
        if (!com.gempukku.swccgo.achievements.ShipsGroupAwards.atPodraceTable(getPodraceTable(), playerId, achievementId))
            return;
        // A lightsaber match gives only what winning or losing a duel or lightsaber combat gives, and only to the person
        if (!com.gempukku.swccgo.achievements.LightsaberAwards.atLightsaberTable(getLightsaberTable(), playerId, achievementId))
            return;
        // Senate Politics, Asteroid Dogfight and Never Tell Me The Odds give none yet
        if (getSenateTable() != null || getSenateBattleTable() != null || getAsteroidTable() != null || getOddsTable() != null)
            return;
        boolean alreadyThisGame = !_earnedKeys.add(playerId + "\0" + achievementId);
        _earnedAchievements.add(new EarnedAchievement(playerId, achievementId, detail));
        String leagueType = _league == null ? null : _league.getType();
        boolean eventGame = AchievementGrants.eventKey(_tournamentName, leagueType) != null;
        boolean owned = false;
        if (_priorAwards != null) {
            try {
                owned = _priorAwards.alreadyOwned(playerId, achievementId);
            } catch (RuntimeException ex) {
                LOG.warn("Could not read prior achievements for {}", playerId, ex);
            }
        }
        if (!AchievementAnnounce.announce(owned, eventGame, alreadyThisGame))
            return;
        String metal = AchievementGrants.metal(_tournamentName, leagueType);
        String name = AchievementCatalog.name(achievementId);
        int points = AchievementCatalog.points(achievementId);
        _swccgoGame.getGameState().sendMessage(playerId + " earns " + name + ".");
        _swccgoGame.getGameState().achievementEarned(playerId, achievementId, name, AchievementCatalog.description(achievementId), points, metal);
    }

    public List<EarnedAchievement> getEarnedAchievements() {
        return Collections.unmodifiableList(_earnedAchievements);
    }

    /** A game with a bot seat. Bot games have no decision timeout, no game clock and no auto-cancel. */
    public boolean isBotGame() {
        for (SwccgGameParticipant participant : _playersPlaying) {
            if (AiRegistry.isAi(_gameId, participant.getPlayerId())) {
                return true;
            }
        }
        return false;
    }

    /** Whether only bots are kept waiting when this game's one person plays elsewhere. */
    public boolean isAgainstBotsOnly() {
        return isUntimed();
    }

    public boolean isMiniGame() {
        return _miniGame != null || getSabaccTable() != null;
    }

    public boolean isCancellable() {
        return _cancellable;
    }

    /** The bots in this game; empty in a game between people. */
    private List<String> getBots() {
        List<String> bots = new ArrayList<String>();
        for (SwccgGameParticipant participant : _playersPlaying) {
            if (AiRegistry.isAi(_gameId, participant.getPlayerId()))
                bots.add(participant.getPlayerId());
        }
        return bots;
    }

    /**
     * Whether nobody is kept waiting by a slow player: a bot game with at most one person in it. A game for more than
     * two with several people and a bot keeps its clocks while more than one of them is still in (docs/multiplayer.md).
     */
    boolean isUntimed() {
        List<String> bots = getBots();
        int people = 0;
        for (SwccgGameParticipant participant : _playersPlaying) {
            if (!bots.contains(participant.getPlayerId()) && isPlayerStillIn(participant.getPlayerId()))
                people++;
        }
        return !bots.isEmpty() && people <= 1;
    }

    /**
     * Gets the game status.
     * @return the game status
     */
    public String getGameStatus() {
        if(_isPrivate)
            return "";

        if (_swccgoGame.isCancelled())
            return "Cancelled";
        if (_swccgoGame.isFinished())
            return "Finished";
        final Phase currentPhase = _swccgoGame.getGameState().getCurrentPhase();
        if (currentPhase == Phase.PLAY_STARTING_CARDS)
            return "Preparation";
        return "Force: " + getPlayerLifeForce();
    }

    public boolean isFinished() {
        return _swccgoGame.isFinished();
    }

    /**
     * Produces the modifier text.
     * @param modifierCollector the modifier collector
     * @param card the card affected
     * @return the modifier text
     */
    private String produceModifierText(ModifierCollector modifierCollector, PhysicalCard card, String viewer) {
        GameState gameState = _swccgoGame.getGameState();
        ModifiersQuerying modifiersQuerying = _swccgoGame.getModifiersQuerying();

        StringBuilder sb = new StringBuilder();
        List<Modifier> prevModifiers = modifierCollector.getPrevModifiers();
        List<Modifier> currentModifiers = modifierCollector.getCurrentModifiers();
        if (!currentModifiers.isEmpty()) {
            for (Modifier curModifier : currentModifiers) {
                PhysicalCard curSource = curModifier.getSource(gameState);
                String curText = curModifier.getTextWithNames(gameState, modifiersQuerying, card);
                if (curText != null) {

                    boolean foundMatch = false;
                    for (Modifier prevModifier : prevModifiers) {
                        PhysicalCard prevSource = prevModifier.getSource(gameState);
                        String prevText = prevModifier.getTextWithNames(gameState, modifiersQuerying, card);
                        if (Objects.equal(prevSource, curSource) && Objects.equal(prevText, curText)
                                && prevModifier.getModifierType() != ModifierType.EQUALIZE_FORCE_ICONS) {
                            foundMatch = true;
                            break;
                        }
                    }
                    if (!foundMatch) {
                        sb.append("<div class='cardModifier'>");
                        sb.append("&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;").append(curText);
                        if (curSource != null) {
                            if (curSource.isBluffCard())
                                sb.append(" from 'Bluff card'");
                            else
                                sb.append(" from ").append(CardInfoText.source(gameState, viewer, curSource));
                        } else {
                            sb.append(" from <i>System</i>");
                        }
                        sb.append("</div>");
                    }
                }
            }
            modifierCollector.clear();
        }

        return sb.toString();
    }

    /**
     * Produces the card information to be shown on the user interface.
     * @param player the player requesting the card info
     * @param cardId the card ID
     * @return the card information
     */
    public String produceCardInfo(Player player, int cardId) {
        return canWatch(player) ? cardInfoFor(player.getName(), cardId) : "";
    }

    /** What the card info says to this player; a name that is nobody's gets what everybody at the table may know. */
    String cardInfoFor(String viewer, int cardId) {
        // Write lock, not read lock: modifier queries change ModifiersLogic's skip set, so two of them on different threads
        // can leave a modifier in it, lost for the rest of the game.
        _writeLock.lock();
        try {
            StringBuilder sb = new StringBuilder();
            GameState gameState = _swccgoGame.getGameState();
            ModifiersQuerying modifiersQuerying = _swccgoGame.getModifiersQuerying();
            ModifierCollector modifierCollector = new ModifierCollectorImpl();
            String darkPlayer = _swccgoGame.getDarkPlayer();
            String lightPlayer = _swccgoGame.getLightPlayer();
            PhysicalCard card = gameState.findCardById(cardId);
            if (card == null) {
                return sb.toString();
            }
            Zone cardZone = card.getZone();
            if (cardZone == null) {
                return sb.toString();
            }

            // A card this player sees only the back of: nothing that says which card it is
            boolean hidden = CardInfoText.hidesIdentity(gameState, viewer, card);
            if (hidden && cardZone != Zone.TOP_OF_RESERVE_DECK) {
                return sb.toString();
            }

            // Pre-errata Legacy version (docs/legacy-versions.md): say which text this copy has
            LegacyVersion legacyVersion = hidden ? null : card.getBlueprint().getLegacyVersion();
            if (legacyVersion != null) {
                // Bill 2026-11-08: the original printing has no label; later versions are <Issuer>-E<n>
                sb.append("<div>").append("Version: ")
                        .append(legacyVersion.label().isEmpty() ? "Original printing" : legacyVersion.label())
                        .append(" (").append(legacyVersion.source()).append("; Anything Goes only)").append("</div>");
                // Display Title (printed under an older name): same card as the current title for every rule
                String displayTitle = card.getBlueprint().getDisplayTitle();
                if (displayTitle != null) {
                    sb.append("<div>").append("Printed as ").append(displayTitle).append("; the same card as ")
                            .append(card.getBlueprint().getTitle()).append(" for every rule").append("</div>");
                }
            }

            // Older text state of a printing (docs/legacy-versions.md, "Text states"): say which text this copy has
            com.gempukku.swccgo.common.TextState textState = hidden ? null : card.getBlueprint().getTextState();
            if (textState != null) {
                sb.append("<div>").append("Text: ").append(textState.label())
                        .append(" (").append(textState.source()).append(")").append("</div>");
                String displayTitle = card.getBlueprint().getDisplayTitle();
                if (displayTitle != null) {
                    sb.append("<div>").append("Printed as ").append(displayTitle).append("; the same card as ")
                            .append(card.getBlueprint().getTitle()).append(" for every rule").append("</div>");
                }
            }

            // Show special card indicators
            if (card.isBluffCard()) {
                sb.append("<div>").append("Bluff card").append("</div>");
            }
            if (card.isBuriedMine()) {
                sb.append("<div>").append("Buried mine").append("</div>");
            }
            if (card.isCombatCard()) {
                sb.append("<div>").append("Combat card").append("</div>");
            }
            if (card.isProbeCard()) {
                sb.append("<div>").append("Probe card").append("</div>");
            }
            if (card.isLiberationCard()) {
                sb.append("<div>").append("Liberation card").append("</div>");
            }
            if (card.isHatredCard()) {
                sb.append("<div>").append("'Hatred' card").append("</div>");
            }
            if (card.isJamCard()) {
                sb.append("<div>").append("'Jammed' card").append("</div>");
            }
            if (card.isEnslavedCard()) {
                sb.append("<div>").append("'Enslaved' card").append("</div>");
            }
            if (card.isCoaxiumCard()) {
                sb.append("<div>").append("'Coaxium' card").append("</div>");
            }

            if (GameUtils.includeDetailedCardInfo(cardZone)) {

                // Show owner (and if stolen)
                sb.append("<div>");
                sb.append("Owner: ").append(card.getOwner());
                if (card.isStolen()) {
                    sb.append(" ('stolen')");
                }
                sb.append("</div>");
                sb.append(CardInfoText.place(gameState, modifiersQuerying, viewer, card));
                sb.append("<br>");

                // Show location-specific information (if applicable)
                if (card.getBlueprint().getCardCategory() == CardCategory.LOCATION) {

                    // Battleground
                    boolean battleground = modifiersQuerying.isBattleground(gameState, card, null, modifierCollector);
                    sb.append("<div>");
                    sb.append("Battleground: ").append(battleground ? "Yes" : "No");
                    sb.append(produceModifierText(modifierCollector, card, viewer));
                    sb.append("</div>");

                    // Same-side game: both players are the same side, so name the players
                    String darkLabel = gameState.isSameSideGame() ? darkPlayer : "Dark";
                    String lightLabel = gameState.isSameSideGame() ? lightPlayer : "Light";

                    // Force drain amount
                    float darkForceDrainAmount = modifiersQuerying.getForceDrainAmount(gameState, card, darkPlayer, modifierCollector);
                    sb.append("<div>");
                    sb.append("Force drain amount (").append(darkLabel).append("): ").append(GuiUtils.formatAsString(darkForceDrainAmount));
                    sb.append(produceModifierText(modifierCollector, card, viewer));
                    sb.append("</div>");
                    float lightForceDrainAmount = modifiersQuerying.getForceDrainAmount(gameState, card, lightPlayer, modifierCollector);
                    sb.append("<div>");
                    sb.append("Force drain amount (").append(lightLabel).append("): ").append(GuiUtils.formatAsString(lightForceDrainAmount));
                    sb.append(produceModifierText(modifierCollector, card, viewer));
                    sb.append("</div>");

                    // Force generation
                    float darkForceGeneration = modifiersQuerying.getForceGenerationFromLocation(gameState, card, darkPlayer, modifierCollector);
                    sb.append("<div>");
                    sb.append("Force generation (").append(darkLabel).append("): ").append(GuiUtils.formatAsString(darkForceGeneration));
                    sb.append(produceModifierText(modifierCollector, card, viewer));
                    sb.append("</div>");
                    float lightForceGeneration = modifiersQuerying.getForceGenerationFromLocation(gameState, card, lightPlayer, modifierCollector);
                    sb.append("<div>");
                    sb.append("Force generation (").append(lightLabel).append("): ").append(GuiUtils.formatAsString(lightForceGeneration));
                    sb.append(produceModifierText(modifierCollector, card, viewer));
                    sb.append("</div>");

                    // Force icons
                    int darkForceIcons = modifiersQuerying.getIconCount(gameState, card, Icon.DARK_FORCE, modifierCollector);
                    sb.append("<div>");
                    sb.append("Force icons (").append(darkLabel).append("): ").append(darkForceIcons);
                    sb.append(produceModifierText(modifierCollector, card, viewer));
                    sb.append("</div>");
                    int lightForceIcons = modifiersQuerying.getIconCount(gameState, card, Icon.LIGHT_FORCE, modifierCollector);
                    sb.append("<div>");
                    sb.append("Force icons (").append(lightLabel).append("): ").append(lightForceIcons);
                    sb.append(produceModifierText(modifierCollector, card, viewer));
                    sb.append("</div>");

                    // Show parsec and related system info (if applicable)
                    if (card.getSystemOrbited() != null) {
                        PhysicalCard planet = Filters.findFirstFromTopLocationsOnTable(_swccgoGame, Filters.and(Filters.system, Filters.title(card.getSystemOrbited())));
                        if (planet != null) {
                            if (Filters.mobile_system.accepts(gameState, modifiersQuerying, card)) {
                                sb.append("<div>");
                                sb.append("Parsec: ").append(card.getParsec()).append(" (Orbiting: ").append(GameUtils.getCardLink(planet)).append(")");
                                sb.append("</div>");
                            } else if (Filters.asteroid_sector.accepts(gameState, modifiersQuerying, card)) {
                                sb.append("<div>");
                                sb.append("Related to: ").append(GameUtils.getCardLink(planet));
                                sb.append("</div>");
                            } else if (Filters.Big_One_Asteroid_Cave_Or_Space_Slug_Belly.accepts(gameState, modifiersQuerying, card)) {
                                PhysicalCard bigOne = Filters.findFirstFromTopLocationsOnTable(_swccgoGame, Filters.and(Filters.Big_One, Filters.isOrbiting(card.getSystemOrbited())));
                                sb.append("<div>");
                                sb.append("Related to: ").append(GameUtils.getCardLink(bigOne));
                                sb.append("</div>");
                            }
                        } else {
                            sb.append("<div>");
                            sb.append("Parsec: ").append(card.getParsec()).append(" (Orbiting: Unnamed System)");
                            sb.append("</div>");
                        }
                    } else if (Filters.mobile_system.accepts(gameState, modifiersQuerying, card)) {
                        sb.append("<div>");
                        sb.append("Parsec: ").append(card.getParsec()).append(" (Deep Space)");
                        sb.append("</div>");
                    }
                    if (card.getRelatedStarshipOrVehicle() != null) {
                        sb.append("<div>");
                        sb.append("Related to: ").append(GameUtils.getCardLink(card.getRelatedStarshipOrVehicle()));
                        sb.append("</div>");
                    }
                } else {

                    // Show ability (if applicable)
                    if (card.getBlueprint().hasAbilityAttribute() || card.isDejarikHologramAtHolosite()) {
                        float ability = modifiersQuerying.getAbility(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Ability: ").append(GuiUtils.formatAsString(ability)).append(CardInfoText.printed(card.getBlueprint().hasAbilityAttribute() ? card.getBlueprint().getAbility() : null, ability));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show armor (if applicable)
                    if (card.getBlueprint().hasArmorAttribute()) {
                        float armor = modifiersQuerying.getArmor(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Armor: ").append(GuiUtils.formatAsString(armor)).append(CardInfoText.printed(card.getBlueprint().getArmor(), armor));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show defense value (if applicable)
                    if (card.getBlueprint().hasAbilityAttribute() || card.getBlueprint().hasManeuverAttribute()
                            || card.getBlueprint().hasArmorAttribute() || card.getBlueprint().hasSpecialDefenseValueAttribute()
                            || card.isDejarikHologramAtHolosite()) {
                        float forfeit = modifiersQuerying.getDefenseValue(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Defense value: ").append(GuiUtils.formatAsString(forfeit));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show destiny
                    float destiny = modifiersQuerying.getDestiny(gameState, card, modifierCollector);
                    sb.append("<div>");
                    sb.append("Destiny: ").append(GuiUtils.formatAsString(destiny)).append(CardInfoText.printed(card.getBlueprint().getDestiny(), destiny));
                    sb.append(produceModifierText(modifierCollector, card, viewer));
                    sb.append("</div>");

                    // Show ferocity (if applicable)
                    if (card.getBlueprint().hasFerocityAttribute()) {
                        Float ferocityDestinyInAttack = gameState.isDuringAttack() ? gameState.getAttackState().getFerocityDestinyTotal(card) : null;
                        float ferocity = modifiersQuerying.getFerocity(gameState, card, ferocityDestinyInAttack, modifierCollector);
                        sb.append("<div>");
                        sb.append("Ferocity: ").append(GuiUtils.formatAsString(ferocity));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show forfeit (if applicable)
                    if (card.getBlueprint().hasForfeitAttribute()) {
                        float forfeit = modifiersQuerying.getForfeit(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Forfeit: ").append(GuiUtils.formatAsString(forfeit)).append(CardInfoText.printed(card.getBlueprint().getForfeit(), forfeit));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show if card gametext is canceled
                    if (card.isGameTextCanceled()
                            || gameState.getSeatedPlayers().stream().allMatch(card::isLocationGameTextCanceledForPlayer)) {
                        modifiersQuerying.getCardsMarkingGameTextCanceled(gameState, card, modifierCollector);
                        modifiersQuerying.getCardsMarkingGameTextCanceledForPlayer(gameState, card, darkPlayer, modifierCollector);
                        modifiersQuerying.getCardsMarkingGameTextCanceledForPlayer(gameState, card, lightPlayer, modifierCollector);
                        sb.append("<div>");
                        sb.append("Game text canceled: Yes");
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    } else if (gameState.isNamedByPlayer()) {
                        List<String> canceledFor = new ArrayList<>();
                        for (String seated : gameState.getSeatedPlayers()) {
                            if (card.isLocationGameTextCanceledForPlayer(seated)) {
                                modifiersQuerying.getCardsMarkingGameTextCanceledForPlayer(gameState, card, seated, modifierCollector);
                                canceledFor.add(seated);
                            }
                        }
                        if (!canceledFor.isEmpty()) {
                            sb.append("<div>");
                            sb.append("Game text canceled: for ").append(String.join(", ", canceledFor));
                            sb.append(produceModifierText(modifierCollector, card, viewer));
                            sb.append("</div>");
                        }
                    } else if (card.isLocationGameTextCanceledForPlayer(darkPlayer)) {
                        modifiersQuerying.getCardsMarkingGameTextCanceledForPlayer(gameState, card, darkPlayer, modifierCollector);
                        sb.append("<div>");
                        sb.append("Game text canceled: Dark Side");
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    } else if (card.isLocationGameTextCanceledForPlayer(lightPlayer)) {
                        modifiersQuerying.getCardsMarkingGameTextCanceledForPlayer(gameState, card, lightPlayer, modifierCollector);
                        sb.append("<div>");
                        sb.append("Game text canceled: Light Side");
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show hyperspeed (if applicable)
                    if (card.getBlueprint().hasHyperspeedAttribute() && !modifiersQuerying.hasNoHyperdrive(gameState, card)) {
                        float hyperspeed = modifiersQuerying.getHyperspeed(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Hyperspeed: ").append(GuiUtils.formatAsString(hyperspeed)).append(CardInfoText.printed(card.getBlueprint().getHyperspeed(), hyperspeed));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show immunity to attrition (if applicable)
                    if (card.getBlueprint().hasImmunityToAttritionAttribute()) {
                        float immunityToAttritionLessThan = modifiersQuerying.getImmunityToAttritionLessThan(gameState, card, modifierCollector);
                        float immunityToAttritionOfExactly = modifiersQuerying.getImmunityToAttritionOfExactly(gameState, card, modifierCollector);
                        if (immunityToAttritionLessThan == Float.MAX_VALUE) {
                            sb.append("<div>");
                            sb.append("Immunity to attrition: All");
                            sb.append(produceModifierText(modifierCollector, card, viewer));
                            sb.append("</div>");
                        } else if (immunityToAttritionLessThan > 0 || immunityToAttritionOfExactly > 0) {
                            sb.append("<div>");
                            if (immunityToAttritionOfExactly >= immunityToAttritionLessThan)
                                sb.append("Immunity to attrition: Exactly ").append(GuiUtils.formatAsString(immunityToAttritionOfExactly));
                            else
                                sb.append("Immunity to attrition: Less than ").append(GuiUtils.formatAsString(immunityToAttritionLessThan));
                            sb.append(produceModifierText(modifierCollector, card, viewer));
                            sb.append("</div>");
                        }
                    }

                    // Show keywords attributes
                    StringBuilder keywordSb = new StringBuilder();
                    for (Keyword keyword : Keyword.values()) {
                        if (keyword.isInfoDisplayable()) {
                            if (modifiersQuerying.hasKeyword(gameState, card, keyword)) {
                                keywordSb.append(keyword.getHumanReadable()).append(", ");
                            }
                        }
                    }
                    if (keywordSb.length() > 2) {
                        keywordSb.setLength(keywordSb.length() - 2);
                        sb.append("<div>");
                        sb.append("Keywords: ").append(keywordSb);
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show landspeed (if applicable)
                    if (card.getBlueprint().hasLandspeedAttribute()) {
                        float landspeed = modifiersQuerying.getLandspeed(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Landspeed: ").append(GuiUtils.formatAsString(landspeed)).append(CardInfoText.printed(card.getBlueprint().getLandspeed(), landspeed));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show maneuver (if applicable)
                    if (card.getBlueprint().hasManeuverAttribute()) {
                        float maneuver = modifiersQuerying.getManeuver(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Maneuver: ").append(GuiUtils.formatAsString(maneuver)).append(CardInfoText.printed(card.getBlueprint().getManeuver(), maneuver));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show Space Slug mouth (if applicable)
                    if (Filters.Space_Slug.accepts(_swccgoGame, card)) {
                        sb.append("<div>");
                        if (card.isMouthClosed()) {
                            sb.append("Mouth: Closed");
                        } else {
                            sb.append("Mouth: Open");
                        }
                        sb.append("</div>");
                    }

                    // Show movement direction
                    if (card.getMovementDirection() == MovementDirection.LEFT) {
                        sb.append("<div>");
                        sb.append("Movement direction: Left");
                        sb.append("</div>");
                    } else if (card.getMovementDirection() == MovementDirection.RIGHT) {
                        sb.append("<div>");
                        sb.append("Movement direction: Right");
                        sb.append("</div>");
                    }

                    // Show politics (if applicable)
                    if (card.getBlueprint().hasPoliticsAttribute()) {
                        float politics = modifiersQuerying.getPolitics(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Politics: ").append(GuiUtils.formatAsString(politics)).append(CardInfoText.printed(card.getBlueprint().getPolitics(), politics));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show power (if applicable)
                    if (card.getBlueprint().hasPowerAttribute()) {
                        float power = modifiersQuerying.getPower(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Power: ").append(GuiUtils.formatAsString(power)).append(CardInfoText.printed(card.getBlueprint().getPower(), power));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show race destiny (if applicable)
                    if (card.getRaceDestinyForPlayer() != null) {
                        float raceDestiny = modifiersQuerying.getRaceDestiny(gameState, card, modifierCollector);
                        PhysicalCard stackedOn = card.getStackedOn();
                        String forPlayerText = (stackedOn != null && !Filters.Podracer.accepts(gameState, modifiersQuerying, stackedOn)) ? (" for " + (gameState.isNamedByPlayer() ? card.getRaceDestinyForPlayer() : gameState.getSide(card.getRaceDestinyForPlayer()).getHumanReadable())) : "";
                        sb.append("<div>");
                        sb.append("Race destiny").append(forPlayerText).append(": ").append(GuiUtils.formatAsString(raceDestiny));
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show species
                    if (card.getBlueprint().hasSpeciesAttribute() && card.getBlueprint().getSpecies() != null && card.getBlueprint().getSpecies().isInfoDisplayable()) {
                        sb.append("<div>");
                        sb.append("Species: ");
                        sb.append(card.getBlueprint().getSpecies().getHumanReadable());
                        sb.append("</div>");
                    }

                    // Show if card gametext is canceled
                    if (card.isSuspended()) {
                        modifiersQuerying.getCardsMarkingCardSuspended(gameState, card, modifierCollector);
                        sb.append("<div>");
                        sb.append("Suspended: Yes");
                        sb.append(produceModifierText(modifierCollector, card, viewer));
                        sb.append("</div>");
                    }

                    // Show other card attributes (if applicable)
                    StringBuilder otherAttrSb = new StringBuilder();
                    if (gameState.isApprentice(card)) {
                        otherAttrSb.append("Apprentice, ");
                    }
                    if (card.isBlownAway()) {
                        otherAttrSb.append("Blown Away, ");
                    }
                    if (card.isCollapsed()) {
                        otherAttrSb.append("Collapsed, ");
                    }
                    if (card.isConcealed()) {
                        otherAttrSb.append("Concealed, ");
                    }
                    if (card.isCrashed()) {
                        otherAttrSb.append("Crashed, ");
                    }
                    if (card.isCrossedOver()) {
                        otherAttrSb.append("Crossed Over, ");
                    }
                    if (card.isDamaged()) {
                        otherAttrSb.append("Damaged, ");
                    }
                    if (card.isHit()) {
                        otherAttrSb.append("Hit, ");
                    }
                    if (card.isImprisoned()) {
                        otherAttrSb.append("Imprisoned, ");
                    }
                    if (card.isFrozen()) {
                        otherAttrSb.append("Frozen, ");
                    }
                    if (card.isMakingBombingRun()) {
                        otherAttrSb.append("Making Bombing Run, ");
                    }
                    if (card.isMissing()) {
                        otherAttrSb.append("Missing, ");
                    }
                    if (card.getSoupEaten() != null) {
                        otherAttrSb.append("Soup Eaten, ");
                    }
                    if (card.isSpaceSlugBelly()) {
                        otherAttrSb.append("Space Slug Belly, ");
                    }
                    if (card.isBinaryOff()) {
                        otherAttrSb.append("Turned Off, ");
                    }
                    if (card.isUndercover()) {
                        otherAttrSb.append("Undercover, ");
                    }
                    if (otherAttrSb.length() > 2) {
                        otherAttrSb.setLength(otherAttrSb.length() - 2);
                        sb.append("<br>");
                        sb.append("<div>");
                        sb.append("Other attributes: ").append(otherAttrSb);
                        sb.append("</div>");
                    }

                    // Show other displayable information (if applicable)
                    String extraDisplayableInformation = card.getBlueprint().getDisplayableInformation(_swccgoGame, card);
                    if (extraDisplayableInformation != null) {
                        sb.append("<div>");
                        sb.append("Extra information: ").append(extraDisplayableInformation);
                        sb.append("</div>");
                    }

                    sb.append("<br>");

                    // Cards aboard this card (if applicable)
                    if (card.getBlueprint().getCardCategory() == CardCategory.STARSHIP || card.getBlueprint().getCardCategory() == CardCategory.VEHICLE) {

                        List<PhysicalCard> pilotsAboard = gameState.getPilotCardsAboard(modifiersQuerying, card, false);
                        int numPermanentPilots = modifiersQuerying.getPermanentPilotsAboard(gameState, card).size();
                        if (!pilotsAboard.isEmpty()) {
                            sb.append("<div>");
                            if (card.getBlueprint().getCardSubtype() == CardSubtype.TRANSPORT) {
                                sb.append("Drivers: ");
                            } else {
                                sb.append("Pilots: ");
                            }
                            sb.append(GameUtils.getAppendedNames(pilotsAboard));
                            if (numPermanentPilots == 0) {
                                sb.append("</div>");
                            }
                        }
                        if (numPermanentPilots > 0) {
                            if (!pilotsAboard.isEmpty()) {
                                sb.append(", Permanent Pilot");
                            } else {
                                sb.append("<div>");
                                sb.append("Pilots: Permanent Pilot");
                            }
                            if (numPermanentPilots > 1) {
                                sb.append("s");
                            }
                            sb.append("</div>");
                        }
                        List<PhysicalCard> passengersAboard = gameState.getPassengerCardsAboard(card);
                        if (passengersAboard != null && !passengersAboard.isEmpty()) {
                            sb.append("<div>");
                            sb.append("Passengers: ");
                            sb.append(GameUtils.getAppendedNames(passengersAboard));
                            sb.append("</div>");
                        }
                        List<PhysicalCard> capitalStarshipsAboard = gameState.getCardsInCapitalStarshipCapacitySlots(card);
                        if (!capitalStarshipsAboard.isEmpty()) {
                            sb.append("<div>");
                            sb.append("Capital starships in cargo hold: ");
                            sb.append(GameUtils.getAppendedNames(capitalStarshipsAboard));
                            sb.append("</div>");
                        }
                        List<PhysicalCard> starfightersOrTIEsAboard = gameState.getCardsInStarfighterOrTIECapacitySlots(card);
                        if (!starfightersOrTIEsAboard.isEmpty()) {
                            sb.append("<div>");
                            sb.append("Starfighters/TIEs in cargo hold: ");
                            sb.append(GameUtils.getAppendedNames(starfightersOrTIEsAboard));
                            sb.append("</div>");
                        }
                        List<PhysicalCard> vehiclesAboard = gameState.getCardsInVehicleCapacitySlots(card);
                        if (!vehiclesAboard.isEmpty()) {
                            sb.append("<div>");
                            sb.append("Vehicles in cargo hold: ");
                            sb.append(GameUtils.getAppendedNames(vehiclesAboard));
                            sb.append("</div>");
                        }
                    }

                    // Card this card is aboard (if applicable)
                    PhysicalCard attachedTo = card.getAttachedTo();
                    if (attachedTo != null) {
                        StringBuilder aboardSb = new StringBuilder();

                        if (attachedTo.getBlueprint().getCardCategory() == CardCategory.STARSHIP
                                || attachedTo.getBlueprint().getCardCategory() == CardCategory.VEHICLE) {
                            if (card.isPilotOf()) {
                                sb.append("<div>");
                                if (attachedTo.getBlueprint().getCardSubtype() == CardSubtype.TRANSPORT) {
                                    sb.append("Driver of: ").append(GameUtils.getCardLink(attachedTo));
                                } else {
                                    sb.append("Pilot of: ").append(GameUtils.getCardLink(attachedTo));
                                }
                                sb.append("</div>");
                            } else if (card.isPassengerOf()) {
                                sb.append("<div>");
                                sb.append("Passenger of: ").append(GameUtils.getCardLink(attachedTo));
                                sb.append("</div>");
                            } else if (card.isInCargoHoldAsCapitalStarship()) {
                                sb.append("<div>");
                                sb.append("In capital starship cargo hold of: ").append(GameUtils.getCardLink(attachedTo));
                                sb.append("</div>");
                            } else if (card.isInCargoHoldAsStarfighterOrTIE()) {
                                sb.append("<div>");
                                sb.append("In starfighter/TIE cargo hold of: ").append(GameUtils.getCardLink(attachedTo));
                                sb.append("</div>");
                            } else if (card.isInCargoHoldAsVehicle()) {
                                sb.append("<div>");
                                sb.append("In vehicle cargo hold of: ").append(GameUtils.getCardLink(attachedTo));
                                sb.append("</div>");
                            }
                        }
                        sb.append(aboardSb);
                    }
                }

                // Target cards (if applicable)
                Map<TargetId, PhysicalCard> targets = card.getTargetedCards(gameState);
                PhysicalCard apprentice = targets.get(TargetId.JEDI_TEST_APPRENTICE);
                if (apprentice != null) {
                    sb.append("<div>");
                    sb.append("Apprentice: ");
                    sb.append(GameUtils.getCardLink(apprentice));
                    sb.append("</div>");
                }
                PhysicalCard mentor = targets.get(TargetId.JEDI_TEST_MENTOR);
                if (mentor != null) {
                    sb.append("<div>");
                    sb.append("Mentor: ");
                    sb.append(GameUtils.getCardLink(mentor));
                    sb.append("</div>");
                }

                // Stacked cards (if applicable)
                List<PhysicalCard> stackedCards = gameState.getStackedCards(card);
                if (!stackedCards.isEmpty()) {
                    sb.append("<div>");
                    sb.append("Stacked cards: ").append(CardInfoText.stacked(gameState, viewer, stackedCards));
                    sb.append("</div>");
                }

                if (!targets.isEmpty()) {
                    List<PhysicalCard> otherTargets = new ArrayList<PhysicalCard>();
                    for (TargetId targetId : targets.keySet()) {
                        if (targetId != TargetId.JEDI_TEST_APPRENTICE && targetId != TargetId.JEDI_TEST_MENTOR) {
                            otherTargets.add(targets.get(targetId));
                        }
                    }
                    if (!otherTargets.isEmpty()) {
                        sb.append("<div>");
                        sb.append("Targets: ").append(GameUtils.getAppendedNames(otherTargets));
                        sb.append("</div>");
                    }
                }

                // Cards that have this card as an explicit target (Utinni Effects, etc.)
                List<PhysicalCard> targetedBy = GameUtils.getCardsTargeting(gameState, card);
                if (!targetedBy.isEmpty()) {
                    sb.append("<div>");
                    sb.append("Targeted by: ").append(GameUtils.getAppendedNames(targetedBy));
                    sb.append("</div>");
                }
            }

            // 'Insert card' in Reserve Deck information (if applicable)
            if (cardZone == Zone.TOP_OF_RESERVE_DECK) {
                List<PhysicalCard> insertCards = new LinkedList<PhysicalCard>(Filters.filter(gameState.getCardPile(card.getZoneOwner(), Zone.RESERVE_DECK, false), _swccgoGame, Filters.insertCard));
                if (!insertCards.isEmpty()) {
                    Collections.shuffle(insertCards);
                    sb.append("<div>");
                    sb.append("'Insert' cards: ").append(GameUtils.getAppendedNames(insertCards));
                    sb.append("</div>");
                }
            }

            // Sabacc information (if applicable)
            if (cardZone == Zone.SABACC_HAND || cardZone == Zone.REVEALED_SABACC_HAND) {
                float sabaccValue = card.getSabaccValue();
                sb.append("<div>");
                sb.append("Sabacc value: ").append(((sabaccValue == -1) ? "Not set" : GuiUtils.formatAsString(sabaccValue)));
                PhysicalCard cloningCard = card.getSabaccCardCloned();
                if (cloningCard != null) {
                    sb.append(" (cloning value from ").append(GameUtils.getCardLink(cloningCard)).append(")");
                }
                sb.append("</div>");
            }

            // Show affecting cards
            if (GameUtils.includeDetailedCardInfo(cardZone) || cardZone == Zone.OUT_OF_PLAY) {
                for (Modifier modifier : modifiersQuerying.getModifiersAffecting(gameState, card)) {
                    modifierCollector.addModifier(modifier);
                }
                StringBuilder otherAttrSb = new StringBuilder();
                otherAttrSb.append(produceModifierText(modifierCollector, card, viewer));
                if (otherAttrSb.length() > 0) {
                    sb.append("<br>");
                    sb.append("<div>");
                    sb.append("Other modifiers: ");
                    sb.append(otherAttrSb);
                    sb.append("</div>");
                }
            }

            // Special output for cards with "testingText" (playtesting)
            String testingText = hidden ? null : card.getBlueprint().getTestingText();
            if (testingText != null && !testingText.isEmpty())
            {
                SwccgCardBlueprint blueprint = card.getBlueprint();

                String lore = blueprint.getLore();
                if (lore != null && !lore.isEmpty()) {
                    sb.append("<br>");
                    sb.append("Lore: ");
                    sb.append("<div>");
                    sb.append(lore);
                    sb.append("</div>");
                }

                String gametext = blueprint.getGameText();
                if (gametext != null && !gametext.isEmpty()) {
                    sb.append("<br>");
                    sb.append("Game text: ");
                    sb.append("<div>");
                    sb.append(gametext);
                    sb.append("</div>");
                }

                if(blueprint.isCardType(CardType.LOCATION)) {

                    String darkLocationGametext = blueprint.getLocationDarkSideGameText();
                    if (darkLocationGametext != null && !darkLocationGametext.isEmpty()) {
                        sb.append("<br>");
                        sb.append("Dark side location game text: ");
                        sb.append("<div>");
                        sb.append(darkLocationGametext);
                        sb.append("</div>");
                    }

                    String lightLocationGametext = blueprint.getLocationLightSideGameText();
                    if (lightLocationGametext != null && !lightLocationGametext.isEmpty()) {
                        sb.append("<br>");
                        sb.append("Light side location game text: ");
                        sb.append("<div>");
                        sb.append(lightLocationGametext);
                        sb.append("</div>");
                    }

                    // location icons

                    sb.append("<br>");
                    sb.append("Icons: ");
                    if (blueprint.hasIcon(Icon.PLANET))
                        sb.append("Planet, ");
                    if (blueprint.hasIcon(Icon.MOBILE))
                        sb.append("Mobile, ");
                    if (blueprint.hasIcon(Icon.SPACE))
                        sb.append("Space, ");
                    if (blueprint.hasIcon(Icon.STARSHIP_SITE))
                        sb.append("Starship site, ");
                    if (blueprint.hasIcon(Icon.VEHICLE_SITE))
                        sb.append("Vehicle site, ");
                    if (blueprint.hasIcon(Icon.EXTERIOR_SITE))
                        sb.append("Exterior, ");
                    if (blueprint.hasIcon(Icon.INTERIOR_SITE))
                        sb.append("Interior, ");
                    if (blueprint.hasIcon(Icon.SCOMP_LINK))
                        sb.append("Scomp link, ");
                    if (blueprint.hasIcon(Icon.SEPARATIST))
                        sb.append("Separatist, ");
                    if (blueprint.hasIcon(Icon.CLONE_ARMY))
                        sb.append("Clone Army, ");


                    if (blueprint.getCardSubtype().equals(CardSubtype.SYSTEM)) {
                        int parsec = blueprint.getParsec();
                        sb.append("<br>");
                        sb.append("Parsec: ");
                        sb.append(parsec);
                    }

                }

                if (blueprint.isCardTypeDeployed()
                        && Filters.or(Filters.character, Filters.creature, Filters.starship, Filters.vehicle).accepts(_swccgoGame, card)) {

                    Float deployCost = blueprint.getDeployCost();
                    if (deployCost != null) {
                        sb.append("<br>");
                        sb.append("Deploy cost: ");
                        sb.append("<div>");
                        sb.append(deployCost);
                        sb.append("</div>");
                    }
                }

            }

            // Surround with div (if any card info)
            if (sb.length() > 0) {
                sb.insert(0, "<div class='cardInfo'>");
                sb.append("</div>");
            }

            return sb.toString();

        } finally {
            _writeLock.unlock();
        }
    }

    public void startGame() {
        _writeLock.lock();
        try {
            watchPassing();
            try {
                startTape();
            } catch (RuntimeException e) {
                LOG.error("Game " + _gameId + " is not remembered", e);
            }
            try {
                _swccgoGame.startGame();
            } catch (RuntimeException | StackOverflowError | LinkageError e) {
                capture(GameCapture.ERROR, e);
                throw e;
            }
            SaveHooks hooks = _saveHooks;
            if (hooks != null)
                hooks.started();
            startClocksForUsersPendingDecision();
        } finally {
            _writeLock.unlock();
        }
    }

    /** Carries on a game loaded from a save: a bot whose turn it is plays on. */
    public void resumeGame() {
        _writeLock.lock();
        try {
            watchPassing();
            if (_manySeats)
                _swccgoGame.holdGameStats(false);
            _userFeedback.showPending();
            startClocksForUsersPendingDecision();
        } finally {
            _writeLock.unlock();
        }
    }

    private void answered(String playerId, String answer) {
        GameTape tape = _tape;
        if (tape != null)
            tape.answered(playerId, answer);
        DecisionRecords records = _decisions;
        if (records != null) {
            try {
                records.answered(_gameId, _swccgoGame, playerId, answer);
            } catch (RuntimeException e) {
                LOG.error("Game " + _gameId + " decision record missed an answer", e);
                _decisions = null;
            }
        }
        SaveHooks hooks = _saveHooks;
        if (hooks != null)
            hooks.answered(playerId, answer);
        if (_swccgoGame != null && _swccgoGame.isFinished())
            closeDecisions();
    }

    /** The game is over: the last answer keeps the position hash of the end, and the file stays. */
    private void closeDecisions() {
        DecisionRecords records = _decisions;
        if (records == null)
            return;
        try {
            records.finish(_gameId, _swccgoGame);
        } catch (RuntimeException e) {
            LOG.error("Game " + _gameId + " decision record was not closed", e);
        }
    }

    private void touched(String playerId) {
        SaveHooks hooks = _saveHooks;
        if (hooks != null && isPlayerPlaying(playerId))
            hooks.touched();
    }

    public void cleanup() {
        // The cleaner runs every second. If this game is in the middle of processing a player
        // action (which holds the write lock for the whole action), skip this pass instead of
        // waiting for it; the next pass will pick it up.
        if (!_writeLock.tryLock())
            return;
        try {
            long currentTime = System.currentTimeMillis();
            Map<String, GameCommunicationChannel> channelsCopy = new HashMap<String, GameCommunicationChannel>(_communicationChannels);
            for (Map.Entry<String, GameCommunicationChannel> playerChannels : channelsCopy.entrySet()) {
                String playerId = playerChannels.getKey();
                // Channel is stale (user no longer connected to game, to save memory, we remove the channel
                // User can always reconnect and establish a new channel
                GameCommunicationChannel channel = playerChannels.getValue();
                if (currentTime > channel.getLastAccessed() + _playerDecisionTimeoutPeriod) {
                    _swccgoGame.removeGameStateListener(channel);
                    _lastSeen.put(playerId, channel.getLastAccessed());
                    _communicationChannels.remove(playerId);
                }
            }
            tellWhoIsAsked(true);

            if (isLeftToBots()) {
                for (String bot : getBots())
                    _swccgoGame.requestCancel(bot);
                return;
            }

            // Bot games wait for the player indefinitely (like a video game); an idle one is saved and unloaded
            // instead, where saves are on, and on the Test server it is called off (docs/idle-tables.md).
            if (_swccgoGame.getGameState() != null && _swccgoGame.getWinner() == null && !isUntimed() && currentTime >= _clocksStandUntil) {
                for (Map.Entry<String, Long> playerDecision : new HashMap<String, Long>(_decisionQuerySentTimes).entrySet()) {
                    String playerId = playerDecision.getKey();
                    long decisionSent = Math.max(playerDecision.getValue(), _clocksStandUntil);
                    // more than two players: someone who went out a moment ago in this loop, or was answered for, has no clock
                    if (_manySeats && !_decisionQuerySentTimes.containsKey(playerId))
                        continue;

                    // After 3 minutes after start of game, if both players have not made at
                    // least one decision, just cancel the game.
                    if (someoneNeverShowedUp()
                            && _cancelIfNoActions
                            && (currentTime > decisionSent + (1000 * 60 * 3))) {
                        addTimeSpentOnDecisionToUserClock(playerId);
                        _swccgoGame.performAutoCancelGame();
                    }
                    else if (!_disablePlayerDecisionTimer && (currentTime > decisionSent + _playerDecisionTimeoutPeriod)) {
                        playerDropsOut(playerId, GameEndReason.LOSS__DECISION_TIMEOUT);
                    }
                }

                for (Map.Entry<String, Integer> playerClock : _playerClocks.entrySet()) {
                    String player = playerClock.getKey();
                    if (_manySeats && !isPlayerStillIn(player))
                        continue;
                    if (_maxSecondsForGamePerPlayer + _secondsGameTimerExtended - playerClock.getValue() - getCurrentUserPendingTime(player) < 0) {
                        playerDropsOut(player, GameEndReason.LOSS__GAME_TIMEOUT);
                    }
                }
            }
        } finally {
            _writeLock.unlock();
        }
    }

    public void extendGameTimer(Player player, int minutesToExtend) {
        if (!_allowExtendGameTimer) {
            _userFeedback.sendWarning(player.getName(), "You can't extend the game timer for this game");
            return;
        }

        String playerName = player.getName();
        _writeLock.lock();
        try {
            if (isPlayerPlaying(playerName)) {
                _swccgoGame.requestExtendGameTimer(playerName, minutesToExtend);
                if (!isUntimed()) {
                    for (String bot : getBots())
                        _swccgoGame.requestExtendGameTimer(bot, minutesToExtend);
                }
                _secondsGameTimerExtended = _swccgoGame.getGameTimerExtendedInMinutes() * 60;
                if (_secondsGameTimerExtended > 0) {
                    _swccgoGame.getGameState().sendMessage("The game timer has been extended by " + minutesToExtend + " minutes, by request of all players");
                }
            }
        } finally {
            _writeLock.unlock();
        }
    }

    public void disableActionTimer(Player player) {
        if (_disablePlayerDecisionTimer)
            return;

        String playerId = player.getName();
        _writeLock.lock();
        try {
            if (isPlayerPlaying(playerId)) {
                _swccgoGame.requestDisableActionTimer(playerId);
                if (!isUntimed()) {
                    for (String bot : getBots())
                        _swccgoGame.requestDisableActionTimer(bot);
                }
                _disablePlayerDecisionTimer = _swccgoGame.isActionTimerDisabled();
                if (_disablePlayerDecisionTimer) {
                    _swccgoGame.getGameState().sendMessage("The action timer has been disabled, by request of all players");
                }
            }
        } finally {
            _writeLock.unlock();
        }
    }

    public void concede(Player player) {
        String playerId = player.getName();
        _writeLock.lock();
        try {
            if (_swccgoGame.getWinner() == null && isPlayerStillIn(playerId))
                playerDropsOut(playerId, GameEndReason.LOSS__CONCEDED);
        } finally {
            _writeLock.unlock();
        }
    }

    public void cancel(Player player) {
        if (!_cancellable) {
            _userFeedback.sendWarning(player.getName(), "You can't cancel this game");
        }

        String playerId = player.getName();
        _writeLock.lock();
        try {
            if (isPlayerPlaying(playerId)) {
                if (isBotGame()) {
                    // Bots agree to a cancel, so with one person in the game that person's request is enough
                    _swccgoGame.requestCancel(playerId);
                    for (String bot : getBots()) {
                        _swccgoGame.requestCancel(bot);
                    }
                } else {
                    _swccgoGame.requestCancel(playerId);
                }
            }
        } finally {
            _writeLock.unlock();
        }
    }

    private volatile DecisionGuard _decisionGuard;

    /** A check on every person's answer before the game takes it (a tutorial table's script), or null for none. */
    public void setDecisionGuard(DecisionGuard guard) {
        _decisionGuard = guard;
    }

    public synchronized void playerAnswered(Player player, int channelNumber, int decisionId, String answer) throws SubscriptionConflictException, SubscriptionExpiredException {
        String playerName = player.getName();
        _writeLock.lock();
        try {
            GameCommunicationChannel communicationChannel = _communicationChannels.get(playerName);
            if (communicationChannel != null) {
                if (communicationChannel.getChannelNumber() == channelNumber) {
                    AwaitingDecision awaitingDecision = _userFeedback.getAwaitingDecision(playerName);
                    if (awaitingDecision != null) {
                        if (awaitingDecision.getAwaitingDecisionId() == decisionId && !_swccgoGame.isFinished()) {
                            long startedAt = System.currentTimeMillis();
                            long started = System.nanoTime();
                            Long askedAt = _askedAt.remove(playerName);
                            String decisionText = awaitingDecision.getText();
                            try {
                                if (answer == null)
                                    throw new DecisionResultInvalidException("The page sent no answer");
                                DecisionGuard guard = _decisionGuard;
                                if (guard != null) {
                                    String refusal = guard.refuse(_swccgoGame, playerName, awaitingDecision, answer);
                                    if (refusal != null)
                                        throw new DecisionResultInvalidException(refusal);
                                }
                                trying(playerName, answer, awaitingDecision);
                                _userFeedback.participantDecided(playerName);
                                awaitingDecision.decisionMade(answer);
                                _botLoopGuard.personAnswered();

                                // Decision successfully made, add the time to user clock
                                addTimeSpentOnDecisionToUserClock(playerName);

                                _swccgoGame.carryOutPendingActionsUntilDecisionNeeded();
                                if (_pace != null)
                                    _pace.person(awaitingDecision, askedAt == null ? 0 : started - askedAt, System.nanoTime() - started);
                                answered(playerName, answer);
                                startClocksForUsersPendingDecision();

                            } catch (DecisionResultInvalidException decisionResultInvalidException) {
                                // Participant provided wrong answer - send a warning message, and ask again for the same decision
                                if (_tape != null)
                                    _tape.refused();
                                _userFeedback.sendWarning(playerName, decisionResultInvalidException.getWarningMessage());
                                _userFeedback.sendAwaitingDecision(playerName, awaitingDecision);
                            } catch (RuntimeException | StackOverflowError | OutOfMemoryError | LinkageError failure) {
                                // An Error too: without this the game would hang, with nobody asked anything
                                LOG.error("Error processing a decision in game " + _gameId, failure);
                                capture(GameCapture.ERROR, failure);
                                _swccgoGame.abortGame();
                            } finally {
                                logIfSlow("player", playerName, decisionId, decisionText, answer, startedAt);
                            }
                        }
                    }
                } else {
                    throw new SubscriptionConflictException();
                }
            } else {
                throw new SubscriptionExpiredException();
            }
        } finally {
            _writeLock.unlock();
        }
    }

    /**
     * Logs one line when a decision took longer than SLOW_ACTION_THRESHOLD_MS to process. The
     * time covers everything that ran under the game's write lock as a result of the answer:
     * the action itself, every triggered response, and for a human answer also any AI decisions
     * that followed before the next human decision was needed (those are logged separately as
     * kind "ai" so they can be told apart).
     */
    private void logIfSlow(String kind, String playerName, int decisionId, String decisionText, String answer, long startedAt) {
        long elapsedMs = System.currentTimeMillis() - startedAt;
        if (elapsedMs < SLOW_ACTION_THRESHOLD_MS)
            return;
        String phase = null;
        String currentPlayer = null;
        try {
            if (_swccgoGame.getGameState() != null) {
                phase = String.valueOf(_swccgoGame.getGameState().getCurrentPhase());
                currentPlayer = _swccgoGame.getGameState().getCurrentPlayerId();
            }
        } catch (RuntimeException ignored) {
            // Diagnostics only; never let logging break the game.
        }
        LOG.warn("Slow action: took=" + elapsedMs + "ms kind=" + kind + " game=" + _gameId
                + " player=" + playerName + " decisionId=" + decisionId
                + " decision=\"" + decisionText + "\" answer=\"" + answer + "\""
                + " phase=" + phase + " turnOf=" + currentPlayer);
    }

    public GameCommunicationChannel getCommunicationChannel(Player player, int channelNumber) throws PrivateInformationException, SubscriptionConflictException, SubscriptionExpiredException {
        String playerName = player.getName();
        if (!canWatch(player))
            throw new PrivateInformationException();

        _readLock.lock();
        try {
            touched(playerName);
            GameCommunicationChannel communicationChannel = _communicationChannels.get(playerName);
            if (communicationChannel != null) {
                if (communicationChannel.getChannelNumber() == channelNumber) {
                    return communicationChannel;
                } else {
                    throw new SubscriptionConflictException();
                }
            } else {
                throw new SubscriptionExpiredException();
            }
        } finally {
            _readLock.unlock();
        }
    }

    public void processVisitor(GameCommunicationChannel communicationChannel, int channelNumber, String playerName, ParticipantCommunicationVisitor visitor) {
        _readLock.lock();
        try {
            visitor.visitChannelNumber(channelNumber);
            for (GameEvent gameEvent : communicationChannel.consumeGameEvents())
                visitor.visitGameEvent(gameEvent);

            String warning = _userFeedback.consumeWarning(playerName);
            if (warning != null)
                visitor.visitGameEvent(new GameEvent(GameEvent.Type.W).message(warning));

            visitor.visitClock(getSecondsLeftMap(playerName));
        } finally {
            _readLock.unlock();
        }
    }

    public void signupUserForGame(Player player, ParticipantCommunicationVisitor visitor) throws PrivateInformationException {
        String playerName = player.getName();
        if (!canWatch(player))
            throw new PrivateInformationException();

        // Only allow viewing of playtesting formats game if player is a playtester or admin
        if (_swccgoGame.getFormat().isPlaytesting()
                && !(player.hasType(Player.Type.ADMIN)
                || player.hasType(Player.Type.PLAYTESTER))) {
            throw new PrivateInformationException();
        }

        _readLock.lock();
        try {
            touched(playerName);
            GameCommunicationChannel participantCommunicationChannel;
            int number;
            // Several pages may open at the same moment: the read lock lets them all in, and the game's set of listeners is not
            // made for that. A page left out of it would never hear of the game again.
            synchronized (_signingUp) {
                number = _channelNextIndex++;
                participantCommunicationChannel = new GameCommunicationChannel(playerName, number);
                _communicationChannels.put(playerName, participantCommunicationChannel);
                _swccgoGame.addGameStateListener(playerName, participantCommunicationChannel);
            }
            if (!_waitsFor.isEmpty())
                participantCommunicationChannel.waitsFor(getSecondsAsked());

            visitor.visitChannelNumber(number);

            for (GameEvent gameEvent : participantCommunicationChannel.consumeGameEvents())
                visitor.visitGameEvent(gameEvent);

            visitor.visitClock(getSecondsLeftMap(playerName));
        } finally {
            _readLock.unlock();
        }
    }

    /** Where the time went so far, in one line; null in a game for two. */
    public String getPace() {
        if (_pace == null)
            return null;
        com.gempukku.swccgo.game.seats.SeatsInPlay seats = _swccgoGame.getGameState().getSeatsInPlay();
        return _pace.summary(seats == null ? 0 : seats.getRound());
    }

    /** Starts the clock of everyone who is asked something now, and lets the bots among them answer. */
    private void startClocksForUsersPendingDecision() {
        startClocks();
        letBotsAnswer();
    }

    private void startClocks() {
        long currentTime = System.currentTimeMillis();
        for (String user : _userFeedback.getUsersPendingDecision()) {
            if (!_decisionQuerySentTimes.containsKey(user))
                _decisionQuerySentTimes.put(user, currentTime);
            if (_pace != null)
                _askedAt.putIfAbsent(user, System.nanoTime());
        }
        tellWhoIsAsked(false);
    }

    /**
     * With more than two players the pages show whom the table waits for. New questions are told by the cleaner, once a
     * second; an answered one is taken back at once.
     */
    private void tellWhoIsAsked(boolean withNew) {
        if (!_manySeats)
            return;
        long before = System.currentTimeMillis() - WAIT_TOLD_AFTER_MILLIS;
        Collection<String> pending = _swccgoGame.isFinished() ? Collections.<String>emptySet() : _userFeedback.getUsersPendingDecision();
        Map<String, Long> now = new LinkedHashMap<>();
        for (String player : _seatOrder) {
            Long since = pending.contains(player) ? _decisionQuerySentTimes.get(player) : null;
            if (since != null && (withNew ? since <= before || _waitsFor.containsKey(player) : _waitsFor.containsKey(player)))
                now.put(player, withNew ? since : _waitsFor.get(player));
        }
        if (now.equals(_waitsFor))
            return;
        _waitsFor = now;
        List<GameCommunicationChannel> channels;
        synchronized (_communicationChannels) {
            channels = new ArrayList<>(_communicationChannels.values());
        }
        for (GameCommunicationChannel channel : channels)
            channel.waitsFor(getSecondsAsked());
    }

    private Map<String, Integer> getSecondsAsked() {
        Map<String, Integer> seconds = new LinkedHashMap<>();
        for (String player : _waitsFor.keySet())
            seconds.put(player, getCurrentUserPendingTime(player));
        return seconds;
    }

    private void addTimeSpentOnDecisionToUserClock(String participantId) {
        Long queryTime = _decisionQuerySentTimes.remove(participantId);
        if (queryTime != null) {
            long currentTime = System.currentTimeMillis();
            long diffSec = _clocksStandUntil == 0 ? (currentTime - queryTime) / 1000
                    : Math.max(0, currentTime - Math.max(queryTime, _clocksStandUntil)) / 1000;
            _playerClocks.put(participantId, _playerClocks.get(participantId) + (int) diffSec);
        }
    }

    /**
     * Lets the bots answer until only people are asked something. In a game for two this happens here and now, as part
     * of the answer or start that led to it. With more seats there can be hundreds of bot answers before a person's
     * next one, so they are given on {@link BotThreads}, and the game's lock is free
     * between two of them. Call with the write lock held.
     */
    private void letBotsAnswer() {
        if (_manySeats) {
            if (!_botsScheduled && (nextBotAsked() != null || nextToBePassed() != null)) {
                _botsScheduled = true;
                _botsScheduledAt = System.nanoTime();
                BotThreads.execute(this::oneBotAnswerOnItsThread);
            }
            return;
        }
        while (true) {
            String person = nextToBePassed();
            if (person != null) {
                passFor(person);
                continue;
            }
            String bot = nextBotAsked();
            if (bot == null)
                return;
            botAnswers(bot);
        }
    }

    /**
     * A few answers of bots, for at most {@link #BOTS_TURN_NANOS} (a slow answer is finished), then back in the queue
     * behind the other games' bots. Passes for people who have no choice, too.
     */
    private void oneBotAnswerOnItsThread() {
        _writeLock.lock();
        try {
            _botsScheduled = false;
            if (!hasPersonIn() && !BotThreads.mayPlayAlone(_isOver)) {
                if (!_waitsForOtherBots)
                    _swccgoGame.getGameState().sendMessage("Only bots are left here. They go on when another game with only bots is over.");
                _waitsForOtherBots = _botsScheduled = true;
                BotThreads.executeLater(this::oneBotAnswerOnItsThread);
                return;
            }
            _waitsForOtherBots = false;
            if (endsWithoutPeople())
                return;
            _swccgoGame.holdGameStats(true);
            long until = System.nanoTime() + BOTS_TURN_NANOS;
            do {
                String person = nextToBePassed();
                String bot = person == null ? nextBotAsked() : null;
                if (person != null)
                    passFor(person);
                else if (bot != null)
                    botAnswers(bot);
                else
                    break;
                _botsScheduledAt = 0;
            } while (System.nanoTime() < until);
            _swccgoGame.holdGameStats(false);
            letBotsAnswer();
        } catch (RuntimeException | StackOverflowError | OutOfMemoryError | LinkageError e) {
            LOG.error("Error processing a bot's decision in game " + _gameId, e);
            capture(GameCapture.ERROR, e);
            _swccgoGame.abortGame();
            _swccgoGame.dropHeldGameStats();
        } finally {
            _writeLock.unlock();
        }
    }

    private boolean isOver() {
        return _destroyed || _swccgoGame.isFinished();
    }

    /**
     * Bots can get into a game that neither wins. Nobody is left to concede it, so after many rounds the bot with the
     * least Life Force does, one after the other, until the game is over.
     * @return true if one did
     */
    private boolean endsWithoutPeople() {
        SeatsInPlay seats = _swccgoGame.getGameState().getSeatsInPlay();
        if (seats == null || seats.getRound() <= BOTS_ONLY_ROUNDS || hasPersonIn() || _swccgoGame.isFinished())
            return false;
        String weakest = null;
        for (String player : seats.getPlayersIn())
            if (weakest == null || getLifeForceRemaining(player) < getLifeForceRemaining(weakest))
                weakest = player;
        if (weakest == null)
            return false;
        _swccgoGame.getGameState().sendMessage(weakest + " gives up: only bots are left after " + BOTS_ONLY_ROUNDS + " rounds");
        _swccgoGame.playerLost(weakest, GameEndReason.LOSS__CONCEDED);
        if (!_swccgoGame.isFinished()) {
            _swccgoGame.carryOutPendingActionsUntilDecisionNeeded();
            startClocks();
            letBotsAnswer();
        }
        return true;
    }

    /** Whether a person is still playing. */
    private boolean hasPersonIn() {
        com.gempukku.swccgo.game.seats.SeatsInPlay seats = _swccgoGame.getGameState().getSeatsInPlay();
        for (String player : _seatOrder)
            if (!AiRegistry.isAi(_gameId, player) && (seats == null || seats.isIn(player)))
                return true;
        return false;
    }

    /** How many players sat down. */
    public int getSeatCount() {
        return _seatOrder.size();
    }

    /** A person to pass for, because the question has no choice or because they passed in advance; or null. */
    private String nextToBePassed() {
        if (_destroyed || _swccgoGame.isFinished())
            return null;
        for (String player : _seatOrder)
            if (_userFeedback.isToBePassed(player) && !AiRegistry.isAi(_gameId, player))
                return player;
        return null;
    }

    private void passFor(String playerId) {
        AwaitingDecision decision = _userFeedback.takeToBePassed(playerId);
        _askedAt.remove(playerId);
        _decisionQuerySentTimes.remove(playerId);
        if (_pace != null)
            _pace.personPassed();
        trying(_manySeats && DefaultUserFeedback.hasNoChoice(decision) ? DecisionLog.Mark.PASS.of(playerId) : playerId, "", decision);
        try {
            decision.decisionMade("");
        } catch (DecisionResultInvalidException e) {
            throw new IllegalStateException("No pass for " + playerId + " on " + decision.getText(), e);
        }
        _swccgoGame.carryOutPendingActionsUntilDecisionNeeded();
        // a pass given in advance is an answer like any other: what the settings were is not needed to repeat the game
        answered(_manySeats && DefaultUserFeedback.hasNoChoice(decision) ? DecisionLog.Mark.PASS.of(playerId) : playerId, "");
        startClocks();
    }

    /** The cards that a question has chosen already for the player, as a bot's answer: it keeps them. Null when there are none. */
    static String suggestedCards(AwaitingDecision decision) {
        String[] suggested = decision.getDecisionParameters().get("preselected"), ids = decision.getDecisionParameters().get("cardId");
        if (suggested == null || ids == null)
            return null;
        List<String> chosen = new ArrayList<>();
        for (int i = 0; i < ids.length; i++)
            if ("true".equals(suggested[i]))
                chosen.add(ids[i]);
        return chosen.isEmpty() ? null : String.join(",", chosen);
    }

    /** The next bot with something to answer, in turn after the one that answered last; null when there is none. */
    private String nextBotAsked() {
        if (_destroyed || _swccgoGame.isFinished())
            return null;
        int last = _seatOrder.indexOf(_lastBot);
        for (int step = 1; step <= _seatOrder.size(); step++) {
            String player = _seatOrder.get((last + step) % _seatOrder.size());
            if (_userFeedback.getAwaitingDecision(player) != null && AiRegistry.isAi(_gameId, player) && !_botsGivenUp.contains(player))
                return player;
        }
        return null;
    }

    /** The bot as it plays this game: with more than two seats it also chooses between opponents. */
    private SwccgAiController botFor(String playerId) {
        SwccgAiController ai = AiRegistry.get(_gameId, playerId);
        if (!_manySeats)
            return ai;
        return _manySeatBots.computeIfAbsent(playerId, id -> new MultiSeatAi(ai));
    }

    /**
     * One bot answers one decision and the game runs on to the next one. A bot whose answer is refused, or whose code
     * fails, passes or takes the first choice that is accepted; a bot that has no answer at all is out.
     */
    private void botAnswers(String playerId) {
        _lastBot = playerId;
        AwaitingDecision decision = _userFeedback.getAwaitingDecision(playerId);
        SwccgAiController ai = botFor(playerId);
        long startedAt = System.currentTimeMillis();
        long started = System.nanoTime(), thought = 0;
        _askedAt.remove(playerId);
        String answer = null;
        try {
            GameState gameState = _swccgoGame.getGameState();
            String turnOf = gameState.getCurrentPlayerId();
            String phase = turnOf + ", turn " + (turnOf == null ? 0 : gameState.getPlayersLatestTurnNumber(turnOf)) + ", " + gameState.getCurrentPhase();
            BotLoopGuard.Advice advice = _botLoopGuard.next(phase);
            if (advice == BotLoopGuard.Advice.GIVE_UP) {
                giveUp(playerId, decision, "the bots gave " + _botLoopGuard.getAnswers() + " answers in one phase (" + phase + ")");
                return;
            }

            List<String> answers = new ArrayList<String>();
            if (advice == BotLoopGuard.Advice.PLAY) {
                try {
                    // Provide the full game reference for advanced AI features (e.g., deploy planning)
                    ai.setGame(_swccgoGame);
                    String suggested = suggestedCards(decision);
                    answers.add(decision.getDecisionParameters().containsKey("startingCredits") ? ""
                            : suggested != null ? suggested : ai.decide(playerId, decision, gameState));
                } catch (RuntimeException e) {
                    // the whole stack once in a while: a bot that fails at every question would fill the log
                    String failed = "Bot " + playerId + " failed to answer \"" + decision.getText() + "\" in game " + _gameId + "; it passes";
                    if (_botFailures++ < 3) {
                        LOG.error(failed, e);
                        capture(GameCapture.BOT, e);
                    }
                    else
                        LOG.error(failed + ": " + e);
                }
            } else if (_botLoopGuard.getAnswers() == _botLoopGuard.getMost() + 1) {
                LOG.error("Bots go round in circles in game " + _gameId + ": " + _botLoopGuard.getMost() + " answers in one phase ("
                        + phase + "), now " + playerId + " on \"" + decision.getText() + "\". They pass until the phase is over.");
            }

            thought = System.nanoTime() - started;
            answer = firstAccepted(playerId, decision, answers);
            if (answer == null) {
                giveUp(playerId, decision, "no answer to \"" + decision.getText() + "\" was accepted");
                return;
            }
            addTimeSpentOnDecisionToUserClock(playerId);
            sendBotChat(playerId, ai);
            _swccgoGame.carryOutPendingActionsUntilDecisionNeeded();
            if (_pace != null)
                _pace.bot(decision, _botsScheduledAt == 0 ? 0 : started - _botsScheduledAt, thought, System.nanoTime() - started - thought);
            answered(playerId, answer);
            startClocks();
        } finally {
            logIfSlow("ai", playerId, decision.getAwaitingDecisionId(), decision.getText(), answer, startedAt);
        }
    }

    /** Gives the first of these answers, else of the safe ones, that the decision takes; null when it takes none. */
    private String firstAccepted(String playerId, AwaitingDecision decision, List<String> answers) {
        boolean safeAdded = false;
        for (int i = 0; ; i++) {
            if (i == answers.size()) {
                if (safeAdded)
                    return null;
                safeAdded = true;
                answers.addAll(SafeAnswers.of(decision));
            }
            try {
                trying(playerId, answers.get(i), decision);
                _userFeedback.participantDecided(playerId);
                decision.decisionMade(answers.get(i));
                return answers.get(i);
            } catch (DecisionResultInvalidException e) {
                _userFeedback.sendAwaitingDecision(playerId, decision);
                if (i == 0)
                    LOG.warn("Bot " + playerId + " gave an answer that is not allowed in game " + _gameId + ": " + decision.getDecisionType()
                            + " \"" + decision.getText() + "\" answer=\"" + answers.get(i) + "\"");
            }
        }
    }

    private void giveUp(String playerId, AwaitingDecision decision, String why) {
        LOG.error("Bot " + playerId + " leaves game " + _gameId + ": " + why + "; asked: " + decision.getDecisionType() + " \"" + decision.getText() + "\"");
        _botsGivenUp.add(playerId);
        _botLoopGuard.gaveUp();
        addTimeSpentOnDecisionToUserClock(playerId);
        if (_tape != null)
            _tape.trying(DecisionLog.Mark.OUT.of(playerId), GameEndReason.LOSS__DECISION_TIMEOUT.name(), null);
        _swccgoGame.playerLost(playerId, GameEndReason.LOSS__DECISION_TIMEOUT);
        if (!_swccgoGame.isFinished()) {
            _swccgoGame.carryOutPendingActionsUntilDecisionNeeded();
            answered(DecisionLog.Mark.OUT.of(playerId), GameEndReason.LOSS__DECISION_TIMEOUT.name());
            startClocks();
        } else
            answered(DecisionLog.Mark.OUT.of(playerId), GameEndReason.LOSS__DECISION_TIMEOUT.name());
    }

    /**
     * A person concedes or runs out of time. In a game for two that ends it. With more seats the game goes on: what was
     * asked of this player is answered for them, and the others play on.
     */
    private void playerDropsOut(String playerId, GameEndReason reason) {
        addTimeSpentOnDecisionToUserClock(playerId);
        if (_tape != null)
            _tape.trying(DecisionLog.Mark.OUT.of(playerId), reason.name(), null);
        _swccgoGame.playerLost(playerId, reason);
        if (!_manySeats || _swccgoGame.isFinished()) {
            answered(DecisionLog.Mark.OUT.of(playerId), reason.name());
            return;
        }
        try {
            _swccgoGame.carryOutPendingActionsUntilDecisionNeeded();
            answered(DecisionLog.Mark.OUT.of(playerId), reason.name());
            _decisionQuerySentTimes.keySet().retainAll(_userFeedback.getUsersPendingDecision());
            startClocksForUsersPendingDecision();
        } catch (RuntimeException | StackOverflowError | LinkageError e) {
            LOG.error("Error after " + playerId + " went out of game " + _gameId, e);
            capture(GameCapture.ERROR, e);
            _swccgoGame.abortGame();
        }
    }

    /**
     * Whether the game may be cancelled because a player has not answered anything yet. With more than two seats only
     * while the starting cards are played: once the game is on, a player who does nothing runs out of time and the others
     * play on.
     */
    private boolean someoneNeverShowedUp() {
        return !_userFeedback.haveBothPlayersMadeAtLeastOneDecision()
                && (!_manySeats || _swccgoGame.getGameState().getCurrentPhase() == Phase.PLAY_STARTING_CARDS);
    }

    /** More than two seats: every person is out and nobody is looking, so the bots need not play on. */
    private boolean isLeftToBots() {
        if (!_manySeats || !_communicationChannels.isEmpty() || _swccgoGame.isFinished())
            return false;
        boolean anyPerson = false;
        for (String player : _seatOrder) {
            if (AiRegistry.isAi(_gameId, player))
                continue;
            anyPerson = true;
            if (isPlayerStillIn(player))
                return false;
        }
        return anyPerson;
    }

    private void sendBotChat(String playerId, SwccgAiController ai) {
        String chatMessage = ai.getChatMessage();
        if (chatMessage == null || chatMessage.isEmpty())
            return;
        // Prefer chat room for proper player message styling (blue messages)
        if (_chatRoom != null) {
            try {
                _chatRoom.sendMessage(playerId, chatMessage, true);
                return;
            } catch (PrivateInformationException | ChatCommandErrorException e) {
                // Fallback to game state message
            }
        }
        _swccgoGame.getGameState().sendMessage(playerId + ": " + chatMessage);
    }

    private int getCurrentUserPendingTime(String participantId) {
        if (!_decisionQuerySentTimes.containsKey(participantId))
            return 0;
        long queryTime = _decisionQuerySentTimes.get(participantId);
        long currentTime = System.currentTimeMillis();
        if (_clocksStandUntil != 0) {
            queryTime = Math.max(queryTime, _clocksStandUntil);
            currentTime = Math.max(queryTime, currentTime);
        }
        return (int) ((currentTime - queryTime) / 1000);
    }

    private Map<String, Integer> getSecondsLeftMap(String viewerName) {
        Map<String, Integer> secondsLeft = new HashMap<String, Integer>();
        for (Map.Entry<String, Integer> playerClock : _playerClocks.entrySet()) {
            String playerClockName = playerClock.getKey();
            secondsLeft.put(playerClockName, _maxSecondsForGamePerPlayer + _secondsGameTimerExtended - playerClock.getValue() - getCurrentUserPendingTime(playerClockName));
        }
        if (_disablePlayerDecisionTimer || isUntimed()) {
            secondsLeft.put("decisionLimit", 0);
            secondsLeft.put("decisionClock", 0);
        } else {
            secondsLeft.put("decisionLimit", _playerDecisionTimeoutPeriod / 1000);
            secondsLeft.put("decisionClock", getCurrentUserPendingTime(viewerName));
        }
        return secondsLeft;
    }

    public int getLifeForceRemaining(String playerId) {
        if (_swccgoGame == null || _swccgoGame.getGameState() == null || playerId == null)
            return 0;
        return _swccgoGame.getGameState().getPlayerLifeForce(playerId);
    }

    public int getHandCount(String playerId) {
        if (_swccgoGame == null || _swccgoGame.getGameState() == null || playerId == null)
            return 0;
        List<PhysicalCard> hand = _swccgoGame.getGameState().getHand(playerId);
        return hand == null ? 0 : hand.size();
    }

    public int getLostPileCount(String playerId) {
        if (_swccgoGame == null || _swccgoGame.getGameState() == null || playerId == null)
            return 0;
        List<PhysicalCard> lost = _swccgoGame.getGameState().getLostPile(playerId);
        return lost == null ? 0 : lost.size();
    }

    private String getPlayerLifeForce() {
        if(_isPrivate)
            return "";

        StringBuilder stringBuilder = new StringBuilder();
        if (_manySeats) {
            for (String player : _seatOrder)
                stringBuilder.append(stringBuilder.length() == 0 ? "" : ", ")
                        .append(isPlayerStillIn(player) ? String.valueOf(_swccgoGame.getGameState().getPlayerLifeForce(player)) : "out");
            return stringBuilder.toString();
        }
        for (SwccgGameParticipant player : _playersPlaying) {
            stringBuilder.append(_swccgoGame.getGameState().getPlayerLifeForce(player.getPlayerId())).append(", ");
        }
        if (stringBuilder.length() > 0) {
            stringBuilder.delete(stringBuilder.length() - 2, stringBuilder.length());
        }
        return stringBuilder.toString();
    }

    public String getDeckString(Side side) {
        return _swccgoGame.getDeckString(side);
    }

    /**
     * Gets the deck archetype being played by the specified player.
     * @param playerId the player
     * @return the deck archetype label
     */
    public String getDeckArchetypeLabel(String playerId) {
        if (_swccgoGame.getGameState().getCurrentPhase() == Phase.PLAY_STARTING_CARDS) {
            return null;
        }
        PhysicalCard startingLocation = _swccgoGame.getModifiersQuerying().getStartingLocation(playerId);
        PhysicalCard objective = _swccgoGame.getGameState().getObjectivePlayed(playerId);
        PhysicalCard startingInterrupt = _swccgoGame.getGameState().getStartingInterruptPlayed(playerId);

        // Based on starting location
        if (startingLocation != null) {
            if (Filters.Massassi_Throne_Room.accepts(_swccgoGame, startingLocation)) {
                // Throne Room Mains
                return "TRM";
            }
            if (startingInterrupt != null) {
                if (Filters.Careful_Planning.accepts(_swccgoGame, startingInterrupt)
                        && startingInterrupt.getBlueprint().hasVirtualSuffix()
                        && startingLocation.getBlueprint().getSystemName() != null) {
                    // Careful Planning (v)
                    return startingLocation.getBlueprint().getSystemName() + " CPv";
                }
                if (Filters.Combat_Readiness.accepts(_swccgoGame, startingInterrupt)
                        && startingInterrupt.getBlueprint().hasVirtualSuffix()
                        && startingLocation.getBlueprint().getSystemName() != null) {
                    // Combat Readiness (v)
                    return startingLocation.getBlueprint().getSystemName() + " CRv";
                }
                if(Filters.Slip_Sliding_Away.accepts(_swccgoGame, startingInterrupt)
                        && startingInterrupt.getBlueprint().hasVirtualSuffix()
                        && startingLocation.getBlueprint().getTitle() != null){
                    // Slip Sliding Away (v)
                    return startingLocation.getBlueprint().getTitle() + " SSAv";
                }
                if(Filters.Something_About_This_Boy.accepts(_swccgoGame, startingInterrupt)) {
                    // Something About This Boy
                    return "Boy";
                }
                if(Filters.Let_The_Wookiee_Win.accepts(_swccgoGame, startingInterrupt)
                        && startingInterrupt.getBlueprint().hasVirtualSuffix()
                        && startingLocation.getBlueprint().getTitle() != null){
                    // Let The Wookiee Win (v)
                    return startingLocation.getBlueprint().getTitle() + " LTWWv";
                }
                if(Filters.title("I Am Part Of The Living Force").accepts(_swccgoGame, startingInterrupt)
                    && startingLocation.getBlueprint().getTitle() != null)  {
                    // Communing (ignore the location)
                    String communer = _swccgoGame.getModifiersQuerying().getExtraInformationForArchetypeLabel(playerId);
                    if (communer==null)
                        return "Communing";
                    else
                        return "Communing - "+communer;
                }
                if(Filters.title(Title.The_Rise_Of_Skywalker).accepts(_swccgoGame, startingInterrupt)
                    && startingLocation.getBlueprint().getTitle() != null) {
                    // The Force Is Strong In My Family
                    String hero = _swccgoGame.getModifiersQuerying().getExtraInformationForArchetypeLabel(playerId);
                    if (hero==null)
                        return "Skywalker Saga";
                    else
                        return "Skywalker Saga - "+hero;
                }
                if(Filters.title(Title.Rise_Of_The_Sith).accepts(_swccgoGame, startingInterrupt)
                        && startingLocation.getBlueprint().getTitle() != null) {
                    // Revenge Of The Sith
                    String apprentice = _swccgoGame.getModifiersQuerying().getExtraInformationForArchetypeLabel(playerId);
                    if (apprentice==null)
                        return "ROTS";
                    else
                        return "ROTS - "+apprentice;
                }
                if (Filters.Communing.accepts(_swccgoGame, startingInterrupt)
                        && startingInterrupt.getBlueprint().isLegacy()) {
                    // Legacy Communing (ignore the location)
                    return "Communing";
                }
                if (Filters.title("It Is The Future You See").accepts(_swccgoGame, startingInterrupt)
                        && startingInterrupt.getBlueprint().hasVirtualSuffix()
                        && startingInterrupt.getBlueprint().isLegacy()) {
                    //Sonn v (ignore the location)
                    return "Sonn v";
                }

                return startingLocation.getBlueprint().getTitle() + (startingLocation.getBlueprint().hasVirtualSuffix()?" v":"");
            }

            return startingLocation.getBlueprint().getTitle() + (startingLocation.getBlueprint().hasVirtualSuffix()?" v":"");
        }

        // Based on Objective
        if (objective != null) {
            String objectiveLabel = null;
            if (Filters.or(Filters.title(Title.A_Great_Tactician_Creates_Plans), Filters.title(Title.The_Result_Is_Often_Resentment)).accepts(_swccgoGame, objective)) {
                // A Great Tactician Creates Plans
                objectiveLabel = "Thrawn";
            }
            if (Filters.or(Filters.Agents_In_The_Court, Filters.No_Love_For_The_Empire).accepts(_swccgoGame, objective)) {
                // Agents In The Court
                objectiveLabel = "AITC";
            }
            if (Filters.or(Filters.Agents_Of_Black_Sun, Filters.Vengeance_Of_The_Dark_Prince).accepts(_swccgoGame, objective)) {
                // Agents Of Black Sun
                objectiveLabel = "AOBS";
            }
            if (Filters.or(Filters.A_Stunning_Move, Filters.A_Valuable_Hostage).accepts(_swccgoGame, objective)) {
                // A Stunning Move
                objectiveLabel = "ASM";
            }
            if (Filters.or(Filters.Bring_Him_Before_Me, Filters.Take_Your_Fathers_Place).accepts(_swccgoGame, objective)) {
                // Bring Him Before Me
                objectiveLabel = "BHBM";
            }
            if (Filters.or(Filters.Carbon_Chamber_Testing, Filters.My_Favorite_Decoration).accepts(_swccgoGame, objective)) {
                // Carbon Chamber Testing
                objectiveLabel = "CCT";
            }
            if (Filters.or(Filters.Well_Handle_This, Filters.Duel_Of_The_Fates, Filters.Let_Them_Make_The_First_Move, Filters.At_Last_We_Will_Have_Revenge).accepts(_swccgoGame, objective)) {
                // Combat
                objectiveLabel = "Combat";
            }
            if (Filters.or(Filters.Court_Of_The_Vile_Gangster, Filters.I_Shall_Enjoy_Watching_You_Die).accepts(_swccgoGame, objective)) {
                // Court Of The Vile Gangster
                objectiveLabel = "Court";
            }
            if (Filters.or(Filters.Dantooine_Base_Operations, Filters.More_Dangerous_Than_You_Realize).accepts(_swccgoGame, objective)) {
                // Dantooine Base Operations
                objectiveLabel = "DBO";
            }
            if (Filters.or(Filters.City_In_The_Clouds, Filters.You_Truly_Belong_Here_With_Us).accepts(_swccgoGame, objective)) {
                // City In The Clouds
                objectiveLabel = "City In The Clouds";
            }
            if (Filters.or(Filters.Twin_Suns_Of_Tatooine, Filters.Well_Trained_In_The_Jedi_Arts).accepts(_swccgoGame, objective)) {
                // Twin Suns
                objectiveLabel = "Twin Suns";
            }
            if (Filters.or(Filters.Diplomatic_Mission_To_Alderaan, Filters.A_Weakness_Can_Be_Found).accepts(_swccgoGame, objective)) {
                // Diplomatic Mission To Alderaan
                objectiveLabel = "Diplo";
            }
            if (Filters.or(Filters.Endor_Operations, Filters.Imperial_Outpost).accepts(_swccgoGame, objective)) {
                if (startingInterrupt != null && Filters.Operational_As_Planned.accepts(_swccgoGame, startingInterrupt)) {
                    // That Thing's Operational
                    objectiveLabel = "TTO";
                } else {
                    // Endor Operations
                    objectiveLabel = "Endor Ops";
                }
            }
            if (Filters.or(Filters.title("The First Order Reigns"), Filters.title(Title.The_Resistance_Is_Doomed)).accepts(_swccgoGame, objective)) {
                // The First Order Reigns
                objectiveLabel = "The First Order Reigns";
            }
            if (Filters.or(Filters.He_Is_The_Chosen_One, Filters.He_Will_Bring_Balance).accepts(_swccgoGame, objective)) {
                // He Is The Chosen One
                objectiveLabel = "HITCO";
            }
            if (Filters.or(Filters.Hidden_Base, Filters.Systems_Will_Slip_Through_Your_Fingers).accepts(_swccgoGame, objective)) {
                // Hidden Base
                objectiveLabel = "Hidden Base";
            }
            if (Filters.or(Filters.The_Hidden_Path, Filters.Gather_Allies_And_Train).accepts(_swccgoGame, objective)) {
                // The Hidden Path
                objectiveLabel = "Hidden Path";
            }
            if (Filters.or(Filters.Hunt_Down_And_Destroy_The_Jedi, Filters.Their_Fire_Has_Gone_Out_Of_The_Universe).accepts(_swccgoGame, objective)) {
                // Hunt Down
                objectiveLabel = "Hunt Down";
            }
            if (Filters.or(Filters.Hunt_For_The_Droid_General, Filters.Hes_A_Coward).accepts(_swccgoGame, objective)) {
                // Hunt For The Droid General
                objectiveLabel = "Hunt For The Droid General";
            }
            if (Filters.or(Filters.The_Hyperdrive_Generators_Gone, Filters.Well_Need_A_New_One).accepts(_swccgoGame, objective)) {
                // The Hyperdrive Generators Gone
                objectiveLabel = "Hyperdrive";
            }
            if (Filters.or(Filters.I_Want_That_Map, Filters.And_Now_Youll_Give_It_To_Me).accepts(_swccgoGame, objective)) {
                // I Want That Map
                objectiveLabel = "Map";
            }
            if (Filters.or(Filters.Imperial_Entanglements, Filters.No_One_To_Stop_Us_This_Time).accepts(_swccgoGame, objective)) {
                // Imperial Entanglements
                objectiveLabel = "IE";
            }
            if (Filters.or(Filters.Invasion, Filters.In_Complete_Control).accepts(_swccgoGame, objective)) {
                // Invasion
                objectiveLabel = "Invasion";
            }
            if (Filters.or(Filters.ISB_Operations, Filters.Empires_Sinister_Agents).accepts(_swccgoGame, objective)) {
                // ISB Operations
                objectiveLabel = "ISB";
            }
            if (Filters.or(Filters.The_Galaxy_May_Need_A_Legend, Filters.We_Need_Luke_Skywalker).accepts(_swccgoGame, objective)) {
                // The Galaxy May Need A Legend
                objectiveLabel = "Legend";
            }
            if (Filters.or(Filters.title(Title.I_Can_Bring_You_In_Warm), Filters.title(Title.Or_I_Can_Bring_You_In_Cold)).accepts(_swccgoGame, objective)) {
                objectiveLabel = "Mando";
            }
            if (Filters.or(Filters.Massassi_Base_Operations, Filters.One_In_A_Million).accepts(_swccgoGame, objective)) {
                // Massassi Base Operations
                objectiveLabel = "MBO";
            }
            if (Filters.or(Filters.My_Kind_Of_Scum, Filters.Fearless_And_Inventive).accepts(_swccgoGame, objective)) {
                // My Kind Of Scum
                objectiveLabel = "MKOS";
            }
            if (Filters.or(Filters.Mind_What_You_Have_Learned, Filters.Save_You_It_Can).accepts(_swccgoGame, objective)) {
                // Mind What Your Have Learned
                objectiveLabel = "MWYHL";
            }
            if (Filters.or(Filters.They_Have_No_Idea_Were_Coming, Filters.Until_We_Win_Or_The_Chances_Are_Spent).accepts(_swccgoGame, objective)) {
                // They Have No Idea We're Coming
                objectiveLabel = "No Idea";
            }
            if (Filters.or(Filters.Old_Allies, Filters.We_Need_Your_Help).accepts(_swccgoGame, objective)) {
                // Old Allies
                objectiveLabel = "Old Allies";
            }
            if (Filters.or(Filters.On_The_Verge_Of_Greatness, Filters.Taking_Control_Of_The_Weapon).accepts(_swccgoGame, objective)) {
                // On The Verge Of Greatness
                objectiveLabel = "On The Verge Of Greatness";
            }
            if (Filters.or(Filters.Local_Uprising, Filters.Liberation).accepts(_swccgoGame, objective)) {
                // Operatives
                objectiveLabel = "Local Uprising";

                if (!objective.getBlueprint().hasVirtualSuffix()) {
                    String system = _swccgoGame.getModifiersQuerying().getExtraInformationForArchetypeLabel(playerId);
                    if (system != null)
                        objectiveLabel = "Local Uprising - " + system;
                }
            }
            if (Filters.or(Filters.Imperial_Occupation, Filters.Imperial_Control).accepts(_swccgoGame, objective)) {
                // Operatives
                    objectiveLabel = "Imperial Occupation";

                if (!objective.getBlueprint().hasVirtualSuffix()) {
                    String system = _swccgoGame.getModifiersQuerying().getExtraInformationForArchetypeLabel(playerId);
                    if (system != null)
                        objectiveLabel = "Imperial Occupation - " + system;
                }
            }
            if (Filters.or(Filters.You_Can_Either_Profit_By_This, Filters.Or_Be_Destroyed).accepts(_swccgoGame, objective)) {
                // You Can Either Profit By This...
                objectiveLabel = "Profit";
            }
            if (Filters.or(Filters.title("The Empire Knows We're Here"), Filters.title("Prepare For Ground Assault")).accepts(_swccgoGame, objective)) {
                // Protect The Ridge
                objectiveLabel = "The Empire Knows We're Here";
            }
            if (Filters.or(Filters.Quiet_Mining_Colony, Filters.Independent_Operation).accepts(_swccgoGame, objective)) {
                // Quiet Mining Colony
                objectiveLabel = "QMC";
            }
            if (Filters.or(Filters.Ralltiir_Operations, Filters.In_The_Hands_Of_The_Empire).accepts(_swccgoGame, objective)) {
                // Ralltiir Operations
                objectiveLabel = "ROps";
            }
            if (Filters.or(Filters.Rebel_Strike_Team, Filters.Garrison_Destroyed).accepts(_swccgoGame, objective)) {
                // Rebel Strike Team
                objectiveLabel = "RST";
            }
            if (Filters.or(Filters.Rescue_The_Princess, Filters.Sometimes_I_Amaze_Even_Myself).accepts(_swccgoGame, objective)) {
                // Rescue The Princess
                objectiveLabel = "RTP";
            }
            if (Filters.or(Filters.Plead_My_Case_To_The_Senate, Filters.Sanity_And_Compassion, Filters.My_Lord_Is_That_Legal, Filters.I_Will_Make_It_Legal).accepts(_swccgoGame, objective)) {
                // Senate
                objectiveLabel = "Senate";
            }
            if (Filters.or(Filters.title("More Systems Will Rally To Our Cause"), Filters.title("The Galaxy Torn Apart")).accepts(_swccgoGame, objective)) {
                // Separatists
                objectiveLabel = "Rally To Our Cause";
            }
            if (Filters.or(Filters.Wookiee_Slaving_Operation, Filters.Indentured_To_The_Empire).accepts(_swccgoGame, objective)) {
                //Wookiee Slaving Operation
                objectiveLabel = "Slavers";
            }
            if (Filters.or(Filters.Shadow_Collective, Filters.You_Know_Who_I_Answer_To).accepts(_swccgoGame, objective)) {
                // Shadow Collective
                objectiveLabel = "Shadow Collective";
            }
            if (Filters.or(Filters.Set_Your_Course_For_Alderaan, Filters.The_Ultimate_Power_In_The_Universe).accepts(_swccgoGame, objective)) {
                // Set Your Course For Alderaan
                objectiveLabel = "SYCFA";
            }
            if (Filters.or(Filters.This_Deal_Is_Getting_Worse_All_The_Time, Filters.Pray_I_Dont_Alter_It_Any_Further).accepts(_swccgoGame, objective)) {
                // This Deal Is Getting Worse All The Time
                objectiveLabel = "TDIGWATT";
            }
            if (Filters.or(Filters.There_Is_Good_In_Him, Filters.I_Can_Save_Him).accepts(_swccgoGame, objective)) {
                // There Is Good In Him
                objectiveLabel = "TIGIH";
            }
            if (Filters.or(Filters.The_Shield_Will_Be_Down_In_Moments, Filters.Imperial_Troops_Have_Entered_The_Base).accepts(_swccgoGame, objective)) {
                // Walkers
                objectiveLabel = "Walkers";
            }
            if (Filters.or(Filters.No_Money_No_Parts_No_Deal, Filters.Youre_A_Slave).accepts(_swccgoGame, objective)) {
                // Watto
                objectiveLabel = "Watto";
            }
            if (Filters.or(Filters.We_Have_A_Plan, Filters.They_Will_Be_Lost_And_Confused).accepts(_swccgoGame, objective)) {
                // WHAP
                objectiveLabel = "WHAP";
            }
            if (Filters.or(Filters.Watch_Your_Step, Filters.This_Place_Can_Be_A_Little_Rough).accepts(_swccgoGame, objective)) {
                // Watch Your Step
                objectiveLabel = "WYS";
            }
            if (Filters.or(Filters.Yavin_4_Base_Operations, Filters.The_Time_To_Fight_Is_Now).accepts(_swccgoGame, objective)) {
                // Yavin 4 Operations
                objectiveLabel = "Y4O";
            }
            if (Filters.or(Filters.title("Zero Hour"), Filters.title("Liberation Of Lothal")).accepts(_swccgoGame, objective)) {
                // Zero Hour
                objectiveLabel = "Zero Hour";
            }
            if (objectiveLabel != null) {
                if (objective.getBlueprint().hasVirtualSuffix()) {
                    objectiveLabel = objectiveLabel + " v";
                }
                return objectiveLabel;
            }
        }

        return "Other";
    }


    public void addInGameStatisticsListener(GameStatisticsProcessor gameStatisticsProcessor) {
        _swccgoGame.addInGameStatisticsListener(gameStatisticsProcessor);
    }

    public void removeInGameStatisticsListener(GameStatisticsProcessor gameStatisticsProcessor) {
        _swccgoGame.removeInGameStatisticsListener(gameStatisticsProcessor);
    }

    public void removeAllInGameStatisticsListeners() {
        _swccgoGame.removeAllInGameStatisticsListeners();
    }
}
