package com.gempukku.swccgo.hall;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.common.GameEndReason;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Starting a Podrace from the Hall. */
public class PodraceHallTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();

    @Test
    public void aRaceIsAGameAgainstTheChosenRacer() throws Exception {
        Player player = _server.member(7, "Racer");
        String gameId = _server.hallServer.createPodrace(player, "anakin", "sebulba", true, true, false);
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
            String gameId = _server.hallServer.createPodrace(player, "ben", i % 2 == 0 ? "random" : null, false, true, true);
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
        assertThrows(HallException.class, () -> _server.hallServer.createPodrace(player, "watto", "sebulba", false, true, false));
        assertThrows(HallException.class, () -> _server.hallServer.createPodrace(player, null, "sebulba", false, true, false));
        assertThrows(HallException.class, () -> _server.hallServer.createPodrace(player, "ben", "watto", false, true, false));
        assertThrows(HallException.class, () -> _server.hallServer.createPodrace(player, "ben", "ben", false, true, false));
    }

    @Test
    public void aRaceForCreditsAsksForTheBetAndSettlesItOnce() throws Exception {
        Player player = _server.member(9, "Racer");
        CollectionsManager collections = _server.collections;
        holds(player, 60);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        String gameId = _server.hallServer.createPodrace(player, "anakin", "sebulba", false, false, false);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        JSONObject view = JSON.parseObject(JSON.toJSONString(PodraceTableView.build(game, "Racer")));
        assertEquals("bet", view.getJSONObject("decision").getString("ask"));
        assertEquals(60, view.getJSONObject("stakes").getIntValue("balance"));
        assertNull(((Map<?, ?>) PodraceTableView.build(game, "Somebody").get("stakes")).get("balance"), "only the player sees the credits");

        Stakes stakes = game.getPodraceTable().getStakes();
        stakes.setBet(25);
        // leaving costs the bet
        game.getSwccgGame().playerLost("Racer", GameEndReason.LOSS__CONCEDED);
        verify(collections).removeCurrencyFromPlayerCollection("Podrace loss", player, CollectionType.MY_CARDS, 25);
        stakes.gameFinished("Racer", "", Map.of(), "", "");
        verify(collections, never()).addCurrencyToPlayerCollection(anyBoolean(), any(), any(Player.class), any(), anyInt());
    }

    @Test
    public void withoutCreditsThereIsOnlyForFun() throws Exception {
        Player player = _server.member(10, "Racer");
        holds(player, 0);
        assertThrows(HallException.class, () -> _server.hallServer.createPodrace(player, "anakin", "sebulba", false, false, false));
        String gameId = _server.hallServer.createPodrace(player, "anakin", "sebulba", false, true, false);
        Map<String, Object> view = PodraceTableView.build(_server.swccgoServer.getGameById(gameId), "Racer");
        assertEquals(Map.of("forFun", true), view.get("stakes"));
        assertNull(((Map<?, ?>) view.get("decision")).get("ask"), "nothing to bet");
    }

    private void holds(Player player, int credits) {
        CardCollection collection = mock(CardCollection.class);
        when(collection.getCurrency()).thenReturn(credits);
        when(_server.collections.getPlayerCollection(player, CollectionType.MY_CARDS.getCode())).thenReturn(collection);
    }
}
