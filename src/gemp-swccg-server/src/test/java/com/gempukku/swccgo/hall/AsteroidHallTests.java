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
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.asteroid.AsteroidView;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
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

/** Starting an Asteroid Dogfight from the Hall, and what each viewer sees of it. */
public class AsteroidHallTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private final PlayNowTestServer _server = new PlayNowTestServer();

    private SwccgGameMediator start(Player player, String ship, String opponent, boolean forFun, boolean isPrivate, boolean tutorial) throws Exception {
        return _server.swccgoServer.getGameById(_server.hallServer.createAsteroidDogfight(player, ship, opponent, forFun, isPrivate, tutorial));
    }

    private JSONObject view(SwccgGameMediator game, String viewer) {
        return JSON.parseObject(JSON.toJSONString(AsteroidView.build(game, viewer, LIBRARY), com.alibaba.fastjson.serializer.SerializerFeature.DisableCircularReferenceDetect));
    }

    @Test
    public void aDogfightIsAGameAgainstTheChosenShip() throws Exception {
        SwccgGameMediator game = start(_server.member(7, "Pilot"), "luke", "vader", true, false, false);
        assertEquals("asteroids", game.getFormat().getCode());
        assertFalse(game.isPrivate());
        assertTrue(AiRegistry.isAi(game.getGameId(), "~Darth_Vader"));
        assertNull(game.getSenateBattleTable());
        JSONObject mine = view(game, "Pilot");
        assertEquals("player", mine.getString("role"));
        assertEquals("luke", mine.getJSONArray("sides").getJSONObject(0).getString("id"), "the viewer's own ship stands on the left");
        assertEquals("vader", mine.getJSONArray("sides").getJSONObject(1).getString("id"));
    }

    @Test
    public void nobodySeesTheOtherHandOrCardsNobodyHasSeen() throws Exception {
        SwccgGameMediator game = start(_server.member(7, "Pilot"), "fett", "han", true, false, false);
        for (String viewer : List.of("Pilot", "Somebody")) {
            JSONObject view = view(game, viewer);
            boolean watching = !"Pilot".equals(viewer);
            assertEquals(watching ? "spectator" : "player", view.getString("role"));
            for (Object each : view.getJSONArray("sides")) {
                JSONObject side = (JSONObject) each;
                boolean own = side.getString("seat").equals(viewer);
                assertEquals(own, side.containsKey("hand"), side.getString("seat") + " seen by " + viewer);
                assertEquals(own, side.getBooleanValue("you"));
                for (Object card : side.getJSONArray("next")) {
                    JSONObject c = (JSONObject) card;
                    if (c.get("destiny") == null)
                        assertNull(c.get("title"), "a card that is not known has no name");
                    if (c.getBooleanValue("returned") && !own)
                        assertNull(c.get("title"), "a card put back from hand stays hidden");
                }
            }
            if (watching)
                assertNull(view.get("decision"));
            for (Object each : view.getJSONArray("events")) {
                JSONObject event = (JSONObject) each;
                if (("returned".equals(event.getString("type")) || "drawCard".equals(event.getString("type"))) && !event.getString("seat").equals(viewer))
                    assertNull(event.get("card"), "what another player puts back or draws: " + event);
            }
        }
    }

    @Test
    public void aRandomOpponentIsAlwaysOfTheOtherSide() throws Exception {
        Set<String> met = new HashSet<>();
        for (int i = 0; i < 14; i++) {
            SwccgGameMediator game = start(_server.member(100 + i, "Pilot" + i), "fett", i % 2 == 0 ? "random" : null, true, true, false);
            assertTrue(game.isPrivate());
            for (SwccgGameParticipant participant : game.getPlayersPlaying())
                if (participant.getPlayerId().startsWith("~"))
                    met.add(participant.getPlayerId());
        }
        assertTrue(Set.of("~Han_Solo", "~Lando_Calrissian", "~Dash_Rendar", "~Mirax_Terrik", "~Luke_Skywalker", "~Wedge_Antilles").containsAll(met), met.toString());
        assertTrue(met.size() > 1, met.toString());
    }

    @Test
    public void wrongChoicesAreRefused() {
        Player player = _server.member(8, "Pilot");
        for (String[] choice : new String[][]{{"jarjar", "fett"}, {null, "fett"}, {"han", "jarjar"}, {"han", "han"}, {"han", "luke"}})
            assertThrows(HallException.class, () -> _server.hallServer.createAsteroidDogfight(player, choice[0], choice[1], true, false, false));
    }

    @Test
    public void aGameForCreditsAsksForTheBetAndSettlesItOnce() throws Exception {
        Player player = _server.member(9, "Pilot");
        holds(player, 60);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        SwccgGameMediator game = start(player, "han", "fett", false, false, false);
        assertEquals("bet", view(game, "Pilot").getJSONObject("decision").getString("ask"));
        Stakes stakes = game.getAsteroidTable().getStakes();
        stakes.setBet(25);
        // leaving costs the bet
        game.getSwccgGame().playerLost("Pilot", GameEndReason.LOSS__CONCEDED);
        verify(_server.collections).removeCurrencyFromPlayerCollection("Asteroid Dogfight loss", player, CollectionType.MY_CARDS, 25);
        verify(_server.collections, never()).addCurrencyToPlayerCollection(anyBoolean(), any(), any(Player.class), any(), anyInt());
    }

    @Test
    public void whoeverIsAwayForFifteenMinutesLosesTheBet() throws Exception {
        Player player = _server.member(10, "Pilot");
        holds(player, 60);
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        // as on Play: only mini-games close
        _server.swccgoServer.setCloseIdleBotGamesAfter(0);
        _server.swccgoServer.setCloseIdleMiniGamesAfter(15);
        SwccgGameMediator game = start(player, "han", "fett", false, false, false);
        game.getAsteroidTable().getStakes().setBet(25);
        nobodyThereFor(game, 14);
        assertFalse(game.getSwccgGame().isFinished());
        nobodyThereFor(game, 16);
        assertTrue(game.getSwccgGame().isFinished());
        verify(_server.collections).removeCurrencyFromPlayerCollection("Asteroid Dogfight loss", player, CollectionType.MY_CARDS, 25);
    }

    @Test
    public void aTutorialIsForFunWithTheCardsToLearnFrom() throws Exception {
        SwccgGameMediator game = start(_server.member(11, "Pilot"), "han", "fel", false, false, true);
        assertTrue(game.getAsteroidTable().isTutorial());
        JSONObject view = view(game, "Pilot");
        assertNull(game.getAsteroidTable().getStakes());
        assertTrue(view.getBooleanValue("tutorial"));
        assertTrue(view.getJSONArray("sides").getJSONObject(0).getJSONArray("hand").toString().contains("Asteroid Field"));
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

    private void holds(Player player, int credits) {
        CardCollection collection = mock(CardCollection.class);
        when(collection.getCurrency()).thenReturn(credits);
        when(_server.collections.getPlayerCollection(player, CollectionType.MY_CARDS.getCode())).thenReturn(collection);
    }
}
