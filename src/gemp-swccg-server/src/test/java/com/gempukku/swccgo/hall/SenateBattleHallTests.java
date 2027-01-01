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
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.senatebattle.PrintedRules;
import com.gempukku.swccgo.senatebattle.SenateBattleView;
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

/** Starting a game of Senate Politics from the Hall. */
public class SenateBattleHallTests {
    private final PlayNowTestServer _server = new PlayNowTestServer();

    @Test
    public void aBattleIsAGameAgainstTheChosenLeader() throws Exception {
        Player player = _server.member(7, "Delegate");
        String gameId = _server.hallServer.createSenateBattle(player, "amidala", "lottdod", false, true, false);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        assertEquals("senatebattle", game.getFormat().getCode());
        assertFalse(game.isPrivate());
        assertTrue(AiRegistry.isAi(gameId, "~Lott_Dod"));
        assertEquals(4, game.getSenateBattleTable().getTarget());
        assertNull(game.getSenateTable(), "not the first version");
        assertTrue(game.getSenateBattleTable().getPool().size() >= 3);
        JSONObject info = JSON.parseObject(game.getSenateBattleInfo());
        assertEquals("amidala", info.getString("youId"));
        assertEquals("lottdod", info.getString("opponentId"));
        Map<String, Object> mine = SenateBattleView.build(game, "Delegate");
        assertEquals("player", mine.get("role"));
        assertNotNull(mine.get("decision"), "the game waits for the player");
        Map<String, Object> watched = SenateBattleView.build(game, "Somebody");
        assertEquals("spectator", watched.get("role"));
        assertNull(watched.get("decision"));
    }

    @Test
    public void aRandomOpponentIsAlwaysOfTheOtherSide() throws Exception {
        Set<String> met = new HashSet<>();
        for (int i = 0; i < 12; i++) {
            Player player = _server.member(100 + i, "Delegate" + i);
            String gameId = _server.hallServer.createSenateBattle(player, "orn", i % 2 == 0 ? "random" : null, true, true, true);
            SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
            assertTrue(game.isPrivate());
            assertEquals(SenateBattleTable.QUICK_GAME, game.getSenateBattleTable().getTarget());
            for (SwccgGameParticipant participant : game.getPlayersPlaying())
                if (participant.getPlayerId().startsWith("~"))
                    met.add(participant.getPlayerId());
        }
        assertTrue(Set.of("~Queen_Amidala", "~Senator_Palpatine", "~Chancellor_Valorum", "~Yarua", "~Horox_Ryyder").containsAll(met), met.toString());
    }

    /** They are on trial: on the Test server, and only for fun. */
    @Test
    public void thePrintedRulesAreOnlyWhereTheyAreOpen() throws Exception {
        Player player = _server.member(11, "Delegate");
        try {
            PrintedRules.setForTests(false);
            assertThrows(HallException.class, () -> _server.hallServer.createSenateBattle(player, "amidala", "lottdod", false, true, false, false, true));
            PrintedRules.setForTests(true);
            assertThrows(HallException.class, () -> _server.hallServer.createSenateBattle(player, "amidala", "lottdod", false, false, false, false, true));
            String gameId = _server.hallServer.createSenateBattle(player, "amidala", "lottdod", false, true, false, false, true);
            Map<String, Object> view = SenateBattleView.build(_server.swccgoServer.getGameById(gameId), "Delegate");
            assertEquals(true, view.get("printed"));
            assertEquals("turn", ((Map<?, ?>) view.get("decision")).get("ask"), "nobody is asked to be for or against");
        } finally {
            PrintedRules.setForTests(null);
        }
    }

    @Test
    public void wrongChoicesAreRefused() {
        Player player = _server.member(8, "Delegate");
        for (String[] choice : new String[][]{{"jarjar", "orn"}, {null, "orn"}, {"amidala", "jarjar"}, {"amidala", "amidala"}, {"amidala", "yarua"}})
            assertThrows(HallException.class, () -> _server.hallServer.createSenateBattle(player, choice[0], choice[1], false, true, false));
    }

