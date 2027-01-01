package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.SubscriptionExpiredException;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Several pages of the Game Hall, leaving a game from it, and how many games one player may be in. */
public class LeaveGamesFromTheHallTests extends SeatsHallGame {
    /** What one page of the hall shows: its tables by id. */
    private final class Page {
        final Map<String, Map<String, String>> tables = new HashMap<>();
        final List<String> newGames = new ArrayList<>();
        final HallChannelVisitor visitor = mock(HallChannelVisitor.class);
        final Player player;
        int channel;

        Page(Player player) {
            this.player = player;
            doAnswer(i -> channel = i.getArgument(0)).when(visitor).channelNumber(anyInt());
            doAnswer(i -> tables.put(i.getArgument(0), i.getArgument(1))).when(visitor).addTable(any(), any());
            doAnswer(i -> tables.put(i.getArgument(0), i.getArgument(1))).when(visitor).updateTable(any(), any());
            doAnswer(i -> tables.remove(i.<String>getArgument(0))).when(visitor).removeTable(any());
            doAnswer(i -> newGames.add(i.getArgument(0))).when(visitor).newPlayerGame(any());
            _server.hallServer.signupUserForHall(player, visitor);
        }

        void update() throws Exception {
            _server.hallServer.getCommunicationChannel(player, channel).processCommunicationChannel(_server.hallServer, player, visitor);
        }

        String tableOf(String gameId) {
            return tables.entrySet().stream().filter(t -> gameId.equals(t.getValue().get("gameId"))).findFirst().orElseThrow().getKey();
        }
    }

