package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.db.BigGameDAO;
import com.gempukku.swccgo.game.GameHistoryService;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** GET /gameHistory/big: a player's games for more than two players (docs/multiplayer.md). */
public class BigGameHistoryRequestTests {
    @Test
    public void ThePageGetsPlacesAndOnlyThePlayersOwnReplay() throws Exception {
        //test1: places count teams, the players are in the order of finish, and other people's replays are not given away
        GuestHandlerFixture f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        String cookie = f.member("Bill");
        GameHistoryService history = mock(GameHistoryService.class);
        f.context.put(GameHistoryService.class, history);
        when(history.getBigGameCount(any())).thenReturn(31);
        when(history.getBigGames(any(), eq(5), eq(10))).thenAnswer(i -> {
            int bill = i.<com.gempukku.swccgo.game.Player>getArgument(0).getId();
            return List.of(new BigGameDAO.Game("g", "2v2", "Open", "Casual", new Date(1000), new Date(9000), null, List.of(
                    new BigGameDAO.Seat(0, "Bill", bill, 0, 2, "Dark", "Mine", false, "Conceded", "own"),
                    new BigGameDAO.Seat(1, "Leia", bill + 1, 1, 1, "Light", "Hers", false, null, "secret"),
                    new BigGameDAO.Seat(2, "~OzzelBot", null, 0, 2, "Dark", null, true, "Conceded", null),
                    new BigGameDAO.Seat(3, "Han", bill + 2, 1, 1, "Light", null, false, null, "secret"))));
        });
        var writer = new RecordingResponseWriter();
        new GameHistoryRequestHandler(f.context).handleRequest("/big",
                Requests.get("/gemp-swccg-server/gameHistory/big?start=5&count=10", cookie), f.context, writer, null);
        JSONObject shown = JSON.parseObject(writer.body);
        assertEquals("Bill", shown.getString("playerId"));
        assertEquals(31, shown.getIntValue("total"));
        JSONObject game = shown.getJSONArray("games").getJSONObject(0);
        assertEquals(2, game.getIntValue("place"));
        assertEquals(2, game.getIntValue("places"));
        assertEquals("own", game.getString("recordingId"));
        assertEquals("Leia", game.getJSONArray("players").getJSONObject(0).getString("name"));
        assertFalse(writer.body.contains("secret"));
        assertFalse(writer.body.contains("Hers"));
    }
}
