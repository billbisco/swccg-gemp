package com.gempukku.swccgo.sabacc;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.PlaysGroupAwards;
import com.gempukku.swccgo.achievements.SabaccCampaignAwards;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import com.gempukku.swccgo.sabacc.campaign.CampaignBook;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaign;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.Assert.*;

/** The Sabacc campaign's achievements (swccg-guild/work#1660): bosses, finishing, never broke, prologue hooks. */
public class SabaccCampaignAchievementsTests {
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

    /** Opens no game; each sitting's achievements go into {@link #earned}. */
    private static final class Opener implements SabaccCampaign.TableOpener {
        final List<SabaccCampaign.Sitting> sittings = new ArrayList<>();
        final List<String> earned = new ArrayList<>();
        int next;

        @Override
        public String open(String player, SabaccDealers.Dealer dealer, SabaccDealers.Dealer playersDeck, int minBet, int maxBet,
                           SabaccCampaign.Sitting money, Map<String, Object> info) {
            money.setEarner(earned::add);
            sittings.add(money);
            return "game-" + (++next);
        }

        SabaccCampaign.Sitting last() {
            return sittings.get(sittings.size() - 1);
        }
    }

    private static SabaccCampaign campaign(Opener opener) {
        SabaccCampaign campaign = new SabaccCampaign(new SabaccCampaignDAO.InMemory(), CampaignBook.parse(BOOK), SabaccDealers.get(), new Random(3), () -> 1000L);
        campaign.setTableOpener(opener);
        return campaign;
    }

    private static void close(SabaccCampaign.Sitting sitting) {
        sitting.onTableEvent(null, "close", null);
    }

    @Test
    public void everyCampaignAchievementIsInTheCatalog() {
        for (String id : SabaccCampaignAwards.ALL) {
            if (AchievementCatalog.retired(id)) {
                assertTrue(id, AchievementCatalog.allEntries().stream().anyMatch(e -> e.id().equals(id) && e.retired()));
                continue;
            }
            assertTrue(id, AchievementCatalog.ids().contains(id));
            var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(id)).findFirst().orElseThrow();
            assertEquals("Podracing & Sabacc", row.group());
            assertEquals("Generic", row.side());
            assertTrue(row.points() > 0);
        }
        assertEquals("Boska!", AchievementCatalog.name(SabaccCampaignAwards.JABBA));
        assertEquals("You got the good ending for the Sabacc campaign.", AchievementCatalog.description(SabaccCampaignAwards.LANDO));
        assertEquals("You got the bad ending for the Sabacc campaign.", AchievementCatalog.description(SabaccCampaignAwards.OLD_BUDDY));
        assertTrue(AchievementCatalog.retired(SabaccCampaignAwards.FINISHED));
        assertTrue(AchievementCatalog.retired(SabaccCampaignAwards.CALLED_IT));
    }

    @Test
    public void bossAchievementsFollowTheChaptersOrderNotTheirNames() {
        assertEquals(SabaccCampaignAwards.RKIK, SabaccCampaignAwards.forBoss(0, 5));
        assertEquals(SabaccCampaignAwards.JABBA, SabaccCampaignAwards.forBoss(1, 5));
        assertEquals(SabaccCampaignAwards.DEATH_STAR, SabaccCampaignAwards.forBoss(2, 5));
        assertEquals(SabaccCampaignAwards.REBEL_BASE, SabaccCampaignAwards.forBoss(3, 5));
        assertEquals(SabaccCampaignAwards.LANDO, SabaccCampaignAwards.forBoss(4, 5));
        assertEquals("the last chapter is always Lando's", SabaccCampaignAwards.LANDO, SabaccCampaignAwards.forBoss(1, 2));
        assertNull(SabaccCampaignAwards.forBoss(-1, 5));
    }

    @Test
    public void theRealBookGivesEveryBossAnAchievement() {
        java.util.List<CampaignBook.Chapter> chapters = CampaignBook.get().chapters();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (int i = 0; i < chapters.size(); i++)
            assertTrue(chapters.get(i).id(), seen.add(SabaccCampaignAwards.forBoss(i, chapters.size())));
        assertTrue(seen.contains(SabaccCampaignAwards.LANDO));
    }

    @Test
    public void bossesAndTheFinishAreEarnedNeverBrokeToo() throws Exception {
        Opener opener = new Opener();
        SabaccCampaign campaign = campaign(opener);
        campaign.start("han", false);
        campaign.sit("han", "iasa");
        opener.last().settle(1, 20, null, 60);
        close(opener.last());
        assertTrue("a regular gives no campaign achievement", opener.earned.isEmpty());
        campaign.sit("han", "rkik");
        opener.last().settle(1, 40, null, 100);
        close(opener.last());
        assertEquals(List.of(SabaccCampaignAwards.RKIK), opener.earned);
        campaign.sit("han", "lando");
        opener.last().settle(1, 50, null, 50);
        close(opener.last());
        assertEquals(List.of(SabaccCampaignAwards.RKIK, SabaccCampaignAwards.LANDO, SabaccCampaignAwards.NEVER_BROKE), opener.earned);
        // Breaking a beaten boss again gives nothing new
        campaign.sit("han", "rkik");
        opener.last().settle(1, 40, null, 100);
        close(opener.last());
        assertEquals(3, opener.earned.size());
    }

    @Test
    public void goingBrokeOnceMeansNoNeverBroke() throws Exception {
        Opener opener = new Opener();
        SabaccCampaign campaign = campaign(opener);
        campaign.start("han", false);
        campaign.sit("han", "iasa");
        opener.last().settle(1, 50, null, -50);
        close(opener.last());
        campaign.view("han"); // the pity grant arrives
        campaign.sit("han", "iasa");
        opener.last().settle(1, 20, null, 60);
        close(opener.last());
        campaign.sit("han", "rkik");
        opener.last().settle(1, 40, null, 100);
        close(opener.last());
        campaign.sit("han", "lando");
        opener.last().settle(1, 50, null, 50);
        close(opener.last());
        assertTrue(opener.earned.contains(SabaccCampaignAwards.LANDO));
        assertFalse(opener.earned.contains(SabaccCampaignAwards.NEVER_BROKE));
    }

    @Test
    public void onlyThePunterMayEarnThemAtATable() {
        SabaccTable table = new SabaccTable("~Lando", SabaccVariant.CLOUD_CITY, true, 1, null, 0);
        assertTrue(PlaysGroupAwards.atSabaccTable(table, "han", SabaccCampaignAwards.LANDO));
        assertTrue(PlaysGroupAwards.atSabaccTable(table, "han", SabaccCampaignAwards.FLEECED));
        assertFalse(PlaysGroupAwards.atSabaccTable(table, "~Lando", SabaccCampaignAwards.LANDO));
        assertFalse("other achievements stay out of a table", PlaysGroupAwards.atSabaccTable(table, "han", "got-him"));
    }

    @Test
    public void thePrologueEventsAwardFleecedAndCalledItButSkipNothing() throws Exception {
        Opener opener = new Opener();
        SabaccCampaign campaign = campaign(opener);
        campaign.start("han", false);
        campaign.sit("han", "iasa");
        opener.last().onPrologueEvent("prologueSkipped");
        assertTrue(opener.earned.isEmpty());
        opener.last().onPrologueEvent(SabaccCampaignAwards.PROLOGUE_COMPLETED);
        opener.last().onPrologueEvent(SabaccCampaignAwards.CHEAT_CALLED);
        assertEquals(List.of(SabaccCampaignAwards.FLEECED), opener.earned);
    }
}
