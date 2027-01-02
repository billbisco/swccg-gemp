package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.bugreport.PlayerNotices;
import com.gempukku.swccgo.db.NoticeDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.guest.GuestIdentity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** /notices: thanks after a finished game, reading them, and the player's own replay. */
public class NoticeRequestTests {
    private final NoticeDAO _stored = mock(NoticeDAO.class);
    private final PlayerNotices _notices = new PlayerNotices(_stored);
    private GuestHandlerFixture _f;
    private NoticeRequestHandler _handler;
    private String _luke;

    @BeforeEach
    public void setUp() throws Exception {
        _f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        _f.context.put(PlayerNotices.class, _notices);
        _handler = new NoticeRequestHandler(_f.context);
        when(_stored.isAvailable()).thenReturn(true);
        when(_f.playerDao.getPlayer("luke")).thenReturn(new Player(12, "luke", "x", "u", null, null, null, null));
        _luke = "loggedUser=" + _f.loggedUsers.logUser("luke");
    }

    private RecordingResponseWriter ask(String path, String form, String cookie) throws Exception {
        RecordingResponseWriter writer = new RecordingResponseWriter();
        String url = "/gemp-swccg-server/notices" + path;
        try {
            _handler.handleRequest(path, form == null ? Requests.get(url, cookie) : Requests.post(url, form, cookie), _f.context, writer, "1.2.3.4");
        } catch (HttpProcessingException exp) {
            writer.status = exp.getStatus();
        }
        return writer;
    }

    @Test
    public void ThanksNeedAFinishedGameWithThePlayerAndCountOnce() throws Exception {
        assertEquals(404, ask("/thanks", "game=r1&player=13&words=sport", _luke).status);
        when(_stored.playedTogether(12, "r1", 13)).thenReturn(true);
        assertEquals(400, ask("/thanks", "game=r1&player=13&words=You+cheat", _luke).status);
        assertEquals(400, ask("/thanks", "game=r1&player=vader&words=sport", _luke).status);
        assertEquals(404, ask("/thanks", "player=13&words=sport", _luke).status);
        assertEquals(404, ask("/thanks", "game=r1&player=12&words=sport", _luke).status);
        assertEquals(401, ask("/thanks", "game=r1&player=13&words=sport", null).status);
        assertEquals(401, ask("/thanks", "game=r1&player=13&words=sport", GuestIdentity.COOKIE + "=" + GuestIdentity.newToken()).status);
        verify(_stored, never()).addThanks(anyInt(), anyInt(), any(), any(), any());
        when(_stored.addThanks(eq(12), eq(13), eq("r1"), eq("sport"), any())).thenReturn(true, false);
        assertEquals("{\"sent\":true}", ask("/thanks", "game=r1&player=13&words=sport", _luke).body);
        assertEquals(409, ask("/thanks", "game=r1&player=13&words=sport", _luke).status);
        when(_stored.isAvailable()).thenReturn(false);
        assertEquals(503, ask("/thanks", "game=r1&player=13&words=sport", _luke).status);
    }

    @Test
    public void AGiftSaysWhatItIs() throws Exception {
        when(_stored.to(eq(12), anyInt())).thenReturn(List.of(new NoticeDAO.Notice(2, new Date(6), "gift", "vader", "force mat-death-star", false), new NoticeDAO.Notice(1, new Date(5), "gift", "vader", "game no-such-thing", true)));
        assertEquals("{\"notices\":[{\"kind\":\"gift\",\"from\":\"vader\",\"words\":\"force\",\"gift\":{\"kind\":\"mat\",\"name\":\"Death Star\"},\"time\":6,\"new\":true},"
                + "{\"kind\":\"gift\",\"from\":\"vader\",\"words\":\"game\",\"time\":5,\"new\":false}]}", ask("", null, _luke).body.replace("{\"name\":\"Death Star\",\"kind\":\"mat\"}", "{\"kind\":\"mat\",\"name\":\"Death Star\"}"));
    }

