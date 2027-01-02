package com.gempukku.swccgo.game;

import com.gempukku.swccgo.achievements.AchievementAward;
import com.gempukku.swccgo.achievements.AchievementAwardDAO;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.AchievementGrants;
import com.gempukku.swccgo.achievements.EarnedAchievement;
import com.gempukku.swccgo.lrevent.SeasonGames;
import com.gempukku.swccgo.bugreport.BugReports;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.BigGameDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.DecisionRecords;
import com.gempukku.swccgo.game.save.GameResumer;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.GameSaveIncompatibleException;
import com.gempukku.swccgo.game.save.KeptDecisions;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.lrevent.LongRunningEventService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.gempukku.swccgo.game.seats.FinishOrder;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.league.NewSealedLeagueData;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import com.gempukku.swccgo.draft2.SoloDraftDefinitions;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.util.*;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

public class GameRecorder implements DecisionRecords {
    private static final Logger LOG = LogManager.getLogger(GameRecorder.class);
    private static String _possibleChars = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static int _charsCount = _possibleChars.length();
    /** The folder and player id of the public spectator view. Nobody sits under this name. */
    public static final String PUBLIC_VIEW = "~public";
    /**
     * The folder of the all-hands view: every card face up. It is recorded with every game, and not served yet: who may
     * see it depends on the event's publication rules, and the page does not show every hand yet.
     */
    public static final String ALL_VIEW = "~all";
    /**
     * The folder of a game's one replay link, {@code ~game$<game id>}. The link opens any view of the game that was
     * recorded: each seat, and the public view. Which views there are is kept in {@code ~games/<game id>.json}.
     */
    public static final String GAME_LINK = "~game";
    private static final String GAME_VIEWS = "~games";

    /** One view of a recorded game: the seat it was seen from (or {@link #PUBLIC_VIEW}), and the recording that holds it. */
    public static final class View {
        public String name;
        public String folder;
        public String recording;
    }

    /** The views of one recorded game. */
    public static final class GameViews {
        public String gameId;
        /**
         * A casual game: anyone with the link may see all hands once it is over. A league or tournament game keeps all
         * hands closed until the event publishes, which the game link does not know yet.
         */
        public boolean openHands;
        /**
         * {@code tournament} while that regular tournament is the one this game belongs to. Anything else, including a
         * league, a casual game, and a file written before this field, is decided by {@link #openHands} and the seats.
         */
        public String kind;
        /** The tournament id, when {@link #kind} is {@code tournament}. */
        public String tournament;
        public List<View> views = new ArrayList<>();
    }
    /** How the ids of replays start that are kept only for a report. */
    private static final String REPORTED = "reported-";
    private static final java.util.regex.Pattern REPORTED_ID = java.util.regex.Pattern.compile("([^$/\\\\.]+)\\$(" + REPORTED + "[a-z0-9]{16})");

    private GameHistoryService _gameHistoryService;
    private SoloDraftDefinitions _soloDraftDefinitions;
    private final PlayerDAO _playerDAO;
    private final File _replayRoot;
    private boolean _unfinishedCleared;
    /** True once startup has chosen which unfinished replays a saved game will continue. */
    private boolean _keepSavedReplays;
    private AchievementAwardDAO _awardDAO;
    private LongRunningEventService _leagueEvents;
    private com.gempukku.swccgo.tournament.TournamentService _tournaments;
    private BugReports _bugReports;
    /** Replays still growing on disk, so a restart can flush them before the process stops. */
    private final List<ReplayOnDisk> _openSeatReplays = Collections.synchronizedList(new ArrayList<>());
    /** Decision logs kept after the game ends. No time limit, and a failed resume does not delete them. */
    private final KeptDecisions _decisions = new KeptDecisions(this::replayRoot);

    /** Awards are written after history. Null leaves finished games unchanged. ticket 1447. */
    public void setAchievementAwardDAO(AchievementAwardDAO awardDAO) {
        _awardDAO = awardDAO;
    }

    /** Null leaves a finished league game off the standings. The game itself still saves. */
    public void setLeagueEvents(LongRunningEventService leagueEvents) {
        _leagueEvents = leagueEvents;
    }

    /** Null treats a recorded tournament as still being played, so the other seat and all hands stay closed. */
    public void setTournaments(com.gempukku.swccgo.tournament.TournamentService tournaments) {
        _tournaments = tournaments;
    }

    /** Null leaves the reports about a game without its replays. */
    public void setBugReports(BugReports bugReports) {
        _bugReports = bugReports;
    }

    /** @param recordings player name to replay */
    private void tellReplays(SwccgGameMediator game, Map<String, String> recordings) {
        List<String> ids = new ArrayList<>();
        // By folder, not by name: a link stays right when a player is renamed
        recordings.forEach((player, recording) -> ids.add(folderFor(player) + "$" + recording));
        tellReplays(game, ids);
    }

    private void tellReplays(SwccgGameMediator game, List<String> ids) {
        List<String> all = new ArrayList<>(game.getReplayIds());
        for (String id : ids)
            if (!all.contains(id))
                all.add(id);
        game.setReplayIds(all);
        if (_bugReports != null)
            _bugReports.replaysKept(game.getGameId(), ids);
    }

    /** A visitor's game is over: nothing of it is recorded, but what they earned waits for the account they may make (ticket 1990). */
    public void keepForGuest(SwccgGameMediator mediator, String guestId) {
        if (_awardDAO == null)
            return;
        java.util.Set<String> ids = new java.util.LinkedHashSet<>();
        for (EarnedAchievement earned : mediator.getEarnedAchievements())
            if (guestId.equals(earned.playerId()) && AchievementCatalog.ids().contains(earned.achievementId()))
                ids.add(earned.achievementId());
        try {
            _awardDAO.keepForGuest(guestId, ids, System.currentTimeMillis());
        } catch (RuntimeException ex) {
            LOG.warn("A visitor's achievements were not kept", ex);
        }
    }

    /** One lookup for a new game. Null when awards are not stored. */
    public PriorAwardLookup priorAwards() {
        if (_playerDAO == null || _awardDAO == null)
            return null;
        return new PriorAwardLookup(_playerDAO, _awardDAO);
    }

    public GameRecorder(GameHistoryService gameHistoryService,
                        SoloDraftDefinitions soloDraftDefinitions) {
        this(gameHistoryService, soloDraftDefinitions, null, null);
    }

