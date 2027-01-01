package com.gempukku.swccgo.tournament;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.competitive.PlayerStanding;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.draft.Draft;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Consumer;

public class PlayerConstructedTournament implements Tournament {
    public static final long PAIRING_WAIT_MS = 60 * 1000L;
    /** After a restart of the server, the time that players have to come back before games or a draft go on. */
    public static final long RESTART_WAIT_MS = 2 * 60 * 1000L;
    /** After a restart of the server, the least time left to build decks. */
    static final long RESTART_DECK_BUILD_MS = 5 * 60 * 1000L;

    private final String _tournamentId;
    private final String _tournamentName;
    private final String _format;
    private final String _pairing;
    private final int _totalGames;
    private final boolean _privateEvent;
    private final Set<String> _players = new HashSet<String>();
    private final Set<String> _droppedPlayers = new HashSet<String>();
    private final Map<String, SwccgDeck> _lightDecks;
    private final Map<String, SwccgDeck> _darkDecks;
    private final Map<String, Integer> _points = new HashMap<String, Integer>();
    private final Map<String, Integer> _gamesPlayed = new HashMap<String, Integer>();
    private final Map<String, Integer> _differential = new HashMap<String, Integer>();
    private final Map<String, Integer> _lostPile = new HashMap<String, Integer>();
    private final Map<String, Integer> _handCards = new HashMap<String, Integer>();
    private final Map<String, Long> _randomTiebreak = new HashMap<String, Long>();
    private final Map<String, Integer> _playerByes = new HashMap<String, Integer>();
    private final Map<String, Map<Side, Set<String>>> _previouslySameSide = new HashMap<String, Map<Side, Set<String>>>();
    private final Map<String, Side> _lastSide = new HashMap<String, Side>();
    private final Set<String> _currentlyPlayingPlayers = new HashSet<String>();
    private final List<ConstructedPairing.GamePair> _currentPairs = new ArrayList<ConstructedPairing.GamePair>();
    private final List<ConstructedPairing.GamePair> _matchPairs = new ArrayList<ConstructedPairing.GamePair>();
    private final Map<String, Integer> _matchWins = new HashMap<String, Integer>();
    private final Map<String, Integer> _matchDiff = new HashMap<String, Integer>();
    private final Map<String, Integer> _matchLost = new HashMap<String, Integer>();
    private final Map<String, Integer> _matchHand = new HashMap<String, Integer>();
    private final Set<String> _finishedThisGame = new HashSet<String>();

    private Stage _stage = Stage.PLAYING_GAMES;
    private int _gameNumber;
    private boolean _matchPlayGame2;
    private TournamentTask _nextTask;
    private List<PlayerStanding> _currentStandings;
    private final ReadWriteLock _lock = new ReentrantReadWriteLock();
    private final Random _random = new Random();
    private CollectionType _collectionType = CollectionType.ALL_CARDS;
    private Draft _draft;
    private long _deckBuildStart;
    private String _cubeSoloType;
    private String _eventType = TournamentProduct.TYPE_CONSTRUCTED;
    private String _draftMode;
    private String _productCode;
    private int _packCount;
    /** Pairs of the current round whose game has to start (again). */
    private final List<ConstructedPairing.GamePair> _gamesToStart = new ArrayList<ConstructedPairing.GamePair>();
    /** The server has restarted since the last pairing. */
    private boolean _restarted;
    /** Every game so far, those that are played now without a winner; also the byes. */
    private final List<MadeEventResult.Game> _results = new ArrayList<MadeEventResult.Game>();
    private long _startedAt = System.currentTimeMillis();
    private long _finishedAt;
    private long _draftHeldUntil;

    public PlayerConstructedTournament(String tournamentId, String tournamentName, String format, String pairing,
                                       int totalGames, boolean privateEvent, List<String> players,
                                       Map<String, SwccgDeck> lightDecks, Map<String, SwccgDeck> darkDecks) {
        this(tournamentId, tournamentName, format, pairing, totalGames, privateEvent, players, lightDecks, darkDecks,
                CollectionType.ALL_CARDS, Stage.PLAYING_GAMES, null);
    }

    public static PlayerConstructedTournament limited(String tournamentId, String tournamentName, String format,
                                                      String pairing, int totalGames, boolean privateEvent,
                                                      List<String> players, CollectionType collectionType,
                                                      Stage stage, Draft draft) {
        return new PlayerConstructedTournament(tournamentId, tournamentName, format, pairing, totalGames, privateEvent,
                players, new HashMap<String, SwccgDeck>(), new HashMap<String, SwccgDeck>(),
                collectionType, stage, draft);
    }

