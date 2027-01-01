package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.HeadlessBotVsBotRunner;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.ai.seats.MultiSeatAi;
import com.gempukku.swccgo.db.BigGameDAO;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.db.GameHistoryDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.save.GameSave;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.game.seats.Multiplayer;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import org.junit.Assume;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * What big games cost a server (docs/multiplayer.md, "Opening big games on Play"). By hand: -Dseats.load=3 plays that many
 * games for 8 people at once, each with an open page, a replay and saves, beside one game for two. First as fast as the
 * machine can for until one is in round 7 (seats.loadRounds), at most seats.loadSeconds (360), then for 60 seconds with one answer a second at each table, as fast people play.
 */
public class BigGamesLoadTests {
    private static final ThreadMXBean THREADS = ManagementFactory.getThreadMXBean();
    private static final GameSaveCodec CODEC = new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, SaveBuild.current());

    @Rule
    public TemporaryFolder _replays = new TemporaryFolder();

    private PlayNowTestServer _server;
    private volatile long _pause;
    private volatile boolean _stop;
    private volatile Throwable _failure;
    /** Everybody answers under the read lock; the heap is measured under the write lock, when nothing moves. */
    private final java.util.concurrent.locks.ReadWriteLock _playing = new java.util.concurrent.locks.ReentrantReadWriteLock(true);

    /** Milliseconds of many answers. */
    private static class Times {
        private final List<Double> _all = new ArrayList<>();

        synchronized void add(long nanos) {
            _all.add(nanos / 1e6);
        }

        synchronized String take() {
            List<Double> sorted = new ArrayList<>(_all);
            _all.clear();
            if (sorted.isEmpty())
                return "none";
            Collections.sort(sorted);
            double sum = sorted.stream().mapToDouble(d -> d).sum();
            return String.format("%d, mean %.1f, half under %.1f, 95%% under %.1f, 99%% under %.1f, longest %.0f ms", sorted.size(), sum / sorted.size(),
                    sorted.get(sorted.size() / 2), sorted.get(sorted.size() * 95 / 100), sorted.get(sorted.size() * 99 / 100), sorted.get(sorted.size() - 1));
        }
    }

    /** A person at an open page. What they get is made into XML, as the server does. */
    private static class Page implements ParticipantCommunicationVisitor {
        final Player player;
        final SwccgAiController mind = new MultiSeatAi(new BeginnerAi());
        final Document document;
        int channel;

        Page(Player player) throws Exception {
            this.player = player;
            document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        }

        @Override
        public void visitChannelNumber(int channelNumber) {
            channel = channelNumber;
        }

        @Override
        public void visitClock(Map<String, Integer> secondsLeft) {
        }

        @Override
        public void visitGameEvent(GameEvent event) {
            new EventSerializer().serializeEvent(document, event);
        }
    }

    private class Table {
        final SwccgGameMediator game;
        final List<Page> pages = new ArrayList<>();
        final Times answers = new Times(), cpu = new Times(), looks = new Times();

        Table(SwccgGameMediator game, List<Player> people) throws Exception {
            this.game = game;
            for (Player person : people) {
                Page page = new Page(person);
                pages.add(page);
                game.signupUserForGame(person, page);
            }
        }

        void look() throws Exception {
            long started = THREADS.getCurrentThreadCpuTime();
            for (Page page : pages)
                game.processVisitor(game.getCommunicationChannel(page.player, page.channel), page.channel, page.player.getName(), page);
            looks.add(THREADS.getCurrentThreadCpuTime() - started);
        }

        boolean answerOne() throws Exception {
            for (Page page : pages) {
                String name = page.player.getName();
                List<String> tries = new ArrayList<>();
                AwaitingDecision asked = game.readSabaccTable(() -> {
                    AwaitingDecision decision = game.isFinished() ? null : game.getAwaitingDecision(name);
                    if (decision != null) {
                        page.mind.setGame(game.getSwccgGame());
                        tries.add(page.mind.decide(name, decision, game.getGameState()));
                        tries.addAll(ForcedAnswers.answers(decision));
                    }
                    return decision;
                });
                if (asked == null)
                    continue;
                for (String answer : tries) {
                    if (game.isFinished() || game.getAwaitingDecision(name) != asked)
                        break;
                    long wall = System.nanoTime(), used = THREADS.getCurrentThreadCpuTime();
                    game.playerAnswered(page.player, page.channel, asked.getAwaitingDecisionId(), answer);
                    answers.add(System.nanoTime() - wall);
                    long took = THREADS.getCurrentThreadCpuTime() - used;
                    cpu.add(took);
                    if (took > 1_000_000_000L)
                        say(String.format("  a slow answer: %.1f s in round %s, %s to \"%s\"", took / 1e9, game.getSeatCount() > 2 ? round() : "-", answer, asked.getText()));
                }
                look();
                return true;
            }
            return false;
        }

        Thread play() {
            Thread thread = new Thread(() -> {
                try {
                    while (!_stop && !game.isFinished()) {
                        long pause = _pause;
                        if (pause > 0)
                            Thread.sleep(pause);
                        boolean answered;
                        _playing.readLock().lock();
                        try {
                            answered = answerOne();
                        } finally {
                            _playing.readLock().unlock();
                        }
                        if (!answered)
                            Thread.sleep(1);
                    }
                } catch (Throwable failure) {
                    _failure = failure;
                }
            });
            thread.start();
            return thread;
        }

        int round() {
            return game.readSabaccTable(() -> game.getGameState().getSeatsInPlay().getRound());
        }
    }

    private double heap() throws Exception {
        _playing.writeLock().lock();
        try {
            for (int i = 0; i < 3; i++) {
                System.gc();
                Thread.sleep(150);
            }
            return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed() / 1048576.0;
        } finally {
            _playing.writeLock().unlock();
        }
    }

    private static void say(String line) {
        System.out.println("[load] " + line);
    }

    private static double cpuSeconds() {
        return ((com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean()).getProcessCpuTime() / 1e9;
    }

    /** One game for two against a bot until told to stop, a person answering every tenth of a second. */
    private Thread forTwo(Times answers) {
        Thread thread = new Thread(() -> {
            try {
                for (int n = 0; !_stop; n++) {
                    String seat = PlayNowSide.LIGHT.getSeatName();
                    SwccgGameMediator game = _server.swccgoServer.getGameById(
                            _server.hallServer.startPlayNowGame("guest" + n, null, PlayNowSide.LIGHT, PlayNowBot.values()[0], "10.0.0." + n));
                    Table table = new Table(game, List.of(PlayNowTestServer.seat(seat)));
                    while (!_stop && !game.isFinished()) {
                        Thread.sleep(100);
                        _playing.readLock().lock();
                        try {
                            long started = System.nanoTime();
                            if (table.answerOne())
                                answers.add(System.nanoTime() - started);
                        } finally {
                            _playing.readLock().unlock();
                        }
                    }
                }
            } catch (Throwable failure) {
                _failure = failure;
            }
        });
        thread.start();
        return thread;
    }

    @Test
    public void WhatBigGamesCost() throws Exception {
        //test1: memory before, during and after; time of an answer; what a game for two beside them notices
        int games = Integer.getInteger("seats.load", 0);
        Assume.assumeTrue("by hand: -Dseats.load=3", games > 0);
        Multiplayer.setForTests(true);
        try {
            measure(games);
        } finally {
            _stop = true;
            Multiplayer.setForTests(null);
        }
    }

    private void measure(int games) throws Exception {
        InMemoryGameSaveDAO saves = new InMemoryGameSaveDAO() {
            @Override
            public synchronized void save(String gameId, String owner, GameSave save) {
                super.save(gameId, owner, save);
            }
        };
        _server = new PlayNowTestServer();
        _server.hallServer.setOperational();
        _server.hallServer.enableSeatSaves(saves, CODEC, Clock.systemUTC(), Duration.ofDays(15));
        var field = SwccgoServer.class.getDeclaredField("_deckDao");
        field.setAccessible(true);
        DeckDAO decks = (DeckDAO) field.get(_server.swccgoServer);
        for (String[] deck : new String[][]{{"dark", HeadlessBotVsBotRunner.WC96_ANH_DARK}, {"light", HeadlessBotVsBotRunner.WC96_ANH_LIGHT}})
            when(decks.getDeckForPlayer(any(Player.class), eq(deck[0]))).thenAnswer(
                    i -> DeckSerialization.buildDeckFromContents(deck[0], deck[1], VirtualTableScenario._cardLibrary));
        when(_server.playerDAO.getPlayer(anyString(), anyBoolean())).thenAnswer(i -> _server.playerDAO.getPlayer(i.<String>getArgument(0)));
        BigGameDAO shelf = mock(BigGameDAO.class, withSettings().stubOnly());
        when(shelf.isAvailable()).thenReturn(!Boolean.getBoolean("seats.loadNoReplays"));
        GameHistoryService history = new GameHistoryService(mock(GameHistoryDAO.class));
        history.setBigGameDAO(shelf);
        GameRecorder recorder = new GameRecorder(history, null, _server.playerDAO, _replays.getRoot());
        doAnswer(i -> {
            recorder.recordSeats(i.getArgument(0), i.<SeatPlan>getArgument(1), i.getArgument(2), i.<Date>getArgument(3));
            return null;
        }).when(_server.gameRecorder).recordSeats(any(), any(), any(), any());

        // a game for two alone; it also warms the engine up
        Times two = new Times();
        Thread other = forTwo(two);
        Thread.sleep(40_000);
        two.take();
        double cpu = cpuSeconds();
        Thread.sleep(30_000);
        say("game for two, alone: answers " + two.take() + "; " + String.format("%.0f%% of a core", (cpuSeconds() - cpu) / 0.3));
        double before = heap();
        say(String.format("heap before: %.0f MB", before));

        List<Table> tables = new ArrayList<>();
        for (int g = 0; g < games; g++) {
            AwaitingTable table = null;
            List<Player> people = new ArrayList<>();
            for (int seat = 0; seat < 8; seat++) {
                Player person = _server.member(1000 + 8 * g + seat, "Table" + (g + 1) + "Person" + (seat + 1));
                people.add(person);
                String deck = seat % 2 == 0 ? "dark" : "light";
                if (table == null)
                    table = _server.hallServer.createNewTable("open", person, deck, false, "", false, null, false, null, null, false, false, Map.of("players", "ffa8"));
                else
                    _server.hallServer.joinTableAsPlayer(table.getTableId(), person, deck, false, null, null);
            }
            tables.add(new Table(_server.swccgoServer.getGameById(table.getStartedGameId()), people));
        }
        clearInvocations(_server.gameRecorder, _server.playerDAO, decks);
        say(String.format("heap with %d games for 8 at their start: %.0f MB more", games, heap() - before));

        two.take();
        long started = System.currentTimeMillis();
        cpu = cpuSeconds();
        // what the replays would take if they were held in memory, as those of games for two are
        List<GameCommunicationChannel> memory = new ArrayList<>();
        if (Boolean.getBoolean("seats.loadInMemory"))
            for (Table table : tables)
                for (Page page : table.pages) {
                    GameCommunicationChannel watcher = new GameCommunicationChannel(page.player.getName(), 0);
                    table.game.addGameStateListener(page.player.getName(), watcher);
                    memory.add(watcher);
                }
        List<Thread> threads = new ArrayList<>();
        for (Table table : tables)
            threads.add(table.play());
        int steps = 48;
        for (int step = 1; step <= steps; step++) {
            Thread.sleep(Integer.getInteger("seats.loadSeconds", 360) * 1000L / steps);
            check();
            if (tables.stream().anyMatch(t -> t.round() >= Integer.getInteger("seats.loadRounds", 7) || t.game.isFinished()))
                break;
            if (step % 2 == 0)
                say(String.format("after %d s of full speed: rounds %s, heap %.0f MB more", (System.currentTimeMillis() - started) / 1000,
                    tables.stream().map(t -> t.round() + (t.game.isFinished() ? " (over)" : "")).toList(), heap() - before));
        }
        double seconds = (System.currentTimeMillis() - started) / 1000.0;
        say(String.format("full speed: %.0f%% of a core", (cpuSeconds() - cpu) * 100 / seconds));
        for (Table table : tables)
            say("  a big game: processor time of an answer " + table.cpu.take() + "; of showing it to 8 pages " + table.looks.take());
        say("  game for two beside it: answers " + two.take());

        _pause = 1000;
        Thread.sleep(2000);
        tables.forEach(t -> { t.answers.take(); t.cpu.take(); t.looks.take(); });
        two.take();
        cpu = cpuSeconds();
        Thread.sleep(60_000);
        check();
        say(String.format("one answer a second at each table: %.0f%% of a core (the scripts' thinking and the game for two included)", (cpuSeconds() - cpu) / 0.6));
        for (Table table : tables)
            say("  a big game: an answer takes " + table.answers.take());
        say("  game for two beside it: answers " + two.take());

        _stop = true;
        other.join();
        for (Thread thread : threads)
            thread.join();
        check();
        clearInvocations(_server.gameRecorder, _server.playerDAO, decks);
        double all = heap();
        say(String.format("heap at the end, rounds %s: %.0f MB more", tables.stream().map(Table::round).toList(), all - before));
        if (!memory.isEmpty()) {
            int events = 0;
            for (GameCommunicationChannel watcher : memory)
                events += watcher.consumeGameEvents().size();
            double without = heap();
            say(String.format("  replays held in memory would take %.0f MB (%d events)", all - without, events));
            all = without;
        }
        if (Boolean.getBoolean("seats.loadHistogram"))
            histogram();
        for (Table table : tables)
            say(String.format("  %d people in, %d states to go back to", table.game.getGameState().getSeatsInPlay().getPlayersIn().size(),
                    ((DefaultSwccgGame) table.game.getSwccgGame()).getSnapshots().size()));
        for (Table table : tables)
            ((DefaultSwccgGame) table.game.getSwccgGame()).forgetSnapshots();
        double bare = heap();
        say(String.format("  the states to go back to take %.0f MB, all the rest %.0f MB", all - bare, bare - before));
        for (Table table : tables) {
            GameSave save = saves.load(table.game.getGameId());
            if (save != null)
                say(String.format("  saved game: snapshot %.1f MB, move log %.2f MB", save.getSnapshot() == null ? 0 : save.getSnapshot().length / 1048576.0, save.getLog().toBytes().length / 1048576.0));
        }
        // the replays are finished when a game ends: all but one concede
        for (Table table : tables) {
            long begun = System.nanoTime();
            for (Page page : table.pages)
                if (!table.game.isFinished()) {
                    table.game.concede(page.player);
                    for (int i = 0; i < 50 && !table.game.isFinished() && table.game.isPlayerStillIn(page.player.getName()); i++)
                        table.answerOne();
                }
            say(String.format("  end of a game: %.1f s, %s", (System.nanoTime() - begun) / 1e9, table.game.getGameStatus()));
        }
        clearInvocations(_server.gameRecorder, _server.playerDAO, decks);
        say(String.format("heap when the games are over, still on the server: %.0f MB more; replays on disk %.1f MB", heap() - before, size(_replays.getRoot()) / 1048576.0));
        List<String> ids = new ArrayList<>();
        for (Table table : tables)
            ids.add(table.game.getGameId());
        tables.clear();
        threads.clear();
        for (String id : ids)
            _server.swccgoServer.removeGame(id);
        // the games for two that were played beside them
        var running = SwccgoServer.class.getDeclaredField("_runningGames");
        running.setAccessible(true);
        for (Object id : new ArrayList<>(((Map<?, ?>) running.get(_server.swccgoServer)).keySet()))
            _server.swccgoServer.removeGame((String) id);
        _server.hallServer.cleanup();
        clearInvocations(_server.gameRecorder, _server.playerDAO, decks);
        say(String.format("heap after they left the server: %.0f MB more", heap() - before));
    }

    private static long size(File file) {
        if (file.isFile())
            return file.length();
        long size = 0;
        for (File inside : file.listFiles())
            size += size(inside);
        return size;
    }

    private void check() {
        if (_failure != null)
            throw new AssertionError("a script failed", _failure);
    }

    /** The classes that take most of the heap. */
    private static void histogram() throws Exception {
        String all = (String) ManagementFactory.getPlatformMBeanServer().invoke(new javax.management.ObjectName("com.sun.management:type=DiagnosticCommand"),
                "gcClassHistogram", new Object[]{null}, new String[]{String[].class.getName()});
        all.lines().limit(45).forEach(line -> say("    " + line));
    }
}
