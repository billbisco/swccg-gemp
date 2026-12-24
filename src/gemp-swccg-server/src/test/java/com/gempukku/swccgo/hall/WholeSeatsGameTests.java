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
import org.junit.Test;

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
 * Whole games for more than two players, from the table in the hall to the empty server afterwards
 * (swccg-guild/work#18, #25; docs/multiplayer.md): the real hall, server, engine and bots. The people are scripts that
 * answer as a page does, with the beginner bot's choices. {@code -Dseats.hallSeed=N} plays other games.
 */
public class WholeSeatsGameTests {
    private static long _seed = Long.getLong("seats.hallSeed", 7);
    /** A game that is still going after this is ended by its people conceding. */
    private static final long MOST_MILLIS = Long.getLong("seats.hallMillis", 90_000);
    private static final int MOST_TURNS = Integer.getInteger("seats.hallTurns", 60);

    private PlayNowTestServer _server;
    private SwccgGameMediator _game;
    private String _gameId;
    private final Map<String, Person> _people = new LinkedHashMap<>();

    /** A person at a page: signed up for the game, answering on their channel. */
    private class Person {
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
        _server = new PlayNowTestServer(null, mediator -> mediator.setRandomSeed(_seed));
        _server.hallServer.setOperational();
        var field = SwccgoServer.class.getDeclaredField("_deckDao");
        field.setAccessible(true);
        DeckDAO decks = (DeckDAO) field.get(_server.swccgoServer);
        when(decks.getDeckForPlayer(any(Player.class), eq("dark"))).thenAnswer(i -> deck("dark", HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK));
        when(decks.getDeckForPlayer(any(Player.class), eq("light"))).thenAnswer(i -> deck("light", HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT));
    }

    private static SwccgDeck deck(String name, String contents) {
        return DeckSerialization.buildDeckFromContents(name, contents, VirtualTableScenario._cardLibrary);
    }

    @After
    public void readTheConfigurationAgain() {
        Multiplayer.setForTests(null);
    }

    private Player person(String name) {
        Player player = _server.member(_people.size() + 1, name);
        _people.put(name, new Person(player));
        return player;
    }

    /** Opens a table, seats the people and bots given as "name:deck" (a bot's name is its skill) and starts it. */
    private void start(String players, String... seats) throws Exception {
        AwaitingTable table = null;
        Player host = null;
        boolean bots = false;
        for (String seat : seats) {
            String name = seat.split(":")[0], deck = seat.split(":")[1];
            boolean bot = List.of("BEGINNER", "ADVANCED", "RANDO").contains(name);
            bots |= bot;
            if (table == null) {
                host = person(name);
                table = _server.hallServer.createNewTable("open", host, deck, false, "", false, null, false, null, null, false, false,
                        Map.of("players", players, "deckSize", "40"));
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

    private static int openSeat(AwaitingTable table, String deck) {
        return table.getSeats().firstOpenFor("dark".equals(deck) ? com.gempukku.swccgo.common.Side.DARK : com.gempukku.swccgo.common.Side.LIGHT) + 1;
    }

    /** The people answer (bots do on their threads) until the condition holds. */
    private boolean playUntil(BooleanSupplier condition) throws Exception {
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

    private int turns() {
        return _game.readSabaccTable(() -> {
            int turns = 0;
            for (var participant : _game.getPlayersPlaying())
                turns += _game.getGameState().getPlayersLatestTurnNumber(participant.getPlayerId());
            return turns;
        });
    }

    private Map<String, String> row() {
        Map<String, Map<String, String>> rows = new HashMap<>();
        HallChannelVisitor visitor = mock(HallChannelVisitor.class);
        doAnswer(i -> rows.put(i.getArgument(0), i.getArgument(1))).when(visitor).addTable(any(), any());
        _server.hallServer.signupUserForHall(_server.member(99, "Onlooker"), visitor);
        assertTrue("one table at most: " + rows.keySet(), rows.size() <= 1);
        return rows.isEmpty() ? null : rows.values().iterator().next();
    }

    private void concede(String name) {
        _game.concede(_people.get(name).player);
    }

    /** Plays to the end; at the turn cap the people concede one after the other. */
    private void playToTheEnd(String label) throws Exception {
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

    private void everythingIsPutAway() throws Exception {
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
        //nothing was recorded
        verify(_server.gameRecorder, never()).recordGame(any(), any(), any(), any());
        verifyNoInteractions(_server.botStatsDAO);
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

    @Test
    public void OnePersonAndTwoBotsEveryoneAlone() throws Exception {
        //test1: a free-for-all of 3 from the hall to the end
        start("ffa3", "Bill:dark", "BEGINNER:light", "BEGINNER:dark");
        playToTheEnd("ffa3, 1 person and 2 bots");
    }

    @Test
    public void OnePersonAndThreeBotsTwoAgainstTwo() throws Exception {
        //test1: 2 against 2 with bots of three skills; the winners are a whole team
        start("2v2", "Bill:dark", "ADVANCED:light", "BEGINNER:dark", "RANDO:light");
        playToTheEnd("2v2, 1 person and 3 bots");
        assertEquals(2, _game.getWinnerNames().split(", ").length);
    }

    @Test
    public void TwoPeopleAndTwoBots() throws Exception {
        //test1: two people and two bots; both people have pages, and nobody waits for a person who is not asked
        start("2v2", "Bill:dark", "Leia:light", "BEGINNER:dark", "BEGINNER:light");
        playToTheEnd("2v2, 2 people and 2 bots");
    }

    @Test
    public void OneConcedesAndTheOthersPlayOn() throws Exception {
        //test1: a person concedes on their own turn or not; the game goes on without them and they may keep watching
        start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
        assertTrue(playUntil(() -> turns() >= 4));
        assertTrue(_server.hallServer.isAtTable("Leia"));
        concede("Bill");
        assertEquals(_game.getGameStatus(), "PLAYING", row().get("status"));
        assertFalse(_game.isPlayerStillIn("Bill"));
        assertTrue(_game.getGameStatus(), _game.getGameStatus().contains("out"));
        _people.get("Bill").lookAtThePage();
        int before = turns(), seen = _people.get("Bill").events, answered = _people.get("Bill").answers;
        assertTrue("the others play on", playUntil(() -> turns() >= before + 4) || _game.isFinished());
        _people.get("Bill").lookAtThePage();
        assertTrue("Bill still sees the game", _people.get("Bill").events > seen);
        assertEquals("Bill is asked nothing", answered, _people.get("Bill").answers);
        //test2: conceding twice changes nothing
        concede("Bill");
        playToTheEnd("ffa3, one person conceded");
        assertNotEquals("Bill", _game.getWinnerNames());
    }

    @Test
    public void EverybodyConcedes() throws Exception {
        //test1: of four people, the last one left wins
        start("ffa4", "Bill:dark", "Leia:light", "Han:dark", "Luke:light");
        assertTrue(playUntil(() -> turns() >= 3));
        concede("Leia");
        assertNull("Leia's page need not wait", _game.getQuestionStatus("Leia").question());
        concede("Bill");
        assertFalse(_game.isFinished());
        Person han = _people.remove("Han"); // does not answer now
        assertTrue(waitsFor("Han"));
        assertNotNull(_game.getQuestionStatus("Han").question());
        concede("Luke");
        _people.put("Han", han);
        assertTrue(_game.isFinished());
        //test2: Han has a question on the page when the game ends; asking about it tells the page to look
        assertNull(_game.getQuestionStatus("Han").question());
        assertEquals("Han", _game.getWinnerNames());
        everythingIsPutAway();
    }

    @Test
    public void ConcedingBeforeAnythingIsPlayed() throws Exception {
        //test1: someone concedes at the first question; the rest set up and play
        start("ffa3", "Bill:dark", "Leia:light", "Han:dark");
        concede("Leia");
        assertTrue(playUntil(() -> turns() >= 3));
        concede("Bill");
        assertEquals("Han", _game.getWinnerNames());
        everythingIsPutAway();
    }

    @Test
    public void ASlowPersonRunsOutOfTimeAndTheOthersPlayOn() throws Exception {
        //test1: someone who stops answering is out after the decision time; the game does not stand still
        start("ffa3", "Bill:dark", "Leia:light", "Han:dark");
        assertTrue(playUntil(() -> turns() >= 3));
        Person leia = _people.remove("Leia");
        assertTrue("the game waits for Leia", waitsFor("Leia"));
        //test2: a page that shows the question can ask whether it is still open: yes before, no after
        assertEquals(Integer.valueOf(_game.getAwaitingDecision("Leia").getAwaitingDecisionId()), _game.getQuestionStatus("Leia").question());
        var field = SwccgGameMediator.class.getDeclaredField("_decisionQuerySentTimes");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Long> asked = (Map<String, Long>) field.get(_game);
        asked.put("Leia", System.currentTimeMillis() - 1000L * (HallGameTimer.DEFAULT.getDecisionTimeoutSeconds() + 1));
        _game.cleanup();
        assertFalse(_game.isPlayerStillIn("Leia"));
        assertFalse(_game.isFinished());
        int before = turns();
        assertTrue("the others play on", playUntil(() -> turns() >= before + 2));
        assertNull(_game.getAwaitingDecision("Leia"));
        assertNull(_game.getQuestionStatus("Leia").question());
        assertNotNull(leia);
        concede("Bill");
        assertEquals("Han", _game.getWinnerNames());
    }

    private boolean waitsFor(String name) throws Exception {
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

    @Test
    public void BotsDoNotPlayOnForNobody() throws Exception {
        //test1: the only person concedes and closes the page: the bots' game is called off at the next cleaning
        start("ffa3", "Bill:dark", "BEGINNER:light", "BEGINNER:dark");
        assertTrue(playUntil(() -> turns() >= 2));
        concede("Bill");
        _game.cleanup();
        assertFalse("Bill may keep watching", "Cancelled".equals(_game.getGameStatus()));
        var field = SwccgGameMediator.class.getDeclaredField("_communicationChannels");
        field.setAccessible(true);
        ((Map<?, ?>) field.get(_game)).clear();
        for (int i = 0; i < 5000 && !_game.isFinished(); i++) {
            _game.cleanup();
            Thread.sleep(1);
        }
        assertTrue(_game.isFinished());
    }

    /** For a long run: {@code -Dseats.hallGames=N} plays N seeds of each kind of table and lists every one that broke. */
    @Test
    public void ManyGames() throws Exception {
        int games = Integer.getInteger("seats.hallGames", 0);
        org.junit.Assume.assumeTrue("not asked for", games > 0);
        String[][] tables = {
                {"ffa3", "Bill:dark", "BEGINNER:light", "ADVANCED:dark"},
                {"ffa3", "Bill:light", "Leia:light", "RANDO:dark"},
                {"2v2", "Bill:dark", "Leia:light", "BEGINNER:dark", "ADVANCED:light"},
                {"2v2", "Bill:light", "RANDO:dark", "RANDO:light", "BEGINNER:dark"},
                {"ffa5", "Bill:dark", "Leia:light", "BEGINNER:dark", "ADVANCED:light", "RANDO:dark"},
                {"ffa8", "Bill:dark", "BEGINNER:light", "BEGINNER:dark", "BEGINNER:light", "BEGINNER:dark", "ADVANCED:light", "ADVANCED:dark", "BEGINNER:light"}};
        List<String> broken = new ArrayList<>();
        long first = _seed;
        for (String[] table : tables)
            for (_seed = first; _seed < first + games; _seed++) {
                String label = String.join(" ", table);
                _people.clear();
                openTheHall();
                try {
                    start(table[0], Arrays.copyOfRange(table, 1, table.length));
                    System.out.println("[hall seats] starts " + label + " seed " + _seed + " game " + _gameId);
                    playToTheEnd(label);
                } catch (Exception | AssertionError | OutOfMemoryError e) {
                    broken.add(label + " seed " + _seed + " game " + _gameId + ": " + e);
                    System.out.println("[hall seats] BROKEN " + broken.get(broken.size() - 1).replaceAll("\\s+", " "));
                    if (_gameId != null)
                        AiRegistry.unregisterGame(_gameId);
                }
            }
        _seed = first;
        assertTrue(String.join("\n", broken), broken.isEmpty());
    }

    @Test
    public void OffRefusesTheStart() throws Exception {
        //test1: a table made before multiplayer was switched off does not start
        Player bill = person("Bill");
        AwaitingTable table = _server.hallServer.createNewTable("open", bill, "dark", false, "", false, null, false, null, null, false, false,
                Map.of("players", "ffa3", "deckSize", "40"));
        _server.hallServer.addBotToSeat(table.getTableId(), bill, 2, "BEGINNER", "dark", false, null);
        _server.hallServer.addBotToSeat(table.getTableId(), bill, 3, "BEGINNER", "dark", false, null);
        Multiplayer.setForTests(false);
        assertEquals(Multiplayer.OFF_MESSAGE, assertThrows(HallException.class,
                () -> _server.hallServer.startTable(table.getTableId(), bill)).getMessage());
        assertNull(table.getStartedGameId());
    }
}
