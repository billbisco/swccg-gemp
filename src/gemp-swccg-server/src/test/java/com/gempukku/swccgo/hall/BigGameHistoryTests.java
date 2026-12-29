package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.db.BigGameDAO;
import com.gempukku.swccgo.db.GameHistoryDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameResumer;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.PrivateInformationException;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameEvent;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** What is left of a game for more than two players: the history of its players, and nothing that counts. Who may watch. */
public class BigGameHistoryTests extends SeatsHallGame {
    @Rule
    public TemporaryFolder _replays = new TemporaryFolder();

    private final GameHistoryDAO _twoPlayerHistory = mock(GameHistoryDAO.class);
    private final Shelf _shelf = new Shelf();
    private GameRecorder _recorder;

    /** The two tables, in memory. */
    private static class Shelf implements BigGameDAO {
        final List<Game> games = new ArrayList<>();
        boolean available = true;

        @Override
        public boolean isAvailable() {
            return available;
        }

        @Override
        public void add(Game game) {
            games.add(game);
        }

        @Override
        public List<Game> gamesOf(int playerId, int start, int count) {
            return games.stream().filter(game -> game.seats().stream().anyMatch(seat -> Integer.valueOf(playerId).equals(seat.playerId()))).toList();
        }

        @Override
        public int countOf(int playerId) {
            return gamesOf(playerId, 0, 100).size();
        }

        @Override
        public Integer getRecordingOwnerId(String player, String recordingId) {
            return null;
        }
    }

    /** The real recorder behind the test server's stand-in. */
    private void keepGames() {
        when(_twoPlayerHistory.getRecordingOwnerId(any(), any())).thenReturn(null);
        when(_server.playerDAO.getPlayer(anyString(), anyBoolean())).thenAnswer(i -> _server.playerDAO.getPlayer(i.<String>getArgument(0)));
        GameHistoryService history = new GameHistoryService(_twoPlayerHistory);
        history.setBigGameDAO(_shelf);
        _recorder = new GameRecorder(history, null, _server.playerDAO, _replays.getRoot());
        _server.swccgoServer.useDecisionRecords(_recorder);
        doAnswer(i -> {
            _recorder.recordSeats(i.getArgument(0), i.<SeatPlan>getArgument(1), i.getArgument(2), i.<Date>getArgument(3));
            return null;
        }).when(_server.gameRecorder).recordSeats(any(), any(), any(), any());
    }

