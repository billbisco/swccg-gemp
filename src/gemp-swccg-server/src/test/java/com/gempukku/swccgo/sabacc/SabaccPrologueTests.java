package com.gempukku.swccgo.sabacc;

import com.gempukku.swccgo.ai.sabacc.ScriptedSabaccAi;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.sabacc.campaign.CampaignBook;
import com.gempukku.swccgo.sabacc.campaign.PrologueBook;
import com.gempukku.swccgo.sabacc.campaign.PrologueTable;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaign;
import com.gempukku.swccgo.sabacc.campaign.SabaccCampaignDAO;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * The Sabacc campaign's playable prologue (swccg-guild/work#1802): a scripted table played on the real engine (the
 * stacked shoe, the dealer's scripted draws, the cheat at the reveal, the coach refusing off-script moves), and the
 * campaign's prologue steps (scenes, the table, skip, replay, hidden chapters).
 */
public class SabaccPrologueTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String DEALER = "dealer";
    private static final String PUNTER = "punter";

    /** Plays the placeholder prologue's table: a coached win, then the all-in hand that Lando wins by cheating. */
    @Test
    public void theScriptedTablePlaysAsWrittenOnTheRealEngine() throws Exception {
        // The engine's own placeholder prologue (the real one, prologue.json, is checked by SabaccPrologueContentTests)
        PrologueBook book;
        try (java.io.InputStream in = SabaccPrologueTests.class.getResourceAsStream("/sabacc/prologue-placeholder.json")) {
            book = PrologueBook.parse(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
        }
        PrologueBook.Item item = null;
        for (PrologueBook.Item i : book.sequence())
            if (i.isTable())
                item = i;
        assertNotNull("the placeholder prologue has a table", item);
        SabaccDealers.Dealer lando = SabaccDealers.get().byId(item.table().dealerId());
        SabaccDealers.Dealer house = SabaccDealers.get().byId(item.table().playerDeckId());
        boolean[] closed = {false};
        PrologueTable script = new PrologueTable(item, lando, PUNTER, t -> closed[0] = true);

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
        PrologueTable money = script;
        SabaccTable table = new SabaccTable(DEALER, lando.getVariant(), true, 1, new com.gempukku.swccgo.logic.sabacc.SabaccTableListener() {
            @Override
            public int balance(String punterId) {
                return money.balance(punterId);
            }

            @Override
            public int beforeBet(String punterId, int balance) {
                return money.beforeBet(punterId, balance);
            }

            @Override
            public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
                results.add(result);
                return money.settle(handNumber, bet, result, change);
            }

            @Override
            public void onTableEvent(com.gempukku.swccgo.game.SwccgGame g, String event, SabaccHandResult result) {
                money.onTableEvent(g, event, result);
            }

            @Override
            public String currency() {
                return money.currency();
            }
        }, script.handCount()).withDealerCharacter(lando.getName()).withLair(lando.getLair())
                .withMaximumBet(1_000_000).withHousePays(1.0).withChance(() -> 0.0).withHandHook(script);
        script.setTable(table);
        game.setSabaccTable(table);
        ScriptedSabaccAi dealerAi = new ScriptedSabaccAi(script);
        dealerAi.setGame(game);
        game.startGame();

        int refusals = 0, decisions = 0;
        Set<String> coached = new LinkedHashSet<>();
        while (game.getWinner() == null) {
            Set<String> waiting = feedback.getUsersPendingDecision();
            assertFalse("No decision pending but the table has not closed", waiting.isEmpty());
            for (String player : new ArrayList<>(waiting)) {
                AwaitingDecision decision = feedback.getAwaitingDecision(player);
                if (decision == null)
                    continue;
                String answer;
                if (DEALER.equals(player)) {
                    answer = dealerAi.decide(player, decision, game.getGameState());
                } else {
                    Map<String, Object> view = script.view();
                    @SuppressWarnings("unchecked")
                    Map<String, Object> step = (Map<String, Object>) view.get("step");
                    String family = family(decision);
                    if (step != null && family != null) {
                        coached.add(String.valueOf(step.get("coach")));
                        // First try the wrong move: the coach refuses it and says what to do
                        String wrong = wrong(decision, String.valueOf(step.get("do")));
                        String refusal = script.refuse(game, player, decision, wrong);
                        assertNotNull("an off-script " + step.get("do") + " (" + wrong + ") is refused", refusal);
                        assertEquals(step.get("coach"), refusal);
                        refusals++;
                        answer = right(decision, String.valueOf(step.get("do")), (String) step.get("answer"));
                    } else {
                        answer = plain(decision);
                    }
                    assertNull("the coached move is accepted", script.refuse(game, player, decision, answer));
                }
                feedback.participantDecided(player);
                try {
                    decision.decisionMade(answer);
                } catch (DecisionResultInvalidException e) {
                    throw new AssertionError(player + " answered \"" + answer + "\" to \"" + decision.getText() + "\"", e);
                }
                assertTrue("the table seems stuck", ++decisions < 2000);
            }
            game.carryOutPendingActionsUntilDecisionNeeded();
        }

        assertEquals("both scripted hands were played", 2, results.size());
        // Hand 1: the punter's 5 + 3 + 3 = 11 beats the dealer's 3 + 3 + 4 = 10
        assertEquals(PUNTER, results.get(0).winner());
        assertEquals(11f, results.get(0).puntersTotal(), 0.01);
        assertEquals(10f, results.get(0).dealersTotal(), 0.01);
        // Hand 2: both on 10, then Lando's 5 becomes a 6 at the reveal: 11 beats 10
        assertEquals(DEALER, results.get(1).winner());
        assertEquals(10f, results.get(1).puntersTotal(), 0.01);
        assertEquals(11f, results.get(1).dealersTotal(), 0.01);
        boolean palmed = false;
        for (com.gempukku.swccgo.logic.sabacc.SabaccShownCard card : results.get(1).dealersCards())
            palmed |= "1_78".equals(card.blueprintId().replace("*", ""));
        assertTrue("the palmed card is in Lando's revealed hand", palmed);
        // The all-in: 100 + 10 won + 1,000 for the ship = 1,110 bet, and lost
        assertEquals(0, script.balance(PUNTER));
        assertTrue("the table told the campaign it closed", closed[0]);
        assertEquals("every gated step was tried wrong once and refused", 5, refusals);
        assertTrue(coached.contains("Go all in: bet everything you have."));
    }

    private static String family(AwaitingDecision d) {
        String text = d.getText();
        switch (d.getDecisionType()) {
            case INTEGER:
                return text.contains("choose your bet") ? "bet" : text.startsWith("Choose wild card value") ? "wild" : null;
            case MULTIPLE_CHOICE:
                return text.startsWith("Do you want to draw another sabacc card") ? "drawOrStand" : null;
            default:
                return null;
        }
    }

    private static int index(AwaitingDecision d, String option) {
        String[] results = d.getDecisionParameters().get("results");
        for (int i = 0; i < results.length; i++)
            if (results[i].equalsIgnoreCase(option))
                return i;
        throw new AssertionError("no " + option + " in " + Arrays.toString(results));
    }

    private static String right(AwaitingDecision d, String kind, String answer) {
        switch (kind) {
            case "draw":
                return String.valueOf(index(d, "Yes"));
            case "stand":
                return String.valueOf(index(d, "No"));
            case "bet":
                return "all".equals(answer) ? d.getDecisionParameters().get("max")[0] : answer;
            default:
                return answer;
        }
    }

    private static String wrong(AwaitingDecision d, String kind) {
        switch (kind) {
            case "draw":
                return String.valueOf(index(d, "No"));
            case "stand":
                return String.valueOf(index(d, "Yes"));
            case "bet":
                return "1";
            default:
                return "-1";
        }
    }

    private static String plain(AwaitingDecision d) {
        Map<String, String[]> p = d.getDecisionParameters();
        switch (d.getDecisionType()) {
            case INTEGER:
                return p.get("defaultValue") != null ? p.get("defaultValue")[0] : p.get("min")[0];
            case MULTIPLE_CHOICE:
                return "0";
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

    /** A marker is lent before the bet and owed at once; the ship's credits are only owed once lost; neither twice. */
    @Test
    public void aMarkerAndAStakedShipBecomeADebtThatNeverTouchesTheCampaignPurse() throws Exception {
        PrologueBook book = PrologueBook.parse("{\"sequence\": [{\"type\": \"table\", \"id\": \"t\", \"dealer\": \"lando-light\", \"purse\": 10, \"hands\": ["
                + "{\"bet\": 10}, {\"bet\": 20, \"marker\": 20}, {\"bet\": 20, \"addToPurse\": 20, \"owesIfLost\": 20}]}]}");
        SabaccCampaign campaign = new SabaccCampaign(new SabaccCampaignDAO.InMemory(), CampaignBook.parse(BOOK), SabaccDealers.get(), new Random(1), () -> 1000L);
        campaign.setPrologue(book);
        PrologueTable[] opened = new PrologueTable[1];
        campaign.setPrologueOpener((player, dealer, house, table) -> {
            opened[0] = table;
            return "g1";
        });
        campaign.start("bill", false);
        campaign.prologueSit("bill");
        PrologueTable table = opened[0];
        assertEquals(10, table.beforeBet("bill", 10));
        assertNull(table.view().get("debt"));
        assertNull(table.view().get("putDown"));
        assertEquals("the loss is the hand's own: no marker in it yet", 0, table.settle(1, 10, null, -10));
        assertEquals(0, table.debt());
        assertEquals(20, table.beforeBet("bill", 0));
        assertEquals("only once a hand", 20, table.beforeBet("bill", 20));
        assertEquals(20, table.debt());
        assertEquals(20, table.view().get("putDown"));
        assertEquals(20, table.view().get("lent"));
        assertEquals(0, table.settle(2, 20, null, -20));
        assertEquals(20, table.beforeBet("bill", 0));
        assertEquals("the ship isn't borrowed", 20, table.debt());
        assertEquals(0, table.view().get("lent"));
        assertEquals(0, table.settle(3, 20, null, -20));
        assertEquals("double or nothing: doubled", 40, table.debt());
        table.onTableEvent(null, "close", null);
        Map<String, Object> view = campaign.view("bill");
        assertNull("the prologue is over", view.get("prologue"));
        assertEquals("the campaign starts with its own 50", 50, view.get("purse"));
    }

    // ---- the campaign's prologue steps

    private static final String PROLOGUE = "{\"sequence\": ["
            + "{\"type\": \"scene\", \"id\": \"s1\", \"beats\": [{\"text\": \"one\"}]},"
            + "{\"type\": \"table\", \"id\": \"t1\", \"dealer\": \"lando-light\", \"hands\": [{\"bet\": 1, \"punter\": [\"1_201\", \"1_312\"], \"dealer\": [\"1_152\", \"1_84\"]}]},"
            + "{\"type\": \"scene\", \"id\": \"s2\", \"beats\": [{\"text\": \"two\"}]}]}";

    private static final String BOOK = "{\"startPurse\": 50, \"chapters\": ["
            + "{\"id\": \"one\", \"title\": \"One\", \"location\": \"Tatooine\", \"variant\": \"DUNE_SEA\", \"intro\": [{\"id\": \"one-intro\", \"title\": \"I\", \"text\": \"i\"}],"
            + " \"opponents\": [{\"dealerId\": \"rkik\", \"role\": \"boss\", \"bank\": 10}]},"
            + "{\"id\": \"two\", \"title\": \"Two\", \"location\": \"Palace\", \"variant\": \"JABBAS_PALACE\", \"opponents\": [{\"dealerId\": \"doallyn\", \"role\": \"boss\", \"bank\": 10}]},"
            + "{\"id\": \"three\", \"title\": \"Three\", \"location\": \"Death Star\", \"variant\": \"TROOPER\", \"hidden\": true, \"opponents\": [{\"dealerId\": \"felth\", \"role\": \"boss\", \"bank\": 10}]}],"
            + " \"prologue\": [{\"id\": \"old-prologue\", \"title\": \"Old\", \"text\": \"old\"}]}";

    @SuppressWarnings("unchecked")
    @Test
    public void aNewCampaignPlaysThePrologueFirstAndCanSkipOrReplayIt() throws Exception {
        SabaccCampaign campaign = new SabaccCampaign(new SabaccCampaignDAO.InMemory(), CampaignBook.parse(BOOK),
                SabaccDealers.get(), new Random(1), () -> 1000L);
        campaign.setPrologue(PrologueBook.parse(PROLOGUE));
        List<String> events = new ArrayList<>();
        campaign.setEventListener((player, event) -> events.add(player + ":" + event));
        List<PrologueTable> opened = new ArrayList<>();
        campaign.setPrologueOpener((player, dealer, house, table) -> {
            opened.add(table);
            return "prologue-game-" + opened.size();
        });

        Map<String, Object> view = campaign.start("bill", false);
        Map<String, Object> prologue = (Map<String, Object>) view.get("prologue");
        assertNotNull("a new campaign starts with the prologue", prologue);
        assertEquals("scene", ((Map<String, Object>) prologue.get("item")).get("type"));
        List<Map<String, Object>> pending = (List<Map<String, Object>>) view.get("pendingStory");
        for (Map<String, Object> page : pending)
            assertNotEquals("the playable prologue replaces the old prologue pages", "old-prologue", page.get("id"));
        try {
            campaign.sit("bill", "rkik");
            fail("no campaign table during the prologue");
        } catch (SabaccCampaign.CampaignException expected) {
            assertTrue(expected.getMessage().contains("prologue"));
        }
        // A stale "next" (wrong step) changes nothing; the right one moves on to the table
        view = campaign.prologueNext("bill", 5);
        assertEquals(0, ((Map<String, Object>) view.get("prologue")).get("step"));
        view = campaign.prologueNext("bill", 0);
        assertEquals("table", ((Map<String, Object>) ((Map<String, Object>) view.get("prologue")).get("item")).get("type"));
        // "next" can't skip past a table: it has to be played (or the prologue skipped)
        view = campaign.prologueNext("bill", 1);
        assertEquals(1, ((Map<String, Object>) view.get("prologue")).get("step"));
        String gameId = campaign.prologueSit("bill");
        assertEquals("prologue-game-1", gameId);
        assertEquals("sitting again returns the same table", gameId, campaign.prologueSit("bill"));
        assertNotNull(campaign.prologueView(gameId));
        // The table closes: on to the last scene
        opened.get(0).onTableEvent(null, "close", null);
        view = campaign.view("bill");
        assertEquals(2, ((Map<String, Object>) view.get("prologue")).get("step"));
        view = campaign.prologueNext("bill", 2);
        assertNull("after the last scene the prologue is over", view.get("prologue"));
        assertEquals("played to the end: the achievement's event", List.of("bill:prologueCompleted"), events);
        assertEquals(true, view.get("prologueCompleted"));
        assertEquals(true, view.get("prologueAvailable"));

        // Hidden chapters stay off the map until they open
        List<Map<String, Object>> chapters = (List<Map<String, Object>>) view.get("chapters");
        assertEquals(true, chapters.get(2).get("hidden"));
        assertNull("a hidden chapter's name isn't shown", chapters.get(2).get("title"));
        assertNull(chapters.get(1).get("hidden"));
        assertEquals("Two", chapters.get(1).get("title"));

        // Replay from the map, then skip straight back to it
        view = campaign.prologueReplay("bill");
        assertEquals(0, ((Map<String, Object>) view.get("prologue")).get("step"));
        view = campaign.prologueSkip("bill");
        assertNull(view.get("prologue"));
        assertEquals("a skip is never a completion", 1, events.size());
        assertEquals("the campaign itself is untouched", 50, view.get("purse"));
    }

    @Test
    public void thePageGetsEverySceneWholeWithTheFlightsItsBeatsName() throws Exception {
        PrologueBook book = PrologueBook.get();
        for (PrologueBook.Item item : book.sequence()) {
            if (item.isTable())
                continue;
            SabaccCampaign campaign = new SabaccCampaign(new SabaccCampaignDAO.InMemory(), CampaignBook.parse(BOOK), SabaccDealers.get(), new Random(1), () -> 1000L);
            campaign.setPrologue(PrologueBook.parse("{\"sequence\": [" + item.raw().toJSONString() + "]}"));
            Map<String, Object> prologue = (Map<String, Object>) campaign.start("bill", false).get("prologue");
            assertEquals(item.id(), new java.util.TreeMap<>(item.raw()).toString(), new java.util.TreeMap<>((Map<String, Object>) prologue.get("item")).toString());
        }
    }

    @Test
    public void skippingThePrologueNeverCountsAsCompletingIt() throws Exception {
        SabaccCampaign campaign = new SabaccCampaign(new SabaccCampaignDAO.InMemory(), CampaignBook.parse(BOOK),
                SabaccDealers.get(), new Random(1), () -> 1000L);
        campaign.setPrologue(PrologueBook.parse(PROLOGUE));
        List<String> events = new ArrayList<>();
        campaign.setEventListener((player, event) -> events.add(event));
        campaign.start("bill", false);
        campaign.prologueNext("bill", 0);
        Map<String, Object> view = campaign.prologueSkip("bill");
        assertNull(view.get("prologue"));
        assertEquals(false, view.get("prologueCompleted"));
        assertTrue(events.isEmpty());
        // and the campaign's own tables open after a skip
        assertNotNull(campaign.view("bill").get("chapters"));
    }

    @Test
    public void fleecedIsEarnedOnlyWhenTheLastTableIsPlayedThrough() throws Exception {
        SabaccCampaign campaign = new SabaccCampaign(new SabaccCampaignDAO.InMemory(), CampaignBook.parse(BOOK),
                SabaccDealers.get(), new Random(1), () -> 1000L);
        campaign.setPrologue(PrologueBook.parse(PROLOGUE));
        List<String> earned = new ArrayList<>();
        List<PrologueTable> opened = new ArrayList<>();
        campaign.setPrologueOpener((player, dealer, house, table) -> {
            table.setEarner(earned::add);
            opened.add(table);
            return "g" + opened.size();
        });
        campaign.start("bill", false);
        campaign.prologueNext("bill", 0);
        // Left before its last hand (the table timed out): nothing
        campaign.prologueSit("bill");
        opened.get(0).onTableEvent(null, "close", null);
        assertTrue(earned.isEmpty());
        // Played through: Fleeced
        campaign.prologueReplay("bill");
        campaign.prologueNext("bill", 0);
        campaign.prologueSit("bill");
        PrologueTable table = opened.get(1);
        table.settle(1, 1, null, 1);
        table.onTableEvent(null, "close", null);
        assertEquals(List.of(com.gempukku.swccgo.achievements.SabaccCampaignAwards.FLEECED), earned);
        // Skipped from the table: never
        campaign.prologueReplay("bill");
        campaign.prologueNext("bill", 0);
        campaign.prologueSit("bill");
        campaign.prologueSkip("bill");
        opened.get(2).settle(1, 1, null, 1);
        opened.get(2).onTableEvent(null, "close", null);
        assertEquals(1, earned.size());
    }

    @Test
    public void aScriptedTableGivesOnlyTheCampaignsAwards() {
        SabaccTable table = new SabaccTable(DEALER, SabaccVariant.CLOUD_CITY, true, 1, null, 1).withScripted(true);
        assertTrue(com.gempukku.swccgo.achievements.PlaysGroupAwards.atSabaccTable(table, PUNTER, com.gempukku.swccgo.achievements.SabaccCampaignAwards.FLEECED));
        for (String sabacc : com.gempukku.swccgo.achievements.PlaysGroupAwards.SABACC)
            assertFalse(sabacc, com.gempukku.swccgo.achievements.PlaysGroupAwards.atSabaccTable(table, PUNTER, sabacc));
        assertFalse(com.gempukku.swccgo.achievements.PlaysGroupAwards.atSabaccTable(table, DEALER, com.gempukku.swccgo.achievements.SabaccCampaignAwards.FLEECED));
    }

    @Test
    public void theShipsFixedNameComesFromThePrologue() {
        PrologueBook book = PrologueBook.parse("{\"ship\": {\"name\": \"Fool's Fortune\"}, \"sequence\": [{\"type\": \"scene\", \"beats\": []}]}");
        assertEquals("Fool's Fortune", book.ship().get("name"));
    }

    @Test
    public void aCampaignStartedBeforeThePrologueExistedCountsItAsPlayed() throws Exception {
        SabaccCampaignDAO.InMemory dao = new SabaccCampaignDAO.InMemory();
        dao.save("old", "{\"started\": true, \"purse\": 70, \"chapter\": \"one\", \"openChapters\": [\"one\"]}");
        SabaccCampaign campaign = new SabaccCampaign(dao, CampaignBook.parse(BOOK), SabaccDealers.get(), new Random(1), () -> 1000L);
        campaign.setPrologue(PrologueBook.parse(PROLOGUE));
        Map<String, Object> view = campaign.view("old");
        assertNull(view.get("prologue"));
        assertEquals(false, view.get("prologueCompleted"));
        assertEquals(70, view.get("purse"));
    }

    @Test
    public void aTableItemNeedsHandsAndEveryItemIsASceneOrATable() {
        try {
            PrologueBook.parse("{\"sequence\": [{\"type\": \"table\", \"id\": \"t\", \"dealer\": \"lando-light\", \"hands\": []}]}");
            fail("a table with no hands");
        } catch (IllegalArgumentException expected) {
        }
        try {
            PrologueBook.parse("{\"sequence\": [{\"type\": \"cutscene\"}]}");
            fail("an unknown item");
        } catch (IllegalArgumentException expected) {
        }
    }
}