    /**
     * @param playerDAO  when set, replays of players with an account are filed under {@code replays/<account id>/}
     *                   (ticket 264), so a rename never loses them; others (bots, guests) stay under the name
     * @param replayRoot the replays folder; null means {@code <application.root>/replays}
     */
    public GameRecorder(GameHistoryService gameHistoryService, SoloDraftDefinitions soloDraftDefinitions,
                        PlayerDAO playerDAO, File replayRoot) {
        _gameHistoryService = gameHistoryService;
        _soloDraftDefinitions = soloDraftDefinitions;
        _playerDAO = playerDAO;
        _replayRoot = replayRoot;
    }

    private String randomUid() {
        int length = 16;
        char[] chars = new char[length];
        Random rnd = new Random();
        for (int i = 0; i < length; i++)
            chars[i] = _possibleChars.charAt(rnd.nextInt(_charsCount));

        return new String(chars);
    }

    /**
     * @param playerId the name in the replay link: the viewer's current name (the history page) or the name shown at
     *                 the table. Looked up, in order, under the current account's id, under the id of whoever sat at
     *                 the table with that name in that game, then under the name (bots, guests, not yet moved).
     */
    public InputStream getRecordedGame(String playerId, String gameId) throws IOException {
        return getRecordedGame(playerId, gameId, null);
    }

