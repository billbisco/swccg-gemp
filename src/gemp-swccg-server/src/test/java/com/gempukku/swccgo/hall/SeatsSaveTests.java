package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameSave;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.GameStateHash;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.common.Phase;
import org.junit.Before;
import org.junit.Test;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/** Games for more than two players go on after a restart of the server (docs/multiplayer.md, ticket 25). */
public class SeatsSaveTests extends SeatsHallGame {
    private static final GameSaveCodec CODEC = new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, SaveBuild.current());

    /** What the database keeps. Without snapshots every resume replays the move log, as after an update of the server. */
    private static class Database extends InMemoryGameSaveDAO {
        boolean snapshots = true;
        int withSnapshot;

        @Override
        public synchronized void save(String gameId, String owner, GameSave save) {
            if (save.getSnapshot() != null)
                withSnapshot++;
            super.save(gameId, owner, snapshots ? save : new GameSave(save.getHeader(), save.getLog(), null, 0, null));
        }

        @Override
        public synchronized GameSave load(String gameId) { return super.load(gameId); }
        @Override
        public synchronized void delete(String gameId) { super.delete(gameId); }
        @Override
        public synchronized List<String> getGameIds(String owner) { return super.getGameIds(owner); }

        List<String> ids() { return getGameIds(SeatSaves.OWNER); }
        GameSaveHeader header() { return loadHeader(ids().get(0)); }
    }

    private final Database _database = new Database();

    @Before
    public void saveGames() {
        _server.hallServer.enableSeatSaves(_database, CODEC, Clock.systemUTC(), Duration.ofDays(15));
    }

    private static String position(SwccgGameMediator game) {
        return game.readSabaccTable(() -> GameStateHash.of(game.getSwccgGame()));
    }

    /** A new server process: nothing but the database is left. The game comes back and everyone opens their page again. */
    private void newServer() throws Exception {
        AiRegistry.unregisterGame(_gameId);
        openServer();
        for (Person person : _people.values())
            _server.member(person.player.getId(), person.player.getName());
        saveGames();
        _server.hallServer.resumeSeatGames();
        _game = _server.swccgoServer.getGameById(_gameId);
    }

    private void everyoneIsBack() throws Exception {
        assertNotNull("the game is back", _game);
        for (Person person : _people.values())
            person.openThePage();
    }

    /** Plays a while, stops the server, starts another one, and checks that the game is the same; then to the end. */
    private void restartInTheMiddle(boolean snapshot, String mode, String... seats) throws Exception {
        _database.snapshots = snapshot;
        start(mode, seats);
        int players = _game.getGameState().getSeatedPlayers().size();
        assertTrue(playUntil(() -> turns() >= players + 1));
        Map<String, String> before = row();
        // hold the game still while its position is noted; the stop saves it exactly there
        _game.getWriteLock().lock();
        String position;
        SwccgGameMediator old = _game;
        _game.readSabaccTable(() -> CODEC.write(_game.getSaveRoot())); // fails with the class that can't be saved, if there is one
        try {
            position = position(_game);
            _server.hallServer.saveSeatGames();
        } finally {
            _game.getWriteLock().unlock();
        }
        assertTrue("taken off the old server", old.isDestroyed());
        assertNull(_server.swccgoServer.getGameById(_gameId));
        long started = System.currentTimeMillis();
        // bots go on at once in the new server, so look at what was saved instead of the running game
        GameSave saved = _database.load(_gameId);
        assertEquals("the save ends where the game stopped", position, saved.getLog().getEntries().get(saved.getLog().size() - 1).hash());
        newServer();
        long took = System.currentTimeMillis() - started;
        assertNotNull(_game);
        //the same table in the hall, with its people and bots
        Map<String, String> after = row();
        for (String key : List.of("status", "players", "seats", "options", "tournament", "format"))
            assertEquals(key, before.get(key), after.get(key));
        assertEquals("PLAYING", after.get("status"));
        assertNotNull(_server.swccgoServer.getGameChatRoom(_gameId));
        for (String player : _game.getGameState().getSeatedPlayers()) {
            assertEquals(player, player.startsWith("~"), AiRegistry.isAi(_gameId, player));
            if (!player.startsWith("~"))
                assertTrue(_server.hallServer.isAtTable(player));
        }
        everyoneIsBack();
        int turns = turns();
        System.out.println("[seat saves] " + mode + " " + String.join(" ", seats) + (snapshot ? " by snapshot" : " by log") + ": back in " + took
                + " ms at turn " + turns + ", " + saved.getLog().size() + " entries, log " + saved.getLog().toBytes().length + " bytes, snapshot "
                + (saved.getSnapshot() == null ? "none" : saved.getSnapshot().length + " bytes"));
        assertEquals(snapshot, saved.getSnapshot() != null);
        assertTrue("snapshots can be taken", _database.withSnapshot > 0);
        playToTheEnd(mode + " after a restart");
        assertTrue("a finished game leaves no save", _database.ids().isEmpty());
    }

    @Test
    public void TwoAgainstTwoBySnapshot() throws Exception {
        //test1: 2 people, 2 bots, one of them RANDO, whose memory is in the snapshot
        restartInTheMiddle(true, "2v2", "Bill:dark", "Leia:light", "RANDO:dark", "BEGINNER:light");
    }

    @Test
    public void TwoAgainstTwoByLog() throws Exception {
        //test1: the same after an update of the server: every answer is replayed, the bots' too, and the passes the server gave
        restartInTheMiddle(false, "2v2", "Bill:dark", "Leia:light", "RANDO:dark", "BEGINNER:light");
        //the log had passes for people without a choice; otherwise this proves nothing about them
    }

    private boolean hasSnapshot() {
        try {
            GameSave save = _database.load(_gameId);
            return save != null && save.getSnapshot() != null;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** What a person is asked now in a battle with several players: battle (whom), join, pay or destiny; else null. */
    private String battleQuestion() {
        for (String name : _people.keySet()) {
            var decision = _game.isFinished() ? null : _game.getAwaitingDecision(name);
            if (decision != null && decision.getDecisionParameters().get("choose") != null)
                return decision.getDecisionParameters().get("choose")[0];
        }
        return null;
    }

    /** Everything that is asked now, without the numbers of the questions. */
    private static String questions(com.gempukku.swccgo.logic.timing.DefaultUserFeedback feedback) {
        StringBuilder text = new StringBuilder();
        for (String player : new java.util.TreeSet<>(feedback.getUsersPendingDecision())) {
            var decision = feedback.getAwaitingDecision(player);
            text.append(player).append(": ").append(decision.getText());
            for (var parameter : new java.util.TreeMap<>(decision.getDecisionParameters()).entrySet())
                text.append(' ').append(parameter.getKey()).append('=').append(java.util.Arrays.toString(parameter.getValue()));
            text.append('\n');
        }
        return text.toString();
    }

    @Test
    public void StoppedAtEveryQuestionOfABattleWithSeveralPlayers() throws Exception {
        //test1: the server stops while somebody chooses whom to battle, whether to join, who pays, who draws destiny: the
        // same question is there after a load from a snapshot with the answers since, and after a replay of the whole log
        // (such a question can't be written into a snapshot itself; the last quiet point before it is used)
        //test2: the game goes on to its end, however often it was stopped
        java.util.Set<String> wanted = new java.util.TreeSet<>();
        for (String question : List.of("battle", "join", "pay", "destiny"))
            for (String how : List.of("snapshot", "log"))
                wanted.add(question + " by " + how);
        long first = _seed;
        try {
            for (_seed = first; _seed < first + 25 && !wanted.isEmpty(); _seed++) {
                _people.clear();
                openTheHall();
                saveGames();
                start("ffa4", "Bill:dark", "Leia:light", "Han:dark", "Luke:light");
                while (!_game.isFinished()) {
                    String[] found = new String[1];
                    if (!playUntil(() -> {
                        String question = battleQuestion();
                        found[0] = question == null ? null : wanted.contains(question + " by snapshot") && hasSnapshot() ? question + " by snapshot"
                                : wanted.contains(question + " by log") ? question + " by log" : null;
                        return found[0] != null;
                    }))
                        break;
                    wanted.remove(found[0]);
                    var root = _game.getSaveRoot();
                    String asked = questions(root.feedback()), position = position(_game);
                    _database.snapshots = found[0].endsWith("snapshot");
                    stopServer();
                    GameSave saved = _database.load(_gameId);
                    assertEquals(found[0], _database.snapshots, saved.getSnapshot() != null);
                    newServer();
                    assertNotNull(found[0] + ", seed " + _seed, _game);
                    assertEquals(found[0], position, position(_game));
                    assertEquals(found[0], asked, questions(_game.getSaveRoot().feedback())); //test1
                    everyoneIsBack();
                    _database.snapshots = true; // from the next turn on
                    System.out.println("[seat saves] stopped at " + found[0] + ", seed " + _seed + ", turn " + turns() + ": " + asked.trim().replaceAll("\\s+", " "));
                }
                playToTheEnd("ffa4 stopped in battles"); //test2
                _database.ids().forEach(_database::delete);
            }
        } finally {
            _seed = first;
        }
        assertTrue("never asked: " + wanted, wanted.isEmpty());
    }

    @Test
    public void ThreeTeamsAndTheirForceDrainOption() throws Exception {
        //test1: 2 against 2 against 2, stopped twice: the teams and the option on Force drains come back both ways
        _options = Map.ofEntries(Map.entry("teamForceDrains", "noLimit"), Map.entry("battlePayments", "fixed"), Map.entry("partnersJoinAttack", "true"),
                Map.entry("trueOutOfPlay", "everyone"), Map.entry("uniqueCards", "perTeam"), Map.entry("sideCards", "eachOpponent"),
                Map.entry("everyTurnLosses", "everyTurn"), Map.entry("opponentsTurnForce", "eachTurn"), Map.entry("insertCards", "eachPlayer"),
                Map.entry("podraces", "perPlayer"), Map.entry("podraceLosers", "everybody"), Map.entry("presenceAllies", "true"));
        start("2v2v2", "Bill:dark", "BEGINNER:light", "Leia:dark", "ADVANCED:dark", "BEGINNER:light", "BEGINNER:dark");
        for (boolean snapshots : new boolean[]{true, false}) {
            int next = turns() + 3;
            assertTrue(playUntil(() -> turns() >= next));
            _database.snapshots = snapshots;
            stopServer();
            newServer();
            everyoneIsBack();
            var seats = _game.getGameState().getSeatsInPlay();
            assertEquals(List.of("Bill", seats.getPlan().getPlayers().get(3)), seats.getTeam(0));
            var location = _game.getGameState().getTopLocations().get(0);
            assertEquals(com.gempukku.swccgo.game.seats.SidePayments.Order.FIXED, seats.getPaymentOrder());
            assertTrue(seats.isPartnersMayJoinAttack());
            assertEquals("fixed,noLimit,true,everyone,perTeam,eachOpponent,everyTurn,eachTurn,eachPlayer,perPlayer,everybody,true", String.join(",", seats.getTableRules().values()));
            assertEquals(com.gempukku.swccgo.game.seats.SeatsInPlay.UniqueCards.PER_TEAM, seats.getUniqueCards());
            assertTrue(seats.isSideCardForEachOpponent() && seats.isEveryTurnCounted() && seats.isForceEachOpponentsTurn());
            assertTrue("no limit", !drainedAfterADrain(location));
        }
        playToTheEnd("2v2v2 after two restarts");
        //test2: without the option there is a limit after a load as well
        _people.clear();
        _options = Map.of();
        openTheHall();
        saveGames();
        start("3v3", "Bill:dark", "BEGINNER:light", "BEGINNER:dark", "BEGINNER:light", "BEGINNER:dark", "BEGINNER:light");
        assertTrue(playUntil(() -> turns() >= 4));
        stopServer();
        newServer();
        everyoneIsBack();
        assertEquals(com.gempukku.swccgo.game.seats.SidePayments.Order.MOST_PAID_FIRST, _game.getGameState().getSeatsInPlay().getPaymentOrder());
        assertTrue(drainedAfterADrain(_game.getGameState().getTopLocations().get(0)));
        playToTheEnd("3v3 after a restart");
    }

    /** Asks a copy of the state, so that the game itself stays as it was. */
    private boolean drainedAfterADrain(com.gempukku.swccgo.game.PhysicalCard location) {
        var seats = new com.gempukku.swccgo.logic.timing.SnapshotData().getDataForSnapshot(_game.getGameState().getSeatsInPlay());
        String opponent = seats.getOpponents("Bill").get(0);
        seats.forceDrained(location, "Bill", opponent);
        return seats.isForceDrainedThisRound(location, "Bill", opponent);
    }

    @Test
    public void ThreeAloneBySnapshot() throws Exception {
        restartInTheMiddle(true, "ffa3", "Bill:dark", "ADVANCED:light", "BEGINNER:dark");
    }

    @Test
    public void ThreeAloneByLog() throws Exception {
        restartInTheMiddle(false, "ffa3", "Bill:dark", "ADVANCED:light", "BEGINNER:dark");
    }

    private static final String[] EIGHT = {"Bill:dark", "Leia:light", "BEGINNER:dark", "BEGINNER:light", "ADVANCED:dark", "RANDO:light", "BEGINNER:dark", "ADVANCED:light"};

    @Test
    public void EightAloneBySnapshot() throws Exception {
        restartInTheMiddle(true, "ffa8", EIGHT);
    }

    @Test
    public void EightAloneByLog() throws Exception {
        restartInTheMiddle(false, "ffa8", EIGHT);
    }

    private void stopServer() {
        _server.hallServer.saveSeatGames();
    }

    @Test
    public void WhoMayWatchIsKnownAfterARestart() throws Exception {
        //test1: a private game with a named watcher is as private in the new server
        Player friend = _server.member(77, "Friend");
        _access = new TableAccess(false, null, TableAccess.Watch.NAMED, "Friend");
        start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
        assertTrue(playUntil(() -> turns() >= 2));
        stopServer();
        newServer();
        assertNotNull("the game is back", _game);
        assertTrue(_game.isPrivate() && _game.canWatch(friend) && _game.canWatch(_people.get("Leia").player));
        assertFalse(_game.canWatch(_server.member(78, "Other")));
        _server.swccgoServer.getGameChatRoom(_gameId).joinUser("Friend", false, false);
    }

    @Test
    public void ACrashLosesNoMoreThanATurn() throws Exception {
        //test1: the server dies without saving; the game goes on from the start of the turn, twice in a row, both ways
        start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
        assertTrue(playUntil(() -> turns() >= 5));
        int turns = turns();
        SwccgGameMediator dead = _game;
        // a snapshot was taken at the start of a turn, without anyone asking for it
        assertTrue("saved while playing: " + _database.saves, _database.saves >= 4 && _database.withSnapshot > 0);
        dead.getWriteLock().lock();
        try {
            dead.destroy(); // it never does anything again
        } finally {
            dead.getWriteLock().unlock();
        }
        System.out.println("[seat saves] crash at turn " + turns + ", saved turn " + _database.header().turn + ", " + _database.load(_gameId).getLog().size() + " entries");
        newServer();
        everyoneIsBack();
        assertTrue(turns + " " + turns(), turns() >= turns - 1);
        int resumedAt = turns();
        assertTrue(playUntil(() -> turns() >= resumedAt + 2));
        _database.snapshots = false;
        stopServer();
        newServer();
        everyoneIsBack();
        assertTrue("the log of a game that was loaded from a snapshot still replays", turns() >= resumedAt + 1);
        playToTheEnd("ffa3 after a crash and a restart");
    }

    /** One restart with someone out. */
    private void outStaysOut(boolean snapshot) throws Exception {
        _database.snapshots = snapshot;
        start("ffa4", "Bill:dark", "Leia:light", "Han:dark", "BEGINNER:light");
        assertTrue(playUntil(() -> turns() >= 3));
        concede("Leia");
        assertTrue(playUntil(() -> turns() >= 6));
        stopServer();
        assertEquals(List.of("Leia"), _database.header().out);
        newServer();
        everyoneIsBack();
        assertFalse(_game.isPlayerStillIn("Leia"));
        assertTrue(_game.isPlayerStillIn("Han"));
        assertTrue(_game.getGameStatus(), _game.getGameStatus().contains("out"));
        assertNull(_game.getAwaitingDecision("Leia"));
        playToTheEnd("ffa4 with one out, after a restart");
        assertNotEquals("Leia", _game.getWinnerNames());
    }

    @Test
    public void WhoIsOutStaysOutBySnapshot() throws Exception {
        outStaysOut(true);
    }

    @Test
    public void WhoIsOutStaysOutByLog() throws Exception {
        outStaysOut(false);
    }

    @Test
    public void AGameOfOnlyBotsIsNotResumed() throws Exception {
        //test1: the only person conceded: the bots do not play on after a restart, and the save is gone
        start("ffa3", "Bill:dark", "BEGINNER:light", "BEGINNER:dark");
        assertTrue(playUntil(() -> turns() >= 2));
        concede("Bill");
        stopServer();
        assertEquals(1, _database.ids().size());
        newServer();
        assertNull(_game);
        assertTrue(_database.ids().isEmpty());
        assertNull(row());
    }

    @Test
    public void AutoPassSettingsAreReplayed() throws Exception {
        //test1: what a player wants to be passed for changes what they are asked; the log knows when it changed
        _database.snapshots = false;
        start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
        _game.setPlayerAutoPassSettings("Bill", Set.of(Phase.ACTIVATE, Phase.DRAW));
        assertTrue(playUntil(() -> turns() >= 3));
        _game.setPlayerAutoPassSettings("Bill", Set.of());
        _game.setPlayerAutoPassSettings("Leia", Set.of(Phase.MOVE));
        assertTrue(playUntil(() -> turns() >= 6));
        stopServer();
        List<DecisionLog.Entry> entries = _database.load(_gameId).getLog().getEntries();
        assertEquals(3, entries.stream().filter(e -> DecisionLog.Mark.in(e.player()) == DecisionLog.Mark.AUTO).count());
        assertTrue("the server passed for people", entries.stream().anyMatch(e -> DecisionLog.Mark.in(e.player()) == DecisionLog.Mark.PASS));
        newServer();
        everyoneIsBack();
        assertTrue(turns() >= 6);
    }

    @Test
    public void PassesInAdvanceAreReplayedWithoutTheSettings() throws Exception {
        //test1: Bill is passed for, changes the setting in between; the save, by snapshot and by log, gives the same game
        for (boolean snapshot : new boolean[]{true, false}) {
            // the game of the round before is still saved
            for (String id : new ArrayList<>(_database.ids()))
                _database.delete(id);
            _people.clear();
            openTheHall();
            saveGames();
            _database.snapshots = snapshot;
            start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
            _game.getPassing("Bill").setPreset(com.gempukku.swccgo.game.asking.AskingSettings.Preset.QUICK);
            // pressed again and again: nearly everything Bill could do is passed
            assertTrue(playUntil(() -> {
                _game.getPassing("Bill").setUntil(com.gempukku.swccgo.game.asking.AskingSettings.Until.TURN);
                return turns() >= 4;
            }));
            _game.getPassing("Bill").setPreset(com.gempukku.swccgo.game.asking.AskingSettings.Preset.EVERY_TIME);
            assertTrue(playUntil(() -> turns() >= 6));
            assertTrue(_game.getPassing("Bill").getPassedCount() > 0);
            stopServer();
            // The game of the first pass is still in the database
            int turn = _database.loadHeader(_gameId).turn;
            newServer();
            everyoneIsBack();
            assertEquals(turn, turns());
            assertTrue(playUntil(() -> turns() >= turn + 3));
            stopServer();
        }
    }

    @Test
    public void TheClocksGoOn() throws Exception {
        //test1: used time is kept, the time while the server was down and the first minutes after are free
        for (boolean snapshot : new boolean[]{true, false}) {
            _people.clear();
            openTheHall();
            saveGames();
            _database.snapshots = snapshot;
            start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
            assertTrue(playUntil(() -> turns() >= 2));
            var clocks = SwccgGameMediator.class.getDeclaredField("_playerClocks");
            clocks.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Integer> used = (Map<String, Integer>) clocks.get(_game);
            used.put("Leia", 1234);
            stopServer();
            newServer();
            everyoneIsBack();
            assertEquals(Integer.valueOf(1234), new HashMap<>((Map<?, ?>) clocks.get(_game)).get("Leia"));
            //someone who is asked something and is not back yet is not put out before the free minutes are over
            Person leia = _people.remove("Leia");
            assertTrue(waitsFor("Leia"));
            var asked = SwccgGameMediator.class.getDeclaredField("_decisionQuerySentTimes");
            asked.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Long> times = (Map<String, Long>) asked.get(_game);
            times.put("Leia", System.currentTimeMillis() - 3_600_000);
            _game.cleanup();
            assertTrue(_game.isPlayerStillIn("Leia"));
            var until = SwccgGameMediator.class.getDeclaredField("_clocksStandUntil");
            until.setAccessible(true);
            until.set(_game, System.currentTimeMillis() - 3_600_000);
            _game.cleanup();
            assertFalse(_game.isPlayerStillIn("Leia"));
            _people.put("Leia", leia);
            concede("Bill");
            assertTrue(playUntil(_game::isFinished) || _game.isFinished());
            for (String id : new ArrayList<>(_database.ids()))
                _database.delete(id);
        }
    }

    @Test
    public void AGameThatCannotGoOnEndsPolitely() throws Exception {
        //test1: a card works differently now, so the replay goes another way: the hall says so, the save and the table are gone
        start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
        assertTrue(playUntil(() -> turns() >= 3));
        stopServer();
        GameSave good = _database.load(_gameId);
        DecisionLog other = new DecisionLog();
        for (DecisionLog.Entry e : good.getLog().getEntries())
            other.add(e.player(), e.answer(), "0000000000000000");
        _database.save(_gameId, SeatSaves.OWNER, new GameSave(good.getHeader(), other, null, 0, null));
        newServer();
        assertNull(_game);
        assertTrue(_database.ids().isEmpty());
        assertNull(row());
        assertFalse(AiRegistry.isAi(_gameId, "~OzzelBot"));
        var room = _server.chatServer.getChatRoom(com.gempukku.swccgo.chat.ChatServer.GAME_HALL_ROOM_NAME);
        var heard = room.joinUser("Leia", true, false);
        assertTrue(heard.stream().anyMatch(m -> m.getMessage().contains("The game of Bill, Leia can't be continued")));
        assertTrue(heard.stream().anyMatch(m -> m.getMessage().contains("the record was left as it is")));
        //test2: nobody has a loss for it. Startup asks which unfinished replays to keep, and the history has it as called off.
        org.mockito.Mockito.verify(_server.gameRecorder).keepStoppedSeats(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
        org.mockito.Mockito.verify(_server.gameRecorder).discardUnfinishedExcept(org.mockito.ArgumentMatchers.any());
        org.mockito.Mockito.verifyNoMoreInteractions(_server.gameRecorder);
        org.mockito.Mockito.verifyNoInteractions(_server.botStatsDAO, _server.inGameStatisticsDAO, _server.leagueService);
    }

    @Test
    public void ResumedGamesNeedRoomToo() throws Exception {
        //test1: 4 games for 8 are saved, 3 fit; the fourth waits in the database and comes when there is room
        start("ffa8", EIGHT);
        stopServer();
        GameSave save = _database.load(_gameId);
        for (int i = 1; i <= 3; i++) {
            GameSaveHeader header = GameSaveHeader.fromJson(save.getHeader().toJson());
            header.gameId = "copy" + i;
            header.tableId = "table" + i;
            _database.save(header.gameId, SeatSaves.OWNER, new GameSave(header, save.getLog(), save.getSnapshot(), save.getSnapshotLogSize(), save.getSnapshotFingerprint()));
        }
        openServer();
        saveGames();
        _server.hallServer.resumeSeatGames();
        List<SwccgGameMediator> back = new ArrayList<>();
        for (String id : List.of(_gameId, "copy1", "copy2", "copy3"))
            if (_server.swccgoServer.getGameById(id) != null)
                back.add(_server.swccgoServer.getGameById(id));
        assertEquals(3, back.size());
        assertEquals(4, _database.ids().size());
        _server.swccgoServer.removeGame(back.get(0).getGameId());
        _server.hallServer.cleanup();
        _database.delete(back.get(0).getGameId());
        _server.hallServer.resumeSeatGames();
        assertEquals(3, _server.hallServer.getTablesCount());
        stopServer();
    }

    private void answer(String name, String answer) throws Exception {
        Person person = _people.get(name);
        _game.playerAnswered(person.player, person.channel, _game.getAwaitingDecision(name).getAwaitingDecisionId(), answer);
    }

    /** Someone goes back to the earliest state still kept, and everyone agrees. */
    private void revertToTheEarliest() throws Exception {
        // The server passes on its own thread, for who has no choice and for passes in advance: look between two answers, and
        // only at a question that a page would show
        String[] found = new String[1];
        assertTrue(playUntil(() -> {
            found[0] = _game.readSabaccTable(() -> {
                var feedback = _game.getSaveRoot().feedback();
                for (String name : _people.keySet())
                    if (feedback.getAwaitingDecision(name) != null && feedback.getAwaitingDecision(name).getText().startsWith("Choose Deploy action")
                            && !feedback.isToBePassed(name) && !_game.getSwccgGame().getSnapshots().isEmpty())
                        return name;
                return null;
            });
            return found[0] != null;
        }));
        String asked = found[0];
        answer(asked, "revert");
        assertTrue(_game.getAwaitingDecision(asked).getText(), _game.getAwaitingDecision(asked).getText().contains("revert"));
        answer(asked, "0");
        for (int i = 0; i < 2; i++)
            for (String name : _people.keySet())
                if (_game.getAwaitingDecision(name) != null && _game.getAwaitingDecision(name).getText().startsWith("Do you want to allow game to be reverted"))
                    answer(name, "0");
        assertTrue(_game.getGameState().getLastMessages().toString(), _game.getGameState().getLastMessages().stream().anyMatch(m -> m.contains("Reverted to previous game state")));
    }

    @Test
    public void RevertsReplayAlsoAfterALoadFromASnapshot() throws Exception {
        //test1: a revert to before the last snapshot: the snapshot can't repeat it, the whole log can
        start("ffa3", "Bill:dark", "Leia:light", "Han:dark");
        assertTrue(playUntil(() -> turns() >= 5));
        revertToTheEarliest();
        stopServer();
        newServer();
        everyoneIsBack();
        //test2: after a load from a snapshot there is less to go back to; the log of such a game replays as well
        assertTrue(playUntil(() -> turns() >= 5 && hasSnapshot()));
        stopServer();
        assertTrue(hasSnapshot());
        newServer();
        everyoneIsBack();
        int turns = turns();
        assertTrue(playUntil(() -> turns() >= turns + 2));
        revertToTheEarliest();
        assertTrue(playUntil(() -> turns() >= turns + 3));
        _database.snapshots = false;
        stopServer();
        GameSave save = _database.load(_gameId);
        assertTrue(save.getLog().getEntries().stream().anyMatch(e -> DecisionLog.Mark.in(e.player()) == DecisionLog.Mark.LOADED));
        newServer();
        everyoneIsBack();
        assertEquals(save.getHeader().turn, turns());
        playToTheEnd("ffa3 with reverts and restarts");
    }

    /** For a long run: {@code -Dseats.saveGames=N} plays N seeds of each table with a restart every few turns, in turn by snapshot and by log. */
    @Test
    public void ManyRestarts() throws Exception {
        int games = Integer.getInteger("seats.saveGames", 0);
        org.junit.Assume.assumeTrue("not asked for", games > 0);
        String[][] tables = {{"ffa3", "Bill:dark", "RANDO:light", "Leia:dark"}, {"2v2", "Bill:dark", "Leia:light", "RANDO:dark", "ADVANCED:light"},
                {"2v2", "Bill:light", "BEGINNER:dark", "ADVANCED:light", "BEGINNER:dark"}, {"ffa5", "Bill:dark", "Leia:light", "RANDO:dark", "ADVANCED:light", "BEGINNER:dark"}};
        List<String> broken = new ArrayList<>();
        long first = _seed;
        for (String[] table : tables)
            for (_seed = first; _seed < first + games; _seed++) {
                String label = String.join(" ", table) + " seed " + _seed;
                _people.clear();
                openTheHall();
                saveGames();
                int restarts = 0;
                long longest = 0;
                try {
                    start(table[0], java.util.Arrays.copyOfRange(table, 1, table.length));
                    while (!_game.isFinished()) {
                        int next = turns() + 3;
                        // stop anywhere, also in the middle of a battle
                        int answers = _people.get("Bill").answers + (int) (_seed * 7 + restarts * 13) % 23;
                        if (!playUntil(() -> turns() >= next && _people.get("Bill").answers >= answers))
                            break;
                        _database.snapshots = restarts % 2 == 0;
                        stopServer();
                        if (_database.ids().isEmpty())
                            break;
                        GameSave saved = _database.load(_gameId);
                        long started = System.currentTimeMillis();
                        newServer();
                        if (!saved.getHeader().hasPersonIn()) {
                            assertNull("only bots were left", _game);
                            break;
                        }
                        longest = Math.max(longest, System.currentTimeMillis() - started);
                        assertNotNull("lost at turn " + next, _game);
                        everyoneIsBack();
                        restarts++;
                    }
                    if (_game != null)
                        assertEquals("Finished", _game.getGameStatus());
                    System.out.println("[seat saves] " + label + ": " + restarts + " restarts, longest " + longest + " ms, "
                            + (_game != null ? "won by " + _game.getWinnerNames() : "ended when only bots were left"));
                } catch (Exception | AssertionError e) {
                    broken.add(label + " after " + restarts + " restarts: " + e);
                    System.out.println("[seat saves] BROKEN " + broken.get(broken.size() - 1).replaceAll("\\s+", " "));
                }
                for (String id : new ArrayList<>(_database.ids()))
                    _database.delete(id);
                AiRegistry.unregisterGame(_gameId);
            }
        _seed = first;
        assertTrue(String.join("\n", broken), broken.isEmpty());
    }

    @Test
    public void AGameForTwoWritesNothingNew() {
        //test1: the header of a two-player save has none of the new fields, and the log none of the marks
        var header = PlayNowSaves.header("g", "Bill", com.gempukku.swccgo.guest.PlayNowSide.DARK, com.gempukku.swccgo.guest.PlayNowBot.OZZEL, 5);
        var json = com.google.gson.JsonParser.parseString(header.toJson()).getAsJsonObject();
        assertEquals(Set.of("version", "gameId", "formatCode", "seed", "startingCredits", "seats", "buildCommit", "createdAt", "updatedAt", "turn"), json.keySet());
        assertEquals(Set.of("playerId", "displayName", "deckName", "cards", "cardsOutsideDeck", "deckHash"), json.getAsJsonArray("seats").get(0).getAsJsonObject().keySet());
        assertNull(GameSaveHeader.fromJson(header.toJson()).toSeatPlan());
        assertNull(DecisionLog.Mark.in("Bill"));
        assertNull(DecisionLog.Mark.in("~OzzelBot"));
    }

    /** The position hash of a game for two as it was written before games for more than two were saved. */
    private static String hashBefore(com.gempukku.swccgo.game.SwccgGame game) throws Exception {
        var gs = game.getGameState();
        var sb = new StringBuilder();
        var players = List.of(game.getDarkPlayer(), game.getLightPlayer());
        for (String p : players)
            sb.append(p).append(':').append(gs.getPlayersLatestTurnNumber(p)).append(';');
        sb.append('|').append(gs.getCurrentPhase()).append('|').append(gs.getCurrentPlayerId()).append('|').append(game.getWinner()).append('\n');
        var all = new ArrayList<>(gs.getAllPermanentCards());
        all.sort(java.util.Comparator.comparingInt(com.gempukku.swccgo.game.PhysicalCard::getPermanentCardId));
        for (var c : all)
            sb.append(c.getPermanentCardId()).append(':').append(c.getBlueprintId(true)).append(':').append(c.getZone()).append(':').append(c.getZoneOwner())
                    .append(':').append(id(c.getAtLocation())).append(':').append(id(c.getAttachedTo())).append(':').append(id(c.getStackedOn())).append('\n');
        for (String p : players)
            for (var z : List.of(com.gempukku.swccgo.common.Zone.HAND, com.gempukku.swccgo.common.Zone.RESERVE_DECK, com.gempukku.swccgo.common.Zone.FORCE_PILE,
                    com.gempukku.swccgo.common.Zone.USED_PILE, com.gempukku.swccgo.common.Zone.LOST_PILE, com.gempukku.swccgo.common.Zone.OUT_OF_PLAY)) {
                sb.append(p).append(z);
                if (gs.getCardPile(p, z) != null)
                    for (var c : gs.getCardPile(p, z))
                        sb.append(',').append(c.getPermanentCardId());
                sb.append('\n');
            }
        byte[] h = java.security.MessageDigest.getInstance("SHA-256").digest(sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return java.util.HexFormat.of().formatHex(h, 0, 8);
    }

    private static int id(com.gempukku.swccgo.game.PhysicalCard card) {
        return card == null ? -1 : card.getPermanentCardId();
    }

    @Test
    public void AGameForTwoHasTheHashesItAlwaysHad() throws Exception {
        //test1: hashes in saves from before still match, so those games go on
        String gameId = _server.hallServer.startPlayNowGame("Bill", _server.member(1, "Bill"), com.gempukku.swccgo.guest.PlayNowSide.DARK,
                com.gempukku.swccgo.guest.PlayNowBot.OZZEL, "10.0.0.1");
        var game = _server.swccgoServer.getGameById(gameId).getSwccgGame();
        assertEquals(hashBefore(game), GameStateHash.of(game));
    }
}
