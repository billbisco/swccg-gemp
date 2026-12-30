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
 * and the money adds up from table to table (the beaten dealers in between included) to 30,000, down to nothing, and
 * on to a debt of 40,000 to Lando.
 */
public class SabaccPrologueContentTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String DEALER = "dealer";
    private static final String PUNTER = "punter";
    private static final boolean DEBUG = false;

    /** A hand as the story needs it: who wins with which totals (-1 for the loser of a perfect sabacc, which reveals at
     *  once), the bet, and the purse and the debt to Lando after it. */
    private record Played(String winner, float punter, float dealer, int bet, int purse, int debt) {
    }

    private static final Map<String, Played[]> EXPECTED = new LinkedHashMap<>();
    static {
        EXPECTED.put("technician", new Played[]{
                new Played(PUNTER, 11, 13, 100, 600, 0),
                new Played(PUNTER, 9, 8, 200, 800, 0)});
        EXPECTED.put("rystall-table", new Played[]{
                new Played(PUNTER, 11, 10, 400, 1200, 0),
                new Played(PUNTER, 10, 9, 800, 2000, 0),
                new Played(PUNTER, 10, 10, 1000, 3000, 0)});      // a tie won on fewer cards
        EXPECTED.put("lando-light-table", new Played[]{
                new Played(PUNTER, 11, 10, 1000, 8000, 0),
                new Played(PUNTER, 8, 14, 2000, 10000, 0),
                new Played(PUNTER, 11, -1, 3000, 16000, 0),       // perfect sabacc: double
                new Played(PUNTER, 12, 13, 4000, 20000, 0),       // both bust, the player by less
                new Played(PUNTER, 11, -1, 5000, 30000, 0)});     // perfect sabacc again: the peak
        EXPECTED.put("lando-dark-table", new Played[]{
                new Played(DEALER, 12, 10, 8000, 22000, 0),
                new Played(DEALER, 10, 10, 10000, 12000, 0),      // a tie lost on more cards
                new Played(DEALER, 9, 11, 12000, 0, 0),           // the whole purse
                new Played(DEALER, 8, 9, 20000, 0, 20000),        // Lando's marker
                new Played(DEALER, 10, 11, 20000, 0, 40000)});    // double or nothing, against the ship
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
        for (Object o : root.getJSONArray("sequence")) {
            JSONArray beats = ((JSONObject) o).getJSONArray("beats");
            if (beats == null)
                continue;
            for (Object b : beats) {
                JSONArray shown = ((JSONObject) b).getJSONArray("hand");
                if (shown == null)
                    continue;
                for (Object c : shown)
                    ids.add(String.valueOf(c));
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

    /** Each extra dealer stays pictured while the failed hand, the red loss, the dud, and the losing line play. */
    @Test
    public void eachExtraDealerLosesOnScreenBeforeSpeaking() throws Exception {
        JSONArray beats = null;
        for (Object o : JSON.parseObject(text()).getJSONArray("sequence")) {
            JSONObject item = (JSONObject) o;
            if ("lando-arrives".equals(item.getString("id")))
                beats = item.getJSONArray("beats");
        }
        assertNotNull(beats);
        String[] dealers = {"Chyler", "Barquin D'an", "Sergeant Edian", "Willrow Hood"};
        boolean[] light = {false, false, true, true};
        int at = 0;
        for (int d = 0; d < dealers.length; d++) {
            String dealer = dealers[d];
            while (at < beats.size() && !dealer.equals(beats.getJSONObject(at).getString("speaker")))
                at++;
            assertTrue(dealer + " is shown", at + 3 < beats.size());
            JSONObject picture = beats.getJSONObject(at);
            JSONObject hand = beats.getJSONObject(at + 1);
            JSONObject loss = beats.getJSONObject(at + 2);
            JSONObject speech = beats.getJSONObject(at + 3);
            assertEquals(dealer, picture.getString("speaker"));
            assertNotNull(dealer + " picture", picture.getString("portrait"));
            assertTrue(dealer + " picture stays in the table position", picture.getBooleanValue("table"));
            assertNull(dealer + " picture comes before the line", picture.getString("text"));
            assertEquals(dealer, hand.getString("speaker"));
            assertEquals(picture.getString("portrait"), hand.getString("portrait"));
            assertTrue(dealer + " hand keeps the table position", hand.getBooleanValue("table"));
            assertNotNull(dealer + " hand", hand.getJSONArray("hand"));
            assertTrue(dealer + " hand failed", hand.getString("total").contains("over"));
            assertOneSide(dealer, hand.getJSONArray("hand"), light[d]);
            assertEquals(dealer, loss.getString("speaker"));
            assertEquals(picture.getString("portrait"), loss.getString("portrait"));
            assertTrue(dealer + " loss keeps the table position", loss.getBooleanValue("table"));
            assertEquals(JSON.toJSONString(hand.getJSONArray("hand")), JSON.toJSONString(loss.getJSONArray("hand")));
            assertTrue(dealer + " loss flashes", loss.getBooleanValue("loss"));
            assertTrue(dealer + " dud", loss.getBooleanValue("dud"));
            assertEquals("shake", loss.getString("effect"));
            assertEquals("red", loss.getString("wash"));
            assertEquals(dealer, speech.getString("speaker"));
            assertEquals(picture.getString("portrait"), speech.getString("portrait"));
            assertTrue(dealer + " line keeps the table position", speech.getBooleanValue("table"));
            assertEquals(JSON.toJSONString(hand.getJSONArray("hand")), JSON.toJSONString(speech.getJSONArray("hand")));
            assertNotNull(dealer + " speaks after the loss", speech.getString("text"));
            assertEquals("red", speech.getString("wash"));
            at += 4;
        }
    }

    private static void assertOneSide(String dealer, JSONArray hand, boolean light) {
        for (Object id : hand) {
            var card = LIBRARY.getSwccgoCardBlueprint(id.toString());
            assertNotNull(dealer + " card " + id, card);
            assertEquals(dealer + " card " + id + " side", light ? com.gempukku.swccgo.common.Side.LIGHT : com.gempukku.swccgo.common.Side.DARK, card.getSide());
        }
    }

    /** You land on Platform 327 and play the technician there (your ship behind them), meet Rystall in the plaza, and only then see the Casino. */
    @Test
    public void theFirstTablesStandWhereTheStoryIs() throws Exception {
        PrologueBook book = PrologueBook.parse(text());
        String[][] places = {
                {"technician", "Cloud City: Platform 327", "lucky-break.jpg"},
                {"rystall-table", "Cloud City: Downtown Plaza", "downtown-plaza.jpg"},
                {"lando-light-table", "Cloud City: Casino", "casino-light.jpg"}};
        for (String[] place : places) {
            PrologueBook.Item item = book.item(place[0]);
            SabaccDealers.Dealer dealer = SabaccDealers.get().byId(item.table().dealerId());
            PrologueTable table = new PrologueTable(item, dealer, PUNTER, t -> { });
            assertEquals(place[0], place[1], table.getLairTitle());
            assertEquals(place[0], "images/sabacc/prologue/" + place[2], item.table().background());
            com.gempukku.swccgo.game.SwccgCardBlueprint site = LIBRARY.getSwccgoCardBlueprint(table.getLair());
            assertTrue(site.getTitle() + " is " + place[1], site.getTitle().startsWith(place[1]));
            assertEquals(place[0] + ": a site of the dealer's side", dealer.getSide(), site.getSide().name());
            assertTrue(place[0] + ": the site is in the dealer's deck", table.dealerDeck().getCards().contains(table.getLair()));
        }
    }

    /** Between two tables a scene's credits counter runs on from the last purse, step by step, to the next one. */
    @Test
    public void theDealersCounterRunsFromPurseToPurse() throws Exception {
        List<PrologueBook.Item> sequence = PrologueBook.parse(text()).sequence();
        int counted = 0;
        for (int i = 1; i < sequence.size() - 1; i++) {
            PrologueBook.Item item = sequence.get(i);
            if (item.isTable())
                continue;
            Played[] before = EXPECTED.get(sequence.get(i - 1).id());
            int purse = before[before.length - 1].purse(); // each table starts where the last one, and the scene after it, ended
            for (Object o : item.raw().getJSONArray("beats")) {
                JSONObject counter = ((JSONObject) o).getJSONObject("purse");
                if (counter == null)
                    continue;
                assertEquals(item.id() + " counts on", purse, counter.getIntValue("from"));
                assertTrue(item.id() + " counts up", counter.getIntValue("to") > purse);
                purse = counter.getIntValue("to");
                counted++;
            }
            assertEquals(item.id() + " ends on the next table's purse", sequence.get(i + 1).table().purse(), purse);
        }
        assertEquals("four beaten dealers", 4, counted);
    }

    /** One spelling of a name per portrait up to the lift-off, so the right person is lit; Bom Vimdin's plate says what he is. */
    @Test
    public void everyFaceHasOneName() throws Exception {
        Map<String, String> names = new HashMap<>();
        for (PrologueBook.Item item : PrologueBook.parse(text()).sequence()) {
            List<JSONObject> scenes = new ArrayList<>();
            if (!item.isTable())
                scenes.add(item.raw());
            else
                for (PrologueBook.Hand hand : item.table().hands())
                    if (hand.sceneAfter() != null)
                        scenes.add(hand.sceneAfter());
            for (JSONObject scene : scenes)
                for (Object o : scene.getJSONArray("beats")) {
                    JSONObject beat = (JSONObject) o;
                    if (beat.containsKey("flight") && "exile".equals(item.id()))
                        break; // the desert is told on its own
                    if (beat.getString("portrait") != null)
                        assertName(names, beat.getString("portrait"), beat.getString("speaker"));
                    if (beat.getJSONArray("cast") != null)
                        for (Object p : beat.getJSONArray("cast"))
                            assertName(names, ((JSONObject) p).getString("portrait"), ((JSONObject) p).getString("name"));
                }
        }
        assertEquals("Bom Vimdin, Advosze", names.get("images/sabacc/people/bom.jpg"));
    }

    private static void assertName(Map<String, String> names, String portrait, String name) {
        String known = names.putIfAbsent(portrait, name);
        assertTrue(portrait + " is " + known + " and " + name, known == null || known.equals(name));
    }

    @Test
    public void everyScriptedTablePlaysAsWritten() throws Exception {
        PrologueBook book = PrologueBook.parse(text());
        Set<String> played = new LinkedHashSet<>();
        int purseAfter = -1, hands = 0, lastDebt = 0;
        for (PrologueBook.Item item : book.sequence()) {
            if (!item.isTable())
                continue;
            Played[] expected = EXPECTED.get(item.id());
            assertNotNull("an expected result for table " + item.id(), expected);
            purseAfter = play(item, expected);
            hands += expected.length;
            lastDebt = expected[expected.length - 1].debt();
            played.add(item.id());
        }
        assertEquals(EXPECTED.keySet(), played);
        assertEquals("the last hand leaves nothing", 0, purseAfter);
        assertEquals("and a debt the ship doesn't cover", 40000, lastDebt);
        assertTrue("14 to 16 hands, no more", hands >= 14 && hands <= 16);
    }

    /** "One house rule: no wild cards" is true at Lando's tables: neither side is dealt one, and his rules panel says so. */
    @Test
    public void landosTablesHaveNoWildCards() throws Exception {
        int tables = 0;
        for (PrologueBook.Item item : PrologueBook.parse(text()).sequence()) {
            if (!item.isTable() || !item.table().dealerId().startsWith("lando"))
                continue;
            tables++;
            assertEquals("No wild cards at Lando's table", item.raw().getString("wild"));
            for (PrologueBook.Hand hand : item.table().hands()) {
                List<String> cards = new ArrayList<>(hand.punterCards());
                cards.addAll(hand.dealerCards());
                if (hand.cheat() != null)
                    cards.add(hand.cheat().in());
                for (String card : cards) {
                    String title = LIBRARY.getSwccgoCardBlueprint(card).getTitle();
                    assertFalse(item.id() + ": " + title + " is wild", title.startsWith("Lando Calrissian") || title.equals("Weather Vane"));
                }
            }
        }
        assertEquals(2, tables);
    }

    /** Each side is dealt cards of its own side of the Force, and a line that could never be said isn't in the script. */
    @Test
    public void theHandsAreDealtFromTheRightDecksAndEveryLineIsHeard() throws Exception {
        for (PrologueBook.Item item : PrologueBook.parse(text()).sequence()) {
            if (!item.isTable())
                continue;
            com.gempukku.swccgo.common.Side dealers = com.gempukku.swccgo.common.Side.valueOf(SabaccDealers.get().byId(item.table().dealerId()).getSide());
            for (int i = 0; i < item.table().hands().size(); i++) {
                PrologueBook.Hand hand = item.table().hands().get(i);
                for (String card : hand.dealerCards())
                    assertEquals(item.id() + " dealer's " + card, dealers, LIBRARY.getSwccgoCardBlueprint(card).getSide());
                for (String card : hand.punterCards())
                    assertNotEquals(item.id() + " player's " + card, dealers, LIBRARY.getSwccgoCardBlueprint(card).getSide());
                // "open" is said once, as the table opens
                assertTrue(item.id() + " hand " + (i + 1) + " says \"open\"", i == 0 || !hand.says().containsKey("open"));
            }
        }
    }

    /** The ship is put up against the debt: the counter under its picture shows the same credits the hand plays for. */
    @Test
    public void theShipIsStakedForWhatTheHandIsWorth() throws Exception {
        List<PrologueBook.Hand> hands = PrologueBook.parse(text()).item("lando-dark-table").table().hands();
        PrologueBook.Hand last = hands.get(hands.size() - 1), marker = hands.get(hands.size() - 2);
        int counted = 0;
        for (Object beat : marker.sceneAfter().getJSONArray("beats")) {
            JSONObject stake = ((JSONObject) beat).getJSONObject("stake");
            if (stake != null)
                counted = stake.getIntValue("credits");
        }
        assertEquals(marker.marker(), counted);
        assertEquals(last.addToPurse(), counted);
        assertEquals(last.bet(), counted);
    }

    /** Plays one scripted table on the real engine, following the coach; returns the punter's purse at the end. */
    private static int play(PrologueBook.Item item, Played[] expected) throws Exception {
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
        List<Integer> bets = new ArrayList<>(), purses = new ArrayList<>(), debts = new ArrayList<>();
        SabaccTable table = new SabaccTable(DEALER, dealer.getVariant(), true, 1, new SabaccTableListener() {
            @Override
            public int balance(String punterId) {
                return script.balance(punterId);
            }

            @Override
            public int beforeBet(String punterId, int balance) {
                return script.beforeBet(punterId, balance);
            }

            @Override
            public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
                results.add(result);
                bets.add(bet);
                int purse = script.settle(handNumber, bet, result, change);
                purses.add(purse);
                debts.add(script.debt());
                return purse;
            }

            @Override
            public void onTableEvent(com.gempukku.swccgo.game.SwccgGame g, String event, SabaccHandResult result) {
                script.onTableEvent(g, event, result);
            }

            @Override
            public String currency() {
                return script.currency();
            }
        }, script.handCount()).withDealerCharacter(dealer.getName()).withLair(script.getLair())
                .withMaximumBet(1_000_000).withHousePays(1.0).withChance(() -> 0.0).withHandHook(script).withScripted(true);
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
                assertNull(item.id() + ": nothing gives the cheat away before the reveal", table.getLastSwap());
                assertTrue(item.id() + ": the table seems stuck", ++decisions < 2000);
            }
            game.carryOutPendingActionsUntilDecisionNeeded();
        }

        assertEquals(item.id() + ": every scripted hand was played", expected.length, results.size());
        for (int i = 0; i < expected.length; i++) {
            SabaccHandResult r = results.get(i);
            String where = item.id() + " hand " + (i + 1);
            Played e = expected[i];
            assertEquals(where + " winner (" + r.puntersTotal() + " v " + r.dealersTotal() + ", " + r.puntersCards() + " v " + r.dealersCards() + ")", e.winner(), r.winner());
            assertEquals(where + " punter's total", e.punter(), r.puntersTotal(), 0.01);
            assertEquals(where + " dealer's total", e.dealer(), r.dealersTotal(), 0.01);
            assertEquals(where + " bet", e.bet(), (int) bets.get(i));
            assertEquals(where + " bet as the script writes it", item.table().hands().get(i).bet(), (int) bets.get(i));
            assertEquals(where + " purse after", e.purse(), (int) purses.get(i));
            assertEquals(where + " debt after", e.debt(), (int) debts.get(i));
        }
        assertTrue(item.id() + ": the table told the campaign it closed", closed[0]);
        PrologueBook.Hand last = item.table().hands().get(expected.length - 1);
        if (last.cheat() == null) {
            assertFalse(SabaccTableView.lastResult(table).containsKey("swap"));
        } else {
            assertSwap(item.id(), table, 0, "5_159", "1_274");
            for (com.gempukku.swccgo.logic.sabacc.SabaccSay say : table.getSays())
                assertFalse("not said ahead of the page's showdown: " + say.text(), say.text().contains("Eleven") || say.text().contains("too quickly"));
        }
        return script.balance(PUNTER);
    }

    /** What the page gets to show 10 against 10, then Lando's 5 turning into a 6 where it lies. */
    @SuppressWarnings("unchecked")
    static void assertSwap(String where, SabaccTable table, int index, String out, String in) {
        Map<String, Object> result = SabaccTableView.lastResult(table);
        Map<String, Object> swap = (Map<String, Object>) result.get("swap");
        assertNotNull(where + ": the changed card is shown", swap);
        assertEquals(where, index, swap.get("index"));
        Map<String, Object> from = (Map<String, Object>) swap.get("from"), to = (Map<String, Object>) swap.get("to");
        assertEquals(where, out, from.get("blueprintId"));
        assertEquals(where, 5, from.get("value"));
        assertEquals(where, in, to.get("blueprintId"));
        assertEquals(where, 6, to.get("value"));
        assertEquals(where, 10, swap.get("totalBefore"));
        assertEquals(where, 11, swap.get("totalAfter"));
        assertEquals(where, "Lando's hands move a little too quickly...", swap.get("tell"));
        assertEquals(where + ": 10 for the player", 10f, (Float) result.get("punterTotal"), 0.01);
        List<Map<String, Object>> cards = (List<Map<String, Object>>) result.get("dealerCards");
        assertEquals(where + ": the new card lies where the old one did", to, cards.get(index));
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
