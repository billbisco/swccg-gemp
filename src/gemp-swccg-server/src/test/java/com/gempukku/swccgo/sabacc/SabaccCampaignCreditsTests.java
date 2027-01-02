package com.gempukku.swccgo.sabacc;

import com.gempukku.swccgo.achievements.AchievementAward;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.MemoryAchievementAwardDAO;
import com.gempukku.swccgo.achievements.SabaccCampaignAwards;
import com.gempukku.swccgo.collection.TestCollections;
import com.gempukku.swccgo.credits.CampaignRewards;
import com.gempukku.swccgo.credits.CreditRewardDAO;
import com.gempukku.swccgo.credits.CreditRewards;
import com.gempukku.swccgo.credits.CreditTable;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.guest.GuestIdentity;
import com.gempukku.swccgo.sabacc.campaign.CampaignBook;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaign;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** What the Sabacc Campaign pays: each chapter, the whole, and the prologue, once per account (#2001). */
public class SabaccCampaignCreditsTests {
    private static final String BOOK = "{"
            + "\"startPurse\":50,"
            + "\"pity\":{\"below\":5,\"grant\":25,\"pages\":[{\"id\":\"pity-1\",\"title\":\"P\",\"text\":\"pity\"}]},"
            + "\"prologue\":[{\"id\":\"prologue-1\",\"title\":\"Stranded\",\"text\":\"t\"}],"
            + "\"chapters\":["
            + " {\"id\":\"tatooine\",\"title\":\"Stranded\",\"location\":\"Tatooine: Dune Sea\",\"variant\":\"DUNE_SEA\","
            + "  \"intro\":[{\"id\":\"t-in\",\"title\":\"i\",\"text\":\"i\"}],\"outro\":[{\"id\":\"t-out\",\"title\":\"o\",\"text\":\"o\"}],"
            + "  \"opponents\":[{\"dealerId\":\"iasa\",\"role\":\"regular\",\"bank\":60,\"minBet\":1,\"maxBet\":20},"
            + "   {\"dealerId\":\"rkik\",\"role\":\"boss\",\"bank\":100,\"minBet\":2,\"maxBet\":40,\"requires\":{\"beaten\":[\"iasa\"],\"purse\":10}}]},"
            + " {\"id\":\"cloudcity\",\"title\":\"Revenge\",\"location\":\"Cloud City: Casino\",\"variant\":\"Cloud City\","
            + "  \"intro\":[{\"id\":\"c-in\",\"title\":\"i\",\"text\":\"i\"}],\"outro\":[{\"id\":\"c-out\",\"title\":\"o\",\"text\":\"o\"}],"
            + "  \"opponents\":[{\"dealerId\":\"lando\",\"role\":\"boss\",\"bank\":50,\"minBet\":1,\"maxBet\":50}]}],"
            + "\"finale\":{\"landoDealers\":[\"lando-light\",\"lando-dark\"],\"epilogue\":[{\"id\":\"epilogue-1\",\"title\":\"e\",\"text\":\"e\"}]}}";

    private static final String GUEST = GuestIdentity.ID_PREFIX + "abc";

    private final PlayerDAO _players = mock(PlayerDAO.class);
    private final TestCollections _collections = new TestCollections(_players);
    private final MemoryAchievementAwardDAO _awards = new MemoryAchievementAwardDAO();
    private final SabaccCampaignDAO _saved = new SabaccCampaignDAO.InMemory();
    private final CreditRewardDAO _paid = new CreditRewardDAO.InMemory();
    private final List<SabaccCampaign.Sitting> _sittings = new ArrayList<>();
    private Player _han;
    private SabaccCampaign _campaign;

    @Before
    public void setUp() {
        _han = new Player(1, "han", "x", "u", null, null, null, null);
        when(_players.getPlayer("han")).thenReturn(_han);
        _campaign = server(true);
    }

    /** A server on the same database. */
    private SabaccCampaign server(boolean pays) {
        SabaccCampaign campaign = new SabaccCampaign(_saved, CampaignBook.parse(BOOK), SabaccDealers.get(), new Random(3), () -> 1000L);
        campaign.setTableOpener((player, dealer, playersDeck, minBet, maxBet, money, info) -> {
            _sittings.add(money);
            return "game-" + _sittings.size();
        });
        if (pays)
            campaign.setRewards(new CampaignRewards(new CreditRewards(CreditTable.get(), _paid, _collections.manager, _players), _players, _awards));
        return campaign;
    }

    private void beat(SabaccCampaign campaign, String player, String dealer, int bank) throws Exception {
        campaign.sit(player, dealer);
        SabaccCampaign.Sitting sitting = _sittings.get(_sittings.size() - 1);
        sitting.settle(1, 40, null, bank);
        sitting.onTableEvent(null, "close", null);
    }

    private void playAll(SabaccCampaign campaign, String player) throws Exception {
        beat(campaign, player, "iasa", 60);
        beat(campaign, player, "rkik", 100);
        beat(campaign, player, "lando", 50);
    }

    @SuppressWarnings("unchecked")
    private static List<String> news(Map<String, Object> view) {
        return ((List<CampaignRewards.News>) view.get("rewards")).stream().map(n -> n.what + n.chapter + " " + n.credits + " " + n.achievement).toList();
    }

    @Test
    public void eachChapterAndTheWholeCampaignPayWithTheReasonAndTheAchievement() throws Exception {
        _campaign.start("han", false);
        beat(_campaign, "han", "iasa", 60);
        assertEquals(0, _collections.credits(_han));
        beat(_campaign, "han", "rkik", 100);
        assertEquals(List.of("han +200 Sabacc Campaign, chapter 1"), _collections.history);
        assertEquals(List.of("chapter1 200 " + AchievementCatalog.name(SabaccCampaignAwards.RKIK)), news(_campaign.view("han")));
        assertTrue(news(_campaign.rewardsSeen("han")).isEmpty());
        beat(_campaign, "han", "lando", 50);
        assertEquals(List.of("chapter2 200 " + AchievementCatalog.name(SabaccCampaignAwards.LANDO), "campaign0 1000 null"), news(_campaign.view("han")));
        assertEquals(1400, _collections.credits(_han));
        assertEquals("han +1000 Finished the Sabacc Campaign", _collections.history.get(2));
        assertEquals("the page reads how it stands", Map.of("chapter", 200, "campaign", 1000, "foil", 500, "chapters", 2, "paidChapters", List.of(1, 2), "paidCampaign", true, "visitor", false),
                _campaign.view("han").get("credits"));
    }

    @Test
    public void startingOverPaysNothingAgainAlsoOnAnotherServer() throws Exception {
        _campaign.start("han", false);
        playAll(_campaign, "han");
        _campaign.rewardsSeen("han");
        SabaccCampaign next = server(true);
        next.start("han", true);
        playAll(next, "han");
        assertEquals(1400, _collections.credits(_han));
        assertEquals("the end screen still comes", List.of("chapter1 0 " + AchievementCatalog.name(SabaccCampaignAwards.RKIK),
                "chapter2 0 " + AchievementCatalog.name(SabaccCampaignAwards.LANDO), "campaign0 0 null"), news(next.view("han")));
    }

    @Test
    public void aCampaignFinishedBeforeThereWereCreditsIsPaidWithTheNextLook() throws Exception {
        SabaccCampaign before = server(false);
        before.start("han", false);
        playAll(before, "han");
        assertNull(before.view("han").get("credits"));
        assertEquals(3, news(_campaign.view("han")).size());
        _campaign.view("han");
        assertEquals(1400, _collections.credits(_han));
    }

    @Test
    public void oneThatWasStartedOverBeforeIsPaidByItsAchievements() throws Exception {
        _awards.insertIgnore(List.of(new AchievementAward(1, SabaccCampaignAwards.RKIK, 5, null, "silver", null, 1),
                new AchievementAward(1, SabaccCampaignAwards.FLEECED, 4, null, "silver", null, 1)));
        _campaign.start("han", false);
        assertEquals(List.of("prologue0 50 " + AchievementCatalog.name(SabaccCampaignAwards.FLEECED), "chapter1 200 " + AchievementCatalog.name(SabaccCampaignAwards.RKIK)),
                news(_campaign.view("han")));
        assertEquals(250, _collections.credits(_han));
    }

    @Test
    public void aVisitorIsPaidWhenTheyMakeAnAccount() throws Exception {
        _campaign.start(GUEST, false);
        beat(_campaign, GUEST, "iasa", 60);
        beat(_campaign, GUEST, "rkik", 100);
        assertTrue(_collections.history.isEmpty());
        assertTrue(news(_campaign.view(GUEST)).isEmpty());
        assertEquals(true, ((Map<?, ?>) _campaign.view(GUEST).get("credits")).get("visitor"));
        _campaign.adopt(GUEST, "han");
        _campaign.payAfterAdoption("han");
        assertEquals(List.of("han +200 Sabacc Campaign, chapter 1"), _collections.history);
        assertEquals(1, news(_campaign.view("han")).size());
        beat(_campaign, "han", "lando", 50);
        assertEquals(1400, _collections.credits(_han));
    }

    @Test
    public void aFailedPaymentIsMadeUpForAndDoesNotHoldUpTheStory() throws Exception {
        _campaign.start("han", false);
        beat(_campaign, "han", "iasa", 60);
        _campaign.sit("han", "rkik");
        when(_players.getPlayer("han")).thenThrow(new RuntimeException("no database"));
        _sittings.get(1).settle(1, 40, null, 100);
        assertTrue(_sittings.get(1).brokeBank());
        org.mockito.Mockito.reset(_players);
        when(_players.getPlayer("han")).thenReturn(_han);
        _campaign.view("han");
        assertEquals(200, _collections.credits(_han));
    }
}
