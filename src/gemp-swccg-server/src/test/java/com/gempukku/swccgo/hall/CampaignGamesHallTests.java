package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaign;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** A campaign shows its games on its own page: the Hall never announces them as new games (ticket 1849). */
public class CampaignGamesHallTests {
    private static final String NAME = "Traveller";
    private final PlayNowTestServer _server = new PlayNowTestServer();
    private final Player _player = _server.member(21, NAME);

    /** What a Hall page is told: the tables' attributes by game id, and the games to open. */
    private static final class HallPage {
        final Map<String, Map<String, String>> tables = new HashMap<>();
        final List<String> newGames = new ArrayList<>();
        final HallChannelVisitor visitor = mock(HallChannelVisitor.class);

        HallPage() {
            doAnswer(i -> tables.put(i.<Map<String, String>>getArgument(1).get("gameId"), i.getArgument(1))).when(visitor).addTable(any(), any());
            doAnswer(i -> newGames.add(i.getArgument(0))).when(visitor).newPlayerGame(any());
        }
    }

    private HallPage openHall(Player player) {
        HallPage page = new HallPage();
        _server.hallServer.signupUserForHall(player, page.visitor);
        return page;
    }

    private SabaccCampaign campaign() throws Exception {
        when(_server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        SabaccCampaign campaign = new SabaccCampaign(new SabaccCampaignDAO.InMemory());
        campaign.setTableOpener((player, dealer, playersDeck, minBet, maxBet, money, info) ->
                _server.hallServer.createSabaccCampaignTable(_player, dealer, playersDeck, minBet, maxBet, money, info));
        campaign.setPrologueOpener((player, dealer, house, table) ->
                _server.hallServer.createSabaccPrologueTable(_player, dealer, house, table));
        campaign.setTableCloser(_server.hallServer::closeSabaccCampaignTable);
        campaign.setGameRunning(gameId -> _server.swccgoServer.getGameById(gameId) != null
                && !_server.swccgoServer.getGameById(gameId).isFinished());
        campaign.start(NAME, false);
        return campaign;
    }

    private void theHallKeepsQuietAbout(String gameId) {
        assertNotNull(gameId);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        assertEquals("campaign.html", game.getCampaignPage());
        // a Hall page opened (or refreshed) while the game is running
        for (int visit = 0; visit < 2; visit++) {
            HallPage mine = openHall(_player);
            assertEquals(List.of(), mine.newGames, "no sound, no tab");
            assertEquals("true", mine.tables.get(gameId).get("playing"), "still listed as the player's game");
            assertEquals("campaign.html", mine.tables.get(gameId).get("campaignPage"), "its link opens the campaign");
        }
        assertNull(openHall(_server.member(22, "Onlooker")).tables.get(gameId).get("campaignPage"), "nobody else's campaign");
    }

    @Test
    public void aPrologueTableIsNotANewGame() throws Exception {
        SabaccCampaign campaign = campaign();
        campaign.prologueNext(NAME, 0);
        theHallKeepsQuietAbout(campaign.prologueSit(NAME));
    }

    /** The first game is played where the ship landed, so the table's heading isn't the technician's Casino. */
    @Test
    public void aPrologueTableIsHeadedWithTheScriptsPlace() throws Exception {
        SabaccCampaign campaign = campaign();
        campaign.prologueNext(NAME, 0);
        SwccgGameMediator game = _server.swccgoServer.getGameById(campaign.prologueSit(NAME));
        assertEquals("Cloud City: Platform 327", com.alibaba.fastjson.JSON.parseObject(game.getSabaccTableInfo()).getString("lair"));
    }

    @Test
    public void aCampaignSittingIsNotANewGame() throws Exception {
        SabaccCampaign campaign = campaign();
        campaign.prologueSkip(NAME);
        theHallKeepsQuietAbout(campaign.sit(NAME, "kitwik"));
    }

    /** A table that ends without its own "close" (conceded, or the idle clock ran out) lets the player go at once. */
    @Test
    public void aConcededTableLetsThePlayerGo() throws Exception {
        SabaccCampaign campaign = campaign();
        campaign.prologueSkip(NAME);
        String gameId = campaign.sit(NAME, "kitwik");
        _server.swccgoServer.getGameById(gameId).concede(_player);
        assertNotNull(_server.swccgoServer.getGameById(gameId), "still on the server for a while");
        assertNotNull(campaign.sit(NAME, "kitwik"));
    }

    /** The Hall page that was open before the game started hears nothing either. */
    @Test
    public void anOpenHallHearsNothingWhenTheGameStarts() throws Exception {
        HallPage page = openHall(_player);
        var channelNumber = org.mockito.ArgumentCaptor.forClass(Integer.class);
        org.mockito.Mockito.verify(page.visitor).channelNumber(channelNumber.capture());
        SabaccCampaign campaign = campaign();
        campaign.prologueNext(NAME, 0);
        String gameId = campaign.prologueSit(NAME);
        _server.hallServer.getCommunicationChannel(_player, channelNumber.getValue())
                .processCommunicationChannel(_server.hallServer, _player, page.visitor);
        assertNotNull(page.tables.get(gameId));
        assertEquals(List.of(), page.newGames);
    }

    @Test
    public void anotherGameIsStillAnnounced() throws Exception {
        String race = _server.hallServer.createPodrace(_player, "anakin", "sebulba", true, true, false);
        HallPage page = openHall(_player);
        assertEquals(List.of(race), page.newGames);
        assertNull(page.tables.get(race).get("campaignPage"));
        assertFalse(page.tables.isEmpty());
    }

    /** Skipping the prologue in the middle of its table ends that table: the Hall has no ongoing Sabacc game afterwards. */
    @Test
    public void aPrologueTableSkippedMidMatchIsGoneFromTheHall() throws Exception {
        SabaccCampaign campaign = campaign();
        campaign.prologueNext(NAME, 0);
        String gameId = campaign.prologueSit(NAME);
        assertNotNull(gameId);
        campaign.prologueSkip(NAME);
        SwccgGameMediator game = _server.swccgoServer.getGameById(gameId);
        HallPage mine = openHall(_player);
        //test1: the skipped table is gone from the server
        assertNull(game); //test1
        //test2: the Hall lists no ongoing game for it
        assertNull(mine.tables.get(gameId)); //test2
    }

    /** Leaving for the Hall in the middle of a campaign match ends it: the game is gone, and the opponent can be faced again. */
    @Test
    public void aCampaignMatchLeftForTheHallIsEnded() throws Exception {
        SabaccCampaign campaign = campaign();
        campaign.prologueSkip(NAME);
        String gameId = campaign.sit(NAME, "kitwik");
        assertNotNull(gameId);
        int purse = (Integer) campaign.view(NAME).get("purse");
        assertNotNull(openHall(_player).tables.get(gameId));
        Map<String, Object> after = campaign.leave(NAME);
        //test1: the match is gone from the server
        assertNull(_server.swccgoServer.getGameById(gameId)); //test1
        //test5: and gone from the Hall, because it no longer exists
        assertNull(openHall(_player).tables.get(gameId)); //test5
        //test2: the campaign no longer holds the player at a table
        assertNull(after.get("activeGameId")); //test2
        //test3: the purse is what it was, and nothing was won
        assertEquals(purse, after.get("purse")); //test3
        //test4: the player can sit down with that opponent again
        String again = campaign.sit(NAME, "kitwik");
        assertNotNull(again); //test4
        assertFalse(gameId.equals(again)); //test4
    }

    /** Leaving for the Hall in the middle of a prologue table ends that table; the prologue itself goes on. */
    @Test
    public void aPrologueTableLeftForTheHallIsEnded() throws Exception {
        SabaccCampaign campaign = campaign();
        campaign.prologueNext(NAME, 0);
        String gameId = campaign.prologueSit(NAME);
        assertNotNull(gameId);
        Map<String, Object> after = campaign.leave(NAME);
        //test1: the table is gone from the server
        assertNull(_server.swccgoServer.getGameById(gameId)); //test1
        //test2: the prologue is still there, without that table
        Map<String, Object> prologue = (Map<String, Object>) after.get("prologue");
        assertNotNull(prologue); //test2
        assertNull(prologue.get("gameId")); //test2
    }

    /** A refresh or a closed tab sends no leave: the campaign page, loaded again, finds the same match still running. */
    @Test
    public void aRefreshedCampaignMatchKeepsRunning() throws Exception {
        SabaccCampaign campaign = campaign();
        campaign.prologueSkip(NAME);
        String gameId = campaign.sit(NAME, "kitwik");
        Map<String, Object> again = campaign.view(NAME);
        //test1: the same match is still the campaign's
        assertEquals(gameId, again.get("activeGameId")); //test1
        //test2: and still running on the server
        assertNotNull(_server.swccgoServer.getGameById(gameId)); //test2
        assertFalse(_server.swccgoServer.getGameById(gameId).isFinished()); //test2
        //test3: and the Hall still lists it as the player's playing game, with its link to the campaign
        Map<String, String> row = openHall(_player).tables.get(gameId);
        assertNotNull(row); //test3
        assertEquals("true", row.get("playing")); //test3
        assertEquals("campaign.html", row.get("campaignPage")); //test3
    }

    /** Until the story campaign is ready, its games are in nobody's Hall but the player's. */
    @Test
    public void aStoryGameIsSeenByItsPlayerOnly() throws Exception {
        StoryCampaignRig rig = new StoryCampaignRig(NAME, new com.gempukku.swccgo.game.save.InMemoryGameSaveDAO());
        String id = (String) rig.campaigns.create(NAME, "Dann", "corellian", "spy").get("id");
        com.gempukku.swccgo.story.StoryProgress progress = com.gempukku.swccgo.story.StoryProgress.fromJson(rig.dao.load(NAME, id));
        progress.flags.add("scene2");
        progress.step = "game:entry";
        progress.running = new com.gempukku.swccgo.story.StoryProgress.Running();
        progress.running.game = "entry";
        rig.dao.save(NAME, id, progress.toJson());
        String gameId = (String) rig.campaigns.play(NAME, id).get("gameId");
        HallPage mine = new HallPage(), another = new HallPage();
        rig.server.hallServer.signupUserForHall(rig.player, mine.visitor);
        rig.server.hallServer.signupUserForHall(rig.server.member(78, "Onlooker"), another.visitor);
        assertEquals("story-campaign.html", mine.tables.get(gameId).get("campaignPage"));
        assertEquals(java.util.Set.of(), another.tables.keySet());
    }
}
