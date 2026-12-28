package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.events.EventPageDAO;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.lrevent.LeagueKind;
import com.gempukku.swccgo.lrevent.LegSettings;
import com.gempukku.swccgo.lrevent.LongRunningEventService;
import com.gempukku.swccgo.lrevent.MemoryLongRunningEventRepository;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

/** A finished league game has the replays of both players in the event's games by itself, and anybody can open them. */
public class LeagueReplayLinksTests {
    private static final int LEIA = 41, LUKE = 42;
    private final LongRunningEventService events = new LongRunningEventService(new MemoryLongRunningEventRepository());
    private final GameHistoryService history = mock(GameHistoryService.class);
    private final EventPageDAO games = mock(EventPageDAO.class);
    private final GameRecorder recorder = mock(GameRecorder.class);
    private GuestHandlerFixture f;
    private int event, game;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        f.context.put(LongRunningEventService.class, events);
        f.context.put(GameHistoryService.class, history);
        f.context.put(EventPageDAO.class, games);
        f.context.put(GameRecorder.class, recorder);
        when(f.playerDao.getPlayer(LEIA)).thenReturn(new Player(LEIA, "Leia", "x", "u", null, null, null, null));
        when(f.playerDao.getPlayer(LUKE)).thenReturn(new Player(LUKE, "Luke", "x", "u", null, null, null, null));
        event = events.createEvent("Challenger League", "", "[\"TD\"]", LeagueKind.CHALLENGER);
        long week = 7 * 24 * 3_600_000L;
        int leg = events.addLeg(event, 1, "premiere_cc_m", LegSettings.DEFAULT.toJson(), 0L, 4 * week - 1);
        game = events.addPublishedPairing(event, leg, events.addParticipant(event, LEIA, null), events.addParticipant(event, LUKE, null), 0L, week - 1);
    }

    /** The game in the public games of the event, for somebody who is not signed in. */
    private JsonObject row() throws Exception {
        var writer = new RecordingResponseWriter();
        new LongRunningEventRequestHandler(f.context).handleRequest("/" + event, Requests.get("/gemp-swccg-server/lr-event/" + event, null), f.context, writer, null);
        return JsonParser.parseString(writer.body).getAsJsonObject().getAsJsonArray("games").get(0).getAsJsonObject();
    }

    private String replay(String id) throws Exception {
        var writer = new RecordingResponseWriter();
        new ReplayRequestHandler(f.context).handleRequest("/" + id, Requests.get("/gemp-swccg-server/replay/" + id, null), f.context, writer, null);
        return writer.body;
    }

    @Test
    public void AFinishedGameHasBothReplaysWithoutADirector() throws Exception {
        assertEquals("", row().get("aReplay").getAsString());
        when(games.gamesById(any())).thenReturn(List.of(new EventPageDAO.LeagueGame(new EventPageDAO.Game(9001, "Luke", "Leia", LUKE, LEIA, "Opponent conceded", "Dark", 1000, 2000), "lukesview", "leiasview")));
        events.recordFinishedGame(game, LUKE, LEIA, "9001");
        assertEquals("PLAYED", row().get("state").getAsString());
        assertEquals("~game$leiasview", row().get("aReplay").getAsString());
        assertEquals("~game$lukesview", row().get("bReplay").getAsString());
        assertEquals("Leia conceded.", row().get("how").getAsString());
        assertEquals(2000, row().get("playedAt").getAsLong());
        // A director gives it to the other one: how it was won is not true any more, and the reason is there
        events.recordResult(game, events.participants(event).get(0).id(), com.gempukku.swccgo.lrevent.PairingState.PLAYED, com.gempukku.swccgo.lrevent.RecordedBy.TD, "TD", "A wrong deck");
        assertFalse(row().has("how"));
        assertEquals("A wrong deck", row().getAsJsonObject("lastChange").get("reason").getAsString());
    }

    @Test
    public void AnybodyCanOpenTheLinkAlsoWhenTheDollarIsWrittenAsACode() throws Exception {
        when(recorder.getRecordedGame(eq("41"), eq("leiasview"), isNull(), isNull(), eq(false))).thenAnswer(call -> new ByteArrayInputStream("the game".getBytes()));
        when(recorder.getRecordedGame(eq("Leia Organa"), eq("old"), isNull(), isNull(), eq(false))).thenAnswer(call -> new ByteArrayInputStream("an old game".getBytes()));
        when(recorder.getRecordedGame(eq("~game"), eq("leiasview"), isNull(), isNull(), eq(false))).thenAnswer(call -> new ByteArrayInputStream("the public view".getBytes()));
        when(recorder.getRecordedGame(eq("~game"), eq("leiasview"), eq("Leia"), isNull(), eq(false))).thenAnswer(call -> new ByteArrayInputStream("Leia's view".getBytes()));
        assertEquals("the game", replay("41$leiasview"));
        assertEquals("the game", replay("41%24leiasview"));
        assertEquals("an old game", replay("Leia%20Organa$old"));
        assertEquals("the public view", replay("~game$leiasview"));
        var writer = new RecordingResponseWriter();
        new ReplayRequestHandler(f.context).handleRequest("/~game$leiasview", Requests.get("/gemp-swccg-server/replay/~game$leiasview?view=Leia", null), f.context, writer, null);
        assertEquals("Leia's view", writer.body);
    }

    @Test
    public void TheRulesOfARecordedGameAndNoneForAnOldOne() throws Exception {
        when(recorder.getRecordedRules(eq("41"), eq("leiasview"), isNull(), isNull(), eq(false))).thenReturn("{\"format\":\"Open\",\"options\":{}}");
        when(recorder.getRecordedRules(eq("41"), eq("old"), isNull(), isNull(), eq(false))).thenReturn("");
        when(recorder.getRecordedRules(eq("41"), eq("gone"), isNull(), isNull(), eq(false))).thenThrow(new java.io.FileNotFoundException());
        assertEquals("Open", JsonParser.parseString(replay("41%24leiasview/rules")).getAsJsonObject().get("format").getAsString());
        assertEquals("{}", replay("41$old/rules"));
        assertEquals(404, assertThrows(HttpProcessingException.class, () -> replay("41$gone/rules")).getStatus());
    }

    @Test
    public void ALinkCanNotLeaveTheFolderOfTheReplays() {
        for (String id : new String[]{"41", "%2E%2E%24x", "..$x", "%2Fetc$x", "a%5Cb$x", "41$x%00", "41$%zz", "1$2$3", "../x$y/rules", "41$a/b/rules", "/rules"})
            assertEquals(404, assertThrows(HttpProcessingException.class, () -> replay(id), id).getStatus(), id);
        verifyNoInteractions(recorder);
    }
}