    public PlayerConstructedTournament cubeSolo(String cubeSoloType) {
        _cubeSoloType = cubeSoloType;
        return this;
    }

    private PlayerConstructedTournament(String tournamentId, String tournamentName, String format, String pairing,
                                        int totalGames, boolean privateEvent, List<String> players,
                                        Map<String, SwccgDeck> lightDecks, Map<String, SwccgDeck> darkDecks,
                                        CollectionType collectionType, Stage stage, Draft draft) {
        _tournamentId = tournamentId;
        _tournamentName = tournamentName;
        _format = format;
        _pairing = pairing;
        _totalGames = ConstructedPairing.clampTotalGames(totalGames);
        _privateEvent = privateEvent;
        _lightDecks = new HashMap<String, SwccgDeck>(lightDecks);
        _darkDecks = new HashMap<String, SwccgDeck>(darkDecks);
        _collectionType = collectionType == null ? CollectionType.ALL_CARDS : collectionType;
        _stage = stage;
        _draft = draft;
        if (_stage == Stage.DECK_BUILDING)
            _deckBuildStart = System.currentTimeMillis();
        for (String player : players) {
            _players.add(player);
            _points.put(player, 0);
            _gamesPlayed.put(player, 0);
            _differential.put(player, 0);
            _lostPile.put(player, 0);
            _handCards.put(player, 0);
            _randomTiebreak.put(player, _random.nextLong());
            _playerByes.put(player, 0);
        }
    }

    public boolean isPrivateEvent() {
        return _privateEvent;
    }

    private com.gempukku.swccgo.game.setup.GameSetup _gameSetup;

    /**
     * The options chosen when the event was created (#119); null keeps what the format code implies. The setup, custom
     * card pool included, is locked once set.
     *
     * @throws IllegalStateException when a different setup is set on a tournament that has one
     */
    public void setGameSetup(com.gempukku.swccgo.game.setup.GameSetup gameSetup) {
        if (_gameSetup != null && !_gameSetup.equals(gameSetup))
            throw new IllegalStateException("This tournament's rules are locked: it is already open");
        _gameSetup = gameSetup;
    }

    @Override
    public com.gempukku.swccgo.game.setup.GameSetup getGameSetup(com.gempukku.swccgo.game.formats.SwccgoFormatLibrary formats) {
        return _gameSetup != null ? _gameSetup : formats.storedSetup(getFormat(), null);
    }

    @Override
    public String getTournamentId() {
        return _tournamentId;
    }

    @Override
    public String getFormat() {
        return _format;
    }

    @Override
    public CollectionType getCollectionType() {
        return _collectionType;
    }

    public String getCubeSoloType() {
        return _cubeSoloType;
    }

    public long getDeckBuildEndsAt() {
        if (_stage != Stage.DECK_BUILDING)
            return 0;
        return _deckBuildStart + TournamentProduct.DECK_BUILD_MS;
    }

    public boolean isLimited() {
        return _collectionType != null && !CollectionType.ALL_CARDS.equals(_collectionType);
    }

    public boolean hasLockedDecks(String player) {
        return _lightDecks.get(player) != null && _darkDecks.get(player) != null;
    }

    @Override
    public String getTournamentName() {
        return _tournamentName;
    }

    @Override
    public String getPlayOffSystem() {
        return PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(_pairing) ? "Single Elimination Match Play" : "Swiss";
    }

    @Override
    public Stage getTournamentStage() {
        return _stage;
    }

    @Override
    public int getCurrentRound() {
        return _gameNumber;
    }

    @Override
    public int getPlayersInCompetitionCount() {
        return _players.size() - _droppedPlayers.size();
    }

    @Override
    public boolean isPlayerInCompetition(String player) {
        _lock.readLock().lock();
        try {
            return _stage != Stage.FINISHED && _players.contains(player) && !_droppedPlayers.contains(player);
        } finally {
            _lock.readLock().unlock();
        }
    }

    @Override
    public void reportGameFinished(String winner, String loser, String winnerSide, String loserSide) {
        reportGameFinished(winner, loser, winnerSide, loserSide, null);
    }