    private void recorder() {
        when(_server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
    }

    private AwaitingTable open(Player host) throws HallException {
        return _server.hallServer.createNewTable("open", host, "dark", false, "", false, null, false, null, null, false, false, Map.of("deckSize", "40"));
    }

    /** The game that is new on the player's page after this. */
    private SwccgGameMediator started(Player player, Page before) throws Exception {
        int known = before.newGames.size();
        before.update();
        assertEquals(known + 1, before.newGames.size());
        return _server.swccgoServer.getGameById(before.newGames.get(known));
    }

    private SwccgGameMediator againstABot(Player player, Page page) throws Exception {
        _server.hallServer.createNewTable("open", player, "dark", false, "", false, null, true, "BEGINNER", "light", false, false, Map.of("deckSize", "40"));
        return started(player, page);
    }

    private SwccgGameMediator againstAPerson(Player host, Player guest, Page page) throws Exception {
        AwaitingTable table = open(host);
        page.update();
        String tableId = page.tables.entrySet().stream().filter(t -> "WAITING".equals(t.getValue().get("status"))).findFirst().orElseThrow().getKey();
        assertTrue(table.hasPlayer(host.getName()));
        _server.hallServer.joinTableAsPlayer(tableId, guest, "light", false, null, null);
        return started(host, page);
    }

    @Test
    public void ASecondPageTakesNothingFromTheFirst() throws Exception {
        Player bill = person("Bill");
        Page first = new Page(bill), second = new Page(bill);
        open(person("Leia"));
        first.update();
        second.update();
        first.update();
        assertEquals(1, first.tables.size());
        assertEquals(first.tables, second.tables);
    }

    @Test
    public void TheWaitingTableStaysUntilTheLastPageIsGone() throws Exception {
        Player bill = person("Bill");
        Page first = new Page(bill), second = new Page(bill);
        open(bill);
        long minute = 61_000;
        quiet(first, minute);
        _server.hallServer.cleanup();
        assertThrows(SubscriptionExpiredException.class, first::update);
        second.update();
        assertEquals("one page is left", 1, second.tables.size());
        quiet(second, minute);
        _server.hallServer.cleanup();
        assertEquals(0, _server.hallServer.getTablesCount());
    }

    private void quiet(Page page, long millis) throws Exception {
        HallCommunicationChannel channel = _server.hallServer.getCommunicationChannel(page.player, page.channel);
        var field = HallCommunicationChannel.class.getDeclaredField("_lastConsumed");
        field.setAccessible(true);
        field.setLong(channel, System.currentTimeMillis() - millis);
    }

    @Test
    public void ThePageThatAskedLongestAgoMakesRoom() throws Exception {
        Player bill = person("Bill");
        List<Page> pages = new ArrayList<>();
        for (int i = 0; i < HallChannels.MAX_PAGES_PER_PLAYER; i++)
            pages.add(new Page(bill));
        quiet(pages.get(3), 5_000);
        pages.add(new Page(bill));
        assertThrows(SubscriptionExpiredException.class, pages.get(3)::update);
        pages.remove(3);
        for (Page page : pages)
            page.update();
    }

    @Test
    public void ABotGameIsCalledOffWithoutAResult() throws Exception {
        recorder();
        Player bill = person("Bill");
        Page page = new Page(bill);
        SwccgGameMediator game = againstABot(bill, page);
        String table = page.tableOf(game.getGameId());
        assertEquals("nothing", page.tables.get(table).get("leavingCosts"));
        assertNull("only for who plays", new Page(person("Leia")).tables.get(table).get("leavingCosts"));
        HallException notYours = assertThrows(HallException.class, () -> _server.hallServer.leaveRunningGame(_people.get("Leia").player, table));
        assertTrue(notYours.getMessage(), notYours.getMessage().contains("not in this game"));
        assertFalse(game.isFinished());

        _server.hallServer.leaveRunningGame(bill, table);
        assertTrue(game.isFinished());
        assertNull("nobody won", game.getWinner());
        assertFalse(_server.hallServer.isAtTable("Bill"));
        assertThrows("once is enough", HallException.class, () -> _server.hallServer.leaveRunningGame(bill, table));
    }

    @Test
    public void AGameAgainstAPersonIsLost() throws Exception {
        recorder();
        Player bill = person("Bill"), leia = person("Leia");
        Page page = new Page(bill);
        SwccgGameMediator game = againstAPerson(bill, leia, page);
        String table = page.tableOf(game.getGameId());
        assertEquals("game", page.tables.get(table).get("leavingCosts"));
        _server.hallServer.leaveRunningGame(bill, table);
        assertTrue(game.isFinished());
        assertEquals("Leia", game.getWinner());
    }

    @Test
    public void GamesAgainstBotsDoNotKeepAPlayerFromPeople() throws Exception {
        recorder();
        Player bill = person("Bill");
        Page page = new Page(bill);
        for (int i = 0; i < 3; i++)
            againstABot(bill, page);
        HallException bots = assertThrows(HallException.class, () -> _server.hallServer.refuseIfAtBotCap(bill));
        assertTrue(bots.getMessage(), bots.getMessage().startsWith("You have 3 games against bots open"));
        _server.hallServer.refuseIfAtCap(bill);
        for (String host : List.of("Leia", "Han")) {
            Page hosts = new Page(person(host));
            againstAPerson(_people.get(host).player, bill, hosts);
        }
        Player chewie = person("Chewie");
        HallException full = assertThrows(HallException.class, () -> againstAPerson(chewie, bill, new Page(chewie)));
        assertTrue(full.getMessage(), full.getMessage().startsWith("You are in 2 games against other players"));
        assertThrows("nor may a new table be opened", HallException.class, () -> _server.hallServer.refuseIfAtCap(bill));

        page.update();
        String leias = page.tables.entrySet().stream().filter(t -> t.getValue().get("players").contains("Leia")).findFirst().orElseThrow().getKey();
        _server.hallServer.leaveRunningGame(bill, leias);
        Page chewies = new Page(chewie);
        String waiting = chewies.tables.entrySet().stream().filter(t -> "WAITING".equals(t.getValue().get("status"))).findFirst().orElseThrow().getKey();
        _server.hallServer.joinTableAsPlayer(waiting, bill, "light", false, null, null);
        assertNotNull(started(chewie, chewies));
    }
}
