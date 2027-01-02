package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.save.GameResumer;
import com.gempukku.swccgo.game.save.GameSave;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameSaveDAO;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.GameSaveIncompatibleException;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.save.SavedGameManager;
import com.gempukku.swccgo.logic.timing.GameResultListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Saves two-player games between people, so a crash does not throw the game away.
 * After a restart the save stays interrupted until both players are at the table.
 */
final class PairSaves implements SavedGameManager.LiveGameHooks, GameResumer.GameFactory {
    private static final Logger LOG = LogManager.getLogger(PairSaves.class);
    static final String OWNER = GameSaveDAO.PAIR_OWNER;
    /** The owner of minigames between two people, which go on by themselves and are in nobody's list of unfinished games. */
    static final String MINI_OWNER = "~mini";
    static final int MAX_UNFINISHED = 2;
    static final String CAP_MESSAGE = "You can have at most two unfinished games against other players. Finish or leave one before starting another: yours are at the top of the Game Hall. Games against bots don't count.";

    private final String _owner;
    private final Clock _clock;
    private final Duration _retention;
    private final GameSaveDAO _dao;
    private final SavedGameManager _manager;
    private final SwccgoServer _swccgoServer;
    private final SwccgoFormatLibrary _formats;
    private final SwccgCardBlueprintLibrary _library;
    private final SecureRandom _random = new SecureRandom();
    private final Map<String, SwccgGameMediator> _locked = new ConcurrentHashMap<>();

    PairSaves(String owner, GameSaveDAO dao, GameSaveCodec codec, Clock clock, Duration retention, SwccgoServer swccgoServer,
              SwccgoFormatLibrary formats, SwccgCardBlueprintLibrary library) {
        _owner = owner;
        _clock = clock;
        _retention = retention;
        _dao = dao;
        _swccgoServer = swccgoServer;
        _formats = formats;
        _library = library;
        Duration never = Duration.ofDays(36500);
        _manager = new SavedGameManager(dao, codec, new GameResumer(codec, this), clock,
                new SavedGameManager.Settings(Integer.MAX_VALUE, never, never, retention));
        _manager.setHooks(this);
    }

    List<String> savedGameIds() {
        return _dao.getGameIds(_owner);
    }

    List<GameSaveHeader> savesOf(String player) {
        List<GameSaveHeader> found = new ArrayList<>();
        for (String gameId : savedGameIds()) {
            GameSaveHeader header = header(gameId);
            // For some hours minigames were saved too, which can't be continued: they hold nobody up
            if (header != null && seatOf(header, player) != null && !HallServer.miniGameEvent(header.tournamentName))
                found.add(header);
        }
        return found;
    }

    int unfinishedCount(String player) {
        return savesOf(player).size();
    }

    GameSaveHeader header(String gameId) {
        try {
            return _dao.loadHeader(gameId);
        } catch (RuntimeException exp) {
            LOG.error("The save of game " + gameId + " can't be read", exp);
            return null;
        }
    }

    GameSaveHeader saveBetween(String one, String two) {
        for (String gameId : savedGameIds()) {
            GameSaveHeader header = header(gameId);
            if (header != null && seatOf(header, one) != null && seatOf(header, two) != null)
                return header;
        }
        return null;
    }

    static GameSaveHeader.Seat seatOf(GameSaveHeader header, String player) {
        for (GameSaveHeader.Seat seat : header.seats)
            if (player.equals(seat.playerId))
                return seat;
        return null;
    }

    static String opponentOf(GameSaveHeader header, String player) {
        for (GameSaveHeader.Seat seat : header.seats)
            if (!player.equals(seat.playerId))
                return seat.playerId;
        return null;
    }

    void saveFrom(SwccgGameMediator mediator, String tournamentName, String tableDesc, LeagueBits bits) {
        if (mediator.getRandomSeed() == null)
            mediator.setRandomSeed(_random.nextLong());
        GameSaveHeader header = new GameSaveHeader();
        header.gameId = mediator.getGameId();
        header.formatCode = mediator.getFormat().getCode();
        header.seed = mediator.getRandomSeed();
        header.startingCredits = mediator.getGameState().getStartingCredits();
        header.buildCommit = SaveBuild.current().getBuildCommit();
        header.tournamentName = tournamentName;
        header.tableDesc = tableDesc;
        header.table = mediator.getMiniGame();
        header.isPrivate = mediator.isPrivate() ? true : null;
        header.bonusAbilities = mediator.getSwccgGame().useBonusAbilities() ? true : null;
        if (bits != null) {
            header.tableId = bits.leagueType;
            header.timer = bits.serie;
            header.leaguePairingId = bits.pairingId;
        }
        for (SwccgGameParticipant participant : mediator.getPlayersPlaying()) {
            GameSaveHeader.Seat seat = GameSaveHeader.seat(participant.getPlayerId(), participant.getPlayerId(), null, participant.getDeck());
            header.seats.add(seat);
        }
        hook(mediator, header);
    }

