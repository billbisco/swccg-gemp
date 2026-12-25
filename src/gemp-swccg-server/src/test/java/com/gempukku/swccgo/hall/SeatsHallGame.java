package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.ai.HeadlessBotVsBotRunner;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.ai.seats.MultiSeatAi;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.game.seats.Multiplayer;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.google.gson.JsonParser;
import org.junit.After;
import org.junit.Before;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Plays games for more than two players through the real hall, server, engine and bots. The people are scripts that
 * answer as a page does, with the beginner bot's choices.
 */
abstract class SeatsHallGame {
    protected static long _seed = Long.getLong("seats.hallSeed", 7);
    /** A game that is still going after this is ended by its people conceding. */
    static final long MOST_MILLIS = Long.getLong("seats.hallMillis", 90_000);
    static final int MOST_TURNS = Integer.getInteger("seats.hallTurns", 60);

    protected PlayNowTestServer _server;
    protected SwccgGameMediator _game;
    protected String _gameId;
    protected final Map<String, Person> _people = new LinkedHashMap<>();
    /** Game options besides the number of players. */
    protected Map<String, String> _options = Map.of();
    /** Who may join and watch. */
    protected TableAccess _access = TableAccess.OPEN;

    /** A person at a page: signed up for the game, answering on their channel. */
    protected class Person {
        final Player player;
        final SwccgAiController mind = new MultiSeatAi(new BeginnerAi());
        int channel = -1;
        int events;
        int answers;

        Person(Player player) {
            this.player = player;
        }

        void openThePage() throws Exception {
            _game.signupUserForGame(player, visitor());
        }

        ParticipantCommunicationVisitor visitor() {
            ParticipantCommunicationVisitor visitor = mock(ParticipantCommunicationVisitor.class);
            doAnswer(i -> channel = i.getArgument(0)).when(visitor).visitChannelNumber(anyInt());
            doAnswer(i -> ++events).when(visitor).visitGameEvent(any());
            return visitor;
        }

        void lookAtThePage() throws Exception {
            _game.processVisitor(_game.getCommunicationChannel(player, channel), channel, player.getName(), visitor());
        }

        /** Answers what this person is asked, if anything. */
        boolean answer() throws Exception {
            List<String> tries = new ArrayList<>();
            AwaitingDecision asked = _game.readSabaccTable(() -> {
                AwaitingDecision decision = _game.isFinished() ? null : _game.getAwaitingDecision(player.getName());
                if (decision != null) {
                    mind.setGame(_game.getSwccgGame());
                    tries.add(mind.decide(player.getName(), decision, _game.getGameState()));
                    tries.addAll(ForcedAnswers.answers(decision));
                }
                return decision;
            });
            for (String answer : tries) {
                if (_game.isFinished() || _game.getAwaitingDecision(player.getName()) != asked)
                    break;
                _game.playerAnswered(player, channel, asked.getAwaitingDecisionId(), answer);
                answers++;
            }
            if (asked != null && answers % 25 == 0)
                lookAtThePage();
            return asked != null;
        }
    }

    @Before
    public void openTheHall() throws Exception {
        Multiplayer.setForTests(true);
        openServer();
    }

    /** A new server with nothing in memory. */
    protected void openServer() throws Exception {
        _server = new PlayNowTestServer(null, mediator -> mediator.setRandomSeed(_seed));
        _server.hallServer.setOperational();
        var field = SwccgoServer.class.getDeclaredField("_deckDao");
        field.setAccessible(true);
        DeckDAO decks = (DeckDAO) field.get(_server.swccgoServer);
        when(decks.getDeckForPlayer(any(Player.class), eq("dark"))).thenAnswer(i -> deck("dark", HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK));
        when(decks.getDeckForPlayer(any(Player.class), eq("light"))).thenAnswer(i -> deck("light", HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT));
    }

    protected static SwccgDeck deck(String name, String contents) {
        return DeckSerialization.buildDeckFromContents(name, contents, VirtualTableScenario._cardLibrary);
    }

    @After
    public void readTheConfigurationAgain() {
        Multiplayer.setForTests(null);
    }

    protected Player person(String name) {
        Player player = _server.member(_people.size() + 1, name);
        _people.put(name, new Person(player));
        return player;
    }

    /** Opens a table, seats the people and bots given as "name:deck" (a bot's name is its skill) and starts it. */
    protected void start(String players, String... seats) throws Exception {
        Map<String, String> options = new HashMap<>(_options);
        options.put("players", players);
        options.put("deckSize", "40");
        AwaitingTable table = null;
        Player host = null;
        boolean bots = false;
        for (String seat : seats) {
            String name = seat.split(":")[0], deck = seat.split(":")[1];
            boolean bot = List.of("BEGINNER", "ADVANCED", "RANDO").contains(name);
            bots |= bot;
            if (table == null) {
                host = person(name);
                table = _server.hallServer.createNewTable("open", host, deck, false, "", _access, null, false, null, null, false, options);
            } else if (bot) {
                _server.hallServer.addBotToSeat(table.getTableId(), host, openSeat(table, deck), name, deck, false, null);
            } else {
                _server.hallServer.joinTableAsPlayer(table.getTableId(), person(name), deck, false, null, null);
            }
        }
        if (bots)
            _server.hallServer.startTable(table.getTableId(), host);
        _gameId = table.getStartedGameId();
        assertNotNull(_gameId);
        _game = _server.swccgoServer.getGameById(_gameId);
        for (Person person : _people.values())
            person.openThePage();
        assertEquals("PLAYING", row().get("status"));
    }

