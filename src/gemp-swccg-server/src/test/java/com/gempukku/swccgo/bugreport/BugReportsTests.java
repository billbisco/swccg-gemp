package com.gempukku.swccgo.bugreport;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.db.BugReportDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.guest.GuestDecks;
import com.gempukku.swccgo.guest.PlayNowSide;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** "Report a problem": what the server adds to the player's words, the limits, and the replays at the end of the game. */
public class BugReportsTests {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private final InMemoryBugReportDAO _stored = new InMemoryBugReportDAO();
    private final PlayerDAO _players = mock(PlayerDAO.class);
    private final AtomicLong _now = new AtomicLong(1_000_000);
    private final BugReports _reports = new BugReports(_stored, _players, VirtualTableScenario._cardLibrary, _now::get);

    @Before
    public void twoAccounts() {
        when(_players.getPlayer(anyString())).thenAnswer(i -> account(i.getArgument(0)));
        when(_players.getPlayer(anyString(), anyBoolean())).thenAnswer(i -> account(i.getArgument(0)));
    }

    private static Player account(String name) {
        int id = List.of("Bill", "Leia").indexOf(name);
        return id < 0 ? null : new Player(12 + id, name, "x", "u", null, null, "10.1.2.3", "10.1.2.3");
    }

    private SwccgGameMediator game(String id, String dark) {
        SwccgGameMediator game = mock(SwccgGameMediator.class);
        when(game.getGameId()).thenReturn(id);
        when(game.getFormat()).thenReturn(VirtualTableScenario._formatLibrary.getFormat("open"));
        when(game.getPlayersPlaying()).thenReturn(List.of(new SwccgGameParticipant("Bill", GuestDecks.deck(PlayNowSide.LIGHT)),
                new SwccgGameParticipant(dark, GuestDecks.deck(PlayNowSide.DARK))));
        when(game.getLastMessages(anyInt(), anyLong())).thenReturn(List.of("Bill deploys Luke", "Leia draws 2 cards"));
        doCallRealMethod().when(game).setReplayIds(any());
        doCallRealMethod().when(game).getReplayIds();
        return game;
    }

    @Test
    public void AReportHoldsTheGameItsLogBothDecksAndTheWords() {
        //test1: the words are kept as typed, without control characters and characters the database can't take
        SwccgGameMediator game = game("g1", "Leia");
        doReturn(List.of()).when(game).getReplayIds();
        assertEquals(BugReports.Answer.SAVED, _reports.report(game, 12, null, "  <b>Luke</b>\r\ncosts \u0000too much \uD83D\uDE00 ", null));
        BugReportDAO.Report report = _stored.reports.get(0);
        assertEquals("<b>Luke</b>\ncosts too much ?", report.note());
        assertEquals("g1", report.gameId());
        assertEquals(Integer.valueOf(12), report.reporterId());
        assertEquals(List.of(12, 13), report.accounts());
        assertEquals("Bill deploys Luke\nLeia draws 2 cards", report.log());
        //test2: both decks, every card counted, with its name
        JSONArray decks = JSON.parseArray(report.decks());
        assertEquals(2, decks.size());
        for (int i = 0; i < 2; i++) {
            JSONObject deck = decks.getJSONObject(i);
            int cards = 0;
            for (Object line : deck.getJSONArray("cards")) {
                assertTrue(line.toString(), line.toString().matches("\\d+x \\d+_\\S+ .+"));
                cards += Integer.parseInt(line.toString().split("x ")[0]);
            }
            assertEquals(GuestDecks.deck(i == 0 ? PlayNowSide.LIGHT : PlayNowSide.DARK).getCards().size(), cards);
        }
        assertEquals("Leia", decks.getJSONObject(1).getString("player"));
        assertEquals("13", decks.getJSONObject(1).getString("replays"));
        //test3: no address of anybody
        assertFalse(report.toString().contains("10.1.2.3"));
    }

