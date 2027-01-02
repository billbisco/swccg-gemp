package com.gempukku.swccgo.game;

import com.gempukku.swccgo.game.capture.GameCaptures;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.AbstractServer;
import com.gempukku.swccgo.PrivateInformationException;
import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.chat.ChatCommandErrorException;
import com.gempukku.swccgo.chat.ChatRoomMediator;
import com.gempukku.swccgo.chat.ChatServer;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.InGameStatisticsDAO;
import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.game.save.DecisionRecords;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.util.SwccgUuid;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class SwccgoServer extends AbstractServer {
    private static final Logger log = LogManager.getLogger(SwccgoServer.class);

    private SwccgCardBlueprintLibrary _swccgCardBlueprintLibrary;

    private Map<String, SwccgGameMediator> _runningGames = new ConcurrentHashMap<String, SwccgGameMediator>();
    private Set<String> _gameDeathWarningsSent = new HashSet<String>();

    private final Map<String, Date> _finishedGamesTime = Collections.synchronizedMap(new LinkedHashMap<String, Date>());
    private final long _timeToGameDeath = 1000 * 60 * 5; // 5 minutes
    private final long _timeToGameDeathWarning = 1000 * 60 * 4; // 4 minutes

    private DeckDAO _deckDao;
    private InGameStatisticsDAO _inGameStatisticsDAO;

    private ChatServer _chatServer;
    private GameRecorder _gameRecorder;
    private volatile GameCaptures _captures;
    /** When set, games keep a decision record here instead of on {@link #_gameRecorder}. Tests use this. */
    private volatile DecisionRecords _decisionRecords;
    private volatile long _closeIdleBotGamesMillis;
    private volatile long _closeIdleMiniGamesMillis;

    private ReadWriteLock _lock = new ReentrantReadWriteLock();

    public SwccgoServer(DeckDAO deckDao, SwccgCardBlueprintLibrary library, ChatServer chatServer, GameRecorder gameRecorder, InGameStatisticsDAO inGameStatisticsDAO) {
        _deckDao = deckDao;
        _swccgCardBlueprintLibrary = library;
        _chatServer = chatServer;
        _gameRecorder = gameRecorder;
        _inGameStatisticsDAO = inGameStatisticsDAO;
    }

    /** Where games are kept when something goes wrong in them; null keeps none. */
    public void setCaptures(GameCaptures captures) {
        _captures = captures;
    }

    /**
     * Decision records go here. Null uses the server's {@link GameRecorder} when it is a real one.
     * A stand-in recorder is left alone, so tests that watch it are not called for every answer.
     */
    public void useDecisionRecords(DecisionRecords records) {
        _decisionRecords = records;
    }

    private void keepDecisions(SwccgGameMediator mediator) {
        DecisionRecords records = _decisionRecords;
        if (records == null && _gameRecorder != null && _gameRecorder.getClass() == GameRecorder.class)
            records = _gameRecorder;
        if (records != null)
            mediator.setDecisionRecords(records);
    }

    /** After how many minutes without any of its people a game against bots is taken off the server; 0 is never ({@link IdleBotGames}). */
    public void setCloseIdleBotGamesAfter(int minutes) {
        _closeIdleBotGamesMillis = minutes * 60_000L;
    }

    /** After how many minutes without its player a mini-game against the computer is lost; 0 is never ({@link IdleBotGames}). */
    public void setCloseIdleMiniGamesAfter(int minutes) {
        _closeIdleMiniGamesMillis = minutes * 60_000L;
    }

    public GameCaptures getCaptures() {
        return _captures;
    }

    protected void cleanup() {
        _lock.writeLock().lock();
        try {
            long currentTime = System.currentTimeMillis();

            LinkedHashMap<String, Date> copy = new LinkedHashMap<String, Date>(_finishedGamesTime);
            for (Map.Entry<String, Date> finishedGame : copy.entrySet()) {
                String gameId = finishedGame.getKey();
                if (currentTime > finishedGame.getValue().getTime() + _timeToGameDeathWarning
                        && !_gameDeathWarningsSent.contains(gameId)) {
                    try {
                        _chatServer.getChatRoom(getChatRoomName(gameId)).sendMessage("System", "This game is already finished and will be shortly removed, please move to the Game Hall", true);
                    } catch (PrivateInformationException exp) {
                        // Ignore, sent as admin
                    } catch (ChatCommandErrorException e) {
                        // Ignore, no command
                    }
                    _gameDeathWarningsSent.add(gameId);
                }
                if (currentTime > finishedGame.getValue().getTime() + _timeToGameDeath) {
                    _runningGames.get(gameId).destroy();
                    AiRegistry.unregisterGame(gameId);
                    _gameDeathWarningsSent.remove(gameId);
                    _runningGames.remove(gameId);
                    _chatServer.destroyChatRoom(getChatRoomName(gameId));
                    _finishedGamesTime.remove(gameId);
                } else {
                    break;
                }
            }
        } finally {
            _lock.writeLock().unlock();
        }

        // Per-game cleanup is done outside the server-wide lock. Each mediator's cleanup()
        // needs that game's own write lock, which is held for the whole duration of a player
        // action. Holding the server-wide write lock while waiting for a busy game blocked
        // every getGameById() reader (all game long-polls and decision submits on the server)
        // for as long as that one action took.
        for (SwccgGameMediator swccgGameMediator : new ArrayList<SwccgGameMediator>(_runningGames.values()))
            swccgGameMediator.cleanup();

        // first, so that a mini-game ends the same way on every server
        if (_closeIdleMiniGamesMillis > 0)
            closeIdleMiniGames();
        if (_closeIdleBotGamesMillis > 0)
            closeIdleBotGames();
    }

    private void closeIdleMiniGames() {
        for (SwccgGameMediator game : new ArrayList<SwccgGameMediator>(_runningGames.values())) {
            try {
                if (game.loseIfLeft(_closeIdleMiniGamesMillis))
                    log.info("Mini-game " + game.getGameId() + " ended: its player was away for " + _closeIdleMiniGamesMillis / 60_000 + " minutes");
            } catch (RuntimeException exp) {
                log.error("The idle mini-game " + game.getGameId() + " could not be ended", exp);
            }
        }
    }

    private void closeIdleBotGames() {
        for (SwccgGameMediator game : new ArrayList<SwccgGameMediator>(_runningGames.values())) {
            try {
                if (game.callOffIfLeft(_closeIdleBotGamesMillis)) {
                    log.info("Game " + game.getGameId() + " against bots closed: nobody was there for " + _closeIdleBotGamesMillis / 60_000 + " minutes");
                    removeGame(game.getGameId());
                }
            } catch (RuntimeException exp) {
                log.error("The idle game " + game.getGameId() + " could not be closed", exp);
            }
        }
    }

    public static String getChatRoomName(String gameId) {
        return "Game" + gameId;
    }

    /**
     * Get the chat room mediator for a game.
     *
     * @param gameId the game ID
     * @return the chat room mediator, or null if not found
     */
    public ChatRoomMediator getGameChatRoom(String gameId) {
        return _chatServer.getChatRoom(getChatRoomName(gameId));
    }

    /** Lets these players watch a private game, and read and write in its chat. */
    public void setWatchers(SwccgGameMediator mediator, java.util.Collection<String> names) {
        if (names.isEmpty())
            return;
        mediator.setWatchers(names);
        ChatRoomMediator chatRoom = getGameChatRoom(mediator.getGameId());
        if (chatRoom != null)
            chatRoom.allow(names);
    }

    public SwccgGameMediator createNewGame(SwccgFormat swccgFormat, League league, String tournamentName, final SwccgGameParticipant[] participants, boolean allowSpectators, boolean cancelIfNoActions, boolean allowCancelling, boolean allowSpectatorsToViewChat, boolean allowSpectatorsToChat, boolean allowExtendGameTimer, int decisionTimeoutSeconds, int timePerPlayerMinutes, boolean isPrivate, boolean inGameStatisticsOn, boolean bonusAbilitiesEnabled) {
        return createNewGame(swccgFormat, league, tournamentName, participants, allowSpectators, cancelIfNoActions,
                allowCancelling, allowSpectatorsToViewChat, allowSpectatorsToChat, allowExtendGameTimer,
                decisionTimeoutSeconds, timePerPlayerMinutes, isPrivate, inGameStatisticsOn, bonusAbilitiesEnabled, null);
    }

    public SwccgGameMediator createNewGame(SwccgFormat swccgFormat, League league, String tournamentName, final SwccgGameParticipant[] participants, boolean allowSpectators, boolean cancelIfNoActions, boolean allowCancelling, boolean allowSpectatorsToViewChat, boolean allowSpectatorsToChat, boolean allowExtendGameTimer, int decisionTimeoutSeconds, int timePerPlayerMinutes, boolean isPrivate, boolean inGameStatisticsOn, boolean bonusAbilitiesEnabled, Integer maxPlayerTimeSecondsOverride) {
        return createNewGame(swccgFormat, league, tournamentName, participants, allowSpectators, cancelIfNoActions,
                allowCancelling, allowSpectatorsToViewChat, allowSpectatorsToChat, allowExtendGameTimer,
                decisionTimeoutSeconds, timePerPlayerMinutes, isPrivate, inGameStatisticsOn, bonusAbilitiesEnabled,
                maxPlayerTimeSecondsOverride, true);
    }

    /**
     * Creates a game.
     * @param recordGame false for a guest game: no replay, no game history and no in-game statistics, because the
     *                   guest has no account to record them under
     */
    public SwccgGameMediator createNewGame(SwccgFormat swccgFormat, League league, String tournamentName, final SwccgGameParticipant[] participants, boolean allowSpectators, boolean cancelIfNoActions, boolean allowCancelling, boolean allowSpectatorsToViewChat, boolean allowSpectatorsToChat, boolean allowExtendGameTimer, int decisionTimeoutSeconds, int timePerPlayerMinutes, boolean isPrivate, boolean inGameStatisticsOn, boolean bonusAbilitiesEnabled, Integer maxPlayerTimeSecondsOverride, boolean recordGame) {
        _lock.writeLock().lock();
        try {
            if (participants.length < 2)
                throw new IllegalArgumentException("There has to be at least two players");
            /*
             * Generate a new table ID based on a UUID.
             * Generating the table ID from a UUID means that the previous method of auto-incrememting the tableId
             * is removed from the internal memory of the gemp server.
             */
            final String gameId = new SwccgUuid().generateNewTableId();


            Set<String> allowedUsers = new HashSet<String>();
            for (SwccgGameParticipant participant : participants) {
                allowedUsers.add(participant.getPlayerId());
            }

            if (!allowSpectatorsToViewChat||isPrivate) {
                _chatServer.createPrivateChatRoom(getChatRoomName(gameId), false, allowedUsers, 30);
            } else {
                _chatServer.createChatRoom(getChatRoomName(gameId), false, 90, allowedUsers, allowSpectatorsToChat, swccgFormat.isPlaytesting());
            }

            /*
             * This is the game timer.
             * A standard game is 60 minutes, or: timePerPlayerMinutes * 60;
             * Casual hall Game Timer presets pass maxPlayerTimeSecondsOverride (bank seconds).
             */
            int maxPlayerTime = maxPlayerTimeSecondsOverride != null
                    ? maxPlayerTimeSecondsOverride.intValue()
                    : timePerPlayerMinutes * swccgFormat.getDefaultGameTimerMinutes();
            SwccgGameMediator swccgGameMediator = new SwccgGameMediator(gameId, swccgFormat, league, participants, _swccgCardBlueprintLibrary,
                        maxPlayerTime, allowSpectators, cancelIfNoActions, allowCancelling, allowExtendGameTimer, decisionTimeoutSeconds, isPrivate,
                        bonusAbilitiesEnabled&&(tournamentName==null||tournamentName.equals("Casual")));
            swccgGameMediator.setTournamentName(tournamentName);
            tellLooks(swccgGameMediator);
            swccgGameMediator.setPriorAwards(_gameRecorder.priorAwards());

            swccgGameMediator.addGameResultListener(
                    new GameResultListener() {
                        @Override
                        public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
                            _finishedGamesTime.put(gameId, new Date());
                        }

                        @Override
                        public void gameCancelled() {
                            _finishedGamesTime.put(gameId, new Date());
                        }
                    });
            swccgGameMediator.sendMessageToPlayers("You're starting a game of " + swccgFormat.getName());

            if (inGameStatisticsOn && !isPrivate && recordGame)
                swccgGameMediator.addInGameStatisticsListener(new GameStatisticsProcessor(_inGameStatisticsDAO, gameId));

            StringBuilder players = new StringBuilder();
            Map<String, String> deckNames = new HashMap<String, String>();
            for (SwccgGameParticipant participant : participants) {
                deckNames.put(participant.getPlayerId(), participant.getDeck().getDeckName());
                if (players.length() > 0)
                    players.append(", ");
                players.append(participant.getPlayerId());
            }

            swccgGameMediator.sendMessageToPlayers("Players in the game are: " + players);

            if (recordGame) {
                payWhenFinished(swccgGameMediator);
                final GameRecorder.GameRecordingInProgress gameRecordingInProgress = _gameRecorder.recordGame(swccgGameMediator, swccgFormat.getName(), tournamentName, deckNames);
                swccgGameMediator.addGameResultListener(
                        new GameResultListener() {
                            @Override
                            public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
                                final Map.Entry<String, String> loserEntry = loserPlayerIdsWithReasons.entrySet().iterator().next();

                                gameRecordingInProgress.finishRecording(winnerPlayerId, winReason, loserEntry.getKey(), loserEntry.getValue());
                            }

                            @Override
                            public void gameCancelled() {
                                gameRecordingInProgress.finishRecording(participants[0].getPlayerId(), "Game cancelled due to error", participants[1].getPlayerId(), "Game cancelled due to error");
                            }
                        }
                );
            }

            swccgGameMediator.setCaptures(_captures);
            keepDecisions(swccgGameMediator);
            _runningGames.put(gameId, swccgGameMediator);
            return swccgGameMediator;
        } finally {
            _lock.writeLock().unlock();
        }
    }

    /**
     * Creates a game for more than two players (docs/multiplayer.md). It counts for nothing: no statistics, no
     * achievements, no bonus abilities. Once it is won, the history of its players shows it with their replays
     * ({@link GameRecorder#recordSeats}).
     * @param participants one per seat, in the plan's order
     * @param maxPlayerTimeSeconds each player's time bank
     */
    public SwccgGameMediator createGameForSeats(SeatPlan seatPlan, SwccgFormat swccgFormat, String tournamentName, SwccgGameParticipant[] participants,
                                                boolean isPrivate, int decisionTimeoutSeconds, int maxPlayerTimeSeconds) {
        _lock.writeLock().lock();
        try {
            final String gameId = new SwccgUuid().generateNewTableId();
            SwccgGameMediator swccgGameMediator = new SwccgGameMediator(gameId, swccgFormat, seatPlan, participants, _swccgCardBlueprintLibrary,
                    maxPlayerTimeSeconds, !isPrivate, decisionTimeoutSeconds, isPrivate);
            swccgGameMediator.setTournamentName(tournamentName);
            tellLooks(swccgGameMediator);

            putSeatsGameOnServer(swccgGameMediator, seatPlan, isPrivate);
            swccgGameMediator.sendMessageToPlayers("You're starting a game of " + swccgFormat.getName() + ": " + seatPlan.getMode().getLabel());
            swccgGameMediator.sendMessageToPlayers("Players in the game, in turn order: " + String.join(", ", seatPlan.getPlayers()));
            swccgGameMediator.sendMessageToPlayers("Games for more than two players do not count for ratings, leagues or statistics.");
            _gameRecorder.recordSeats(swccgGameMediator, seatPlan, tournamentName, new Date());
            return swccgGameMediator;
        } finally {
            _lock.writeLock().unlock();
        }
    }

    /** The chat room, the time of the end and the place in the server's list. Call with the lock held. */
    private void putSeatsGameOnServer(SwccgGameMediator mediator, SeatPlan seatPlan, boolean isPrivate) {
        final String gameId = mediator.getGameId();
        Set<String> allowedUsers = new HashSet<String>(seatPlan.getPlayers());
        if (isPrivate)
            _chatServer.createPrivateChatRoom(getChatRoomName(gameId), false, allowedUsers, 30);
        else
            _chatServer.createChatRoom(getChatRoomName(gameId), false, 90, allowedUsers, true, mediator.getFormat().isPlaytesting());

        mediator.addGameResultListener(
                new GameResultListener() {
                    @Override
                    public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
                        _finishedGamesTime.put(gameId, new Date());
                    }

                    @Override
                    public void gameFinishedForSeats(SeatPlan plan, List<String> winners, String winReason, Map<String, String> losersWithReasons) {
                        _finishedGamesTime.put(gameId, new Date());
                    }

                    @Override
                    public void gameCancelled() {
                        _finishedGamesTime.put(gameId, new Date());
                    }
                });
        mediator.setCaptures(_captures);
        keepDecisions(mediator);
        _runningGames.put(gameId, mediator);
    }

    /** Puts a saved game for more than two players back on the server under its old id, as {@link #createGameForSeats} made it. */
    public SwccgGameMediator resumeGameForSeats(String gameId, SeatPlan seatPlan, String tournamentName, SwccgGameParticipant[] participants, SaveRoot root,
                                                boolean isPrivate, int decisionTimeoutSeconds, int maxPlayerTimeSeconds, Date started) {
        _lock.writeLock().lock();
        try {
            if (_runningGames.containsKey(gameId))
                throw new IllegalStateException("Game " + gameId + " is already running");
            SwccgGameMediator mediator = new SwccgGameMediator(gameId, null, participants, root, maxPlayerTimeSeconds,
                    !isPrivate, true, true, true, decisionTimeoutSeconds, isPrivate);
            mediator.setTournamentName(tournamentName);
            tellLooks(mediator);
            putSeatsGameOnServer(mediator, seatPlan, isPrivate);
            _gameRecorder.recordSeats(mediator, seatPlan, tournamentName, started);
            return mediator;
        } finally {
            _lock.writeLock().unlock();
        }
    }

    /** Writes multiplayer replays that are still growing, so a restart keeps them from the start of the game. */
    public void flushSeatReplays() {
        _gameRecorder.flushOpenSeatReplays();
    }

    /** A saved game for more than two players that can't go on is kept in the history, as one that was called off. */
    public void keepStoppedSeats(com.gempukku.swccgo.game.save.GameSaveHeader header, String format, String rules) {
        try {
            _gameRecorder.keepStoppedSeats(header, format, rules);
        } catch (RuntimeException exp) {
            log.error("Game " + header.gameId + ", which can't go on, is missing in the history", exp);
        }
    }

    /** Drops unfinished replays of games that will not be resumed. Call once at startup, before any game is recorded. */
    public void discardUnfinishedReplaysExcept(java.util.Collection<String> gameIds) {
        _gameRecorder.discardUnfinishedExcept(gameIds);
    }

    /**
     * Puts a game loaded from a save back on the server, under its old id. Nothing is recorded; see
     * {@link #recordGame} for games that count on someone's record.
     */
    public SwccgGameMediator resumeGame(String gameId, SwccgFormat swccgFormat, final SwccgGameParticipant[] participants, SaveRoot root,
                                        boolean allowSpectators, boolean allowCancelling, boolean allowSpectatorsToChat,
                                        int decisionTimeoutSeconds, int maxPlayerTimeSeconds) {
        return resumeGame(gameId, swccgFormat, participants, root, allowSpectators, allowCancelling, allowSpectatorsToChat, decisionTimeoutSeconds, maxPlayerTimeSeconds, false);
    }

    /** @param isPrivate only its two players see it and its chat */
    public SwccgGameMediator resumeGame(String gameId, SwccgFormat swccgFormat, final SwccgGameParticipant[] participants, SaveRoot root,
                                        boolean allowSpectators, boolean allowCancelling, boolean allowSpectatorsToChat,
                                        int decisionTimeoutSeconds, int maxPlayerTimeSeconds, boolean isPrivate) {
        _lock.writeLock().lock();
        try {
            if (_runningGames.containsKey(gameId))
                throw new IllegalStateException("Game " + gameId + " is already running");
            Set<String> allowedUsers = new HashSet<String>();
            for (SwccgGameParticipant participant : participants) {
                allowedUsers.add(participant.getPlayerId());
            }
            if (isPrivate)
                _chatServer.createPrivateChatRoom(getChatRoomName(gameId), false, allowedUsers, 30);
            else
                _chatServer.createChatRoom(getChatRoomName(gameId), false, 90, allowedUsers, allowSpectatorsToChat, swccgFormat.isPlaytesting());

            SwccgGameMediator swccgGameMediator = new SwccgGameMediator(gameId, null, participants, root, maxPlayerTimeSeconds,
                    allowSpectators, true, allowCancelling, false, decisionTimeoutSeconds, isPrivate);
            tellLooks(swccgGameMediator);
            swccgGameMediator.setPriorAwards(_gameRecorder.priorAwards());
            swccgGameMediator.addGameResultListener(
                    new GameResultListener() {
                        @Override
                        public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
                            _finishedGamesTime.put(gameId, new Date());
                        }

                        @Override
                        public void gameCancelled() {
                            _finishedGamesTime.put(gameId, new Date());
                        }
                    });
            swccgGameMediator.sendMessageToPlayers("Welcome back. The game carries on from where it was saved.");
            swccgGameMediator.setCaptures(_captures);
            keepDecisions(swccgGameMediator);
            _runningGames.put(gameId, swccgGameMediator);
            return swccgGameMediator;
        } finally {
            _lock.writeLock().unlock();
        }
    }

    /** The seats of games for more than two players that are over but still in memory. */
    public int countSeatsOfFinishedBigGames() {
        int seats = 0;
        for (SwccgGameMediator game : _runningGames.values())
            if (game.getSeatCount() > 2 && game.isFinished())
                seats += game.getSeatCount();
        return seats;
    }

    /** Takes a game off the server at once (a Play now game that was saved and unloaded). */
    public void removeGame(String gameId) {
        _lock.writeLock().lock();
        try {
            SwccgGameMediator mediator = _runningGames.remove(gameId);
            if (mediator != null)
                mediator.destroy();
            AiRegistry.unregisterGame(gameId);
            _gameDeathWarningsSent.remove(gameId);
            _finishedGamesTime.remove(gameId);
            _chatServer.destroyChatRoom(getChatRoomName(gameId));
        } finally {
            _lock.writeLock().unlock();
        }
    }

    private volatile com.gempukku.swccgo.credits.CreditRewards _credits;

    /** Null pays nobody for a finished game. */
    public void setCreditRewards(com.gempukku.swccgo.credits.CreditRewards credits) {
        _credits = credits;
    }

    private volatile com.gempukku.swccgo.looks.Looks _looks;

    /** Null shows nobody's titles and card backs. */
    public void setLooks(com.gempukku.swccgo.looks.Looks looks) {
        _looks = looks;
    }

    /** Everybody at the table, who watches and the replays are told what the players wear as the game starts (#2003). */
    private void tellLooks(SwccgGameMediator mediator) {
        com.gempukku.swccgo.looks.Looks looks = _looks;
        if (looks == null)
            return;
        Map<String, com.gempukku.swccgo.game.state.SeatLook> worn = new HashMap<>();
        for (SwccgGameParticipant seat : mediator.getPlayersPlaying()) {
            com.gempukku.swccgo.game.state.SeatLook look = looks.atTable(seat.getPlayerId(), seat.getDeck() == null ? null : seat.getDeck().getSide(_swccgCardBlueprintLibrary));
            if (look != null)
                worn.put(seat.getPlayerId(), look);
        }
        mediator.getGameState().setLooks(worn);
    }

    /** Pays for the game once it is over (#2001). Cancelled games pay nothing. */
    private void payWhenFinished(SwccgGameMediator mediator) {
        mediator.addGameResultListener(new GameResultListener() {
            @Override
            public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
                com.gempukku.swccgo.credits.CreditRewards credits = _credits;
                if (credits != null)
                    credits.gameFinished(mediator);
            }

            @Override
            public void gameCancelled() {
            }
        });
    }

    /** A guest's game: {@link GameRecorder#recordForReports}. */
    public void recordForReports(SwccgGameMediator mediator) {
        _gameRecorder.recordForReports(mediator);
    }

    /**
     * Records a game from now on (replay and game history), under account names: {@code accountNames} maps a seat
     * to the account it counts for (a guest who signed up mid-game). Seats not in the map count under their own id.
     */
    public void recordGame(SwccgGameMediator mediator, String tournamentName, Map<String, String> accountNames) {
        payWhenFinished(mediator);
        // A visitor has no account to keep a history or a replay for (ticket 1988)
        for (SwccgGameParticipant participant : mediator.getPlayersPlaying())
            if (com.gempukku.swccgo.guest.GuestIdentity.isGuestId(participant.getPlayerId())) {
                final String guestId = participant.getPlayerId();
                mediator.addGameResultListener(new GameResultListener() {
                    @Override
                    public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
                        _gameRecorder.keepForGuest(mediator, guestId);
                    }

                    @Override
                    public void gameCancelled() {
                    }
                });
                return;
            }
        Map<String, String> deckNames = new HashMap<String, String>();
        for (SwccgGameParticipant participant : mediator.getPlayersPlaying())
            deckNames.put(participant.getPlayerId(), participant.getDeck().getDeckName());
        final List<SwccgGameParticipant> players = mediator.getPlayersPlaying();
        final GameRecorder.GameRecordingInProgress recording = _gameRecorder.recordGame(mediator, mediator.getFormat().getName(), tournamentName, deckNames, accountNames);
        mediator.addGameResultListener(
                new GameResultListener() {
                    @Override
                    public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
                        Map.Entry<String, String> loserEntry = loserPlayerIdsWithReasons.entrySet().iterator().next();
                        recording.finishRecording(winnerPlayerId, winReason, loserEntry.getKey(), loserEntry.getValue());
                    }

                    @Override
                    public void gameCancelled() {
                        recording.finishRecording(players.get(0).getPlayerId(), "Game cancelled due to error", players.get(1).getPlayerId(), "Game cancelled due to error");
                    }
                });
    }

    public SwccgDeck getParticipantDeck(Player player, String deckName) {
        return _deckDao.getDeckForPlayer(player, deckName);
    }

    public SwccgDeck createDeckWithValidate(String deckName, String contents) {
        return _deckDao.buildDeckFromContents(deckName, contents);
    }

    public SwccgGameMediator getGameById(String gameId) {
        _lock.readLock().lock();
        try {
            return _runningGames.get(gameId);
        } finally {
            _lock.readLock().unlock();
        }
    }
}
