package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.guest.GuestMinigames;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.guest.GuestSettings;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaign;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/** Minigames and the Sabacc story without an account (swccg-guild/work#1988). */
public class VisitorMinigameTests {
    private static final String GUEST = "guest-AbCdEfGh1234";
    private final PlayNowTestServer _server = new PlayNowTestServer();
    private final Player _visitor = new GuestSeatPlayer(GUEST);

    @Test
    public void aVisitorPlaysEveryMinigameAndNothingIsRecorded() throws Exception {
        String[] games = {
                _server.hallServer.createSabaccTable(_visitor, "rkik", "sabacc", null, null, null, null, true, false, true, false),
                _server.hallServer.createPodrace(_visitor, "anakin", "sebulba", false, true, true),
                _server.hallServer.createLightsaberCombat(_visitor, "luke", "vader", true, true, true),
                _server.hallServer.createSenateBattle(_visitor, "amidala", "lottdod", true, true, true, true),
                _server.hallServer.createAsteroidDogfight(_visitor, "han", "fel", true, true, true),
                _server.hallServer.createOddsGame(_visitor, "light", true, true, true)};
        for (String gameId : games) {
            SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
            assertTrue(game.isPlayerPlaying(GUEST));
            assertFalse(game.canWatch(_server.member(5, "Onlooker")), "nobody else looks in");
        }
        verify(_server.gameRecorder, never()).recordGame(any(), any(), any(), any(), any());
    }

    private SabaccCampaign campaign(SabaccCampaignDAO dao) {
        SabaccCampaign campaign = new SabaccCampaign(dao);
        campaign.setTableOpener((player, dealer, playersDeck, minBet, maxBet, money, info) ->
                _server.hallServer.createSabaccCampaignTable(_visitor, dealer, playersDeck, minBet, maxBet, money, info));
        campaign.setPrologueOpener((player, dealer, house, table) ->
                _server.hallServer.createSabaccPrologueTable(_visitor, dealer, house, table));
        campaign.setTableCloser(_server.hallServer::closeSabaccCampaignTable);
        campaign.setGameRunning(gameId -> _server.swccgoServer.getGameById(gameId) != null);
        return campaign;
    }

    @Test
    @SuppressWarnings("unchecked")
    public void theStoryGoesAlongToTheNewAccount() throws Exception {
        SabaccCampaignDAO dao = new SabaccCampaignDAO.InMemory();
        SabaccCampaign campaign = campaign(dao);
        campaign.start(GUEST, false);
        campaign.prologueSkip(GUEST);
        List<Map<String, Object>> chapters = (List<Map<String, Object>>) campaign.view(GUEST).get("chapters");
        String dealer = ((List<Map<String, Object>>) chapters.get(0).get("opponents")).stream().filter(o -> Boolean.TRUE.equals(o.get("canSit")))
                .findFirst().orElseThrow().get("dealerId").toString();
        String gameId = campaign.sit(GUEST, dealer);
        assertNotNull(_server.swccgoServer.getGameById(gameId));
        Object purse = campaign.view(GUEST).get("purse");

        campaign.adopt(GUEST, "Newcomer");
        Map<String, Object> mine = campaign.view("Newcomer");
        assertEquals(true, mine.get("started"));
        assertEquals(purse, mine.get("purse"));
        assertNull(mine.get("activeGameId"), "the visitor's table is closed");
        assertNull(_server.swccgoServer.getGameById(gameId));
        assertNull(dao.load(GUEST));

        // An account with a story of its own keeps it
        campaign.start(GUEST, false);
        String before = dao.load("Newcomer");
        campaign.adopt(GUEST, "Newcomer");
        assertEquals(before, dao.load("Newcomer"));
        campaign.adopt("guest-neverPlayed1", "Another");
        assertNull(dao.load("Another"));
    }

    @Test
    public void thereIsALimitToWhatOneAddressMayStart() {
        GuestSettings d = GuestSettings.defaults();
        GuestSettings on = new GuestSettings(true, d.maxConcurrentGames(), d.maxConcurrentPerIp(), d.startsPerIpPerHour(), d.startsPerHourGlobal(),
                d.ipAllowlist(), d.unloadIdleMinutes(), d.capEvictIdleMinutes(), d.saveRetentionDays());
        Set<String> running = new HashSet<>();
        GuestMinigames games = new GuestMinigames(on, running::contains, () -> 1000L);
        int started = 0;
        while (games.refuseStart("1.1.1.1") == null && started < 50) {
            running.add("g" + started);
            games.started("g" + started++, "1.1.1.1");
        }
        assertEquals(6, started, "games open at once");
        assertNull(games.refuseStart("2.2.2.2"));
        running.clear();
        assertNull(games.refuseStart("1.1.1.1"), "finished games no longer count");
        assertNotNull(new GuestMinigames(d, id -> true, () -> 1000L).refuseStart("1.1.1.1"), "off while guests are off");
    }
}