    @Test
    public void LongEmptyAndUnwantedWords() {
        SwccgGameMediator game = game("g1", "~OzzelBot");
        doReturn(List.of()).when(game).getReplayIds();
        //test1: nothing said, nothing saved
        assertEquals(BugReports.Answer.EMPTY, _reports.report(game, 12, null, " \n ", null));
        assertEquals(BugReports.Answer.EMPTY, _reports.report(game, 12, null, null, null));
        //test2: no more than the page allows
        assertEquals(BugReports.Answer.SAVED, _reports.report(game, 12, null, "x".repeat(50_000), null));
        assertEquals(BugReports.NOTE_LENGTH, _stored.reports.get(0).note().length());
        assertEquals("a bot has no account", List.of(12), _stored.reports.get(0).accounts());
        //test3: a game that is stuck can be reported too
        when(game.getLastMessages(anyInt(), anyLong())).thenReturn(null);
        assertEquals(BugReports.Answer.SAVED, _reports.report(game, 12, null, "The game hangs", null));
        assertNull(_stored.reports.get(1).log());
        //test4: without the table nothing breaks, and the try is not counted
        _stored.available = false;
        for (int i = 0; i < 20; i++)
            assertEquals(BugReports.Answer.NOT_AVAILABLE, _reports.report(game, 13, null, "x", null));
        _reports.replaysKept("g1", List.of("12$a"));
        _stored.available = true;
        assertEquals(BugReports.Answer.SAVED, _reports.report(game, 13, null, "x", null));
    }

    @Test
    public void EveryPlayerHasALimitForAnHour() {
        SwccgGameMediator game = game("g1", "Leia");
        doReturn(List.of()).when(game).getReplayIds();
        //test1: the limit is each player's own
        for (int i = 0; i < BugReports.PER_HOUR; i++)
            assertEquals(BugReports.Answer.SAVED, _reports.report(game, 12, null, "x", null));
        assertEquals(BugReports.Answer.TOO_MANY, _reports.report(game, 12, null, "x", null));
        assertEquals(BugReports.Answer.SAVED, _reports.report(game, 13, null, "x", null));
        //test2: guests also share one, because a guest gets a new name by dropping a cookie
        for (int i = 0; i < BugReports.GUESTS_PER_HOUR; i++)
            assertEquals(BugReports.Answer.SAVED, _reports.report(game, null, "guest" + i, "x", null));
        assertEquals(BugReports.Answer.TOO_MANY, _reports.report(game, null, "another", "x", null));
        assertTrue(_stored.reports.stream().noneMatch(r -> r.toString().contains("guest1")));
        //test3: an hour later everybody may again
        _now.addAndGet(TimeUnit.HOURS.toMillis(1));
        assertEquals(BugReports.Answer.SAVED, _reports.report(game, 12, null, "x", null));
        assertEquals(BugReports.Answer.SAVED, _reports.report(game, null, "another", "x", null));
    }

    @Test
    public void TheReplaysComeWhenTheGameEnds() throws Exception {
        SwccgGameMediator game = game("g1", "Leia"), other = game("g2", "Leia");
        doReturn(List.of()).when(game).getReplayIds();
        doReturn(List.of()).when(other).getReplayIds();
        _reports.report(game, 12, null, "x", null);
        _reports.report(other, 12, null, "x", null);
        assertEquals(List.of(), _stored.reports.get(0).replays());
        //test1: each player's replay, only for the reports about this game, and the link opens it
        doCallRealMethod().when(game).getReplayIds();
        game.setReplayIds(List.of());
        GameRecorder recorder = new GameRecorder(mock(GameHistoryService.class), null, _players, tmp.getRoot());
        recorder.setBugReports(_reports);
        recorder.recordGame(game, "Open", "Casual", Map.of("Bill", "a", "Leia", "b")).finishRecording("Bill", "Won", "Leia", "Lost");
        List<String> replays = _stored.reports.get(0).replays();
        assertEquals(3, replays.size());
        assertEquals(List.of("12", "13", GameRecorder.GAME_LINK), replays.stream().map(id -> id.split("\\$")[0]).sorted().toList());
        for (String id : replays)
            try (var file = recorder.getRecordedGame(id.split("\\$")[0], id.split("\\$")[1])) {
                assertNotNull(id, file);
            }
        assertEquals(List.of(), _stored.reports.get(1).replays());
        //test2: a report after the end has them at once
        _reports.report(game, 13, null, "y", null);
        assertEquals(replays, _stored.reports.get(2).replays());
    }

    private Player person(int id) {
        Player person = new Player(id, "player" + id, "x", "u", null, null, null, null);
        doReturn(person).when(_players).getPlayer("player" + id);
        return person;
    }

    private BugReports.Answer about(String name, String reason, String words) {
        return _reports.reportPlayer(account("Bill"), name, reason, words, null);
    }

