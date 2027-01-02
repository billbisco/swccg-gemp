package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.*;
import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.game.DeckSize;
import com.gempukku.swccgo.game.setup.GameOption;
import com.gempukku.swccgo.game.setup.GameOptions;
import com.gempukku.swccgo.game.setup.CardPool;
import com.gempukku.swccgo.game.setup.GameSetup;
import com.gempukku.swccgo.game.save.GameSave;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameSaveDAO;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.GameSaveIncompatibleException;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.save.SavedGameManager;
import com.gempukku.swccgo.guest.GuestIdentity;
import java.time.Clock;
import java.util.function.Consumer;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.models.AdvancedAi;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.ai.models.rando.RandoCalAi;
import com.gempukku.swccgo.bot.BotStatsGameResultListener;
import com.gempukku.swccgo.chat.ChatCommandCallback;
import com.gempukku.swccgo.chat.ChatCommandErrorException;
import com.gempukku.swccgo.chat.ChatRoomMediator;
import com.gempukku.swccgo.chat.ChatServer;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.collection.LegacyCardPool;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.db.BotStatsDAO;
import com.gempukku.swccgo.db.GempSettingDAO;
import com.gempukku.swccgo.db.IpBanDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PlayerTournamentDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.draft.Draft;
import com.gempukku.swccgo.draft.DraftChannelVisitor;
import com.gempukku.swccgo.draft.DraftFinishedException;
import com.gempukku.swccgo.draft2.SoloDraftDefinitions;
import com.gempukku.swccgo.league.SealedLeagueProduct;
import com.gempukku.swccgo.packagedProduct.PackagedProductStorage;
import com.gempukku.swccgo.game.*;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.asking.KeptAsking;
import com.gempukku.swccgo.game.seats.Multiplayer;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.seats.SidePayments;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.guest.PlayNowGames;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.league.LeagueSeriesData;
import com.gempukku.swccgo.league.LeagueService;
import com.gempukku.swccgo.league.LeagueScheduleService;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.service.AdminService;
import com.gempukku.swccgo.tournament.*;
import com.gempukku.util.SwccgUuid;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class HallServer extends AbstractServer {

    private final int _playerInactivityPeriod = 1000 * 60; // 60 seconds
    private final long _scheduledTournamentLoadTime = 1000 * 60 * 60 * 24 * 7; // Week
    private final long _repeatTournaments = 1000 * 60 * 60 * 24 * 2;

    private ChatServer _chatServer;
    private LeagueService _leagueService;
    private TournamentService _tournamentService;
    private SwccgCardBlueprintLibrary _library;
    private SwccgoFormatLibrary _formatLibrary;
    private CollectionsManager _collectionsManager;
    private SwccgoServer _swccgoServer;
    private PairingMechanismRegistry _pairingMechanismRegistry;
    private PlayerDAO _playerDAO;
    private IpBanDAO _ipBanDAO;
    private GempSettingDAO _gempSettingDAO;
    private BotStatsDAO _botStatsDAO;
    private AdminService _adminService;
    private final LeagueScheduleService _leagueScheduleService;
    private TournamentPrizeSchemeRegistry _tournamentPrizeSchemeRegistry;
    private PackagedProductStorage _packStorage;
    private SoloDraftDefinitions _soloDraftDefinitions;
    private final SealedLeagueProduct _sealedLeagueProduct = new SealedLeagueProduct();
    private final TournamentCollectionRegistry _tournamentCollections = new TournamentCollectionRegistry();

    private CollectionType _allCardsCollectionType = CollectionType.ALL_CARDS;

    private String _motd;

    // Always true after process start so leftover/docker restarts do not require
    // the Admin "Enter Startup Mode" button. Shutdown still works until next restart.
    private boolean _operational = true;
    private boolean _shutdown;
    private long _restartAt;
    private boolean _inGameStatisticsEnabled;
    private boolean _bonusAbilitiesEnabled;
    private boolean _aiTablesEnabled;

    private ReadWriteLock _hallDataAccessLock = new ReentrantReadWriteLock(false);

    private Map<String, AwaitingTable> _awaitingTables = new LinkedHashMap<String, AwaitingTable>();
    private Map<String, RunningTable> _runningTables = new LinkedHashMap<>();

    private final HallChannels _hallPages = new HallChannels();
    private int _nextChannelNumber = 0;

    private Map<String, Tournament> _runningTournaments = new LinkedHashMap<String, Tournament>();

    private Map<String, TournamentQueue> _tournamentQueues = new LinkedHashMap<String, TournamentQueue>();
    /** How long the players of a waiting tournament have to come back to the hall after a restart. */
    private static final long RETURN_MS = 10 * 60 * 1000L;
    private PlayerMadeEvents _playerMadeEvents;
    private final Set<String> _playersToReturn = new HashSet<String>();
    private long _returnDeadline;
    private final ChatRoomMediator _hallChat;
    private final GameResultListener _notifyHallListeners = new NotifyHallListenersGameResultListener();

    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger(HallServer.class);

    /** Format of every Play now game. */
    public static final String PLAY_NOW_FORMAT = "premiere_anh";
    private final PlayNowGames _playNowGames = new PlayNowGames();
    private volatile int _maxPlayNowGames = 20;
    private volatile PlayNowSaves _playNowSaves;
    private volatile KeptAsking _keptAsking = new KeptAsking(null, null);

    private volatile com.gempukku.swccgo.metrics.GameMetrics _gameMetrics;

    public HallServer(SwccgoServer swccgoServer, ChatServer chatServer, LeagueService leagueService,
            TournamentService tournamentService, SwccgCardBlueprintLibrary library,
            SwccgoFormatLibrary formatLibrary, CollectionsManager collectionsManager,
            PlayerDAO playerDAO, IpBanDAO ipBanDAO, GempSettingDAO gempSettingDAO,
            BotStatsDAO botStatsDAO, AdminService adminService,
            TournamentPrizeSchemeRegistry tournamentPrizeSchemeRegistry,
            PairingMechanismRegistry pairingMechanismRegistry,
            PackagedProductStorage packStorage, SoloDraftDefinitions soloDraftDefinitions,
            LeagueScheduleService leagueScheduleService) {
        _swccgoServer = swccgoServer;
        _leagueScheduleService = leagueScheduleService;
        _chatServer = chatServer;
        _leagueService = leagueService;
        _tournamentService = tournamentService;
        _library = library;
        _formatLibrary = formatLibrary;
        _collectionsManager = collectionsManager;
        _playerDAO = playerDAO;
        _ipBanDAO = ipBanDAO;
        _gempSettingDAO = gempSettingDAO;
        _botStatsDAO = botStatsDAO;
        _inGameStatisticsEnabled = _gempSettingDAO.inGameStatisticsEnabled();
        _bonusAbilitiesEnabled = _gempSettingDAO.bonusAbilitiesEnabled();
        _aiTablesEnabled = _gempSettingDAO.aiTablesEnabled();
        // Persist Startup/Shutdown across restarts.
        // Fresh DB defaults: operational=false, shutdown=false — tables not creatable
        // until admin clicks Enter Startup Mode once; thereafter the choice survives restarts.
        _operational = _gempSettingDAO.operationalModeEnabled();
        _shutdown = _gempSettingDAO.shutdownModeEnabled();
        _adminService = adminService;
        _tournamentPrizeSchemeRegistry = tournamentPrizeSchemeRegistry;
        _pairingMechanismRegistry = pairingMechanismRegistry;
        _packStorage = packStorage;
        _soloDraftDefinitions = soloDraftDefinitions;
        _hallChat = _chatServer.createChatRoom(ChatServer.GAME_HALL_ROOM_NAME, true, 90, null, true, false);
        _hallChat.addChatCommandCallback("ban",
                new ChatCommandCallback() {
                    @Override
                    public void commandReceived(String from, String parameters, boolean admin)
                            throws ChatCommandErrorException {
                        if (admin) {
                            _adminService.banUser(parameters.trim());
                        } else {
                            throw new ChatCommandErrorException("Only administrator can ban users");
                        }
                    }
                });
        _hallChat.addChatCommandCallback("banIp",
                new ChatCommandCallback() {
                    @Override
                    public void commandReceived(String from, String parameters, boolean admin)
                            throws ChatCommandErrorException {
                        if (admin) {
                            _adminService.banIp(parameters.trim());
                        } else {
                            throw new ChatCommandErrorException("Only administrator can ban users");
                        }
                    }
                });
        _hallChat.addChatCommandCallback("banIpRange",
                new ChatCommandCallback() {
                    @Override
                    public void commandReceived(String from, String parameters, boolean admin)
                            throws ChatCommandErrorException {
                        if (admin) {
                            _adminService.banIpPrefix(parameters.trim());
                        } else {
                            throw new ChatCommandErrorException("Only administrator can ban users");
                        }
                    }
                });

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        _chatServer.setPlayersToKeepInGameHall(this::getPlayersConnectedToRunningGames);
        // Force operational after any setting load (env/test may persist flags in DB
        // with a false default). Restart must always be able to create tables.
        _operational = true;
        _shutdown = false;
    }

    /**
     * Whether the player (by name) is at a table: waiting at one, or seated in a game that has not finished.
     * swccg-login renames are refused then, so a game never ends under a name that no longer exists (#261).
     */
    public boolean isAtTable(String playerName) {
        _hallDataAccessLock.readLock().lock();
        try {
            for (AwaitingTable table : _awaitingTables.values())
                if (table.hasPlayer(playerName))
                    return true;
            for (RunningTable table : _runningTables.values()) {
                SwccgGameMediator mediator = table.getSwccgoGameMediator();
                if (mediator != null && !mediator.isDestroyed() && !mediator.isFinished() && mediator.isPlayerPlaying(playerName))
                    return true;
            }
            return false;
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    /**
     * Gets the players whose client is still connected to a running game. They stay listed in the Game Hall even if their
     * client stops polling the hall chat during a game. Being seated is not enough: a closed client must leave the list.
     */
    private Set<String> getPlayersConnectedToRunningGames() {
        Set<String> connectedPlayers = new HashSet<String>();
        _hallDataAccessLock.readLock().lock();
        try {
            for (RunningTable table : _runningTables.values()) {
                SwccgGameMediator mediator = table.getSwccgoGameMediator();
                if (mediator != null && !mediator.isDestroyed()) {
                    connectedPlayers.addAll(mediator.getConnectedPlayers());
                }
            }
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
        return connectedPlayers;
    }

    private void hallChanged() {
        for (HallCommunicationChannel hallCommunicationChannel : _hallPages.all())
            hallCommunicationChannel.hallChanged();
    }

    @Override
    protected void doAfterStartup() {
        for (Tournament tournament : _tournamentService.getLiveTournaments())
            _runningTournaments.put(tournament.getTournamentId(), tournament);
        restorePlayerMadeEvents();
    }

    /** Player-made queues and tournaments go on after a restart; without this they end with the server. */
    public void setPlayerTournamentDAO(PlayerTournamentDAO dao) {
        _playerMadeEvents = new PlayerMadeEvents(dao);
    }

    private void restorePlayerMadeEvents() {
        if (_playerMadeEvents == null)
            return;
        _hallDataAccessLock.writeLock().lock();
        try {
            PlayerMadeEvents.Restored restored = _playerMadeEvents.restore(new PlayerMadeEvents.Services(_library,
                    _formatLibrary, _playerDAO, _collectionsManager, _tournamentPrizeSchemeRegistry.getTournamentPrizes("none"),
                    _sealedLeagueProduct, _packStorage, _soloDraftDefinitions, _tournamentCollections));
            for (PlayerMadeQueue queue : restored.queues()) {
                _tournamentQueues.put(queue.getQueueId(), queue);
                _playersToReturn.addAll(queue.getSignedUpPlayers());
            }
            for (PlayerConstructedTournament tournament : restored.tournaments()) {
                _tournamentService.registerInMemoryTournament(tournament);
                _runningTournaments.put(tournament.getTournamentId(), tournament);
            }
            _returnDeadline = System.currentTimeMillis() + RETURN_MS;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** Players of a waiting tournament who have not come back to the hall since the restart leave it, as if they had left the hall. */
    private void removePlayersWhoDidNotReturn() {
        if (_playersToReturn.isEmpty() || System.currentTimeMillis() < _returnDeadline)
            return;
        for (Player player : _hallPages.players())
            _playersToReturn.remove(player.getName());
        for (TournamentQueue queue : _tournamentQueues.values())
            if (queue instanceof PlayerMadeQueue)
                _playersToReturn.forEach(((PlayerMadeQueue) queue)::removePlayer);
        _playersToReturn.clear();
        hallChanged();
    }

    public void setOperational() {
        _hallDataAccessLock.writeLock().lock();
        try {
            if (!_operational || _shutdown) {
                _operational = true;
                _shutdown = false;
                _gempSettingDAO.setOperationalModeEnabled(true);
                _gempSettingDAO.setShutdownModeEnabled(false);
                _restartAt = 0;
                cancelWaitingTables();
                cancelTournamentQueues();
                _chatServer.sendSystemMessageToAllChatRooms(
                        "Server is in operational mode and games are now able to be started");
                hallChanged();
            }
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public void setShutdown() {
        pause(0);
    }

    /** Pause new games and set the one-hour restart deadline used by a Play deploy. */
    public void pauseForDeploy() {
        pause(System.currentTimeMillis() + PlayDeploy.WAIT_MS);
    }

    private void pause(long restartAt) {
        _hallDataAccessLock.writeLock().lock();
        try {
            boolean changed = !_shutdown || (restartAt > 0 && _restartAt != restartAt);
            _shutdown = true;
            if (restartAt > 0)
                _restartAt = restartAt;
            _gempSettingDAO.setShutdownModeEnabled(true);
            if (changed) {
                cancelWaitingTables();
                cancelTournamentQueues();
                _chatServer.sendSystemMessageToAllChatRooms(PlayDeploy.notice(_restartAt));
                hallChanged();
            }
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public Map<String, Object> deployNotice() {
        Map<String, Object> notice = new LinkedHashMap<String, Object>();
        _hallDataAccessLock.readLock().lock();
        try {
            notice.put("paused", _shutdown);
            notice.put("restartAt", _restartAt);
            notice.put("message", _shutdown ? PlayDeploy.notice(_restartAt) : "");
            return notice;
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    public Map<String, Object> deployStatus() {
        Map<String, Object> status = deployNotice();
        long now = System.currentTimeMillis();
        int live = 0;
        int stuck = 0;
        List<String> warnings = new ArrayList<String>();
        _hallDataAccessLock.readLock().lock();
        try {
            for (RunningTable table : _runningTables.values()) {
                SwccgGameMediator mediator = table.getSwccgoGameMediator();
                if (PlayDeploy.tableLive(mediator, now))
                    live++;
                else if (PlayDeploy.tableStuck(mediator, now))
                    stuck++;
                if (table.getLeague() != null && mediator != null && !mediator.isFinished())
                    warnings.add("a league game is running");
            }
            for (Tournament tournament : _runningTournaments.values()) {
                if (tournament.getTournamentStage() != Tournament.Stage.FINISHED)
                    warnings.add("tournament " + tournament.getTournamentName() + " is "
                            + tournament.getTournamentStage().getHumanReadable());
            }
            for (TournamentQueue queue : _tournamentQueues.values()) {
                if (queue.getPlayerCount() > 0)
                    warnings.add("a tournament queue has signed-up players");
            }
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
        status.put("liveTables", live);
        status.put("stuckTables", stuck);
        status.put("warnings", warnings);
        status.put("waitUntil", _restartAt);
        return status;
    }

    public String getMOTD() {
        _hallDataAccessLock.readLock().lock();
        try {
            return _motd;
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    public void setMOTD(String motd) {
        _hallDataAccessLock.writeLock().lock();
        try {
            _motd = motd;
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** Has every open hall page ask again now, for something that is not in the hall itself. */
    public void refreshEverybody() {
        _hallDataAccessLock.writeLock().lock();
        try {
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public int getTablesCount() {
        _hallDataAccessLock.readLock().lock();
        try {
            return _runningTables.values().size();
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    private void cancelWaitingTables() {
        _awaitingTables.clear();
    }

    /** Player-made tournaments stay: they go on when games may be started again, after a restart too. */
    private void cancelTournamentQueues() {
        for (TournamentQueue tournamentQueue : _tournamentQueues.values())
            if (!tournamentQueue.isPlayerMade())
                tournamentQueue.leaveAllPlayers(_collectionsManager);
    }

    /**
     * @return If table created, otherwise <code>false</code> (if the user already
     *         is sitting at a table or playing).
     */
    public AwaitingTable createNewTable(String type, Player player, String deckName, boolean sampleDeck, String tableDesc,
            boolean isPrivate, Player librarian, boolean playVsAi, String aiSkill, String aiDeckName, boolean aiDeckSample)
            throws HallException {
        return createNewTable(type, player, deckName, sampleDeck, tableDesc, isPrivate, librarian, playVsAi, aiSkill,
                aiDeckName, aiDeckSample, null, false);
    }

    public AwaitingTable createNewTable(String type, Player player, String deckName, boolean sampleDeck, String tableDesc,
            boolean isPrivate, Player librarian, boolean playVsAi, String aiSkill, String aiDeckName, boolean aiDeckSample,
            String timerCode, boolean isInviteOnly)
            throws HallException {
        return createNewTable(type, player, deckName, sampleDeck, tableDesc, isPrivate, librarian, playVsAi,
                aiSkill, aiDeckName, aiDeckSample, timerCode, isInviteOnly, null);
    }

    public AwaitingTable createNewTable(String type, Player player, String deckName, boolean sampleDeck, String tableDesc,
            boolean isPrivate, Player librarian, boolean playVsAi, String aiSkill, String aiDeckName, boolean aiDeckSample,
            String timerCode, boolean isInviteOnly, String startingCredits)
            throws HallException {
        Map<String, String> options = new LinkedHashMap<String, String>();
        // older callers always send a timer; "default" (or nothing) is the default timer, not a chosen option
        if (timerCode != null && !timerCode.isEmpty() && HallGameTimer.fromCode(timerCode) != HallGameTimer.DEFAULT)
            options.put(GameOptions.TIMER, timerCode);
        if (startingCredits != null && !startingCredits.isEmpty())
            options.put(GameOptions.STARTING_CREDITS, startingCredits);
        return createNewTable(type, player, deckName, sampleDeck, tableDesc, isPrivate, librarian, playVsAi, aiSkill,
                aiDeckName, aiDeckSample, isInviteOnly, options);
    }

    /**
     * Creates a waiting table (#116): a format plus the game options chosen at setup ({@link GameOptions} ids to
     * values; empty values mean the format's default). League tables use the league serie's setup and take no options.
     */
    public AwaitingTable createNewTable(String type, Player player, String deckName, boolean sampleDeck, String tableDesc,
            boolean isPrivate, Player librarian, boolean playVsAi, String aiSkill, String aiDeckName, boolean aiDeckSample,
            boolean isInviteOnly, Map<String, String> options)
            throws HallException {
        // an invite-only table was once told who is invited in its description
        return createNewTable(type, player, deckName, sampleDeck, isInviteOnly ? "" : tableDesc,
                TableAccess.of(isInviteOnly, tableDesc, isPrivate), librarian, playVsAi, aiSkill, aiDeckName, aiDeckSample, options);
    }

    /** @param access who may join and who may watch */
    public AwaitingTable createNewTable(String type, Player player, String deckName, boolean sampleDeck, String tableDesc,
            TableAccess access, Player librarian, boolean playVsAi, String aiSkill, String aiDeckName, boolean aiDeckSample,
            Map<String, String> options)
            throws HallException {
        return createNewTable(type, player, deckName, sampleDeck, tableDesc, access, librarian, playVsAi, aiSkill, aiDeckName, aiDeckSample, options, null, null);
    }

    /**
     * A table for two with a public deck for each side ("Play this deck" of Find a deck). The decks are handed over as they are and checked like
     * any other; they are at the table and in its game only, and nobody's saved decks are read or written.
     *
     * @param other   the deck of the bot, or the one that whoever joins may play ({@link #joinTableWithOfferedDeck}) instead of their own
     * @param aiSkill the bot's; {@code null} for a table where somebody else may join
     */
    public AwaitingTable createTableWithDecks(String type, Player player, SwccgDeck deck, SwccgDeck other, String aiSkill, TableAccess access) throws HallException {
        return createNewTable(type, player, deck.getDeckName(), false, null, access, null, aiSkill != null, aiSkill, other.getDeckName(), false, null, deck, other);
    }

    /** @param givenDeck  the player's deck itself, instead of the name of a saved one; {@code null} everywhere but in createTableWithDecks()
     *  @param otherDeck  the same for the bot's, or the deck to be offered to whoever joins */
    private AwaitingTable createNewTable(String type, Player player, String deckName, boolean sampleDeck, String tableDesc,
            TableAccess access, Player librarian, boolean playVsAi, String aiSkill, String aiDeckName, boolean aiDeckSample,
            Map<String, String> options, SwccgDeck givenDeck, SwccgDeck otherDeck)
            throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");

        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");

        _hallDataAccessLock.writeLock().lock();
        try {
            League league = null;
            LeagueSeriesData leagueSerie = null;
            GameSetup leagueSetup = null;
            CollectionType collectionType = _allCardsCollectionType;
            // A hall format, or a hall format at a deck size chosen at setup (<format>@<size>, #90)
            SwccgFormat format = _formatLibrary.getHallFormat(type);

            if (format == null) {
                // Maybe it's a league format?
                league = _leagueService.getLeagueByType(type);
                if (league != null) {
                    if (!_leagueService.isPlayerInLeague(league, player))
                        throw new HallException("You're not in that league");

                    leagueSerie = _leagueService.getCurrentLeagueSeries(league);
                    if (leagueSerie == null)
                        throw new HallException("There is no ongoing series for that league");

                    if (!_leagueService.canPlayRankedGame(league, leagueSerie, player.getName()))
                        throw new HallException("You have already played max games in league");
                    format = _formatLibrary.getFormat(leagueSerie.getFormat());
                    collectionType = leagueSerie.getCollectionType();
                    leagueSetup = leagueSerieSetup(league, leagueSerie);
                    if (leagueSetup != null)
                        format = _formatLibrary.effectiveFormat(leagueSetup);
                }
            }
            // It's not a normal format and also not a league one
            if (format == null)
                throw new HallException("This format is not supported: " + type);

            // #116: the game setup. League games use the league's; other tables, the options chosen at setup.
            GameSetup setup;
            if (league != null) {
                if (options != null && options.values().stream().anyMatch(v -> v != null && !v.trim().isEmpty()))
                    throw new HallException("League games use the league's game options");
                setup = leagueSetup != null ? leagueSetup : _formatLibrary.storedSetup(format.getCode(), null);
            } else {
                Map<String, String> raw = new LinkedHashMap<String, String>();
                if (options != null)
                    raw.putAll(options);
                // a <format>@<size> code (older clients) is the format with that deck size
                if (format.isDeckSizeChosen() && (raw.get(GameOptions.DECK_SIZE) == null || raw.get(GameOptions.DECK_SIZE).isEmpty()))
                    raw.put(GameOptions.DECK_SIZE, String.valueOf(format.getRequiredDeckSize()));
                SwccgFormat baseFormat = _formatLibrary.getFormat(format.getBaseCode());
                try {
                    setup = GameSetup.of(baseFormat, raw, playVsAi ? GameOption.Scope.BOT : GameOption.Scope.CASUAL);
                } catch (IllegalArgumentException exp) {
                    throw new HallException(exp.getMessage());
                }
                format = _formatLibrary.effectiveFormat(setup);
                if (format == null)
                    throw new HallException("This format is not supported: " + type);
            }

            verifyNotExceedingMaxTables(player, true);

            SwccgDeck swccgDeck = validateUserAndDeck(format, player, deckName, collectionType, sampleDeck, librarian, player, givenDeck);

            // Lock-in league: replace deck with locked version if one exists
            if (league != null) {
                swccgDeck = applyDeckLockIn(league, player.getName(), swccgDeck);
            }

            Side side = swccgDeck.getSide(_library);

            if (league != null) {
                verifyNotPlayingLeagueGame(player, side, league);
            }

            final boolean isPrivate = access.watch() != TableAccess.Watch.ANYONE;
            final boolean isInviteOnly = access.inviteOnly();
            if (access.isRestricted() && league != null) {
                throw new HallException("League games cannot be private or invite-only");
            }
            if (isPrivate && format.isPlaytesting()) {
                throw new HallException("Playtesting games cannot be private");
            }
            if (isInviteOnly && format.isPlaytesting()) {
                throw new HallException("Playtesting games cannot be invite-only");
            }
            if (playVsAi && league != null) {
                throw new HallException("League games cannot be played against the bot");
            }
            if (playVsAi && isInviteOnly) {
                throw new HallException("Bot games cannot be invite-only");
            }

            final boolean moreThanTwo = setup.getSeatMode() != SeatPlan.Mode.ONE_ON_ONE;
            if (moreThanTwo && !Multiplayer.enabled())
                throw new HallException(Multiplayer.OFF_MESSAGE);

            boolean isPrivateGame = isPrivate;
            HallGameTimer gameTimer = (league == null) ? HallGameTimer.fromCode(setup.getChosen(GameOptions.TIMER)) : null;

            List<String> invitees = isInviteOnly ? findPlayers(player, access.invited(), "invite") : null;
            List<String> watchers = access.watch() == TableAccess.Watch.NAMED ? findPlayers(player, access.watchers(), "let watch") : List.of();
            if (tableDesc != null && tableDesc.length() > MAX_TABLE_DESC)
                tableDesc = tableDesc.substring(0, MAX_TABLE_DESC);

            SwccgDeck aiDeck = null;

            // AI Logic
            if (playVsAi) {
                if (aiDeckName == null || aiDeckName.isEmpty()) {
                    throw new HallException("AI deck must be selected");
                }

                aiSkill = normalizeAiSkill(aiSkill);

                Player aiDeckOwner = aiDeckSample ? librarian : player;
                // Playtesting access is the human creating the table. Sample AI decks
                // belong to Librarian, who is not a playtester. Default hall bots
                // always count as playtesters via Player.hasType.
                aiDeck = validateUserAndDeck(
                        format,
                        aiDeckOwner,
                        aiDeckName,
                        collectionType,
                        aiDeckSample,
                        librarian,
                        player,
                        otherDeck);

                Side aiSide = aiDeck.getSide(_library);

                // #177: a same-side bot game when the table allows same-side decks (#176)
                boolean sameSideAllowed = setup != null && "true".equals(setup.get(GameOptions.SAME_SIDE,
                        _formatLibrary.getFormat(format.getBaseCode()) != null ? _formatLibrary.getFormat(format.getBaseCode()) : format));
                // at a table with seats the bot may be a teammate; its seat checks the side
                if (!moreThanTwo && aiSide == swccgDeck.getSide(_library) && !sameSideAllowed) {
                    throw new HallException("AI deck must be the opposite side of the Force");
                }
            }

            /*
             * Generate a new table ID based on a UUID.
             * Generating the table ID from a UUID means that the previous method of
             * auto-incrememting the tableId
             * is removed from the internal memory of the gemp server.
             */
            String tableId = new SwccgUuid().generateNewTableId();
            AwaitingTable table = new AwaitingTable(format, collectionType, league, leagueSerie, tableDesc,
                    isPrivateGame, isInviteOnly, gameTimer);
            table.setOpenedBy(player.getName());
            if (invitees != null)
                table.invite(invitees);
            table.setWatchers(watchers);
            try {
                table.setStartingCredits(setup.getChosen(GameOptions.STARTING_CREDITS));
            } catch (IllegalArgumentException e) {
                throw new HallException(e.getMessage());
            }
            table.setGameSetup(setup);
            if (moreThanTwo) {
                TableSeats seats = new TableSeats(setup.getSeatMode(), isSameSideAllowed(table),
                        "true".equals(setup.getChosen(GameOptions.TEAM_NO_DUPLICATES)), _library);
                table.setSeats(tableId, seats);
                seats.seatPerson(openSeatFor(seats, side), player.getName(), swccgDeck);
                if (playVsAi)
                    seats.seatBot(openSeatFor(seats, aiDeck.getSide(_library)), aiSkill, aiDeck);
                _awaitingTables.put(tableId, table);
                hallChanged();
                return table;
            }
            if (otherDeck != null && !playVsAi) {
                SwccgDeck offered = validateUserAndDeck(format, player, null, collectionType, false, null, player, otherDeck);
                if (offered.getSide(_library) == side)
                    throw new HallException("The deck for the other player must be of the other side of the Force");
                table.offerDeck(offered);
            }
            _awaitingTables.put(tableId, table);

            if (playVsAi) {
                String aiPlayerId = getAiPlayerIdForSkill(aiSkill);
                table.setAiPlayer(aiPlayerId, aiDeck, aiSkill);
            }

            joinTableInternal(tableId, player.getName(), table, swccgDeck);
            hallChanged();

            return table;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** Play now is full: {@code maxConcurrentGames} games are in memory. */
    public static class PlayNowBusyException extends HallException {
        public PlayNowBusyException() {
            super("All Play now tables are in use right now. Please try again in a few minutes.");
        }
    }

    public PlayNowGames getPlayNowGames() {
        return _playNowGames;
    }

    /** Where the players' settings for passing in advance are kept (docs/passing.md). */
    public void setKeptAsking(KeptAsking keptAsking) {
        _keptAsking = keptAsking;
    }

    /** How many Play now games may be in memory at once ({@code guest.maxConcurrentGames}). */
    public void setMaxPlayNowGames(int max) {
        _maxPlayNowGames = max;
    }

    /**
     * Starts a Play now game: the bundled P-ANH precon for the chosen side against a bot with the other precon.
     * <ul>
     * <li>A logged-in player ({@code account} set) plays under their username, and the game counts on their record
     * like any bot game.</li>
     * <li>A guest ({@code account} null) sits as "Light Side" or "Dark Side". Nothing is recorded: no bot stats,
     * achievements or history, and a replay is kept only for a report about the game.</li>
     * </ul>
     * Either way the game is listed in the hall, logged-in players can watch it and chat in it, and it has no timers.
     * @param owner the guest id, or the username
     * @param ip the client IP (kept in memory for the per-IP guest limit)
     * @return the game id
     * @throws PlayNowBusyException if the Play now cap is reached
     */
    public String startPlayNowGame(String owner, Player account, PlayNowSide side, PlayNowBot bot, String ip)
            throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");

        _hallDataAccessLock.writeLock().lock();
        try {
            if (account != null)
                verifyNotExceedingMaxTables(account, true);
            ensurePlayNowRoom();

            String seatId = account != null ? account.getName() : side.getSeatName();
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(seatId, GuestDecks.deck(side)),
                    new SwccgGameParticipant(bot.getPlayerId(), GuestDecks.deck(side.opposite()))};
            SwccgFormat format = _formatLibrary.getFormat(PLAY_NOW_FORMAT);
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = account != null ? "Play now" : "Play now (guest)";
            final com.gempukku.swccgo.metrics.GameMetrics metrics = _gameMetrics;
            final PlayNowSaves saves = _playNowSaves;
            String gameId = createGame(null, null, tableId, participants, null, format, getPlayNowTournamentName(),
                    tableDesc, true, account != null, true, true, false, 300, 60, false, bot.getPlayerId(),
                    bot.getSkill(), null, account != null, mediator -> {
                        if (account == null)
                            _swccgoServer.recordForReports(mediator);
                        if (metrics != null && account == null)
                            metrics.guestSits(mediator.getGameId(), owner);
                        if (saves != null) {
                            long seed = saves.newSeed();
                            mediator.setRandomSeed(seed);
                            mediator.setSaveHooks(saves.hooksFor(mediator, owner,
                                    PlayNowSaves.header(mediator.getGameId(), seatId, side, bot, seed, mediator.getGameState().getStartingCredits())));
                            mediator.addGameResultListener(saves.deleteSaveWhenOver(mediator.getGameId()));
                        }
                    });
            _playNowGames.add(new PlayNowGames.Entry(gameId, owner, seatId, side, bot, ip, false));
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** The page that shows the Light Side story campaign and its games. */
    static final String STORY_CAMPAIGN_PAGE = "story-campaign.html";
    private static final String STORY_CAMPAIGN = "Light Side Campaign";

    /** What a story campaign hears about its games. */
    public interface StoryGameResults {
        void finished(String player, String campaignId, String gameId, boolean won, com.gempukku.swccgo.logic.story.StoryState state);

        void cancelled(String player, String campaignId, String gameId);
    }

    private volatile StoryGameResults _storyGameResults;

    public void setStoryGameResults(StoryGameResults results) {
        _storyGameResults = results;
    }

    /** Saved games of a story campaign are not listed among the player's Play now games, and are kept until played. */
    static String storyOwner(String player) {
        return GameSaveDAO.KEPT_OWNER + player;
    }

    /**
     * Opens a game of a story campaign: SWCCG against a bot, set up by the campaign, without timers. It is saved like a
     * Play now game, has a replay, and gives no bot statistics.
     */
    public String createStoryGame(com.gempukku.swccgo.story.StoryCampaigns.GameToOpen story) throws HallException {
        if (_shutdown)
            throw new HallException("The server is about to restart. Your campaign is saved; go on in a few minutes.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        _hallDataAccessLock.writeLock().lock();
        try {
            ensurePlayNowRoom();
            final PlayNowBot bot = PlayNowBot.OZZEL;
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(story.player(), story.light()),
                    new SwccgGameParticipant(bot.getPlayerId(), story.dark())};
            SwccgFormat format = _formatLibrary.getFormat(story.formatCode());
            final PlayNowSaves saves = _playNowSaves;
            String gameId = createGame(null, null, new SwccgUuid().generateNewTableId(), participants, null, format, STORY_CAMPAIGN,
                    story.title(), true, true, true, true, false, 300, 60, false, bot.getPlayerId(), bot.getSkill(), null, false,
                    mediator -> {
                        mediator.getGameState().setStory(story.scenario());
                        followStoryGame(mediator, story.player(), story.campaignId());
                        if (saves != null) {
                            long seed = saves.newSeed();
                            mediator.setRandomSeed(seed);
                            mediator.setSaveHooks(saves.hooksFor(mediator, storyOwner(story.player()),
                                    PlayNowSaves.storyHeader(mediator.getGameId(), story, bot, seed)));
                            mediator.addGameResultListener(saves.deleteSaveWhenOver(mediator.getGameId()));
                        }
                    });
            _playNowGames.add(new PlayNowGames.Entry(gameId, storyOwner(story.player()), story.player(), PlayNowSide.LIGHT, bot, null, false));
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    private static final boolean STORY_READY = com.gempukku.swccgo.story.StoryBook.lightPrologue().ready;

    /** Until a story campaign is ready, nobody but its player sees in the hall that a game of it is played. */
    private static boolean isUnfinishedCampaignOfAnother(SwccgGameMediator mediator, String player) {
        return !STORY_READY && STORY_CAMPAIGN_PAGE.equals(mediator.getCampaignPage()) && !mediator.isPlayerPlaying(player);
    }

    private void followStoryGame(final SwccgGameMediator mediator, final String player, final String campaignId) {
        mediator.setCampaignPage(STORY_CAMPAIGN_PAGE);
        _swccgoServer.recordGame(mediator, STORY_CAMPAIGN, Collections.<String, String>emptyMap());
        mediator.addGameResultListener(new GameResultListener() {
            @Override
            public void gameFinished(String winner, String reason, Map<String, String> losers, String winnerSide, String loserSide) {
                StoryGameResults results = _storyGameResults;
                if (results != null)
                    results.finished(player, campaignId, mediator.getGameId(), player.equals(winner), mediator.getGameState().getStory());
            }

            @Override
            public void gameCancelled() {
                StoryGameResults results = _storyGameResults;
                if (results != null)
                    results.cancelled(player, campaignId, mediator.getGameId());
            }
        });
    }

    /** Puts a story campaign's game back on the server if it is not there. @return false if it is over or can't go on */
    public boolean resumeStoryGame(String player, String gameId) throws HallException {
        SwccgGameMediator live = _swccgoServer.getGameById(gameId);
        if (live != null && !live.isDestroyed())
            return !live.isFinished();
        try {
            return resumePlayNowGame(storyOwner(player), gameId, null) != null;
        } catch (PlayNowIncompatibleException exp) {
            return false;
        }
    }

    /** The campaign of this game was deleted: nobody can go on with its save. */
    public void forgetStoryGame(String gameId) {
        PlayNowSaves saves = _playNowSaves;
        if (saves != null)
            saves.getManager().finished(gameId);
    }

    /**
     * Opens a sabacc table (ticket 89): a GEMP game in which the AI dealer deals hands of sabacc on the game
     * engine, others may watch and chat unless the table is private, and each hand is bet in credits or for-fun points.
     *
     * @param player    the punter
     * @param dealerId  which dealer deals: "rkik", "iasa", "doallyn", "vedain", "hollis", "felth", "lando-light", "lando-dark"
     * @param deckName  the punter's own deck, or null to borrow a dealer's deck (see libraryDeck)
     * @param libraryDeck the dealer deck the punter borrows when deckName is null; null for the dealer's opposite number
     * @param forFun    true to play for 100 for-fun points instead of credits
     * @param fairDecks true for no wild or clone cards
     * @param isPrivate true for no spectators ("Private Mode")
     * @return the game id
     */
    public String createSabaccTable(Player player, String dealerId, String deckName, String libraryDeck, boolean forFun,
                                    boolean fairDecks, boolean isPrivate) throws HallException {
        return createSabaccTable(player, dealerId, null, null, deckName, libraryDeck, null, forFun, fairDecks, isPrivate, false);
    }

    /**
     * As above, with the player's deck choice (ticket 89): "sabacc" (the house's sabacc deck, the default),
     * with sabaccDeck (a dealer's id; the table's dealer's own deck if none), "own" (deckName) or "library"
     * (libraryDeck, a GEMP library deck of the {@code librarian}). Any of them may play for credits or for fun.
     * {@code bestValuesAid} turns on the "Best values" aid (off by default: players learn to set their own values).
     */
    public String createSabaccTable(Player player, String dealerId, String deckChoice, String sabaccDeck, String deckName,
                                    String libraryDeck, Player librarian, boolean forFun, boolean fairDecks, boolean isPrivate,
                                    boolean bestValuesAid) throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        com.gempukku.swccgo.sabacc.SabaccDealers dealers = com.gempukku.swccgo.sabacc.SabaccDealers.get();
        com.gempukku.swccgo.sabacc.SabaccDealers.Dealer dealer = dealers.byId(dealerId);
        if (dealer == null)
            throw new HallException("Choose a dealer for the sabacc table");

        SwccgDeck puntersDeck;
        // One deck of three (Bill, 24 Dec 2026): the house's Sabacc Deck (recommended), one of the player's own decks,
        // or a library deck; any of them for credits or for fun.
        com.gempukku.swccgo.sabacc.SabaccDeckChoice.Chosen chosen;
        try {
            chosen = com.gempukku.swccgo.sabacc.SabaccDeckChoice.read(deckChoice, sabaccDeck, deckName, libraryDeck, dealer.getId(), dealers);
        } catch (IllegalArgumentException e) {
            throw new HallException(e.getMessage());
        }
        if (chosen.choice() == com.gempukku.swccgo.sabacc.SabaccDeckChoice.OWN) {
            puntersDeck = _swccgoServer.getParticipantDeck(player, chosen.deckName());
            if (puntersDeck == null)
                throw new HallException("You have no deck named '" + chosen.deckName() + "'");
        } else if (chosen.choice() == com.gempukku.swccgo.sabacc.SabaccDeckChoice.LIBRARY) {
            puntersDeck = librarian != null ? _swccgoServer.getParticipantDeck(librarian, chosen.libraryDeck()) : null;
            if (puntersDeck == null)
                throw new HallException("There is no library deck named '" + chosen.libraryDeck() + "'");
        } else {
            com.gempukku.swccgo.sabacc.SabaccDealers.Dealer borrowed = chosen.sabaccDeck() != null ? dealers.byId(chosen.sabaccDeck()) : null;
            if (borrowed == null)
                borrowed = dealer;
            puntersDeck = borrowed.deck(borrowed.getName() + "'s sabacc deck");
        }
        if (puntersDeck.getCards().size() < 20)
            throw new HallException("A sabacc deck needs at least 20 cards in it");
        com.gempukku.swccgo.sabacc.SabaccBank bank = new com.gempukku.swccgo.sabacc.SabaccBank(_collectionsManager, player, forFun);
        if (bank.balance(player.getName()) < 1)
            throw new HallException("You have no credits to bet. Play for fun instead.");

        final String dealerSeat = dealer.getSeatId();
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(player, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), puntersDeck),
                    new SwccgGameParticipant(dealerSeat, dealer.deck(dealer.getName() + "'s sabacc deck"))};
            SwccgFormat format = _formatLibrary.getFormat("sabacc");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = dealer.getVariant().getName() + " Sabacc with " + dealer.getName()
                    + (forFun ? " (for fun)" : " (credits)") + (fairDecks ? ", no wild or clone cards" : "");
            final com.gempukku.swccgo.sabacc.SabaccTableHost host = new com.gempukku.swccgo.sabacc.SabaccTableHost(bank, dealer);
            final GameSaveHeader.MiniGame record = MiniGameTables.record(GameSaveHeader.MiniGame.SABACC, null, dealer.getId(), 0, null);
            record.fairDecks = fairDecks;
            record.forFun = forFun;
            record.sleightSeed = dealer.getCheatRate() > 0 ? System.nanoTime() : null;
            record.chanceSeed = new java.util.Random().nextLong();
            record.told = new java.util.concurrent.CopyOnWriteArrayList<>();
            final com.gempukku.swccgo.logic.sabacc.SabaccTable sabaccTable = MiniGameTables.sabacc(dealer, fairDecks,
                    com.gempukku.swccgo.sabacc.SabaccHouseLedger.recording(host, record.told), host,
                    record.sleightSeed == null ? 0 : record.sleightSeed, record.chanceSeed);
            host.setTable(sabaccTable);
            String gameId = createGame(null, null, tableId, participants, null, format, "Sabacc", tableDesc,
                    !isPrivate, true, true, true, false, 600, 60, isPrivate, dealerSeat, null, null, false,
                    mediator -> {
                        mediator.setSabaccTable(sabaccTable);
                        mediator.setMiniGame(record);
                        mediator.setSabaccTableInfo(sabaccTableInfo(dealer, forFun, fairDecks, isPrivate, bestValuesAid));
                        // Game history and replay like a casual game (no bot statistics), so the punter's sabacc
                        // achievements are saved (ticket 1670)
                        _swccgoServer.recordGame(mediator, "Sabacc", Collections.<String, String>emptyMap());
                        AiRegistry.register(mediator.getGameId(), dealerSeat, new com.gempukku.swccgo.ai.sabacc.SabaccAi());
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * The campaign hook of sabacc (ticket 89 R8, for #98): opens an encounter table, where an enemy (one of
     * the house's dealers) plays the player for each side's Stake card instead of a game of SWCCG. No money changes
     * hands; draws are dealt again and the first hand someone wins decides it. The player borrows the house deck of
     * the other side (the dealer's opposite number). {@code onResult} is told once, when the table closes; a result
     * whose {@code deciding()} is null means no hand was won (the table could not be dealt).
     *
     * @param player        the campaign player
     * @param dealerId      the enemy's dealer ("rkik", "lando-dark" ...)
     * @param playersStake  the blueprint id of the player's Stake card
     * @param enemysStake   the blueprint id of the enemy's Stake card
     * @param isPrivate     true for no spectators
     * @param onResult      the campaign's callback
     * @return the game id
     */
    public String createSabaccEncounter(Player player, String dealerId, String playersStake, String enemysStake, boolean isPrivate,
                                        java.util.function.Consumer<com.gempukku.swccgo.sabacc.SabaccEncounter.Result> onResult) throws HallException {
        if (_shutdown || !_operational)
            throw new HallException("Games may not be started right now.");
        com.gempukku.swccgo.sabacc.SabaccDealers dealers = com.gempukku.swccgo.sabacc.SabaccDealers.get();
        com.gempukku.swccgo.sabacc.SabaccDealers.Dealer dealer = dealers.byId(dealerId);
        if (dealer == null)
            throw new HallException("No sabacc dealer '" + dealerId + "'");
        com.gempukku.swccgo.sabacc.SabaccDealers.Dealer borrowed = oppositeNumber(dealers, dealer);
        final String dealerSeat = dealer.getSeatId();
        final String[] gameIdHolder = new String[1];
        final com.gempukku.swccgo.logic.sabacc.SabaccTable sabaccTable = com.gempukku.swccgo.sabacc.SabaccEncounter.table(
                dealer, dealerSeat, player.getName(), playersStake, enemysStake, () -> gameIdHolder[0], onResult);
        _hallDataAccessLock.writeLock().lock();
        try {
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), borrowed.deck(borrowed.getName() + "'s sabacc deck")),
                    new SwccgGameParticipant(dealerSeat, dealer.deck(dealer.getName() + "'s sabacc deck"))};
            SwccgFormat format = _formatLibrary.getFormat("sabacc");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = dealer.getVariant().getName() + " Sabacc with " + dealer.getName() + " for the Stake";
            gameIdHolder[0] = createGame(null, null, tableId, participants, null, format, "Sabacc", tableDesc,
                    !isPrivate, true, true, true, false, 600, 60, isPrivate, dealerSeat, null, null, false,
                    mediator -> {
                        mediator.setSabaccTable(sabaccTable);
                        mediator.setMiniGame(MiniGameTables.record("sabacc-encounter", null, dealer.getId(), 0, null));
                        Map<String, Object> info = com.alibaba.fastjson.JSON.parseObject(sabaccTableInfo(dealer, true, false, isPrivate, false));
                        info.put("stakes", "stake");
                        info.put("playersStake", playersStake);
                        info.put("enemysStake", enemysStake);
                        mediator.setSabaccTableInfo(com.alibaba.fastjson.JSON.toJSONString(info));
                        _swccgoServer.recordGame(mediator, "Sabacc", Collections.<String, String>emptyMap());
                        AiRegistry.register(mediator.getGameId(), dealerSeat, new com.gempukku.swccgo.ai.sabacc.SabaccAi());
                    });
            hallChanged();
            return gameIdHolder[0];
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** The page that shows the Sabacc campaign and its tables. */
    static final String SABACC_CAMPAIGN_PAGE = "campaign.html";

    /**
     * Opens a table for a Sabacc campaign sitting (ticket 1802): a private table against the opponent, with
     * the campaign's purse as the punter's money ({@code money}), the opponent's bet limits, wild and clone cards on.
     * Used as the campaign's {@link com.gempukku.swccgo.sabacc.campaign.SabaccCampaign.TableOpener}.
     */
    public String createSabaccCampaignTable(Player player, com.gempukku.swccgo.sabacc.SabaccDealers.Dealer dealer,
                                            com.gempukku.swccgo.sabacc.SabaccDealers.Dealer playersDeck, int minBet, int maxBet,
                                            com.gempukku.swccgo.logic.sabacc.SabaccTableListener money,
                                            Map<String, Object> extraInfo) throws HallException {
        if (_shutdown || !_operational)
            throw new HallException("Games may not be started right now.");
        final String dealerSeat = dealer.getSeatId();
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(player, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), playersDeck.deck(playersDeck.getName() + "'s sabacc deck")),
                    new SwccgGameParticipant(dealerSeat, dealer.deck(dealer.getName() + "'s sabacc deck"))};
            SwccgFormat format = _formatLibrary.getFormat("sabacc");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = dealer.getVariant().getName() + " Sabacc with " + dealer.getName() + " (campaign)";
            final com.gempukku.swccgo.sabacc.SabaccTableHost host = new com.gempukku.swccgo.sabacc.SabaccTableHost(money, dealer);
            final int maximum = maxBet > 0 ? maxBet : com.gempukku.swccgo.logic.sabacc.SabaccTable.DEFAULT_MAXIMUM_BET;
            final GameSaveHeader.MiniGame record = MiniGameTables.record(GameSaveHeader.MiniGame.SABACC_CAMPAIGN, null, dealer.getId(), 0, null);
            record.minimumBet = Math.max(1, minBet);
            record.maximumBet = maximum;
            record.housePays = extraInfo != null && extraInfo.get("housePays") instanceof Number && ((Number) extraInfo.get("housePays")).doubleValue() > 0
                    ? ((Number) extraInfo.get("housePays")).doubleValue() : dealer.getHousePays(false);
            record.sleightSeed = dealer.getCheatRate() > 0 ? System.nanoTime() : null;
            record.chanceSeed = new java.util.Random().nextLong();
            record.told = new java.util.concurrent.CopyOnWriteArrayList<>();
            final com.gempukku.swccgo.logic.sabacc.SabaccTable sabaccTable = MiniGameTables.sabaccCampaign(dealer, record,
                    com.gempukku.swccgo.sabacc.SabaccHouseLedger.recording(host, record.told), host);
            // Test server only: a listed test account gets a lucky shoe for campaign playthroughs (ticket 1802)
            com.gempukku.swccgo.logic.sabacc.SabaccHandHook hook = com.gempukku.swccgo.sabacc.campaign.LuckyShoe.wrapFor(
                    player.getName(), sabaccTable.getHandHook(), dealer.getVariant());
            if (hook != sabaccTable.getHandHook()) {
                sabaccTable.withHandHook(hook);
                record.housePays = null; // this shoe can't be made again
            }
            host.setTable(sabaccTable);
            String gameId = createGame(null, null, tableId, participants, null, format, "Sabacc", tableDesc,
                    false, true, true, true, false, 600, 60, true, dealerSeat, null, null, false,
                    mediator -> {
                        mediator.setSabaccTable(sabaccTable);
                        mediator.setMiniGame(record);
                        mediator.setCampaignPage(SABACC_CAMPAIGN_PAGE);
                        // The campaign's achievements go to the punter in this game (ticket 1660)
                        if (money instanceof com.gempukku.swccgo.sabacc.campaign.SabaccCampaign.Sitting) {
                            final String punter = player.getName();
                            ((com.gempukku.swccgo.sabacc.campaign.SabaccCampaign.Sitting) money)
                                    .setEarner(id -> mediator.earnAchievement(punter, id, null));
                        }
                        Map<String, Object> info = com.alibaba.fastjson.JSON.parseObject(sabaccTableInfo(dealer, false, false, true, false));
                        info.put("stakes", "campaign");
                        info.put("maxBet", maximum);
                        info.put("minBet", Math.max(1, minBet));
                        if (extraInfo != null)
                            info.putAll(extraInfo);
                        mediator.setSabaccTableInfo(com.alibaba.fastjson.JSON.toJSONString(info));
                        _swccgoServer.recordGame(mediator, "Sabacc", Collections.<String, String>emptyMap());
                        AiRegistry.register(mediator.getGameId(), dealerSeat, new com.gempukku.swccgo.ai.sabacc.SabaccAi());
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * Takes a Sabacc campaign table off the server and out of the Hall at once, when the campaign lets go of it while
     * it is still running (the prologue skipped in the middle of its table). Used as the campaign's
     * {@link com.gempukku.swccgo.sabacc.campaign.SabaccCampaign.TableCloser}.
     */
    public void closeSabaccCampaignTable(String gameId) {
        if (gameId == null)
            return;
        _hallDataAccessLock.writeLock().lock();
        try {
            for (Map.Entry<String, RunningTable> entry : new HashMap<String, RunningTable>(_runningTables).entrySet()) {
                SwccgGameMediator mediator = entry.getValue().getSwccgoGameMediator();
                if (mediator != null && gameId.equals(mediator.getGameId()))
                    _runningTables.remove(entry.getKey());
            }
            _swccgoServer.removeGame(gameId);
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * A scripted table of the Sabacc campaign's prologue (ticket 1802): rigged hands of real sabacc with a
     * coach. The dealer follows the script ({@link com.gempukku.swccgo.ai.sabacc.ScriptedSabaccAi}), the shoe and the
     * dealer's cheat are the script's ({@link com.gempukku.swccgo.sabacc.campaign.PrologueTable} as the hand hook), and
     * the player may only make the moves the coach asks for (the table's decision guard). Private; closes after the
     * script's last hand. Scripted, so it gives only the campaign's own awards (Fleeced), not the sabacc ones.
     */
    public String createSabaccPrologueTable(Player player, com.gempukku.swccgo.sabacc.SabaccDealers.Dealer dealer,
                                            com.gempukku.swccgo.sabacc.SabaccDealers.Dealer house,
                                            com.gempukku.swccgo.sabacc.campaign.PrologueTable script) throws HallException {
        if (_shutdown || !_operational)
            throw new HallException("Games may not be started right now.");
        final String dealerSeat = dealer.getSeatId();
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(player, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), script.playerDeck(house)),
                    new SwccgGameParticipant(dealerSeat, script.dealerDeck())};
            SwccgFormat format = _formatLibrary.getFormat("sabacc");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = dealer.getVariant().getName() + " Sabacc with " + dealer.getName() + " (prologue)";
            final com.gempukku.swccgo.logic.sabacc.SabaccTable sabaccTable = new com.gempukku.swccgo.logic.sabacc.SabaccTable(
                    dealerSeat, dealer.getVariant(), true, 1, script, script.handCount()).withDealerCharacter(dealer.getName())
                    .withLair(script.getLair()).withMaximumBet(1_000_000).withHousePays(script.getItem().table().housePays())
                    .withChance(() -> 0.0).withHandHook(script).withScripted(true);
            // Lando's last stand lets the punter call the script's cheat (ticket 1828)
            if (script instanceof com.gempukku.swccgo.logic.sabacc.SabaccCheatWatch)
                sabaccTable.withCheatCalls((com.gempukku.swccgo.logic.sabacc.SabaccCheatWatch) script);
            script.setTable(sabaccTable);
            String gameId = createGame(null, null, tableId, participants, null, format, "Sabacc", tableDesc,
                    false, true, true, true, false, 600, 60, true, dealerSeat, null, null, false,
                    mediator -> {
                        mediator.setSabaccTable(sabaccTable);
                        mediator.setMiniGame(MiniGameTables.record("sabacc-prologue", null, dealer.getId(), 0, null));
                        mediator.setCampaignPage(SABACC_CAMPAIGN_PAGE);
                        mediator.setDecisionGuard(script);
                        // Recorded so the prologue's own award (Fleeced, #1660) is kept; a scripted table gives no other
                        final String punter = player.getName();
                        script.setEarner(id -> mediator.earnAchievement(punter, id, null));
                        _swccgoServer.recordGame(mediator, "Sabacc", Collections.<String, String>emptyMap());
                        Map<String, Object> info = com.alibaba.fastjson.JSON.parseObject(sabaccTableInfo(dealer, false, false, true, false));
                        info.put("stakes", "prologue");
                        info.put("prologue", true);
                        info.put("lair", script.getLairTitle());
                        info.put("maxBet", 0); // no table limit to show: the coach says what to bet
                        info.put("minBet", 1);
                        info.put("housePays", script.getItem().table().housePays());
                        if (script.getItem().raw().getString("wild") != null)
                            info.put("wild", script.getItem().raw().getString("wild"));
                        if (script.getItem().table().portrait() != null)
                            info.put("portrait", script.getItem().table().portrait());
                        if (script.getItem().table().background() != null)
                            info.put("background", script.getItem().table().background());
                        mediator.setSabaccTableInfo(com.alibaba.fastjson.JSON.toJSONString(info));
                        AiRegistry.register(mediator.getGameId(), dealerSeat, new com.gempukku.swccgo.ai.sabacc.ScriptedSabaccAi(script));
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * Opens a sabacc table for two people (ticket 1989): the host in the dealer's seat and a guest, both with
     * the same house deck and {@link com.gempukku.swccgo.sabacc.SabaccPlayersPoints} to play for. Each plays as one of
     * the house's gamblers. The chat is open to both; others may watch unless it is private.
     *
     * @param dealerId whose table it is: the kind of sabacc, the deck, and the host's face
     */
    public String createSabaccTableForTwo(Player host, Player guest, String dealerId, boolean isPrivate) throws HallException {
        if (_shutdown || !_operational)
            throw new HallException("Games may not be started right now.");
        com.gempukku.swccgo.sabacc.SabaccDealers dealers = com.gempukku.swccgo.sabacc.SabaccDealers.get();
        final com.gempukku.swccgo.sabacc.SabaccDealers.Dealer seat = dealers.byId(dealerId);
        if (seat == null)
            throw new HallException("Choose a table");
        if (host.getName().equals(guest.getName()))
            throw new HallException("You can't play yourself");
        final com.gempukku.swccgo.sabacc.SabaccDealers.Dealer across = dealers.acrossFrom(seat);
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(host, true);
            verifyNotExceedingMaxTables(guest, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(guest.getName(), seat.deck(seat.getName() + "'s sabacc deck")),
                    new SwccgGameParticipant(host.getName(), seat.deck(seat.getName() + "'s sabacc deck"))};
            SwccgFormat format = _formatLibrary.getFormat("sabacc");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            final com.gempukku.swccgo.logic.sabacc.SabaccTable table = MiniGameTables.sabaccForTwo(seat, host.getName());
            String gameId = createGame(null, null, new SwccgUuid().generateNewTableId(), participants, null, format, "Sabacc",
                    seat.getVariant().getName() + " Sabacc for two",
                    !isPrivate, true, true, true, false, SECONDS_FOR_TWO, 60, isPrivate, null, null, null, true,
                    mediator -> {
                        mediator.setSabaccTable(table);
                        Map<String, Object> info = com.alibaba.fastjson.JSON.parseObject(sabaccTableInfo(seat, true, false, isPrivate, false));
                        info.put("people", true);
                        info.put("seconds", SECONDS_FOR_TWO);
                        info.put("housePays", 1.0);
                        info.put("minBet", 1);
                        info.put("maxBet", 0);
                        info.put("hostSeat", seat.getName());
                        info.put("guestSeat", across.getName());
                        info.put("guestPortrait", "images/sabacc/" + across.getArt());
                        setForTwo(mediator, MiniGameTables.recordForTwo(GameSaveHeader.MiniGame.SABACC_TWO, null, seat.getId(), 0, com.alibaba.fastjson.JSON.toJSONString(info)));
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** What the game page shows at a sabacc table: the dealer, the variant, the dealer's lair art. */
    private static String sabaccTableInfo(com.gempukku.swccgo.sabacc.SabaccDealers.Dealer dealer, boolean forFun,
                                          boolean fairDecks, boolean isPrivate, boolean bestValuesAid) {
        String room;
        switch (dealer.getVariant()) {
            case DUNE_SEA: room = "dune"; break;
            case JABBAS_PALACE: room = "palace"; break;
            case TROOPER: room = "trooper"; break;
            case CLOUD_CITY:
            default: room = "cloud"; break;
        }
        Map<String, Object> info = new LinkedHashMap<String, Object>();
        info.put("dealerId", dealer.getSeatId());
        info.put("dealer", dealer.getName());
        info.put("dealerKey", dealer.getId());
        info.put("lair", dealer.getLairTitle());
        info.put("rules", dealer.getVariant().describeRules());
        info.put("tablePerks", dealer.getVariant().describeTablePerks(!fairDecks));
        // The rules panel, short (Bill, 24 Dec 2026): the variant's Interrupt card, wild, clone, the gambler perk
        info.put("card", "DARK".equals(dealer.getSide()) ? dealer.getVariant().getDarkBlueprintId() : dealer.getVariant().getLightBlueprintId());
        info.put("wild", dealer.getVariant().shortWild());
        info.put("clone", dealer.getVariant().shortClone());
        info.put("perk", dealer.getVariant().shortTablePerk(!fairDecks));
        info.put("dealerSide", dealer.getSide());
        info.put("variant", dealer.getVariant().getName());
        info.put("portrait", "images/sabacc/" + dealer.getArt());
        info.put("background", "images/sabacc/bg-" + room + "-" + ("DARK".equals(dealer.getSide()) ? "ds" : "ls") + ".png");
        info.put("stakes", forFun ? "points" : "credits");
        info.put("housePays", dealer.getHousePays(fairDecks));
        info.put("maxBet", com.gempukku.swccgo.logic.sabacc.SabaccTable.DEFAULT_MAXIMUM_BET);
        info.put("minBet", com.gempukku.swccgo.logic.sabacc.SabaccTable.minimumBetFor(dealer.getHousePays(fairDecks)));
        info.put("fairDecks", fairDecks);
        info.put("private", isPrivate);
        info.put(com.gempukku.swccgo.sabacc.SabaccTableView.BEST_VALUES_AID, bestValuesAid);
        return com.alibaba.fastjson.JSON.toJSONString(info);
    }

    /**
     * Starts a Podrace: a GEMP game in which the player and one racer of the computer draw race destinies on the game
     * engine until a race total wins, for credits or for fun. Others may watch and chat unless it is private.
     *
     * @param player     the player
     * @param racerId    the player's racer: "anakin", "sebulba", "teemto", "dud" or "ben"
     * @param opponentId the computer's racer, or null, "" or "random" for any other one
     * @param longRace   true to race over 49 instead of over 24
     * @param forFun     true for nothing to bet; else the player bets credits before the first leg
     * @param isPrivate  true for no spectators ("Private Mode")
     * @return the game id
     */
    public String createPodrace(Player player, String racerId, String opponentId, boolean longRace, boolean forFun, boolean isPrivate) throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        com.gempukku.swccgo.podrace.PodraceRacers racers = com.gempukku.swccgo.podrace.PodraceRacers.get();
        final com.gempukku.swccgo.podrace.PodraceRacers.Racer racer = racers.byId(racerId);
        if (racer == null)
            throw new HallException("Choose your Podracer");
        final com.gempukku.swccgo.podrace.PodraceRacers.Racer opponent;
        if (opponentId == null || opponentId.trim().isEmpty() || "random".equalsIgnoreCase(opponentId.trim())) {
            List<com.gempukku.swccgo.podrace.PodraceRacers.Racer> others = new ArrayList<>(racers.all());
            others.remove(racer);
            opponent = others.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(others.size()));
        } else {
            opponent = racers.byId(opponentId);
        }
        if (opponent == null)
            throw new HallException("Choose an opponent");
        if (opponent == racer)
            throw new HallException("Choose another racer as your opponent");
        final com.gempukku.swccgo.stakes.CreditPurse purse = forFun ? null : purseFor(player, "Podrace");

        final String opponentSeat = opponent.getSeatId();
        final int target = longRace ? com.gempukku.swccgo.logic.podrace.PodraceTable.LONG_RACE : com.gempukku.swccgo.logic.podrace.PodraceTable.BOONTA_EVE;
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(player, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), racer.deck(racer.getName() + "'s race deck")),
                    new SwccgGameParticipant(opponentSeat, opponent.deck(opponent.getName() + "'s race deck"))};
            SwccgFormat format = _formatLibrary.getFormat("podrace");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = podracerOf(racer) + " vs " + podracerOf(opponent) + (longRace ? " (long race)" : "");
            final com.gempukku.swccgo.logic.podrace.PodraceTable podraceTable = MiniGameTables.podrace(racer, player.getName(), opponent,
                    target, new com.gempukku.swccgo.podrace.PodraceTableHost(), purse);
            final GameSaveHeader.MiniGame record = MiniGameTables.record(GameSaveHeader.MiniGame.PODRACE, racer.getId(), opponent.getId(), target, purse);
            Map<String, Object> info = new LinkedHashMap<String, Object>();
            info.put("youId", racer.getId());
            info.put("opponentId", opponent.getId());
            info.put("target", target);
            info.put("private", isPrivate);
            info.put("course", racers.getCourse());
            final String infoJson = com.alibaba.fastjson.JSON.toJSONString(info,
                    com.alibaba.fastjson.serializer.SerializerFeature.DisableCircularReferenceDetect);
            String gameId = createGame(null, null, tableId, participants, null, format, "Podrace", tableDesc,
                    !isPrivate, true, true, true, false, 600, 60, isPrivate, opponentSeat, null, null, false,
                    mediator -> {
                        mediator.setPodraceTable(podraceTable);
                        mediator.setMiniGame(record);
                        mediator.setPodraceInfo(infoJson);
                        if (podraceTable.getStakes() != null)
                            mediator.addGameResultListener(podraceTable.getStakes());
                        // Game history and replay like a casual game (no bot statistics)
                        _swccgoServer.recordGame(mediator, "Podrace", Collections.<String, String>emptyMap());
                        AiRegistry.register(mediator.getGameId(), opponentSeat, new com.gempukku.swccgo.ai.podrace.PodraceAi());
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * Starts a Podrace between two people (ticket 1989), for fun: each with a Podracer of their own. The chat
     * is open to both; others may watch unless it is private.
     */
    public String createPodraceForTwo(Player host, String hostsRacer, Player guest, String guestsRacer, boolean longRace, boolean isPrivate) throws HallException {
        com.gempukku.swccgo.podrace.PodraceRacers racers = com.gempukku.swccgo.podrace.PodraceRacers.get();
        final com.gempukku.swccgo.podrace.PodraceRacers.Racer first = racers.byId(hostsRacer), second = racers.byId(guestsRacer);
        if (first == null || second == null)
            throw new HallException("Choose your Podracer");
        if (first == second)
            throw new HallException(host.getName() + " has that Podracer. Choose another one.");
        final int target = longRace ? com.gempukku.swccgo.logic.podrace.PodraceTable.LONG_RACE : com.gempukku.swccgo.logic.podrace.PodraceTable.BOONTA_EVE;
        final com.gempukku.swccgo.logic.podrace.PodraceTable table = MiniGameTables.podraceForTwo(first, host.getName(), second, guest.getName(), target);
        final String info = infoForTwo(target, isPrivate, "course", racers.getCourse());
        return startForTwo(host, first.deck(first.getName() + "'s race deck"), guest, second.deck(second.getName() + "'s race deck"), "podrace", "Podrace",
                podracerOf(first) + " vs " + podracerOf(second) + (longRace ? " (long race)" : ""), isPrivate, mediator -> {
                    mediator.setPodraceTable(table);
                    setForTwo(mediator, MiniGameTables.recordForTwo(GameSaveHeader.MiniGame.PODRACE_TWO, first.getId(), second.getId(), target, info));
                });
    }

    /** As {@link #createPodraceForTwo}, a Lightsaber Combat Dueling match: each with a duelist, Light against Dark. */
    public String createLightsaberCombatForTwo(Player host, String hostsDuelist, Player guest, String guestsDuelist, boolean quick, boolean isPrivate) throws HallException {
        com.gempukku.swccgo.lightsaber.Duelists duelists = com.gempukku.swccgo.lightsaber.Duelists.get();
        final com.gempukku.swccgo.lightsaber.Duelists.Entry first = duelists.byId(hostsDuelist), second = duelists.byId(guestsDuelist);
        if (first == null || second == null)
            throw new HallException("Choose your duelist");
        if (!duelists.opponentsOf(first).contains(second))
            throw new HallException("Choose a duelist from the other side of the Force");
        final int target = quick ? com.gempukku.swccgo.logic.lightsaber.LightsaberTable.QUICK_MATCH : com.gempukku.swccgo.logic.lightsaber.LightsaberTable.FULL_MATCH;
        final List<Map<String, Object>> sites = duelists.sitesFor(first, second, java.util.concurrent.ThreadLocalRandom.current());
        // The host gives the achievements; it speaks only for the computer's duelists
        final com.gempukku.swccgo.lightsaber.LightsaberTableHost tableHost = new com.gempukku.swccgo.lightsaber.LightsaberTableHost();
        final com.gempukku.swccgo.logic.lightsaber.LightsaberTable table = MiniGameTables.lightsaberForTwo(first, host.getName(), second, guest.getName(),
                target, sites.size(), tableHost);
        final String info = infoForTwo(target, isPrivate, "sites", sites);
        return startForTwo(host, first.deck(first.getShortName() + "'s deck"), guest, second.deck(second.getShortName() + "'s deck"), "lightsaber", "Lightsaber Combat",
                first.getShortName() + " vs " + second.getShortName() + (quick ? " (quick)" : ""), isPrivate, mediator -> {
                    mediator.setLightsaberTable(table);
                    GameSaveHeader.MiniGame record = MiniGameTables.recordForTwo(GameSaveHeader.MiniGame.LIGHTSABER_TWO, first.getId(), second.getId(), target, info);
                    record.sites = sites.size();
                    setForTwo(mediator, record);
                    tableHost.setAwards(earned -> mediator.earnAchievement(earned.playerId(), earned.achievementId(), earned.detail()));
                });
    }

    /** As {@link #createPodraceForTwo}, a game of Senate Politics: each with a leader, Light against Dark. */
    public String createSenateBattleForTwo(Player host, String hostsLeader, Player guest, String guestsLeader, boolean quick, boolean isPrivate) throws HallException {
        com.gempukku.swccgo.senatebattle.SenateBattleLeaders leaders = com.gempukku.swccgo.senatebattle.SenateBattleLeaders.get();
        final com.gempukku.swccgo.senatebattle.SenateBattleLeaders.Entry first = leaders.byId(hostsLeader), second = leaders.byId(guestsLeader);
        if (first == null || second == null)
            throw new HallException("Choose who speaks for you");
        if (!leaders.opponentsOf(first).contains(second))
            throw new HallException("Choose somebody from the other side of the Force");
        final int target = quick ? com.gempukku.swccgo.logic.senatebattle.SenateBattleTable.QUICK_GAME : com.gempukku.swccgo.logic.senatebattle.SenateBattleTable.FULL_GAME;
        final com.gempukku.swccgo.logic.senatebattle.SenateBattleTable table = MiniGameTables.senateBattleForTwo(first, host.getName(), second, guest.getName(), target);
        final String info = infoForTwo(target, isPrivate, null, null);
        return startForTwo(host, first.deck(first.getName() + "'s deck"), guest, second.deck(second.getName() + "'s deck"), "senatebattle", "Senate Politics",
                first.getName() + " vs " + second.getName() + (quick ? " (quick)" : ""), isPrivate, mediator -> {
                    mediator.setSenateBattleTable(table);
                    GameSaveHeader.MiniGame record = MiniGameTables.recordForTwo(GameSaveHeader.MiniGame.SENATE_BATTLE_TWO, first.getId(), second.getId(), target, info);
                    record.printed = true;
                    setForTwo(mediator, record);
                });
    }

    /** As {@link #createPodraceForTwo}, an Asteroid Dogfight: each with a ship, Light against Dark. */
    public String createAsteroidDogfightForTwo(Player host, String hostsShip, Player guest, String guestsShip, boolean isPrivate) throws HallException {
        com.gempukku.swccgo.asteroid.AsteroidShips ships = com.gempukku.swccgo.asteroid.AsteroidShips.get();
        final com.gempukku.swccgo.asteroid.AsteroidShips.Entry first = ships.byId(hostsShip), second = ships.byId(guestsShip);
        if (first == null || second == null)
            throw new HallException("Choose your ship");
        if (!ships.opponentsOf(first).contains(second))
            throw new HallException("Choose a ship from the other side of the Force");
        final int target = com.gempukku.swccgo.logic.asteroid.AsteroidTable.GAME;
        final com.gempukku.swccgo.logic.asteroid.AsteroidTable table = MiniGameTables.asteroidsForTwo(first, host.getName(), second, guest.getName());
        final String info = infoForTwo(target, isPrivate, null, null);
        return startForTwo(host, first.deck(first.getPilotName() + "'s deck"), guest, second.deck(second.getPilotName() + "'s deck"), "asteroids", "Asteroid Dogfight",
                first.getPilotName() + " vs " + second.getPilotName(), isPrivate, mediator -> {
                    mediator.setAsteroidTable(table);
                    setForTwo(mediator, MiniGameTables.recordForTwo(GameSaveHeader.MiniGame.ASTEROIDS_TWO, first.getId(), second.getId(), target, info));
                });
    }

    /** As {@link #createPodraceForTwo}, a game of Never Tell Me The Odds: the guest has the side that the host left. */
    public String createOddsGameForTwo(Player host, String hostsSide, Player guest, boolean isPrivate) throws HallException {
        com.gempukku.swccgo.odds.OddsDecks decks = com.gempukku.swccgo.odds.OddsDecks.get();
        final com.gempukku.swccgo.odds.OddsDecks.Entry first = decks.byId(hostsSide);
        if (first == null)
            throw new HallException("Choose your side");
        final com.gempukku.swccgo.odds.OddsDecks.Entry second = decks.opponentOf(first);
        final int target = com.gempukku.swccgo.logic.odds.OddsTable.GAME;
        final com.gempukku.swccgo.logic.odds.OddsTable table = MiniGameTables.oddsForTwo(first, host.getName(), second, guest.getName());
        final String info = infoForTwo(target, isPrivate, null, null);
        return startForTwo(host, first.deck(first.getName() + "'s deck"), guest, second.deck(second.getName() + "'s deck"), "odds", "Never Tell Me The Odds",
                first.getName() + " vs " + second.getName(), isPrivate, mediator -> {
                    mediator.setOddsTable(table);
                    setForTwo(mediator, MiniGameTables.recordForTwo(GameSaveHeader.MiniGame.ODDS_TWO, first.getId(), second.getId(), target, info));
                });
    }

    /** How long a person may think about one decision at a minigame for two; the page counts the last minute down. */
    private static final int SECONDS_FOR_TWO = 300;

    private static void setForTwo(SwccgGameMediator game, GameSaveHeader.MiniGame record) {
        game.setMiniGame(record);
        MiniGameTables.tellPage(game, record);
    }

    private static String infoForTwo(int target, boolean isPrivate, String places, Object list) {
        Map<String, Object> info = new LinkedHashMap<String, Object>();
        info.put("people", true);
        info.put("seconds", SECONDS_FOR_TWO);
        info.put("target", target);
        info.put("private", isPrivate);
        if (places != null)
            info.put(places, list);
        return com.alibaba.fastjson.JSON.toJSONString(info, com.alibaba.fastjson.serializer.SerializerFeature.DisableCircularReferenceDetect);
    }

    /** Starts a minigame of two people and puts it in the hall's list. */
    private String startForTwo(Player host, SwccgDeck hostsDeck, Player guest, SwccgDeck guestsDeck, String formatCode, String name, String description,
                               boolean isPrivate, Consumer<SwccgGameMediator> beforeStart) throws HallException {
        if (_shutdown || !_operational)
            throw new HallException("Games may not be started right now.");
        if (host.getName().equals(guest.getName()))
            throw new HallException("You can't play yourself");
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(host, true);
            verifyNotExceedingMaxTables(guest, true);
            SwccgFormat format = _formatLibrary.getFormat(formatCode);
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String gameId = createGame(null, null, new SwccgUuid().generateNewTableId(),
                    new SwccgGameParticipant[]{new SwccgGameParticipant(host.getName(), hostsDeck), new SwccgGameParticipant(guest.getName(), guestsDeck)},
                    null, format, name, description, !isPrivate, true, true, true, false, SECONDS_FOR_TWO, 60, isPrivate, null, null, null, true, beforeStart);
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * Starts a Lightsaber Combat Dueling match: a GEMP game in which the player and one duelist of the computer, always
     * Light against Dark, fight on the game engine until one has won enough rounds, for credits or for fun. Others may
     * watch and chat unless it is private.
     *
     * @param player     the player
     * @param duelistId  the player's duelist: "luke", "ben", "quigon", "mace", "vader", "maul", "emperor" or "mara"
     * @param opponentId the computer's duelist, or null, "" or "random" for any of the other side
     * @param quick      true for the first to win 2 rounds instead of 3
     * @param forFun     true for nothing to bet; else the player bets credits before the match
     * @param isPrivate  true for no spectators ("Private Mode")
     * @return the game id
     */
    public String createLightsaberCombat(Player player, String duelistId, String opponentId, boolean quick, boolean forFun, boolean isPrivate) throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        com.gempukku.swccgo.lightsaber.Duelists duelists = com.gempukku.swccgo.lightsaber.Duelists.get();
        final com.gempukku.swccgo.lightsaber.Duelists.Entry duelist = duelists.byId(duelistId);
        if (duelist == null)
            throw new HallException("Choose your duelist");
        List<com.gempukku.swccgo.lightsaber.Duelists.Entry> others = duelists.opponentsOf(duelist);
        final com.gempukku.swccgo.lightsaber.Duelists.Entry opponent;
        if (opponentId == null || opponentId.trim().isEmpty() || "random".equalsIgnoreCase(opponentId.trim()))
            opponent = others.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(others.size()));
        else
            opponent = duelists.byId(opponentId);
        if (opponent == null)
            throw new HallException("Choose an opponent");
        if (!others.contains(opponent))
            throw new HallException("Choose an opponent from the other side of the Force");
        final com.gempukku.swccgo.stakes.CreditPurse purse = forFun ? null : purseFor(player, "Lightsaber combat");

        final String opponentSeat = opponent.getSeatId();
        final int target = quick ? com.gempukku.swccgo.logic.lightsaber.LightsaberTable.QUICK_MATCH : com.gempukku.swccgo.logic.lightsaber.LightsaberTable.FULL_MATCH;
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(player, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), duelist.deck(duelist.getShortName() + "'s deck")),
                    new SwccgGameParticipant(opponentSeat, opponent.deck(opponent.getShortName() + "'s deck"))};
            SwccgFormat format = _formatLibrary.getFormat("lightsaber");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = duelist.getShortName() + " vs " + opponent.getShortName() + (quick ? " (quick)" : "");
            final List<Map<String, Object>> sites = duelists.sitesFor(duelist, opponent, java.util.concurrent.ThreadLocalRandom.current());
            final com.gempukku.swccgo.lightsaber.LightsaberTableHost host = new com.gempukku.swccgo.lightsaber.LightsaberTableHost();
            final com.gempukku.swccgo.logic.lightsaber.LightsaberTable lightsaberTable = MiniGameTables.lightsaber(duelist, player.getName(),
                    opponent, target, sites.size(), host, purse);
            final GameSaveHeader.MiniGame record = MiniGameTables.record(GameSaveHeader.MiniGame.LIGHTSABER, duelist.getId(), opponent.getId(), target, purse);
            record.sites = sites.size();
            Map<String, Object> info = new LinkedHashMap<String, Object>();
            info.put("youId", duelist.getId());
            info.put("opponentId", opponent.getId());
            info.put("target", target);
            info.put("private", isPrivate);
            info.put("sites", sites);
            final String infoJson = com.alibaba.fastjson.JSON.toJSONString(info,
                    com.alibaba.fastjson.serializer.SerializerFeature.DisableCircularReferenceDetect);
            String gameId = createGame(null, null, tableId, participants, null, format, "Lightsaber Combat", tableDesc,
                    !isPrivate, true, true, true, false, 600, 60, isPrivate, opponentSeat, null, null, false,
                    mediator -> {
                        mediator.setLightsaberTable(lightsaberTable);
                        mediator.setMiniGame(record);
                        mediator.setLightsaberInfo(infoJson);
                        host.setAwards(earned -> mediator.earnAchievement(earned.playerId(), earned.achievementId(), earned.detail()));
                        if (lightsaberTable.getStakes() != null)
                            mediator.addGameResultListener(lightsaberTable.getStakes());
                        // Game history and replay like a casual game (no bot statistics)
                        _swccgoServer.recordGame(mediator, "Lightsaber Combat", Collections.<String, String>emptyMap());
                        AiRegistry.register(mediator.getGameId(), opponentSeat, new com.gempukku.swccgo.ai.lightsaber.LightsaberAi());
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * Starts a debate of Senate Politics: a GEMP game in which the player and one leader of the computer, always Light
     * against Dark, debate one motion after the other, for credits or for fun. Others may watch and chat unless it is private.
     *
     * @param player     the player
     * @param leaderId   the player's leader: "amidala", "palpatine", "valorum", "yarua", "horox", "lottdod", "orn", "aksmoe", "passel" or "toonbuck"
     * @param opponentId the computer's leader, or null, "" or "random" for any of the other side
     * @param quick      true for the first to win 2 motions instead of 3
     * @param forFun     true for nothing to bet; else the player bets credits before the debate
     * @param isPrivate  true for no spectators ("Private Mode")
     * @return the game id
     */
    public String createSenateDebate(Player player, String leaderId, String opponentId, boolean quick, boolean forFun, boolean isPrivate) throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        com.gempukku.swccgo.senate.SenateLeaders leaders = com.gempukku.swccgo.senate.SenateLeaders.get();
        final com.gempukku.swccgo.senate.SenateLeaders.Entry leader = leaders.byId(leaderId);
        if (leader == null)
            throw new HallException("Choose who speaks for you");
        List<com.gempukku.swccgo.senate.SenateLeaders.Entry> others = leaders.opponentsOf(leader);
        final com.gempukku.swccgo.senate.SenateLeaders.Entry opponent;
        if (opponentId == null || opponentId.trim().isEmpty() || "random".equalsIgnoreCase(opponentId.trim()))
            opponent = others.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(others.size()));
        else
            opponent = leaders.byId(opponentId);
        if (opponent == null)
            throw new HallException("Choose an opponent");
        if (!others.contains(opponent))
            throw new HallException("Choose an opponent from the other side of the Force");
        final com.gempukku.swccgo.stakes.CreditPurse purse = forFun ? null : purseFor(player, "Senate Politics");

        final String opponentSeat = opponent.getSeatId();
        final int target = quick ? com.gempukku.swccgo.logic.senate.SenateTable.QUICK_MATCH : com.gempukku.swccgo.logic.senate.SenateTable.FULL_MATCH;
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(player, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), leader.deck(leader.getName() + "'s deck")),
                    new SwccgGameParticipant(opponentSeat, opponent.deck(opponent.getName() + "'s deck"))};
            SwccgFormat format = _formatLibrary.getFormat("senate");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = leader.getName() + " vs " + opponent.getName() + (quick ? " (quick)" : "");
            final com.gempukku.swccgo.logic.senate.SenateTable senateTable = MiniGameTables.senate(leader, player.getName(), opponent, target, purse);
            final GameSaveHeader.MiniGame record = MiniGameTables.record(GameSaveHeader.MiniGame.SENATE, leader.getId(), opponent.getId(), target, purse);
            Map<String, Object> info = new LinkedHashMap<String, Object>();
            info.put("youId", leader.getId());
            info.put("opponentId", opponent.getId());
            info.put("target", target);
            info.put("private", isPrivate);
            final String infoJson = com.alibaba.fastjson.JSON.toJSONString(info);
            String gameId = createGame(null, null, tableId, participants, null, format, "Senate Politics", tableDesc,
                    !isPrivate, true, true, true, false, 600, 60, isPrivate, opponentSeat, null, null, false,
                    mediator -> {
                        mediator.setSenateTable(senateTable);
                        mediator.setMiniGame(record);
                        mediator.setSenateInfo(infoJson);
                        if (senateTable.getStakes() != null)
                            mediator.addGameResultListener(senateTable.getStakes());
                        // Game history and replay like a casual game (no bot statistics)
                        _swccgoServer.recordGame(mediator, "Senate Politics", Collections.<String, String>emptyMap());
                        AiRegistry.register(mediator.getGameId(), opponentSeat, new com.gempukku.swccgo.ai.senate.SenateAi());
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * Starts a game of Senate Politics: a GEMP game in which the player and one leader of the computer, always Light
     * against Dark, fight a battle of politics over one motion after the other, for credits or for fun. Others may watch and chat unless it is private.
     *
     * @param player     the player
     * @param leaderId   the player's leader: "amidala", "palpatine", "valorum", "yarua", "horox", "lottdod", "orn", "aksmoe", "passel" or "toonbuck"
     * @param opponentId the computer's leader, or null, "" or "random" for any of the other side
     * @param quick      true for 2 motions instead of 4
     * @param forFun     true for nothing to bet; else the player bets credits before the game
     * @param isPrivate  true for no spectators ("Private Mode")
     * @return the game id
     */
    public String createSenateBattle(Player player, String leaderId, String opponentId, boolean quick, boolean forFun, boolean isPrivate) throws HallException {
        return createSenateBattle(player, leaderId, opponentId, quick, forFun, isPrivate, false);
    }

    /** As above. With {@code tutorial} it is a first game: 2 motions for fun, with a prepared hand, and the page explains each step. */
    public String createSenateBattle(Player player, String leaderId, String opponentId, boolean isQuick, boolean isForFun, boolean isPrivate, boolean tutorial) throws HallException {
        final boolean quick = isQuick || tutorial, forFun = isForFun || tutorial;
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        com.gempukku.swccgo.senatebattle.SenateBattleLeaders leaders = com.gempukku.swccgo.senatebattle.SenateBattleLeaders.get();
        final com.gempukku.swccgo.senatebattle.SenateBattleLeaders.Entry leader = leaders.byId(leaderId);
        if (leader == null)
            throw new HallException("Choose who speaks for you");
        List<com.gempukku.swccgo.senatebattle.SenateBattleLeaders.Entry> others = leaders.opponentsOf(leader);
        final com.gempukku.swccgo.senatebattle.SenateBattleLeaders.Entry opponent;
        if (opponentId == null || opponentId.trim().isEmpty() || "random".equalsIgnoreCase(opponentId.trim()))
            opponent = others.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(others.size()));
        else
            opponent = leaders.byId(opponentId);
        if (opponent == null)
            throw new HallException("Choose an opponent");
        if (!others.contains(opponent))
            throw new HallException("Choose an opponent from the other side of the Force");
        final com.gempukku.swccgo.stakes.CreditPurse purse = forFun ? null : purseFor(player, "Senate Politics");

        final String opponentSeat = opponent.getSeatId();
        final int target = quick ? com.gempukku.swccgo.logic.senatebattle.SenateBattleTable.QUICK_GAME : com.gempukku.swccgo.logic.senatebattle.SenateBattleTable.FULL_GAME;
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(player, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), leader.deck(leader.getName() + "'s deck")),
                    new SwccgGameParticipant(opponentSeat, opponent.deck(opponent.getName() + "'s deck"))};
            SwccgFormat format = _formatLibrary.getFormat("senatebattle");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = leader.getName() + " vs " + opponent.getName() + (tutorial ? " (tutorial)" : quick ? " (quick)" : "");
            final com.gempukku.swccgo.logic.senatebattle.SenateBattleTable battle = MiniGameTables.senateBattle(leader, player.getName(), opponent, target, purse);
            final GameSaveHeader.MiniGame record = MiniGameTables.record(GameSaveHeader.MiniGame.SENATE_BATTLE, leader.getId(), opponent.getId(), target, purse);
            battle.setTutorial(tutorial);
            if (tutorial)
                record.tutorial = true;
            record.printed = true;
            Map<String, Object> info = new LinkedHashMap<String, Object>();
            info.put("youId", leader.getId());
            info.put("opponentId", opponent.getId());
            info.put("target", target);
            info.put("private", isPrivate);
            final String infoJson = com.alibaba.fastjson.JSON.toJSONString(info);
            String gameId = createGame(null, null, tableId, participants, null, format, "Senate Politics", tableDesc,
                    !isPrivate, true, true, true, false, 600, 60, isPrivate, opponentSeat, null, null, false,
                    mediator -> {
                        mediator.setSenateBattleTable(battle);
                        mediator.setMiniGame(record);
                        mediator.setSenateBattleInfo(infoJson);
                        if (battle.getStakes() != null)
                            mediator.addGameResultListener(battle.getStakes());
                        // Game history and replay like a casual game (no bot statistics)
                        _swccgoServer.recordGame(mediator, "Senate Politics", Collections.<String, String>emptyMap());
                        AiRegistry.register(mediator.getGameId(), opponentSeat, new com.gempukku.swccgo.ai.senatebattle.SenateBattleAi());
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * Starts an Asteroid Dogfight: a GEMP game in which the player and one ship of the computer, always Light against
     * Dark, fight in an asteroid field, for credits or for fun. Others may watch and chat unless it is private.
     *
     * @param player     the player
     * @param shipId     the player's ship, an id of {@link com.gempukku.swccgo.asteroid.AsteroidShips}
     * @param opponentId the computer's ship, or null, "" or "random" for any of the other side but the underdogs
     * @param isForFun   true for nothing to bet; else the player bets credits before the game
     * @param isPrivate  true for no spectators ("Private Mode")
     * @param tutorial   true for a first game: for fun, with cards to learn from, and the page explains each step
     * @return the game id
     */
    public String createAsteroidDogfight(Player player, String shipId, String opponentId, boolean isForFun, boolean isPrivate, boolean tutorial) throws HallException {
        final boolean forFun = isForFun || tutorial;
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        com.gempukku.swccgo.asteroid.AsteroidShips ships = com.gempukku.swccgo.asteroid.AsteroidShips.get();
        final com.gempukku.swccgo.asteroid.AsteroidShips.Entry ship = ships.byId(shipId);
        if (ship == null)
            throw new HallException("Choose your ship");
        List<com.gempukku.swccgo.asteroid.AsteroidShips.Entry> others = ships.opponentsOf(ship);
        final com.gempukku.swccgo.asteroid.AsteroidShips.Entry opponent;
        if (opponentId == null || opponentId.trim().isEmpty() || "random".equalsIgnoreCase(opponentId.trim())) {
            List<com.gempukku.swccgo.asteroid.AsteroidShips.Entry> equals = new ArrayList<>(others);
            equals.removeIf(com.gempukku.swccgo.asteroid.AsteroidShips.Entry::isUnderdog);
            opponent = equals.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(equals.size()));
        } else
            opponent = ships.byId(opponentId);
        if (opponent == null)
            throw new HallException("Choose an opponent");
        if (!others.contains(opponent))
            throw new HallException("Choose an opponent from the other side of the Force");
        final com.gempukku.swccgo.stakes.CreditPurse purse = forFun ? null : purseFor(player, "Asteroid Dogfight");

        final String opponentSeat = opponent.getSeatId();
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(player, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), ship.deck(ship.getPilotName() + "'s deck")),
                    new SwccgGameParticipant(opponentSeat, opponent.deck(opponent.getPilotName() + "'s deck"))};
            SwccgFormat format = _formatLibrary.getFormat("asteroids");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = ship.getPilotName() + " vs " + opponent.getPilotName() + (tutorial ? " (tutorial)" : "");
            final com.gempukku.swccgo.logic.asteroid.AsteroidTable table = MiniGameTables.asteroids(ship, player.getName(), opponent,
                    new com.gempukku.swccgo.asteroid.AsteroidPilots(), purse);
            final GameSaveHeader.MiniGame record = MiniGameTables.record(GameSaveHeader.MiniGame.ASTEROIDS, ship.getId(), opponent.getId(),
                    com.gempukku.swccgo.logic.asteroid.AsteroidTable.GAME, purse);
            table.setTutorial(tutorial);
            if (tutorial)
                record.tutorial = true;
            Map<String, Object> info = new LinkedHashMap<String, Object>();
            info.put("youId", ship.getId());
            info.put("opponentId", opponent.getId());
            info.put("private", isPrivate);
            final String infoJson = com.alibaba.fastjson.JSON.toJSONString(info);
            String gameId = createGame(null, null, tableId, participants, null, format, "Asteroid Dogfight", tableDesc,
                    !isPrivate, true, true, true, false, 600, 60, isPrivate, opponentSeat, null, null, false,
                    mediator -> {
                        mediator.setAsteroidTable(table);
                        mediator.setMiniGame(record);
                        mediator.setAsteroidInfo(infoJson);
                        if (table.getStakes() != null)
                            mediator.addGameResultListener(table.getStakes());
                        // Game history and replay like a casual game (no bot statistics)
                        _swccgoServer.recordGame(mediator, "Asteroid Dogfight", Collections.<String, String>emptyMap());
                        AiRegistry.register(mediator.getGameId(), opponentSeat, new com.gempukku.swccgo.ai.asteroid.AsteroidAi());
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * Starts a game of Never Tell Me The Odds: a GEMP game in which the player and the computer, Light against Dark, play
     * with an insert in each Reserve Deck, for credits or for fun. Others may watch and chat unless it is private.
     *
     * @param player    the player
     * @param sideId    the player's side, an id of {@link com.gempukku.swccgo.odds.OddsDecks}: "light" or "dark"
     * @param isForFun  true for nothing to bet; else the player bets credits before the game
     * @param isPrivate true for no spectators ("Private Mode")
     * @param tutorial  true for a first game: for fun, with cards to learn from, and the page explains each step
     * @return the game id
     */
    public String createOddsGame(Player player, String sideId, boolean isForFun, boolean isPrivate, boolean tutorial) throws HallException {
        final boolean forFun = isForFun || tutorial;
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        com.gempukku.swccgo.odds.OddsDecks decks = com.gempukku.swccgo.odds.OddsDecks.get();
        final com.gempukku.swccgo.odds.OddsDecks.Entry side = decks.byId(sideId);
        if (side == null)
            throw new HallException("Choose your side");
        final com.gempukku.swccgo.odds.OddsDecks.Entry opponent = decks.opponentOf(side);
        final com.gempukku.swccgo.stakes.CreditPurse purse = forFun ? null : purseFor(player, "Never Tell Me The Odds");

        final String opponentSeat = opponent.getSeatId();
        _hallDataAccessLock.writeLock().lock();
        try {
            verifyNotExceedingMaxTables(player, true);
            SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                    new SwccgGameParticipant(player.getName(), side.deck(side.getName() + "'s deck")),
                    new SwccgGameParticipant(opponentSeat, opponent.deck(opponent.getName() + "'s deck"))};
            SwccgFormat format = _formatLibrary.getFormat("odds");
            if (format == null)
                format = _formatLibrary.getFormat("open");
            String tableId = new SwccgUuid().generateNewTableId();
            String tableDesc = side.getName() + " vs " + opponent.getName() + (tutorial ? " (tutorial)" : "");
            final com.gempukku.swccgo.logic.odds.OddsTable table = MiniGameTables.odds(side, player.getName(), opponent, purse);
            final GameSaveHeader.MiniGame record = MiniGameTables.record(GameSaveHeader.MiniGame.ODDS, side.getId(), opponent.getId(),
                    com.gempukku.swccgo.logic.odds.OddsTable.GAME, purse);
            table.setTutorial(tutorial);
            if (tutorial)
                record.tutorial = true;
            Map<String, Object> info = new LinkedHashMap<String, Object>();
            info.put("youId", side.getId());
            info.put("opponentId", opponent.getId());
            info.put("private", isPrivate);
            final String infoJson = com.alibaba.fastjson.JSON.toJSONString(info);
            String gameId = createGame(null, null, tableId, participants, null, format, "Never Tell Me The Odds", tableDesc,
                    !isPrivate, true, true, true, false, 600, 60, isPrivate, opponentSeat, null, null, false,
                    mediator -> {
                        mediator.setOddsTable(table);
                        mediator.setMiniGame(record);
                        mediator.setOddsInfo(infoJson);
                        if (table.getStakes() != null)
                            mediator.addGameResultListener(table.getStakes());
                        // Game history and replay like a casual game (no bot statistics)
                        _swccgoServer.recordGame(mediator, "Never Tell Me The Odds", Collections.<String, String>emptyMap());
                        AiRegistry.register(mediator.getGameId(), opponentSeat, new com.gempukku.swccgo.ai.odds.OddsAi());
                    });
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** The player's credits to bet with, or an exception when there are none. */
    private com.gempukku.swccgo.stakes.CreditPurse purseFor(Player player, String game) throws HallException {
        com.gempukku.swccgo.stakes.CreditPurse purse = new com.gempukku.swccgo.stakes.CreditPurse(_collectionsManager, player, game);
        if (purse.balance() < 1)
            throw new HallException("You have no credits left. For fun does not spend credits.");
        return purse;
    }

    /** The title of a racer's Podracer card: "Sebulba's Podracer". */
    private String podracerOf(com.gempukku.swccgo.podrace.PodraceRacers.Racer racer) {
        return _library.getSwccgoCardBlueprint(racer.getPodracer()).getTitle();
    }

    /** The dealer of the same variant on the other side of the Force (R'kik for Iasa ...). */
    private static com.gempukku.swccgo.sabacc.SabaccDealers.Dealer oppositeNumber(
            com.gempukku.swccgo.sabacc.SabaccDealers dealers, com.gempukku.swccgo.sabacc.SabaccDealers.Dealer dealer) {
        for (com.gempukku.swccgo.sabacc.SabaccDealers.Dealer other : dealers.all())
            if (other != dealer && other.getVariant() == dealer.getVariant())
                return other;
        return dealer;
    }

    /** This Play now game is from an older version of the server and can't be continued. */
    public static class PlayNowIncompatibleException extends HallException {
        public PlayNowIncompatibleException() {
            super("This game can't be continued. The cards no longer play the same way as when it was saved, so the record was left as it is. Please start a new one.");
        }
    }

    /**
     * Turns on saving for Play now games (see {@link PlayNowSaves}): games are saved every turn, unloaded when
     * idle and can be resumed.
     */
    public void enablePlayNowSaves(GameSaveDAO dao, GameSaveCodec codec, Clock clock, SavedGameManager.Settings settings) {
        _playNowSaves = new PlayNowSaves(dao, codec, clock, settings, _swccgoServer, _playNowGames, _formatLibrary,
                _library, _bonusAbilitiesEnabled, _botStatsDAO, _playerDAO);
    }

    /** The manager of Play now saves, or null when saving is off. */
    public SavedGameManager getPlayNowSaveManager() {
        PlayNowSaves saves = _playNowSaves;
        return saves != null ? saves.getManager() : null;
    }

    // ---- games for more than two players and restarts (docs/multiplayer.md) ----

    private volatile SeatSaves _seatSaves;
    private volatile PairSaves _pairSaves;
    private volatile PairSaves _miniSaves;
    /** The seats of the saved game that is being loaded now: they need their memory already. */
    private int _seatsLoading;
    /** After a restart, how long everyone has to come back before their time runs again. */
    private static final long BACK_AFTER_RESTART_MILLIS = 5 * 60 * 1000;

    /** Turns on saving for games for more than two players, so they go on after a restart. */
    public void enableSeatSaves(GameSaveDAO dao, GameSaveCodec codec, Clock clock, java.time.Duration retention) {
        _seatSaves = new SeatSaves(dao, codec, clock, retention, _swccgoServer, _formatLibrary, _library, skill -> createAiForSkill(skill, false));
        try {
            _swccgoServer.discardUnfinishedReplaysExcept(_seatSaves.savedGameIds());
        } catch (RuntimeException exp) {
            LOG.error("Unfinished replays of games that are not saved were not cleared", exp);
        }
    }

    /** Turns on saving for two-player games between people, so a crash does not throw the game away. */
    public void enablePairSaves(GameSaveDAO dao, GameSaveCodec codec, Clock clock, java.time.Duration retention) {
        _pairSaves = new PairSaves(PairSaves.OWNER, dao, codec, clock, retention, _swccgoServer, _formatLibrary, _library);
        _miniSaves = new PairSaves(PairSaves.MINI_OWNER, dao, codec, clock, retention, _swccgoServer, _formatLibrary, _library);
    }

    /** The server stops: saves every two-player game between people. */
    public void savePairGames() {
        _miniSaves = null; // saved with each answer; nothing is put back in play in a server that stops
        PairSaves saves = _pairSaves;
        if (saves != null)
            saves.saveAll();
    }

    /** Calls off the saved games that nobody came back to for too long. Run about once a minute. */
    public void tickPairSaves() {
        resumeMiniGames(); // any that the database did not give at the start
        PairSaves saves = _pairSaves;
        if (saves == null)
            return;
        for (GameSaveHeader header : saves.expired()) {
            if (!miniGameEvent(header.tournamentName))
                callOffSavedGame(header, "Nobody came back to this game for a long time. It is called off.");
            saves.forget(header.gameId);
        }
        saves.tick();
    }

    /** Ends a saved game between two people without a winner. The history keeps it, with a replay up to where it stopped. */
    private void callOffSavedGame(GameSaveHeader header, String why) {
        try {
            (_pairSaves.canContinue(header.gameId) ? resumeSavedGame(header, false) : startSavedGameAgain(header)).callOff(why);
        } catch (HallException | RuntimeException exp) {
            LOG.error("The saved game " + header.gameId + " is missing in the history", exp);
        }
    }

    /**
     * After a restart the minigames between two people go on by themselves, each under its old id. Run once before the pages
     * can ask for them.
     */
    public void resumeMiniGames() {
        PairSaves saves = _miniSaves;
        if (saves == null || _shutdown)
            return;
        for (String gameId : saves.savedGameIds()) {
            if (_swccgoServer.getGameById(gameId) != null)
                continue;
            try {
                GameSave save = saves.getSave(gameId);
                if (save != null)
                    resumeMiniGame(saves, save);
            } catch (RuntimeException exp) {
                if (exp.getCause() instanceof java.sql.SQLException) {
                    LOG.error("Minigame " + gameId + " could not be read from the database; trying again later", exp);
                    continue;
                }
                LOG.error("Minigame " + gameId + " can't go on after the restart", exp);
                saves.forget(gameId);
                _swccgoServer.removeGame(gameId);
            }
        }
    }

    private void resumeMiniGame(PairSaves saves, GameSave save) {
        GameSaveHeader header = save.getHeader();
        SaveRoot root;
        boolean goesOn = true;
        try {
            root = GameFromHeader.make(header, _formatLibrary, _library, null);
        } catch (RuntimeException exp) {
            LOG.error("The table of minigame " + header.gameId + " can't be made any more", exp);
            goesOn = false;
            header.table = null; // only to have a place in the history
            root = GameFromHeader.make(header, _formatLibrary, _library, null);
        }
        boolean isPrivate = Boolean.TRUE.equals(header.isPrivate);
        SwccgFormat format = root.game().getFormat();
        SwccgGameParticipant[] participants = header.seats.stream()
                .map(seat -> new SwccgGameParticipant(seat.playerId, seat.toDeck())).toArray(SwccgGameParticipant[]::new);
        SwccgGameMediator mediator = _swccgoServer.resumeGame(header.gameId, format, participants, root, !isPrivate, true, true,
                SECONDS_FOR_TWO, 60 * format.getDefaultGameTimerMinutes(), isPrivate);
        mediator.setTournamentName(header.tournamentName);
        mediator.setGameSetup(_formatLibrary.storedSetup(header.formatCode, header.gameSetup));
        mediator.setGameRulesSummary(rulesSummary(mediator.getGameSetup(), optionFormat(_formatLibrary, format)));
        if (goesOn) {
            setForTwo(mediator, header.table);
            if (mediator.getLightsaberTable() != null)
                ((com.gempukku.swccgo.lightsaber.LightsaberTableHost) mediator.getLightsaberTable().getListener())
                        .setAwards(earned -> mediator.earnAchievement(earned.playerId(), earned.achievementId(), earned.detail()));
            try {
                root.game().startGame();
                com.gempukku.swccgo.game.save.GameResumer.replay(root, save.getLog().getEntries(), 0);
            } catch (GameSaveIncompatibleException | RuntimeException | StackOverflowError exp) {
                LOG.error("Minigame " + header.gameId + " plays another way after the restart", exp);
                captureSave(header, save::getLog, exp);
                goesOn = false;
            }
        }
        mediator.restoreClocks(header.clocks, 0, false, BACK_AFTER_RESTART_MILLIS);
        if (goesOn)
            mediator.continueTape(header, save.getLog());
        _swccgoServer.recordGame(mediator, header.tournamentName, Collections.<String, String>emptyMap());
        mediator.addGameResultListener(_notifyHallListeners);
        _hallDataAccessLock.writeLock().lock();
        try {
            _runningTables.put(new SwccgUuid().generateNewTableId(), new RunningTable(mediator, format.getName(), header.tournamentName, header.tableDesc, null, null));
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
        if (!goesOn) {
            String why = "An update changed how this game plays, so it can't go on where it was. It is called off: nobody has won or lost.";
            if (header.table != null) {
                Map<String, Object> info = com.alibaba.fastjson.JSON.parseObject(header.table.info);
                info.put("calledOff", why);
                header.table.info = com.alibaba.fastjson.JSON.toJSONString(info);
                MiniGameTables.tellPage(mediator, header.table);
            }
            mediator.callOff(why);
            saves.forget(header.gameId);
            return;
        }
        saves.goesOn(mediator, save);
        mediator.sendMessageToPlayers("The server was restarted. The game goes on where it was; you both have 5 minutes to come back before time runs again.");
        mediator.resumeGame();
        if (_gameMetrics != null)
            _gameMetrics.wentOnAfterRestart(mediator);
    }

    /** Keeps the link two people met by with their minigame, so that it still leads there after a restart. */
    public void keepSeat(String gameId, Map<String, String> seat) {
        PairSaves saves = _miniSaves;
        SwccgGameMediator game = _swccgoServer.getGameById(gameId);
        if (saves == null || game == null || game.getMiniGame() == null)
            return;
        game.getWriteLock().lock();
        try {
            game.getMiniGame().seat = seat;
            saves.headerChanged(gameId);
        } finally {
            game.getWriteLock().unlock();
        }
    }

    /** Those links of the minigames that are played now, by game. */
    public Map<String, Map<String, String>> keptSeats() {
        Map<String, Map<String, String>> seats = new LinkedHashMap<>();
        _hallDataAccessLock.readLock().lock();
        try {
            for (RunningTable table : _runningTables.values()) {
                GameSaveHeader.MiniGame record = table.getSwccgoGameMediator().getMiniGame();
                if (record != null && record.seat != null)
                    seats.put(table.getSwccgoGameMediator().getGameId(), record.seat);
            }
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
        return seats;
    }

    /** The unfinished two-player games of this player, for the hall. */
    public List<Map<String, Object>> unfinishedGames(Player player) {
        List<Map<String, Object>> games = new ArrayList<>();
        PairSaves saves = _pairSaves;
        if (saves == null || player == null)
            return games;
        for (GameSaveHeader header : saves.savesOf(player.getName())) {
            if (_swccgoServer.getGameById(header.gameId) != null)
                continue;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("gameId", header.gameId);
            row.put("opponent", PairSaves.opponentOf(header, player.getName()));
            row.put("event", header.tournamentName == null ? "Casual" : header.tournamentName);
            row.put("turn", header.turn);
            row.put("format", header.formatCode);
            row.put("canContinue", !Boolean.FALSE.equals(header.replayable));
            games.add(row);
        }
        return games;
    }

    /** Puts an unfinished game's table in the lobby. Only the original opponent can join. */
    public String putUpSavedGame(Player player, String gameId) throws HallException {
        PairSaves saves = _pairSaves;
        if (saves == null)
            throw new HallException("Saved games are not available.");
        GameSaveHeader header = saves.header(gameId);
        if (header == null || PairSaves.seatOf(header, player.getName()) == null)
            throw new HallException("That saved game is no longer here.");
        if (_swccgoServer.getGameById(gameId) != null)
            throw new HallException("That game is already on the table.");
        String opponent = PairSaves.opponentOf(header, player.getName());
        boolean canContinue = saves.canContinue(gameId);
        _hallDataAccessLock.writeLock().lock();
        try {
            for (Map.Entry<String, AwaitingTable> entry : _awaitingTables.entrySet()) {
                if (gameId.equals(entry.getValue().getContinueGameId())) {
                    String tableId = entry.getKey();
                    if (!entry.getValue().hasPlayer(player.getName())) {
                        GameSaveHeader.Seat seat = PairSaves.seatOf(header, player.getName());
                        joinTableAsPlayer(tableId, player, seat.deckName, false, null);
                    }
                    return tableId;
                }
            }
            GameSaveHeader.Seat seat = PairSaves.seatOf(header, player.getName());
            SwccgFormat format = _formatLibrary.effectiveFormat(_formatLibrary.storedSetup(header.formatCode, header.gameSetup));
            if (format == null)
                throw new HallException("This saved game's format is no longer available.");
            String tableId = new SwccgUuid().generateNewTableId();
            String event = header.tournamentName == null ? "Casual" : header.tournamentName;
            AwaitingTable table = new AwaitingTable(format, CollectionType.ALL_CARDS, null, null,
                    "Continues " + event + " vs " + opponent, true, true, HallGameTimer.DEFAULT);
            table.setContinueGameId(gameId);
            table.setOpenedBy(player.getName());
            table.addPlayer(new SwccgGameParticipant(player.getName(), seat.toDeck()));
            _awaitingTables.put(tableId, table);
            table.setRestartFromBeginning(!canContinue);
            table.invite(java.util.List.of(opponent));
            if (header.leaguePairingId != null)
                table.setLeaguePairing(header.leaguePairingId, event);
            hallChanged();
            for (Map.Entry<String, AwaitingTable> entry : _awaitingTables.entrySet())
                if (entry.getValue() == table) {
                    if (!canContinue)
                        throw new HallException("This game can't be continued from where it stopped. The cards no longer play the same way. Putting the table up starts the pairing again from the beginning.");
                    return entry.getKey();
                }
            return table.getTableId();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** Concedes an unfinished saved game. The conceding player loses and the opponent wins. */
    public void concedeSavedGame(Player player, String gameId) throws HallException {
        PairSaves saves = _pairSaves;
        if (saves == null)
            throw new HallException("Saved games are not available.");
        GameSaveHeader header = saves.header(gameId);
        if (header == null || PairSaves.seatOf(header, player.getName()) == null)
            throw new HallException("That saved game is no longer here.");
        SwccgGameMediator live = _swccgoServer.getGameById(gameId);
        if (live == null)
            live = saves.canContinue(gameId) ? resumeSavedGame(header, false) : startSavedGameAgain(header);
        live.concede(player);
    }

    /** Each game against a bot takes the server's memory until it ends. */
    private static final int MAX_GAMES_AGAINST_BOTS = 3;

    public void refuseIfAtCap(Player player) throws HallException {
        if (unfinishedFor(player) >= PairSaves.MAX_UNFINISHED)
            throw new HallException(PairSaves.CAP_MESSAGE);
    }

    /** Before a new game against a bot. */
    public void refuseIfAtBotCap(Player player) throws HallException {
        long games = _runningTables.values().stream().map(RunningTable::getSwccgoGameMediator)
                .filter(game -> game != null && !game.isFinished() && game.isPlayerStillIn(player.getName()) && game.isAgainstBotsOnly()).count();
        if (games >= MAX_GAMES_AGAINST_BOTS)
            throw new HallException("You have " + games + " games against bots open. Finish or leave one before starting another: yours are at the top of the Game Hall.");
    }

    /** Games against people that are played, saved, or waiting to go on. */
    private int unfinishedFor(Player player) {
        int count = 0;
        for (RunningTable running : _runningTables.values()) {
            SwccgGameMediator game = running.getSwccgoGameMediator();
            if (game != null && !game.isFinished() && game.isPlayerStillIn(player.getName()) && !game.isAgainstBotsOnly() && !game.isMiniGame())
                count++;
        }
        for (AwaitingTable table : _awaitingTables.values())
            if (table.getContinueGameId() != null && table.hasPlayer(player.getName()))
                count++;
        PairSaves saves = _pairSaves;
        if (saves != null) {
            for (GameSaveHeader header : saves.savesOf(player.getName())) {
                if (_swccgoServer.getGameById(header.gameId) != null)
                    continue;
                boolean waiting = false;
                for (AwaitingTable table : _awaitingTables.values())
                    if (header.gameId.equals(table.getContinueGameId()))
                        waiting = true;
                if (!waiting)
                    count++;
            }
        }
        return count;
    }

    /** A minigame goes on by itself after a restart ({@link #resumeMiniGames}) and is no unfinished game. */
    static boolean miniGameEvent(String tournamentName) {
        return tournamentName != null && java.util.Set.of("Sabacc", "Podrace", "Lightsaber Combat", "Senate Politics",
                "Asteroid Dogfight", "Never Tell Me The Odds").contains(tournamentName);
    }

    /** The server stops: saves every game for more than two players. */
    public void saveSeatGames() {
        SeatSaves saves = _seatSaves;
        if (saves != null) {
            _swccgoServer.flushSeatReplays();
            _seatSaves = null; // nothing is put back in play in a server that stops
            saves.saveAll();
        }
    }

    /**
     * Puts the saved games for more than two players back in play, as far as there is room; the rest wait for the next
     * call. Run after the start and then about once a minute, always from the same thread.
     */
    public void resumeSeatGames() {
        SeatSaves saves = _seatSaves;
        if (saves == null || _shutdown || !Multiplayer.enabled())
            return;
        saves.tick();
        for (String gameId : saves.getWaiting()) {
            GameSaveHeader header = saves.getHeader(gameId);
            if (header == null)
                continue;
            if (!header.hasPersonIn()) {
                saves.forget(gameId);
                keepStoppedSeats(header);
                continue;
            }
            int seats = header.seats.size();
            _hallDataAccessLock.writeLock().lock();
            try {
                if (countSeatsInUse() + seats > Multiplayer.getMaxSeats())
                    continue;
                _seatsLoading = seats;
            } finally {
                _hallDataAccessLock.writeLock().unlock();
            }
            SwccgGameMediator mediator = null;
            try {
                mediator = saves.load(header, BACK_AFTER_RESTART_MILLIS);
            } catch (Exception | StackOverflowError exp) {
                if (exp.getCause() instanceof java.sql.SQLException) {
                    LOG.error("Game " + gameId + " could not be read from the database; trying again later", exp);
                    _seatsLoading = 0;
                    continue;
                }
                LOG.error("Game " + gameId + " for more than two players can't go on after the restart", exp);
                captureSave(header, () -> saves.getLog(gameId), exp);
                saves.forget(gameId);
                _swccgoServer.removeGame(gameId);
                keepStoppedSeats(header);
            }
            _hallDataAccessLock.writeLock().lock();
            try {
                _seatsLoading = 0;
                if (mediator != null)
                    putSeatGameInPlay(mediator, header);
                else
                    tellGameEnded(header);
                hallChanged();
            } finally {
                _hallDataAccessLock.writeLock().unlock();
            }
        }
    }

    /** The history keeps a saved game that does not go on, with its replays so far. */
    private void keepStoppedSeats(GameSaveHeader header) {
        String format = header.formatCode, rules = null;
        try {
            GameSetup setup = _formatLibrary.storedSetup(header.formatCode, header.gameSetup);
            SwccgFormat played = _formatLibrary.effectiveFormat(setup);
            format = played.getName();
            rules = rulesSummary(setup, optionFormat(_formatLibrary, played));
        } catch (RuntimeException exp) {
            LOG.warn("The rules of the stopped game " + header.gameId + " are not known any more", exp);
        }
        _swccgoServer.keepStoppedSeats(header, format, rules);
    }

    private void putSeatGameInPlay(SwccgGameMediator mediator, GameSaveHeader header) {
        mediator.setGameRulesSummary(rulesSummary(mediator.getGameSetup(), optionFormat(_formatLibrary, mediator.getFormat())));
        ChatRoomMediator chatRoom = _swccgoServer.getGameChatRoom(mediator.getGameId());
        if (chatRoom != null)
            mediator.setChatRoom(chatRoom);
        mediator.addGameResultListener(_notifyHallListeners);
        RunningTable table = new RunningTable(mediator, mediator.getFormat().getName(), header.tournamentName, header.tableDesc, null, null);
        table.setSeatPlan(header.toSeatPlan());
        try {
            table.setStartedFrom(tableOf(mediator, header));
        } catch (HallException | RuntimeException exp) {
            LOG.warn("Game " + header.gameId + " can't be offered again when it ends", exp);
        }
        _runningTables.put(header.tableId, table);
        mediator.sendMessageToPlayers("The server was restarted. The game goes on where it was"
                + (header.seats.stream().filter(seat -> seat.bot == null).count() > 1 ? "; everyone has 5 minutes to come back before time runs again." : "."));
        mediator.resumeGame();
        if (_gameMetrics != null)
            _gameMetrics.wentOnAfterRestart(mediator);
    }

    /** The table a saved game was started from. */
    private AwaitingTable tableOf(SwccgGameMediator mediator, GameSaveHeader header) throws HallException {
        AwaitingTable table = new AwaitingTable(mediator.getFormat(), CollectionType.ALL_CARDS, null, null, header.tableDesc,
                Boolean.TRUE.equals(header.isPrivate), false, HallGameTimer.fromCode(header.timer));
        table.setGameSetup(mediator.getGameSetup());
        table.setStartingCredits(header.startingCredits);
        TableSeats seats = new TableSeats(header.toSeatPlan().getMode(), true,
                "true".equals(mediator.getGameSetup().getChosen(GameOptions.TEAM_NO_DUPLICATES)), _library);
        for (int i = 0; i < header.seats.size(); i++) {
            GameSaveHeader.Seat seat = header.seats.get(i);
            if (seat.bot != null)
                seats.seatBot(i, seat.bot, seat.toDeck());
            else
                seats.seatPerson(i, seat.playerId, seat.toDeck());
        }
        table.setSeats(header.tableId, seats);
        if (header.watchers != null)
            table.setWatchers(header.watchers);
        return table;
    }

    /**
     * "Play again" after a game for more than two players: a table with the same settings, bots and decks. Whoever asks
     * first opens it; everybody else who played sits down there, each in their old seat.
     * @return the id of the table
     */
    public String playAgain(String gameId, Player player) throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        _hallDataAccessLock.writeLock().lock();
        try {
            RunningTable game = null;
            for (RunningTable running : _runningTables.values())
                if (running.getStartedFrom() != null && running.getSwccgoGameMediator().getGameId().equals(gameId))
                    game = running;
            if (game == null)
                throw new HallException("That game is no longer here. Open a new table with Play.");
            if (!game.getSwccgoGameMediator().isFinished())
                throw new HallException("The game is still going on.");
            AwaitingTable played = game.getStartedFrom();
            int seat = game.getSeatPlan().getPlayers().indexOf(player.getName());
            if (seat < 0)
                throw new HallException("Only those who played can play again.");
            if (!Multiplayer.enabled())
                throw new HallException(Multiplayer.OFF_MESSAGE);

            String tableId = game.getAgainTableId();
            AwaitingTable table = tableId == null ? null : _awaitingTables.get(tableId);
            boolean opened = table == null;
            if (opened) {
                verifyNotExceedingMaxTables(player, true);
                tableId = new SwccgUuid().generateNewTableId();
                table = played.again(tableId, _library, isSameSideAllowed(played));
            } else if (table.hasPlayer(player.getName())) {
                return tableId;
            }
            TableSeats seats = table.getSeats();
            SwccgDeck deck = played.getSeats().get(seat).getDeck();
            int index = seats.get(seat).isOpen() ? seat : openSeatFor(seats, deck.getSide(_library));
            Object[] before = seats.save();
            if (opened) {
                seats.seatPerson(index, player.getName(), deck);
                _awaitingTables.put(tableId, table);
                game.setAgainTableId(tableId);
            } else {
                if (seats.getRemovedBy(player.getName()) != null)
                    throw new HallException(seats.getRemovedBy(player.getName()) + " removed you from this table. Choose another table, or open your own.");
                verifyNotExceedingMaxTables(player, false);
                seats.seatPerson(index, player.getName(), deck);
            }
            if (seats.isFull() && !seats.hasBot()) {
                try {
                    startMultiSeatGame(tableId, table);
                } catch (HallException | RuntimeException exp) {
                    seats.restore(before);
                    throw exp;
                }
            }
            hallChanged();
            return tableId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** What became of the wish for a rematch: the new game, or null; whether the opponent asks for one, or was here and is gone. */
    public record Rematch(String gameId, boolean opponentAsks, boolean opponentLeft) {
    }

    /** A wish counts while its page repeats it: who has left the table is not put into a game. */
    private static final long REMATCH_WISH_MILLIS = 15_000;

    /**
     * After a casual game of two people: the same game again, with the same decks, format and options, once both ask for it. The
     * page of each asks every few seconds.
     * @param wants false only looks whether the opponent asks
     */
    public Rematch rematch(String gameId, Player player, boolean wants) throws HallException {
        _hallDataAccessLock.writeLock().lock();
        try {
            RunningTable game = null;
            for (RunningTable running : _runningTables.values())
                if (running.getRematchTable() != null && running.getSwccgoGameMediator().getGameId().equals(gameId))
                    game = running;
            if (game == null || !game.getSwccgoGameMediator().isFinished() || !game.getRematchTable().hasPlayer(player.getName()))
                throw new HallException("There is no rematch for this game any more. Open a new table with Play.");
            if (game.getRematchGameId() != null)
                return new Rematch(game.getRematchGameId(), true, false);
            long now = System.currentTimeMillis();
            Map<String, Long> wishes = game.getWantRematch(), seen = game.getSeenAtEnd();
            seen.put(player.getName(), now);
            boolean opponentLeft = seen.values().stream().anyMatch(last -> last < now - REMATCH_WISH_MILLIS);
            if (wants)
                wishes.put(player.getName(), now);
            else
                wishes.remove(player.getName());
            wishes.values().removeIf(asked -> asked < now - REMATCH_WISH_MILLIS);
            boolean opponentAsks = wishes.keySet().stream().anyMatch(name -> !name.equals(player.getName()));
            if (!wants || !opponentAsks)
                return new Rematch(null, opponentAsks, opponentLeft);
            if (_shutdown)
                throw new HallException("Server is in shutdown mode. No games may be started.");
            for (String name : game.getRematchTable().getPlayerNames())
                verifyNotExceedingMaxTables(_playerDAO.getPlayer(name), false);
            AwaitingTable again = game.getRematchTable().rematch();
            createGameFromAwaitingTable(new SwccgUuid().generateNewTableId(), again);
            game.setRematchGameId(again.getStartedGameId());
            hallChanged();
            return new Rematch(again.getStartedGameId(), true, false);
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** Says in the hall that a game is over because it can't be played on after an update. */
    private void tellGameEnded(GameSaveHeader header) {
        StringBuilder people = new StringBuilder();
        for (GameSaveHeader.Seat seat : header.seats)
            if (seat.bot == null)
                people.append(people.length() == 0 ? "" : ", ").append(seat.playerId);
        try {
            _hallChat.sendMessage("System", "The game of " + people + " can't be continued. The cards no longer play the same way as when it was saved, so the record was left as it is. Please start a new one.", true);
        } catch (PrivateInformationException | ChatCommandErrorException exp) {
            // Ignore, sent as admin
        }
    }

    /** The seats of all games for more than two players in memory. Call with the hall lock held. */
    private int countSeatsInUse() {
        int inUse = _seatsLoading + _swccgoServer.countSeatsOfFinishedBigGames();
        for (RunningTable running : _runningTables.values())
            if (running.getSeatPlan() != null && !running.getSwccgoGameMediator().isFinished())
                inUse += running.getSeatPlan().getSeats().size();
        return inUse;
    }

    /** Unloads idle Play now games and deletes old saves. Run about once a minute, outside the hall lock. */
    public void tickPlayNowSaves() {
        SavedGameManager manager = getPlayNowSaveManager();
        if (manager != null)
            manager.tick();
    }

    /** Saves every Play now game (server shutdown). */
    public void savePlayNowGames() {
        SavedGameManager manager = getPlayNowSaveManager();
        if (manager != null)
            manager.shutdown();
    }

    /** An owner's saved Play now games that are not in memory, most recently played first. */
    public List<GameSaveHeader> getSavedPlayNowGames(String owner) {
        SavedGameManager manager = getPlayNowSaveManager();
        List<GameSaveHeader> result = new ArrayList<GameSaveHeader>();
        if (manager == null || owner == null)
            return result;
        for (GameSaveHeader header : manager.getSavedGames(owner)) {
            if (_playNowGames.get(header.gameId) == null)
                result.add(header);
        }
        return result;
    }

    /**
     * Puts an owner's Play now game back in play: from memory if it is still there, else from its save.
     * @return the game id, or null if the owner has no such game
     * @throws PlayNowBusyException if the Play now tables are full
     * @throws PlayNowIncompatibleException if the save can't be continued on this version (the save is deleted)
     */
    public String resumePlayNowGame(String owner, String gameId, String ip) throws HallException {
        if (_shutdown)
            throw new HallException("Server is in shutdown mode. Games can be continued after the restart.");
        PlayNowSaves saves = _playNowSaves;
        _hallDataAccessLock.writeLock().lock();
        try {
            PlayNowGames.Entry live = _playNowGames.get(gameId);
            if (live != null) {
                SwccgGameMediator mediator = _swccgoServer.getGameById(gameId);
                if (mediator != null && !mediator.isDestroyed())
                    return live.getOwner().equals(owner) ? gameId : null;
            }
            if (saves == null || !owner.equals(saves.getManager().getSavedOwner(gameId)))
                return null;
            GameSaveHeader header = saves.getManager().getSavedHeader(gameId);
            if (header == null)
                return null;
            ensurePlayNowRoom();

            SavedGameManager.LiveGame loaded;
            try {
                loaded = saves.getManager().resume(gameId);
            } catch (SavedGameManager.BusyException exp) {
                throw new PlayNowBusyException();
            } catch (GameSaveIncompatibleException exp) {
                LOG.warn("Play now game " + gameId + " can't be continued: " + exp.getMessage());
                captureSave(header, () -> saves.getManager().getSavedLog(gameId), exp);
                saves.getManager().finished(gameId);
                throw new PlayNowIncompatibleException();
            }
            if (loaded == null)
                return null;
            return putResumedGameInPlay(saves, owner, header, loaded, ip);
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** A save that can't go on is deleted; what it held is kept to find out why. */
    private void captureSave(GameSaveHeader header, java.util.function.Supplier<com.gempukku.swccgo.game.save.DecisionLog> log, Throwable failure) {
        try {
            com.gempukku.swccgo.game.capture.GameCaptures captures = _swccgoServer.getCaptures();
            com.gempukku.swccgo.game.save.DecisionLog played = captures == null ? null : log.get();
            if (played != null)
                captures.keep(new com.gempukku.swccgo.game.capture.GameTape(header, played.getEntries()),
                        com.gempukku.swccgo.game.capture.GameCapture.RESUME, failure);
        } catch (RuntimeException exp) {
            LOG.warn("The save of game " + header.gameId + " was not captured", exp);
        }
    }

    private String putResumedGameInPlay(PlayNowSaves saves, String owner, GameSaveHeader header, SavedGameManager.LiveGame loaded, String ip) {
        SaveRoot root = loaded.getRoot();
        String gameId = header.gameId;
        GameSaveHeader.Seat humanSeat = PlayNowSaves.humanSeat(header);
        GameSaveHeader.Seat botSeat = PlayNowSaves.botSeat(header);
        boolean story = header.story != null;
        PlayNowSide side = story ? PlayNowSide.LIGHT : PlayNowSide.fromDeckName(humanSeat.deckName);
        PlayNowBot bot = PlayNowBot.fromCode(botSeat.bot);
        boolean member = !GuestIdentity.isGuestId(owner);
        GameSetup savedSetup = _formatLibrary.storedSetup(header.formatCode, header.gameSetup);
        SwccgFormat format = _formatLibrary.effectiveFormat(savedSetup);

        // A table left over from before the game was unloaded
        for (Map.Entry<String, RunningTable> table : new HashMap<String, RunningTable>(_runningTables).entrySet()) {
            if (table.getValue().getSwccgoGameMediator().getGameId().equals(gameId))
                _runningTables.remove(table.getKey());
        }

        SwccgGameParticipant[] participants = new SwccgGameParticipant[]{
                new SwccgGameParticipant(humanSeat.playerId, humanSeat.toDeck()),
                new SwccgGameParticipant(botSeat.playerId, botSeat.toDeck())};
        SwccgGameMediator mediator = _swccgoServer.resumeGame(gameId, format, participants, root, true, member, true,
                300, 60 * format.getDefaultGameTimerMinutes());
        mediator.setGameSetup(savedSetup);
        mediator.restorePassing(header.passing);
        mediator.continueTape(header, loaded.getLog());
        mediator.setGameRulesSummary(rulesSummary(savedSetup, _formatLibrary.getFormat(savedSetup.getFormatCode())));
        SwccgAiController ai = root.bots().get(botSeat.playerId);
        AiRegistry.register(gameId, botSeat.playerId, ai != null ? ai : bot.newController());
        ChatRoomMediator chatRoom = _swccgoServer.getGameChatRoom(gameId);
        if (chatRoom != null)
            mediator.setChatRoom(chatRoom);

        PlayNowGames.Entry entry = new PlayNowGames.Entry(gameId, owner, humanSeat.playerId, side, bot, ip,
                !story && member && !humanSeat.playerId.equals(owner));
        _playNowGames.add(entry);
        if (story)
            followStoryGame(mediator, humanSeat.playerId, header.storyCampaign);
        else
            saves.recordFor(mediator, entry);
        mediator.setSaveHooks(saves.hooksFor(mediator, owner, null));
        mediator.addGameResultListener(saves.deleteSaveWhenOver(gameId));
        mediator.addGameResultListener(_notifyHallListeners);
        _runningTables.put(new SwccgUuid().generateNewTableId(), new RunningTable(mediator, format.getName(),
                story ? STORY_CAMPAIGN : getPlayNowTournamentName(), story ? header.tableDesc : member ? "Play now" : "Play now (guest)", null, null));
        mediator.resumeGame();
        if (_gameMetrics != null)
            _gameMetrics.resumed(mediator, member ? null : owner, header.updatedAt);
        hallChanged();
        return gameId;
    }

    /**
     * A guest signed up: their Play now games (in memory and saved) now belong to the account, and from now on
     * count on its record, marked "Started as guest".
     */
    public void adoptGuestGames(String guestId, String account) {
        if (guestId == null || account == null)
            return;
        _hallDataAccessLock.writeLock().lock();
        try {
            // The stored saves move first, in one UPDATE. If that fails it throws before anything in memory has
            // changed, so the games stay the guest's, exactly as they were.
            int turnsPlayed = _gameMetrics != null ? turnsPlayedByGuest(guestId) : 0;
            SavedGameManager manager = getPlayNowSaveManager();
            if (manager != null)
                manager.changeOwner(guestId, account);
            if (_gameMetrics != null)
                _gameMetrics.guestSignedUp(turnsPlayed);
            for (PlayNowGames.Entry entry : _playNowGames.adopt(guestId, account)) {
                SwccgGameMediator mediator = _swccgoServer.getGameById(entry.getGameId());
                if (mediator == null || mediator.isDestroyed() || mediator.isFinished())
                    continue;
                if (_gameMetrics != null)
                    _gameMetrics.becameMember(entry.getGameId());
                // The game is the account's now. If its recording can't be set up, it plays on unrecorded.
                try {
                    if (_playNowSaves != null)
                        _playNowSaves.recordFor(mediator, entry);
                    else
                        PlayNowSaves.recordWithoutSaves(_swccgoServer, _botStatsDAO, _playerDAO, mediator, entry);
                } catch (RuntimeException exp) {
                    LOG.error("Moved Play now game " + entry.getGameId() + " to " + account + ", but couldn't start recording it", exp);
                }
            }
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** Counts games, without names (docs/statistics.md). Null: nothing is counted. */
    public void setGameMetrics(com.gempukku.swccgo.metrics.GameMetrics gameMetrics) {
        _gameMetrics = gameMetrics;
    }

    /** The highest turn a guest has got to in the games they still have. */
    private int turnsPlayedByGuest(String guestId) {
        int turns = 0;
        try {
            for (PlayNowGames.Entry entry : _playNowGames.ownedBy(guestId)) {
                SwccgGameMediator mediator = _swccgoServer.getGameById(entry.getGameId());
                if (mediator != null)
                    turns = Math.max(turns, com.gempukku.swccgo.metrics.GameMetrics.turnOf(mediator));
            }
            for (GameSaveHeader saved : getSavedPlayNowGames(guestId))
                turns = Math.max(turns, (saved.turn + 1) / 2);
        } catch (RuntimeException exp) {
            LOG.warn("The turns a guest played before signing up could not be read", exp);
        }
        return turns;
    }

    /** Frees a Play now slot if needed (unloading an idle game), else refuses. Call with the hall lock held. */
    private void ensurePlayNowRoom() throws PlayNowBusyException {
        SavedGameManager manager = getPlayNowSaveManager();
        if (manager != null) {
            try {
                manager.ensureRoom();
            } catch (SavedGameManager.BusyException exp) {
                throw new PlayNowBusyException();
            }
        }
        if (countLivePlayNowGames() >= _maxPlayNowGames)
            throw new PlayNowBusyException();
    }

    private static String getPlayNowTournamentName() {
        return "Casual";
    }

    private int countLivePlayNowGames() {
        int n = 0;
        for (RunningTable table : _runningTables.values()) {
            SwccgGameMediator mediator = table.getSwccgoGameMediator();
            if (mediator != null && !mediator.isDestroyed() && !mediator.isFinished()
                    && _playNowGames.get(mediator.getGameId()) != null)
                n++;
        }
        return n;
    }

    private String normalizeAiSkill(String aiSkill) {
        if (aiSkill == null) {
            return "BEGINNER";
        }
        String normalized = aiSkill.trim().toUpperCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return "BEGINNER";
        }
        return normalized;
    }

    private String getAiPlayerIdForSkill(String aiSkill) {
        return com.gempukku.swccgo.game.BotIds.baseIdForSkill(aiSkill);
    }

    private SwccgAiController createAiForSkill(String aiSkill) {
        return createAiForSkill(aiSkill, true);
    }

    /** @param withRecords whether the bot may greet its opponent with their record against it: only in a game for two */
    private SwccgAiController createAiForSkill(String aiSkill, boolean withRecords) {
        String normalized = normalizeAiSkill(aiSkill);
        if ("ADVANCED".equals(normalized)) {
            return new AdvancedAi();
        }
        if ("RANDO".equals(normalized)) {
            RandoCalAi rando = new RandoCalAi();
            // Pass the BotStatsDAO for record lookups in welcome messages
            if (_botStatsDAO != null && withRecords) {
                rando.setBotStatsDAO(_botStatsDAO);
            }
            return rando;
        }
        return new BeginnerAi();
    }

    public void setInGameStatisticsEnabled(boolean enabled) {
        _gempSettingDAO.setInGameStatisticsEnabled(enabled);
        _inGameStatisticsEnabled = enabled;
    }

    public void setBonusAbilities(boolean enabled) {
        _gempSettingDAO.setBonusAbilitiesEnabled(enabled);
        _bonusAbilitiesEnabled = enabled;
    }

    public void setAiTablesEnabled(boolean enabled) {
        _gempSettingDAO.setAiTablesEnabled(enabled);
        _aiTablesEnabled = enabled;
    }

    /**
     * Active player names whose name starts with prefix, excluding excludeName (the caller).
     */
    public List<String> findPlayerNamesByPrefix(String prefix, int limit, String excludeName) {
        List<String> names = _playerDAO.findPlayerNamesByPrefix(prefix, limit);
        if (excludeName == null || excludeName.isEmpty()) {
            return names;
        }
        List<String> filtered = new ArrayList<String>();
        for (String name : names) {
            if (name != null && name.equalsIgnoreCase(excludeName)) {
                continue;
            }
            filtered.add(name);
        }
        return filtered;
    }

    public boolean inGameStatisticsEnabled() {
        return _inGameStatisticsEnabled;
    }

    public boolean bonusAbilitiesEnabled() {
        return _bonusAbilitiesEnabled;
    }

    public boolean aiTablesEnabled() {
        return _aiTablesEnabled;
    }

    public int removeInGameStatisticsListeners() {
        int tableCount = 0;
        for (RunningTable runningTable : _runningTables.values()) {
            SwccgGameMediator game = runningTable.getSwccgoGameMediator();
            game.removeAllInGameStatisticsListeners();
            tableCount++;
        }

        return tableCount;
    }

    private void verifyNotPlayingLeagueGame(Player player, Side side, League league) throws HallException {
        String playerId = player.getName();
        for (AwaitingTable awaitingTable : _awaitingTables.values()) {
            if (awaitingTable.getLeague() == league
                    && awaitingTable.hasPlayer(playerId)) {

                Set<SwccgGameParticipant> players = awaitingTable.getPlayers();
                for (SwccgGameParticipant awaitingTablePlayer : players) {
                    if (playerId.equals(awaitingTablePlayer.getPlayerId())) {
                        Side awaitingTablePlayerSide = awaitingTablePlayer.getDeck().getSide(_library);

                        if (awaitingTablePlayerSide == side) {
                            throw new HallException(
                                    "You can't host multiple league games on the same side of the force");
                        }
                    }
                }
            }
        }

        for (RunningTable runningTable : _runningTables.values()) {
            if (runningTable.getLeague() == league) {
                SwccgGameMediator game = runningTable.getSwccgoGameMediator();
                if (game != null && !game.isFinished() && game.isPlayerPlaying(player.getName()))
                    throw new HallException("You can't play in multiple league games at the same time");
            }
        }
    }

    /** Who sits down with others keeps them waiting while playing elsewhere, so games against people are few. Bots wait gladly. */
    private void verifyNotExceedingMaxTables(Player player, boolean forCreatingTable) throws HallException {
        final long MAX_TABLES_PER_PLAYER_FOR_CREATE = 8;
        final long MAX_TABLES_PER_PLAYER_FOR_JOIN = 2;
        int numTables = 0;

        if (forCreatingTable) {
            for (AwaitingTable awaitingTable : _awaitingTables.values()) {
                if (awaitingTable.hasPlayer(player.getName())) {
                    numTables++;
                }
            }
        }

        for (RunningTable runningTable : _runningTables.values()) {
            SwccgGameMediator game = runningTable.getSwccgoGameMediator();
            if (game != null && !game.isFinished() && game.isPlayerStillIn(player.getName())
                    && (forCreatingTable || !game.isAgainstBotsOnly())) {
                numTables++;
            }
        }

        if (forCreatingTable) {
            if (numTables >= MAX_TABLES_PER_PLAYER_FOR_CREATE) {
                throw new HallException(
                        "You have " + numTables + " tables and games open, which is as many as one player can have. Leave one of them first: they are at the top of the Game Hall.");
            }
        } else {
            if (numTables >= MAX_TABLES_PER_PLAYER_FOR_JOIN) {
                throw new HallException(
                        "You are in " + numTables + " games against other players, which is as many as one player can have at a time. Finish or leave one of them first: they are at the top of the Game Hall. Games against bots don't count.");
            }
        }
    }

    public boolean joinQueue(String queueId, Player player, String deckName, boolean sampleDeck, Player librarian)
            throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");

        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");

        _hallDataAccessLock.writeLock().lock();
        try {
            TournamentQueue tournamentQueue = _tournamentQueues.get(queueId);
            if (tournamentQueue == null)
                throw new HallException(
                        "Tournament queue already finished accepting players, try again in a few seconds");
            if (tournamentQueue.isPlayerSignedUp(player.getName()))
                throw new HallException("You have already joined that queue");

            SwccgDeck swccgDeck = null;
            if (tournamentQueue.isRequiresDeck())
                swccgDeck = validateUserAndDeck(_formatLibrary.getFormat(tournamentQueue.getFormat()), player, deckName,
                        tournamentQueue.getCollectionType(), sampleDeck, librarian);

            if (tournamentQueue.isPlayerMade() && tournamentQueue.isRequiresDeck())
                throw new HallException("This tournament needs both a Light Side and a Dark Side deck");

            if (tournamentQueue.isPlayerMade())
                tournamentQueue.joinPlayer(_collectionsManager, player, null, null);
            else
                tournamentQueue.joinPlayer(_collectionsManager, player, swccgDeck);

            hallChanged();

            return true;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public boolean joinPlayerMadeQueue(String queueId, Player player, String lightDeckName, boolean lightSample,
            String darkDeckName, boolean darkSample, Player lightLibrarian, Player darkLibrarian) throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");

        _hallDataAccessLock.writeLock().lock();
        try {
            TournamentQueue tournamentQueue = _tournamentQueues.get(queueId);
            if (tournamentQueue == null)
                throw new HallException(
                        "Tournament queue already finished accepting players, try again in a few seconds");
            if (!tournamentQueue.isPlayerMade())
                throw new HallException("This queue does not take two decks");
            if (tournamentQueue.isPlayerSignedUp(player.getName()))
                throw new HallException("You have already joined that queue");
            if (!tournamentQueue.isJoinable())
                throw new HallException("That tournament is no longer accepting players");

            if (!tournamentQueue.isRequiresDeck()) {
                tournamentQueue.joinPlayer(_collectionsManager, player, null, null);
                hallChanged();
                return true;
            }

            // #116/#222: the event's own setup (deck rules, custom card pool), the same snapshot every round uses
            SwccgFormat format = eventFormat(tournamentQueue.getFormat(), tournamentQueue.getGameSetup(_formatLibrary));
            SwccgDeck lightDeck = validateUserAndDeck(format, player, lightDeckName,
                    tournamentQueue.getCollectionType(), lightSample, lightLibrarian);
            SwccgDeck darkDeck = validateUserAndDeck(format, player, darkDeckName,
                    tournamentQueue.getCollectionType(), darkSample, darkLibrarian);
            if (lightDeck.getSide(_library) != Side.LIGHT)
                throw new HallException("Your Light Side selection must be a Light Side deck");
            if (darkDeck.getSide(_library) != Side.DARK)
                throw new HallException("Your Dark Side selection must be a Dark Side deck");

            tournamentQueue.joinPlayer(_collectionsManager, player, lightDeck, darkDeck);
            hallChanged();
            return true;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** Authoritative setup for deck pickers; participants cannot substitute their own event/table rules. */
    public GameSetup getDeckPickerSetup(String tableId, String eventId) {
        _hallDataAccessLock.readLock().lock();
        try {
            if (tableId != null) {
                AwaitingTable table = _awaitingTables.get(tableId);
                return table != null ? table.getGameSetup() : null;
            }
            TournamentQueue queue = _tournamentQueues.get(eventId);
            if (queue != null)
                return queue.getGameSetup(_formatLibrary);
            Tournament tournament = _runningTournaments.get(eventId);
            return tournament != null ? tournament.getGameSetup(_formatLibrary) : null;
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    private String rulesSummary(GameSetup setup, SwccgFormat format) {
        return setup.summaryJson(format, _formatLibrary.describePool(setup));
    }

    /**
     * All the rules of a table or an event, as in the game itself and its replay ({@link GameSetup#summaryJson}). For a
     * game that has started it is the summary made at its start, whatever changed since. Null when there is no such one.
     */
    public String getRulesSummary(String tableId, String eventId) {
        _hallDataAccessLock.readLock().lock();
        try {
            RunningTable running = tableId != null ? _runningTables.get(tableId) : null;
            if (running != null)
                return running.getSwccgoGameMediator().getGameRulesSummary();
            GameSetup setup = getDeckPickerSetup(tableId, eventId);
            SwccgFormat format = setup != null ? _formatLibrary.getFormat(setup.getFormatCode()) : null;
            return format != null ? rulesSummary(setup, format) : null;
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    /**
     * The public rules summary of a player-made event's card pool (#222), for a waiting queue (before a player joins)
     * or a running tournament: the setup's chips first, then one line per set list, allow and ban. It is read from the
     * event's saved setup, so it stays the same for every round and does not depend on the organizer still being here.
     * Returns {@code null} for an unknown event.
     */
    public List<String> getEventRulesSummary(String eventId) {
        _hallDataAccessLock.readLock().lock();
        try {
            GameSetup setup = null;
            String formatCode = null;
            TournamentQueue queue = _tournamentQueues.get(eventId);
            if (queue != null) {
                setup = queue.getGameSetup(_formatLibrary);
                formatCode = queue.getFormat();
            } else {
                Tournament tournament = _runningTournaments.get(eventId);
                if (tournament == null)
                    return null;
                setup = tournament.getGameSetup(_formatLibrary);
                formatCode = tournament.getFormat();
            }
            List<String> lines = new ArrayList<>();
            SwccgFormat format = eventFormat(formatCode, setup);
            lines.add("Format: " + (format != null ? format.getName() : formatCode));
            String chips = setupChips(setup);
            if (!chips.isEmpty())
                lines.add("Options: " + chips);
            if (format != null) {
                var preset = com.gempukku.swccgo.game.setup.GameRulePresets.matching(setup, format);
                if (preset != null)
                    lines.add(preset.label() + ": " + com.gempukku.swccgo.game.setup.GameRulePresets.LIMITATION);
            }
            lines.addAll(_formatLibrary.describePool(setup));
            return lines;
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    public void startPlayerMadeQueue(String queueId, Player player) throws HallException {
        _hallDataAccessLock.writeLock().lock();
        try {
            TournamentQueue tournamentQueue = _tournamentQueues.get(queueId);
            if (tournamentQueue == null)
                throw new HallException("That tournament is no longer waiting for players");
            if (!tournamentQueue.isStartable(player.getName()))
                throw new HallException("Only the host can start, and at least 2 players must be signed up");
            tournamentQueue.requestStart(player.getName());
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public void confirmPlayerMadeReady(String queueId, Player player) throws HallException {
        _hallDataAccessLock.writeLock().lock();
        try {
            TournamentQueue tournamentQueue = _tournamentQueues.get(queueId);
            if (tournamentQueue == null)
                throw new HallException("That tournament is no longer waiting for players");
            tournamentQueue.confirmReady(player.getName());
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public void cancelPlayerMadeQueue(String queueId, Player player) throws HallException {
        _hallDataAccessLock.writeLock().lock();
        try {
            TournamentQueue tournamentQueue = _tournamentQueues.get(queueId);
            if (tournamentQueue == null)
                throw new HallException("That tournament is no longer waiting for players");
            if (!tournamentQueue.canCancel(player.getName()))
                throw new HallException("Only the host can cancel a waiting tournament");
            tournamentQueue.cancel(player.getName());
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public void lockTournamentDecks(String tournamentId, Player player, String lightDeckName, boolean lightSample,
            String darkDeckName, boolean darkSample, Player lightLibrarian, Player darkLibrarian) throws HallException {
        _hallDataAccessLock.writeLock().lock();
        try {
            Tournament tournament = _runningTournaments.get(tournamentId);
            if (!(tournament instanceof PlayerConstructedTournament))
                throw new HallException("That tournament is not accepting decks");
            PlayerConstructedTournament constructed = (PlayerConstructedTournament) tournament;
            if (constructed.getTournamentStage() != Tournament.Stage.DECK_BUILDING)
                throw new HallException("Deck building is not open for that tournament");
            if (!constructed.isPlayerInCompetition(player.getName()))
                throw new HallException("You are not in that tournament");
            SwccgFormat format = _formatLibrary.getFormat(constructed.getFormat());
            SwccgDeck lightDeck = validateUserAndDeck(format, player, lightDeckName,
                    constructed.getCollectionType(), lightSample, lightLibrarian);
            SwccgDeck darkDeck = validateUserAndDeck(format, player, darkDeckName,
                    constructed.getCollectionType(), darkSample, darkLibrarian);
            if (lightDeck.getSide(_library) != Side.LIGHT)
                throw new HallException("Your Light Side selection must be a Light Side deck");
            if (darkDeck.getSide(_library) != Side.DARK)
                throw new HallException("Your Dark Side selection must be a Dark Side deck");
            constructed.lockDecks(player.getName(), lightDeck, darkDeck);
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public CollectionType getTournamentCollectionType(String code) {
        return _tournamentCollections.get(code);
    }

    public String getTournamentSoloDraftType(String code) {
        return _tournamentCollections.getSoloDraftType(code);
    }

    public List<CollectionType> getTournamentCollectionsForPlayer(String playerName) {
        return _tournamentCollections.collectionsForPlayer(playerName);
    }

    public void createPlayerMadeQueue(Player host, String titlePrefix, String formatCode, String pairing,
            int totalGames, int maxPlayers, int readyCheckSeconds, boolean privateEvent,
            String lightDeckName, boolean lightSample, String darkDeckName, boolean darkSample,
            Player lightLibrarian, Player darkLibrarian) throws HallException {
        createPlayerMadeQueue(host, titlePrefix, formatCode, pairing, totalGames, maxPlayers, readyCheckSeconds,
                privateEvent, lightDeckName, lightSample, darkDeckName, darkSample, lightLibrarian, darkLibrarian,
                TournamentProduct.TYPE_CONSTRUCTED, null, null, 0);
    }

    public void createPlayerMadeQueue(Player host, String titlePrefix, String formatCode, String pairing,
            int totalGames, int maxPlayers, int readyCheckSeconds, boolean privateEvent,
            String lightDeckName, boolean lightSample, String darkDeckName, boolean darkSample,
            Player lightLibrarian, Player darkLibrarian, String eventType, String draftMode,
            String productCode, int packCount) throws HallException {
        createPlayerMadeQueue(host, titlePrefix, formatCode, pairing, totalGames, maxPlayers, readyCheckSeconds,
                privateEvent, lightDeckName, lightSample, darkDeckName, darkSample, lightLibrarian, darkLibrarian,
                eventType, draftMode, productCode, packCount, null);
    }

    /** @param gameOptions the options chosen at setup (#119), option id to value; null or empty for the defaults */
    public void createPlayerMadeQueue(Player host, String titlePrefix, String formatCode, String pairing,
            int totalGames, int maxPlayers, int readyCheckSeconds, boolean privateEvent,
            String lightDeckName, boolean lightSample, String darkDeckName, boolean darkSample,
            Player lightLibrarian, Player darkLibrarian, String eventType, String draftMode,
            String productCode, int packCount, Map<String, String> gameOptions) throws HallException {
        createPlayerMadeQueue(host, titlePrefix, formatCode, pairing, totalGames, maxPlayers, readyCheckSeconds,
                privateEvent, lightDeckName, lightSample, darkDeckName, darkSample, lightLibrarian, darkLibrarian,
                eventType, draftMode, productCode, packCount, gameOptions, CardPool.NONE);
    }

    /**
     * @param gameOptions the options chosen at setup (#119), option id to value; null or empty for the defaults
     * @param cardPool    the event's custom card pool (#222), or {@link CardPool#NONE} (or null) for the format's own.
     *                    It is checked in full before anything is created, and is fixed once the tournament is open.
     */
    public void createPlayerMadeQueue(Player host, String titlePrefix, String formatCode, String pairing,
            int totalGames, int maxPlayers, int readyCheckSeconds, boolean privateEvent,
            String lightDeckName, boolean lightSample, String darkDeckName, boolean darkSample,
            Player lightLibrarian, Player darkLibrarian, String eventType, String draftMode,
            String productCode, int packCount, Map<String, String> gameOptions, CardPool cardPool) throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        if (host == null)
            throw new HallException("You must be logged in to host a tournament");

        String type = TournamentProduct.normalizeType(eventType);
        if (type == null)
            throw new HallException("Choose Constructed, Sealed, Draft, or Cube");
        // #90: the deck size chosen at setup rides on the format code (<format>@<size>); keep it across the product lookup
        Integer chosenDeckSize;
        try {
            chosenDeckSize = DeckSize.chosenSize(formatCode);
        } catch (IllegalArgumentException exp) {
            throw new HallException(exp.getMessage());
        }
        if (chosenDeckSize != null && (chosenDeckSize < DeckSize.HARD_MIN || chosenDeckSize > DeckSize.HARD_MAX))
            throw new HallException("Deck size must be a whole number from " + DeckSize.HARD_MIN + " to " + DeckSize.HARD_MAX);
        formatCode = DeckSize.baseCode(formatCode);
        productCode = DeckSize.baseCode(productCode);
        String mode = TournamentProduct.normalizeMode(draftMode);
        TournamentProduct product = null;
        if (TournamentProduct.isLimitedType(type)) {
            product = TournamentProduct.get(productCode != null ? productCode : formatCode);
            if (product == null || !type.equals(product.getKind()))
                throw new HallException("Choose a " + type + " format");
            formatCode = product.getFormatCode();
            if (TournamentProduct.TYPE_CUBE.equals(type) && TournamentProduct.MODE_LIVE.equals(mode)
                    && maxPlayers > product.getLiveMaxPlayers())
                maxPlayers = product.getLiveMaxPlayers();
        }

        SwccgFormat baseFormat = _formatLibrary.getHallFormat(formatCode);
        if (baseFormat == null)
            baseFormat = _formatLibrary.getFormat(formatCode);
        if (baseFormat == null)
            throw new HallException("This format is not supported: " + formatCode);
        // #119: the event's game setup. Limited events play their product as it is; a deck size on the format code
        // (older clients) counts as the deck size option.
        Map<String, String> raw = new LinkedHashMap<>();
        if (product == null && gameOptions != null)
            raw.putAll(gameOptions);
        if (chosenDeckSize != null && (raw.get(GameOptions.DECK_SIZE) == null || raw.get(GameOptions.DECK_SIZE).isBlank()))
            raw.put(GameOptions.DECK_SIZE, String.valueOf(chosenDeckSize));
        GameSetup eventSetup;
        try {
            SwccgFormat setupBase = _formatLibrary.getFormat(baseFormat.getBaseCode());
            eventSetup = GameSetup.of(setupBase != null ? setupBase : baseFormat, raw, GameOption.Scope.TOURNAMENT);
            // #222: a custom card pool is checked whole before the event exists; a bad exception creates nothing
            if (cardPool != null && !cardPool.isNone()) {
                if (product != null)
                    throw new IllegalArgumentException("A custom card pool is only for Constructed tournaments");
                _formatLibrary.checkPool(setupBase != null ? setupBase : baseFormat, cardPool);
                eventSetup = eventSetup.withPool(cardPool);
            }
        } catch (IllegalArgumentException exp) {
            throw new HallException(exp.getMessage());
        }
        SwccgFormat format = _formatLibrary.effectiveFormat(eventSetup);
        if (format == null)
            throw new HallException("This format is not supported: " + formatCode);
        if (format.isPlaytesting()
                && !(host.hasType(Player.Type.ADMIN) || host.hasType(Player.Type.PLAYTESTER)))
            throw new HallException("You are not allowed to host a playtesting format");
        if (TournamentProduct.TYPE_CONSTRUCTED.equals(type) && format.hasJpSealedRule())
            throw new HallException("Sealed formats are not available for Constructed tournaments");

        if (!PlayerMadeQueue.PAIRING_SWISS.equals(pairing) && !PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(pairing))
            throw new HallException("Choose Swiss or Single Elimination Match Play");

        _hallDataAccessLock.writeLock().lock();
        try {
            String queueId = "ptq-" + new SwccgUuid().generateNewTableId();
            String typeLabel = product != null ? product.getDisplayName() : ("Constructed - " + format.getName());
            String displayName = buildPlayerMadeTournamentName(titlePrefix, pairing, typeLabel);
            int games = PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(pairing) ? 2
                    : ConstructedPairing.clampTotalGames(totalGames);
            CollectionType collectionType = CollectionType.ALL_CARDS;
            if (product != null)
                collectionType = new CollectionType(queueId, product.getDisplayName());
            PlayerMadeQueue queue = new PlayerMadeQueue(queueId, displayName, host.getName(), format.getCode(),
                    pairing, games, maxPlayers, readyCheckSeconds, privateEvent,
                    _tournamentPrizeSchemeRegistry.getTournamentPrizes("none"), type, mode, product, packCount,
                    collectionType, _sealedLeagueProduct, _packStorage, _soloDraftDefinitions, _tournamentCollections);
            queue.setGameSetup(eventSetup);
            if (product == null) {
                SwccgDeck lightDeck = validateUserAndDeck(format, host, lightDeckName, _allCardsCollectionType,
                        lightSample, lightLibrarian);
                SwccgDeck darkDeck = validateUserAndDeck(format, host, darkDeckName, _allCardsCollectionType,
                        darkSample, darkLibrarian);
                if (lightDeck.getSide(_library) != Side.LIGHT)
                    throw new HallException("Your Light Side selection must be a Light Side deck");
                if (darkDeck.getSide(_library) != Side.DARK)
                    throw new HallException("Your Dark Side selection must be a Dark Side deck");
                queue.joinPlayer(_collectionsManager, host, lightDeck, darkDeck);
            } else {
                _tournamentCollections.register(collectionType, java.util.Collections.singletonList(host.getName()),
                        product.isJsonCube() ? product.getCubeDraftType() : null);
                queue.joinPlayer(_collectionsManager, host, null, null);
            }
            _tournamentQueues.put(queueId, queue);
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    private static String buildPlayerMadeTournamentName(String titlePrefix, String pairing, String formatName) {
        String kind = PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(pairing)
                ? "Match Play Tournament" : "Swiss Tournament";
        String base = kind + " - " + formatName;
        if (titlePrefix == null)
            return base;
        String prefix = titlePrefix.trim();
        if (prefix.isEmpty())
            return base;
        if (prefix.endsWith(":"))
            return prefix + " " + base;
        return prefix + ": " + base;
    }

    /**
     * @return If table joined, otherwise <code>false</code> (if the user already is
     *         sitting at a table or playing).
     */
    public boolean joinTableAsPlayer(String tableId, Player player, String deckName, boolean sampleDeck,
            Player librarian) throws HallException {
        return joinTableAsPlayer(tableId, player, deckName, sampleDeck, librarian, null);
    }

    /**
     * @param seatNumber the seat to take, from 1, at a table for more than two players; null for the first open seat
     *                   that takes the deck. A player who already sits there moves (and keeps their deck when
     *                   {@code deckName} is empty). A table for two ignores it.
     */
    public boolean joinTableAsPlayer(String tableId, Player player, String deckName, boolean sampleDeck,
            Player librarian, Integer seatNumber) throws HallException {
        return joinTableAsPlayer(tableId, player, deckName, sampleDeck, librarian, seatNumber, false);
    }

    /** Joins with the deck that the table has for the other side (see {@link #createTableWithDecks}). */
    public void joinTableWithOfferedDeck(String tableId, Player player) throws HallException {
        joinTableAsPlayer(tableId, player, null, false, null, null, true);
    }

    private boolean joinTableAsPlayer(String tableId, Player player, String deckName, boolean sampleDeck,
            Player librarian, Integer seatNumber, boolean offered) throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");

        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");

        _hallDataAccessLock.writeLock().lock();
        try {
            AwaitingTable awaitingTable = _awaitingTables.get(tableId);
            if (awaitingTable == null)
                throw new HallException("Table is already taken or was removed");

            if (offered && awaitingTable.getOfferedDeck() == null)
                throw new HallException("This table has no deck for you. Choose one of yours.");

            if (awaitingTable.getSeats() != null) {
                takeSeat(tableId, awaitingTable, player, deckName, sampleDeck, librarian, seatNumber);
                return true;
            }

            if (awaitingTable.hasPlayer(player.getName()))
                throw new HallException("You can't play against yourself");

            if (awaitingTable.hasPlayer("DarkTest1") && !"LightTest1".equals(player.getName()))
                throw new HallException("You are not allowed to play against DarkTest1");

            if (awaitingTable.hasPlayer("LightTest1") && !"DarkTest1".equals(player.getName()))
                throw new HallException("You are not allowed to play against LightTest1");

            if (awaitingTable.getLeague() != null
                    && !_leagueService.isPlayerInLeague(awaitingTable.getLeague(), player))
                throw new HallException("You're not in that league");

            verifyInvited(awaitingTable, player);

            verifyNotExceedingMaxTables(player, false);
            if (awaitingTable.getContinueGameId() != null) {
                PairSaves saves = _pairSaves;
                GameSaveHeader header = saves == null ? null : saves.header(awaitingTable.getContinueGameId());
                if (header == null || PairSaves.seatOf(header, player.getName()) == null)
                    throw new HallException("Only the other player of this saved game can join it.");
            } else {
                refuseIfAtCap(player);
            }

            SwccgDeck savedDeck = null;
            if (awaitingTable.getContinueGameId() != null) {
                PairSaves saves = _pairSaves;
                GameSaveHeader header = saves == null ? null : saves.header(awaitingTable.getContinueGameId());
                GameSaveHeader.Seat seat = header == null ? null : PairSaves.seatOf(header, player.getName());
                if (seat != null)
                    savedDeck = seat.toDeck();
            }
            SwccgDeck swccgDeck = validateUserAndDeck(awaitingTable.getSwccgoFormat(), player, deckName,
                    awaitingTable.getCollectionType(), sampleDeck, librarian, player,
                    savedDeck != null ? savedDeck : (offered ? awaitingTable.getOfferedDeck() : null));

            // Lock-in league: replace deck with locked version if one exists
            if (awaitingTable.getLeague() != null) {
                swccgDeck = applyDeckLockIn(awaitingTable.getLeague(), player.getName(), swccgDeck);
            }

            joinTableInternal(tableId, player.getName(), awaitingTable, swccgDeck);

            hallChanged();

            return true;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    // ---- tables for more than two players (docs/multiplayer.md) ----

    /** Seats a player at a table for more than two, or moves them. A table with only people starts once it is full. */
    private void takeSeat(String tableId, AwaitingTable table, Player player, String deckName, boolean sampleDeck,
            Player librarian, Integer seatNumber) throws HallException {
        TableSeats seats = table.getSeats();
        int own = seats.indexOf(player.getName());
        if (own < 0) {
            if (seats.getRemovedBy(player.getName()) != null)
                throw new HallException(seats.getRemovedBy(player.getName()) + " removed you from this table. Choose another table, or open your own.");
            verifyInvited(table, player);
            if (seats.isFull())
                throw new HallException("Every seat at this table is taken.");
            verifyNotExceedingMaxTables(player, false);
        }
        SwccgDeck deck = own >= 0 && (deckName == null || deckName.isEmpty())
                ? seats.get(own).getDeck()
                : validateUserAndDeck(table.getSwccgoFormat(), player, deckName, table.getCollectionType(), sampleDeck, librarian);
        int index = seatNumber != null ? seatNumber - 1 : own >= 0 ? own : openSeatFor(seats, deck.getSide(_library));

        Object[] before = seats.save();
        seats.seatPerson(index, player.getName(), deck);
        if (seats.isFull() && !seats.hasBot()) {
            try {
                startMultiSeatGame(tableId, table);
            } catch (HallException | RuntimeException exp) {
                seats.restore(before);
                throw exp;
            }
        }
        hallChanged();
    }

    /** Puts a bot in an open seat, or replaces the bot in it. Only the host may. */
    public void addBotToSeat(String tableId, Player host, int seatNumber, String aiSkill, String deckName, boolean sampleDeck,
            Player librarian) throws HallException {
        _hallDataAccessLock.writeLock().lock();
        try {
            AwaitingTable table = hostedTable(tableId, host);
            if (deckName == null || deckName.isEmpty())
                throw new HallException("AI deck must be selected");
            // as at a table for two: the deck is the host's or the library's, playtesting access is the host's
            SwccgDeck deck = validateUserAndDeck(table.getSwccgoFormat(), sampleDeck ? librarian : host, deckName,
                    table.getCollectionType(), sampleDeck, librarian, host, null);
            table.getSeats().seatBot(seatNumber - 1, aiSkill, deck);
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** Takes a bot out of its seat. Only the host may. */
    public void removeBotFromSeat(String tableId, Player host, int seatNumber) throws HallException {
        _hallDataAccessLock.writeLock().lock();
        try {
            hostedTable(tableId, host).getSeats().removeBot(seatNumber - 1);
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** Takes a person out of their seat; the hall page tells them who did. They can't join this table again. Only the host may. */
    public void removePersonFromSeat(String tableId, Player host, int seatNumber) throws HallException {
        _hallDataAccessLock.writeLock().lock();
        try {
            hostedTable(tableId, host).getSeats().removePersonForHost(seatNumber - 1);
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /**
     * The host's Start button, for a full table with a bot at it. (A table with only people starts by itself.)
     * @return the game id
     */
    public String startTable(String tableId, Player host) throws HallException {
        if (_shutdown)
            throw new HallException(
                    "Server is in shutdown mode. No games may be started. Server will be restarted after all games have finished.");
        if (!_operational)
            throw new HallException("Server is not yet in operational mode. Games may not be started yet.");
        _hallDataAccessLock.writeLock().lock();
        try {
            AwaitingTable table = hostedTable(tableId, host);
            int open = table.getSeats().size() - table.getSeats().countTaken();
            if (open > 0)
                throw new HallException(open == 1 ? "One seat is still open." : open + " seats are still open.");
            String gameId = startMultiSeatGame(tableId, table);
            hallChanged();
            return gameId;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** A waiting table for more than two players that this player hosts. Call with the hall lock held. */
    private AwaitingTable hostedTable(String tableId, Player host) throws HallException {
        AwaitingTable table = _awaitingTables.get(tableId);
        if (table == null)
            throw new HallException("Table is already taken or was removed");
        if (table.getSeats() == null)
            throw new HallException("This table is for two players.");
        if (!table.getSeats().isHost(host.getName()))
            throw new HallException("Only the host of the table can do that.");
        return table;
    }

    private static int openSeatFor(TableSeats seats, Side side) throws HallException {
        int index = seats.firstOpenFor(side);
        if (index < 0)
            throw new HallException(side == null ? "Choose a deck that is all Dark Side or all Light Side."
                    : "No open seat at this table takes a " + side.getHumanReadable() + " Side deck.");
        return index;
    }

    /** Only those invited may join an invite-only table, whoever else they are. */
    private static void verifyInvited(AwaitingTable table, Player player) throws HallException {
        if (table.isInviteOnly() && !table.isInvitee(player.getName()))
            throw new HallException("This table is invite-only, and you are not invited.");
    }

    /** Invites more players to an invite-only table, until its game starts. Only its host may. */
    public void invitePlayers(String tableId, Player host, String names) throws HallException {
        _hallDataAccessLock.writeLock().lock();
        try {
            AwaitingTable table = _awaitingTables.get(tableId);
            if (table == null)
                throw new HallException("Table is already taken or was removed");
            if (!isHost(table, host.getName()))
                throw new HallException("Only the host of the table can do that.");
            if (!table.isInviteOnly())
                throw new HallException("Anyone can join this table already.");
            List<String> more = findPlayers(host, names, "invite");
            Set<String> all = new HashSet<String>(table.getInvitees());
            all.addAll(more);
            if (all.size() > MAX_NAMES)
                throw new HallException("You can invite at most " + MAX_NAMES + " players.");
            table.invite(more);
            hallChanged();
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    private static boolean isHost(AwaitingTable table, String playerName) {
        return table.getSeats() != null ? table.getSeats().isHost(playerName) : table.hasPlayer(playerName);
    }

    /** How many players a host may name to join, and how many to watch. */
    private static final int MAX_NAMES = 20;
    private static final int MAX_TABLE_DESC = 60;

    /**
     * The players a host names ("Leia, Han Solo"; a name never holds a comma), as they are registered.
     * @param what "invite" or "let watch", for the messages
     */
    private List<String> findPlayers(Player host, String names, String what) throws HallException {
        List<String> invitees = new ArrayList<String>();
        for (String part : (names == null ? "" : names).split(",")) {
            String name = part.trim();
            if (name.isEmpty())
                continue;
            if (name.equalsIgnoreCase(host.getName()))
                throw new HallException("You cannot " + (what.equals("invite") ? "invite yourself" : "name yourself: you see your game anyway") + "; name another player.");
            Player invitee = _playerDAO.getPlayer(name);
            if (invitee == null)
                throw new HallException("There is no player named '" + name + "'");
            if (!invitees.contains(invitee.getName()))
                invitees.add(invitee.getName());
        }
        if (invitees.isEmpty())
            throw new HallException("Name at least one player to " + what + ".");
        if (invitees.size() > MAX_NAMES)
            throw new HallException("You can " + what + " at most " + MAX_NAMES + " players.");
        return invitees;
    }

    private boolean isSameSideAllowed(AwaitingTable table) {
        SwccgFormat base = _formatLibrary.getFormat(table.getSwccgoFormat().getBaseCode());
        return "true".equals(table.getGameSetup().get(GameOptions.SAME_SIDE, base != null ? base : table.getSwccgoFormat()));
    }

    /**
     * Starts the game of a full table for more than two players, with the same clocks, spectators and chat as a casual
     * table for two. Results are not recorded (docs/multiplayer.md). Call with the hall lock held.
     * @return the game id
     */
    private String startMultiSeatGame(String tableId, AwaitingTable table) throws HallException {
        int seats = table.getSeats().size();
        if (countSeatsInUse() + seats > Multiplayer.getMaxSeats())
            throw new HallException("The server has no room for another game for " + seats + " players right now. Your table stays open: try again when a big game ends.");
        SeatPlan plan = table.getSeats().toPlan();
        List<SwccgGameParticipant> participants = table.getSeats().getParticipants();
        String tournamentName = getTournamentName(table);
        HallGameTimer timer = table.getGameTimer() != null ? table.getGameTimer() : HallGameTimer.DEFAULT;

        SwccgGameMediator mediator = createMultiSeatMediator(plan, participants.toArray(new SwccgGameParticipant[0]),
                table.getSwccgoFormat(), tournamentName, table.isPrivate(), timer);
        _swccgoServer.setWatchers(mediator, table.getWatchers());

        String gameId = mediator.getGameId();
        try {
            for (Map.Entry<String, String> bot : table.getSeats().getBots().entrySet())
                AiRegistry.register(gameId, bot.getKey(), createAiForSkill(bot.getValue(), false));
            ChatRoomMediator chatRoom = _swccgoServer.getGameChatRoom(gameId);
            if (chatRoom != null)
                mediator.setChatRoom(chatRoom);
            SeatSaves saves = _seatSaves;
            if (saves != null) {
                saves.saveFrom(mediator, tableId, table, tournamentName, timer);
                mediator.sendMessageToPlayers("This game is saved as you play. It goes on after a restart of the server.");
            }
            startCreatedGame(mediator, tableId, table.getSwccgoFormat(), tournamentName, table.getTableDesc(),
                    null, null, plan, created -> {
                        created.getGameState().setStartingCredits(table.getStartingCredits());
                        created.setGameSetup(table.getGameSetup());
                    });
        } catch (RuntimeException exp) {
            // nothing of the game stays behind, and the table waits on
            LOG.error("A game for " + plan.getPlayers() + " could not be started", exp);
            _runningTables.remove(tableId);
            _swccgoServer.removeGame(gameId);
            if (_seatSaves != null)
                _seatSaves.forget(gameId);
            throw new HallException("The game could not be started because of an error. Please report it.");
        }
        table.setStartedGameId(gameId);
        _runningTables.get(tableId).setStartedFrom(table);
        _awaitingTables.remove(tableId);
        removeWaitingTablesWithPlayers(new LinkedHashSet<SwccgGameParticipant>(participants));
        return gameId;
    }

    /**
     * Creates, but does not start, a game with these seats and puts it in the server's list of games. Leaves out what
     * docs/multiplayer.md says a first version leaves out: no history or replay, no statistics, no bonus abilities, no
     * achievements and no saves. (Leagues and tournaments never make such a table.)
     * @param participants one per seat, in the plan's order
     */
    SwccgGameMediator createMultiSeatMediator(SeatPlan plan, SwccgGameParticipant[] participants, SwccgFormat format,
            String tournamentName, boolean isPrivate, HallGameTimer timer) throws HallException {
        if (!Multiplayer.enabled())
            throw new HallException(Multiplayer.OFF_MESSAGE);
        return _swccgoServer.createGameForSeats(plan, format, tournamentName, participants, isPrivate,
                timer.getDecisionTimeoutSeconds(), timer.getBankSeconds());
    }

    /**
     * What the hall page is told about the seats of a waiting table for more than two players, as this viewer sees them:
     * <pre>{"mode","label","teams","total","taken","host","youAreHost","yourSeat","removedBy","noDuplicates","rules","canStart",
     *  "seats":[{"seat","team","state":"open|person|bot","needs","usual","name","deckSide","skill","deck"}]}</pre>
     * Seats and teams count from 1; {@code team} is 0 where every player is alone. A deck's name is only told to its
     * player, and a bot's to the host. {@code rules}: {@link GameOptions#getTableRules}.
     */
    private String seatsJson(TableSeats seats, String viewer, String rules) {
        SeatPlan.Mode mode = seats.getMode();
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("mode", mode.getId());
        root.put("label", mode.getLabel());
        root.put("teams", mode.isTeams());
        root.put("total", seats.size());
        root.put("taken", seats.countTaken());
        root.put("host", seats.getHost());
        root.put("youAreHost", seats.isHost(viewer));
        root.put("yourSeat", seats.indexOf(viewer) + 1);
        if (seats.getRemovedBy(viewer) != null)
            root.put("removedBy", seats.getRemovedBy(viewer));
        root.put("noDuplicates", seats.isNoDuplicates());
        root.put("rules", rules);
        root.put("canStart", seats.isHost(viewer) && seats.isFull());
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < seats.size(); i++) {
            TableSeats.Seat seat = seats.get(i);
            Map<String, Object> out = new LinkedHashMap<String, Object>();
            out.put("seat", i + 1);
            out.put("team", mode.isTeams() ? mode.teamOf(i) + 1 : 0);
            out.put("state", seat.isOpen() ? "open" : seat.isBot() ? "bot" : "person");
            if (seats.getRequiredSide(i) != null)
                out.put("needs", seats.getRequiredSide(i).name());
            if (seats.getUsualSide(i) != null)
                out.put("usual", seats.getUsualSide(i).name());
            if (!seat.isOpen()) {
                out.put("name", seat.getPlayerId());
                out.put("deckSide", seat.getDeckSide().name());
                if (seat.isBot())
                    out.put("skill", seat.getBotSkill());
                if (seat.getPlayerId().equals(viewer) || (seat.isBot() && seats.isHost(viewer)))
                    out.put("deck", seat.getDeck().getDeckName());
            }
            list.add(out);
        }
        root.put("seats", list);
        return com.alibaba.fastjson.JSON.toJSONString(root);
    }

    /** The same for a game being played or finished: who sits where, without anything to do. */
    private static String seatsJson(SeatPlan plan) {
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("mode", plan.getMode().getId());
        root.put("label", plan.getMode().getLabel());
        root.put("teams", plan.getMode().isTeams());
        root.put("total", plan.getSeats().size());
        root.put("taken", plan.getSeats().size());
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        for (SeatPlan.Seat seat : plan.getSeats()) {
            Map<String, Object> out = new LinkedHashMap<String, Object>();
            out.put("seat", seat.getIndex() + 1);
            out.put("team", plan.getMode().isTeams() ? seat.getTeam() + 1 : 0);
            out.put("state", Player.isBot(seat.getPlayerId()) ? "bot" : "person");
            out.put("name", seat.getPlayerId());
            out.put("deckSide", seat.getDeckSide().name());
            list.add(out);
        }
        root.put("seats", list);
        return com.alibaba.fastjson.JSON.toJSONString(root);
    }

    /** The players of a game for the tables list: in seat order in a game for more than two. */
    private static List<SwccgGameParticipant> playersInOrder(RunningTable table) {
        List<SwccgGameParticipant> players = table.getSwccgoGameMediator().getPlayersPlaying();
        if (table.getSeatPlan() != null) {
            final List<String> order = table.getSeatPlan().getPlayers();
            players.sort(Comparator.comparingInt(p -> order.indexOf(p.getPlayerId())));
        }
        return players;
    }

    public void leaveQueue(String queueId, Player player) {
        _hallDataAccessLock.writeLock().lock();
        try {
            TournamentQueue tournamentQueue = _tournamentQueues.get(queueId);
            if (tournamentQueue != null && tournamentQueue.isPlayerSignedUp(player.getName())) {
                tournamentQueue.leavePlayer(_collectionsManager, player);
                hallChanged();
            }
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    private boolean leaveQueuesForLeavingPlayer(Player player) {
        _hallDataAccessLock.writeLock().lock();
        try {
            boolean result = false;
            for (TournamentQueue tournamentQueue : _tournamentQueues.values()) {
                if (tournamentQueue.isPlayerSignedUp(player.getName())) {
                    tournamentQueue.leavePlayer(_collectionsManager, player);
                    result = true;
                }
            }
            return result;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public void dropFromTournament(String tournamentId, Player player) {
        _hallDataAccessLock.writeLock().lock();
        try {
            Tournament tournament = _runningTournaments.get(tournamentId);
            if (tournament != null) {
                tournament.dropPlayer(player.getName());
                hallChanged();
            }
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public void singupForDraft(String tournamentId, Player player, DraftChannelVisitor draftChannelVisitor)
            throws DraftFinishedException {
        _hallDataAccessLock.readLock().lock();
        try {
            Tournament tournament = _runningTournaments.get(tournamentId);
            if (tournament == null)
                throw new DraftFinishedException();
            Draft draft = tournament.getDraft();
            if (draft == null)
                throw new DraftFinishedException();
            draft.signUpForDraft(player.getName(), draftChannelVisitor);
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    public Draft getDraft(String tournamentId) throws DraftFinishedException {
        _hallDataAccessLock.readLock().lock();
        try {
            Tournament tournament = _runningTournaments.get(tournamentId);
            if (tournament == null)
                throw new DraftFinishedException();
            Draft draft = tournament.getDraft();
            if (draft == null)
                throw new DraftFinishedException();
            return draft;
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    public void submitTournamentDeck(String tournamentId, Player player, SwccgDeck swccgDeck)
            throws HallException {
        _hallDataAccessLock.readLock().lock();
        try {
            Tournament tournament = _runningTournaments.get(tournamentId);
            if (tournament == null)
                throw new HallException("Tournament no longer accepts deck");
            SwccgFormat format = _formatLibrary.getFormat(tournament.getFormat());

            try {
                validateUserAndDeck(format, player, tournament.getCollectionType(), swccgDeck);

                tournament.playerSummittedDeck(player.getName(), swccgDeck);
            } catch (DeckInvalidException exp) {
                throw new HallException("Your deck is not valid in the tournament format: " + exp.getMessage());
            }
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    public void leaveAwaitingTable(Player player, String tableId) {
        _hallDataAccessLock.writeLock().lock();
        try {
            AwaitingTable table = _awaitingTables.get(tableId);
            if (table != null && table.hasPlayer(player.getName())) {
                boolean empty = table.removePlayer(player.getName());
                if (empty) {
                    _awaitingTables.remove(tableId);
                    leagueTableClosed(table);
                }
                hallChanged();
            }
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    /** What leaving a game that is being played costs its player. */
    enum LeavingCosts {
        /** A game against bots is called off, without a result. */
        NOTHING,
        /** A mini-game is lost, and with it a bet. */
        BET,
        /** The opponent wins, or the others play on. */
        GAME
    }

    private static LeavingCosts leavingCosts(SwccgGameMediator game) {
        if (game.isMiniGame())
            return LeavingCosts.BET;
        return game.isAgainstBotsOnly() && game.isCancellable() ? LeavingCosts.NOTHING : LeavingCosts.GAME;
    }

    /** "Leave game" in the hall, for a game that is being played. One in a campaign is left on the campaign's page. */
    public void leaveRunningGame(Player player, String tableId) throws HallException {
        SwccgGameMediator game;
        _hallDataAccessLock.readLock().lock();
        try {
            RunningTable table = _runningTables.get(tableId);
            game = table == null ? null : table.getSwccgoGameMediator();
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
        if (game == null || game.isFinished() || !game.isPlayerStillIn(player.getName()))
            throw new HallException("You are not in this game any more.");
        if (game.getCampaignPage() != null)
            throw new HallException("This game belongs to your campaign. Leave it there.");
        if (leavingCosts(game) == LeavingCosts.NOTHING)
            game.cancel(player);
        else
            game.concede(player);
        hallChanged();
    }

    public boolean leaveAwaitingTablesForLeavingPlayer(Player player) {
        _hallDataAccessLock.writeLock().lock();
        try {
            boolean result = false;
            Map<String, AwaitingTable> copy = new HashMap<String, AwaitingTable>(_awaitingTables);
            for (Map.Entry<String, AwaitingTable> table : copy.entrySet()) {
                if (table.getValue().hasPlayer(player.getName())) {
                    boolean empty = table.getValue().removePlayer(player.getName());
                    if (empty) {
                        _awaitingTables.remove(table.getKey());
                        leagueTableClosed(table.getValue());
                    }
                    result = true;
                }
            }
            return result;
        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    public void signupUserForHall(Player player, HallChannelVisitor hallChannelVisitor) {
        _hallDataAccessLock.readLock().lock();
        try {
            HallCommunicationChannel channel = new HallCommunicationChannel(_nextChannelNumber++);
            channel.processCommunicationChannel(this, player, hallChannelVisitor);
            _hallPages.open(player, channel);
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    /** One of the player's hall pages; each has its own, so a second page of the hall does not end the first. */
    public HallCommunicationChannel getCommunicationChannel(Player player, int channelNumber) throws SubscriptionExpiredException {
        return _hallPages.get(player, channelNumber);
    }

    /** The player id the player menu shows for a table seat's name; null for guests, bots and unknown names (#264). */
    public Integer playerIdForMenu(String name) {
        return com.gempukku.swccgo.service.PlayerCard.playerId(_playerDAO, name);
    }

    /** A page asks for news every few seconds; someone whose page did not for this long is shown as away. */
    private static final long AWAY_AFTER_MILLIS = 2 * 60_000;

    protected void processHall(Player player, HallInfoVisitor visitor) {
        _hallDataAccessLock.readLock().lock();
        try {
            visitor.serverTime(DateUtils.getStringDateWithHour());
            visitor.serverTimeMs(System.currentTimeMillis());
            if (_motd != null) {
                visitor.motd(_motd);
            } else {
                _motd = "Welcome to GEMP for the Star Wars Customizable Card Game! Start or join a game and have fun!";
                visitor.motd(_motd);
            }
            if (_shutdown)
                visitor.pauseNotice(PlayDeploy.notice(_restartAt));
            else if (!_operational)
                visitor.pauseNotice("Server is not yet in operational mode. Games may not be started yet.");

            // Only show playtesting table details if player is a playtester or admin
            boolean playtestingVisible = player.hasType(Player.Type.ADMIN) || player.hasType(Player.Type.PLAYTESTER);

            // First waiting
            for (Map.Entry<String, AwaitingTable> tableInformation : _awaitingTables.entrySet()) {
                final AwaitingTable table = tableInformation.getValue();
                List<SwccgGameParticipant> players = new LinkedList<SwccgGameParticipant>(table.getPlayers());

                boolean hidePlayerId = table.getLeague() != null && !table.getLeague().getShowPlayerNames();
                visitor.visitTable(tableInformation.getKey(), null, false, HallInfoVisitor.TableStatus.WAITING,
                        table.getContinueGameId() != null ? "Continues" : "Waiting", table.getSwccgoFormat().getName(),
                        table.getSwccgoFormat().getCode(),
                        table.getCollectionType() != null ? table.getCollectionType().getCode() : "default",
                        getTournamentName(table),
                        table.getLeague() != null && table.getContinueGameId() == null ? null : table.getTableDesc(), players, null,
                        table.getPlayerNames().contains(player.getName()), null, hidePlayerId, _library,
                        table.getSwccgoFormat().isPlaytesting() && !playtestingVisible,
                        table.getContinueGameId() == null, true,
                        table.getCreatedAt(), table.getGameSetup().chipsText(table.getSwccgoFormat()),
                        table.isInviteOnly(), table.isInvitee(player.getName()) && !table.hasPlayer(player.getName()));
                visitor.visitTableAccess(tableInformation.getKey(), table.getInvitees(),
                        !table.isPrivate() ? TableAccess.Watch.ANYONE : table.getWatchers().isEmpty() ? TableAccess.Watch.NOBODY : TableAccess.Watch.NAMED,
                        isHost(table, player.getName()));
                if (table.getOfferedDeck() != null)
                    visitor.visitOfferedDeck(tableInformation.getKey(), table.getOfferedDeck().getDeckName());
                if (table.getSeats() != null)
                    visitor.visitTableSeats(tableInformation.getKey(), seatsJson(table.getSeats(), player.getName(),
                            GameOptions.getTableRules(table.getGameSetup(), optionFormat(_formatLibrary, table.getSwccgoFormat()))));
            }

            // Then non-finished
            Map<String, RunningTable> finishedTables = new HashMap<String, RunningTable>();

            for (Map.Entry<String, RunningTable> runningGame : _runningTables.entrySet()) {
                final RunningTable runningTable = runningGame.getValue();
                SwccgGameMediator swccgGameMediator = runningTable.getSwccgoGameMediator();
                if (swccgGameMediator != null && !isUnfinishedCampaignOfAnother(swccgGameMediator, player.getName())) {
                    if (!swccgGameMediator.isFinished()) {
                        Map<String, String> deckArchetypeMap = new HashMap<String, String>();
                        for (SwccgGameParticipant participant : swccgGameMediator.getPlayersPlaying()) {
                            deckArchetypeMap.put(participant.getPlayerId(),
                                    swccgGameMediator.getDeckArchetypeLabel(participant.getPlayerId()));
                        }
                        // out of a game for more than two: they may watch it, but the hall doesn't call them back to it
                        boolean stillIn = swccgGameMediator.isPlayerStillIn(player.getName());
                        boolean out = !stillIn && swccgGameMediator.isPlayerPlaying(player.getName());
                        visitor.visitTable(runningGame.getKey(), swccgGameMediator.getGameId(), out || swccgGameMediator.maySpectate(player),
                                HallInfoVisitor.TableStatus.PLAYING, swccgGameMediator.getGameStatus(),
                                runningTable.getFormatName(),
                                swccgGameMediator.getFormat() != null ? swccgGameMediator.getFormat().getCode() : null,
                                null,
                                runningTable.getTournamentName(),
                                runningTable.getTableDesc(), playersInOrder(runningTable), deckArchetypeMap,
                                stillIn, swccgGameMediator.getWinner(),
                                false, _library, swccgGameMediator.getFormat().isPlaytesting() && !playtestingVisible,

                                //conditions that cause Deck Archetypes to be hidden ("hideDecks"): Private, Playtesting, or No Spectators
                                swccgGameMediator.isPrivate()
                                        || (swccgGameMediator.getFormat().isPlaytesting() && !playtestingVisible)
                                        || !swccgGameMediator.isAllowSpectators(),

                                swccgGameMediator.isPrivate(), runningTable.getStartedAt(), setupChips(swccgGameMediator),
                                false, false);
                        if (runningTable.getSeatPlan() != null)
                            visitor.visitTableSeats(runningGame.getKey(), seatsJson(runningTable.getSeatPlan()));
                        Map<String, Long> away = swccgGameMediator.getPeopleAway(AWAY_AFTER_MILLIS);
                        if (!away.isEmpty())
                            visitor.visitPlayersAway(runningGame.getKey(), away);
                        if (stillIn && swccgGameMediator.getCampaignPage() != null)
                            visitor.visitCampaignTable(runningGame.getKey(), swccgGameMediator.getCampaignPage());
                        else if (stillIn)
                            visitor.visitLeavable(runningGame.getKey(), leavingCosts(swccgGameMediator).name().toLowerCase(java.util.Locale.ROOT));
                    } else {
                        finishedTables.put(runningGame.getKey(), runningTable);
                    }
                    // A campaign's game is shown by the campaign's own page: the hall doesn't call the player to it
                    if (!swccgGameMediator.isFinished() && swccgGameMediator.getCampaignPage() == null
                            && swccgGameMediator.isPlayerStillIn(player.getName()))
                        visitor.runningPlayerGame(swccgGameMediator.getGameId());
                }
            }

            // Then rest
            for (Map.Entry<String, RunningTable> nonPlayingGame : finishedTables.entrySet()) {
                final RunningTable runningTable = nonPlayingGame.getValue();
                SwccgGameMediator swccgGameMediator = runningTable.getSwccgoGameMediator();
                if (swccgGameMediator != null) {
                    Map<String, String> deckArchetypeMap = new HashMap<String, String>();
                    for (SwccgGameParticipant participant : swccgGameMediator.getPlayersPlaying()) {
                        deckArchetypeMap.put(participant.getPlayerId(),
                                swccgGameMediator.getDeckArchetypeLabel(participant.getPlayerId()));
                    }
                    visitor.visitTable(nonPlayingGame.getKey(), swccgGameMediator.getGameId(), false,
                            HallInfoVisitor.TableStatus.FINISHED, swccgGameMediator.getGameStatus(),
                            runningTable.getFormatName(),
                            swccgGameMediator.getFormat() != null ? swccgGameMediator.getFormat().getCode() : null,
                            null,
                            runningTable.getTournamentName(), runningTable.getTableDesc(),
                            playersInOrder(runningTable), deckArchetypeMap,
                            swccgGameMediator.isPlayerPlaying(player.getName()), swccgGameMediator.getWinnerNames(), false,
                            _library, swccgGameMediator.getFormat().isPlaytesting() && !playtestingVisible,

                            //conditions that cause Deck Archetypes to be hidden ("hideDecks"): Private, Playtesting, or No Spectators
                            swccgGameMediator.isPrivate()
                                    || (swccgGameMediator.getFormat().isPlaytesting() && !playtestingVisible)
                                    || !swccgGameMediator.isAllowSpectators(),

                            swccgGameMediator.isPrivate(), 0L, setupChips(swccgGameMediator), false, false);
                    if (runningTable.getSeatPlan() != null)
                        visitor.visitTableSeats(nonPlayingGame.getKey(), seatsJson(runningTable.getSeatPlan()));
                }
            }

            for (Map.Entry<String, TournamentQueue> tournamentQueueEntry : _tournamentQueues.entrySet()) {
                String tournamentQueueKey = tournamentQueueEntry.getKey();
                TournamentQueue tournamentQueue = tournamentQueueEntry.getValue();
                String formatName = tournamentQueue.getFormat();
                try {
                    if (_formatLibrary.getFormat(tournamentQueue.getFormat()) != null)
                        formatName = _formatLibrary.getFormat(tournamentQueue.getFormat()).getName();
                } catch (Exception ignored) {
                }
                String collectionCode = tournamentQueue.getCollectionType() != null
                        ? tournamentQueue.getCollectionType().getCode() : null;
                visitor.visitTournamentQueue(tournamentQueueKey, tournamentQueue.getCost(),
                        tournamentQueue.getCollectionType().getFullName(),
                        formatName,
                        tournamentQueue.getTournamentQueueName(),
                        tournamentQueue.getPrizesDescription(), tournamentQueue.getPairingDescription(),
                        tournamentQueue.getStartCondition(),
                        tournamentQueue.getPlayerCount(), tournamentQueue.isPlayerSignedUp(player.getName()),
                        tournamentQueue.isJoinable(),
                        tournamentQueue.getFormat(),
                        tournamentQueue.isPlayerMade(),
                        tournamentQueue.isHost(player.getName()),
                        tournamentQueue.isStartable(player.getName()),
                        tournamentQueue.canCancel(player.getName()),
                        tournamentQueue.getSignedUpPlayersCsv(),
                        tournamentQueue.getMaxPlayers(),
                        tournamentQueue.isReadyCheckActive(),
                        tournamentQueue.isPrivateEvent(),
                        tournamentQueue.getCreatedAt(),
                        tournamentQueue.getReadyCheckSecsRemaining(),
                        tournamentQueue.hasConfirmedReady(player.getName()),
                        tournamentQueue.getEventType(),
                        tournamentQueue.getDraftMode(),
                        tournamentQueue.getProductCode(),
                        collectionCode,
                        tournamentQueue.isRequiresDeck(),
                        setupChips(tournamentQueue.getGameSetup(_formatLibrary)));
            }

            for (Map.Entry<String, Tournament> tournamentEntry : _runningTournaments.entrySet()) {
                String tournamentKey = tournamentEntry.getKey();
                Tournament tournament = tournamentEntry.getValue();
                boolean decksLocked = false;
                long deckBuildEndsAt = 0;
                String cubeSoloType = null;
                if (tournament instanceof PlayerConstructedTournament) {
                    PlayerConstructedTournament constructed = (PlayerConstructedTournament) tournament;
                    decksLocked = constructed.hasLockedDecks(player.getName());
                    deckBuildEndsAt = constructed.getDeckBuildEndsAt();
                    cubeSoloType = constructed.getCubeSoloType();
                }
                String collectionCode = tournament.getCollectionType() != null
                        ? tournament.getCollectionType().getCode() : null;
                visitor.visitTournament(tournamentKey, tournament.getCollectionType().getFullName(),
                        _formatLibrary.getFormat(tournament.getFormat()).getName(), tournament.getTournamentName(),
                        tournament.getPlayOffSystem(),
                        tournament.getTournamentStage().getHumanReadable(),
                        tournament.getCurrentRound(), tournament.getPlayersInCompetitionCount(),
                        tournament.isPlayerInCompetition(player.getName()),
                        collectionCode, decksLocked, deckBuildEndsAt, cubeSoloType, tournament.getFormat(),
                        setupChips(tournament.getGameSetup(_formatLibrary)),
                        tournament instanceof PlayerConstructedTournament made && made.isPrivateEvent());
            }
        } finally {
            _hallDataAccessLock.readLock().unlock();
        }
    }

    private SwccgDeck validateUserAndDeck(SwccgFormat format, Player player, String deckName,
            CollectionType collectionType, boolean sampleDeck, Player librarian) throws HallException {
        return validateUserAndDeck(format, player, deckName, collectionType, sampleDeck, librarian, player, null);
    }

    private SwccgDeck validateUserAndDeck(SwccgFormat format, Player player, String deckName,
            CollectionType collectionType, boolean sampleDeck, Player librarian, Player playtestingAccessPlayer, SwccgDeck given)
            throws HallException {

        /*
         * Only show playtesting formats if player is a playtester or admin.
         * Default hall bots always count as playtesters.
         */
        if (format.isPlaytesting()
                && !(playtestingAccessPlayer.hasType(Player.Type.ADMIN)
                        || playtestingAccessPlayer.hasType(Player.Type.PLAYTESTER))) {
            throw new HallException("You are not allowed to participate in a playtesting format");
        }

        SwccgDeck swccgDeck;
        if (given != null)
            swccgDeck = given;
        else if (sampleDeck)
            /*
             * Sample decks come from the Librarian user.
             */
            swccgDeck = _swccgoServer.getParticipantDeck(librarian, deckName);
        else
            /*
             * All other decks come from the logged in user.
             */
            swccgDeck = _swccgoServer.getParticipantDeck(player, deckName);

        if (swccgDeck == null)
            throw new HallException("You don't have a deck registered yet");

        // Format-time occupancy: former PC ids become 701/702 for a dated format; stored decks are unchanged
        swccgDeck = format.resolveDeck(swccgDeck);

        /*
         * Pull playtestingNoLimitDeckLength from properties file.
         * The properties file will pull the value from the environment variable:
         * playtesting_no_limit_deck_length
         * Or it will use the default value set in the file for parameter:
         * playtesting.noLimitDeckLength
         */
        Boolean playtestingNoLimitDeckLength = Boolean
                .parseBoolean(ApplicationConfiguration.getProperty("playtesting.noLimitDeckLength"));
        if (playtestingNoLimitDeckLength) {
            System.out.println("Playtesting has no Deck Length Limit");
        } else {
            System.out.println("Playtesting deck length is restricted to the format limit");
        }

        /*
         * If playtestingNoLimitDeckLength is true:
         * Allow playtesters and admins to have decks with no limit.
         * This feature allows Playtesters, and developers, to create decks composed
         * exclusively of the cards they are testing.
         * If the playtestingNoLimitDeckLength is false:
         * Then the deck length limit is respected.
         */
        if (!(playtestingNoLimitDeckLength
                && (player.hasType(Player.Type.ADMIN) || player.hasType(Player.Type.PLAYTESTER)))) {

            try {
                swccgDeck = validateUserAndDeck(format, player, collectionType, swccgDeck);
            } catch (DeckInvalidException e) {
                throw new HallException("Your selected deck is not valid for this format: " + e.getMessage());
            }

        } // validate deck

        return swccgDeck;
    }

    private SwccgDeck validateUserAndDeck(SwccgFormat format, Player player, CollectionType collectionType,
            SwccgDeck swccgDeck) throws HallException, DeckInvalidException {
        swccgDeck = format.resolveDeck(swccgDeck);
        format.validateDeck(swccgDeck);

        // Now check if player owns all the cards
        if ("default".equals(collectionType.getCode())) {
            CardCollection ownedCollection = _collectionsManager.getPlayerCollection(player, "permanent");

            // Replace unowned special cards (such as foils) with their normal printing.
            SwccgDeck filteredDeck = new SwccgDeck(swccgDeck.getDeckName());
            Map<String, Integer> cardCountSoFar = new HashMap<String, Integer>();

            // Look through the cards in order to keep the deck order the same
            for (int i = 0; i < swccgDeck.getCards().size(); ++i) {
                String blueprintId = swccgDeck.getCards().get(i);
                Integer countSoFar = cardCountSoFar.get(blueprintId);
                if (countSoFar == null) {
                    countSoFar = 0;
                }
                countSoFar++;
                cardCountSoFar.put(blueprintId, countSoFar);

                int owned = 0;
                if (ownedCollection != null) {
                    owned = ownedCollection.getItemCount(blueprintId);
                }

                if (owned < countSoFar) {
                    blueprintId = LegacyCardPool.defaultDeckPrinting(_library, blueprintId);
                }
                filteredDeck.addCard(blueprintId);
            }

            for (int i = 0; i < swccgDeck.getCardsOutsideDeck().size(); ++i) {
                String blueprintId = swccgDeck.getCardsOutsideDeck().get(i);
                Integer countSoFar = cardCountSoFar.get(blueprintId);
                if (countSoFar == null) {
                    countSoFar = 0;
                }
                countSoFar++;
                cardCountSoFar.put(blueprintId, countSoFar);

                int owned = 0;
                if (ownedCollection != null) {
                    owned = ownedCollection.getItemCount(blueprintId);
                }

                if (owned < countSoFar) {
                    blueprintId = LegacyCardPool.defaultDeckPrinting(_library, blueprintId);
                }
                filteredDeck.addCardOutsideDeck(blueprintId);
            }
            swccgDeck = filteredDeck;

        } else {
            CardCollection collection = _collectionsManager.getPlayerCollection(player, collectionType.getCode());
            if (collection == null)
                throw new HallException("You don't have cards in the required collection to play in this format");

            Map<String, Integer> deckCardCounts = CollectionUtils.getTotalCardCountForDeck(swccgDeck);

            for (Map.Entry<String, Integer> cardCount : deckCardCounts.entrySet()) {
                final int collectionCount = collection.getItemCount(cardCount.getKey());
                if (collectionCount < cardCount.getValue()) {
                    String cardName = GameUtils.getFullName(_library.getSwccgoCardBlueprint(cardCount.getKey()));
                    throw new HallException("You don't have the required cards in collection: " + cardName
                            + " required " + cardCount.getValue() + ", owned " + collectionCount);
                }
            }
        }
        return swccgDeck;
    }

    private String filterCard(String blueprintId, CardCollection ownedCollection) {
        if (ownedCollection == null || ownedCollection.getItemCount(blueprintId) == 0)
            return _library.getBaseBlueprintId(blueprintId);
        return blueprintId;
    }

    /**
     * Opens a private table for one published league game. The opponent is the only player who can join.
     * The clock is 45 minutes a side and 5 minutes to act. When the game finishes, the pairing records the winner.
     */
    public AwaitingTable openLeaguePairing(Player player, String formatCode, String deckName,
                                            String opponentName, String eventName, int pairingId) throws HallException {
        return openLeaguePairing(player, formatCode, deckName, opponentName, eventName, pairingId,
                com.gempukku.swccgo.lrevent.LegSettings.DEFAULT);
    }

    /** As above, with the clock the league format stores (ticket 1429 R1). Players cannot change it. */
    public AwaitingTable openLeaguePairing(Player player, String formatCode, String deckName, String opponentName,
                                            String eventName, int pairingId,
                                            com.gempukku.swccgo.lrevent.LegSettings settings) throws HallException {
        AwaitingTable table = createNewTable(formatCode, player, deckName, false, opponentName,
                true, null, false, null, null, false, true, new LinkedHashMap<String, String>());
        table.setLeaguePairing(pairingId, eventName);
        table.setGameTimer(HallGameTimer.LEAGUE);
        table.setLeagueClock(settings.gameSeconds(), settings.decisionSeconds());
        return table;
    }

    private com.gempukku.swccgo.lrevent.LongRunningEventService _leagueEvents;
    private long _lastStaleTableSweep;

    /** The Championship and Challenger leagues, so tables that close without a game free their pairing. */
    public void setLeagueEvents(com.gempukku.swccgo.lrevent.LongRunningEventService leagueEvents) {
        _leagueEvents = leagueEvents;
    }

    /** A league table closed before its game started: the pairing can be played again (#1432 R4). */
    private void leagueTableClosed(AwaitingTable table) {
        if (_leagueEvents == null || table == null || table.getLeaguePairingId() == null || table.getStartedGameId() != null)
            return;
        try {
            _leagueEvents.releaseTable(table.getLeaguePairingId(),
                    com.gempukku.swccgo.lrevent.LongRunningEventService.SYSTEM,
                    "The table was closed before the game started");
        } catch (RuntimeException ignored) {
            // Already released.
        }
    }

    /** Pairings that have an awaiting table or a running game. Call with the hall lock held. */
    private Set<Integer> liveLeaguePairings() {
        Set<Integer> live = new HashSet<Integer>();
        for (AwaitingTable table : _awaitingTables.values()) {
            if (table.getLeaguePairingId() != null)
                live.add(table.getLeaguePairingId());
        }
        for (RunningTable table : _runningTables.values()) {
            SwccgGameMediator mediator = table.getSwccgoGameMediator();
            if (mediator != null && !mediator.isDestroyed() && mediator.getLeaguePairingId() != null)
                live.add(mediator.getLeaguePairingId());
        }
        PairSaves saves = _pairSaves;
        if (saves != null) {
            for (String gameId : saves.savedGameIds()) {
                GameSaveHeader header = saves.header(gameId);
                if (header != null && header.leaguePairingId != null)
                    live.add(header.leaguePairingId);
            }
        }
        return live;
    }

    private String getTournamentName(AwaitingTable table) {
        if (table.getLeagueEventName() != null)
            return table.getLeagueEventName();
        String tournamentName = (table.getSwccgoFormat().isPlaytesting() ? "Playtesting" : "Casual");
        if (table.isPrivate())
            tournamentName += " (Private)";

        final League league = table.getLeague();
        if (league != null) {
            tournamentName = league.getName() + " - " + table.getLeagueSeries().getName();
        }
        return tournamentName;
    }

    /**
     * For each participant in a lock-in league, snapshot their deck if they
     * don't already have one locked for that side.
     */
    private void snapshotDecksForLockIn(League league, Set<SwccgGameParticipant> participants) {
        if (league == null || league.getLockedDeckType() == null)
            return;

        for (SwccgGameParticipant participant : participants) {
            SwccgDeck deck = participant.getDeck();
            Side side = deck.getSide(_library);
            _leagueService.lockDeckIfNeeded(league, participant.getPlayerId(), side, deck);
        }
    }

    private void createGameFromAwaitingTable(String tableId, AwaitingTable awaitingTable) {
        Set<SwccgGameParticipant> players = awaitingTable.getPlayers();
        SwccgGameParticipant[] participants = players.toArray(new SwccgGameParticipant[players.size()]);
        final League league = awaitingTable.getLeague();
        // Lock-in league: snapshot decks for any player who hasn't been locked yet
        snapshotDecksForLockIn(league, players);
        final LeagueSeriesData leagueSerie = awaitingTable.getLeagueSeries();

        GameResultListener listener = null;
        if (league != null) {
            listener = new GameResultListener() {
                @Override
                public void gameFinished(String winnerPlayerId, String winReason,
                        Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
                    _leagueService.reportLeagueGameResult(league, leagueSerie, winnerPlayerId,
                            loserPlayerIdsWithReasons.keySet().iterator().next(), winnerSide, loserSide);
                }

                @Override
                public void gameCancelled() {
                    // Do nothing...
                }
            };
        }

        int decisionTimeoutSeconds = 300; // 5 minutes;
        boolean allowSpectators = !awaitingTable.isPrivate();
        boolean allowTimerExtensions = true;
        int timePerPlayerMinutes = 60;
        Integer maxPlayerTimeSeconds = null;
        if (league != null) {
            decisionTimeoutSeconds = league.getDecisionTimeoutSeconds();
            allowSpectators = league.getAllowSpectators();
            allowTimerExtensions = league.getAllowTimeExtensions();
            timePerPlayerMinutes = league.getTimePerPlayerMinutes();
        } else if (awaitingTable.getGameTimer() != null) {
            HallGameTimer timer = awaitingTable.getGameTimer();
            decisionTimeoutSeconds = timer.getDecisionTimeoutSeconds();
            maxPlayerTimeSeconds = timer.getBankSeconds();
        }
        if (awaitingTable.getLeagueBankSeconds() != null) {
            // The league format sets the clock; players cannot extend it (#1429 R1).
            maxPlayerTimeSeconds = awaitingTable.getLeagueBankSeconds();
            decisionTimeoutSeconds = awaitingTable.getLeagueDecisionSeconds();
            allowTimerExtensions = false;
        }
        String aiPlayerId = awaitingTable.hasAi() ? awaitingTable.getAiPlayerId() : null;
        String aiSkill = awaitingTable.hasAi() ? awaitingTable.getAiSkill() : null;
        String gameId = createGame(league, leagueSerie, tableId, participants, listener, awaitingTable.getSwccgoFormat(),
                getTournamentName(awaitingTable), league != null ? null : awaitingTable.getTableDesc(), allowSpectators,
                true, !awaitingTable.isPrivate(), (league == null) && !awaitingTable.isPrivate(), allowTimerExtensions,
                decisionTimeoutSeconds, timePerPlayerMinutes, awaitingTable.isPrivate(), aiPlayerId, aiSkill,
                maxPlayerTimeSeconds, true,
                mediator -> {
                    mediator.getGameState().setStartingCredits(awaitingTable.getStartingCredits());
                    mediator.setGameSetup(awaitingTable.getGameSetup());
                    _swccgoServer.setWatchers(mediator, awaitingTable.getWatchers());
                    if (awaitingTable.getLeaguePairingId() != null)
                        mediator.setLeaguePairingId(awaitingTable.getLeaguePairingId());
                });
        awaitingTable.setStartedGameId(gameId);
        if (league == null && awaitingTable.getLeaguePairingId() == null && !awaitingTable.hasAi())
            _runningTables.get(tableId).setRematchTable(awaitingTable);
        _awaitingTables.remove(tableId);
        removeWaitingTablesWithPlayers(players);
    }

    /**
     * Removes all waiting tables with the specified players. This is to avoid
     * having extra tables left around for when
     * a player creates several tables in the hall, and then a game with the player
     * starts. Players often forget to close
     * the unused tables.
     *
     * @param participants the game participants
     */
    private void removeWaitingTablesWithPlayers(Set<SwccgGameParticipant> participants) {
        // Figure out table ids to be removed
        List<String> idsToRemove = new ArrayList<String>();
        for (String tableId : _awaitingTables.keySet()) {
            AwaitingTable awaitingTable = _awaitingTables.get(tableId);
            for (SwccgGameParticipant participant : participants) {
                if (awaitingTable.hasPlayer(participant.getPlayerId())) {
                    // other people may be waiting at a table with seats: only free this player's
                    if (awaitingTable.getSeats() != null && !awaitingTable.removePlayer(participant.getPlayerId()))
                        continue;
                    idsToRemove.add(tableId);
                    break;
                }
            }
        }

        // Remove the waiting tables with the ids
        for (String idToRemove : idsToRemove) {
            _awaitingTables.remove(idToRemove);
        }
    }

    private String createGame(League league, LeagueSeriesData leagueSerie, String tableId,
            SwccgGameParticipant[] participants, GameResultListener listener, SwccgFormat swccgFormat,
            String tournamentName, String tableDesc, boolean allowSpectators, boolean allowCancelling,
            boolean allowSpectatorsToViewChat, boolean allowSpectatorsToChat, boolean allowExtendGameTimer,
            int decisionTimeoutSeconds, int timePerPlayerMinutes, boolean isPrivate, String aiPlayerId,
            String aiSkill) {
        return createGame(league, leagueSerie, tableId, participants, listener, swccgFormat, tournamentName, tableDesc,
                allowSpectators, allowCancelling, allowSpectatorsToViewChat, allowSpectatorsToChat,
                allowExtendGameTimer, decisionTimeoutSeconds, timePerPlayerMinutes, isPrivate, aiPlayerId, aiSkill,
                null);
    }

    private String createGame(League league, LeagueSeriesData leagueSerie, String tableId,
            SwccgGameParticipant[] participants, GameResultListener listener, SwccgFormat swccgFormat,
            String tournamentName, String tableDesc, boolean allowSpectators, boolean allowCancelling,
            boolean allowSpectatorsToViewChat, boolean allowSpectatorsToChat, boolean allowExtendGameTimer,
            int decisionTimeoutSeconds, int timePerPlayerMinutes, boolean isPrivate, String aiPlayerId,
            String aiSkill, Integer maxPlayerTimeSecondsOverride) {
        return createGame(league, leagueSerie, tableId, participants, listener, swccgFormat, tournamentName, tableDesc,
                allowSpectators, allowCancelling, allowSpectatorsToViewChat, allowSpectatorsToChat,
                allowExtendGameTimer, decisionTimeoutSeconds, timePerPlayerMinutes, isPrivate, aiPlayerId, aiSkill,
                maxPlayerTimeSecondsOverride, true);
    }

    /**
     * @param recordResults false for a guest game: no bot stats, achievements, replay or game history
     */
    private String createGame(League league, LeagueSeriesData leagueSerie, String tableId,
            SwccgGameParticipant[] participants, GameResultListener listener, SwccgFormat swccgFormat,
            String tournamentName, String tableDesc, boolean allowSpectators, boolean allowCancelling,
            boolean allowSpectatorsToViewChat, boolean allowSpectatorsToChat, boolean allowExtendGameTimer,
            int decisionTimeoutSeconds, int timePerPlayerMinutes, boolean isPrivate, String aiPlayerId,
            String aiSkill, Integer maxPlayerTimeSecondsOverride, boolean recordResults) {
        return createGame(league, leagueSerie, tableId, participants, listener, swccgFormat, tournamentName, tableDesc,
                allowSpectators, allowCancelling, allowSpectatorsToViewChat, allowSpectatorsToChat,
                allowExtendGameTimer, decisionTimeoutSeconds, timePerPlayerMinutes, isPrivate, aiPlayerId, aiSkill,
                maxPlayerTimeSecondsOverride, recordResults, null);
    }

    /**
     * @param beforeStart run on the new game just before it starts (the bot is registered by then), or null
     */
    private String createGame(League league, LeagueSeriesData leagueSerie, String tableId,
            SwccgGameParticipant[] participants, GameResultListener listener, SwccgFormat swccgFormat,
            String tournamentName, String tableDesc, boolean allowSpectators, boolean allowCancelling,
            boolean allowSpectatorsToViewChat, boolean allowSpectatorsToChat, boolean allowExtendGameTimer,
            int decisionTimeoutSeconds, int timePerPlayerMinutes, boolean isPrivate, String aiPlayerId,
            String aiSkill, Integer maxPlayerTimeSecondsOverride, boolean recordResults,
            Consumer<SwccgGameMediator> beforeStart) {
        SwccgGameMediator swccgGameMediator = _swccgoServer.createNewGame(swccgFormat, league, tournamentName,
                participants, allowSpectators, league == null, allowCancelling, allowSpectatorsToViewChat,
                allowSpectatorsToChat, allowExtendGameTimer, decisionTimeoutSeconds, timePerPlayerMinutes, isPrivate,
                _inGameStatisticsEnabled, _bonusAbilitiesEnabled, maxPlayerTimeSecondsOverride, recordResults);
        if (listener != null) {
            swccgGameMediator.addGameResultListener(listener);
        }
        if (aiPlayerId != null) {
            AiRegistry.register(swccgGameMediator.getGameId(), aiPlayerId, createAiForSkill(aiSkill));
            // Bot messages (welcome, commentary, ...) appear as player chat, not system messages
            ChatRoomMediator gameChatRoom = _swccgoServer.getGameChatRoom(swccgGameMediator.getGameId());
            if (gameChatRoom != null) {
                swccgGameMediator.setChatRoom(gameChatRoom);
            }
            // Add bot stats tracking for AI games (both result listener and real-time state listener)
            if (_botStatsDAO != null && recordResults) {
                BotStatsGameResultListener botStatsListener = new BotStatsGameResultListener(
                    _botStatsDAO, _playerDAO, swccgGameMediator, aiPlayerId);

                if (gameChatRoom != null) {
                    botStatsListener.setChatRoom(gameChatRoom);
                }

                swccgGameMediator.addGameResultListener(botStatsListener);

                // Register the game state listener for real-time achievement checking
                if (botStatsListener.isInitialized()) {
                    swccgGameMediator.addGameStateListener(
                        botStatsListener.getGameStateListener().getPlayerId(),
                        botStatsListener.getGameStateListener());
                }
            }
        }
        return startCreatedGame(swccgGameMediator, tableId, swccgFormat, tournamentName, tableDesc, league, leagueSerie, null,
                beforeStart);
    }

    /**
     * Applies the game options to a new game, starts it and puts it in the hall's list.
     * @param seatPlan who sits where in a game for more than two players, else null
     */
    private String startCreatedGame(SwccgGameMediator swccgGameMediator, String tableId, SwccgFormat swccgFormat,
            String tournamentName, String tableDesc, League league, LeagueSeriesData leagueSerie, SeatPlan seatPlan,
            Consumer<SwccgGameMediator> beforeStart) {
        // #116: every game has a setup. A league or tournament game takes it from its format code (a deck size chosen
        // there rides on the code); a hall table replaces it with the table's full setup in beforeStart.
        swccgGameMediator.setGameSetup(_formatLibrary.storedSetup(swccgFormat.getCode(), null));
        if (beforeStart != null)
            beforeStart.accept(swccgGameMediator);
        PairSaves pairSaves = miniGameEvent(tournamentName) ? _miniSaves : _pairSaves;
        if (pairSaves != null && seatPlan == null && swccgGameMediator.getPlayersPlaying().size() == 2
                && swccgGameMediator.getPlayersPlaying().stream().noneMatch(p -> com.gempukku.swccgo.game.Player.isBot(p.getPlayerId()))
                && (!miniGameEvent(tournamentName) || swccgGameMediator.getMiniGame() != null && swccgGameMediator.getMiniGame().isForTwo())) {
            PairSaves.LeagueBits bits = league == null ? null : new PairSaves.LeagueBits(league.getType(),
                    leagueSerie == null ? null : leagueSerie.getName(), swccgGameMediator.getLeaguePairingId());
            pairSaves.saveFrom(swccgGameMediator, tournamentName, tableDesc, bits);
        }
        GameSetup gameSetup = swccgGameMediator.getGameSetup();
        SwccgFormat optionFormat = optionFormat(_formatLibrary, swccgFormat);
        swccgGameMediator.setGameRulesSummary(rulesSummary(gameSetup, optionFormat));
        applySetup(swccgGameMediator.getGameState(), gameSetup, swccgFormat, optionFormat);
        if (gameSetup != null && !gameSetup.chips().isEmpty())
            swccgGameMediator.sendMessageToPlayers("Game options: " + gameSetup.chipsText());
        _keptAsking.startGame(swccgGameMediator);
        swccgGameMediator.startGame();
        swccgGameMediator.addGameResultListener(_notifyHallListeners);
        if (_gameMetrics != null)
            _gameMetrics.started(swccgGameMediator, null);
        RunningTable runningTable = new RunningTable(swccgGameMediator, swccgFormat.getName(), tournamentName,
                tableDesc, league, leagueSerie);
        runningTable.setSeatPlan(seatPlan);
        _runningTables.put(tableId, runningTable);
        return swccgGameMediator.getGameId();
    }

    /** Option defaults come from the library format, not the table's effective format (whose deck rules, e.g. several Objectives, would change them). */
    static SwccgFormat optionFormat(SwccgoFormatLibrary formats, SwccgFormat format) {
        return format.getBaseCode() != null && formats.getFormat(format.getBaseCode()) != null ? formats.getFormat(format.getBaseCode()) : format;
    }

    /** Puts the chosen game options into effect. Call before the game starts. */
    static void applySetup(com.gempukku.swccgo.game.state.GameState gameState, GameSetup gameSetup, SwccgFormat swccgFormat, SwccgFormat optionFormat) {
        // #142: "Starting: Objective optional" (default on where a deck may hold several Objectives)
        String objectiveOptional = gameSetup != null ? gameSetup.get(GameOptions.OBJECTIVE_OPTIONAL, optionFormat)
                : String.valueOf(swccgFormat.allowsMultipleObjectives());
        gameState.setObjectiveOptional("true".equals(objectiveOptional));
        // #143: "Starting: Decipher location rules"
        gameState.setDecipherLocationRules(gameSetup != null
                && "true".equals(gameSetup.get(GameOptions.DECIPHER_LOCATION_RULES, optionFormat)));
        // #142 R3: "Objectives: deploy from hand" (default on where a deck may hold several Objectives)
        String objectivesFromHand = gameSetup != null ? gameSetup.get(GameOptions.OBJECTIVES_FROM_HAND, optionFormat)
                : String.valueOf(swccgFormat.allowsMultipleObjectives());
        gameState.setObjectivesFromHand("true".equals(objectivesFromHand));
        // #142 R2b/R2c: "Starting: Interrupts" / "Starting: Effects"
        if (gameSetup != null) {
            String interrupts = gameSetup.get(GameOptions.STARTING_INTERRUPTS, optionFormat);
            String effects = gameSetup.get(GameOptions.STARTING_EFFECTS, optionFormat);
            gameState.setStartingInterruptsCount(interrupts == null ? 1 : Integer.parseInt(interrupts));
            gameState.setStartingEffectsCount(effects == null ? 1 : Integer.parseInt(effects));
        }
        // #142 R2a: "Starting: locations/Objectives" (only with Objective optional)
        if ("true".equals(objectiveOptional) && gameSetup != null) {
            String startingCards = gameSetup.get(GameOptions.STARTING_CARDS, optionFormat);
            gameState.setStartingCardsCount(startingCards == null ? 1 : Integer.parseInt(startingCards));
        }
        // #145: "Shields: no play limit"
        gameState.setShieldsNoPlayLimit(gameSetup != null
                && "true".equals(gameSetup.get(GameOptions.SHIELDS_NO_PLAY_LIMIT, optionFormat)));
        SeatsInPlay seats = gameState.getSeatsInPlay();
        if (seats != null && gameSetup != null) {
            seats.setTeamDrainsAgain("noLimit".equals(gameSetup.get(GameOptions.TEAM_FORCE_DRAINS, optionFormat)));
            String payments = gameSetup.get(GameOptions.BATTLE_PAYMENTS, optionFormat);
            seats.setPaymentOrder("fixed".equals(payments) ? SidePayments.Order.FIXED
                    : "lastPayer".equals(payments) ? SidePayments.Order.LAST_PAYER_FIRST : SidePayments.Order.DEFAULT);
            seats.setTrueOutOfPlay("everyone".equals(gameSetup.get(GameOptions.TRUE_OUT_OF_PLAY, optionFormat)));
            seats.setInsertCardFromEachPlayer("eachPlayer".equals(gameSetup.get(GameOptions.INSERT_CARDS, optionFormat)));
            seats.setSideCardForEachOpponent("eachOpponent".equals(gameSetup.get(GameOptions.SIDE_CARDS, optionFormat)));
            seats.setEveryTurnCounted("everyTurn".equals(gameSetup.get(GameOptions.EVERY_TURN_LOSSES, optionFormat)));
            seats.setForceEachOpponentsTurn("eachTurn".equals(gameSetup.get(GameOptions.OPPONENTS_TURN_FORCE, optionFormat)));
            String uniqueCards = gameSetup.get(GameOptions.UNIQUE_CARDS, optionFormat);
            seats.setUniqueCards("perTeam".equals(uniqueCards) ? SeatsInPlay.UniqueCards.PER_TEAM
                    : "oneForAll".equals(uniqueCards) ? SeatsInPlay.UniqueCards.ONE_FOR_ALL
                    : "unlimited".equals(uniqueCards) ? SeatsInPlay.UniqueCards.UNLIMITED : SeatsInPlay.UniqueCards.PER_PLAYER);
            String podraces = gameSetup.get(GameOptions.PODRACES, optionFormat);
            seats.setPodraces("unlimited".equals(podraces) ? SeatsInPlay.Podraces.UNLIMITED
                    : "perPlayer".equals(podraces) ? SeatsInPlay.Podraces.ONE_PER_PLAYER : SeatsInPlay.Podraces.ONE_PER_GAME);
            seats.setEverybodyElseLosesPodrace("everybody".equals(gameSetup.get(GameOptions.PODRACE_LOSERS, optionFormat)));
            seats.setPresenceCountsAllies("true".equals(gameSetup.get(GameOptions.PRESENCE_ALLIES, optionFormat)));
            seats.setPartnersMayJoinAttack("true".equals(gameSetup.get(GameOptions.PARTNERS_JOIN_ATTACK, optionFormat)));
        }
        gameState.setOperativeRuleEnabled(gameSetup == null
                || !"false".equals(gameSetup.get(GameOptions.OPERATIVE_RULE, optionFormat)));
        gameState.setOriginalPersonaRule(gameSetup != null
                && "true".equals(gameSetup.get(GameOptions.ORIGINAL_PERSONA_RULE, optionFormat)));
        String mostReverts = gameSetup == null ? null : gameSetup.get(GameOptions.REVERT_LIMIT, optionFormat);
        gameState.setMostReverts(mostReverts == null ? null : Integer.valueOf(mostReverts));
    }

    private class NotifyHallListenersGameResultListener implements GameResultListener {
        @Override
        public void gameCancelled() {
            hallChanged();
        }

        @Override
        public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons,
                String winnerSide, String loserSide) {
            hallChanged();
        }

        @Override
        public void gameFinishedForSeats(SeatPlan seatPlan, List<String> winners, String winReason,
                Map<String, String> losersWithReasons) {
            hallChanged();
        }
    }

    /**
     * If the league has deck lock-in enabled and the player already has a locked
     * deck for the given side, return the locked deck. Otherwise return the original.
     */
    /**
     * The format an event's decks are checked against and its games are played in (#222): its setup's effective format
     * (deck size, deck rules, custom card pool), or the stored format code for an event without a setup.
     */
    private SwccgFormat eventFormat(String formatCode, GameSetup setup) {
        SwccgFormat format = setup != null ? _formatLibrary.effectiveFormat(setup) : null;
        return format != null ? format : _formatLibrary.getFormat(formatCode);
    }

    /** The non-default game options of a tournament or queue, for lists (#116/#119). */
    private String setupChips(GameSetup setup) {
        return setup != null ? setup.chipsText(_formatLibrary.getFormat(setup.getFormatCode())) : "";
    }

    /** The non-default game options of a running game, for the table list (#116). */
    private static String setupChips(SwccgGameMediator mediator) {
        GameSetup setup = mediator.getGameSetup();
        return setup != null ? setup.chipsText(mediator.getFormat()) : "";
    }

    /** Gives a league or tournament game its event's setup and the starting credits it sets (#119). */
    private void applyEventSetup(SwccgGameMediator mediator, GameSetup setup) {
        if (setup == null)
            return;
        mediator.setGameSetup(setup);
        String credits = setup.getChosen(GameOptions.STARTING_CREDITS);
        if (credits != null)
            mediator.getGameState().setStartingCredits(
                    com.gempukku.swccgo.game.StartingCredits.resolve(_formatLibrary.effectiveFormat(setup), credits));
    }

    /** A league serie's game setup (#116/#119): its stored options, or what its format code implies. */
    private GameSetup leagueSerieSetup(League league, LeagueSeriesData serie) {
        return com.gempukku.swccgo.league.LeagueSetups.forSerie(_formatLibrary, league, serie, _soloDraftDefinitions);
    }

    private SwccgDeck applyDeckLockIn(League league, String playerName, SwccgDeck originalDeck) {
        if (league == null || league.getLockedDeckType() == null)
            return originalDeck;

        Side side = originalDeck.getSide(_library);
        SwccgDeck lockedDeck = _leagueService.getLockedDeck(league, playerName, side);
        if (lockedDeck != null) {
            // TODO: Surface notification to player that their deck was replaced.
            // Something like a hall message: "Your deck was replaced by locked deck: " + lockedDeck.getDeckName()
            System.out.println("Lock-in league: Replacing " + playerName + "'s deck '"
                    + originalDeck.getDeckName() + "' with locked deck '" + lockedDeck.getDeckName() + "'");
            return lockedDeck;
        }
        return originalDeck;
    }



    private void joinTableInternal(String tableId, String player, AwaitingTable awaitingTable, SwccgDeck swccgDeck)
            throws HallException {
        League league = awaitingTable.getLeague();
        Side side = swccgDeck.getSide(_library);
        if (league != null) {
            LeagueSeriesData leagueSerie = awaitingTable.getLeagueSeries();
            if (!_leagueService.canPlayRankedGame(league, leagueSerie, player))
                throw new HallException("You have already played max games in league");
            if (!_leagueService.canPlayRankedGameAsSide(league, leagueSerie, player, side)) {
                Side otherSide = (side == Side.DARK) ? Side.LIGHT : Side.DARK;
                throw new HallException("You have already played max games in league as " + side.getHumanReadable()
                        + ", but you may still play as " + otherSide.getHumanReadable());
            }
            if (!awaitingTable.getPlayerNames().isEmpty()) {
                if (!_leagueService.canPlayRankedGameAgainst(league, leagueSerie,
                        awaitingTable.getPlayerNames().iterator().next(), player, side)) {
                    throw new HallException("You have already played multiple league games against this player");
                }
                Player curPlayer = _playerDAO.getPlayer(player);
                Player awaitingPlayer = _playerDAO.getPlayer(awaitingTable.getPlayerNames().iterator().next());
                // TODO: Add this back. Temporarily removed.
                // See: https://github.com/PlayersCommittee/gemp-swccg/pull/87
                // if (curPlayer != null && awaitingPlayer != null &&
                // curPlayer.getLastIp().equals(awaitingPlayer.getLastIp())) {
                // throw new HallException("You are not allowed to play league games against
                // this player");
                // }
            }
        }

        // Check that game will be Light side vs Dark side, unless the table allows same-side decks (#176)
        List<SwccgGameParticipant> participants = new LinkedList<SwccgGameParticipant>(awaitingTable.getPlayers());
        com.gempukku.swccgo.game.setup.GameSetup tableSetup = awaitingTable.getGameSetup();
        boolean sameSideAllowed = tableSetup != null
                && "true".equals(tableSetup.get(com.gempukku.swccgo.game.setup.GameOptions.SAME_SIDE,
                        _formatLibrary.getFormat(awaitingTable.getSwccgoFormat().getBaseCode()) != null
                                ? _formatLibrary.getFormat(awaitingTable.getSwccgoFormat().getBaseCode()) : awaitingTable.getSwccgoFormat()));
        for (SwccgGameParticipant participant : participants) {
            if (!sameSideAllowed && participant.getDeck().getSide(_library) == side) {
                throw new HallException(
                        "You can't play against an opponent with a deck from the same side of the Force");
            }
        }

        boolean tableFull = awaitingTable.addPlayer(new SwccgGameParticipant(player, swccgDeck));

        if (!tableFull && awaitingTable.hasAi()) {
            String aiPlayerId = awaitingTable.getAiPlayerId();
            if (!awaitingTable.hasPlayer(aiPlayerId)) {
                SwccgDeck aiDeck = awaitingTable.getAiDeck();
                tableFull = awaitingTable.addPlayer(new SwccgGameParticipant(aiPlayerId, aiDeck));
            }
        }

        if (tableFull && awaitingTable.getContinueGameId() != null)
            resumeContinueTable(tableId, awaitingTable);
        else if (tableFull)
            createGameFromAwaitingTable(tableId, awaitingTable);
    }

    private void resumeContinueTable(String tableId, AwaitingTable awaitingTable) throws HallException {
        PairSaves saves = _pairSaves;
        GameSaveHeader header = saves == null ? null : saves.header(awaitingTable.getContinueGameId());
        if (header == null)
            throw new HallException("This game was not saved, so it can't be continued.");
        if (awaitingTable.isRestartFromBeginning() || Boolean.FALSE.equals(header.replayable)) {
            header.leaguePairingId = null; // it goes to the new game
            callOffSavedGame(header, "The cards no longer play the same way. The two start again from the beginning.");
            saves.forget(header.gameId);
            awaitingTable.setContinueGameId(null);
            createGameFromAwaitingTable(tableId, awaitingTable);
            return;
        }
        SwccgGameMediator mediator = resumeSavedGame(header, true);
        _awaitingTables.remove(tableId);
        RunningTable running = new RunningTable(mediator, mediator.getFormat().getName(), header.tournamentName, "Continued game", null, null);
        _runningTables.put(tableId, running);
    }

    private SwccgGameMediator resumeSavedGame(GameSaveHeader header, boolean startClocks) throws HallException {
        PairSaves saves = _pairSaves;
        try {
            SavedGameManager.LiveGame loaded = saves.load(header.gameId);
            if (loaded == null)
                throw new HallException("This game was not saved, so it can't be continued.");
            SwccgGameParticipant[] participants = header.seats.stream()
                    .map(seat -> new SwccgGameParticipant(seat.playerId, seat.toDeck()))
                    .toArray(SwccgGameParticipant[]::new);
            SwccgGameMediator mediator = _swccgoServer.resumeGame(header.gameId, loaded.getRoot().game().getFormat(), participants, loaded.getRoot(),
                    true, true, true, 300, 3600);
            mediator.setGameSetup(_formatLibrary.storedSetup(header.formatCode, header.gameSetup));
            mediator.restoreClocks(header.clocks, 0, false, startClocks ? 0 : 365L * 24 * 60 * 60 * 1000);
            mediator.continueTape(header, loaded.getLog());
            if (header.leaguePairingId != null)
                mediator.setLeaguePairingId(header.leaguePairingId);
            saves.watch(mediator, header);
            attachContinueResult(mediator, header);
            _swccgoServer.recordGame(mediator, header.tournamentName == null ? "Casual" : header.tournamentName, java.util.Collections.emptyMap());
            mediator.resumeGame();
            return mediator;
        } catch (GameSaveIncompatibleException exp) {
            throw new HallException("This game can't be continued from where it stopped. The cards no longer play the same way. Putting the table up starts the pairing again from the beginning.");
        }
    }

    /** A saved game whose cards no longer play the same way, from its first turn: only for conceding it, so that it counts like any other. */
    private SwccgGameMediator startSavedGameAgain(GameSaveHeader header) {
        com.gempukku.swccgo.game.save.SaveRoot root = _pairSaves.newGame(header);
        SwccgGameParticipant[] participants = header.seats.stream()
                .map(seat -> new SwccgGameParticipant(seat.playerId, seat.toDeck())).toArray(SwccgGameParticipant[]::new);
        SwccgGameMediator mediator = _swccgoServer.resumeGame(header.gameId, root.game().getFormat(), participants, root, true, true, true, 300, 3600);
        mediator.setGameSetup(_formatLibrary.storedSetup(header.formatCode, header.gameSetup));
        mediator.restoreClocks(header.clocks, 0, false, 365L * 24 * 60 * 60 * 1000);
        if (header.leaguePairingId != null)
            mediator.setLeaguePairingId(header.leaguePairingId);
        _pairSaves.watch(mediator, header);
        attachContinueResult(mediator, header);
        _swccgoServer.recordGame(mediator, header.tournamentName == null ? "Casual" : header.tournamentName, java.util.Collections.emptyMap());
        mediator.resumeGame();
        return mediator;
    }

    private void attachContinueResult(SwccgGameMediator mediator, GameSaveHeader header) {
        mediator.addGameResultListener(_notifyHallListeners);
        if (header.tournamentName != null) {
            for (Tournament tournament : _runningTournaments.values()) {
                if (header.tournamentName.equals(tournament.getTournamentName())) {
                    mediator.addGameResultListener(new GameResultListener() {
                        @Override
                        public void gameFinished(String winner, String winReason, Map<String, String> losers, String winnerSide, String loserSide) {
                            tournament.reportGameFinished(winner, losers.keySet().iterator().next(), winnerSide, loserSide);
                        }
                        @Override
                        public void gameCancelled() {
                        }
                    });
                }
            }
        }
        if (header.tableId != null && header.leaguePairingId != null) {
            mediator.addGameResultListener(new GameResultListener() {
                @Override
                public void gameFinished(String winner, String winReason, Map<String, String> losers, String winnerSide, String loserSide) {
                    com.gempukku.swccgo.db.vo.League league = _leagueService.getLeagueByType(header.tableId);
                    if (league == null)
                        return;
                    com.gempukku.swccgo.league.LeagueSeriesData serie = _leagueService.getCurrentLeagueSeries(league);
                    if (serie != null)
                        _leagueService.reportLeagueGameResult(league, serie, winner, losers.keySet().iterator().next(), winnerSide, loserSide);
                }

                @Override
                public void gameCancelled() {
                }
            });
        }
    }

    private int _tickCounter = 60;

    @Override
    public void cleanup() {
        cleanup(false);
    }

    public void cleanup(boolean forceRefresh) {
        _hallDataAccessLock.writeLock().lock();
        try {
            // Remove finished games
            HashMap<String, RunningTable> copy = new HashMap<String, RunningTable>(_runningTables);
            for (Map.Entry<String, RunningTable> runningTable : copy.entrySet()) {
                SwccgGameMediator swccgGameMediator = runningTable.getValue().getSwccgoGameMediator();
                if (swccgGameMediator.isDestroyed()) {
                    _runningTables.remove(runningTable.getKey());
                    // A Play now game may have been resumed under the same id since; keep that one's entry.
                    SwccgGameMediator current = _swccgoServer.getGameById(swccgGameMediator.getGameId());
                    if (current == null || current == swccgGameMediator)
                        _playNowGames.remove(swccgGameMediator.getGameId());
                    hallChanged();
                }
            }

            long currentTime = System.currentTimeMillis();
            if (_leagueEvents != null && currentTime - _lastStaleTableSweep > 60000L) {
                _lastStaleTableSweep = currentTime;
                try {
                    _leagueEvents.releaseStaleTables(liveLeaguePairings(), currentTime);
                } catch (RuntimeException ex) {
                    // The league store is unavailable; try again next minute.
                }
            }
            for (Player player : _hallPages.closeQuietSince(currentTime - _playerInactivityPeriod)) {
                boolean leftTables = leaveAwaitingTablesForLeavingPlayer(player);
                boolean leftQueues = leaveQueuesForLeavingPlayer(player);
                if (leftTables || leftQueues)
                    hallChanged();
            }

            removePlayersWhoDidNotReturn();

            for (Map.Entry<String, TournamentQueue> runningTournamentQueue : new HashMap<String, TournamentQueue>(
                    _tournamentQueues).entrySet()) {
                String tournamentQueueKey = runningTournamentQueue.getKey();
                TournamentQueue tournamentQueue = runningTournamentQueue.getValue();
                if (_shutdown && tournamentQueue.isPlayerMade())
                    continue; // no games may be started: it waits
                HallTournamentQueueCallback queueCallback = new HallTournamentQueueCallback();
                // If it's finished, remove it
                if (tournamentQueue.process(queueCallback, _collectionsManager)) {
                    _tournamentQueues.remove(tournamentQueueKey);
                    hallChanged();
                }
            }

            for (Map.Entry<String, Tournament> tournamentEntry : new HashMap<String, Tournament>(_runningTournaments)
                    .entrySet()) {
                Tournament runningTournament = tournamentEntry.getValue();
                if (_shutdown && runningTournament instanceof PlayerConstructedTournament)
                    continue;
                boolean changed = runningTournament.advanceTournament(new HallTournamentCallback(runningTournament),
                        _collectionsManager);
                if (runningTournament.getTournamentStage() == Tournament.Stage.FINISHED) {
                    _runningTournaments.remove(tournamentEntry.getKey());
                    if (_playerMadeEvents != null && runningTournament instanceof PlayerConstructedTournament made)
                        _playerMadeEvents.finished(made, _formatLibrary, name -> {
                            Player player = _playerDAO.getPlayer(name);
                            return player == null ? null : player.getId();
                        });
                }
                if (changed)
                    hallChanged();
            }

            if (_playerMadeEvents != null)
                _playerMadeEvents.store(_tournamentQueues.values(), _runningTournaments.values());

            // Create the leagues of any enabled league schedule that are within their lead time (cheap: the real
            // work runs at startup and then about hourly, see LeagueScheduleService.processDueSchedulesIfTime)
            if (_leagueScheduleService != null)
                _leagueScheduleService.processDueSchedulesIfTime();

            if (_tickCounter == 60 || forceRefresh) {
                _tickCounter = 0;
                List<TournamentQueueInfo> unstartedTournamentQueues = _tournamentService
                        .getUnstartedScheduledTournamentQueues(
                                System.currentTimeMillis() + _scheduledTournamentLoadTime);
                for (TournamentQueueInfo unstartedTournamentQueue : unstartedTournamentQueues) {
                    String scheduledTournamentId = unstartedTournamentQueue.getScheduledTournamentId();
                    if (!_tournamentQueues.containsKey(scheduledTournamentId)) {
                        ScheduledTournamentQueue scheduledQueue = new ScheduledTournamentQueue(scheduledTournamentId,
                                unstartedTournamentQueue.getCost(),
                                true, _tournamentService, unstartedTournamentQueue.getStartTime(),
                                unstartedTournamentQueue.getTournamentName(),
                                unstartedTournamentQueue.getFormat(), CollectionType.ALL_CARDS,
                                Tournament.Stage.PLAYING_GAMES,
                                _pairingMechanismRegistry
                                        .getPairingMechanism(unstartedTournamentQueue.getPlayOffSystem()),
                                _tournamentPrizeSchemeRegistry
                                        .getTournamentPrizes(unstartedTournamentQueue.getPrizeScheme()),
                                unstartedTournamentQueue.getMinimumPlayers());
                        _tournamentQueues.put(scheduledTournamentId, scheduledQueue);
                        hallChanged();
                    }
                }
            }
            _tickCounter++;

        } finally {
            _hallDataAccessLock.writeLock().unlock();
        }
    }

    private class HallTournamentQueueCallback implements TournamentQueueCallback {
        @Override
        public void createTournament(Tournament tournament) {
            _tournamentService.registerInMemoryTournament(tournament);
            _runningTournaments.put(tournament.getTournamentId(), tournament);
        }
    }

    private class HallTournamentCallback implements TournamentCallback {
        private Tournament _tournament;
        private int _decisionTimeoutSeconds = 300; // 5 minutes
        private int _timePerPlayerMinutes = 50;

        private HallTournamentCallback(Tournament tournament) {
            _tournament = tournament;
        }

        @Override
        public void createGame(String playerOne, SwccgDeck deckOne, String playerTwo, SwccgDeck deckTwo,
                boolean allowSpectators) {
            final SwccgGameParticipant[] participants = new SwccgGameParticipant[2];
            participants[0] = new SwccgGameParticipant(playerOne, deckOne);
            participants[1] = new SwccgGameParticipant(playerTwo, deckTwo);
            createGameInternal(participants, allowSpectators);
        }

        private void createGameInternal(final SwccgGameParticipant[] participants, final boolean allowSpectators) {
            _hallDataAccessLock.writeLock().lock();
            try {
                if (_operational && !_shutdown) {
                    boolean privateEvent = _tournament instanceof PlayerConstructedTournament
                            && ((PlayerConstructedTournament) _tournament).isPrivateEvent();
                    final SwccgGameMediator[] captured = new SwccgGameMediator[1];
                    String tableId = new SwccgUuid().generateNewTableId();
                    PairSaves pairSaves = _pairSaves;
                    if (pairSaves != null) {
                        GameSaveHeader saved = pairSaves.saveBetween(participants[0].getPlayerId(), participants[1].getPlayerId());
                        if (saved != null && (_tournament.getTournamentName() == null
                                || _tournament.getTournamentName().equals(saved.tournamentName)))
                            return;
                    }
                    HallServer.this.createGame(null, null, tableId, participants,
                            new GameResultListener() {
                                @Override
                                public void gameFinished(String winnerPlayerId, String winReason,
                                        Map<String, String> loserPlayerIdsWithReasons, String winnerSide,
                                        String loserSide) {
                                    String loser = loserPlayerIdsWithReasons.keySet().iterator().next();
                                    TournamentGameScore score = null;
                                    SwccgGameMediator mediator = captured[0];
                                    if (mediator != null) {
                                        score = TournamentGameScore.fromPiles(
                                                mediator.getLifeForceRemaining(winnerPlayerId),
                                                mediator.getHandCount(winnerPlayerId),
                                                mediator.getLostPileCount(winnerPlayerId),
                                                mediator.getHandCount(loser),
                                                mediator.getLostPileCount(loser),
                                                winReason);
                                    }
                                    _tournament.reportGameFinished(winnerPlayerId, loser, winnerSide, loserSide, score);
                                }

                                @Override
                                public void gameCancelled() {
                                    createGameInternal(participants, allowSpectators);
                                }
                            }, eventFormat(_tournament.getFormat(), _tournament.getGameSetup(_formatLibrary)),
                            _tournament.getTournamentName(), null,
                            allowSpectators && !privateEvent, false, false, false, false, _decisionTimeoutSeconds,
                            _timePerPlayerMinutes, privateEvent, null, null, null, true,
                            mediator -> applyEventSetup(mediator, _tournament.getGameSetup(_formatLibrary)));
                    RunningTable table = _runningTables.get(tableId);
                    if (table != null)
                        captured[0] = table.getSwccgoGameMediator();
                } else if (_tournament instanceof PlayerConstructedTournament) {
                    ((PlayerConstructedTournament) _tournament).gameNotStarted(participants[0].getPlayerId(),
                            participants[1].getPlayerId());
                }
            } finally {
                _hallDataAccessLock.writeLock().unlock();
            }
        }

        @Override
        public void broadcastMessage(String message) {
            sendTournamentMessage("TournamentSystem", message);
        }

        @Override
        public void broadcastMessage(String message, Collection<String> toWhom) {
            if (toWhom == null || toWhom.isEmpty()) {
                broadcastMessage(message);
                return;
            }
            StringBuilder from = new StringBuilder("TournamentSystemTo:");
            boolean first = true;
            for (String user : toWhom) {
                if (user == null || user.isEmpty())
                    continue;
                if (!first)
                    from.append(";");
                first = false;
                from.append(user);
            }
            if (first) {
                broadcastMessage(message);
                return;
            }
            sendTournamentMessage(from.toString(), message);
        }

        private void sendTournamentMessage(String from, String message) {
            try {
                _hallChat.sendMessage(from, message, true);
            } catch (PrivateInformationException exp) {
                // Ignore, sent as admin
            } catch (ChatCommandErrorException e) {
                // Ignore, no command
            }
        }
    }
}
