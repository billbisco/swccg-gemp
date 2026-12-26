package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Tables with bots that their people have left (swccg-guild/work#1844, docs/idle-tables.md). */
public class IdleBotGamesTests extends SeatsHallGame {
    private static final int TEST_SERVER = 10, PLAY = 0;

    private void cleanUp() throws Exception {
        var cleaner = SwccgoServer.class.getDeclaredMethod("cleanup");
        cleaner.setAccessible(true);
        cleaner.invoke(_server.swccgoServer);
        _server.hallServer.cleanup();
    }

    private static Object get(Object of, String name) throws Exception {
        Field field = of.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(of);
    }

    private static void minus(Object of, String name, long millis) throws Exception {
        Field field = of.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.setLong(of, field.getLong(of) - millis);
    }

    /** So many minutes pass without a request from anybody's page. */
    @SuppressWarnings("unchecked")
    private void nobodyThereFor(int minutes) throws Exception {
        minus(_game, "_onServerSince", minutes * 60_000L);
        for (GameCommunicationChannel channel : ((Map<String, GameCommunicationChannel>) get(_game, "_communicationChannels")).values())
            minus(channel, "_lastConsumed", minutes * 60_000L);
        ((Map<String, Long>) get(_game, "_lastSeen")).replaceAll((player, seen) -> seen - minutes * 60_000L);
    }

    /** Bill plays a while; then he stops, and the game goes on until it waits for him. */
    private void waitsForBill() throws Exception {
        long end = System.currentTimeMillis() + MOST_MILLIS;
        for (int answers = 0; answers < 30 && System.currentTimeMillis() < end; )
            if (_people.get("Bill").answer())
                answers++;
            else
                Thread.sleep(1);
        while (asked() == null && System.currentTimeMillis() < end)
            Thread.sleep(1);
        assertNotNull("the table waits for Bill", asked());
    }

    /** What Bill is asked when it is his turn to speak; null while the game goes on by itself: a bot answers, or the server passes for him. */
    private AwaitingDecision asked() {
        return _game.readSabaccTable(() -> {
            try {
                return (boolean) get(_game, "_botsScheduled") ? null : _game.getAwaitingDecision("Bill");
            } catch (Exception exp) {
                throw new AssertionError(exp);
            }
        });
    }

    private void againstOneBot() throws Exception {
        when(_server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        var bill = person("Bill");
        _server.hallServer.createNewTable("open", bill, "dark", false, "", false, null, true, "BEGINNER", "light", false, false, Map.of("deckSize", "40"));
        List<String> games = new java.util.ArrayList<>();
        row(bill, games);
        _gameId = games.get(0);
        _game = _server.swccgoServer.getGameById(_gameId);
        _people.get("Bill").mind = new BeginnerAi();
        _people.get("Bill").openThePage();
    }

    private void isGone() throws Exception {
        assertTrue(_game.isDestroyed());
        assertNull(_server.swccgoServer.getGameById(_gameId));
        assertNull(_server.swccgoServer.getGameChatRoom(_gameId));
        for (var participant : _game.getPlayersPlaying())
            assertFalse(AiRegistry.isAi(_gameId, participant.getPlayerId()));
        assertNull("gone from the hall", row());
        assertEquals(0, _server.hallServer.getTablesCount());
        assertFalse(_server.hallServer.isAtTable("Bill"));
    }

    private void closesOnTheTestServer() throws Exception {
        _server.swccgoServer.setCloseIdleBotGamesAfter(TEST_SERVER);
        //the bots play until the table waits for Bill; then he goes
        waitsForBill();
        nobodyThereFor(6);
        cleanUp();
        assertFalse("6 minutes are too few", _game.isFinished());
        nobodyThereFor(5);
        //the cleaner comes every second and passes over a game that is busy
        for (int i = 0; i < 100 && !_game.isDestroyed(); i++) {
            cleanUp();
            Thread.sleep(50);
        }
        isGone();
    }

    @Test
    public void ATableForTwoIsClosed() throws Exception {
        //test1
        againstOneBot();
        closesOnTheTestServer();
    }

    @Test
    public void ATableForTwoTeamsIsClosedAndItsSaveToo() throws Exception {
        //test1: also what is saved for a restart, or the next start of the server would bring the table back
        InMemoryGameSaveDAO saves = new InMemoryGameSaveDAO();
        _server.hallServer.enableSeatSaves(saves, new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, SaveBuild.current()),
                Clock.systemUTC(), Duration.ofDays(15));
        start("2v2", "Bill:dark", "BEGINNER:light", "BEGINNER:dark", "BEGINNER:light");
        assertEquals(List.of(_gameId), saves.getGameIds(SeatSaves.OWNER));
        closesOnTheTestServer();
        assertTrue(saves.getGameIds(SeatSaves.OWNER).isEmpty());
    }

    @Test
    public void ATableForFourIsClosed() throws Exception {
        //test1
        start("ffa4", "Bill:dark", "BEGINNER:light", "BEGINNER:dark", "BEGINNER:light");
        closesOnTheTestServer();
    }

    @Test
    public void SomebodyWhoIsThereKeepsTheTable() throws Exception {
        //test1: an open page asks for news, whether its player answers or not
        againstOneBot();
        _server.swccgoServer.setCloseIdleBotGamesAfter(TEST_SERVER);
        nobodyThereFor(9);
        _people.get("Bill").lookAtThePage();
        nobodyThereFor(9);
        cleanUp();
        assertFalse(_game.isFinished());
        //test2: whoever comes back with a new page has the whole time again
        _people.get("Bill").openThePage();
        nobodyThereFor(9);
        cleanUp();
        assertFalse(_game.isFinished());
    }

    @Test
    public void OnPlayTheTableWaitsUntilTheNextDay() throws Exception {
        for (boolean two : new boolean[]{true, false}) {
            //test1: a day later the game is there and goes on where it was, for two and for more
            _people.clear();
            openServer();
            _server.swccgoServer.setCloseIdleBotGamesAfter(PLAY);
            if (two)
                againstOneBot();
            else
                start("2v2", "Bill:dark", "BEGINNER:light", "BEGINNER:dark", "BEGINNER:light");
            waitsForBill();
            SwccgGameMediator before = _game;
            int asked = asked().getAwaitingDecisionId();
            nobodyThereFor(24 * 60);
            cleanUp();
            cleanUp();
            assertSame(before, _server.swccgoServer.getGameById(_gameId));
            assertFalse(_game.isFinished());
            assertEquals("PLAYING", row().get("status"));
            _people.get("Bill").openThePage();
            assertEquals(asked, asked().getAwaitingDecisionId());
            assertTrue(_people.get("Bill").answer());
            waitsForBill();
            concede("Bill");
        }
    }

    @Test
    public void AGameOfTwoPeopleIsLeftToItsClocks() throws Exception {
        //test1: with several people in it the clocks decide, as everywhere
        start("2v2", "Bill:dark", "Leia:light", "BEGINNER:dark", "BEGINNER:light");
        assertFalse(callOff(1));
        nobodyThereFor(60);
        assertFalse(callOff(10));
    }

    private boolean callOff(int minutes) throws Exception {
        var method = SwccgGameMediator.class.getDeclaredMethod("callOffIfLeft", long.class);
        method.setAccessible(true);
        return (boolean) method.invoke(_game, minutes * 60_000L);
    }

    @Test
    public void TheHallSaysWhoIsAway() throws Exception {
        //test1: nobody is away while the pages ask for news
        againstOneBot();
        assertFalse(row().containsKey("away"));
        //test2: after two minutes the hall names the person, never the bot, with the time of the last request
        nobodyThereFor(6);
        String away = row().get("away");
        assertTrue(away, away.matches("\\d+ Bill"));
        long since = Long.parseLong(away.split(" ")[0]);
        assertTrue(Math.abs(System.currentTimeMillis() - since - 6 * 60_000) < 30_000);
        //test3: the same after the server dropped the page's channel (5 minutes)
        cleanUp();
        assertEquals(away, row().get("away"));
        //test4: back again
        _people.get("Bill").openThePage();
        assertFalse(row().containsKey("away"));
    }
}