    @Test
    public void AFewPlayersCanBeReportedADayAndARestartDoesNotCountAnew() {
        for (int i = 0; i <= BugReports.PLAYERS_PER_DAY; i++)
            person(100 + i);
        for (int i = 0; i < BugReports.PLAYERS_PER_DAY; i++)
            assertEquals(BugReports.Answer.SAVED, about("player" + (100 + i), "stalling", "words"));
        String next = "player" + (100 + BugReports.PLAYERS_PER_DAY);
        BugReports restarted = new BugReports(_stored, _players, VirtualTableScenario._cardLibrary, _now::get);
        assertEquals(BugReports.Answer.TOO_MANY, restarted.reportPlayer(account("Bill"), next, "stalling", "words", null));
        assertEquals("others have their own limit", BugReports.Answer.SAVED, restarted.reportPlayer(account("Leia"), "Bill", "other", "words", null));
        _now.addAndGet(TimeUnit.DAYS.toMillis(1));
        assertEquals(BugReports.Answer.SAVED, restarted.reportPlayer(account("Bill"), next, "stalling", "words", null));
        assertEquals(BugReports.Answer.NO_SUCH_PLAYER, restarted.reportPlayer(account("Bill"), "~OzzelBot", "stalling", "words", null));
    }

    @Test
    public void ASecondReportAboutTheSamePlayerWithinADayBecomesPartOfTheFirst() {
        about("Leia", "stalling", "slow");
        _stored.setOpen(List.of(1L), false, 0);
        assertEquals(BugReports.Answer.SAVED, about("leia".replace('l', 'L'), "abuse", "rude"));
        assertEquals(1, _stored.reports.size());
        BugReportDAO.Report one = _stored.reports.get(0);
        assertEquals("slow\n\nrude", one.note());
        assertEquals(List.of("stalling", "abuse"), one.reasons());
        assertTrue("new words open it again", one.open());
        _now.addAndGet(TimeUnit.DAYS.toMillis(1));
        about("Leia", "abuse", "again");
        assertEquals("a day later it is a new one", 2, _stored.reports.size());
    }

    @Test
    public void NeitherAddingWordsNorDeletedReportsGoAroundTheLimit() {
        int sent = 0;
        while (about("Leia", "abuse", "words") == BugReports.Answer.SAVED) {
            _stored.reports.clear();
            assertTrue(++sent < 50);
        }
        assertEquals(BugReports.SENT_PER_DAY, sent);
        _now.addAndGet(TimeUnit.DAYS.toMillis(1));
        assertEquals(BugReports.Answer.SAVED, about("Leia", "abuse", "x".repeat(2000)));
        for (int i = 0; i < 2; i++)
            assertEquals(BugReports.Answer.SAVED, about("Leia", "abuse", "x".repeat(2000)));
        assertEquals("a report does not grow without end", BugReports.Answer.TOO_MANY, about("Leia", "abuse", "x".repeat(2000)));
    }

    @Test
    public void AStoppedAccountSendsNeitherKind() {
        SwccgGameMediator game = game("g1", "Leia");
        doReturn(List.of()).when(game).getReplayIds();
        _stored.setBlocked(12, true, null);
        assertEquals(BugReports.Answer.BLOCKED, about("Leia", "abuse", "words"));
        assertEquals(BugReports.Answer.BLOCKED, _reports.report(game, 12, null, "words", null));
        assertEquals("others still do", BugReports.Answer.SAVED, _reports.report(game, 13, null, "words", null));
        _stored.setBlocked(12, false, null);
        assertEquals(BugReports.Answer.SAVED, about("Leia", "abuse", "words"));
        assertEquals(BugReports.Answer.SAVED, _reports.report(game, 12, null, "words", null));
    }

    @Test
    public void AReportFromAGameGetsItsReplayWhenItEndsAndEachGameItsOwn() {
        SwccgGameMediator first = game("1", "Leia"), second = game("12", "Leia");
        doReturn(List.of()).when(first).getReplayIds();
        _reports.reportPlayer(account("Bill"), "Leia", "abuse", "one", first);
        assertEquals(List.of(), _stored.reports.get(0).replays());
        _reports.replaysKept("1", List.of("12$a", "13$b"));
        //test: the second game has ended already
        doReturn(List.of("12$c", "13$d")).when(second).getReplayIds();
        _reports.reportPlayer(account("Bill"), "Leia", "abuse", "two", second);
        _reports.replaysKept("12", List.of("12$c", "13$d"));
        assertEquals(1, _stored.reports.size());
        assertEquals(List.of("1", "12"), _stored.reports.get(0).games());
        assertEquals(List.of("12$a", "13$b", "12$c", "13$d"), _stored.reports.get(0).replays());
    }

