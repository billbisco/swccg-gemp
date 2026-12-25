package com.gempukku.swccgo.hall;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.lightsaber.Duelists;
import com.gempukku.swccgo.lightsaber.LightsaberTableView;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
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

/** Starting a Lightsaber Combat Dueling match from the Hall. */
public class LightsaberHallTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();

    @Test
    public void aMatchIsAGameAgainstTheChosenDuelist() throws Exception {
        Player player = _server.member(7, "Duelist");
        String gameId = _server.hallServer.createLightsaberCombat(player, "luke", "vader", false, true, false);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        assertEquals("lightsaber", game.getFormat().getCode());
        assertFalse(game.isPrivate());
        assertTrue(AiRegistry.isAi(gameId, "~Lord_Vader"));
        assertEquals(3, game.getLightsaberTable().getTarget());
        assertFalse(game.getLightsaberTable().getDuelist("Duelist").isAi());
        assertTrue(game.getLightsaberTable().getDuelist("~Lord_Vader").isAi());
        JSONObject info = JSON.parseObject(game.getLightsaberInfo());
        assertEquals("luke", info.getString("youId"));
        assertEquals("vader", info.getString("opponentId"));
        assertEquals(Duelists.get().getSites().size(), info.getJSONArray("sites").size());

        Map<String, Object> mine = LightsaberTableView.build(game, "Duelist");
        assertEquals("duelist", mine.get("role"));
        assertNotNull(mine.get("decision"), "the match waits for the player");
        Map<String, Object> watched = LightsaberTableView.build(game, "Somebody");
        assertEquals("spectator", watched.get("role"));
        assertNull(watched.get("decision"));
    }

    @Test
    public void aRandomOpponentIsAlwaysOfTheOtherSide() throws Exception {
        Set<String> met = new HashSet<>();
        for (int i = 0; i < 12; i++) {
            Player player = _server.member(100 + i, "Duelist" + i);
            String gameId = _server.hallServer.createLightsaberCombat(player, "mara", i % 2 == 0 ? "random" : null, true, true, true);
            SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
            assertTrue(game.isPrivate());
            assertEquals(LightsaberTable.QUICK_MATCH, game.getLightsaberTable().getTarget());
            for (SwccgGameParticipant participant : game.getPlayersPlaying())
                if (participant.getPlayerId().startsWith("~"))
                    met.add(participant.getPlayerId());
        }
        assertTrue(Set.of("~Luke_Skywalker", "~Ben_Kenobi", "~QuiGon_Jinn", "~Mace_Windu", "~Yoda").containsAll(met), met.toString());
    }

    @Test
    public void theTwoWithoutALightsaberFightToo() throws Exception {
        String gameId = _server.hallServer.createLightsaberCombat(_server.member(11, "Duelist"), "yoda", "sidious", true, true, false);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        assertTrue(AiRegistry.isAi(gameId, "~Darth_Sidious"));
        assertNull(game.getLightsaberTable().getDuelist("Duelist").getLightsaberBlueprintId());
        assertNotNull(LightsaberTableView.build(game, "Duelist").get("decision"), "the match waits for the player");
    }

    @Test
    public void wrongChoicesAreRefused() {
        Player player = _server.member(8, "Duelist");
        assertThrows(HallException.class, () -> _server.hallServer.createLightsaberCombat(player, "jarjar", "vader", false, true, false));
        assertThrows(HallException.class, () -> _server.hallServer.createLightsaberCombat(player, null, "vader", false, true, false));
        assertThrows(HallException.class, () -> _server.hallServer.createLightsaberCombat(player, "luke", "jarjar", false, true, false));
        assertThrows(HallException.class, () -> _server.hallServer.createLightsaberCombat(player, "luke", "luke", false, true, false));
        assertThrows(HallException.class, () -> _server.hallServer.createLightsaberCombat(player, "luke", "ben", false, true, false), "always Light against Dark");
    }

    @Test
    public void aMatchForCreditsAsksForTheBetAndSettlesItOnce() throws Exception {
        Player player = _server.member(9, "Duelist");
        CollectionsManager collections = _server.collections;
        holds(player, 60);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        String gameId = _server.hallServer.createLightsaberCombat(player, "luke", "vader", false, false, false);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        JSONObject view = JSON.parseObject(JSON.toJSONString(LightsaberTableView.build(game, "Duelist")));
        assertEquals("bet", view.getJSONObject("decision").getString("ask"));
        assertEquals(60, view.getJSONObject("stakes").getIntValue("balance"));
        assertNull(((Map<?, ?>) LightsaberTableView.build(game, "Somebody").get("stakes")).get("balance"), "only the player sees the credits");

        Stakes stakes = game.getLightsaberTable().getStakes();
        stakes.setBet(25);
        // leaving costs the bet
        game.getSwccgGame().playerLost("Duelist", GameEndReason.LOSS__CONCEDED);
        verify(collections).removeCurrencyFromPlayerCollection("Lightsaber combat loss", player, CollectionType.MY_CARDS, 25);
        stakes.gameFinished("Duelist", "", Map.of(), "", "");
        verify(collections, never()).addCurrencyToPlayerCollection(anyBoolean(), any(), any(Player.class), any(), anyInt());
    }

    @Test
    public void withoutCreditsThereIsOnlyForFun() throws Exception {
        Player player = _server.member(10, "Duelist");
        holds(player, 0);
        assertThrows(HallException.class, () -> _server.hallServer.createLightsaberCombat(player, "luke", "vader", false, false, false));
        String gameId = _server.hallServer.createLightsaberCombat(player, "luke", "vader", false, true, false);
        Map<String, Object> view = LightsaberTableView.build(_server.swccgoServer.getGameById(gameId), "Duelist");
        assertEquals(Map.of("forFun", true), view.get("stakes"));
        assertFalse("bet".equals(((Map<?, ?>) view.get("decision")).get("ask")), "nothing to bet");
    }

    private void holds(Player player, int credits) {
        CardCollection collection = mock(CardCollection.class);
        when(collection.getCurrency()).thenReturn(credits);
        when(_server.collections.getPlayerCollection(player, CollectionType.MY_CARDS.getCode())).thenReturn(collection);
    }
}
