package com.gempukku.swccgo.events;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.competitive.PlayerStanding;
import com.gempukku.swccgo.db.LeagueMatchDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PlayerTournamentDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.db.vo.LeagueMatchResult;
import com.gempukku.swccgo.draft2.SoloDraftDefinitions;
import com.gempukku.swccgo.events.EventPageDAO.Entrant;
import com.gempukku.swccgo.events.EventPageDAO.Game;
import com.gempukku.swccgo.events.EventPageDAO.Match;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.league.LeagueService;
import com.gempukku.swccgo.tournament.MadeEventResult;
import com.gempukku.swccgo.tournament.PlayerConstructedTournament;
import com.gempukku.swccgo.tournament.Tournament;
import com.gempukku.swccgo.tournament.TournamentDAO;
import com.gempukku.swccgo.tournament.TournamentInfo;
import com.gempukku.swccgo.tournament.TournamentService;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/** What the page of one event tells everybody, and what it does not. */
public class EventPageServiceTests {
    private static final long DAY = 24 * 60 * 60_000L, LONG_AGO = System.currentTimeMillis() - 100 * DAY;
    private final TournamentDAO _tournaments = mock(TournamentDAO.class);
    private final TournamentService _running = mock(TournamentService.class);
    private final LeagueService _leagues = mock(LeagueService.class);
    private final LeagueMatchDAO _leagueMatches = mock(LeagueMatchDAO.class);
    private final EventPageDAO _dao = mock(EventPageDAO.class);
    private final PlayerTournamentDAO _made = mock(PlayerTournamentDAO.class);
    private final PlayerDAO _players = mock(PlayerDAO.class);
    private final EventPageService _service = new EventPageService(_tournaments, _running, _leagues, _leagueMatches, mock(SoloDraftDefinitions.class), mock(SwccgoFormatLibrary.class), _dao, _made, _players);