    @Override
    public void reportGameFinished(String winner, String loser, String winnerSide, String loserSide, TournamentGameScore score) {
        _lock.writeLock().lock();
        try {
            if (_stage != Stage.PLAYING_GAMES)
                return;
            if (!_currentlyPlayingPlayers.contains(winner) || !_currentlyPlayingPlayers.contains(loser))
                return;
            _currentlyPlayingPlayers.remove(winner);
            _currentlyPlayingPlayers.remove(loser);
            _finishedThisGame.add(winner);
            _finishedThisGame.add(loser);
            addWin(winner, score);
            addLoss(loser, score);
            for (MadeEventResult.Game game : _results)
                if (game.winner == null && game.round == _gameNumber && game.light != null
                        && (game.dark.equals(winner) && game.light.equals(loser) || game.dark.equals(loser) && game.light.equals(winner))) {
                    game.winner = winner;
                    game.winReason = score == null ? null : score.getWinReason();
                    game.finished = System.currentTimeMillis();
                }

            Side winnerForce = "Dark".equalsIgnoreCase(winnerSide) ? Side.DARK : Side.LIGHT;
            if (winnerForce == Side.DARK)
                ConstructedPairing.recordFacing(_previouslySameSide, winner, loser);
            else
                ConstructedPairing.recordFacing(_previouslySameSide, loser, winner);
            _lastSide.put(winner, winnerForce);
            _lastSide.put(loser, winnerForce == Side.DARK ? Side.LIGHT : Side.DARK);

            if (PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(_pairing)) {
                bump( _matchWins, winner, 1);
                if (score != null) {
                    bump(_matchDiff, winner, score.getWinnerDifferential());
                    bump(_matchLost, winner, score.getWinnerLostPile());
                    bump(_matchLost, loser, score.getLoserLostPile());
                    bump(_matchHand, winner, score.getWinnerHand());
                    bump(_matchHand, loser, score.getLoserHand());
                }
            }
            _currentStandings = null;
        } finally {
            _lock.writeLock().unlock();
        }
    }

    @Override
    public void playerChosenCard(String playerName, String cardId) {
        if (_draft != null)
            _draft.playerChosenCard(playerName, cardId);
    }

    @Override
    public void playerSummittedDeck(String player, SwccgDeck deck) {
    }

    public void lockDecks(String player, SwccgDeck lightDeck, SwccgDeck darkDeck) {
        _lock.writeLock().lock();
        try {
            if (_stage != Stage.DECK_BUILDING)
                return;
            if (!_players.contains(player) || _droppedPlayers.contains(player))
                return;
            if (lightDeck != null)
                _lightDecks.put(player, lightDeck);
            if (darkDeck != null)
                _darkDecks.put(player, darkDeck);
        } finally {
            _lock.writeLock().unlock();
        }
    }

    @Override
    public SwccgDeck getPlayerDeck(String player) {
        return _lightDecks.get(player);
    }

    @Override
    public boolean dropPlayer(String player) {
        _lock.writeLock().lock();
        try {
            if (_currentlyPlayingPlayers.contains(player))
                return false;
            if (_stage == Stage.FINISHED)
                return false;
            if (_droppedPlayers.contains(player))
                return false;
            if (!_players.contains(player))
                return false;
            _droppedPlayers.add(player);
            return true;
        } finally {
            _lock.writeLock().unlock();
        }
    }

    @Override
    public Draft getDraft() {
        return _draft;
    }

    @Override
    public List<PlayerStanding> getCurrentStandings() {
        List<PlayerStanding> cached = _currentStandings;
        if (cached != null)
            return cached;
        _lock.readLock().lock();
        try {
            List<ConstructedPlayerStanding> list = new ArrayList<ConstructedPlayerStanding>();
            for (String player : _players) {
                ConstructedPlayerStanding standing = new ConstructedPlayerStanding(
                        player,
                        n(_points, player),
                        n(_gamesPlayed, player),
                        n(_differential, player),
                        n(_lostPile, player),
                        n(_handCards, player),
                        _randomTiebreak.containsKey(player) ? _randomTiebreak.get(player) : 0L);
                list.add(standing);
            }
            Collections.sort(list, ConstructedPairing.standingsComparator());
            int standing = 0;
            int position = 1;
            ConstructedPlayerStanding last = null;
            for (ConstructedPlayerStanding row : list) {
                if (last == null || ConstructedPairing.standingsComparator().compare(row, last) != 0)
                    standing = position;
                row.setStanding(standing);
                position++;
                last = row;
            }
            _currentStandings = new ArrayList<PlayerStanding>(list);
            return _currentStandings;
        } finally {
            _lock.readLock().unlock();
        }
    }