    @Test
    public void TheHallHearsOfNewOnesWithoutAskingTheDatabaseEachTime() throws Exception {
        when(_stored.countUnseen(12)).thenReturn(0, 1, 0);
        assertEquals(0, _notices.unseen(12));
        assertEquals(0, _notices.unseen(12));
        verify(_stored, times(1)).countUnseen(12);
        when(_stored.playedTogether(13, "r2", 12)).thenReturn(true);
        when(_stored.addThanks(eq(13), eq(12), any(), any(), any())).thenReturn(true);
        _notices.thank(13, "r2", 12, "deck");
        assertEquals(1, _notices.unseen(12));
        when(_stored.to(eq(12), anyInt())).thenReturn(List.of(new NoticeDAO.Notice(1, new Date(5), "thanks", "vader", "deck", false)));
        assertEquals("{\"notices\":[{\"kind\":\"thanks\",\"from\":\"vader\",\"words\":\"deck\",\"time\":5,\"new\":true}]}", ask("", null, _luke).body);
        assertEquals(1, _notices.unseen(12));
        ask("/read", "read=true", _luke);
        verify(_stored).setSeen(12);
        assertEquals(0, _notices.unseen(12));
        when(_stored.countUnseen(14)).thenThrow(new RuntimeException("no database"));
        assertEquals(0, _notices.unseen(14));
    }

    @Test
    public void AfterAGameAPlayerGetsOnlyTheirOwnReplay() throws Exception {
        SwccgGameMediator game = mock(SwccgGameMediator.class);
        when(_f.swccgoServer.getGameById("t1")).thenReturn(game);
        when(game.getReplayIds()).thenReturn(List.of("13$other", "12$mine", "121$no"));
        assertEquals(404, ask("/after?gameId=t1", null, _luke).status, "a watcher");
        when(game.isPlayerPlaying("luke")).thenReturn(true);
        assertEquals("{\"replay\":\"12$mine\"}", ask("/after?gameId=t1", null, _luke).body);
        assertEquals(401, ask("/after?gameId=t1", null, null).status);
        assertEquals(404, ask("/after?gameId=gone", null, _luke).status);
        //test2: whom to thank for this game, by the player's own replay of it
        when(_stored.partners(eq(12), anyInt())).thenReturn(List.of(new NoticeDAO.Partner("mine", 13, "vader", "Open", new Date(9)), new NoticeDAO.Partner("older", 14, "han", "Open", new Date(8))));
        assertTrue(ask("/games?gameId=t1", null, _luke).body.contains("vader"));
        assertFalse(ask("/games?gameId=t1", null, _luke).body.contains("han"));
        assertTrue(ask("/games", null, _luke).body.contains("han"));
        //test3: a guest's replay is filed by the seat
        String guest = GuestIdentity.COOKIE + "=" + Requests.cookieValue(_f.guestStart(new GuestRequestHandler(_f.context), null, "1.2.3.4").headers.get("set-cookie"));
        SwccgGameMediator bots = _f.swccgoServer.getGameById("g1");
        when(bots.isPlayerPlaying("Light Side")).thenReturn(true);
        when(bots.getReplayIds()).thenReturn(List.of("~OzzelBot$b", "Light Side$g"));
        assertEquals("{\"replay\":\"Light Side$g\"}", ask("/after?gameId=g1", null, guest).body);
    }

    @Test
    public void AFixedReportIsNamedByTheStartOfItsWords() {
        when(_stored.addFixed(anyInt(), anyLong(), any(), any())).thenReturn(true);
        assertTrue(_notices.fixed(12, 7, "Luke Skywalker", " Too\n strong "));
        verify(_stored).addFixed(eq(12), eq(7L), eq("Luke Skywalker: Too strong"), any());
        _notices.fixed(12, 8, null, "x".repeat(2000));
        verify(_stored).addFixed(eq(12), eq(8L), eq("x".repeat(120) + "..."), any());
        when(_stored.isAvailable()).thenReturn(false);
        assertFalse(_notices.fixed(12, 9, null, "x"));
    }
}
