package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSONArray;
import com.gempukku.swccgo.ai.sabacc.SabaccAi;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.sabacc.campaign.CampaignBook;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaign;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.Assert.*;

/** The Sabacc campaign's server side (swccg-guild/work#1802): unlocks, purse and banks, pity, Lando, saving. */
public class SabaccCampaignTests {
    private static final String BOOK = "{"
            + "\"startPurse\":50,"
            + "\"pity\":{\"below\":5,\"grant\":25,\"pages\":[{\"id\":\"pity-1\",\"title\":\"P\",\"text\":\"pity\"},{\"id\":\"pity-2\",\"title\":\"P2\",\"text\":\"more pity\"}]},"
            + "\"prologue\":[{\"id\":\"prologue-1\",\"title\":\"Stranded\",\"text\":\"t\"}],"
            + "\"chapters\":["
            + " {\"id\":\"tatooine\",\"title\":\"Stranded\",\"location\":\"Tatooine: Dune Sea\",\"variant\":\"DUNE_SEA\","
            + "  \"intro\":[{\"id\":\"t-in\",\"title\":\"i\",\"text\":\"i\"}],\"outro\":[{\"id\":\"t-out\",\"title\":\"o\",\"text\":\"o\"}],"
            + "  \"prize\":{\"title\":\"An invitation\",\"text\":\"x\"},"
            + "  \"opponents\":[{\"dealerId\":\"iasa\",\"role\":\"regular\",\"bank\":60,\"minBet\":1,\"maxBet\":20},"
            + "   {\"dealerId\":\"rkik\",\"role\":\"boss\",\"bank\":100,\"minBet\":2,\"maxBet\":40,\"requires\":{\"beaten\":[\"iasa\"],\"purse\":80}}]},"
            + " {\"id\":\"cloud\",\"title\":\"Revenge\",\"location\":\"Cloud City: Casino\",\"variant\":\"Cloud City\","
            + "  \"intro\":[{\"id\":\"c-in\",\"title\":\"i\",\"text\":\"i\"}],\"outro\":[{\"id\":\"c-out\",\"title\":\"o\",\"text\":\"o\"}],"
            + "  \"opponents\":[{\"dealerId\":\"lando\",\"role\":\"boss\",\"bank\":50,\"minBet\":1,\"maxBet\":50}]}],"
            + "\"finale\":{\"landoDealers\":[\"lando-light\",\"lando-dark\"],\"epilogue\":[{\"id\":\"epilogue-1\",\"title\":\"e\",\"text\":\"e\"}]}}";

    /** Opens no game: hands each sitting to the test. */
    private static final class Opener implements SabaccCampaign.TableOpener {
        final List<SabaccCampaign.Sitting> sittings = new ArrayList<>();
        final List<SabaccDealers.Dealer> decks = new ArrayList<>();
        int next;

        @Override
        public String open(String player, SabaccDealers.Dealer dealer, SabaccDealers.Dealer playersDeck, int minBet, int maxBet,
                           SabaccCampaign.Sitting money, Map<String, Object> info) {
            sittings.add(money);
            decks.add(playersDeck);
            return "game-" + (++next);
        }

        SabaccCampaign.Sitting last() {
            return sittings.get(sittings.size() - 1);
        }
    }

