package com.gempukku.swccgo.sabacc;

import com.gempukku.swccgo.ai.sabacc.ScriptedSabaccAi;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.sabacc.campaign.CampaignBook;
import com.gempukku.swccgo.sabacc.campaign.CampaignState;
import com.gempukku.swccgo.sabacc.campaign.LastStandTable;
import com.gempukku.swccgo.sabacc.campaign.PrologueBook;
import com.gempukku.swccgo.sabacc.campaign.PrologueTable;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaign;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Lando's last stand in the campaign's finale (ticket 1828; Bill, 25 Dec 2026): the prologue's all-in hand
 * again, 10 against 10, his 5 becomes a 6, and this time the player calls the cheat and wins it all back.
 */
public class SabaccLastStandTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String DEALER = "dealer";
    private static final String PUNTER = "punter";

    private static PrologueBook.Item purse(PrologueBook.Item item, int purse) {
        com.alibaba.fastjson.JSONObject raw = com.alibaba.fastjson.JSON.parseObject(item.raw().toJSONString());
        raw.put("purse", purse);
        com.alibaba.fastjson.JSONObject book = new com.alibaba.fastjson.JSONObject();
        book.put("sequence", List.of(raw));
        return PrologueBook.parse(book.toJSONString()).item(0);
    }

    @Test
    public void bothLastStandsPlayOnTheRealEngineAndTheCallWinsTheHand() throws Exception {
        PrologueBook book = PrologueBook.load("/sabacc/last-stand.json");
        for (String lando : new String[]{"lando-light", "lando-dark"}) {
            PrologueBook.Item item = book.item("last-stand-" + lando);
            assertNotNull(lando, item);
            item = purse(item, 300);
            SabaccDealers.Dealer dealer = SabaccDealers.get().byId(lando);
            SabaccDealers.Dealer house = SabaccDealers.get().byId(item.table().playerDeckId());
            assertNotEquals("the player plays the other side's deck", dealer.getSide(), house.getSide());
            boolean[] closed = {false};
            LastStandTable script = new LastStandTable(item, dealer, PUNTER, t -> closed[0] = true);

            Map<String, SwccgDeck> decks = new HashMap<>();
            decks.put(DEALER, script.dealerDeck());
            decks.put(PUNTER, script.playerDeck(house));
            DefaultUserFeedback feedback = new DefaultUserFeedback();
            Map<String, Integer> clocks = new HashMap<>();
            clocks.put(DEALER, 0);
            clocks.put(PUNTER, 0);
            DefaultSwccgGame game = new DefaultSwccgGame(FORMATS.getFormat("open"), decks, feedback, LIBRARY, clocks, false);
            feedback.setGame(game);
            List<SabaccHandResult> results = new ArrayList<>();
            List<String> events = new ArrayList<>();
            PrologueTable money = script;
            SabaccTable table = new SabaccTable(DEALER, dealer.getVariant(), true, 1, new SabaccTableListener() {
                @Override
                public int balance(String punterId) {
                    return money.balance(punterId);
                }

                @Override
                public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
                    results.add(result);
                    return money.settle(handNumber, bet, result, change);
                }

                @Override
                public void onTableEvent(com.gempukku.swccgo.game.SwccgGame g, String event, SabaccHandResult result) {
                    events.add(event);
                    money.onTableEvent(g, event, result);
                }

                @Override
                public String currency() {
                    return money.currency();
                }
            }, script.handCount()).withDealerCharacter(dealer.getName()).withLair(dealer.getLair())
                    .withMaximumBet(1_000_000).withHousePays(1.0).withChance(() -> 0.0).withHandHook(script).withCheatCalls(script).withScripted(true);
            script.setTable(table);
            game.setSabaccTable(table);
            ScriptedSabaccAi dealerAi = new ScriptedSabaccAi(script);
            dealerAi.setGame(game);
            game.startGame();

            int decisions = 0;
            boolean refusedLettingGo = false;
            while (game.getWinner() == null) {
                Set<String> waiting = feedback.getUsersPendingDecision();
                assertFalse(lando + ": no decision pending but the table has not closed", waiting.isEmpty());
                for (String player : new ArrayList<>(waiting)) {
                    AwaitingDecision decision = feedback.getAwaitingDecision(player);
                    if (decision == null)
                        continue;
                    String answer;
                    if (DEALER.equals(player)) {
                        answer = dealerAi.decide(player, decision, game.getGameState());
                    } else {
                        answer = coached(decision, script);
                        if (decision.getText().startsWith("Call the cheat?")) {
                            // Seen before it's called: 10 against 10, then his 5 turning into a 6
                            assertEquals(true, SabaccTableView.lastResult(table).get("callPending"));
                            if (lando.equals("lando-light"))
                                SabaccPrologueContentTests.assertSwap(lando, table, 2, "2_54", "1_78");
                            else
                                SabaccPrologueContentTests.assertSwap(lando, table, 2, "1_235", "1_274");
                            assertNull("a miss is allowed at the last stand", script.refuse(game, player, decision, "1"));
                            refusedLettingGo = true;
                            // The page shows the switch before anybody can tap: a call long after the question still counts
                            Thread.sleep(5200);
                        }
                        else
                            assertNull(lando + ": no swap before the reveal", table.getLastSwap());
                        assertNull(lando + ": the coached move is accepted: " + decision.getText(), script.refuse(game, player, decision, answer));
                    }
                    feedback.participantDecided(player);
                    try {
                        decision.decisionMade(answer);
                    } catch (DecisionResultInvalidException e) {
                        throw new AssertionError(player + " answered \"" + answer + "\" to \"" + decision.getText() + "\"", e);
                    }
                    assertTrue("the table seems stuck", ++decisions < 500);
                }
                game.carryOutPendingActionsUntilDecisionNeeded();
            }
            assertEquals(lando, 1, results.size());
            SabaccHandResult result = results.get(0);
            assertEquals(lando + ": the call gives the punter the hand", PUNTER, result.winner());
            assertEquals(10f, result.puntersTotal(), 0.01);
            assertEquals(lando + ": the 5 became a 6", 11f, result.dealersTotal(), 0.01);
            assertTrue(lando + " was asked to call", refusedLettingGo);
            assertTrue(events.contains("cheatCalled"));
            assertTrue(script.punterWon());
            assertTrue(closed[0]);
            assertEquals(true, script.view().get("lastStand"));
        }
    }

    /** The coach's answer for this decision, or a plain one for a prompt the script doesn't gate. */
    private static String coached(AwaitingDecision d, PrologueTable script) {
        Map<String, Object> view = script.view();
        @SuppressWarnings("unchecked")
        Map<String, Object> step = (Map<String, Object>) view.get("step");
        Map<String, String[]> p = d.getDecisionParameters();
        String text = d.getText();
        switch (d.getDecisionType()) {
            case INTEGER:
                if (text.contains("choose your bet"))
                    return p.get("max")[0];
                return p.get("defaultValue") != null ? p.get("defaultValue")[0] : p.get("min")[0];
            case MULTIPLE_CHOICE: {
                String[] results = p.get("results");
                String want = text.startsWith("Call the cheat?") ? "Call the cheat"
                        : text.startsWith("Do you want to draw another sabacc card") ? "No" : results[0];
                for (int i = 0; i < results.length; i++)
                    if (results[i].equalsIgnoreCase(want))
                        return String.valueOf(i);
                return "0";
            }
            case ACTION_CHOICE:
                return p.get("actionId")[0];
            case ARBITRARY_CARDS:
            case CARD_SELECTION: {
                int min = Integer.parseInt(p.get("min")[0]);
                String[] ids = p.get("cardId");
                List<String> pick = new ArrayList<>();
                for (int i = 0; i < ids.length && pick.size() < min; i++)
                    pick.add(ids[i]);
                return String.join(",", pick);
            }
            default:
                return "";
        }
    }

    private static final String BOOK = "{\"startPurse\": 500, \"chapters\": ["
            + "{\"id\": \"cloudcity\", \"title\": \"Revenge\", \"location\": \"Cloud City: Casino\", \"variant\": \"CLOUD_CITY\","
            + " \"outro\": [{\"id\": \"cc-outro\", \"title\": \"Caught\", \"text\": \"caught\"}],"
            + " \"opponents\": [{\"dealerId\": \"lando-light\", \"role\": \"boss\", \"bank\": 400, \"minBet\": 10, \"maxBet\": 100}]}],"
            + " \"finale\": {\"badEnding\": [{\"id\": \"bad\", \"title\": \"B\", \"text\": \"b\"}], \"landoDealers\": [\"lando-light\", \"lando-dark\"], \"epilogue\": [{\"id\": \"epi\", \"title\": \"E\", \"text\": \"e\"}]}}";

    @SuppressWarnings("unchecked")
    @Test
    public void lowOnBankLandoSitsForHisLastStandAndTheCallBreaksHisBank() throws Exception {
        SabaccCampaignDAO.InMemory dao = new SabaccCampaignDAO.InMemory();
        SabaccCampaign campaign = new SabaccCampaign(dao, CampaignBook.parse(BOOK), SabaccDealers.get(), new Random(1), () -> 1000L);
        List<PrologueTable> opened = new ArrayList<>();
        campaign.setPrologueOpener((player, dealer, house, table) -> {
            opened.add(table);
            return "last-stand-" + opened.size();
        });
        List<String> opens = new ArrayList<>();
        campaign.setTableOpener((player, dealer, playersDeck, minBet, maxBet, money, info) -> {
            opens.add(dealer.getId());
            return "table-" + opens.size();
        });
        campaign.start("bill", false);
        CampaignState state = CampaignState.fromJson(dao.load("bill"));
        String key = CampaignState.key("cloudcity", "lando-light");

        // Lando's bank still over a quarter: an ordinary table
        state.bankLeft.put(key, 101);
        dao.save("bill", state.toJson());
        assertEquals("table-1", campaign.sit("bill", "lando-light"));
        assertTrue("no last stand yet", opened.isEmpty());
        state = CampaignState.fromJson(dao.load("bill"));
        state.activeGameId = null;
        state.activeOpponent = null;
        state.bankLeft.put(key, 100);
        dao.save("bill", state.toJson());

        // Under a quarter: the next sitting is the last stand
        String gameId = campaign.sit("bill", "lando-light");
        assertEquals("last-stand-1", gameId);
        assertEquals(1, opened.size());
        assertTrue(opened.get(0) instanceof LastStandTable);
        LastStandTable table = (LastStandTable) opened.get(0);
        assertEquals("the player's purse is on the table", 500, table.balance("bill"));
        assertNotNull("the table page gets the coach and scenes", campaign.prologueView(gameId));
        assertEquals(gameId, campaign.view("bill").get("activeGameId"));

        // The punter calls the cheat and wins the hand; the table closes
        table.settle(1, 500, new SabaccHandResult(true, "bill", false, false, false, "dealer", 11f, "bill", 10f, List.of(), List.of()), 500);
        table.onTableEvent(null, "close", null);
        Map<String, Object> view = campaign.view("bill");
        assertNull(view.get("activeGameId"));
        assertEquals("the all-in win comes back to the purse, as the table showed", 1000, view.get("purse"));
        assertEquals(true, view.get("finished"));
        state = CampaignState.fromJson(dao.load("bill"));
        assertTrue(state.beaten.contains(key));
        List<Map<String, Object>> pending = (List<Map<String, Object>>) view.get("pendingStory");
        List<String> ids = new ArrayList<>();
        for (Map<String, Object> page : pending)
            ids.add((String) page.get("id"));
        assertTrue(ids.contains("cc-outro"));
        assertTrue(ids.contains("epi"));
        assertFalse("no bad ending for a cheat called", ids.contains("bad"));
        assertNotNull("the page can still play the scene of Lando being caught", campaign.prologueView(gameId).get("sceneAfter"));

        // Once he's beaten, sitting with him again is an ordinary table
        assertEquals("table-2", campaign.sit("bill", "lando-light"));
        assertEquals(1, opened.size());
    }

    @Test
    public void missingTheLastStandCheatEndsTheRunAndTheLastStandCanBePlayedAgain() throws Exception {
        SabaccCampaignDAO.InMemory dao = new SabaccCampaignDAO.InMemory();
        SabaccCampaign campaign = new SabaccCampaign(dao, CampaignBook.parse(BOOK), SabaccDealers.get(), new Random(1), () -> 1000L);
        List<PrologueTable> opened = new ArrayList<>();
        campaign.setPrologueOpener((player, dealer, house, table) -> {
            opened.add(table);
            return "last-stand-" + opened.size();
        });
        campaign.setTableOpener((player, dealer, playersDeck, minBet, maxBet, money, info) -> "table");
        campaign.start("bill", false);
        CampaignState state = CampaignState.fromJson(dao.load("bill"));
        String key = CampaignState.key("cloudcity", "lando-light");
        state.bankLeft.put(key, 100);
        dao.save("bill", state.toJson());

        campaign.sit("bill", "lando-light");
        LastStandTable table = (LastStandTable) opened.get(0);
        table.settle(1, 500, new SabaccHandResult(true, "dealer", false, false, false, "dealer", 11f, "bill", 10f, List.of(), List.of()), -500);
        table.onTableEvent(null, "close", null);

        Map<String, Object> view = campaign.view("bill");
        assertEquals(true, view.get("badEnding"));
        assertEquals(false, view.get("finished"));
        assertEquals("the bad ending is waiting to be played", List.of("bad"), pendingIds(view));
        assertNull("Lando wasn't caught: no such scene", campaign.prologueView("last-stand-1").get("sceneAfter"));
        assertEquals("the player can try again", 500, view.get("purse"));
        campaign.seen("bill", "bad");
        assertTrue(pendingIds(campaign.view("bill")).isEmpty());
        state = CampaignState.fromJson(dao.load("bill"));
        assertFalse(state.beaten.contains(key));

        state.activeGameId = null;
        state.activeOpponent = null;
        dao.save("bill", state.toJson());
        assertEquals("last-stand-2", campaign.sit("bill", "lando-light"));
        assertEquals(2, opened.size());

        // Missed again: it plays again. Called at last: the good ending, and the bad one is over
        table = (LastStandTable) opened.get(1);
        table.settle(1, 500, new SabaccHandResult(true, "dealer", false, false, false, "dealer", 11f, "bill", 10f, List.of(), List.of()), -500);
        table.onTableEvent(null, "close", null);
        assertEquals(List.of("bad"), pendingIds(campaign.view("bill")));
        campaign.seen("bill", "bad");
        campaign.sit("bill", "lando-light");
        table = (LastStandTable) opened.get(2);
        table.settle(1, 500, new SabaccHandResult(true, "bill", false, false, false, "dealer", 11f, "bill", 10f, List.of(), List.of()), 500);
        table.onTableEvent(null, "close", null);
        view = campaign.view("bill");
        assertEquals(true, view.get("finished"));
        assertEquals(false, view.get("badEnding"));
        assertEquals(List.of("cc-outro", "epi"), pendingIds(view));
    }

    @SuppressWarnings("unchecked")
    private static List<String> pendingIds(Map<String, Object> view) {
        List<String> ids = new ArrayList<>();
        for (Map<String, Object> page : (List<Map<String, Object>>) view.get("pendingStory"))
            ids.add((String) page.get("id"));
        return ids;
    }

    /** The real campaign has a bad ending to play, with the Lando who was at the table. */
    @SuppressWarnings("unchecked")
    @Test
    public void theCampaignHasABadEndingForEitherLando() throws Exception {
        assertFalse(CampaignBook.get().badEnding().isEmpty());
        for (String lando : CampaignBook.get().landoDealers()) {
            SabaccCampaignDAO.InMemory dao = new SabaccCampaignDAO.InMemory();
            SabaccCampaign campaign = new SabaccCampaign(dao, CampaignBook.get(), SabaccDealers.get(), new Random(1), () -> 1000L);
            campaign.start("bill", false);
            CampaignState state = CampaignState.fromJson(dao.load("bill"));
            state.landoDealer = lando;
            state.pending.clear();
            for (CampaignBook.Page page : CampaignBook.get().badEnding())
                state.pending.add(page.id());
            dao.save("bill", state.toJson());
            Map<String, Object> view = campaign.view("bill");
            assertEquals(CampaignBook.get().badEnding().size(), pendingIds(view).size());
            String cinema = view.get("pendingStory").toString();
            assertTrue(lando, cinema.contains(lando + ".jpg"));
            assertFalse(lando, cinema.contains(("lando-dark".equals(lando) ? "lando-light" : "lando-dark") + ".jpg"));
        }
    }

    /**
     * A big win at an ordinary table never breaks the finale Lando's bank, so his last stand can't be skipped: the bank
     * keeps a credit, the sitting ends once it's under a quarter, and the next sitting is the last stand.
     */
    @Test
    public void aBigWinCantSkipTheLastStand() throws Exception {
        SabaccCampaignDAO.InMemory dao = new SabaccCampaignDAO.InMemory();
        SabaccCampaign campaign = new SabaccCampaign(dao, CampaignBook.parse(BOOK), SabaccDealers.get(), new Random(1), () -> 1000L);
        List<PrologueTable> opened = new ArrayList<>();
        campaign.setPrologueOpener((player, dealer, house, table) -> {
            opened.add(table);
            return "last-stand-" + opened.size();
        });
        List<SabaccTableListener> sittings = new ArrayList<>();
        campaign.setTableOpener((player, dealer, playersDeck, minBet, maxBet, money, info) -> {
            sittings.add(money);
            return "table-" + sittings.size();
        });
        campaign.start("bill", false);
        String key = CampaignState.key("cloudcity", "lando-light");
        assertEquals("table-1", campaign.sit("bill", "lando-light"));
        SabaccTableListener sitting = sittings.get(0);
        assertNull("the sitting goes on", sitting.closeReason());

        // A win of 1,000 against his full bank of 400
        sitting.settle(1, 1000, new SabaccHandResult(true, "bill", false, false, false, "dealer", 5f, "bill", 11f, List.of(), List.of()), 1000);
        CampaignState state = CampaignState.fromJson(dao.load("bill"));
        assertEquals("he keeps one credit", 1, (int) state.bankLeft.get(key));
        assertFalse("not beaten at an ordinary table", state.beaten.contains(key));
        assertFalse(state.finished);
        assertEquals(500 + 399, state.purse);
        assertNotNull("the sitting ends, for his last stand", sitting.closeReason());

        sitting.onTableEvent(null, "close", null);
        state = CampaignState.fromJson(dao.load("bill"));
        state.activeGameId = null;
        state.activeOpponent = null;
        dao.save("bill", state.toJson());
        assertEquals("the next sitting is the last stand", "last-stand-1", campaign.sit("bill", "lando-light"));
        assertTrue(opened.get(0) instanceof LastStandTable);
    }

    /** The last-stand file has a table for every Lando the finale can pick. */
    @Test
    public void everyFinaleLandoHasALastStand() throws Exception {
        PrologueBook book = PrologueBook.load("/sabacc/last-stand.json");
        for (String lando : CampaignBook.get().landoDealers())
            assertNotNull(lando, book.item("last-stand-" + lando));
    }

    /** Dark Lando's ending keeps his face and casino. Light Side Lobot stays. */
    @Test
    @SuppressWarnings("unchecked")
    public void darkLandoEndingKeepsHisFaceAndLightLobot() throws Exception {
        SabaccCampaignDAO.InMemory dao = new SabaccCampaignDAO.InMemory();
        SabaccCampaign campaign = new SabaccCampaign(dao, CampaignBook.get(), SabaccDealers.get(), new Random(1), () -> 1000L);
        campaign.start("bill", false);
        CampaignState state = CampaignState.fromJson(dao.load("bill"));
        state.landoDealer = "lando-dark";
        state.pending.add("cloudcity-outro-1");
        dao.save("bill", state.toJson());
        List<Map<String, Object>> pending = (List<Map<String, Object>>) campaign.view("bill").get("pendingStory");
        Map<String, Object> outro = null;
        for (Map<String, Object> page : pending)
            if ("cloudcity-outro-1".equals(page.get("id")))
                outro = page;
        assertNotNull("the catch cinema is waiting", outro);
        assertNotNull("the catch cinema has beats", outro.get("beats"));
        String cinema = outro.get("beats").toString();
        assertTrue(cinema.contains("lando-dark.jpg"));
        assertTrue(cinema.contains("casino-dark.jpg"));
        assertTrue(cinema.contains("lobot-light.jpg"));
        assertTrue(cinema.contains("miner.jpg"));
        assertTrue(cinema.contains("wiorkettle.jpg"));
        assertTrue(cinema.contains("ugnaught.jpg"));
        assertFalse(cinema.contains("lando-light.jpg"));
        assertFalse(cinema.contains("casino-light.jpg"));
    }
}
