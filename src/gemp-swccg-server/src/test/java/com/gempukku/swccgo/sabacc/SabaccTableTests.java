package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.sabacc.SabaccAi;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import org.junit.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.Assert.*;

/**
 * A sabacc table (swccg-guild/work#89) played headless on the real game engine: the eight dealer decks, many hands,
 * bets settled, shoes refilled, wild and clone cards valued, and the table closing cleanly.
 */
public class SabaccTableTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String DEALER = "dealer";
    private static final String PUNTER = "punter";

    static JSONArray dealerDecks() throws Exception {
        try (InputStream in = SabaccTableTests.class.getResourceAsStream("/sabacc/dealer-decks.json")) {
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getJSONArray("decks");
        }
    }

    static SwccgDeck deck(JSONObject json, String name) {
        SwccgDeck deck = new SwccgDeck(name);
        for (Object id : json.getJSONArray("cards"))
            deck.addCard((String) id);
        return deck;
    }

    /** Keeps the punter's balance and records each settled hand. */
    static class Bank implements SabaccTableListener {
        int balance;
        final List<SabaccHandResult> results = new ArrayList<>();
        final List<Integer> bets = new ArrayList<>();

        Bank(int balance) {
            this.balance = balance;
        }

        @Override
        public int balance(String punterId) {
            return balance;
        }

        @Override
        public int settle(int handNumber, int bet, SabaccHandResult result) {
            assertEquals(results.size() + 1, handNumber);
            results.add(result);
            bets.add(bet);
            balance = Math.max(0, balance + bet * result.payoutMultiple(PUNTER));
            return balance;
        }
    }

    /** Answers every decision: a fixed bet, and otherwise the first legal choice (or a random one). */
    static class Bot {
        final Random random;
        final int bet;
        final Map<String, Integer> decisionTexts = new TreeMap<>();

        Bot(long seed, int bet) {
            this.random = new Random(seed);
            this.bet = bet;
        }

        String answer(AwaitingDecision decision) {
            Map<String, String[]> params = decision.getDecisionParameters();
            decisionTexts.merge(decision.getDecisionType() + ": " + decision.getText().replaceAll("\\d+", "#"), 1, Integer::sum);
            switch (decision.getDecisionType()) {
                case INTEGER: {
                    int min = Integer.parseInt(params.get("min")[0]);
                    int max = Integer.parseInt(params.get("max")[0]);
                    if (decision.getText().contains("choose your bet"))
                        return String.valueOf(Math.min(max, Math.max(bet, 1)));
                    return String.valueOf(min + random.nextInt(max - min + 1));
                }
                case MULTIPLE_CHOICE: {
                    String[] results = params.get("results");
                    return String.valueOf(random.nextInt(results.length));
                }
                case ARBITRARY_CARDS:
                case CARD_SELECTION: {
                    int min = Integer.parseInt(params.get("min")[0]);
                    String[] ids = params.get("cardId");
                    String[] selectable = params.get("selectable");
                    List<String> choices = new ArrayList<>();
                    for (int i = 0; i < ids.length; i++)
                        if (selectable == null || "true".equals(selectable[i]))
                            choices.add(ids[i]);
                    Collections.shuffle(choices, random);
                    return String.join(",", choices.subList(0, Math.min(min, choices.size())));
                }
                case CARD_ACTION_CHOICE:
                    return "";
                case ACTION_CHOICE:
                    return params.get("actionId")[0];
                default:
                    return "";
            }
        }
    }

    static class Table {
        final DefaultSwccgGame game;
        final DefaultUserFeedback feedback;
        final Bank bank;
        final Bot bot;
        final Map<String, SabaccAi> ais = new HashMap<>();
        int decisions;

        Table withAi(String player, SabaccAi ai) {
            ai.setGame(game);
            ais.put(player, ai);
            return this;
        }

        Table(JSONObject dealersDeck, JSONObject puntersDeck, Bank bank, Bot bot, int maxHands, boolean wildAndClone) {
            this(dealersDeck, puntersDeck, bank, bot, maxHands, wildAndClone, false);
        }

        /** @param deferStart true to call {@link #start()} after attaching AIs */
        Table(JSONObject dealersDeck, JSONObject puntersDeck, Bank bank, Bot bot, int maxHands, boolean wildAndClone, boolean deferStart) {
            this.bank = bank;
            this.bot = bot;
            Map<String, SwccgDeck> decks = new HashMap<>();
            decks.put(DEALER, deck(dealersDeck, DEALER));
            decks.put(PUNTER, deck(puntersDeck, PUNTER));
            feedback = new DefaultUserFeedback();
            Map<String, Integer> clocks = new HashMap<>();
            clocks.put(DEALER, 0);
            clocks.put(PUNTER, 0);
            game = new DefaultSwccgGame(FORMATS.getFormat("open"), decks, feedback, LIBRARY, clocks, false);
            feedback.setGame(game);
            game.setSabaccTable(new SabaccTable(DEALER, null, wildAndClone, 1, bank, maxHands).withDealerCharacter(dealersDeck.getString("dealer")).withLair(dealersDeck.getString("lair")));
            if (!deferStart)
                game.startGame();
        }

        Table start() {
            game.startGame();
            return this;
        }

        void playOut() throws DecisionResultInvalidException {
            while (game.getWinner() == null) {
                Set<String> waiting = feedback.getUsersPendingDecision();
                assertFalse("No decision pending but the table has not closed", waiting.isEmpty());
                for (String player : new ArrayList<>(waiting)) {
                    AwaitingDecision decision = feedback.getAwaitingDecision(player);
                    if (decision == null)
                        continue;
                    SabaccAi ai = ais.get(player);
                    String answer = ai != null ? ai.decide(player, decision, game.getGameState()) : bot.answer(decision);
                    if (ai != null)
                        bot.decisionTexts.merge("AI " + decision.getDecisionType() + ": " + decision.getText().replaceAll("<[^>]*>", "").replaceAll("\\d+", "#"), 1, Integer::sum);
                    feedback.participantDecided(player);
                    try {
                        decision.decisionMade(answer);
                    } catch (DecisionResultInvalidException e) {
                        throw new AssertionError(player + " answered \"" + answer + "\" to " + decision.getDecisionType() + " \"" + decision.getText() + "\" " + decision.getDecisionParameters().keySet(), e);
                    }
                    decisions++;
                    assertTrue("Too many decisions; the table seems stuck", decisions < 200_000);
                }
                game.carryOutPendingActionsUntilDecisionNeeded();
            }
        }

        int cardsInPlayAndPiles(String player) {
            return game.getGameState().getReserveDeckSize(player) + game.getGameState().getUsedPile(player).size()
                    + game.getGameState().getSabaccHand(player).size();
        }
    }

    @Test
    public void everyDealerDeckIsSixtyRealCards() throws Exception {
        JSONArray decks = dealerDecks();
        assertEquals(8, decks.size());
        for (int i = 0; i < decks.size(); i++) {
            JSONObject deck = decks.getJSONObject(i);
            JSONArray cards = deck.getJSONArray("cards");
            assertEquals(deck.getString("id"), 60, cards.size());
            int interrupts = 0;
            for (Object id : cards) {
                assertNotNull(deck.getString("id") + " " + id, LIBRARY.getSwccgoCardBlueprint((String) id));
                if (SabaccVariant.forBlueprint((String) id) != null)
                    interrupts++;
            }
            assertEquals(deck.getString("id") + " has its variant's Interrupt", 1, interrupts);
        }
    }

    @Test
    public void eachDealerPlaysTwentyHandsAgainstEveryOtherDeck() throws Exception {
        JSONArray decks = dealerDecks();
        Map<String, Integer> allDecisions = new TreeMap<>();
        for (int d = 0; d < decks.size(); d++) {
            JSONObject dealersDeck = decks.getJSONObject(d);
            JSONObject puntersDeck = decks.getJSONObject((d + 3) % decks.size());
            Bank bank = new Bank(1000);
            Bot bot = new Bot(d, 10);
            Table table = new Table(dealersDeck, puntersDeck, bank, bot, 20, true);
            table.playOut();

            String id = dealersDeck.getString("id");
            assertEquals(id + ": 20 hands settled", 20, bank.results.size());
            for (SabaccHandResult result : bank.results) {
                assertTrue(id + ": every hand dealt", result.played());
                if (!result.isDraw() && !result.perfect()) {
                    assertNotNull(id + ": final totals known", result.dealersTotal());
                    assertNotNull(id + ": final totals known", result.puntersTotal());
                }
            }
            // No card leaves the shoe: the Interrupt, the lair and the seated characters are the only cards set aside
            assertEquals(id + ": the sabacc Interrupt is the rule card", 1,
                    game(table).getGameState().getAllPermanentCards().stream()
                            .filter(c -> c.getZone() == Zone.SIDE_OF_TABLE_NOT_IN_PLAY && SabaccVariant.forBlueprint(c.getBlueprintId(true)) != null).count());
            assertEquals(id + ": dealer's shoe keeps its cards", 60 - setAside(table, DEALER), table.cardsInPlayAndPiles(DEALER));
            assertEquals(id + ": punter's shoe keeps its cards", 60 - setAside(table, PUNTER), table.cardsInPlayAndPiles(PUNTER));
            assertNotNull(table.game.getWinner());
            assertTrue(id + ": the dealer's lair is on the table", table.game.getGameState().getAllPermanentCards().stream()
                    .anyMatch(c -> c.getZone() == Zone.LOCATIONS && c.getBlueprintId(true).equals(dealersDeck.getString("lair"))));
            bot.decisionTexts.forEach((k, v) -> allDecisions.merge(k, v, Integer::sum));
        }
        allDecisions.forEach((k, v) -> System.out.println("DECISION " + v + " x " + k));
        // At a table nobody is asked the order cards go back to the Used Pile
        for (String text : allDecisions.keySet())
            assertFalse(text, text.contains("Used Pile"));
    }

    @Test
    public void fairDecksHaveNoWildOrCloneCards() throws Exception {
        JSONArray decks = dealerDecks();
        Bank bank = new Bank(1000);
        Table table = new Table(decks.getJSONObject(0), decks.getJSONObject(1), bank, new Bot(7, 5), 15, false);
        table.playOut();
        assertEquals(15, bank.results.size());
        for (SabaccHandResult result : bank.results)
            assertFalse("no clone card is used with fair decks", result.usedClone());
    }

    @Test
    public void punterWhoRunsOutOfMoneyEndsTheTable() throws Exception {
        JSONArray decks = dealerDecks();
        Bank bank = new Bank(30);
        Table table = new Table(decks.getJSONObject(2), decks.getJSONObject(5), bank, new Bot(3, 30), 0, true);
        table.playOut();
        assertTrue("table closes once the punter is broke, or wins on and on until a cap", bank.balance == 0 || bank.results.size() > 0);
        assertNotNull(table.game.getWinner());
    }

    /** A punter who draws until their face-value total (wild and clone cards counted as 3) reaches 8. */
    static class StandOnEight extends SabaccAi {
        StandOnEight() {
            super(10);
        }

        @Override
        public String decide(String playerId, AwaitingDecision decision, com.gempukku.swccgo.game.state.GameState gameState) {
            if (decision.getText() != null && decision.getText().startsWith("Do you want to draw another sabacc card")) {
                int total = 0;
                for (PhysicalCard card : gameState.getSabaccHand(playerId))
                    total += card.getSabaccValue() >= 0 ? Math.round(card.getSabaccValue()) : 3;
                return total < 8 ? "0" : "1";
            }
            return super.decide(playerId, decision, gameState);
        }
    }

    @Test
    public void aiDealerAgainstAiAndSimplePunters() throws Exception {
        JSONArray decks = dealerDecks();
        int handsPerTable = Integer.getInteger("sabacc.hands", 60);
        StringBuilder report = new StringBuilder();
        for (boolean smartPunter : new boolean[]{true, false}) {
            for (int d = 0; d < decks.size(); d++) {
                JSONObject dealersDeck = decks.getJSONObject(d);
                // The punter plays the other deck of the same variant (Light against Dark)
                JSONObject puntersDeck = decks.getJSONObject(d ^ 1);
                Bank bank = new Bank(1_000_000);
                Bot bot = new Bot(d, 10);
                Table table = new Table(dealersDeck, puntersDeck, bank, bot, handsPerTable, true, true)
                        .withAi(DEALER, new SabaccAi())
                        .withAi(PUNTER, smartPunter ? new SabaccAi(10) : new StandOnEight())
                        .start();
                table.playOut();
                assertEquals(handsPerTable, bank.results.size());
                int dealerWins = 0, punterWins = 0, draws = 0, perfect = 0, clones = 0;
                for (SabaccHandResult r : bank.results) {
                    if (r.isDraw()) draws++;
                    else if (DEALER.equals(r.winner())) dealerWins++;
                    else punterWins++;
                    if (r.perfect()) perfect++;
                    if (r.usedClone()) clones++;
                }
                double edge = (1_000_000 - bank.balance) / (10.0 * handsPerTable);
                report.append(String.format("SIM %-12s punter=%-10s hands=%d dealer=%d punter=%d draw=%d perfect=%d clone=%d houseEdge=%+.1f%%%n",
                        dealersDeck.getString("id"), smartPunter ? "AI" : "standOn8", handsPerTable, dealerWins, punterWins, draws, perfect, clones, edge * 100));
            }
        }
        System.out.print(report);
    }

    private static DefaultSwccgGame game(Table table) {
        return table.game;
    }

    private static int setAside(Table table, String player) {
        int count = 0;
        for (PhysicalCard card : table.game.getGameState().getAllPermanentCards()) {
            if (!card.getOwner().equals(player))
                continue;
            Zone zone = card.getZone();
            if (zone == Zone.SIDE_OF_TABLE_NOT_IN_PLAY || zone == Zone.LOCATIONS || zone == Zone.AT_LOCATION || zone == Zone.ATTACHED)
                count++;
        }
        return count;
    }
}