    @Override
    public boolean advanceTournament(TournamentCallback tournamentCallback, CollectionsManager collectionsManager) {
        _lock.writeLock().lock();
        try {
            boolean changed = false;
            if (_stage == Stage.DRAFT && _restarted) {
                _restarted = false;
                tournamentCallback.broadcastMessage("Tournament " + _tournamentName + " goes on after a restart of the server: the draft "
                        + (_draft != null ? "starts again from the first pack in " + minutes(RESTART_WAIT_MS) : "goes on where it was")
                        + ".", activePlayers());
            }
            if (_stage == Stage.DRAFT && _draftHeldUntil <= System.currentTimeMillis()) {
                if (_draft != null) {
                    _draft.advanceDraft(tournamentCallback);
                    if (_draft.isFinished()) {
                        tournamentCallback.broadcastMessage("Drafting in tournament " + _tournamentName
                                + " is finished, starting deck building (30 minutes).", activePlayers());
                        _draft = null;
                        _stage = Stage.DECK_BUILDING;
                        _deckBuildStart = System.currentTimeMillis();
                        changed = true;
                    }
                } else if (_cubeSoloType != null && allCubeSoloFinished(collectionsManager)) {
                    tournamentCallback.broadcastMessage("Drafting in tournament " + _tournamentName
                            + " is finished, starting deck building (30 minutes).", activePlayers());
                    _stage = Stage.DECK_BUILDING;
                    _deckBuildStart = System.currentTimeMillis();
                    changed = true;
                }
            }
            if (_stage == Stage.DECK_BUILDING) {
                boolean timeUp = _deckBuildStart + TournamentProduct.DECK_BUILD_MS < System.currentTimeMillis();
                boolean allLocked = allActiveHaveDecks();
                if (timeUp || allLocked) {
                    dropUnlockedPlayers();
                    if (getPlayersInCompetitionCount() < 2) {
                        tournamentCallback.broadcastMessage("Tournament " + _tournamentName
                                + " cancelled: fewer than 2 players locked both decks.", new ArrayList<String>(_players));
                        finish(tournamentCallback);
                        return true;
                    }
                    _stage = Stage.PLAYING_GAMES;
                    tournamentCallback.broadcastMessage("Deck building in tournament " + _tournamentName
                            + " is finished, pairing games.", activePlayers());
                    changed = true;
                }
            }
            if (_nextTask == null && _stage == Stage.PLAYING_GAMES && !_gamesToStart.isEmpty()) {
                long wait = waitBeforeNextPairing();
                tournamentCallback.broadcastMessage("Tournament " + _tournamentName + " goes on: the unfinished games of round "
                        + _gameNumber + " start again in " + minutes(wait) + ".", activePlayers());
                _nextTask = new DelayedTask(wait, this::startGames);
                changed = true;
            }
            if (_nextTask == null && _stage == Stage.PLAYING_GAMES && _currentlyPlayingPlayers.isEmpty()) {
                if (PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(_pairing) && !_matchPlayGame2 && !_matchPairs.isEmpty())
                    resolveMatchPlayLosers();
                if (isComplete()) {
                    finish(tournamentCallback);
                    return true;
                }
                long wait = waitBeforeNextPairing();
                String label = nextPairingLabel(wait);
                tournamentCallback.broadcastMessage("Tournament " + _tournamentName + " " + label, activePlayers());
                _nextTask = new DelayedTask(wait, this::doPairing);
                changed = true;
            }
            if (_nextTask != null && _nextTask.getExecuteAfter() <= System.currentTimeMillis()) {
                TournamentTask task = _nextTask;
                _nextTask = null;
                task.executeTask(tournamentCallback, collectionsManager);
                changed = true;
            }
            return changed;
        } finally {
            _lock.writeLock().unlock();
        }
    }

    private boolean allActiveHaveDecks() {
        for (String player : activePlayers()) {
            if (_lightDecks.get(player) == null || _darkDecks.get(player) == null)
                return false;
        }
        return !activePlayers().isEmpty();
    }

    private void dropUnlockedPlayers() {
        List<String> drop = new ArrayList<String>();
        for (String player : activePlayers()) {
            if (_lightDecks.get(player) == null || _darkDecks.get(player) == null)
                drop.add(player);
        }
        _droppedPlayers.addAll(drop);
    }

    private boolean allCubeSoloFinished(CollectionsManager collectionsManager) {
        if (_collectionType == null)
            return false;
        boolean any = false;
        for (String player : activePlayers()) {
            com.gempukku.swccgo.game.CardCollection collection =
                    collectionsManager.getPlayerCollection(player, _collectionType.getCode());
            if (collection == null)
                return false;
            Object finished = collection.getExtraInformation() == null
                    ? null : collection.getExtraInformation().get("finished");
            if (!isTrue(finished))
                return false;
            any = true;
        }
        return any;
    }

