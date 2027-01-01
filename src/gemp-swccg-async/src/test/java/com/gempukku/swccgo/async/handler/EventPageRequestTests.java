package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.db.LeagueMatchDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.PlayerTournamentDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.draft2.SoloDraftDefinitions;
import com.gempukku.swccgo.events.EventHistoryService;
import com.gempukku.swccgo.events.EventPageDAO;
import com.gempukku.swccgo.events.EventPageService;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.league.LeagueService;
import com.gempukku.swccgo.tournament.PlayerConstructedTournament;
import com.gempukku.swccgo.tournament.Tournament;
import com.gempukku.swccgo.tournament.TournamentDAO;
import com.gempukku.swccgo.tournament.TournamentInfo;
import com.gempukku.swccgo.tournament.TournamentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** GET /eventHistory/event as a visitor without an account asks for it. */
public class EventPageRequestTests {
    private final TournamentDAO tournaments = mock(TournamentDAO.class);
    private final TournamentService running = mock(TournamentService.class);
    private final EventPageDAO dao = mock(EventPageDAO.class);
    private EventPageService pages;
    private GuestHandlerFixture f;

    @BeforeEach
    public void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        pages = new EventPageService(tournaments, running, mock(LeagueService.class), mock(LeagueMatchDAO.class), mock(SoloDraftDefinitions.class), mock(SwccgoFormatLibrary.class), dao,
                mock(PlayerTournamentDAO.class), f.playerDao);
        f.context.put(EventPageService.class, pages);
        f.context.put(EventHistoryService.class, mock(EventHistoryService.class));
        when(dao.entrants("cup")).thenReturn(List.of(new EventPageDAO.Entrant(11, "Leia", false, true), new EventPageDAO.Entrant(12, "Luke", false, true)));
        when(dao.matches("cup")).thenReturn(List.of(new EventPageDAO.Match(1, 1, "Leia", "Luke", "Leia")));
        when(dao.tournamentGames(any(), anyLong(), anyLong())).thenReturn(List.of(new EventPageDAO.Game(98765, "Leia", "Luke", 43210, 43211, "Opponent conceded", "Dark", 2000, 3000)));
    }

    private void stage(Tournament.Stage stage) {
        when(tournaments.getTournamentById("cup")).thenReturn(new TournamentInfo("cup", null, "The Cup", "open", new CollectionType("default", "All cards"), stage, "swiss", "none", 1, 1000));
        pages.clearCache();
    }

    private RecordingResponseWriter ask(String uri, String query) throws Exception {
        RecordingResponseWriter rw = new RecordingResponseWriter();
        new EventHistoryRequestHandler(f.context).handleRequest(uri, Requests.get("/gemp-swccg-server/eventHistory" + uri + query, null), f.context, rw, "203.0.113.9");
        return rw;
    }

    private int refused(String uri, String query) {
        return assertThrows(HttpProcessingException.class, () -> ask(uri, query)).getStatus();
    }

    @Test
    public void AVisitorSeesAFinishedTournament() throws Exception {
        stage(Tournament.Stage.FINISHED);
        String body = ask("/event", "?id=cup").body;
        assertEquals("The Cup", JSON.parseObject(body).getString("name"));
        assertEquals("Luke conceded.", JSON.parseObject(body).getJSONArray("games").getJSONObject(0).getString("why"));
        assertTrue(body.contains("\"t11\""), body);
        for (String secret : List.of("98765", "43210", "43211", "203.0.113.9", "ecording"))
            assertFalse(body.contains(secret), secret + " in " + body);
    }

    @Test
    public void ItNamesNoDeckWhileTheTournamentIsPlayed() throws Exception {
        stage(Tournament.Stage.PLAYING_GAMES);
        String body = ask("/event", "?id=cup").body;
        assertFalse(body.contains("\"deck\"") || body.contains("plainDeck") || body.contains("t11"), body);
    }

    @Test
    public void AnUnknownAndAPrivateOneAreTheSame() {
        PlayerConstructedTournament secret = mock(PlayerConstructedTournament.class);
        when(secret.isPrivateEvent()).thenReturn(true);
        when(running.getTournamentInMemory("ptq-1")).thenReturn(secret);
        assertEquals(404, refused("/event", "?id=ptq-1"));
        assertEquals(404, refused("/event", "?id=ptq-2"));
        assertEquals(404, refused("/event", ""));
    }

    @Test
    public void TheListsStillNeedASignIn() {
        assertEquals(401, refused("/months", "?kind=tournament"));
        assertEquals(401, refused("", "?month=2026-03&kind=tournament"));
    }
}