    @Test
    public void aGameForCreditsAsksForTheBetAndSettlesItOnce() throws Exception {
        Player player = _server.member(9, "Delegate");
        CollectionsManager collections = _server.collections;
        holds(player, 60);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        String gameId = _server.hallServer.createSenateBattle(player, "amidala", "lottdod", false, false, false);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        JSONObject view = JSON.parseObject(JSON.toJSONString(SenateBattleView.build(game, "Delegate")));
        assertEquals("bet", view.getJSONObject("decision").getString("ask"));
        Stakes stakes = game.getSenateBattleTable().getStakes();
        stakes.setBet(25);
        // leaving costs the bet
        game.getSwccgGame().playerLost("Delegate", GameEndReason.LOSS__CONCEDED);
        verify(collections).removeCurrencyFromPlayerCollection("Senate Politics loss", player, CollectionType.MY_CARDS, 25);
        verify(collections, never()).addCurrencyToPlayerCollection(anyBoolean(), any(), any(Player.class), any(), anyInt());
    }

    /** So many minutes pass, and the page of nobody has asked for news; then the cleaner comes. */
    private void nobodyThereFor(SwccgGameMediator game, int minutes) throws Exception {
        java.lang.reflect.Field since = SwccgGameMediator.class.getDeclaredField("_onServerSince");
        since.setAccessible(true);
        since.setLong(game, System.currentTimeMillis() - minutes * 60_000L - 1_000);
        java.lang.reflect.Method cleaner = com.gempukku.swccgo.game.SwccgoServer.class.getDeclaredMethod("cleanup");
        cleaner.setAccessible(true);
        cleaner.invoke(_server.swccgoServer);
    }

    @Test
    public void whoeverIsAwayForFifteenMinutesLosesTheBet() throws Exception {
        Player player = _server.member(10, "Delegate");
        holds(player, 60);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        // as on Play: only mini-games close
        _server.swccgoServer.setCloseIdleBotGamesAfter(0);
        _server.swccgoServer.setCloseIdleMiniGamesAfter(15);
        SwccgGameMediator game = _server.swccgoServer.getGameById(_server.hallServer.createSenateBattle(player, "amidala", "lottdod", false, false, false));
        game.getSenateBattleTable().getStakes().setBet(25);
        nobodyThereFor(game, 14);
        assertFalse(game.getSwccgGame().isFinished());
        nobodyThereFor(game, 15);
        assertTrue(game.getSwccgGame().isFinished());
        assertEquals("~Lott_Dod", game.getSwccgGame().getWinner());
        verify(_server.collections).removeCurrencyFromPlayerCollection("Senate Politics loss", player, CollectionType.MY_CARDS, 25);
        // and only once
        nobodyThereFor(game, 16);
        verify(_server.collections).removeCurrencyFromPlayerCollection("Senate Politics loss", player, CollectionType.MY_CARDS, 25);
    }

    @Test
    public void aTutorialIsForFunAndShort() throws Exception {
        Player player = _server.member(11, "Delegate");
        SwccgGameMediator game = _server.swccgoServer.getGameById(_server.hallServer.createSenateBattle(player, "orn", "random", false, false, false, true));
        assertTrue(game.getSenateBattleTable().isTutorial());
        assertNull(game.getSenateBattleTable().getStakes());
        assertEquals(SenateBattleTable.QUICK_GAME, game.getSenateBattleTable().getTarget());
        Map<String, Object> view = SenateBattleView.build(game, "Delegate");
        assertEquals(true, view.get("tutorial"));
        assertEquals("position", ((Map<?, ?>) view.get("decision")).get("ask"));
    }

    private void holds(Player player, int credits) {
        CardCollection collection = mock(CardCollection.class);
        when(collection.getCurrency()).thenReturn(credits);
        when(_server.collections.getPlayerCollection(player, CollectionType.MY_CARDS.getCode())).thenReturn(collection);
    }
}
