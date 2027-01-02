package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.CardCollection;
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
import com.gempukku.swccgo.game.save.KeptDecisions;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Each mini-game keeps a decision record that makes the same game again, through to its last position. */
public class MiniGameRecordTests {
    @TempDir
    File _root;

    private final PlayNowTestServer _server = new PlayNowTestServer();
    private KeptDecisions _kept;

    private Player open() {
        _server.hallServer.setOperational();
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any()))
                .thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        _kept = new KeptDecisions(() -> _root);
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
        return header;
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
    public void ACampaignTableSaysItCantBeMadeAgain() {
        //test1: a header of a table whose money is the campaign's is refused, not played as a card game
        GameSaveHeader header = new GameSaveHeader();
        header.formatCode = "sabacc";
        header.table = new GameSaveHeader.MiniGame();
        header.table.kind = "sabacc-campaign";
        assertThrows(IllegalArgumentException.class,
                () -> GameFromHeader.start(header, VirtualTableScenario._formatLibrary, VirtualTableScenario._cardLibrary, null));
    }
}
