package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.sabacc.ScriptedSabaccAi;
import com.gempukku.swccgo.game.PhysicalCard;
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
import com.gempukku.swccgo.sabacc.campaign.PrologueBook;
import com.gempukku.swccgo.sabacc.campaign.PrologueTable;
import org.junit.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

/**
 * The Sabacc campaign's real prologue (swccg-guild/work#1829, prologue.json): every card it names exists, every
 * scripted table deals and ends exactly as the script says on the real engine, the coach's every step can be done,
 * and the money adds up from table to table to the 45-credit all in.
 */
public class SabaccPrologueContentTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String DEALER = "dealer";
    private static final String PUNTER = "punter";
    private static final boolean DEBUG = false;

    /** Expected result of each scripted hand: winner, punter's total, dealer's total (-1 for the loser of a perfect sabacc, which reveals at once). */
    private static final Map<String, Object[][]> EXPECTED = new LinkedHashMap<>();
    static {
        EXPECTED.put("technician", new Object[][]{{PUNTER, 11f, 13f}, {PUNTER, 9f, 12f}});
        EXPECTED.put("rystall-table", new Object[][]{{PUNTER, 11f, 10f}, {PUNTER, 10f, 9f}});
        EXPECTED.put("lando-light-table", new Object[][]{{PUNTER, 11f, 10f}, {PUNTER, 11f, -1f}});
        EXPECTED.put("lando-dark-table", new Object[][]{{DEALER, 12f, 10f}, {DEALER, -1f, 11f}, {DEALER, 10f, 11f}});
    }

    private static String text() throws Exception {
        try (InputStream in = SabaccPrologueContentTests.class.getResourceAsStream("/sabacc/prologue.json")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    public void everyCardThePrologueNamesExists() throws Exception {
        String json = text();
        Set<String> ids = new TreeSet<>();
        // Scenes show the picture cut out of a card, never the whole card (Bill, 25 Dec 2026)
        assertFalse("no whole cards in the prologue's scenes", json.contains("\"card:"));
        try (InputStream in = SabaccPrologueContentTests.class.getResourceAsStream("/sabacc/last-stand.json")) {
            assertFalse("no whole cards in Lando's last stand", new String(in.readAllBytes(), StandardCharsets.UTF_8).contains("\"card:"));
        }
        JSONObject root = JSON.parseObject(json);
        for (Object o : root.getJSONArray("sequence")) {
            JSONObject item = (JSONObject) o;
            JSONArray hands = item.getJSONArray("hands");
            if (hands == null)
                continue;
            for (Object h : hands) {
                JSONObject hand = (JSONObject) h;
                for (String side : new String[]{"punter", "dealer"})
                    for (Object c : hand.getJSONArray(side))
                        ids.add(String.valueOf(c));
                JSONObject cheat = hand.getJSONObject("cheat");
                if (cheat != null) {
                    ids.add(cheat.getString("out"));
                    ids.add(cheat.getString("in"));
                }
            }
        }
        assertTrue(ids.size() > 20);
        // Every picture the prologue names is in the web root
        java.io.File web = new java.io.File("../gemp-swccg-async/src/main/web");
        if (web.isDirectory()) {
            Matcher pics = Pattern.compile("\"(images/[^\"]+)\"").matcher(json);
            while (pics.find())
                assertTrue("picture " + pics.group(1) + " exists", new java.io.File(web, pics.group(1)).isFile());
        }
        for (String id : ids)
            assertNotNull("card " + id + " exists", LIBRARY.getSwccgoCardBlueprint(id));
        assertFalse("no «» marks", json.contains("\u00ab") || json.contains("\u00bb"));
        assertFalse("no placeholder text left", json.contains("(placeholder)"));
        assertEquals("the Lucky Break", PrologueBook.parse(json).ship().get("name"));
    }

    @Test
    public void everyScriptedTablePlaysAsWritten() throws Exception {
        PrologueBook book = PrologueBook.parse(text());
        Set<String> played = new LinkedHashSet<>();
        int purseAfter = -1;
        for (PrologueBook.Item item : book.sequence()) {
            if (!item.isTable())
                continue;
            Object[][] expected = EXPECTED.get(item.id());
            assertNotNull("an expected result for table " + item.id(), expected);
            if (purseAfter >= 0)
                assertEquals("table " + item.id() + " starts with what the last one ended on", purseAfter, item.table().purse());
            purseAfter = play(item, expected);
            played.add(item.id());
        }
        assertEquals(EXPECTED.keySet(), played);
        assertEquals("the all in loses everything", 0, purseAfter);
    }

    /** Plays one scripted table on the real engine, following the coach; returns the punter's purse at the end. */
    private static int play(PrologueBook.Item item, Object[][] expected) throws Exception {
        SabaccDealers.Dealer dealer = SabaccDealers.get().byId(item.table().dealerId());
        SabaccDealers.Dealer house = SabaccDealers.get().byId(item.table().playerDeckId());
        assertNotNull("dealer " + item.table().dealerId(), dealer);
        assertNotNull("player deck " + item.table().playerDeckId(), house);
        boolean[] closed = {false};
        PrologueTable script = new PrologueTable(item, dealer, PUNTER, t -> closed[0] = true);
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
        SabaccTable table = new SabaccTable(DEALER, dealer.getVariant(), true, 1, new SabaccTableListener() {
            @Override
            public int balance(String punterId) {
                return script.balance(punterId);
            }

            @Override
            public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
                results.add(result);
                return script.settle(handNumber, bet, result, change);
            }

            @Override
            public void onTableEvent(com.gempukku.swccgo.game.SwccgGame g, String event, SabaccHandResult result) {
                script.onTableEvent(g, event, result);
            }

            @Override
            public String currency() {
                return script.currency();
            }
        }, script.handCount()).withDealerCharacter(dealer.getName()).withLair(dealer.getLair())
                .withMaximumBet(1_000_000).withHousePays(1.0).withChance(() -> 0.0).withHandHook(script);
        script.setTable(table);
        game.setSabaccTable(table);
        ScriptedSabaccAi dealerAi = new ScriptedSabaccAi(script);
        dealerAi.setGame(game);
        game.startGame();

        int decisions = 0;
        while (game.getWinner() == null) {
            Set<String> waiting = feedback.getUsersPendingDecision();
            assertFalse(item.id() + ": no decision pending but the table has not closed", waiting.isEmpty());
            for (String player : new ArrayList<>(waiting)) {
                AwaitingDecision decision = feedback.getAwaitingDecision(player);
                if (decision == null)
                    continue;
                String answer;
                if (DEALER.equals(player)) {
                    answer = dealerAi.decide(player, decision, game.getGameState());
                } else {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> step = (Map<String, Object>) script.view().get("step");
                    String family = family(decision);
                    if (step != null && family != null && family.equals(familyOf(String.valueOf(step.get("do"))))) {
                        answer = right(game, decision, String.valueOf(step.get("do")), (String) step.get("answer"));
                    } else {
                        answer = plain(decision);
                    }
                    String refusal = script.refuse(game, player, decision, answer);
                    assertNull(item.id() + ": the coached move \"" + answer + "\" for \"" + decision.getText() + "\" is accepted", refusal);
                }
                if (DEBUG)
                    System.out.println("DBG " + item.id() + " " + player + " [" + decision.getDecisionType() + "] " + decision.getText() + " -> " + answer + " " + d(decision));
                feedback.participantDecided(player);
                try {
                    decision.decisionMade(answer);
                } catch (DecisionResultInvalidException e) {
                    throw new AssertionError(item.id() + ": " + player + " answered \"" + answer + "\" to \"" + decision.getText() + "\"", e);
                }
                assertTrue(item.id() + ": the table seems stuck", ++decisions < 2000);
            }
            game.carryOutPendingActionsUntilDecisionNeeded();
        }

        assertEquals(item.id() + ": every scripted hand was played", expected.length, results.size());
        for (int i = 0; i < expected.length; i++) {
            SabaccHandResult r = results.get(i);
            String where = item.id() + " hand " + (i + 1);
            assertEquals(where + " winner (" + r.puntersTotal() + " v " + r.dealersTotal() + ", " + r.puntersCards() + " v " + r.dealersCards() + ")", expected[i][0], r.winner());
            assertEquals(where + " punter's total", (float) expected[i][1], r.puntersTotal(), 0.01);
            assertEquals(where + " dealer's total", (float) expected[i][2], r.dealersTotal(), 0.01);
        }
        assertTrue(item.id() + ": the table told the campaign it closed", closed[0]);
        return script.balance(PUNTER);
    }

    private static String d(AwaitingDecision d) {
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, String[]> e : d.getDecisionParameters().entrySet())
            b.append(e.getKey()).append('=').append(Arrays.toString(e.getValue())).append(' ');
        return b.toString();
    }

    private static String family(AwaitingDecision d) {
        String text = d.getText() == null ? "" : d.getText();
        switch (d.getDecisionType()) {
            case INTEGER:
                return text.contains("choose your bet") ? "bet" : text.startsWith("Choose wild card value") ? "wild" : null;
            case MULTIPLE_CHOICE:
                if (text.startsWith("Do you want to draw another sabacc card"))
                    return "drawOrStand";
                if (text.startsWith("Do you want use") && text.contains("as a wild card"))
                    return "useWild";
                if (text.contains("as the clone card value"))
                    return "cloneValue";
                return null;
            case CARD_SELECTION:
            case ARBITRARY_CARDS:
                if (text.startsWith("Choose card to set sabacc value"))
                    return "pick";
                if (text.startsWith("Choose card to clone value"))
                    return "cloneOf";
                return null;
            default:
                return null;
        }
    }

    private static String familyOf(String kind) {
        return "draw".equals(kind) || "stand".equals(kind) ? "drawOrStand" : kind;
    }

    private static int index(AwaitingDecision d, String option) {
        String[] results = d.getDecisionParameters().get("results");
        for (int i = 0; i < results.length; i++)
            if (results[i].trim().equalsIgnoreCase(option))
                return i;
        throw new AssertionError("no " + option + " in " + Arrays.toString(results));
    }

    private static String right(DefaultSwccgGame game, AwaitingDecision d, String kind, String answer) {
        switch (kind) {
            case "draw":
                return String.valueOf(index(d, "Yes"));
            case "stand":
                return String.valueOf(index(d, "No"));
            case "useWild":
            case "cloneValue":
                return String.valueOf(index(d, answer == null ? "Yes" : answer));
            case "bet":
                return "all".equals(answer) ? d.getDecisionParameters().get("max")[0] : answer;
            case "pick":
            case "cloneOf": {
                for (String id : d.getDecisionParameters().get("cardId")) {
                    PhysicalCard card = game.getGameState().findCardById(Integer.parseInt(id));
                    if (card != null && card.getBlueprintId(true).replace("*", "").equals(answer))
                        return id;
                }
                throw new AssertionError("no " + answer + " to choose for \"" + d.getText() + "\"");
            }
            default:
                return answer;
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
}
