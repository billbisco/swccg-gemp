package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.asteroid.AsteroidAi;
import com.gempukku.swccgo.ai.lightsaber.LightsaberAi;
import com.gempukku.swccgo.ai.odds.OddsAi;
import com.gempukku.swccgo.ai.podrace.PodraceAi;
import com.gempukku.swccgo.ai.sabacc.SabaccAi;
import com.gempukku.swccgo.ai.senatebattle.SenateBattleAi;
import com.gempukku.swccgo.db.GameHistoryDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.SubscriptionExpiredException;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameResumer;
import com.gempukku.swccgo.game.save.GameSave;
import com.gempukku.swccgo.game.save.GameSaveCodec;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.GameStateHash;
import com.gempukku.swccgo.game.save.InMemoryGameSaveDAO;
import com.gempukku.swccgo.game.save.SaveBuild;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Element;

import java.io.File;
import java.nio.file.Files;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** A minigame between two people goes on by itself after a restart of the server, as often as it takes. */
public class MiniGameResumeTests {
    private static final GameSaveCodec CODEC = new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, SaveBuild.current());

    private interface Opening {
        String open(HallServer hall, Player host, Player guest) throws Exception;
    }

    @TempDir
    File _root;
    private final InMemoryGameSaveDAO _dao = new InMemoryGameSaveDAO();
    private final GameHistoryDAO _history = mock(GameHistoryDAO.class);
    private PlayNowTestServer _server;
    private GameRecorder _kept;
    private Player _host, _guest;

    /** A new process: nothing is left but the database and the replay folder. */
    private void startServer() {
        _server = new PlayNowTestServer();
        _server.hallServer.setOperational();
        _kept = new GameRecorder(new GameHistoryService(_history), null, null, _root);
        _kept.setGamesAgain(header -> GameFromHeader.make(header, VirtualTableScenario._formatLibrary, VirtualTableScenario._cardLibrary, null));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any()))
                .thenAnswer(i -> _kept.recordGame(i.getArgument(0), i.getArgument(1), i.getArgument(2), i.getArgument(3)));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any()))
                .thenAnswer(i -> _kept.recordGame(i.getArgument(0), i.getArgument(1), i.getArgument(2), i.getArgument(3), i.getArgument(4)));
        _server.swccgoServer.useDecisionRecords(_kept);
        _server.hallServer.enablePairSaves(_dao, CODEC, Clock.systemUTC(), Duration.ofDays(15));
        _host = _server.member(1, "Bill");
        _guest = _server.member(2, "Leia");
        _server.hallServer.resumeMiniGames();
    }

    private SwccgGameMediator game(String gameId) {
        return _server.swccgoServer.getGameById(gameId);
    }

    private static String position(SwccgGameMediator game) {
        return GameStateHash.of(game.getSwccgGame());
    }

    private static String asked(SwccgGameMediator game) {
        StringBuilder text = new StringBuilder();
        for (String player : List.of("Bill", "Leia")) {
            AwaitingDecision decision = game.getAwaitingDecision(player);
            if (decision != null)
                text.append(player).append(' ').append(decision.getText())
                        .append(JsonOf.map(decision.getDecisionParameters())).append('\n');
        }
        return text.toString();
    }

    /** Lets the two give this many answers, one after the other. */
    private int answer(SwccgGameMediator game, Supplier<SwccgAiController> mind, int answers) {
        int given = 0;
        SwccgAiController hosts = mind.get(), guests = mind.get();
        for (int idle = 0; given < answers && idle < 3 && !game.isFinished(); ) {
            int[] left = {answers - given};
            int now = game.answerWithAi(_host, hosts, decision -> left[0]-- > 0);
            now += game.answerWithAi(_guest, guests, decision -> left[0]-- > 0);
            idle = now == 0 ? idle + 1 : 0;
            given += now;
        }
        return given;
    }

    private Object[] historyRow() {
        List<Object[]> rows = mockingDetails(_history).getInvocations().stream().filter(i -> i.getMethod().getName().equals("addGameHistory"))
                .map(org.mockito.invocation.Invocation::getArguments).toList();
        assertEquals(1, rows.size(), "the history has the game once");
        return rows.get(0);
    }

    private void restartsInTheMiddle(Opening opening, Supplier<SwccgAiController> mind, int... answersBetween) throws Exception {
        startServer();
        String gameId = opening.open(_server.hallServer, _host, _guest);
        long started = game(gameId).getStarted().getTime();
        String info = pageInfo(game(gameId));
        int stops = 0;
        for (int answers : answersBetween) {
            answer(game(gameId), mind, answers);
            if (game(gameId).isFinished())
                break;
            stops++;
            String position = position(game(gameId)), asked = asked(game(gameId));
            int events = eventsOf(game(gameId));
            if (stops % 2 == 0)
                _server.hallServer.savePairGames(); // a clean stop; else a crash
            startServer();
            SwccgGameMediator game = game(gameId);
            assertNotNull(game, "the game is back under its id");
            assertEquals(position, position(game));
            assertEquals(asked, asked(game), "the same questions");
            assertEquals(events, eventsOf(game), "the page knows the events it has shown");
            assertEquals(info, pageInfo(game));
            assertTrue(game.isMiniGame() && !game.isPrivate() && game.isPlayerPlaying("Bill") && game.isPlayerPlaying("Leia"));
            assertEquals(started, game.getStarted().getTime(), 5000);
            assertNotNull(_server.swccgoServer.getGameChatRoom(gameId));
            assertThrows(SubscriptionExpiredException.class, () -> game.getCommunicationChannel(_host, 0), "the page is told to come in again");
            // nobody is kept from other games by it
            assertTrue(_server.hallServer.unfinishedGames(_host).isEmpty());
            _server.hallServer.refuseIfAtCap(_host);
        }
        assertTrue(stops >= 1, "never stopped in the middle");
        if (!game(gameId).isFinished())
            answer(game(gameId), mind, 400);
        if (!game(gameId).isFinished())
            game(gameId).concede(_guest); // sabacc goes on for ever
        assertTrue(game(gameId).isFinished());
        assertTrue(_dao.getGameIds(PairSaves.MINI_OWNER).isEmpty(), "a finished game leaves no save");
        historyRow();
        wholeReplay(gameId, "is the winner");
        recordPlaysTheSame(gameId);
        startServer();
        assertNull(game(gameId));
    }

    private static String pageInfo(SwccgGameMediator game) {
        return game.getSabaccTableInfo() + game.getPodraceInfo() + game.getLightsaberInfo() + game.getSenateBattleInfo() + game.getAsteroidInfo() + game.getOddsInfo();
    }

    private static int eventsOf(SwccgGameMediator game) {
        return game.getPodraceTable() != null ? game.getPodraceTable().getEvents().size() : game.getLightsaberTable() != null ? game.getLightsaberTable().getEvents().size()
                : game.getSenateBattleTable() != null ? game.getSenateBattleTable().getEvents().size() : game.getAsteroidTable() != null ? game.getAsteroidTable().getEvents().size()
                : game.getOddsTable() != null ? game.getOddsTable().getEvents().size() : game.getSabaccTable().getHandNumber();
    }

    /** From the first moment to the last, and nobody sees what was hidden from them. */
    private void wholeReplay(String gameId, String end) throws Exception {
        for (String view : List.of("Bill", "Leia", GameRecorder.PUBLIC_VIEW)) {
            List<Element> events = RecordedViews.events(_kept, gameId, view);
            assertEquals(List.of(), RecordedViews.leaks(events, view));
            assertTrue(RecordedViews.end(events).contains(end), view + ": " + RecordedViews.end(events));
            assertEquals("P", events.get(0).getAttribute("type"), "it begins at the beginning");
            // the table is sent anew where the game went on, and not before much had happened
            List<Integer> tables = java.util.stream.IntStream.range(0, events.size()).filter(i -> events.get(i).getAttribute("type").equals("P")).boxed().toList();
            assertEquals(2, tables.size());
            assertTrue(tables.get(1) > 30, view + " " + tables);
        }
    }

    private void recordPlaysTheSame(String gameId) throws Exception {
        DecisionLog log = _kept.read(gameId);
        GameSaveHeader header = GameSaveHeader.fromJson(Files.readString(new File(new File(_root, "records"), gameId + ".header.json").toPath()));
        SaveRoot again = GameFromHeader.start(header, VirtualTableScenario._formatLibrary, VirtualTableScenario._cardLibrary, null);
        GameResumer.replay(again, log.getEntries(), 0);
        assertNotNull(log.getEntries().get(log.size() - 1).hash());
    }

    @Test
    public void APodraceGoesOn() throws Exception {
        //test1: stopped before the first answer, and then again and again
        restartsInTheMiddle((hall, host, guest) -> hall.createPodraceForTwo(host, "anakin", guest, "sebulba", true, false), PodraceAi::new, 0, 1, 2, 3, 4);
    }

    @Test
    public void ALightsaberMatchGoesOn() throws Exception {
        restartsInTheMiddle((hall, host, guest) -> hall.createLightsaberCombatForTwo(host, "luke", guest, "vader", false, false), LightsaberAi::new, 1, 5, 9, 14);
    }

    @Test
    public void SenatePoliticsGoesOn() throws Exception {
        restartsInTheMiddle((hall, host, guest) -> hall.createSenateBattleForTwo(host, "amidala", guest, "lottdod", false, false), SenateBattleAi::new, 2, 7, 11, 20);
    }

    @Test
    public void ADogfightGoesOn() throws Exception {
        restartsInTheMiddle((hall, host, guest) -> hall.createAsteroidDogfightForTwo(host, "han", guest, "fett", false), AsteroidAi::new, 0, 1, 2, 4, 6);
    }

    @Test
    public void NeverTellMeTheOddsGoesOn() throws Exception {
        restartsInTheMiddle((hall, host, guest) -> hall.createOddsGameForTwo(host, "dark", guest, false), OddsAi::new, 1, 4, 7, 12);
    }

    @Test
    public void SabaccForTwoGoesOn() throws Exception {
        restartsInTheMiddle((hall, host, guest) -> hall.createSabaccTableForTwo(host, guest, "lando-dark", false), () -> new SabaccAi(3), 1, 6, 10, 15);
    }

    @Test
    public void WhatARoundGaveBeforeTheRestartIsNotLost() throws Exception {
        //test1: the achievements of a lightsaber match are the same with and without a restart
        startServer();
        String gameId = _server.hallServer.createLightsaberCombatForTwo(_host, "luke", _guest, "vader", false, true);
        for (int i = 0; i < 300 && game(gameId).getEarnedAchievements().isEmpty() && !game(gameId).isFinished(); i++)
            answer(game(gameId), LightsaberAi::new, 1);
        var earned = game(gameId).getEarnedAchievements();
        assertFalse(earned.isEmpty() || game(gameId).isFinished());
        startServer();
        assertEquals(earned, game(gameId).getEarnedAchievements());
        //test2: it is still private
        assertTrue(game(gameId).isPrivate());
        assertFalse(game(gameId).canWatch(_server.member(3, "Lando")));
    }

    @Test
    public void AGameThatPlaysAnotherWayNowIsCalledOffPolitely() throws Exception {
        //test1: both are told on the page, nobody wins or loses, the history keeps it, and the record stays as it was
        startServer();
        String gameId = _server.hallServer.createPodraceForTwo(_host, "anakin", _guest, "sebulba", true, false);
        answer(game(gameId), PodraceAi::new, 4);
        GameSave save = _dao.load(gameId);
        save.getLog().markLast("a position of older cards");
        _dao.save(gameId, PairSaves.MINI_OWNER, save);
        byte[] record = Files.readAllBytes(new File(_root, "records/" + gameId + ".log.gz").toPath());
        startServer();
        assertTrue(game(gameId).isFinished());
        assertNull(game(gameId).getWinner());
        assertTrue(game(gameId).getPodraceInfo().contains("nobody has won or lost"), game(gameId).getPodraceInfo());
        assertTrue(_dao.getGameIds(PairSaves.MINI_OWNER).isEmpty());
        assertEquals("Game cancelled due to error", historyRow()[2]);
        assertTrue(java.util.Arrays.equals(record, Files.readAllBytes(new File(_root, "records/" + gameId + ".log.gz").toPath())));
        wholeReplay(gameId, "nobody has won or lost");
    }

    @Test
    public void AGameWhosePiecesAreGoneIsInTheHistoryToo() throws Exception {
        startServer();
        String gameId = _server.hallServer.createPodraceForTwo(_host, "anakin", _guest, "sebulba", true, false);
        answer(game(gameId), PodraceAi::new, 2);
        GameSave save = _dao.load(gameId);
        save.getHeader().table.piece = "somebody";
        _dao.save(gameId, PairSaves.MINI_OWNER, save);
        startServer();
        assertTrue(game(gameId).isFinished());
        assertNull(game(gameId).getWinner());
        historyRow();
        assertTrue(_dao.getGameIds(PairSaves.MINI_OWNER).isEmpty());
    }

    @Test
    public void TheLinkTheyMetByStillWorks() throws Exception {
        //test1: the same code leads to the game, and to another one after it
        startServer();
        SeatInvites invites = new SeatInvites(System::currentTimeMillis);
        SeatInvites.Seat seat = invites.open("Bill", "podrace", "anakin-long", false);
        String gameId = invites.sit(seat, "Leia", "sebulba-long", s -> _server.hallServer.createPodraceForTwo(_host, "anakin", _guest, "sebulba", true, true));
        _server.hallServer.keepSeat(gameId, invites.keep(seat));
        startServer();
        SeatInvites after = new SeatInvites(System::currentTimeMillis);
        _server.hallServer.keptSeats().forEach(after::putBack);
        SeatInvites.Seat back = after.find(seat.code, "Leia");
        assertEquals(gameId, back.gameId());
        assertEquals("Leia", back.guest());
        assertEquals("sebulba-long", after.again(gameId, "Leia").table);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void WhoDoesNotComeBackHasTimeAndThenLoses() throws Exception {
        //test1: the time stands for a while after the restart, and then runs as always
        startServer();
        String gameId = _server.hallServer.createPodraceForTwo(_host, "anakin", _guest, "sebulba", true, true);
        answer(game(gameId), PodraceAi::new, 4);
        startServer();
        SwccgGameMediator game = game(gameId);
        var stand = SwccgGameMediator.class.getDeclaredField("_clocksStandUntil");
        stand.setAccessible(true);
        assertTrue(stand.getLong(game) > System.currentTimeMillis() + 4 * 60_000);
        game.cleanup();
        assertFalse(game.isFinished());
        stand.setLong(game, System.currentTimeMillis() - 6 * 60_000);
        var asked = SwccgGameMediator.class.getDeclaredField("_decisionQuerySentTimes");
        asked.setAccessible(true);
        ((Map<String, Long>) asked.get(game)).replaceAll((player, since) -> since - 11 * 60_000);
        game.cleanup();
        assertTrue(game.isFinished());
        assertNotNull(game.getWinner());
        assertEquals(1, mockingDetails(_history).getInvocations().stream().filter(i -> i.getMethod().getName().equals("addGameHistory")).count());
    }

    @Test
    public void ABetAgainstTheComputerStaysWithThePlayer() throws Exception {
        //test1: the server stops after the bet: nothing was taken, and nothing is taken or paid later
        startServer();
        CardCollection purse = mock(CardCollection.class);
        when(purse.getCurrency()).thenReturn(60);
        when(_server.collections.getPlayerCollection(_host, CollectionType.MY_CARDS.getCode())).thenReturn(purse);
        PlayNowTestServer before = _server;
        for (String gameId : List.of(_server.hallServer.createPodrace(_host, "anakin", "sebulba", true, false, true),
                _server.hallServer.createLightsaberCombat(_host, "luke", "vader", false, false, true),
                _server.hallServer.createSenateBattle(_host, "amidala", "lottdod", false, false, true),
                _server.hallServer.createAsteroidDogfight(_host, "han", "fett", false, true, false),
                _server.hallServer.createOddsGame(_host, "dark", false, true, false))) {
            SwccgGameMediator game = game(gameId);
            answer(game, PodraceAi::new, 1); // the first question is the bet
            assertFalse(game.isFinished());
        }
        startServer();
        verify(before.collections, atLeastOnce()).getPlayerCollection(_host, CollectionType.MY_CARDS.getCode());
        for (PlayNowTestServer server : List.of(before, _server)) {
            verify(server.collections, never()).removeCurrencyFromPlayerCollection(any(), any(), any(), anyInt());
            verify(server.collections, never()).addCurrencyToPlayerCollection(org.mockito.ArgumentMatchers.anyBoolean(), any(), any(Player.class), any(), anyInt());
        }
        assertTrue(_dao.getGameIds(PairSaves.MINI_OWNER).isEmpty());
    }

    private static final class JsonOf {
        static String map(Map<String, String[]> parameters) {
            return com.alibaba.fastjson.JSON.toJSONString(new java.util.TreeMap<>(parameters));
        }
    }
}