    private boolean isComplete() {
        int remaining = getPlayersInCompetitionCount();
        if (remaining < 2)
            return true;
        if (PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(_pairing))
            return remaining < 2;
        return _gameNumber >= _totalGames;
    }

    private long waitBeforeNextPairing() {
        return _restarted ? RESTART_WAIT_MS : PAIRING_WAIT_MS;
    }

    private String nextPairingLabel(long wait) {
        return "will start round " + (_gameNumber + 1) + " in " + minutes(wait) + ".";
    }

    private static String minutes(long wait) {
        long minutes = wait / (60 * 1000L);
        return minutes == 1 ? "1 minute" : minutes + " minutes";
    }

    /** Starts the games of {@link #_gamesToStart}, with the sides and decks that the round gave them. */
    private void startGames(TournamentCallback tournamentCallback) {
        _restarted = false;
        List<ConstructedPairing.GamePair> pairs = new ArrayList<ConstructedPairing.GamePair>(_gamesToStart);
        _gamesToStart.clear();
        for (ConstructedPairing.GamePair pair : pairs)
            startGame(tournamentCallback, pair);
    }

    private void startGame(TournamentCallback tournamentCallback, ConstructedPairing.GamePair pair) {
        tournamentCallback.createGame(pair.darkPlayer, _darkDecks.get(pair.darkPlayer),
                pair.lightPlayer, _lightDecks.get(pair.lightPlayer), !_privateEvent);
    }

    /** The hall could not start a game of the current round (it takes no new games): it is tried again when it does. */
    public void gameNotStarted(String darkPlayer, String lightPlayer) {
        _lock.writeLock().lock();
        try {
            if (_currentlyPlayingPlayers.contains(darkPlayer) && _currentlyPlayingPlayers.contains(lightPlayer))
                _gamesToStart.add(new ConstructedPairing.GamePair(darkPlayer, lightPlayer));
        } finally {
            _lock.writeLock().unlock();
        }
    }

    private void doPairing(TournamentCallback tournamentCallback) {
        _restarted = false;
        List<String> active = activePlayers();
        if (active.size() < 2) {
            finish(tournamentCallback);
            return;
        }

        ConstructedPairing.PairingResult result;
        if (PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(_pairing))
            result = pairMatchPlay(active);
        else
            result = pairSwiss(active);

        if (result.cannotContinue) {
            tournamentCallback.broadcastMessage("Tournament " + _tournamentName
                    + " ended early: remaining players cannot be paired without repeating the same opponent on the same side.",
                    activePlayers());
            finish(tournamentCallback);
            return;
        }

        _gameNumber++;
        _currentPairs.clear();
        _currentlyPlayingPlayers.clear();
        _finishedThisGame.clear();
        _currentPairs.addAll(result.pairs);

        for (ConstructedPairing.GamePair pair : result.pairs) {
            _currentlyPlayingPlayers.add(pair.darkPlayer);
            _currentlyPlayingPlayers.add(pair.lightPlayer);
            addResult(pair.darkPlayer, pair.lightPlayer);
            startGame(tournamentCallback, pair);
        }

        if (!result.byes.isEmpty()) {
            tournamentCallback.broadcastMessage("Bye awarded to: " + StringUtils.join(result.byes, ", "), activePlayers());
            for (String bye : result.byes)
                awardBye(bye);
        }
        _currentStandings = null;
    }