    /**
     * As {@link #getRecordedGame(String, String)}. For a game link ({@link #GAME_LINK}), {@code view} names the seat,
     * or {@link #PUBLIC_VIEW}; null opens the public view.
     */
    public InputStream getRecordedGame(String playerId, String gameId, String view) throws IOException {
        File file = GAME_LINK.equals(playerId) ? gameViewFile(gameId, view) : seatFile(playerId, gameId);
        if (file == null)
            return null;
        // A replay is a bare deflate stream, whatever its name says; one put here by hand may be a real gzip file
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(file));
        in.mark(2);
        boolean gzip = in.read() == 0x1f && in.read() == 0x8b;
        in.reset();
        return gzip ? new java.util.zip.GZIPInputStream(in) : new InflaterInputStream(in);
    }

    /**
     * The rules the recorded game was played with, as the server wrote them down then ({@code GameSetup.summaryJson});
     * empty when the recording has none, as before they were saved. Only the start of the recording is read.
     *
     * @throws java.io.FileNotFoundException when there is no such recording
     */
    public String getRecordedRules(String playerId, String gameId) throws IOException {
        return getRecordedRules(playerId, gameId, null);
    }

    public String getRecordedRules(String playerId, String gameId, String view) throws IOException {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        try (InputStream in = getRecordedGame(playerId, gameId, view)) {
            if (in == null)
                throw new java.io.FileNotFoundException(gameId);
            XMLStreamReader reader = factory.createXMLStreamReader(in);
            reader.nextTag();
            String rules = reader.getAttributeValue(null, "rules");
            return rules == null ? "" : rules;
        } catch (XMLStreamException exp) {
            throw new IOException("The start of the recording can't be read", exp);
        }
    }

    /** A game that is not part of a league or a tournament. */
    private static boolean casual(League league, String tournament) {
        return league == null && (tournament == null || tournament.isBlank() || "Casual".equals(tournament));
    }

    /** The views recorded for a game, as JSON for the replay page, or null when the game has no game link. */
    public String getGameViews(String gameId) {
        GameViews views = readGameViews(gameId);
        if (views == null)
            return null;
        List<String> names = new ArrayList<>();
        for (View view : views.views)
            if (maySee(views, view.name) && getRecordingFile(view.folder, view.recording).isFile())
                names.add(view.name);
        Map<String, Object> answer = new LinkedHashMap<>();
        answer.put("views", names);
        answer.put("public", PUBLIC_VIEW);
        return new com.google.gson.Gson().toJson(answer);
    }

    private File gameViewsFile(String gameId) {
        return new File(new File(replayRoot(), GAME_VIEWS), gameId.replaceAll("[^A-Za-z0-9._~-]", "_") + ".json");
    }

    private GameViews readGameViews(String gameId) {
        File file = gameViewsFile(gameId);
        if (gameId == null || !file.isFile())
            return null;
        try {
            return new com.google.gson.Gson().fromJson(java.nio.file.Files.readString(file.toPath(), java.nio.charset.StandardCharsets.UTF_8), GameViews.class);
        } catch (IOException | RuntimeException exp) {
            LOG.error("The views of game " + gameId + " can't be read", exp);
            return null;
        }
    }

    /** The recording of one view of a game link; the public view when none is named. Null when there is none. */
    private File gameViewFile(String gameId, String view) {
        GameViews views = readGameViews(gameId);
        if (views == null)
            return null;
        String wanted = view == null || view.isEmpty() ? PUBLIC_VIEW : view;
        File open = maySee(views, wanted) ? viewFile(views, wanted) : null;
        if (open != null || PUBLIC_VIEW.equals(wanted))
            return open;
        // A name that is not a seat of this game, such as a player renamed since, gets the public view.
        // A seat that is closed is not found.
        if (viewFile(views, wanted) != null)
            return null;
        return viewFile(views, PUBLIC_VIEW);
    }

    /**
     * One seat's own recording. While its tournament is still being played, only that recording's own unguessable id
     * opens it. The game id does not.
     */
    private File seatFile(String playerId, String recordingId) {
        GameViews views = readGameViews(recordingId);
        if (views != null && tournamentClosed(views))
            return null;
        return findRecordingFile(playerId, recordingId);
    }

    /**
     * The link a player opens for their own recording. A tournament that is still being played uses that recording's
     * own id. Every other game uses the shared game link.
     */
    public String ownReplayLink(String folder, String recordingId) {
        if (folder == null || recordingId == null)
            return null;
        if (readGameViews(recordingId) == null && findRecordingFile(folder, recordingId) != null)
            return folder + "$" + recordingId;
        return GAME_LINK + "$" + recordingId;
    }

    /** Whether the shared game link may open that view. A tournament still being played offers Spectator only. */
    private boolean maySee(GameViews views, String view) {
        return PUBLIC_VIEW.equals(view) || !tournamentClosed(views);
    }

    private boolean tournamentClosed(GameViews views) {
        if (views.kind == null || !"tournament".equals(views.kind))
            return false;
        if (_tournaments == null || views.tournament == null)
            return true;
        com.gempukku.swccgo.tournament.Tournament tournament = _tournaments.getTournamentById(views.tournament);
        return tournament == null || tournament.getTournamentStage() != com.gempukku.swccgo.tournament.Tournament.Stage.FINISHED;
    }

    /** The live tournament of that name, or null when the name is not a regular tournament. */
    private com.gempukku.swccgo.tournament.Tournament tournamentNamed(String name) {
        if (_tournaments == null || name == null || name.isBlank() || "Casual".equals(name))
            return null;
        for (com.gempukku.swccgo.tournament.Tournament tournament : _tournaments.getLiveTournaments())
            if (name.equals(tournament.getTournamentName()))
                return tournament;
        return null;
    }

    /** A regular tournament that has not finished: its seat recordings get ids of their own. */
    private boolean secretSeats(League league, String event) {
        com.gempukku.swccgo.tournament.Tournament held = league == null ? tournamentNamed(event) : null;
        return held != null && held.getTournamentStage() != com.gempukku.swccgo.tournament.Tournament.Stage.FINISHED;
    }

    private File viewFile(GameViews views, String name) {
        for (View each : views.views)
            if (each.name.equals(name)) {
                File file = getRecordingFile(each.folder, each.recording);
                return file.isFile() ? file : null;
            }
        return null;
    }

    /**
     * Keeps which recording holds each view of a finished game, so one link opens them all. A failure here leaves the
     * recordings as they are; only the game link is missing.
     * @param recordings seat name to recording id, as saved; the public view is added under the game id
     */
    private void keepGameViews(String gameId, Map<String, String> recordings, boolean withPublicView, boolean openHands, League league, String event) {
        keepGameViews(gameId, recordings, withPublicView, openHands, league, event, gameId);
    }

    private void keepGameViews(String gameId, Map<String, String> recordings, boolean withPublicView, boolean openHands, League league, String event, String allId) {
        if (gameId == null || gameId.isEmpty())
            return;
        try {
            GameViews views = new GameViews();
            views.gameId = gameId;
            com.gempukku.swccgo.tournament.Tournament held = league == null ? tournamentNamed(event) : null;
            views.kind = held == null ? "open" : "tournament";
            views.tournament = held == null ? null : held.getTournamentId();
            views.openHands = held == null;
            recordings.forEach((player, recording) -> {
                if (PUBLIC_VIEW.equals(player) || ALL_VIEW.equals(player) || recording == null)
                    return;
                View view = new View();
                view.name = player;
                view.folder = folderFor(player);
                view.recording = recording;
                views.views.add(view);
            });
            if (withPublicView) {
                View view = new View();
                view.name = PUBLIC_VIEW;
                view.folder = PUBLIC_VIEW;
                view.recording = gameId;
                views.views.add(view);
            }
            if (allId != null && getRecordingFile(ALL_VIEW, allId).isFile()) {
                View view = new View();
                view.name = ALL_VIEW;
                view.folder = ALL_VIEW;
                view.recording = allId;
                views.views.add(view);
            }
            File file = gameViewsFile(gameId);
            file.getParentFile().mkdirs();
            java.nio.file.Files.writeString(file.toPath(), new com.google.gson.Gson().toJson(views), java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException exp) {
            LOG.error("Game " + gameId + " has no game link", exp);
        }
    }

    File findRecordingFile(String name, String gameId) {
        Integer current = accountId(name);
        if (current != null) {
            File file = getRecordingFile(String.valueOf(current), gameId);
            if (file.isFile())
                return file;
        }
        Integer owner = _gameHistoryService != null ? _gameHistoryService.getRecordingOwnerId(name, gameId) : null;
        if (owner != null) {
            File file = getRecordingFile(String.valueOf(owner), gameId);
            if (file.isFile())
                return file;
        }
        File legacy = getRecordingFile(name, gameId);
        return legacy.isFile() ? legacy : null;
    }

    private Integer accountId(String name) {
        if (_playerDAO == null || name == null)
            return null;
        Player player = _playerDAO.getPlayer(name, true);
        return player != null && name.equals(player.getName()) ? player.getId() : null;
    }

    /** The replay folder for a seat: the account id when the name belongs to an account, else the name itself. */
    String folderFor(String name) {
        Integer id = accountId(name);
        return id != null ? String.valueOf(id) : name;
    }

    public GameRecordingInProgress recordGame(SwccgGameMediator swccgoGame, final String formatName, final String tournament, final Map<String, String> deckNames) {
        return recordGame(swccgoGame, formatName, tournament, deckNames, Collections.<String, String>emptyMap());
    }

    /**
     * @param accountNames seat id to account name, for seats that count for an account under another name (a guest
     *                     who signed up mid-game); the replay and history are filed under the account
     */
    public GameRecordingInProgress recordGame(SwccgGameMediator swccgoGame, final String formatName, final String tournament, final Map<String, String> deckNames,
                                              final Map<String, String> accountNames) {
        final Date startData = swccgoGame.getStarted();
        // What was played before this recording began: before a restart, or before the game became an account's
        final DecisionLog playedBefore = _decisions.read(swccgoGame.getGameId());
        final GameSaveHeader headerBefore = playedBefore == null ? null : _decisions.readHeader(swccgoGame.getGameId());
        final Map<String, GameCommunicationChannel> recordingChannels = new HashMap<String, GameCommunicationChannel>();
        final CardInfoRecording cardInfos = new CardInfoRecording(swccgoGame);
        for (SwccgGameParticipant player : swccgoGame.getPlayersPlaying()) {
            String playerId = player.getPlayerId();
            GameCommunicationChannel recordChannel = cardInfos.channelFor(playerId);
            swccgoGame.addGameStateListener(playerId, recordChannel);
            recordingChannels.put(playerId, recordChannel);
        }
        final GameCommunicationChannel publicView = cardInfos.channelFor(PUBLIC_VIEW);
        swccgoGame.addGameStateListener(PUBLIC_VIEW, publicView);
        final GameCommunicationChannel allView = cardInfos.channelFor(ALL_VIEW).showingAllCards();
        swccgoGame.addGameStateListener(ALL_VIEW, allView);
        final SwccgGameMediator mediator = swccgoGame;
        final String leagueType = mediator.getLeague()==null?"":mediator.getLeague().getType();
        final String sealedLeagueType = ((mediator.getLeague()==null||mediator.getLeague().getLeagueData(_soloDraftDefinitions)==null||!mediator.getLeague().getLeagueData(_soloDraftDefinitions).isSealed()))?"":((NewSealedLeagueData)mediator.getLeague().getLeagueData(_soloDraftDefinitions)).getSealedLeagueType().getHumanReadable();

        return new GameRecordingInProgress() {
            @Override
            public void finishRecording(String winner, String winReason, String loser, String loseReason) {
                if (headerBefore != null && playedBefore.size() > 0) {
                    Map<String, GameCommunicationChannel> views = new HashMap<>(recordingChannels);
                    views.put(PUBLIC_VIEW, publicView);
                    views.put(ALL_VIEW, allView);
                    putEarlierPart(mediator, headerBefore, playedBefore, views);
                }
                Map<String, GameCommunicationChannel> byAccount = new HashMap<String, GameCommunicationChannel>();
                for (Map.Entry<String, GameCommunicationChannel> e : recordingChannels.entrySet())
                    byAccount.put(accountName(e.getKey()), e.getValue());
                boolean secret = secretSeats(mediator.getLeague(), tournament);
                Map<String, String> playerRecordingId = saveRecordedChannels(mediator.getGameId(), byAccount, mediator.getGameRulesSummary(), secret);
                savePublicReplay(mediator, publicView);
                String allId = saveView(mediator, ALL_VIEW, allView, secret);
                keepGameViews(mediator.getGameId(), playerRecordingId, true, casual(mediator.getLeague(), tournament), mediator.getLeague(), tournament, allId);
                tellReplays(mediator, playerRecordingId);
                if (mediator.getGameId() != null)
                    tellReplays(mediator, List.of(GAME_LINK + "$" + mediator.getGameId()));
                String winnerName = accountName(winner);
                String loserName = accountName(loser);
                int gameId = _gameHistoryService.addGameHistory(winnerName, loserName, winReason, loseReason, playerRecordingId.get(winnerName), playerRecordingId.get(loserName), formatName, tournament, deckNames.get(winner), deckNames.get(loser), mediator.getDeckArchetypeLabel(winner), mediator.getDeckArchetypeLabel(loser), mediator.getWinningSideString(), mediator.getDeckString(Side.DARK), mediator.getDeckString(Side.LIGHT), leagueType, sealedLeagueType, startData, new Date(),
                        mediator.getGameSetup() != null && !mediator.getGameSetup().isDefault() ? mediator.getGameSetup().toJson() : null);
                saveAchievements(mediator, gameId, winnerName, loserName, tournament, leagueType);
                saveLeagueResult(mediator, gameId, winnerName, loserName, winReason, leagueScore(mediator, winner, loser, winReason));
            }

            /** The differential and lost-pile differential of a league game (#1433 R1), or null if unreadable. */
            private com.gempukku.swccgo.lrevent.LongRunningEventService.GameScore leagueScore(
                    SwccgGameMediator mediator, String winner, String loser, String winReason) {
                if (mediator.getLeaguePairingId() == null)
                    return null;
                try {
                    com.gempukku.swccgo.tournament.TournamentGameScore score = com.gempukku.swccgo.tournament.TournamentGameScore.fromPiles(
                            mediator.getLifeForceRemaining(winner), mediator.getHandCount(winner),
                            mediator.getLostPileCount(winner), mediator.getHandCount(loser),
                            mediator.getLostPileCount(loser), winReason);
                    return new com.gempukku.swccgo.lrevent.LongRunningEventService.GameScore(
                            score.getWinnerDifferential(), score.getLoserLostPile() - score.getWinnerLostPile(), winReason);
                } catch (RuntimeException ex) {
                    LOG.warn("League game score could not be read", ex);
                    return null;
                }
            }

            private void saveLeagueResult(SwccgGameMediator mediator, int gameId, String winnerName, String loserName, String winReason,
                                          com.gempukku.swccgo.lrevent.LongRunningEventService.GameScore score) {
                if (_leagueEvents == null || mediator.getLeaguePairingId() == null)
                    return;
                if (gameId <= 0 || "Game cancelled due to error".equals(winReason)) {
                    // No result: free the pairing so the players can start it again (#1432).
                    try {
                        _leagueEvents.releaseTable(mediator.getLeaguePairingId(),
                                com.gempukku.swccgo.lrevent.LongRunningEventService.SYSTEM,
                                "The game ended without a result (" + (winReason == null ? "cancelled" : winReason) + ")");
                    } catch (RuntimeException ignored) {
                        // Already released or no longer open.
                    }
                    return;
                }
                Integer winnerId = accountId(winnerName);
                Integer loserId = accountId(loserName);
                if (winnerId == null || loserId == null)
                    return;
                try {
                    _leagueEvents.recordFinishedGame(mediator.getLeaguePairingId(), winnerId, loserId, String.valueOf(gameId), score);
                } catch (RuntimeException ex) {
                    LOG.warn("League result was not saved for game {}", gameId, ex);
                    return;
                }
                try {
                    awardTenGames(mediator.getLeaguePairingId(), gameId, winnerId);
                    awardTenGames(mediator.getLeaguePairingId(), gameId, loserId);
                } catch (RuntimeException ex) {
                    LOG.warn("Ten Games was not saved for game {}", gameId, ex);
                }
            }

            private void saveAchievements(SwccgGameMediator mediator, int gameId, String winnerName, String loserName, String tournament, String leagueType) {
                // Bot games give no achievements, except a sabacc table, where the punter's are kept (#1670)
                com.gempukku.swccgo.logic.sabacc.SabaccTable sabaccTable = mediator.getSabaccTable();
                // and a Podrace, where the person's are kept
                com.gempukku.swccgo.logic.podrace.PodraceTable podraceTable = mediator.getPodraceTable();
                // and a lightsaber match, the same
                com.gempukku.swccgo.logic.lightsaber.LightsaberTable lightsaberTable = mediator.getLightsaberTable();
                if (_awardDAO == null || gameId <= 0 || (mediator.isBotGame() && sabaccTable == null && podraceTable == null && lightsaberTable == null))
                    return;
                Integer winnerId = accountId(winnerName);
                Integer loserId = accountId(loserName);
                Map<String, Integer> accounts = new HashMap<String, Integer>();
                for (EarnedAchievement earned : mediator.getEarnedAchievements()) {
                    Integer id = accountId(accountName(earned.playerId()));
                    if (id != null)
                        accounts.put(earned.playerId(), id);
                }
                try {
                    if (sabaccTable != null && sabaccTable.isBetweenPlayers()) {
                        for (Integer person : new Integer[]{winnerId, loserId})
                            _awardDAO.insertIgnore(AchievementGrants.decideForPlayer(person, tournament, leagueType, gameId, System.currentTimeMillis(), mediator.getEarnedAchievements(), accounts, AchievementCatalog.ids()));
                        return;
                    }
                    if (sabaccTable != null) {
                        String dealer = sabaccTable.getDealerPlayerId();
                        Integer punterId = accountId(accountName(dealer.equals(winnerName) ? loserName : winnerName));
                        _awardDAO.insertIgnore(AchievementGrants.decideForPlayer(punterId, tournament, leagueType, gameId, System.currentTimeMillis(), mediator.getEarnedAchievements(), accounts, AchievementCatalog.ids()));
                        return;
                    }
                    if (podraceTable != null) {
                        for (com.gempukku.swccgo.logic.podrace.PodraceRacer racer : podraceTable.getRacers())
                            if (!racer.isAi())
                                _awardDAO.insertIgnore(AchievementGrants.decideForPlayer(accountId(accountName(racer.getSeat())), tournament, leagueType, gameId, System.currentTimeMillis(), mediator.getEarnedAchievements(), accounts, AchievementCatalog.ids()));
                        return;
                    }
                    if (lightsaberTable != null) {
                        for (com.gempukku.swccgo.logic.lightsaber.Duelist duelist : lightsaberTable.getDuelists())
                            if (!duelist.isAi())
                                _awardDAO.insertIgnore(AchievementGrants.decideForPlayer(accountId(accountName(duelist.getSeat())), tournament, leagueType, gameId, System.currentTimeMillis(), mediator.getEarnedAchievements(), accounts, AchievementCatalog.ids()));
                        return;
                    }
                    _awardDAO.insertIgnore(AchievementGrants.decide(winnerId, loserId, tournament, leagueType, gameId, System.currentTimeMillis(), mediator.getEarnedAchievements(), accounts, AchievementCatalog.ids()));
                } catch (RuntimeException ex) {
                    LOG.warn("Achievement awards were not saved for game {}", gameId, ex);
                }
            }

            private String accountName(String playerId) {
                String account = accountNames.get(playerId);
                return account != null ? account : playerId;
            }
        };
    }

    /** Makes a game again from its header, not started yet. */
    private volatile java.util.function.Function<GameSaveHeader, SaveRoot> _gamesAgain;

    /** Null leaves the replay of a game that went on after a restart without its first part. */
    public void setGamesAgain(java.util.function.Function<GameSaveHeader, SaveRoot> gamesAgain) {
        _gamesAgain = gamesAgain;
    }

    /**
     * Plays what was played before once more, from its decision record, and puts what each view was sent then before the rest.
     * When the cards play another way now, the views have the game up to there.
     */
    private void putEarlierPart(SwccgGameMediator game, GameSaveHeader header, DecisionLog log, Map<String, GameCommunicationChannel> views) {
        if (_gamesAgain == null)
            return;
        try {
            SaveRoot root = _gamesAgain.apply(header);
            SwccgGameMediator again = new SwccgGameMediator(game.getGameId(), null, game.getPlayersPlaying().toArray(new SwccgGameParticipant[0]), root, 0,
                    false, false, false, false, 0, true);
            again.getGameState().setLooks(game.getGameState().getLooks());
            CardInfoRecording cardInfos = new CardInfoRecording(again);
            Map<String, GameCommunicationChannel> earlier = new HashMap<>();
            for (String view : views.keySet()) {
                GameCommunicationChannel channel = cardInfos.channelFor(view);
                again.addGameStateListener(view, ALL_VIEW.equals(view) ? channel.showingAllCards() : channel);
                earlier.put(view, channel);
            }
            try {
                root.game().startGame();
                GameResumer.replay(root, log.getEntries(), 0);
            } catch (GameSaveIncompatibleException | RuntimeException | StackOverflowError exp) {
                LOG.warn("The first part of the replay of game " + game.getGameId() + " ends early: " + exp);
            }
            views.forEach((view, channel) -> channel.putBefore(earlier.get(view).consumeGameEvents()));
        } catch (RuntimeException exp) {
            LOG.error("The replay of game " + game.getGameId() + " has no first part", exp);
        }
    }

    /**
     * Keeps a game for more than two players, once it is won or called off, for the history of everyone with an
     * account. Each seat, including a bot, gets its own replay, and so does the public spectator view. Card inspect
     * details are written as in a game for two. A game that goes on after a restart keeps writing the same file, so
     * the replay still starts at the beginning. It goes to {@link BigGameDAO} and nowhere else: no statistics,
     * achievements or league results.
     */
    public void recordSeats(SwccgGameMediator game, SeatPlan plan, String event, Date start) {
        if (_gameHistoryService == null || !_gameHistoryService.keepsBigGames())
            return;
        Map<String, Integer> accounts = new HashMap<>();
        Map<String, ReplayOnDisk> replays = new LinkedHashMap<>();
        Map<String, String> deckNames = new HashMap<>();
        CardInfoRecording cardInfos = new CardInfoRecording(game);
        for (SwccgGameParticipant participant : game.getPlayersPlaying()) {
            String player = participant.getPlayerId();
            deckNames.put(player, participant.getDeck().getDeckName());
            Integer account = Player.isBot(player) ? null : accountId(player);
            if (account != null)
                accounts.put(player, account);
            openSeatReplay(game, replays, player, unfinishedSeatFile(game.getGameId(), player, account), cardInfos);
        }
        openSeatReplay(game, replays, PUBLIC_VIEW, new File(unfinishedReplays(), game.getGameId() + "-public.xml"), cardInfos);
        openSeatReplay(game, replays, ALL_VIEW, new File(unfinishedReplays(), game.getGameId() + "-all.xml"), cardInfos);
        game.addGameResultListener(new GameResultListener() {
            private boolean _kept;

            @Override
            public void gameFinished(String winner, String winReason, Map<String, String> losers, String winnerSide, String loserSide) {
            }

            @Override
            public void gameFinishedForSeats(SeatPlan seats, List<String> winners, String winReason, Map<String, String> losers) {
                keep(false);
            }

            @Override
            public void gameCancelled() {
                keep(true);
            }

            private void keep(boolean cancelled) {
                if (_kept)
                    return;
                _kept = true;
                try {
                    Map<String, String> recordings = finishReplays(game, replays, secretSeats(game.getLeague(), event));
                    keepGameViews(game.getGameId(), recordings, recordings.containsKey(PUBLIC_VIEW), casual(game.getLeague(), event), game.getLeague(), event, recordings.get(ALL_VIEW));
                    tellReplays(game, recordings);
                    tellReplays(game, List.of(GAME_LINK + "$" + game.getGameId()));
                    List<BigGameDAO.Seat> stored = new ArrayList<>();
                    if (cancelled) {
                        for (SeatPlan.Seat seat : plan.getSeats()) {
                            String player = seat.getPlayerId();
                            stored.add(seatRow(game, seat, player, accounts.get(player), deckNames.get(player), 0, "Cancelled", recordings.get(player)));
                        }
                    } else {
                        for (FinishOrder.Place place : game.getFinishOrder())
                            for (String player : place.players()) {
                                SeatPlan.Seat seat = plan.getSeat(player);
                                stored.add(seatRow(game, seat, player, accounts.get(player), deckNames.get(player), place.place(),
                                        game.getOutBecause(player), recordings.get(player)));
                            }
                    }
                    stored.sort(Comparator.comparing(BigGameDAO.Seat::seat));
                    String shown = cancelled ? cancelled(event) : event;
                    _gameHistoryService.addBigGame(new BigGameDAO.Game(game.getGameId(), plan.getMode().getId(), game.getFormat().getName(), shown,
                            start, new Date(), game.getGameSetup() == null ? null : game.getGameSetup().toJson(), stored));
                } catch (RuntimeException exp) {
                    LOG.error("Game " + game.getGameId() + " for more than two players is missing in the history", exp);
                }
            }
        });
    }

    private static String cancelled(String event) {
        return event == null || event.isBlank() ? "Cancelled" : event + " (cancelled)";
    }

    /**
     * A saved game for more than two players that does not go on after a restart: its cards play another way now, or only
     * bots were left in it. It is kept as a game that was called off, with the replays up to where it stopped.
     * @param format the format's name
     * @param rules  the rules it was played with, for its replays; null when unknown
     */
    public void keepStoppedSeats(GameSaveHeader header, String format, String rules) {
        if (_gameHistoryService == null || !_gameHistoryService.keepsBigGames())
            return;
        SeatPlan plan = header.toSeatPlan();
        boolean secret = secretSeats(null, header.tournamentName);
        Map<String, File> files = new LinkedHashMap<>();
        Map<String, Integer> accounts = new HashMap<>();
        for (GameSaveHeader.Seat seat : header.seats) {
            Integer account = Player.isBot(seat.playerId) ? null : accountId(seat.playerId);
            accounts.put(seat.playerId, account);
            files.put(seat.playerId, unfinishedSeatFile(header.gameId, seat.playerId, account));
        }
        files.put(PUBLIC_VIEW, new File(unfinishedReplays(), header.gameId + "-public.xml"));
        files.put(ALL_VIEW, new File(unfinishedReplays(), header.gameId + "-all.xml"));
        Map<String, String> recordings = new HashMap<>();
        files.forEach((view, file) -> {
            if (!file.isFile())
                return;
            String folder = folderFor(view);
            String id = PUBLIC_VIEW.equals(view) ? header.gameId : secret ? getRecordingId(folder) : recordingIdFor(folder, header.gameId);
            try {
                if (new ReplayOnDisk(view, file, null, true).finish(getRecordingFile(folder, id), rules))
                    recordings.put(view, id);
            } catch (Exception exp) {
                LOG.error("The replay of " + view + " in the stopped game " + header.gameId + " is missing", exp);
            }
        });
        keepGameViews(header.gameId, recordings, recordings.containsKey(PUBLIC_VIEW), casual(null, header.tournamentName), null,
                header.tournamentName, recordings.get(ALL_VIEW));
        List<BigGameDAO.Seat> seats = new ArrayList<>();
        for (SeatPlan.Seat seat : plan.getSeats()) {
            String player = seat.getPlayerId();
            seats.add(new BigGameDAO.Seat(seat.getIndex(), player, accounts.get(player), seat.getTeam(), 0,
                    seat.getDeckSide() == null ? null : seat.getDeckSide().getHumanReadable(), header.seat(player).deckName,
                    Player.isBot(player), "Cancelled", recordings.get(player)));
        }
        _gameHistoryService.addBigGame(new BigGameDAO.Game(header.gameId, plan.getMode().getId(), format, cancelled(header.tournamentName),
                new Date(header.createdAt), new Date(), header.gameSetup, seats));
    }

    private void openSeatReplay(SwccgGameMediator game, Map<String, ReplayOnDisk> replays, String player, File file, CardInfoRecording cardInfos) {
        try {
            ReplayOnDisk replay = new ReplayOnDisk(player, file, cardInfos, file.isFile());
            if (ALL_VIEW.equals(player))
                replay.showingAllCards();
            game.addGameStateListener(player, replay);
            replays.put(player, replay);
            _openSeatReplays.add(replay);
        } catch (Exception exp) {
            LOG.error("No replay for " + player + " in game " + game.getGameId(), exp);
        }
    }

    private Map<String, String> finishReplays(SwccgGameMediator game, Map<String, ReplayOnDisk> replays, boolean secret) {
        Map<String, String> recordings = new HashMap<>();
        String rules = game.getGameRulesSummary();
        replays.forEach((player, replay) -> {
            _openSeatReplays.remove(replay);
            String folder = folderFor(player);
            String id = PUBLIC_VIEW.equals(player) ? game.getGameId()
                    : secret ? getRecordingId(folder) : recordingIdFor(folder, game.getGameId());
            if (replay.finish(getRecordingFile(folder, id), rules))
                recordings.put(player, id);
        });
        return recordings;
    }

    private static BigGameDAO.Seat seatRow(SwccgGameMediator game, SeatPlan.Seat seat, String player, Integer account, String deckName,
                                           int place, String outBecause, String recordingId) {
        return new BigGameDAO.Seat(seat.getIndex(), player, account, seat.getTeam(), place,
                seat.getDeckSide() == null ? null : seat.getDeckSide().getHumanReadable(), deckName,
                Player.isBot(player), outBecause, recordingId);
    }

    private File unfinishedSeatFile(String gameId, String player, Integer account) {
        String who = account != null ? String.valueOf(account) : player.replaceAll("[^A-Za-z0-9._~-]", "_");
        return new File(unfinishedReplays(), gameId + "-" + who + ".xml");
    }

    /** Writes growing multiplayer replays to disk. Call when the server stops, before those games are unloaded. */
    public void flushOpenSeatReplays() {
        List<ReplayOnDisk> open;
        synchronized (_openSeatReplays) {
            open = new ArrayList<>(_openSeatReplays);
        }
        open.forEach(ReplayOnDisk::flush);
    }

    /**
     * A guest's game: the replays of its seats grow on disk from here on, and are deleted when the game leaves the server,
     * unless somebody reports a problem in it. Then they are kept as long as the report. There is no history, no statistics
     * and no account that they belong to.
     */
    public void recordForReports(SwccgGameMediator game) {
        Map<String, ReplayOnDisk> replays = new LinkedHashMap<>();
        CardInfoRecording cardInfos = new CardInfoRecording(game);
        for (SwccgGameParticipant participant : game.getPlayersPlaying()) {
            String player = participant.getPlayerId();
            try {
                ReplayOnDisk replay = new ReplayOnDisk(player, new File(unfinishedReplays(), game.getGameId() + "-" + replays.size() + ".xml"), cardInfos);
                game.addGameStateListener(player, replay);
                replays.put(player, replay);
            } catch (Exception exp) {
                LOG.error("No replay for " + player + " in game " + game.getGameId(), exp);
            }
        }
        class HeldReplays implements SwccgGameMediator.ReportReplays {
            private boolean _wanted, _over;

            @Override
            public synchronized void keep() {
                _wanted = true;
                if (_over)
                    finish();
            }

            /** A game that is put away until its player is back leaves the server too: a report has the replay up to here. */
            @Override
            public synchronized void close() {
                if (_wanted)
                    finish();
                replays.values().forEach(ReplayOnDisk::giveUp);
                replays.clear();
            }

            synchronized void over() {
                _over = true;
                if (_wanted)
                    finish();
            }

            private void finish() {
                List<String> kept = new ArrayList<>();
                replays.forEach((player, replay) -> {
                    String id = REPORTED + getRecordingId(player);
                    if (replay.finish(getRecordingFile(player, id), game.getGameRulesSummary()))
                        kept.add(player + "$" + id);
                });
                replays.clear();
                if (kept.isEmpty())
                    return;
                tellReplays(game, kept);
                // The report may have been deleted while the game went on
                deleteReported(kept);
            }
        }
        HeldReplays held = new HeldReplays();
        game.setReportReplays(held);
        game.addGameResultListener(new GameResultListener() {
            @Override
            public void gameFinished(String winner, String winReason, Map<String, String> losers, String winnerSide, String loserSide) {
                over();
            }

            /** Also a game that stopped with an error, which is worth a report most of all. */
            @Override
            public void gameCancelled() {
                over();
            }

            private void over() {
                try {
                    held.over();
                } catch (RuntimeException exp) {
                    LOG.error("The replays of game " + game.getGameId() + " are missing in its reports", exp);
                }
            }
        });
    }

    /** Deletes those of these replays that were kept for a report only and that no report names any more. */
    public void deleteReported(Collection<String> replays) {
        for (String replay : replays) {
            java.util.regex.Matcher parts = REPORTED_ID.matcher(replay);
            if (parts.matches() && _bugReports != null && !_bugReports.isReplayReported(replay) && getRecordingFile(parts.group(1), parts.group(2)).delete())
                LOG.info("Replay " + replay + " went with its report");
        }
    }

    /** Once after a start: a report can also go with the account that sent it. */
    private void deleteLeftReported() {
        // The seats of a guest's game are no accounts, so their folders are not among the many with a number
        File[] folders = replayRoot().listFiles((dir, name) -> !name.matches("\\d+") && !name.startsWith("~unfinished"));
        for (File folder : folders == null ? new File[0] : folders) {
            String[] files = folder.list((dir, name) -> name.startsWith(REPORTED) && name.endsWith(".xml.gz"));
            for (String file : files == null ? new String[0] : files)
                deleteReported(List.of(folder.getName() + "$" + file.substring(0, file.length() - ".xml.gz".length())));
        }
    }

    public interface GameRecordingInProgress {
        public void finishRecording(String winner, String winReason, String loser, String loseReason);
    }

    /** The game that makes 10 finished games in the season awards Ten Games. A later game does not award it again. */
    public void awardTenGames(int pairingId, int gameId, int accountId) {
        if (_awardDAO == null || _leagueEvents == null || !AchievementCatalog.ids().contains(SeasonGames.TEN_GAMES))
            return;
        if (_leagueEvents.playedGames(pairingId, accountId) != SeasonGames.TEN)
            return;
        _awardDAO.insertIgnore(java.util.List.of(new AchievementAward(
                accountId, SeasonGames.TEN_GAMES, gameId, _leagueEvents.eventName(pairingId),
                AchievementGrants.GOLD, null, System.currentTimeMillis())));
    }

    /**
     * Drops unfinished replays left by a crash, except those of games that are saved and will be resumed.
     * Call once at startup, before any game is recorded. A later {@link #unfinishedReplays()} must not
     * delete what this kept: that was wiping the file a restarted game was about to continue.
     */
    public synchronized void discardUnfinishedExcept(Collection<String> gameIds) {
        _keepSavedReplays = true;
        _unfinishedCleared = true;
        deleteUnfinishedXml(gameIds == null ? Set.of() : new HashSet<>(gameIds));
        try {
            deleteLeftReported();
        } catch (RuntimeException exp) {
            LOG.warn("Replays of deleted reports were not looked for", exp);
        }
    }

    /** Where replays grow while their games are played. With no saved games to continue, what an earlier run left is deleted at the first use. */
    private synchronized File unfinishedReplays() {
        File folder = new File(replayRoot(), "~unfinished");
        if (!_unfinishedCleared) {
            _unfinishedCleared = true;
            if (!_keepSavedReplays)
                deleteUnfinishedXml(Set.of());
            try {
                deleteLeftReported();
            } catch (RuntimeException exp) {
                LOG.warn("Replays of deleted reports were not looked for", exp);
            }
        }
        return folder;
    }

    private void deleteUnfinishedXml(Set<String> keepGameIds) {
        File folder = new File(replayRoot(), "~unfinished");
        File[] left = folder.listFiles((dir, name) -> name.endsWith(".xml"));
        if (left == null)
            return;
        for (File file : left)
            if (!keptForResume(file.getName(), keepGameIds))
                file.delete();
    }

    /** A file is {@code gameId-who.xml}. The game id itself contains hyphens, so match the whole id as a prefix. */
    private static boolean keptForResume(String name, Set<String> gameIds) {
        for (String gameId : gameIds)
            if (gameId != null && !gameId.isEmpty() && name.startsWith(gameId + "-"))
                return true;
        return false;
    }

    /** What the sabacc tables for up to eight keep, which are no games of the card engine. */
    public com.gempukku.swccgo.sabacc.full.FullTableRecords fullTables() {
        return new com.gempukku.swccgo.sabacc.full.FullTableRecords(_decisions, this::replayRoot, _gameHistoryService, this::accountId);
    }

    /** Where the free tables are kept (#2017). */
    public File freeTables() {
        return new File(replayRoot(), com.gempukku.swccgo.freetable.FreeTables.FOLDER);
    }

    /** The same of the Podraces for up to eight. */
    public com.gempukku.swccgo.podrace.eight.RaceRecords podraces() {
        return new com.gempukku.swccgo.podrace.eight.RaceRecords(_decisions, this::replayRoot, _gameHistoryService, this::accountId);
    }

    private File replayRoot() {
        return _replayRoot != null ? _replayRoot : new File(ApplicationConfiguration.getProperty("application.root"), "replays");
    }

    private File getRecordingFile(String playerId, String gameId) {
        File playerReplayFolder = new File(replayRoot(), playerId);
        return new File(playerReplayFolder, gameId + ".xml.gz");
    }

    private OutputStream getRecordingWriteStream(String playerId, String gameId) throws IOException {
        File recordingFile = getRecordingFile(playerId, gameId);
        recordingFile.getParentFile().mkdirs();

        Deflater deflater = new Deflater(9);
        return new DeflaterOutputStream(new FileOutputStream(recordingFile), deflater);
    }

    private Map<String, String> saveRecordedChannels(String gameId, Map<String, GameCommunicationChannel> gameProgress, String rulesSummary, boolean secret) {
        Map<String, String> result = new HashMap<String, String>();
        for (Map.Entry<String, GameCommunicationChannel> playerRecordings : gameProgress.entrySet()) {
            String playerId = playerRecordings.getKey();
            String folder = folderFor(playerId);
            String gameRecordingId = secret ? getRecordingId(folder) : recordingIdFor(folder, gameId);
            try {
                writeReplay(folder, gameRecordingId, playerRecordings.getValue().consumeGameEvents(), rulesSummary);
            } catch (Exception exp) {
            }
            result.put(playerId, gameRecordingId);
        }
        return result;
    }

    /** The public view is filed under the game id and is not part of anyone's history link. */
    private void savePublicReplay(SwccgGameMediator game, GameCommunicationChannel channel) {
        saveView(game, PUBLIC_VIEW, channel, false);
    }

    /** A view that is no seat's, filed under the game id in its own folder. */
    private String saveView(SwccgGameMediator game, String view, GameCommunicationChannel channel, boolean secret) {
        String id = secret && ALL_VIEW.equals(view) ? getRecordingId(view) : game.getGameId();
        try {
            writeReplay(view, id, channel.consumeGameEvents(), game.getGameRulesSummary());
        } catch (Exception exp) {
            LOG.error("No " + view + " replay for game " + game.getGameId(), exp);
        }
        return id;
    }

    private void writeReplay(String folder, String gameRecordingId, List<GameEvent> gameEvents, String rulesSummary) throws Exception {
        OutputStream replayStream = getRecordingWriteStream(folder, gameRecordingId);
        try {
            DocumentBuilder documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = documentBuilder.newDocument();
            Element gameReplay = doc.createElement("gameReplay");
            if (rulesSummary != null)
                gameReplay.setAttribute("rules", rulesSummary);
            EventSerializer serializer = new EventSerializer();
            for (GameEvent gameEvent : gameEvents)
                gameReplay.appendChild(serializer.serializeEvent(doc, gameEvent));
            doc.appendChild(gameReplay);
            TransformerFactory.newInstance().newTransformer().transform(new DOMSource(doc), new StreamResult(replayStream));
        } finally {
            replayStream.close();
        }
    }

    @Override
    public void begin(GameSaveHeader header) {
        _decisions.begin(header);
    }

    @Override
    public void continueFrom(GameSaveHeader header, DecisionLog log) {
        _decisions.continueFrom(header, log);
    }

    @Override
    public void answered(String gameId, SwccgGame game, String player, String answer) {
        _decisions.answered(gameId, game, player, answer);
    }

    @Override
    public void finish(String gameId, SwccgGame game) {
        _decisions.finish(gameId, game);
    }

    @Override
    public DecisionLog read(String gameId) {
        return _decisions.read(gameId);
    }

    /**
     * A recording is named by its game, so the history's recording id is also the game's id and its game link is
     * {@code ~game$<recording id>}. A random id only when there is no game id that fits the history column (45).
     */
    private String recordingIdFor(String folder, String gameId) {
        if (gameId != null && !gameId.isEmpty() && gameId.length() <= 45 && gameId.matches("[A-Za-z0-9._~-]+")
                && !getRecordingFile(folder, gameId).exists())
            return gameId;
        return getRecordingId(folder);
    }

    private String getRecordingId(String playerId) {
        String result;
        File recordingFile;
        do {
            result = randomUid();
            recordingFile = getRecordingFile(playerId, result);
        } while (recordingFile.exists());
        return result;
    }
}
