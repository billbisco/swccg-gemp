package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.save.GameResumer;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameSaveDAO;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.save.SavedGameManager;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.setup.GameSetup;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Keeps games for more than two players through a restart of the server (docs/multiplayer.md), for {@link HallServer}.
 * They are saved as Play now games are (at the first quiet point of each turn, and when the server stops), in the same
 * table under an owner of their own, but never unloaded while the server runs: other people are waiting in them.
 * Locks: a game's own lock is always taken before the manager's.
 */
final class SeatSaves implements SavedGameManager.LiveGameHooks, GameResumer.GameFactory {
    private static final Logger LOG = LogManager.getLogger(SeatSaves.class);
    /** The owner of all these saves. No player can have this name. */
    static final String OWNER = "~seats";
    /** How long a stopping server waits for one game's answer in progress. */
    private static final long STOP_WAIT_MILLIS = 3000;

    private final GameSaveDAO _dao;
    private final SavedGameManager _manager;
    private final SwccgoServer _swccgoServer;
    private final SwccgoFormatLibrary _formats;
    private final SwccgCardBlueprintLibrary _library;
    private final Function<String, SwccgAiController> _bots;
    private final SecureRandom _random = new SecureRandom();
    private final Map<String, SwccgGameMediator> _locked = new ConcurrentHashMap<>();

    /** @param bots makes a bot of a skill */
    SeatSaves(GameSaveDAO dao, GameSaveCodec codec, Clock clock, Duration retention, SwccgoServer swccgoServer,
              SwccgoFormatLibrary formats, SwccgCardBlueprintLibrary library, Function<String, SwccgAiController> bots) {
        _dao = dao;
        _swccgoServer = swccgoServer;
        _formats = formats;
        _library = library;
        _bots = bots;
        Duration never = Duration.ofDays(36500);
        _manager = new SavedGameManager(dao, codec, new GameResumer(codec, this), clock,
                new SavedGameManager.Settings(Integer.MAX_VALUE, never, never, retention));
        _manager.setHooks(this);
    }

    /** Saves a new game from its start on. Call before the start, with the bots registered. */
    void saveFrom(SwccgGameMediator mediator, String tableId, AwaitingTable table, String tournamentName, HallGameTimer timer) {
        if (mediator.getRandomSeed() == null)
            mediator.setRandomSeed(_random.nextLong());
        SeatPlan plan = table.getSeats().toPlan();
        GameSaveHeader header = new GameSaveHeader();
        header.gameId = mediator.getGameId();
        header.formatCode = table.getGameSetup().getFormatCode();
        header.gameSetup = table.getGameSetup().toJson();
        header.seed = mediator.getRandomSeed();
        header.startingCredits = table.getStartingCredits();
        header.buildCommit = SaveBuild.current().getBuildCommit();
        header.mode = plan.getMode().getId();
        header.tableId = tableId;
        header.tableDesc = table.getTableDesc();
        header.tournamentName = tournamentName;
        header.isPrivate = table.isPrivate();
        header.watchers = table.getWatchers().isEmpty() ? null : table.getWatchers();
        header.timer = timer.getCode();
        for (int i = 0; i < table.getSeats().size(); i++) {
            TableSeats.Seat seat = table.getSeats().get(i);
            GameSaveHeader.Seat saved = GameSaveHeader.seat(seat.getPlayerId(), seat.getPlayerId(), seat.getBotSkill(), seat.getDeck());
            saved.side = seat.getDeckSide().name();
            header.seats.add(saved);
        }
        hook(mediator, header);
    }

    /** @param newGameHeader the header of a game that starts now, or null for a resumed one */
    private void hook(SwccgGameMediator mediator, GameSaveHeader newGameHeader) {
        final String gameId = mediator.getGameId();
        mediator.setSaveHooks(new SwccgGameMediator.SaveHooks() {
            @Override
            public void started() {
                try {
                    _manager.start(gameId, OWNER, newGameHeader, mediator.getSaveRoot());
                } catch (SavedGameManager.BusyException e) {
                    LOG.warn("Game " + gameId + " is not being saved: no room");
                }
            }

            @Override
            public void answered(String playerId, String answer) {
                if (_manager.isLive(gameId))
                    _manager.answered(gameId, playerId, answer);
            }

            @Override
            public void touched() {
            }
        });
        mediator.addGameResultListener(new GameResultListener() {
            @Override
            public void gameFinished(String winner, String winReason, Map<String, String> losers, String winnerSide, String loserSide) {
                _manager.finished(gameId);
            }

            @Override
            public void gameFinishedForSeats(SeatPlan seatPlan, List<String> winners, String winReason, Map<String, String> losers) {
                _manager.finished(gameId);
            }

            @Override
            public void gameCancelled() {
                _manager.finished(gameId);
            }
        });
    }

    /** The saved games that are not in memory. */
    List<String> getWaiting() {
        List<String> ids = new java.util.ArrayList<>(_dao.getGameIds(OWNER));
        ids.removeIf(_manager::isLive);
        return ids;
    }

    /** The header of a saved game; null when there is none, or it can't be read (the save is then deleted). */
    GameSaveHeader getHeader(String gameId) {
        try {
            return _dao.loadHeader(gameId);
        } catch (IllegalArgumentException | com.google.gson.JsonParseException e) {
            LOG.error("The save of game " + gameId + " can't be read; it is deleted", e);
            forget(gameId);
            return null;
        }
    }