    private ConstructedPairing.PairingResult pairSwiss(List<String> active) {
        Set<String> byePlayers = new HashSet<String>();
        for (Map.Entry<String, Integer> entry : _playerByes.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0)
                byePlayers.add(entry.getKey());
        }
        boolean opening = (_gameNumber % 2 == 0);
        if (opening) {
            _lastSide.clear();
            List<ConstructedPlayerStanding> standings = constructedStandingsSnapshot();
            List<String> ordered = ConstructedPairing.orderByStandings(standings, _droppedPlayers);
            return ConstructedPairing.pairSwissOpening(ordered, _previouslySameSide, byePlayers, _random);
        }
        return ConstructedPairing.pairSwissSwitch(active, _lastSide, _previouslySameSide, byePlayers, _random);
    }

    private ConstructedPairing.PairingResult pairMatchPlay(List<String> active) {
        if (!_matchPlayGame2) {
            ConstructedPairing.PairingResult opening = ConstructedPairing.pairMatchPlay(active, _random);
            _matchPairs.clear();
            _matchPairs.addAll(opening.pairs);
            _matchWins.clear();
            _matchDiff.clear();
            _matchLost.clear();
            _matchHand.clear();
            _matchPlayGame2 = !opening.cannotContinue && !opening.pairs.isEmpty();
            return opening;
        }
        List<ConstructedPairing.GamePair> switched = new ArrayList<ConstructedPairing.GamePair>();
        for (ConstructedPairing.GamePair pair : _matchPairs) {
            if (_droppedPlayers.contains(pair.darkPlayer) || _droppedPlayers.contains(pair.lightPlayer))
                continue;
            switched.add(ConstructedPairing.switchSides(pair));
        }
        _matchPlayGame2 = false;
        if (switched.isEmpty())
            return ConstructedPairing.PairingResult.finished();
        return new ConstructedPairing.PairingResult(switched, Collections.<String>emptySet(), false);
    }

    private void resolveMatchPlayLosers() {
        for (ConstructedPairing.GamePair pair : _matchPairs) {
            if (_droppedPlayers.contains(pair.darkPlayer) || _droppedPlayers.contains(pair.lightPlayer))
                continue;
            String a = pair.darkPlayer;
            String b = pair.lightPlayer;
            int cmp = compareMatch(a, b);
            String loser = cmp >= 0 ? b : a;
            _droppedPlayers.add(loser);
        }
        _matchPairs.clear();
    }

    private int compareMatch(String a, String b) {
        int wins = n(_matchWins, a) - n(_matchWins, b);
        if (wins != 0)
            return wins;
        int diff = n(_matchDiff, a) - n(_matchDiff, b);
        if (diff != 0)
            return diff;
        int lost = n(_matchLost, b) - n(_matchLost, a);
        if (lost != 0)
            return lost;
        int hand = n(_matchHand, b) - n(_matchHand, a);
        if (hand != 0)
            return hand;
        long ra = _randomTiebreak.containsKey(a) ? _randomTiebreak.get(a) : 0L;
        long rb = _randomTiebreak.containsKey(b) ? _randomTiebreak.get(b) : 0L;
        if (ra < rb)
            return -1;
        if (ra > rb)
            return 1;
        return a.compareTo(b);
    }

    private void addResult(String dark, String light) {
        MadeEventResult.Game game = new MadeEventResult.Game();
        game.round = _gameNumber;
        game.dark = dark;
        game.light = light;
        _results.add(game);
    }

    /** How it went so far, or in the end, without the decks. */
    public MadeEventResult getResult(com.gempukku.swccgo.game.formats.SwccgoFormatLibrary formats) {
        _lock.readLock().lock();
        try {
            MadeEventResult result = new MadeEventResult();
            result.id = _tournamentId;
            result.name = _tournamentName;
            result.format = _format;
            result.options = getGameSetup(formats).chipsText();
            result.elimination = PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(_pairing);
            result.over = _stage == Stage.FINISHED;
            result.started = _startedAt;
            result.finished = _finishedAt;
            result.round = _gameNumber;
            for (ConstructedPlayerStanding row : constructedStandingsSnapshot()) {
                MadeEventResult.Standing standing = new MadeEventResult.Standing();
                standing.player = row.getPlayerName();
                standing.standing = row.getStanding();
                standing.points = row.getPoints();
                standing.gamesPlayed = row.getGamesPlayed();
                standing.differential = row.getDifferential();
                standing.lostPile = row.getLostPile();
                standing.dropped = !result.elimination && _droppedPlayers.contains(row.getPlayerName());
                result.standings.add(standing);
            }
            result.games.addAll(_results);
            return result.named(player -> player, null);
        } finally {
            _lock.readLock().unlock();
        }
    }

    private void awardBye(String player) {
        addResult(player, null);
        bump(_points, player, 1);
        bump(_gamesPlayed, player, 1);
        bump(_playerByes, player, 1);
        if (PlayerMadeQueue.PAIRING_MATCH_PLAY.equals(_pairing)) {
            bump(_points, player, 1);
            bump(_gamesPlayed, player, 1);
            bump(_playerByes, player, 1);
        }
    }

    private void addWin(String player, TournamentGameScore score) {
        bump(_points, player, 1);
        bump(_gamesPlayed, player, 1);
        if (score != null) {
            bump(_differential, player, score.getWinnerDifferential());
            bump(_lostPile, player, score.getWinnerLostPile());
            bump(_handCards, player, score.getWinnerHand());
        }
    }

    private void addLoss(String player, TournamentGameScore score) {
        bump(_gamesPlayed, player, 1);
        if (score != null) {
            bump(_lostPile, player, score.getLoserLostPile());
            bump(_handCards, player, score.getLoserHand());
        }
    }

    private void finish(TournamentCallback tournamentCallback) {
        _stage = Stage.FINISHED;
        _finishedAt = System.currentTimeMillis();
        _currentStandings = null;
        List<ConstructedPlayerStanding> rows = constructedStandingsSnapshot();
        tournamentCallback.broadcastMessage(ConstructedFinishTable.html(_tournamentName, rows)
                + (_privateEvent || _gameNumber == 0 ? "" : "<a href='event.html?event=" + _tournamentId + "' target='_blank'>All games of this tournament</a>"), new ArrayList<String>(_players));
    }

    private List<String> activePlayers() {
        List<String> active = new ArrayList<String>();
        for (String player : _players) {
            if (!_droppedPlayers.contains(player))
                active.add(player);
        }
        return active;
    }

    private List<ConstructedPlayerStanding> constructedStandingsSnapshot() {
        List<PlayerStanding> standings = getCurrentStandings();
        List<ConstructedPlayerStanding> result = new ArrayList<ConstructedPlayerStanding>();
        for (PlayerStanding standing : standings) {
            if (standing instanceof ConstructedPlayerStanding)
                result.add((ConstructedPlayerStanding) standing);
        }
        return result;
    }

    private static boolean isTrue(Object value) {
        if (value instanceof Boolean)
            return (Boolean) value;
        return value != null && "true".equalsIgnoreCase(String.valueOf(value));
    }

    private static int n(Map<String, Integer> map, String key) {
        Integer value = map.get(key);
        return value == null ? 0 : value;
    }

    private static void bump(Map<String, Integer> map, String key, int amount) {
        Integer value = map.get(key);
        map.put(key, (value == null ? 0 : value) + amount);
    }

    void setProduct(String eventType, String draftMode, String productCode, int packCount) {
        _eventType = eventType;
        _draftMode = draftMode;
        _productCode = productCode;
        _packCount = packCount;
    }

    /** The tournament as it is now, to go on from after a restart of the server; see {@link #restore}. */
    String saveState() {
        _lock.readLock().lock();
        try {
            PlayerMadeEventState state = new PlayerMadeEventState();
            state.running = true;
            state.id = _tournamentId;
            state.name = _tournamentName;
            state.format = _format;
            state.setSetup(_gameSetup);
            state.pairing = _pairing;
            state.totalGames = _totalGames;
            state.privateEvent = _privateEvent;
            state.eventType = _eventType;
            state.draftMode = _draftMode;
            state.product = _productCode;
            state.packCount = _packCount;
            state.players = new ArrayList<String>(_players);
            state.lightDecks = PlayerMadeEventState.decks(_lightDecks);
            state.darkDecks = PlayerMadeEventState.decks(_darkDecks);
            state.stage = _stage;
            state.gameNumber = _gameNumber;
            state.results = new ArrayList<MadeEventResult.Game>(_results);
            state.startedAt = _startedAt;
            state.deckBuildStart = _deckBuildStart;
            state.cubeSoloType = _cubeSoloType;
            state.matchPlayGame2 = _matchPlayGame2;
            state.dropped = new ArrayList<String>(_droppedPlayers);
            state.playing = new ArrayList<String>(_currentlyPlayingPlayers);
            state.currentPairs = PlayerMadeEventState.pairs(_currentPairs);
            state.matchPairs = PlayerMadeEventState.pairs(_matchPairs);
            state.points = new HashMap<String, Integer>(_points);
            state.gamesPlayed = new HashMap<String, Integer>(_gamesPlayed);
            state.differential = new HashMap<String, Integer>(_differential);
            state.lostPile = new HashMap<String, Integer>(_lostPile);
            state.handCards = new HashMap<String, Integer>(_handCards);
            state.byes = new HashMap<String, Integer>(_playerByes);
            state.randomTiebreak = new HashMap<String, Long>(_randomTiebreak);
            state.matchWins = new HashMap<String, Integer>(_matchWins);
            state.matchDiff = new HashMap<String, Integer>(_matchDiff);
            state.matchLost = new HashMap<String, Integer>(_matchLost);
            state.matchHand = new HashMap<String, Integer>(_matchHand);
            state.metAsDark = new HashMap<String, List<String>>();
            for (Map.Entry<String, Map<Side, Set<String>>> met : _previouslySameSide.entrySet())
                if (met.getValue().containsKey(Side.DARK))
                    state.metAsDark.put(met.getKey(), new ArrayList<String>(met.getValue().get(Side.DARK)));
            state.lastDark = new ArrayList<String>();
            state.lastLight = new ArrayList<String>();
            for (Map.Entry<String, Side> last : _lastSide.entrySet())
                (last.getValue() == Side.DARK ? state.lastDark : state.lastLight).add(last.getKey());
            return state.toJson();
        } finally {
            _lock.readLock().unlock();
        }
    }

    /**
     * A tournament that goes on after a restart of the server. Results that were in stand; the games that were being
     * played start again from the beginning, with the same pairs, sides and decks, once the players had time to return.
     *
     * @param draftedAgain for a draft whose packs were only in memory: the tournament with a new draft, or null
     */
    static PlayerConstructedTournament restore(PlayerMadeEventState state, SwccgCardBlueprintLibrary library,
                                               CollectionType collectionType, PlayerConstructedTournament draftedAgain) {
        PlayerConstructedTournament t = draftedAgain != null ? draftedAgain
                : new PlayerConstructedTournament(state.id, state.name, state.format, state.pairing, state.totalGames,
                        state.privateEvent, state.players, PlayerMadeEventState.decks(state.lightDecks, library),
                        PlayerMadeEventState.decks(state.darkDecks, library), collectionType, state.stage, null);
        t.setGameSetup(state.getSetup());
        t.setProduct(state.eventType, state.draftMode, state.product, state.packCount);
        t._cubeSoloType = state.cubeSoloType;
        t._players.addAll(state.players);
        t._droppedPlayers.addAll(state.dropped);
        t._randomTiebreak.putAll(state.randomTiebreak);
        t._restarted = true;
        long now = System.currentTimeMillis();
        if (state.stage == Stage.DRAFT)
            t._draftHeldUntil = now + RESTART_WAIT_MS;
        if (state.stage == Stage.DECK_BUILDING)
            t._deckBuildStart = Math.max(state.deckBuildStart,
                    now + RESTART_DECK_BUILD_MS - TournamentProduct.DECK_BUILD_MS);
        t._gameNumber = state.gameNumber;
        if (state.results != null) {
            t._results.addAll(state.results);
            t._startedAt = state.startedAt;
        }
        t._matchPlayGame2 = state.matchPlayGame2;
        t._currentlyPlayingPlayers.addAll(state.playing);
        t._currentPairs.addAll(PlayerMadeEventState.gamePairs(state.currentPairs));
        t._matchPairs.addAll(PlayerMadeEventState.gamePairs(state.matchPairs));
        t._points.putAll(state.points);
        t._gamesPlayed.putAll(state.gamesPlayed);
        t._differential.putAll(state.differential);
        t._lostPile.putAll(state.lostPile);
        t._handCards.putAll(state.handCards);
        t._playerByes.putAll(state.byes);
        t._matchWins.putAll(state.matchWins);
        t._matchDiff.putAll(state.matchDiff);
        t._matchLost.putAll(state.matchLost);
        t._matchHand.putAll(state.matchHand);
        state.metAsDark.forEach((dark, lights) ->
                lights.forEach(light -> ConstructedPairing.recordFacing(t._previouslySameSide, dark, light)));
        state.lastDark.forEach(player -> t._lastSide.put(player, Side.DARK));
        state.lastLight.forEach(player -> t._lastSide.put(player, Side.LIGHT));
        for (ConstructedPairing.GamePair pair : t._currentPairs)
            if (t._currentlyPlayingPlayers.contains(pair.darkPlayer) && t._currentlyPlayingPlayers.contains(pair.lightPlayer))
                t._gamesToStart.add(pair);
        return t;
    }

    /** Takes a player out whose account is gone; the opponent of an unfinished game wins it. */
    void removeMissingPlayer(String player) {
        _lock.writeLock().lock();
        try {
            for (ConstructedPairing.GamePair pair : new ArrayList<ConstructedPairing.GamePair>(_gamesToStart)) {
                if (!pair.darkPlayer.equals(player) && !pair.lightPlayer.equals(player))
                    continue;
                _gamesToStart.remove(pair);
                boolean dark = pair.darkPlayer.equals(player);
                reportGameFinished(dark ? pair.lightPlayer : pair.darkPlayer, player, dark ? "Light" : "Dark", dark ? "Dark" : "Light");
            }
            dropPlayer(player);
        } finally {
            _lock.writeLock().unlock();
        }
    }

    private static class DelayedTask implements TournamentTask {
        private final long _taskStart;
        private final Consumer<TournamentCallback> _task;

        private DelayedTask(long waitMs, Consumer<TournamentCallback> task) {
            _taskStart = System.currentTimeMillis() + waitMs;
            _task = task;
        }

        @Override
        public void executeTask(TournamentCallback tournamentCallback, CollectionsManager collectionsManager) {
            _task.accept(tournamentCallback);
        }

        @Override
        public long getExecuteAfter() {
            return _taskStart;
        }
    }
}