    private static SabaccCampaign campaign(SabaccCampaignDAO dao, Opener opener, long seed) {
        SabaccCampaign campaign = new SabaccCampaign(dao, CampaignBook.parse(BOOK), SabaccDealers.get(), new Random(seed), () -> 1000L);
        campaign.setTableOpener(opener);
        return campaign;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> chapter(Map<String, Object> view, int i) {
        return ((List<Map<String, Object>>) view.get("chapters")).get(i);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> opponent(Map<String, Object> view, int chapter, int i) {
        return ((List<Map<String, Object>>) chapter(view, chapter).get("opponents")).get(i);
    }

    @SuppressWarnings("unchecked")
    private static List<String> pendingIds(Map<String, Object> view) {
        List<String> ids = new ArrayList<>();
        for (Map<String, Object> page : (List<Map<String, Object>>) view.get("pendingStory"))
            ids.add((String) page.get("id"));
        return ids;
    }

    @Test
    @SuppressWarnings("unchecked")
    public void theStorySoFarListsThePagesAlreadyReadInOrder() throws Exception {
        SabaccCampaign campaign = campaign(new SabaccCampaignDAO.InMemory(), new Opener(), 1);
        Map<String, Object> view = campaign.start("han", false);
        assertTrue(((List<Object>) view.get("storySoFar")).isEmpty());
        campaign.seen("han", "prologue-1");
        campaign.seen("han", "t-in");
        campaign.seen("han", "prologue-1");
        List<String> ids = new ArrayList<>();
        for (Map<String, Object> page : (List<Map<String, Object>>) campaign.view("han").get("storySoFar"))
            ids.add((String) page.get("id"));
        assertEquals(List.of("prologue-1", "t-in"), ids);
        assertEquals("a restart starts the story over", 0, ((List<Object>) campaign.start("han", true).get("storySoFar")).size());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void theStorySoFarIsInTheStorysOrderWithoutThePityNotes() throws Exception {
        // Read out of order, with a pity note between: the replay follows the book (prologue, intro, outro), as the
        // saved state (a JSON set) doesn't keep the order the pages were read in
        SabaccCampaign campaign = campaign(new SabaccCampaignDAO.InMemory(), new Opener(), 1);
        campaign.start("han", false);
        for (String id : new String[]{"t-out", "pity-1", "t-in", "c-in", "prologue-1"})
            campaign.seen("han", id);
        List<String> ids = new ArrayList<>();
        for (Map<String, Object> page : (List<Map<String, Object>>) campaign.view("han").get("storySoFar"))
            ids.add((String) page.get("id"));
        // seen() only records pages that were pending: t-out and c-in weren't yet, so they stay out
        assertEquals(List.of("prologue-1", "t-in"), ids);
    }

    private static void close(SabaccCampaign.Sitting sitting) {
        sitting.onTableEvent(null, "close", null);
    }

    @Test
    public void startingOpensTheFirstChapterWithThePrologueAndLandoPicksASide() throws Exception {
        SabaccCampaign campaign = campaign(new SabaccCampaignDAO.InMemory(), new Opener(), 1);
        Map<String, Object> before = campaign.view("han");
        assertEquals(false, before.get("started"));
        Map<String, Object> view = campaign.start("han", false);
        assertEquals(true, view.get("started"));
        assertEquals(50, view.get("purse"));
        assertEquals(List.of("prologue-1", "t-in"), pendingIds(view));
        assertEquals("open", chapter(view, 0).get("state"));
        assertEquals("locked", chapter(view, 1).get("state"));
        assertNull("a locked chapter shows only its title and place", chapter(view, 1).get("opponents"));
        assertEquals("open", opponent(view, 0, 0).get("state"));
        assertEquals("locked", opponent(view, 0, 1).get("state"));
        assertEquals(false, opponent(view, 0, 1).get("canSit"));
        // Reading the pages clears them
        campaign.seen("han", "prologue-1");
        assertEquals(List.of("t-in"), pendingIds(campaign.view("han")));
    }

    @Test
    public void theBossWaitsForTheRegularsAndThePurse() throws Exception {
        Opener opener = new Opener();
        SabaccCampaign campaign = campaign(new SabaccCampaignDAO.InMemory(), opener, 1);
        campaign.start("han", false);
        try {
            campaign.sit("han", "rkik");
            fail("R'kik sits only after Iasa is beaten");
        } catch (SabaccCampaign.CampaignException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("first"));
        }
        campaign.sit("han", "iasa");
        try {
            campaign.sit("han", "iasa");
            fail("one table at a time");
        } catch (SabaccCampaign.CampaignException e) {
            assertTrue(e.getMessage().contains("already"));
        }
        SabaccCampaign.Sitting iasa = opener.last();
        assertEquals("the punter plays the other side's house deck", "LIGHT", opener.decks.get(0).getSide());
        assertEquals(50, iasa.balance("han"));
        assertEquals("a bet is never bigger than the bank left", 60, iasa.betCap());
        // Win the whole bank in two hands: the second win is cut to what is left
        assertEquals(90, iasa.settle(1, 20, null, 40));
        assertNull(iasa.closeReason());
        assertEquals(110, iasa.settle(2, 20, null, 40));
        assertTrue(iasa.brokeBank());
        assertNotNull("the table closes once the bank is broken", iasa.closeReason());
        assertEquals("bankBroken", iasa.cue("punterWins"));
        String closedId = (String) campaign.view("han").get("activeGameId");
        close(iasa);
        assertEquals("the closed table still knows the bank was broken", true, campaign.tableView(closedId).get("beaten"));
        Map<String, Object> view = campaign.view("han");
        assertEquals(110, view.get("purse"));
        assertEquals("beaten", opponent(view, 0, 0).get("state"));
        assertEquals("open", opponent(view, 0, 1).get("state"));
        assertEquals(true, opponent(view, 0, 1).get("canSit"));
    }

    @Test
    public void banksCarryOverLossesRefillThemAndThePurseNeverGoesNegative() throws Exception {
        Opener opener = new Opener();
        SabaccCampaign campaign = campaign(new SabaccCampaignDAO.InMemory(), opener, 1);
        campaign.start("han", false);
        campaign.sit("han", "iasa");
        SabaccCampaign.Sitting first = opener.last();
        first.settle(1, 10, null, 30);
        close(first);
        assertEquals(30, opponent(campaign.view("han"), 0, 0).get("bankLeft"));
        campaign.sit("han", "iasa");
        SabaccCampaign.Sitting second = opener.last();
        assertEquals("the bank carries over between sittings", 30, second.betCap());
        second.settle(1, 10, null, -10);
        assertEquals(40, opponent(campaign.view("han"), 0, 0).get("bankLeft"));
        second.settle(2, 70, null, -500);
        Map<String, Object> view = campaign.view("han");
        assertEquals("a loss goes back to the bank, never above its full size", 60, opponent(view, 0, 0).get("bankLeft"));
        assertEquals("the purse never goes below nothing", 0, second.balance("han"));
        close(second);
    }

    @Test
    public void goingBrokeBringsThePityGrantOncePerDrop() throws Exception {
        Opener opener = new Opener();
        SabaccCampaign campaign = campaign(new SabaccCampaignDAO.InMemory(), opener, 1);
        campaign.start("han", false);
        campaign.sit("han", "iasa");
        SabaccCampaign.Sitting sitting = opener.last();
        sitting.settle(1, 50, null, -50);
        assertEquals("no grant while the table is open", 0, campaign.view("han").get("purse"));
        close(sitting);
        Map<String, Object> view = campaign.view("han");
        assertEquals(25, view.get("purse"));
        assertEquals(true, view.get("brokeEver"));
        assertTrue(pendingIds(view).contains("pity-1"));
        assertEquals("only once per drop", 25, campaign.view("han").get("purse"));
        campaign.sit("han", "iasa");
        SabaccCampaign.Sitting again = opener.last();
        again.settle(1, 25, null, -25);
        close(again);
        view = campaign.view("han");
        assertEquals(25, view.get("purse"));
        assertTrue("the next pity page", pendingIds(view).contains("pity-2"));
    }

    @Test
    public void aPurseThatCantCoverTheChaptersSmallestBetBringsEnoughPityToSitDown() throws Exception {
        // The Death Star in the real book: the cheapest table there starts at 15, the pity line is 5
        String book = BOOK.replace("\"startPurse\":50", "\"startPurse\":14")
                .replace("\"minBet\":1,\"maxBet\":20", "\"minBet\":15,\"maxBet\":20")
                .replace("\"minBet\":2,\"maxBet\":40", "\"minBet\":20,\"maxBet\":40");
        Opener opener = new Opener();
        SabaccCampaign campaign = new SabaccCampaign(new SabaccCampaignDAO.InMemory(), CampaignBook.parse(book), SabaccDealers.get(),
                new Random(1), () -> 1000L);
        campaign.setTableOpener(opener);
        campaign.start("han", false);
        Map<String, Object> view = campaign.view("han");
        assertEquals("three of the chapter's smallest bets", 45, view.get("purse"));
        assertTrue(pendingIds(view).contains("pity-1"));
        campaign.sit("han", "iasa");
        SabaccCampaign.Sitting sitting = opener.last();
        sitting.settle(1, 15, null, -15);
        sitting.settle(2, 15, null, -15);
        sitting.settle(3, 10, null, -10);
        close(sitting);
        assertEquals("5 left, still under 15: Lando pays again", 45, campaign.view("han").get("purse"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void breakingTheBossOpensTheNextChapterAndLandoEndsTheCampaign() throws Exception {
        Opener opener = new Opener();
        SabaccCampaign campaign = campaign(new SabaccCampaignDAO.InMemory(), opener, 7);
        campaign.start("han", false);
        campaign.sit("han", "iasa");
        opener.last().settle(1, 20, null, 60);
        close(opener.last());
        campaign.sit("han", "rkik");
        opener.last().settle(1, 40, null, 100);
        close(opener.last());
        Map<String, Object> view = campaign.view("han");
        assertEquals("done", chapter(view, 0).get("state"));
        assertNotNull("the chapter's prize shows once won", chapter(view, 0).get("prize"));
        assertEquals("open", chapter(view, 1).get("state"));
        assertTrue(pendingIds(view).containsAll(List.of("t-out", "c-in")));
        assertEquals("cloud", view.get("chapter"));
        List<String> arrival = new ArrayList<>();
        for (Map<String, Object> page : (List<Map<String, Object>>) chapter(view, 1).get("arrival"))
            arrival.add((String) page.get("id"));
        assertEquals(List.of("t-out", "c-in"), arrival);
        // Lando is this playthrough's Lando
        String lando = (String) opponent(view, 1, 0).get("dealerId");
        assertTrue(lando, lando.equals("lando-light") || lando.equals("lando-dark"));
        campaign.sit("han", "lando");
        SabaccCampaign.Sitting finale = opener.last();
        assertEquals(lando, finale.getDealer().getId());
        finale.settle(1, 50, null, 50);
        close(finale);
        view = campaign.view("han");
        assertEquals(true, view.get("finished"));
        assertTrue(pendingIds(view).containsAll(List.of("c-out", "epilogue-1")));
        // Beating that boss again plays the same road and walks on to the next chapter
        campaign.seen("han", "t-out");
        campaign.seen("han", "c-in");
        campaign.seen("han", "c-out");
        campaign.seen("han", "epilogue-1");
        campaign.sit("han", "rkik");
        opener.last().settle(1, 40, null, 100);
        close(opener.last());
        view = campaign.view("han");
        assertEquals("cloud", view.get("chapter"));
        assertTrue(pendingIds(view).containsAll(List.of("t-out", "c-in")));
        // A beaten regular can be played again, and it changes nothing
        campaign.sit("han", "iasa");
        assertEquals(60, opener.last().betCap());
        close(opener.last());
        assertEquals(true, campaign.view("han").get("finished"));
    }

    @Test
    public void theCampaignIsSavedAndRestartsOnRequest() throws Exception {
        SabaccCampaignDAO dao = new SabaccCampaignDAO.InMemory();
        Opener opener = new Opener();
        SabaccCampaign campaign = campaign(dao, opener, 1);
        campaign.start("han", false);
        campaign.sit("han", "iasa");
        opener.last().settle(1, 10, null, 10);
        close(opener.last());
        SabaccCampaign reloaded = campaign(dao, new Opener(), 1);
        assertEquals(60, reloaded.view("han").get("purse"));
        assertEquals("starting again without restart keeps the campaign", 60, reloaded.start("han", false).get("purse"));
        assertEquals(50, reloaded.start("han", true).get("purse"));
        // A table whose game is gone no longer blocks a new one
        SabaccCampaign other = campaign(dao, new Opener(), 1);
        other.sit("han", "iasa");
        SabaccCampaign afterRestart = campaign(dao, new Opener(), 1);
        afterRestart.sit("han", "iasa");
    }

    @Test
    public void campaignDealersStayOutOfTheHall() {
        for (SabaccDealers.Dealer dealer : SabaccDealers.get().all())
            assertTrue(dealer.getId(), dealer.isHall());
        assertTrue(SabaccDealers.get().everyone().containsAll(SabaccDealers.get().all()));
        for (SabaccDealers.Dealer dealer : SabaccDealers.get().everyone())
            assertNotNull(dealer.getId() + " has a variant", dealer.getVariant());
    }

    /** A real table on the game engine: the purse moves every hand and the table closes when the bank is broken. */
    @Test
    public void aCampaignTableSettlesEachHandAndClosesWhenTheBankIsBroken() throws Exception {
        JSONArray decks = SabaccTableTests.dealerDecks();
        String small = BOOK.replace("\"bank\":60", "\"bank\":3");
        SabaccCampaignDAO dao = new SabaccCampaignDAO.InMemory();
        List<SabaccTable> tables = new ArrayList<>();
        SabaccCampaign campaign = new SabaccCampaign(dao, CampaignBook.parse(small), SabaccDealers.get(), new Random(3), () -> 1L);
        campaign.setTableOpener((player, dealer, playersDeck, minBet, maxBet, money, info) -> {
            SabaccTableHost host = new SabaccTableHost(money, dealer);
            SabaccTable table = new SabaccTable(SabaccTableTests.DEALER, dealer.getVariant(), true, minBet, host, 400)
                    .withDealerCharacter(dealer.getName()).withLair(dealer.getLair()).withMaximumBet(maxBet);
            host.setTable(table);
            tables.add(table);
            return "engine-1";
        });
        campaign.start(SabaccTableTests.PUNTER, false);
        campaign.sit(SabaccTableTests.PUNTER, "iasa");
        SabaccTable sabacc = tables.get(0);
        int iasa = -1;
        for (int i = 0; i < decks.size(); i++)
            if ("iasa".equals(decks.getJSONObject(i).getString("id")))
                iasa = i;
        SabaccTableTests.Table table = new SabaccTableTests.Table(decks.getJSONObject(iasa), decks.getJSONObject(iasa ^ 1),
                new SabaccTableTests.Bank(1), new SabaccTableTests.Bot(5, 1), 0, true, true, t -> sabacc)
                .withAi(SabaccTableTests.DEALER, new SabaccAi())
                .withAi(SabaccTableTests.PUNTER, new SabaccAi(1));
        table.start().playOut();
        Map<String, Object> view = campaign.view(SabaccTableTests.PUNTER);
        int purse = (Integer) view.get("purse");
        int bankLeft = (Integer) opponent(view, 0, 0).get("bankLeft");
        int balance = sabacc.getPunterBalance();
        assertEquals("the purse is the table's balance (plus the pity grant if it ran dry)", balance < 5 ? balance + 25 : balance, purse);
        assertNull("the table is closed and the campaign knows it", view.get("activeGameId"));
        assertTrue("either the bank is broken or the purse ran dry: " + sabacc.getClosedReason(),
                "beaten".equals(opponent(view, 0, 0).get("state")) || sabacc.getPunterBalance() < 1 || sabacc.getHandNumber() >= 400);
        if ("beaten".equals(opponent(view, 0, 0).get("state")))
            assertTrue(sabacc.getClosedReason(), sabacc.getClosedReason().contains("bank"));
        assertTrue(bankLeft >= 0 && bankLeft <= 3);
    }
}
