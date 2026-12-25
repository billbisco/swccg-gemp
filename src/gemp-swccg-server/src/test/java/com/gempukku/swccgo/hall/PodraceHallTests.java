package com.gempukku.swccgo.hall;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.podrace.PodraceTableView;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Starting a Podrace from the Hall. */
public class PodraceHallTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();

    @Test
    public void aRaceIsAGameAgainstTheChosenRacer() throws Exception {
        Player player = _server.member(7, "Racer");
        String gameId = _server.hallServer.createPodrace(player, "anakin", "sebulba", true, false);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        assertEquals("podrace", game.getFormat().getCode());
        assertFalse(game.isPrivate());
        assertTrue(AiRegistry.isAi(gameId, "~Sebulba"));
        assertEquals(PodraceTable.LONG_RACE, game.getPodraceTable().getTarget());
        assertFalse(game.getPodraceTable().getRacer("Racer").isAi());
        assertTrue(game.getPodraceTable().getRacer("~Sebulba").isAi());
        JSONObject info = JSON.parseObject(game.getPodraceInfo());
        assertEquals("anakin", info.getString("youId"));
        assertEquals("sebulba", info.getString("opponentId"));
        assertEquals(12, info.getJSONArray("course").size());

        Map<String, Object> mine = PodraceTableView.build(game, "Racer");
        assertEquals("racer", mine.get("role"));
        assertNotNull(mine.get("decision"), "the race waits for the player");
        Map<String, Object> watched = PodraceTableView.build(game, "Somebody");
        assertEquals("spectator", watched.get("role"));
        assertNull(watched.get("decision"));
    }

    @Test
    public void aRandomOpponentIsNeverYourOwnRacer() throws Exception {
        Set<String> met = new HashSet<>();
        for (int i = 0; i < 12; i++) {
            Player player = _server.member(100 + i, "Racer" + i);
            String gameId = _server.hallServer.createPodrace(player, "ben", i % 2 == 0 ? "random" : null, false, true);
            SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
            assertTrue(game.isPrivate());
            assertEquals(PodraceTable.BOONTA_EVE, game.getPodraceTable().getTarget());
            for (SwccgGameParticipant participant : game.getPlayersPlaying())
                met.add(participant.getPlayerId());
        }
        assertFalse(met.contains("~Ben_Quadinaros"));
    }

    @Test
    public void wrongChoicesAreRefused() {
        Player player = _server.member(8, "Racer");
        assertThrows(HallException.class, () -> _server.hallServer.createPodrace(player, "watto", "sebulba", false, false));
        assertThrows(HallException.class, () -> _server.hallServer.createPodrace(player, null, "sebulba", false, false));
        assertThrows(HallException.class, () -> _server.hallServer.createPodrace(player, "ben", "watto", false, false));
        assertThrows(HallException.class, () -> _server.hallServer.createPodrace(player, "ben", "ben", false, false));
    }
}
