package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.seats.SafeAnswers;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.capture.CapturedGame;
import com.gempukku.swccgo.game.capture.GameCapture;
import com.gempukku.swccgo.game.capture.GameCaptures;
import com.gempukku.swccgo.game.capture.GameToTest;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.*;

/** A running game can be captured and played again to the same place (docs/errors.md). */
public class GameCaptureTests extends SeatsHallGame {
    @Rule
    public TemporaryFolder _folder = new TemporaryFolder();

    private GameCaptures _captures;

    @Before
    public void keepCaptures() {
        _captures = new GameCaptures(_folder.getRoot().toPath());
        _server.swccgoServer.setCaptures(_captures);
    }

    private void startAgainstABot(String name) throws Exception {
        var player = person(name);
        _gameId = _server.hallServer.startPlayNowGame(name, player, PlayNowSide.DARK, PlayNowBot.OZZEL, "10.0.0.1");
        _game = _server.swccgoServer.getGameById(_gameId);
        _people.get(name).openThePage();
    }

    /** The people answer as the beginner bot would; the bot in the other seat plays by itself. */
    private void playForTwo(String name, BooleanSupplier until) throws Exception {
        Person person = _people.get(name);
        BeginnerAi mind = new BeginnerAi();
        for (int i = 0; i < 3000 && !until.getAsBoolean() && !_game.isFinished(); i++) {
            AwaitingDecision decision = _game.getAwaitingDecision(name);
            List<String> answers = new ArrayList<>();
            mind.setGame(_game.getSwccgGame());
            answers.add(mind.decide(name, decision, _game.getGameState()));
            answers.addAll(SafeAnswers.of(decision));
            for (String answer : answers)
                if (!_game.isFinished() && _game.getAwaitingDecision(name) == decision)
                    _game.playerAnswered(person.player, person.channel, decision.getAwaitingDecisionId(), answer);
        }
        assertTrue(until.getAsBoolean());
    }

    /** Every card, where it is, by seat: the same only if the games took the same course. */
    private static List<String> cards(DefaultSwccgGame game, List<String> seats) {
        List<String> cards = new ArrayList<>();
        for (String player : seats) {
            for (var pile : List.of(game.getGameState().getReserveDeck(player), game.getGameState().getHand(player), game.getGameState().getLostPile(player),
                    game.getGameState().getForcePile(player), game.getGameState().getUsedPile(player)))
                cards.add(pile.stream().map(card -> card.getBlueprintId(true) + "#" + ((PhysicalCard) card).getPermanentCardId()).toList().toString());
        }
        return cards;
    }

    private static List<String> seats(GameSaveHeader header) {
        return header.seats.stream().map(seat -> seat.playerId).toList();
    }

    private GameCapture report() throws Exception {
        String id = _game.capture(GameCapture.REPORT, null);
        assertNotNull(id);
        String text = _captures.read(id);
        for (String name : _people.keySet())
            assertFalse("no names in a capture", text.contains(name));
        return GameCapture.fromJson(text);
    }

    private void isPlayedAgain(GameCapture capture, List<String> seats) {
        CapturedGame again = CapturedGame.start(capture, VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary);
        again.playToTheLastAnswer();
        assertEquals(cards((DefaultSwccgGame) _game.getSwccgGame(), seats), cards(again.game(), seats(capture.header())));
        assertEquals(_game.getGameState().getCurrentPhase(), again.game().getGameState().getCurrentPhase());
    }

    @Test
    public void AGameAgainstABotIsPlayedAgainToTheSameTable() throws Exception {
        for (String name : List.of("Zed", "zEd", "Marlowe77")) {
            _people.clear();
            startAgainstABot(name);
            playForTwo(name, () -> turns() >= 6);
            GameCapture capture = report();
            assertTrue(capture.moves().size() > 50);
            isPlayedAgain(capture, List.of(name, PlayNowBot.OZZEL.getPlayerId()));
            GameToTest.Outcome outcome = GameToTest.play(capture, VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary);
            assertEquals(GameToTest.Result.NONE, outcome.result());
            assertTrue(outcome.table(), outcome.table().contains(" is asked: "));
        }
    }

    @Test
    public void AReportedMomentIsFoundWhenTheGameIsPlayedAgain() throws Exception {
        startAgainstABot("Zed");
        playForTwo("Zed", () -> turns() >= 3);
        List<String> last = _game.getGameState().getLastMessages();
        int turn = -1;
        for (int i = 0; i < last.size() - 1; i++)
            if (last.get(i).startsWith("Start of "))
                turn = i;
        assertTrue("the start of a turn is still in the last lines: " + last, turn >= 0);
        String moment = com.gempukku.swccgo.bugreport.BugReports.moment(last.get(turn), "0", last.get(turn));
        assertTrue(moment, moment.contains("turn #"));
        // The players go on, then one of them reports what happened back then
        playForTwo("Zed", () -> turns() >= 5);
        GameCapture capture = GameCapture.fromJson(_captures.read(_game.capture(null, GameCapture.REPORT, null, moment)));
        assertFalse("no names in a capture", capture.moment().contains("Zed"));
        CapturedGame again = CapturedGame.start(capture, VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary);
        assertTrue(again.playToTheMoment());
        int then = seats(capture.header()).stream().mapToInt(again.game().getGameState()::getPlayersLatestTurnNumber).max().orElseThrow();
        assertEquals("the turn of the moment, not the last one", Integer.parseInt(last.get(turn).replaceAll(".*#", "")), then);
        //test2: a line that never came
        GameCapture lost = GameCapture.fromJson(capture.toJson().replaceFirst("\"line\":\"Start of", "\"line\":\"No start of"));
        assertFalse(CapturedGame.start(lost, VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary).playToTheMoment());
    }