    /**
     * Loads a saved game and makes the server's game of it, with its bots; the caller puts it in the hall and resumes it.
     * @throws RuntimeException or an exception of the replay if it can't go on
     */
    SwccgGameMediator load(GameSaveHeader header, long graceMillis) throws Exception {
        SavedGameManager.LiveGame live = _manager.resumeSeats(header.gameId);
        if (live == null)
            throw new IllegalStateException("The save of game " + header.gameId + " is gone");
        SaveRoot root = live.getRoot();
        SwccgGameParticipant[] participants = header.seats.stream()
                .map(seat -> new SwccgGameParticipant(seat.playerId, seat.toDeck())).toArray(SwccgGameParticipant[]::new);
        HallGameTimer timer = HallGameTimer.fromCode(header.timer);
        SwccgGameMediator mediator = _swccgoServer.resumeGameForSeats(header.gameId, header.toSeatPlan(), header.tournamentName, participants, root,
                Boolean.TRUE.equals(header.isPrivate), timer.getDecisionTimeoutSeconds(), timer.getBankSeconds(),
                new java.util.Date(header.createdAt));
        if (header.watchers != null)
            _swccgoServer.setWatchers(mediator, header.watchers);
        for (GameSaveHeader.Seat seat : header.seats) {
            if (seat.bot != null) {
                SwccgAiController bot = root.bots().get(seat.playerId);
                com.gempukku.swccgo.ai.AiRegistry.register(header.gameId, seat.playerId, bot != null ? bot : _bots.apply(seat.bot));
            }
        }
        mediator.setGameSetup(_formats.storedSetup(header.formatCode, header.gameSetup));
        mediator.restoreClocks(header.clocks, header.extendedMinutes == null ? 0 : header.extendedMinutes,
                Boolean.TRUE.equals(header.actionTimerOff), graceMillis);
        mediator.restorePassing(header.passing);
        hook(mediator, null);
        return mediator;
    }

    /** Deletes a save. */
    void forget(String gameId) {
        _manager.finished(gameId);
    }

    /** Deletes saves nobody came back to in a long time. */
    void tick() {
        _manager.tick();
    }

    /** The server stops: saves every game as it is now and takes it off the server. */
    void saveAll() {
        for (SavedGameManager.LiveGame live : _manager.getLiveGames()) {
            String gameId = live.getGameId();
            SwccgGameMediator mediator = _swccgoServer.getGameById(gameId);
            if (mediator == null)
                continue;
            // the game's lock first, then the manager's: bots may be playing
            try {
                if (!mediator.getWriteLock().tryLock(STOP_WAIT_MILLIS, TimeUnit.MILLISECONDS)) {
                    LOG.warn("Game " + gameId + " is busy; it goes on from its last turn");
                    continue;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            try {
                _manager.saveAndUnload(gameId);
            } catch (RuntimeException e) {
                LOG.error("Game " + gameId + " could not be saved; it goes on from its last turn", e);
            } finally {
                mediator.getWriteLock().unlock();
            }
        }
    }

    // GameResumer.GameFactory
    @Override
    public void restoreSetup(SaveRoot root, GameSaveHeader header) {
        root.game().restoreGameFormat(_formats.effectiveFormat(_formats.storedSetup(header.formatCode, header.gameSetup)));
    }

    /** The game as it was at its start, to replay the move log on. */
    @Override
    public SaveRoot newGame(GameSaveHeader header) {
        GameSetup setup = _formats.storedSetup(header.formatCode, header.gameSetup);
        SwccgFormat format = _formats.effectiveFormat(setup);
        Map<String, SwccgDeck> decks = new LinkedHashMap<>();
        Map<String, Integer> clocks = new HashMap<>();
        Map<String, SwccgAiController> bots = new HashMap<>();
        for (GameSaveHeader.Seat seat : header.seats) {
            decks.put(seat.playerId, seat.toDeck());
            clocks.put(seat.playerId, 0);
            if (seat.bot != null)
                bots.put(seat.playerId, _bots.apply(seat.bot));
        }
        DefaultUserFeedback feedback = new DefaultUserFeedback();
        DefaultSwccgGame game = new DefaultSwccgGame(format, header.toSeatPlan(), decks, feedback, _library, clocks, false);
        feedback.setGame(game);
        game.getGameState().setRandomSeed(header.seed);
        game.getGameState().setStartingCredits(header.startingCredits);
        HallServer.applySetup(game.getGameState(), setup, format, HallServer.optionFormat(_formats, format));
        game.startGame();
        return new SaveRoot(game, feedback, bots);
    }

    // SavedGameManager.LiveGameHooks
    @Override
    public boolean tryLock(String gameId) {
        SwccgGameMediator mediator = _swccgoServer.getGameById(gameId);
        if (mediator == null)
            return true;
        if (!mediator.getWriteLock().tryLock())
            return false;
        _locked.put(gameId, mediator);
        return true;
    }

    @Override
    public void unlock(String gameId) {
        SwccgGameMediator mediator = _locked.remove(gameId);
        if (mediator != null)
            mediator.getWriteLock().unlock();
    }

    @Override
    public void unloaded(String gameId) {
        _swccgoServer.removeGame(gameId);
        LOG.info("Game " + gameId + " with more than two seats saved and taken off the server");
    }
}