    private void tournament(Tournament.Stage stage, long start) {
        when(_tournaments.getTournamentById("cup")).thenReturn(new TournamentInfo("cup", null, "The Cup", "open", new CollectionType("default", "All cards"), stage, "swiss", "none", 2, start));
        when(_dao.entrants("cup")).thenReturn(List.of(new Entrant(11, "Leia", false, true), new Entrant(12, "Luke", false, true), new Entrant(13, "Han", true, false)));
        when(_dao.matches("cup")).thenReturn(List.of(new Match(1, 1, "Leia", "Luke", "Leia"), new Match(2, 1, "Han", null, null), new Match(3, 2, "Leia", "Han", null)));
        when(_dao.tournamentGames(eq("The Cup"), anyLong(), anyLong()))
                .thenReturn(List.of(new Game(901, "Leia", "Luke", 1, 2, "Opponent conceded", "Light", start + 1000, start + 5000)));
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> rows(Map<String, Object> page, String key) {
        return (List<Map<String, Object>>) page.get(key);
    }

    private static Map<String, Object> row(Map<String, Object> page, String player) {
        return rows(page, "standings").stream().filter(row -> player.equals(row.get("player"))).findFirst().orElseThrow();
    }

    @Test
    public void ATournamentHasEveryGame() {
        tournament(Tournament.Stage.FINISHED, LONG_AGO);
        Map<String, Object> page = _service.page("cup");
        List<Map<String, Object>> games = rows(page, "games");
        assertEquals(3, games.size());
        Map<String, Object> first = games.get(0);
        assertEquals("the sides are those of the game", "Luke", first.get("dark"));
        assertEquals("Leia", first.get("light"));
        assertEquals(true, first.get("sides"));
        assertEquals("Leia", first.get("winner"));
        assertEquals("Luke conceded.", first.get("why"));
        assertEquals(LONG_AGO + 5000, first.get("at"));
        assertEquals(1, first.get("round"));
        assertEquals("m1", first.get("id"));
        assertEquals("bye", games.get(1).get("state"));
        assertNull(games.get(1).get("light"));
        assertEquals("over, and nobody has a result", "none", games.get(2).get("state"));
        assertNull(games.get(2).get("winner"));
        assertEquals(1, row(page, "Leia").get("won"));
        assertEquals(1, row(page, "Luke").get("lost"));
        assertEquals(true, row(page, "Han").get("dropped"));
    }

    @Test
    public void DecksAreOnlyNamedWhenTheTournamentIsOver() {
        tournament(Tournament.Stage.PLAYING_GAMES, LONG_AGO);
        Map<String, Object> page = _service.page("cup");
        assertEquals(false, page.get("over"));
        assertEquals(false, page.get("decks"));
        assertEquals("now", rows(page, "games").get(2).get("state"));
        for (Map<String, Object> row : rows(page, "standings"))
            assertFalse(row.toString(), row.containsKey("deck") || row.containsKey("plainDeck"));

        _service.clearCache();
        tournament(Tournament.Stage.FINISHED, LONG_AGO);
        page = _service.page("cup");
        assertEquals(true, page.get("decks"));
        assertEquals("t11", row(page, "Leia").get("deck"));
        assertFalse("without a stored deck", row(page, "Han").containsKey("deck"));

        // Before the deck finder has read it
        _service.clearCache();
        tournament(Tournament.Stage.FINISHED, System.currentTimeMillis() - 1000);
        page = _service.page("cup");
        assertEquals(false, page.get("decks"));
        assertEquals("Leia", row(page, "Leia").get("plainDeck"));
    }

    @Test
    public void NothingIsToldThatIsNotPublic() {
        tournament(Tournament.Stage.FINISHED, LONG_AGO);
        String all = JSON.toJSONString(_service.page("cup")).toLowerCase();
        for (String secret : List.of("recording", "replay", "playerid", "winnerid", "loserid", "\"ip"))
            assertFalse(secret + " in " + all, all.contains(secret));
        assertFalse("901 in " + all, publishedNumber(all, "901"));
        assertFalse("a timestamp may contain those digits", publishedNumber("{\"start\":1789970799016,\"at\":1789970804016}", "901"));
        assertTrue("the private game id as its own value", publishedNumber("{\"game\":901}", "901"));
    }

    /** True when the digits stand as their own number, not as part of a longer timestamp. */
    private static boolean publishedNumber(String json, String number) {
        return Pattern.compile("(^|[^0-9])" + Pattern.quote(number) + "([^0-9]|$)").matcher(json).find();
    }

    @Test
    public void TheGameKnowsBestWhoHasWon() {
        tournament(Tournament.Stage.FINISHED, LONG_AGO);
        when(_dao.matches("cup")).thenReturn(List.of(new Match(1, 1, "Leia", "Luke", "Luke")));
        Map<String, Object> page = _service.page("cup");
        assertEquals("Leia", rows(page, "games").get(0).get("winner"));
        assertEquals(1, row(page, "Leia").get("won"));
        assertEquals(0, row(page, "Luke").get("won"));
    }

    @Test
    public void AnUnknownEventIsNone() {
        assertNull(_service.page(null));
        assertNull(_service.page(" "));
        assertNull(_service.page("no-such"));
        assertNull(_service.page("league-no-such"));
        assertNull(_service.page("x".repeat(300)));
    }

    @Test
    public void AnAnswerIsKeptForAWhile() {
        tournament(Tournament.Stage.FINISHED, LONG_AGO);
        assertSame(_service.page("cup"), _service.page("cup"));
        verify(_dao, times(1)).matches("cup");
    }

    @Test
    public void APrivateTournamentIsNotTold() {
        PlayerConstructedTournament secret = mock(PlayerConstructedTournament.class);
        when(secret.isPrivateEvent()).thenReturn(true);
        when(_running.getTournamentInMemory("ptq-1")).thenReturn(secret);
        assertNull(_service.page("ptq-1"));
        assertNull(_service.made("ptq-1"));
        verify(secret, never()).getResult(any());
    }

    @Test
    public void AFinishedPlayerMadeTournamentHasTheNamesOfToday() {
        when(_players.getPlayer(41)).thenReturn(new Player(41, "LeiaNow", "x", "u", null, null, null, null));
        when(_made.result("ptq-2")).thenReturn("{\"v\":100,\"id\":\"ptq-2\",\"name\":\"Friday\",\"format\":\"open\",\"over\":true,\"started\":5,\"finished\":9,\"round\":1,"
                + "\"standings\":[{\"player\":\"41\",\"standing\":1,\"points\":1,\"gamesPlayed\":1,\"differential\":12},{\"player\":\"42\",\"standing\":2,\"points\":0,\"gamesPlayed\":1}],"
                + "\"games\":[{\"round\":1,\"dark\":\"41\",\"light\":\"42\",\"winner\":\"41\",\"winReason\":\"Opponent ran out of time\",\"finished\":8}]}");
        Map<String, Object> page = _service.page("ptq-2");
        assertEquals("made", page.get("kind"));
        assertEquals(false, page.get("decks"));
        assertEquals("LeiaNow", rows(page, "games").get(0).get("winner"));
        assertEquals("Former player 1 ran out of time.", rows(page, "games").get(0).get("why"));
        assertEquals(12, row(page, "LeiaNow").get("differential"));
        assertEquals(1, row(page, "Former player 1").get("lost"));
    }

    @Test
    public void AStateOfARunningTournamentIsNoResult() {
        assertNull(MadeEventResult.fromJson("{\"v\":1,\"name\":\"x\"}", id -> null));
        assertNull(MadeEventResult.fromJson("no JSON", id -> null));
    }

    @Test
    public void ALeagueHasItsGamesUnderItsSeries() throws Exception {
        League league = new League(mock(SwccgCardBlueprintLibrary.class), 0, "Spring", "abc", TestLeagueData.class.getName(), "20260301:20260307:open;20260308:20260314:open", 1, true, false, true, false, null, 300, 50, null, 20260301, 20260314);
        when(_leagues.getLeagueByTypeIncludingFinished("abc")).thenReturn(league);
        when(_leagues.getLeagueStandings(league)).thenReturn(List.of(new PlayerStanding("Leia", 5, 3), new PlayerStanding("Luke", 4, 2)));
        long second = EventDates.startOfDayMillis(EventDates.fromDateInt(20260309));
        when(_dao.leagueGames("abc")).thenReturn(List.of(new Game(7, "Leia", "Luke", 1, 2, "Depleted opponent's Life Force", "Dark", second, second + 9)));
        when(_leagueMatches.getLeagueMatches("abc")).thenReturn(List.of(new LeagueMatchResult("Serie 2", "Leia", "Luke", "Dark", "Light"), new LeagueMatchResult("Serie 1", "Luke", "Leia", null, null)));
        Map<String, Object> page = _service.page("league-abc");
        assertEquals("league", page.get("kind"));
        assertEquals(true, page.get("over"));
        assertEquals("decks of a league are not public", false, page.get("decks"));
        assertEquals(1, row(page, "Leia").get("won"));
        assertEquals(2, row(page, "Leia").get("lost"));
        List<Map<String, Object>> games = rows(page, "games");
        assertEquals("the one that is also in the history counts once", 2, games.size());
        assertEquals("Serie 2", games.get(0).get("round"));
        assertEquals("Luke had no Life Force left.", games.get(0).get("why"));
        assertEquals("Serie 1", games.get(1).get("round"));
        assertEquals("Luke", games.get(1).get("winner"));
        assertNull("not known", games.get(1).get("why"));
        assertEquals(false, games.get(1).get("sides"));
    }
}