    protected static int openSeat(AwaitingTable table, String deck) {
        return table.getSeats().firstOpenFor("dark".equals(deck) ? com.gempukku.swccgo.common.Side.DARK : com.gempukku.swccgo.common.Side.LIGHT) + 1;
    }

    /** The people answer (bots do on their threads) until the condition holds. */
    protected boolean playUntil(BooleanSupplier condition) throws Exception {
        long end = System.currentTimeMillis() + MOST_MILLIS;
        while (!condition.getAsBoolean() && !_game.isFinished() && System.currentTimeMillis() < end) {
            boolean answered = false;
            for (Person person : _people.values())
                answered |= person.answer();
            if (!answered)
                Thread.sleep(1);
        }
        return condition.getAsBoolean();
    }

    protected int turns() {
        return _game.readSabaccTable(() -> {
            int turns = 0;
            for (var participant : _game.getPlayersPlaying())
                turns += _game.getGameState().getPlayersLatestTurnNumber(participant.getPlayerId());
            return turns;
        });
    }

    protected Map<String, String> row() {
        return row(_server.member(99, "Onlooker"), new ArrayList<>());
    }

    /** The table as this player's hall page lists it, and the games the page is told to open. */
    protected Map<String, String> row(Player player, List<String> gamesToOpen) {
        Map<String, Map<String, String>> rows = new HashMap<>();
        HallChannelVisitor visitor = mock(HallChannelVisitor.class);
        doAnswer(i -> rows.put(i.getArgument(0), i.getArgument(1))).when(visitor).addTable(any(), any());
        doAnswer(i -> gamesToOpen.add(i.getArgument(0))).when(visitor).newPlayerGame(any());
        _server.hallServer.signupUserForHall(player, visitor);
        assertTrue("one table at most: " + rows.keySet(), rows.size() <= 1);
        return rows.isEmpty() ? null : rows.values().iterator().next();
    }

    protected void concede(String name) {
        _game.concede(_people.get(name).player);
    }

    /** Plays to the end; at the turn cap the people concede one after the other. */
    protected void playToTheEnd(String label) throws Exception {
        long started = System.currentTimeMillis();
        boolean stopped = !playUntil(() -> turns() >= MOST_TURNS) && !_game.isFinished();
        int turns = turns();
        boolean byItself = _game.isFinished();
        if (!byItself)
            for (String name : _people.keySet())
                if (!_game.isFinished())
                    concede(name);
        playUntil(_game::isFinished);
        System.out.println("[hall seats] " + label + " seed " + _seed + ": " + (byItself ? "played to the end" : stopped ? "stopped at the time limit" : "stopped at the turn cap")
                + " after " + turns + " turns, " + (System.currentTimeMillis() - started) + " ms, status " + _game.getGameStatus() + ", won by "
                + _game.getWinnerNames() + ", people answered " + _people.values().stream().mapToInt(p -> p.answers).sum());
        everythingIsPutAway();
    }

    protected void everythingIsPutAway() throws Exception {
        //the game ended with a winner, not with an error, and the hall lists it with everyone and who won
        assertEquals("Finished", _game.getGameStatus());
        Map<String, String> row = row();
        assertEquals("FINISHED", row.get("status"));
        assertEquals(_game.getWinnerNames(), row.get("winner"));
        var seats = JsonParser.parseString(row.get("seats")).getAsJsonObject().getAsJsonArray("seats");
        assertEquals(_game.getPlayersPlaying().size(), seats.size());
        assertTrue(_game.getGameState().getLastMessages().stream().anyMatch(m -> m.contains(" the winner")));
        for (Person person : _people.values()) {
            person.lookAtThePage();
            assertTrue(person.player.getName() + " saw the game", person.events > 50);
            assertFalse(_server.hallServer.isAtTable(person.player.getName()));
        }
        //it counts for nothing: not recorded as a game for two, no statistics of bots or of cards, no league result
        verify(_server.gameRecorder, never()).recordGame(any(), any(), any(), any());
        verify(_server.gameRecorder, never()).recordGame(any(), any(), any(), any(), any());
        verifyNoInteractions(_server.botStatsDAO, _server.inGameStatisticsDAO);
        verify(_server.leagueService, never()).reportLeagueGameResult(any(), any(), any(), any(), any(), any());
        //when its time is up, the game, its bots, its chat room and its table in the hall are gone
        var field = SwccgoServer.class.getDeclaredField("_finishedGamesTime");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Date> finished = (Map<String, Date>) field.get(_server.swccgoServer);
        assertTrue(finished.containsKey(_gameId));
        finished.put(_gameId, new Date(0));
        var cleaner = SwccgoServer.class.getDeclaredMethod("cleanup");
        cleaner.setAccessible(true);
        cleaner.invoke(_server.swccgoServer);
        assertNull(_server.swccgoServer.getGameById(_gameId));
        assertNull(_server.swccgoServer.getGameChatRoom(_gameId));
        for (var participant : _game.getPlayersPlaying())
            assertFalse(AiRegistry.isAi(_gameId, participant.getPlayerId()));
        _server.hallServer.cleanup();
        assertNull(row());
        assertEquals(0, _server.hallServer.getTablesCount());
    }

    protected boolean waitsFor(String name) throws Exception {
        long end = System.currentTimeMillis() + MOST_MILLIS;
        while (System.currentTimeMillis() < end) {
            boolean answered = false;
            for (Person person : _people.values())
                answered |= person.answer();
            if (!answered && _game.getAwaitingDecision(name) != null)
                return true;
        }
        return false;
    }
}
