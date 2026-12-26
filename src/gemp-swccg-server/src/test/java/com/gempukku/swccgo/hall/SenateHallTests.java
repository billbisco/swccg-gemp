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
import com.gempukku.swccgo.logic.senate.SenateTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.senate.SenateTableView;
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

/** Starting a Senate debate from the Hall. */
public class SenateHallTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();

    @Test
    public void aDebateIsAGameAgainstTheChosenLeader() throws Exception {
        Player player = _server.member(7, "Delegate");
        String gameId = _server.hallServer.createSenateDebate(player, "amidala", "lottdod", false, true, false);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        assertEquals("senate", game.getFormat().getCode());
        assertFalse(game.isPrivate());
        assertTrue(AiRegistry.isAi(gameId, "~Lott_Dod"));
        assertEquals(3, game.getSenateTable().getTarget());
        JSONObject info = JSON.parseObject(game.getSenateInfo());
        assertEquals("amidala", info.getString("youId"));
        assertEquals("lottdod", info.getString("opponentId"));
        Map<String, Object> mine = SenateTableView.build(game, "Delegate");
        assertEquals("player", mine.get("role"));
        assertNotNull(mine.get("decision"), "the debate waits for the player");
        Map<String, Object> watched = SenateTableView.build(game, "Somebody");
        assertEquals("spectator", watched.get("role"));
        assertNull(watched.get("decision"));
    }

    @Test
    public void aRandomOpponentIsAlwaysOfTheOtherSide() throws Exception {
        Set<String> met = new HashSet<>();
        for (int i = 0; i < 12; i++) {
            Player player = _server.member(100 + i, "Delegate" + i);
            String gameId = _server.hallServer.createSenateDebate(player, "orn", i % 2 == 0 ? "random" : null, true, true, true);
            SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
            assertTrue(game.isPrivate());
            assertEquals(SenateTable.QUICK_MATCH, game.getSenateTable().getTarget());
            for (SwccgGameParticipant participant : game.getPlayersPlaying())
                if (participant.getPlayerId().startsWith("~"))
                    met.add(participant.getPlayerId());
        }
        assertTrue(Set.of("~Queen_Amidala", "~Senator_Palpatine", "~Chancellor_Valorum", "~Yarua", "~Horox_Ryyder").containsAll(met), met.toString());
    }

    @Test
    public void wrongChoicesAreRefused() {
        Player player = _server.member(8, "Delegate");
        for (String[] choice : new String[][]{{"jarjar", "orn"}, {null, "orn"}, {"amidala", "jarjar"}, {"amidala", "amidala"}, {"amidala", "yarua"}})
            assertThrows(HallException.class, () -> _server.hallServer.createSenateDebate(player, choice[0], choice[1], false, true, false));
    }

    @Test
    public void aDebateForCreditsAsksForTheBetAndSettlesItOnce() throws Exception {
        Player player = _server.member(9, "Delegate");
        CollectionsManager collections = _server.collections;
        holds(player, 60);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        String gameId = _server.hallServer.createSenateDebate(player, "amidala", "lottdod", false, false, false);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        JSONObject view = JSON.parseObject(JSON.toJSONString(SenateTableView.build(game, "Delegate")));
        assertEquals("bet", view.getJSONObject("decision").getString("ask"));
        Stakes stakes = game.getSenateTable().getStakes();
        stakes.setBet(25);
        // leaving costs the bet
        game.getSwccgGame().playerLost("Delegate", GameEndReason.LOSS__CONCEDED);
        verify(collections).removeCurrencyFromPlayerCollection("Senate Politics loss", player, CollectionType.MY_CARDS, 25);
        verify(collections, never()).addCurrencyToPlayerCollection(anyBoolean(), any(), any(Player.class), any(), anyInt());
    }

    private void holds(Player player, int credits) {
        CardCollection collection = mock(CardCollection.class);
        when(collection.getCurrency()).thenReturn(credits);
        when(_server.collections.getPlayerCollection(player, CollectionType.MY_CARDS.getCode())).thenReturn(collection);
    }
}