    private void keepSaves(InMemoryGameSaveDAO saves) {
        _server.hallServer.enableSeatSaves(saves, new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary,
                SaveBuild.current()), Clock.systemUTC(), Duration.ofDays(15));
    }

    private Element replay(String player) throws Exception {
        BigGameDAO.Seat seat = _shelf.games.get(0).seats().stream().filter(s -> s.player().equals(player)).findFirst().orElseThrow();
        try (InputStream file = _recorder.getRecordedGame(player, seat.recordingId())) {
            assertNotNull("a replay for " + player, file);
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getDocumentElement();
        }
    }

    /** The kept log, played again from its header, matches every logged position hash. */
    private void replayAgrees(DecisionLog log) throws Exception {
        String json = java.nio.file.Files.readString(java.nio.file.Path.of(_replays.getRoot().getPath(), "records", _gameId + ".header.json"));
        GameSaveHeader header = GameSaveHeader.fromJson(json);
        SaveRoot root = GameFromHeader.start(header, VirtualTableScenario._formatLibrary, VirtualTableScenario._cardLibrary, null);
        GameResumer.replay(root, log.getEntries(), 0);
    }

    private static List<Element> events(Element replay) {
        List<Element> events = new ArrayList<>();
        for (int i = 0; i < replay.getChildNodes().getLength(); i++)
            events.add((Element) replay.getChildNodes().item(i));
        return events;
    }

    @Test
    public void AFinishedGameIsInTheHistoryOfEveryPersonAndNowhereElse() throws Exception {
        //test1: everybody's place, team, deck and why they went out are kept; every seat has a replay, including the bot
        keepGames();
        start("ffa4", "Bill:dark", "Leia:light", "Han:dark", "BEGINNER:light");
        playUntil(() -> turns() >= 4);
        concede("Leia");
        playUntil(() -> turns() >= 8);
        concede("Han");
        concede("Bill");
        playUntil(_game::isFinished);
        assertEquals(1, _shelf.games.size());
        BigGameDAO.Game game = _shelf.games.get(0);
        assertEquals("ffa4", game.mode());
        assertEquals(_gameId, game.gameId());
        assertTrue(!game.start().after(game.end()));
        List<String> kept = new ArrayList<>();
        for (BigGameDAO.Seat seat : game.seats()) {
            kept.add(seat.player() + " " + seat.place() + " " + seat.side() + " " + seat.deckName() + " " + seat.playerId());
            assertNotNull(seat.player(), seat.recordingId());
            assertEquals(seat.player(), seat.place() == 1, seat.outBecause() == null);
        }
        assertEquals(List.of("Bill 2 Dark dark 1", "Leia 4 Light light 2", "Han 3 Dark dark 3", "~OzzelBot 1 Light light null"), kept);
        for (int account = 1; account <= 3; account++)
            assertEquals(1, _shelf.countOf(account));
        //test2: each replay is that player's own view, from the seats to the order of finish, with nobody else's hidden cards
        for (String player : List.of("Bill", "Leia", "Han", "~OzzelBot")) {
            List<Element> events = events(replay(player));
            Element first = events.stream().filter(e -> "P".equals(e.getAttribute("type"))).findFirst().orElseThrow();
            assertEquals(player, first.getAttribute("participantId"));
            assertEquals("Bill,Leia,Han,~OzzelBot", first.getAttribute("allParticipantIds"));
            assertTrue(events.stream().anyMatch(e -> e.getAttribute("message").startsWith("Order of finish: 1. ~OzzelBot; 2. Bill")));
            assertTrue(player, events.stream().anyMatch(e -> "CI".equals(e.getAttribute("type"))));
            List<Element> hands = events.stream().filter(e -> "HAND".equals(e.getAttribute("zone")) && e.hasAttribute("blueprintId")).toList();
            assertFalse(hands.isEmpty());
            for (Element card : hands)
                assertEquals(player, card.getAttribute("participantId"));
        }
        List<Element> publicEvents;
        try (InputStream file = _recorder.getRecordedGame(GameRecorder.PUBLIC_VIEW, _gameId)) {
            assertNotNull(file);
            publicEvents = events(DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getDocumentElement());
        }
        assertEquals(GameRecorder.PUBLIC_VIEW, publicEvents.stream().filter(e -> "P".equals(e.getAttribute("type"))).findFirst().orElseThrow().getAttribute("participantId"));
        assertTrue(publicEvents.stream().noneMatch(e -> "HAND".equals(e.getAttribute("zone")) && e.hasAttribute("blueprintId")));
        // The all-hands view has every seat's hand face up, from the deal on
        List<Element> allHands;
        try (InputStream file = _recorder.getRecordedGame(GameRecorder.GAME_LINK, _gameId, GameRecorder.ALL_VIEW)) {
            assertNotNull("a casual game serves all hands", file);
            allHands = events(DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getDocumentElement());
        }
        Set<String> owners = new java.util.TreeSet<>();
        for (Element card : allHands)
            if ("HAND".equals(card.getAttribute("zone")) && card.hasAttribute("blueprintId")) {
                assertFalse(card.getAttribute("blueprintId"), com.gempukku.swccgo.logic.GameUtils.isGenericCardBack(card.getAttribute("blueprintId")));
                owners.add(card.getAttribute("participantId"));
            }
        assertEquals(Set.of("Bill", "Leia", "Han", "~OzzelBot"), owners);
        DecisionLog decisions = _recorder.read(_gameId);
        assertNotNull(decisions);
        assertTrue(decisions.size() > 10);
        assertTrue(decisions.getEntries().stream().anyMatch(e -> e.hash() != null));
        replayAgrees(decisions);
        assertEquals("nothing is left of the files that grew with the game", 0, new java.io.File(_replays.getRoot(), "~unfinished").list().length);
        //test3: nothing that counts heard of the game: not the games for two, the statistics or a league
        verify(_twoPlayerHistory, never()).addGameHistory(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any());
        everythingIsPutAway();
        assertTrue("kept after the game left the server", events(replay("Bill")).size() > 100);
    }

    @Test
    public void ATeamHasOnePlace() throws Exception {
        //test1: in 2 against 2 both winners are first and both losers second
        keepGames();
        start("2v2", "Bill:dark", "Leia:light", "BEGINNER:dark", "BEGINNER:light");
        playUntil(() -> turns() >= 4);
        concede("Bill");
        concede("Leia");
        playUntil(_game::isFinished);
        BigGameDAO.Game game = _shelf.games.get(0);
        for (BigGameDAO.Seat seat : game.seats())
            assertEquals(_game.getSwccgGame().getWinners().contains(seat.player()) ? 1 : 2, seat.place());
    }

    @Test
    public void WithoutTheTablesOrAWinnerNothingIsKept() throws Exception {
        //test1: while the database has no place for these games, they are played as before
        keepGames();
        _shelf.available = false;
        start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
        playUntil(() -> turns() >= 2);
        concede("Bill");
        concede("Leia");
        playUntil(_game::isFinished);
        assertEquals("Finished", _game.getGameStatus());
        assertEquals(List.of(), _shelf.games);
        assertArrayEquals(new String[]{"records"}, _replays.getRoot().list());
        assertNotNull(_recorder.read(_gameId));
    }

    @Test
    public void AGameThatWentOnAfterARestartIsKeptToo() throws Exception {
        //test1: the history has when the game first started; the replay keeps the start and what was played after the restart
        var saves = new InMemoryGameSaveDAO();
        keepGames();
        keepSaves(saves);
        start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
        Date begun = new Date();
        playUntil(() -> turns() >= 6);
        _recorder.flushOpenSeatReplays();
        _server.hallServer.saveSeatGames();
        AiRegistry.unregisterGame(_gameId);
        openServer();
        for (Person person : _people.values())
            _server.member(person.player.getId(), person.player.getName());
        keepGames();
        keepSaves(saves);
        _recorder.discardUnfinishedExcept(List.of(_gameId));
        _server.hallServer.resumeSeatGames();
        _game = _server.swccgoServer.getGameById(_gameId);
        assertNotNull(_game);
        for (Person person : _people.values())
            person.openThePage();
        int turns = turns();
        playUntil(() -> turns() >= turns + 2);
        concede("Leia");
        concede("Bill");
        playUntil(_game::isFinished);
        assertEquals(1, _shelf.games.size());
        assertFalse(_shelf.games.get(0).start().after(begun));
        List<Element> events = events(replay("Leia"));
        assertTrue(events.stream().filter(e -> "P".equals(e.getAttribute("type"))).count() >= 2);
        assertTrue(events.stream().anyMatch(e -> "HAND".equals(e.getAttribute("zone"))));
        assertTrue(events.stream().anyMatch(e -> e.getAttribute("message").startsWith("Order of finish: 1. ")));
    }

    @Test
    public void ACancelledGameIsKeptWithItsReplays() throws Exception {
        //test1: calling the game off keeps every seat's replay and says so on the history row
        keepGames();
        start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:dark");
        playUntil(() -> turns() >= 2);
        for (var participant : _game.getPlayersPlaying())
            _game.getSwccgGame().requestCancel(participant.getPlayerId());
        assertTrue(_game.getSwccgGame().isCancelled());
        assertEquals(1, _shelf.games.size());
        assertTrue(_shelf.games.get(0).event().endsWith("(cancelled)"));
        for (BigGameDAO.Seat seat : _shelf.games.get(0).seats()) {
            assertEquals("Cancelled", seat.outBecause());
            assertNotNull(seat.recordingId());
            assertFalse(events(replay(seat.player())).isEmpty());
        }
        DecisionLog decisions = _recorder.read(_gameId);
        assertNotNull(decisions);
        assertTrue(decisions.size() > 0);
    }

    @Test
    public void OnlookersSeeTheTableAndNoHiddenCards() throws Exception {
        //test1: someone who comes in the middle of the game gets the table as it is and what happens next
        start("ffa4", "Bill:dark", "Leia:light", "BEGINNER:dark", "BEGINNER:light");
        playUntil(() -> turns() >= 6);
        Player watcher = _server.member(77, "Watcher");
        List<GameEvent> seen = new ArrayList<>();
        int[] channel = {-1};
        ParticipantCommunicationVisitor visitor = mock(ParticipantCommunicationVisitor.class);
        doAnswer(i -> channel[0] = i.getArgument(0)).when(visitor).visitChannelNumber(org.mockito.ArgumentMatchers.anyInt());
        doAnswer(i -> seen.add(i.getArgument(0))).when(visitor).visitGameEvent(any());
        _game.signupUserForGame(watcher, visitor);
        int atFirst = seen.size();
        assertTrue(atFirst > 20);
        playUntil(() -> turns() >= 12);
        _game.processVisitor(_game.getCommunicationChannel(watcher, channel[0]), channel[0], "Watcher", visitor);
        assertTrue(seen.size() > atFirst + 20);
        //test2: no card of a zone that is not open to all (a card on its way, as it is played, everybody sees), and no question
        for (GameEvent event : seen) {
            if (event.getBlueprintId() != null && event.getZone() != null && event.getZone() != Zone.VOID)
                assertTrue(event.getType() + " " + event.getZone() + " " + event.getBlueprintId(), event.getZone().isPublic());
            assertNull(event.getAwaitingDecision());
        }
        //test3: they hear the chat and may write in it; they are not in anybody's way
        var chat = _server.swccgoServer.getGameChatRoom(_gameId);
        chat.joinUser("Bill", false, false);
        chat.sendMessage("Bill", "Hello all", false);
        assertTrue(chat.joinUser("Watcher", false, false).stream().anyMatch(m -> m.getMessage().contains("Hello all")));
        chat.sendMessage("Watcher", "Good game", false);
        assertFalse(_game.isPlayerPlaying("Watcher"));
        assertFalse(_server.hallServer.isAtTable("Watcher"));
        //test4: someone who is out sees no more than an onlooker from then on, and may leave for another table
        concede("Leia");
        assertFalse(_game.isFinished());
        _server.hallServer.createNewTable("open", _people.get("Leia").player, "light", false, "", false, null, false, null, null, false, false,
                Map.of("players", "ffa3", "deckSize", "40"));
    }

    @Test
    public void APrivateGameHasNoOnlookers() throws Exception {
        //test1: a private table's game and chat are for its players
        Player bill = person("Bill"), leia = person("Leia"), han = person("Han");
        AwaitingTable table = _server.hallServer.createNewTable("open", bill, "dark", false, "Leia, Han", true, null, false, null, null, false, false,
                Map.of("players", "ffa3", "deckSize", "40"));
        _server.hallServer.joinTableAsPlayer(table.getTableId(), leia, "light", false, null, null);
        _server.hallServer.joinTableAsPlayer(table.getTableId(), han, "dark", false, null, null);
        var game = _server.swccgoServer.getGameById(table.getStartedGameId());
        assertTrue("private", game.isPrivate());
        Player watcher = _server.member(77, "Watcher");
        assertThrows(PrivateInformationException.class, () -> game.signupUserForGame(watcher, mock(ParticipantCommunicationVisitor.class)));
        var chat = _server.chatServer.getChatRoom(SwccgoServer.getChatRoomName(game.getGameId()));
        assertThrows(PrivateInformationException.class, () -> chat.joinUser("Watcher", false, false));
    }

    @Test
    public void NamedPlayersMayWatchABigGame() throws Exception {
        //test1: of a table for three only the invited join, and only the named watch
        Player bill = person("Bill"), leia = person("Leia"), han = person("Han");
        Player friend = _server.member(77, "Friend"), other = _server.member(78, "Other");
        AwaitingTable table = _server.hallServer.createNewTable("open", bill, "dark", false, "", new TableAccess(true, "Leia, Han, Friend",
                TableAccess.Watch.NAMED, "Friend"), null, false, null, null, false, Map.of("players", "ffa3", "deckSize", "40"));
        assertThrows(HallException.class, () -> _server.hallServer.joinTableAsPlayer(table.getTableId(), other, "light", false, null, null));
        _server.hallServer.joinTableAsPlayer(table.getTableId(), leia, "light", false, null, null);
        _server.hallServer.joinTableAsPlayer(table.getTableId(), han, "dark", false, null, null);
        var game = _server.swccgoServer.getGameById(table.getStartedGameId());
        assertTrue(game.canWatch(friend) && game.canWatch(leia) && !game.canWatch(other));
        game.signupUserForGame(friend, mock(ParticipantCommunicationVisitor.class));
        _server.chatServer.getChatRoom(SwccgoServer.getChatRoomName(game.getGameId())).joinUser("Friend", false, false);
        //test2: a table to play again keeps the rules
        AwaitingTable again = table.again("t2", com.gempukku.swccgo.framework.VirtualTableScenario._cardLibrary, true);
        assertTrue(again.isInvitee("Bill") && again.isInvitee("Friend") && !again.isInvitee("Other"));
        assertEquals(java.util.List.of("Friend"), again.getWatchers());
    }
}