    /** League type and serie, kept on the header so a conceded save can still record the result. */
    record LeagueBits(String leagueType, String serie, Integer pairingId) {
    }

    private void hook(SwccgGameMediator mediator, GameSaveHeader newGameHeader) {
        final String gameId = mediator.getGameId();
        mediator.setSaveHooks(new SwccgGameMediator.SaveHooks() {
            @Override
            public void started() {
                try {
                    if (mediator.getGameSetup() != null && !mediator.getGameSetup().isDefault())
                        newGameHeader.gameSetup = mediator.getGameSetup().toJson();
                    _manager.start(gameId, _owner, newGameHeader, mediator.getSaveRoot());
                } catch (SavedGameManager.BusyException e) {
                    LOG.warn("Game " + gameId + " is not being saved: no room");
                }
            }

            @Override
            public void answered(String playerId, String answer) {
                if (_manager.isLive(gameId)) {
                    _manager.answered(gameId, playerId, answer);
                    // A crash can come between turns, so each answer is written.
                    _manager.persistNow(gameId);
                }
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
            public void gameCancelled() {
                _manager.finished(gameId);
            }
        });
    }

    SavedGameManager.LiveGame load(String gameId) throws GameSaveIncompatibleException {
        try {
            return _manager.resume(gameId);
        } catch (SavedGameManager.BusyException exp) {
            throw new IllegalStateException("No room to load the saved game", exp);
        } catch (GameSaveIncompatibleException exp) {
            GameSaveHeader header = header(gameId);
            if (header != null) {
                header.replayable = false;
                try {
                    _dao.save(gameId, _owner, new GameSave(header,
                            _dao.load(gameId).getLog(), null, 0, null));
                } catch (RuntimeException ignored) {
                }
            }
            throw exp;
        }
    }

    boolean canContinue(String gameId) {
        GameSaveHeader header = header(gameId);
        if (header == null)
            return false;
        if (Boolean.FALSE.equals(header.replayable))
            return false;
        try {
            SavedGameManager.LiveGame loaded = load(gameId);
            if (loaded == null)
                return false;
            _manager.saveAndUnload(gameId);
            return true;
        } catch (GameSaveIncompatibleException exp) {
            return false;
        }
    }

    void watch(SwccgGameMediator mediator, GameSaveHeader header) {
        hook(mediator, header);
    }

    /** The header and every answer of a saved game, or null. */
    GameSave getSave(String gameId) {
        return _manager.getSave(gameId);
    }

    /** A game made again from its save goes on being saved. */
    void goesOn(SwccgGameMediator mediator, GameSave save) {
        _manager.adopt(save, _owner, mediator.getSaveRoot());
        hook(mediator, null);
    }

    /** What is kept about a game besides its answers has changed. */
    void headerChanged(String gameId) {
        _manager.persistNow(gameId);
    }

    /** The saves that nobody came back to for too long. */
    List<GameSaveHeader> expired() {
        List<GameSaveHeader> old = new ArrayList<>();
        for (String gameId : savedGameIds()) {
            GameSaveHeader header = _manager.isLive(gameId) ? null : header(gameId);
            if (header != null && header.updatedAt <= _clock.millis() - _retention.toMillis())
                old.add(header);
        }
        return old;
    }

    void forget(String gameId) {
        _manager.finished(gameId);
    }

    void tick() {
        _manager.tick();
    }

    void saveAll() {
        for (SavedGameManager.LiveGame live : _manager.getLiveGames()) {
            String gameId = live.getGameId();
            SwccgGameMediator mediator = _swccgoServer.getGameById(gameId);
            if (mediator == null)
                continue;
            try {
                if (!mediator.getWriteLock().tryLock(3000, TimeUnit.MILLISECONDS)) {
                    LOG.warn("Game " + gameId + " is busy; it goes on from its last save");
                    continue;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            try {
                _manager.saveAndUnload(gameId);
            } catch (RuntimeException e) {
                LOG.error("Game " + gameId + " could not be saved", e);
            } finally {
                mediator.getWriteLock().unlock();
            }
        }
    }

    @Override
    public void restoreSetup(SaveRoot root, GameSaveHeader header) {
        root.game().restoreGameFormat(_formats.effectiveFormat(_formats.storedSetup(header.formatCode, header.gameSetup)));
    }

    @Override
    public SaveRoot newGame(GameSaveHeader header) {
        return GameFromHeader.start(header, _formats, _library, null);
    }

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
    }
}
