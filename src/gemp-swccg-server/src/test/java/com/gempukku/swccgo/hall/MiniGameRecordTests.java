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
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.capture.CapturedGame;
import com.gempukku.swccgo.game.capture.GameCapture;
import com.gempukku.swccgo.game.capture.GameCaptures;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameResumer;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.GameStateHash;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;
import com.gempukku.swccgo.sabacc.SabaccDealers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Element;

import java.io.File;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

/** Each mini-game keeps a decision record that makes the same game again, through to its last position. */
public class MiniGameRecordTests {
    @TempDir
    File _root;

    private final PlayNowTestServer _server = new PlayNowTestServer();
    private final GameHistoryDAO _history = mock(GameHistoryDAO.class);
    /** The real recorder behind the test server's stand-in. */
    private GameRecorder _kept;

    private Player open() {
        _server.hallServer.setOperational();
        _kept = new GameRecorder(new GameHistoryService(_history), null, null, _root);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any()))
                .thenAnswer(i -> _kept.recordGame(i.getArgument(0), i.getArgument(1), i.getArgument(2), i.getArgument(3)));
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any()))
                .thenAnswer(i -> _kept.recordGame(i.getArgument(0), i.getArgument(1), i.getArgument(2), i.getArgument(3), i.getArgument(4)));
        _server.swccgoServer.useDecisionRecords(_kept);
        return _server.member(1, "Bill");
    }

    private void holds(Player player, int credits) {
        CardCollection collection = mock(CardCollection.class);
        when(collection.getCurrency()).thenReturn(credits);
        when(_server.collections.getPlayerCollection(player, CollectionType.MY_CARDS.getCode())).thenReturn(collection);
    }

    /** Plays Bill's side until the game is over: {@code answer} gives his answer, or null for the simple ones. */
    private SwccgGameMediator play(Player bill, String gameId, Function<AwaitingDecision, String> answer) throws Exception {
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        int[] channel = {-1};
        ParticipantCommunicationVisitor visitor = mock(ParticipantCommunicationVisitor.class);
        doAnswer(i -> channel[0] = i.getArgument(0)).when(visitor).visitChannelNumber(anyInt());
        game.signupUserForGame(bill, visitor);
        long end = System.currentTimeMillis() + 60_000;
        while (!game.isFinished() && System.currentTimeMillis() < end) {
            AwaitingDecision asked = game.readSabaccTable(() -> game.getAwaitingDecision("Bill"));
            if (asked == null) {
                Thread.sleep(10);
                continue;
            }
            int id = asked.getAwaitingDecisionId();
            String mine = answer.apply(asked);
            for (String tried : mine != null ? List.of(mine) : ForcedAnswers.answers(asked)) {
                game.playerAnswered(bill, channel[0], id, tried);
                AwaitingDecision now = game.readSabaccTable(() -> game.getAwaitingDecision("Bill"));
                if (game.isFinished() || now == null || now.getAwaitingDecisionId() != id)
                    break;
            }
        }
        assertTrue(game.isFinished(), "the game was played to its end");
        return game;
    }

    /** The header on disk makes the game again; every logged hash and the last position agree. */
    private GameSaveHeader rebuildsTheSame(String gameId) throws Exception {
        DecisionLog log = _kept.read(gameId);
        assertNotNull(log, "the record stays after the game");
        // a dogfight can be over after one answer: an asteroid sector as the first asteroid destiny destroys the ship
        assertTrue(log.size() > 0);
        GameSaveHeader header = GameSaveHeader.fromJson(Files.readString(new File(new File(_root, "records"), gameId + ".header.json").toPath()));
        assertNotNull(header.table, "the header has the table");
        SaveRoot again = GameFromHeader.start(header, VirtualTableScenario._formatLibrary, VirtualTableScenario._cardLibrary, null);
        GameResumer.replay(again, log.getEntries(), 0);
        assertTrue(again.game().isFinished(), "the game made again ends where it ended");
        String last = log.getEntries().get(log.size() - 1).hash();
        assertNotNull(last);
        assertEquals(last, GameStateHash.of(again.game()));
        everybodyCanWatch(gameId, header);
        return header;
    }

    /** One history row, and a replay from each seat and for the public that shows nobody's hidden cards, decks or seed. */
    private void everybodyCanWatch(String gameId, GameSaveHeader header) throws Exception {
        List<Object[]> rows = mockingDetails(_history).getInvocations().stream().filter(i -> i.getMethod().getName().equals("addGameHistory"))
                .map(org.mockito.invocation.Invocation::getArguments).toList();
        assertEquals(1, rows.size(), "the history has the game once");
        assertEquals(gameId, rows.get(0)[4], "the winner's replay");
        assertEquals(gameId, rows.get(0)[5], "the loser's replay");
        for (String view : List.of(header.seats.get(0).playerId, header.seats.get(1).playerId, GameRecorder.PUBLIC_VIEW)) {
            List<Element> events = RecordedViews.events(_kept, gameId, view);
            assertTrue(RecordedViews.end(events).contains("is the winner"), view + ": " + RecordedViews.end(events));
            assertEquals(List.of(), RecordedViews.leaks(events, view));
            assertFalse(RecordedViews.text(_kept, gameId, view).contains(String.valueOf(header.seed)));
        }
    }

    /** Two people play to the end, as the computer would. */
    private SwccgGameMediator playForTwo(Player host, Player guest, String gameId, Supplier<SwccgAiController> mind) {
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        SwccgAiController hosts = mind.get(), guests = mind.get();
        for (int i = 0; i < 5000 && !game.isFinished(); i++) {
            game.answerWithAi(host, hosts, decision -> true);
            game.answerWithAi(guest, guests, decision -> true);
        }
        assertTrue(game.isFinished());
        return game;
    }

    private static Function<AwaitingDecision, String> betForHands(SwccgGameMediator[] game, int hands) {
        return asked -> {
            if (!asked.getText().contains("choose your bet"))
                return null;
            return game[0].getSabaccTable().getHandNumber() < hands ? asked.getDecisionParameters().get("defaultValue")[0] : "0";
        };
    }

    @Test
    public void aSabaccTableIsMadeAgainHandForHand() throws Exception {
        //test1: R'kik's table for fun, five hands, then Bill leaves
        Player bill = open();
        String gameId = _server.hallServer.createSabaccTable(bill, "rkik", null, null, null, null, null, true, false, true, false);
        SwccgGameMediator[] game = {_server.swccgoServer.getGameById(gameId)};
        play(bill, gameId, betForHands(game, 5));
        assertEquals(5, game[0].getSabaccTable().getHandNumber());
        GameSaveHeader header = rebuildsTheSame(gameId);
        assertEquals(GameSaveHeader.MiniGame.SABACC, header.table.kind);
        assertEquals("rkik", header.table.opponent);
        assertTrue(header.table.told.size() > 5, "the house's answers are kept");
    }

    @Test
    public void ASabaccTableCanBeCapturedForAReport() throws Exception {
        //test1: a report's capture of a sabacc table plays again to the same hand
        Player bill = open();
        GameCaptures captures = new GameCaptures(new File(_root, "captures").toPath());
        _server.swccgoServer.setCaptures(captures);
        String gameId = _server.hallServer.createSabaccTable(bill, "rkik", null, null, null, null, null, true, false, true, false);
        SwccgGameMediator[] game = {_server.swccgoServer.getGameById(gameId)};
        play(bill, gameId, betForHands(game, 3));
        String id = game[0].capture(GameCapture.REPORT, null);
        assertNotNull(id, "a sabacc table is taped");
        CapturedGame again = CapturedGame.start(GameCapture.fromJson(captures.read(id)), VirtualTableScenario._cardLibrary,
                VirtualTableScenario._formatLibrary);
        again.playToTheLastAnswer();
        assertEquals(3, again.game().getSabaccTable().getHandNumber());
    }

    @Test
    public void LandosSleightOfHandIsMadeAgainToo() throws Exception {
        //test1: Lando cheats from a seed the header keeps, at a table for credits
        Player bill = open();
        holds(bill, 500);
        String gameId = _server.hallServer.createSabaccTable(bill, "lando-light", null, null, null, null, null, false, false, true, false);
        SwccgGameMediator[] game = {_server.swccgoServer.getGameById(gameId)};
        play(bill, gameId, betForHands(game, 12));
        GameSaveHeader header = rebuildsTheSame(gameId);
        assertNotNull(header.table.sleightSeed);
        assertEquals(Boolean.FALSE, header.table.forFun);
    }

    @Test
    public void APodraceIsMadeAgain() throws Exception {
        //test1: a race for credits keeps the credits it was bet from
        Player bill = open();
        holds(bill, 60);
        String gameId = _server.hallServer.createPodrace(bill, "anakin", "sebulba", false, false, true);
        play(bill, gameId, asked -> null);
        GameSaveHeader header = rebuildsTheSame(gameId);
        assertEquals("anakin", header.table.piece);
        assertEquals(60, header.table.balance);
    }

    @Test
    public void ALightsaberMatchIsMadeAgain() throws Exception {
        Player bill = open();
        String gameId = _server.hallServer.createLightsaberCombat(bill, "luke", "vader", true, true, true);
        play(bill, gameId, asked -> null);
        GameSaveHeader header = rebuildsTheSame(gameId);
        assertNotNull(header.table.sites);
    }

    @Test
    public void ASenateDebateIsMadeAgain() throws Exception {
        Player bill = open();
        String gameId = _server.hallServer.createSenateDebate(bill, "amidala", "lottdod", true, true, true);
        play(bill, gameId, asked -> null);
        rebuildsTheSame(gameId);
    }

    @Test
    public void ASenateBattleIsMadeAgain() throws Exception {
        Player bill = open();
        String gameId = _server.hallServer.createSenateBattle(bill, "amidala", "lottdod", true, true, true);
        play(bill, gameId, asked -> null);
        rebuildsTheSame(gameId);
    }

    @Test
    public void AnAsteroidDogfightIsMadeAgain() throws Exception {
        Player bill = open();
        String gameId = _server.hallServer.createAsteroidDogfight(bill, "han", "fett", true, true, false);
        play(bill, gameId, asked -> null);
        rebuildsTheSame(gameId);
    }

    @Test
    public void AnAsteroidTutorialIsMadeAgain() throws Exception {
        Player bill = open();
        String gameId = _server.hallServer.createAsteroidDogfight(bill, "luke", "vader", true, true, true);
        play(bill, gameId, asked -> null);
        rebuildsTheSame(gameId);
    }

    @Test
    public void AGameOfNeverTellMeTheOddsIsMadeAgain() throws Exception {
        Player bill = open();
        String gameId = _server.hallServer.createOddsGame(bill, "dark", true, true, false);
        play(bill, gameId, asked -> null);
        rebuildsTheSame(gameId);
    }

    @Test
    public void ATutorialOfNeverTellMeTheOddsIsMadeAgain() throws Exception {
        Player bill = open();
        String gameId = _server.hallServer.createOddsGame(bill, "light", true, true, true);
        play(bill, gameId, asked -> null);
        rebuildsTheSame(gameId);
    }

    @Test
    public void GamesBetweenTwoPeopleAreMadeAgain() throws Exception {
        //test1: a Podrace, a lightsaber match, Senate Politics, a dogfight and Never Tell Me The Odds by link
        interface Opening {
            String open(HallServer hall, Player host, Player guest) throws Exception;
        }
        Map<Opening, Supplier<SwccgAiController>> games = new LinkedHashMap<>();
        games.put((hall, host, guest) -> hall.createPodraceForTwo(host, "anakin", guest, "sebulba", false, true), PodraceAi::new);
        games.put((hall, host, guest) -> hall.createLightsaberCombatForTwo(host, "luke", guest, "vader", true, true), LightsaberAi::new);
        games.put((hall, host, guest) -> hall.createSenateBattleForTwo(host, "amidala", guest, "lottdod", true, true), SenateBattleAi::new);
        games.put((hall, host, guest) -> hall.createAsteroidDogfightForTwo(host, "han", guest, "fett", true), AsteroidAi::new);
        games.put((hall, host, guest) -> hall.createOddsGameForTwo(host, "dark", guest, true), OddsAi::new);
        Player host = open(), guest = _server.member(2, "Leia");
        for (Map.Entry<Opening, Supplier<SwccgAiController>> game : games.entrySet()) {
            clearInvocations(_history);
            String gameId = game.getKey().open(_server.hallServer, host, guest);
            playForTwo(host, guest, gameId, game.getValue());
            rebuildsTheSame(gameId);
        }
    }

    @Test
    public void SabaccBetweenTwoPeopleIsMadeAgain() throws Exception {
        //test1: some hands, then the host gives up
        Player host = open(), guest = _server.member(2, "Leia");
        String gameId = _server.hallServer.createSabaccTableForTwo(host, guest, "rkik", true);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        for (int i = 0; i < 5000 && !game.isFinished() && game.getSabaccTable().getHandNumber() < 5; i++) {
            game.answerWithAi(host, new SabaccAi(3), decision -> true);
            game.answerWithAi(guest, new SabaccAi(3), decision -> true);
        }
        game.concede(host);
        assertTrue(game.isFinished());
        rebuildsTheSame(gameId);
    }

    @Test
    public void ASittingOfTheCampaignIsMadeAgain() throws Exception {
        //test1: Lando cheats and shows false tells, at the campaign's limits and for its money
        Player bill = open();
        int[] purse = {200};
        String gameId = _server.hallServer.createSabaccCampaignTable(bill, SabaccDealers.get().byId("lando-light"), SabaccDealers.get().byId("rkik"), 2, 20,
                new SabaccTableListener() {
                    @Override
                    public int balance(String punterId) {
                        return purse[0];
                    }

                    @Override
                    public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
                        return purse[0] = Math.max(0, purse[0] + change);
                    }
                }, Map.of("housePays", 1.5));
        SwccgGameMediator[] game = {_server.swccgoServer.getGameById(gameId)};
        play(bill, gameId, betForHands(game, 8));
        GameSaveHeader header = rebuildsTheSame(gameId);
        assertEquals(1.5, header.table.housePays);
        assertEquals(20, header.table.maximumBet);
    }

    @Test
    public void AnOldCampaignTableSaysItCantBeMadeAgain() {
        //test1: a header of a campaign table without its limits is refused, not played as a card game
        GameSaveHeader header = new GameSaveHeader();
        header.formatCode = "sabacc";
        header.table = new GameSaveHeader.MiniGame();
        header.table.kind = "sabacc-campaign";
        assertThrows(IllegalArgumentException.class,
                () -> GameFromHeader.start(header, VirtualTableScenario._formatLibrary, VirtualTableScenario._cardLibrary, null));
    }
}