    @Test
    public void AGameForThreeIsPlayedAgainToTheSameTable() throws Exception {
        start("ffa3", "Wendy:dark", "Bill:light", "BEGINNER:light");
        playUntil(() -> turns() >= 5);
        _game.getWriteLock().lock();
        try {
            GameCapture capture = report();
            isPlayedAgain(capture, _game.getSwccgGame().getGameState().getSeatsInPlay().getPlan().getPlayers());
        } finally {
            _game.getWriteLock().unlock();
        }
    }

    @Test
    public void AnAnswerThatNoPageSendsIsRefusedAndTheGameGoesOn() throws Exception {
        String guest = PlayNowSide.DARK.getSeatName();
        _gameId = _server.hallServer.startPlayNowGame("guest-abc", null, PlayNowSide.DARK, PlayNowBot.OZZEL, "10.0.0.1");
        _game = _server.swccgoServer.getGameById(_gameId);
        _people.put(guest, new Person(PlayNowTestServer.seat(guest)));
        Person person = _people.get(guest);
        person.openThePage();
        List<AwaitingDecisionType> seen = new ArrayList<>();
        for (int i = 0; i < 150 && !_game.isFinished(); i++) {
            AwaitingDecision decision = _game.getAwaitingDecision(guest);
            if (!seen.contains(decision.getDecisionType())) {
                seen.add(decision.getDecisionType());
                // "9999" is wrong in every kind of question: no card has that number, and of a shown card's id the first four signs are skipped
                for (String bad : new String[]{"9999", "-1", "x", "temp99", "99999999999", null}) {
                    _game.playerAnswered(person.player, person.channel, decision.getAwaitingDecisionId(), bad);
                    assertFalse(decision.getDecisionType() + " " + bad, _game.isFinished());
                    assertSame(decision.getDecisionType() + " " + bad, decision, _game.getAwaitingDecision(guest));
                }
            }
            playForTwo(guest, new BooleanSupplier() {
                int left = 1;

                @Override
                public boolean getAsBoolean() {
                    return left-- <= 0;
                }
            });
        }
        assertTrue(seen.toString(), seen.contains(AwaitingDecisionType.MULTIPLE_CHOICE) && seen.contains(AwaitingDecisionType.CARD_ACTION_CHOICE));
        assertEquals(List.of(), _captures.all());
    }

    @Test
    public void AFaultIsRecognisedAndGrouped() throws Exception {
        startAgainstABot("Bill");
        playForTwo("Bill", () -> turns() >= 2);
        GameCapture good = report();
        //test1: a game that can't start fails in the same way again
        GameSaveHeader broken = GameSaveHeader.fromJson(good.header().toJson());
        broken.seats.get(0).cards.add("1_99999");
        broken.seats.get(0).deckHash = GameSaveHeader.deckHash(broken.seats.get(0).toDeck());
        GameCapture first = new GameCapture("error-1", GameCapture.ERROR, 1, "g", broken, List.of(), null, null, null);
        Throwable failure = GameToTest.play(first, VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary).failure();
        assertNotNull(failure);
        GameCapture known = new GameCapture("error-1", GameCapture.ERROR, 1, "g", broken, List.of(), null, null, GameCapture.Failure.of(failure));
        assertEquals(GameToTest.Result.SAME, GameToTest.play(GameCapture.fromJson(known.toJson()), VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary).result());
        //test2: another course is noticed
        GameCapture other = new GameCapture("error-2", GameCapture.ERROR, 1, "g", good.header(), good.moves().subList(3, good.moves().size()), null, null, null);
        assertEquals(GameToTest.Result.DIVERGED, GameToTest.play(other, VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary).result());
        //test3: only a few of one fault are kept; reports are no faults
        AtomicLong now = new AtomicLong(1000);
        GameCaptures kept = new GameCaptures(Path.of(_folder.getRoot().getPath(), "kept"), now::incrementAndGet);
        _game.setCaptures(kept);
        for (int i = 0; i < 9; i++)
            _game.capture(GameCapture.ERROR, new RuntimeException("outside", failure));
        _game.capture(GameCapture.REPORT, null);
        List<GameCaptures.Group> groups = kept.groups();
        assertEquals(1, groups.size());
        assertEquals(5, groups.get(0).count());
        assertEquals(known.group(), groups.get(0).cause());
        assertNull(kept.read("../error-1"));
        //test4: the oldest go after a while
        now.addAndGet(100L * 24 * 60 * 60 * 1000);
        _game.capture(GameCapture.REPORT, null);
        assertEquals(1, kept.all().size());
    }
}