    private BugReports.Answer feedback(String kind, Integer account, String guest, String address) {
        return _reports.feedback(kind, account, guest, address, "words", true, null);
    }

    @Test
    public void FeedbackKeepsTheWordsAndWhatMayBeQuoted() {
        for (String kind : List.of("like", "idea", "broken"))
            assertEquals(BugReports.Answer.SAVED, feedback(kind, 12, null, "1.2.3.4"));
        assertEquals(BugReports.Answer.EMPTY, feedback("praise", 12, null, null));
        assertEquals(BugReports.Answer.EMPTY, _reports.feedback("like", 12, null, null, " \n", true, null));
        assertEquals(List.of("like true", "idea false", "broken false"), _stored.reports.stream().map(r -> r.kind() + " " + r.mayQuote()).toList());
        assertFalse(_stored.reports.toString().contains("1.2.3.4"));
        //test2: without the new columns only what is broken can be told; a stopped account tells nothing
        _stored.takesFeedback = false;
        assertEquals(BugReports.Answer.NOT_AVAILABLE, feedback("like", 12, null, null));
        assertEquals(BugReports.Answer.SAVED, feedback("broken", 12, null, null));
        _stored.setBlocked(12, true, null);
        assertEquals(BugReports.Answer.BLOCKED, feedback("broken", 12, null, null));
    }

    @Test
    public void GuestsHaveALimitForEachOneEachAddressAndAllTogether() {
        for (int i = 0; i < BugReports.PER_HOUR; i++)
            assertEquals(BugReports.Answer.SAVED, feedback("idea", null, "g", "home"));
        assertEquals(BugReports.Answer.TOO_MANY, feedback("idea", null, "g", "elsewhere"));
        // A new cookie each time does not help
        for (int i = BugReports.PER_HOUR; i < BugReports.ADDRESS_PER_HOUR; i++)
            assertEquals(BugReports.Answer.SAVED, feedback("idea", null, "new" + i, "home"));
        assertEquals(BugReports.Answer.TOO_MANY, feedback("idea", null, "newer", "home"));
        assertEquals("an account at the same address still can", BugReports.Answer.SAVED, feedback("idea", 12, null, "home"));
        for (int i = BugReports.ADDRESS_PER_HOUR; i < BugReports.GUESTS_PER_HOUR; i++)
            assertEquals(BugReports.Answer.SAVED, feedback("idea", null, null, "address" + i));
        assertEquals(BugReports.Answer.TOO_MANY, feedback("idea", null, null, "one more"));
        _now.addAndGet(TimeUnit.HOURS.toMillis(1));
        assertEquals(BugReports.Answer.SAVED, feedback("idea", null, "g", "home"));
    }

    @Test
    public void AMomentIsALineOfTheLogAndNothingElse() {
        JSONObject moment = JSON.parseObject(BugReports.moment("Start of Leia's turn #3", "12", "Leia deploys \"Luke\"\n"));
        assertEquals(List.of("Start of Leia's turn #3", 12, "Leia deploys \"Luke\""), List.of(moment.get("turn"), moment.get("after"), moment.get("line")));
        assertEquals("", JSON.parseObject(BugReports.moment(null, "0", "x")).get("turn"));
        assertEquals(160, JSON.parseObject(BugReports.moment("", "0", "x".repeat(999))).getString("line").length());
        for (String after : new String[]{null, "", "-1", "1 or 1", "123456"})
            assertNull(BugReports.moment("a", after, "x"));
        assertNull(BugReports.moment("a", "1", " "));
        assertNull(BugReports.moment("a", "1", null));
    }

    @Test
    public void AReportAboutACardKeepsItsPlainNumber() {
        assertEquals("7_12", BugReports.cardId("7_12^*"));
        assertEquals("223_1", BugReports.cardId("223_1_BACK"));
        for (String wrong : new String[]{null, "", "-1_2", "Luke", "1_2 or 1", "1_", "123456_1"})
            assertNull(BugReports.cardId(wrong));
        _reports.feedback("broken", 12, null, null, "Too strong", false, "7_12*");
        _reports.feedback("idea", 12, null, null, "A new one", false, "7_13");
        assertTrue(_stored.isCardReported("7_12"));
        assertFalse("only something broken is about a card", _stored.isCardReported("7_13"));
    }
}
