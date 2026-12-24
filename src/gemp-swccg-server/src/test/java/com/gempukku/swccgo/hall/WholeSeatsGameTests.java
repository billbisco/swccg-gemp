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
public class WholeSeatsGameTests extends SeatsHallGame {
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
    public void ThreeAgainstThree() throws Exception {
        //test1: 3 against 3 with two people of different teams; the winners are a whole team
        start("3v3", "Bill:dark", "Leia:light", "BEGINNER:dark", "ADVANCED:light", "BEGINNER:dark", "BEGINNER:light");
        playToTheEnd("3v3, 2 people and 4 bots");
        assertEquals(3, _game.getWinnerNames().split(", ").length);
    }

    @Test
    public void ThreeTeams() throws Exception {
        //test1: three teams of two, any decks; the last team with a player left wins
        start("2v2v2", "Bill:dark", "BEGINNER:light", "BEGINNER:dark", "ADVANCED:dark", "BEGINNER:light", "RANDO:dark");
        playToTheEnd("2v2v2, 1 person and 5 bots");
        assertEquals(2, _game.getWinnerNames().split(", ").length);
    }

    @Test
    public void AfterTheGameEverybodyCanPlayAgain() throws Exception {
        //test1: the log ends with the order of finish; Leia, who was out early, may open another table while the game goes on
        _options = Map.of("trueOutOfPlay", "everyone");
        start("ffa4", "Bill:dark", "Leia:light", "Han:dark", "BEGINNER:light");
        assertTrue(playUntil(() -> turns() >= 4));
        Player leia = _people.get("Leia").player, bill = _people.get("Bill").player, han = _people.get("Han").player;
        assertRefused("still going on", () -> _server.hallServer.playAgain(_gameId, bill));
        concede("Leia");
        AwaitingTable other = _server.hallServer.createNewTable("open", leia, "light", false, "", false, null, false, null, null, false, false,
                Map.of("players", "ffa3", "deckSize", "40"));
        assertTrue(other.hasPlayer("Leia"));
        _server.hallServer.leaveAwaitingTable(leia, other.getTableId());
        concede("Han");
        concede("Bill");
        assertTrue(_game.isFinished());
        String order = _game.getGameState().getLastMessages().get(_game.getGameState().getLastMessages().size() - 1);
        assertTrue(order, order.matches("Order of finish: 1\\. ~OzzelBot; 2\\. Bill \\(out in round \\d+: Conceded\\); 3\\. Han \\(.*\\); 4\\. Leia \\(.*\\)"));
        //test2: Bill asks first: the same rules, the bot in its seat, open for those who played, each in their old seat
        String tableId = _server.hallServer.playAgain(_gameId, bill);
        AwaitingTable table = waiting(tableId);
        assertTrue(table.isInviteOnly() && table.isInvitee("Leia") && table.isInvitee("han") && !table.isInvitee("Onlooker"));
        assertTrue(table.getSeats().isHost("Bill"));
        assertEquals("everyone", table.getGameSetup().getChosen("trueOutOfPlay"));
        assertEquals(tableId, _server.hallServer.playAgain(_gameId, han));
        assertEquals(tableId, _server.hallServer.playAgain(_gameId, han));
        assertEquals("Bill,-,Han,~OzzelBot", seated(table));
        assertRefused("Only those who played", () -> _server.hallServer.playAgain(_gameId, _server.member(50, "Onlooker")));
        //test3: with everybody back the host starts, and it is a new game with the same options
        _server.hallServer.playAgain(_gameId, leia);
        String next = _server.hallServer.startTable(tableId, bill);
        assertNotEquals(_gameId, next);
        assertTrue(_server.swccgoServer.getGameById(next).getGameState().getSeatsInPlay().isTrueOutOfPlay());
        //test4: once that game began, asking again opens another table
        assertNotEquals(tableId, _server.hallServer.playAgain(_gameId, han));
    }

    private AwaitingTable waiting(String tableId) throws Exception {
        var field = HallServer.class.getDeclaredField("_awaitingTables");
        field.setAccessible(true);
        return (AwaitingTable) ((Map<?, ?>) field.get(_server.hallServer)).get(tableId);
    }

    private static String seated(AwaitingTable table) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < table.getSeats().size(); i++)
            names.add(table.getSeats().get(i).isOpen() ? "-" : table.getSeats().get(i).getPlayerId());
        return String.join(",", names);
    }

    private interface Refused {
        void run() throws Exception;
    }

    private static void assertRefused(String why, Refused what) throws Exception {
        try {
            what.run();
        } catch (HallException refusal) {
            assertTrue(refusal.getMessage(), refusal.getMessage().contains(why));
            return;
        }
        throw new AssertionError("not refused: " + why);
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
        //test2: back in the hall, Bill is offered to watch and the page does not open the game again; Leia's page does
        List<String> toOpen = new ArrayList<>();
        Map<String, String> row = row(_people.get("Bill").player, toOpen);
        if (!_game.isFinished()) {
            assertEquals("[]", toOpen.toString());
            assertEquals("false", row.get("playing"));
            assertEquals("true", row.get("watchable"));
            assertEquals("true", row(_people.get("Leia").player, toOpen).get("playing"));
            assertEquals(List.of(_gameId), toOpen);
        }
        //test3: conceding twice changes nothing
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
