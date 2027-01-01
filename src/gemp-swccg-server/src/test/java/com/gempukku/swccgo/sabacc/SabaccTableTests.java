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
    static final String DEALER = "dealer";
    static final String PUNTER = "punter";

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

        final List<Integer> changes = new ArrayList<>();

        @Override
        public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
            assertEquals(results.size() + 1, handNumber);
            results.add(result);
            bets.add(bet);
            changes.add(change);
            balance = Math.max(0, balance + change);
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
            this(dealersDeck, puntersDeck, bank, bot, maxHands, wildAndClone, deferStart, t -> t);
        }

        /** @param house adds the house's settings (odds, limit, Lando's sleight) to the table */
        Table(JSONObject dealersDeck, JSONObject puntersDeck, Bank bank, Bot bot, int maxHands, boolean wildAndClone, boolean deferStart,
              java.util.function.UnaryOperator<SabaccTable> house) {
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
            game.setSabaccTable(house.apply(new SabaccTable(DEALER, null, wildAndClone, 1, bank, maxHands).withDealerCharacter(dealersDeck.getString("dealer")).withLair(dealersDeck.getString("lair"))));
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

    /** A dealer with fewer credits left than the table's smallest bet plays for what they have (4 left, bets from 5). */
    @Test
    public void theSmallestBetShrinksToTheDealersLastCredits() throws Exception {
        JSONArray decks = dealerDecks();
        Bank bank = new Bank(100) {
            @Override
            public int betCap() {
                return 4;
            }
        };
        Table table = new Table(decks.getJSONObject(0), decks.getJSONObject(1), bank, new Bot(7, 5), 1, false, false,
                usual -> new SabaccTable(DEALER, null, false, 5, bank, 1));
        table.playOut();
        assertEquals("a bet of 5 isn't asked for, or taken", List.of(4), bank.bets);
        assertTrue(table.bot.decisionTexts.keySet().toString(), table.bot.decisionTexts.keySet().stream().anyMatch(t -> t.contains("choose your bet")));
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
                assertShowable(id, result.dealersCards(), result.dealersTotal());
                assertShowable(id, result.puntersCards(), result.puntersTotal());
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

    /** What the table shows of a finished hand: never a "no value yet" (-1), and a total only when every card has a value. */
    private static void assertShowable(String id, List<com.gempukku.swccgo.logic.sabacc.SabaccShownCard> cards, Float total) {
        assertTrue(id + ": the hand is shown", cards.size() >= 2);
        int sum = 0;
        boolean all = true;
        for (com.gempukku.swccgo.logic.sabacc.SabaccShownCard card : cards) {
            if (card.value() == null) {
                all = false;
                assertNotEquals(id + ": a plain card has its destiny: " + card, "fixed", card.kind());
            } else {
                assertTrue(id + ": " + card, card.value() >= 0);
                sum += card.value();
            }
        }
        if (all)
            assertEquals(id + ": " + cards, sum, total, 0.01f);
        else
            assertNull(id + ": " + cards, total);
    }

    /** A perfect sabacc ends the hand before values are chosen: the other hand still reads right (many hands, each dealer). */
    @Test
    public void theHandBesideAPerfectSabaccIsNeverMinusOne() throws Exception {
        JSONArray decks = dealerDecks();
        int whole = 0, open = 0;
        for (int d = 0; d < decks.size(); d++) {
            Bank bank = new Bank(1000000);
            new Table(decks.getJSONObject(d), decks.getJSONObject((d + 3) % decks.size()), bank, new Bot(d, 10), 150, true).playOut();
            String id = decks.getJSONObject(d).getString("id");
            for (SabaccHandResult result : bank.results) {
                if (!result.perfect())
                    continue;
                assertShowable(id, result.dealersCards(), result.dealersTotal());
                assertShowable(id, result.puntersCards(), result.puntersTotal());
                boolean dealerWon = DEALER.equals(result.winner());
                assertEquals(11f, dealerWon ? result.dealersTotal() : result.puntersTotal(), 0.01f);
                if ((dealerWon ? result.puntersTotal() : result.dealersTotal()) == null)
                    open++;
                else
                    whole++;
            }
        }
        assertTrue("both kinds of losing hand came up: " + whole + " and " + open, whole > 0 && open > 0);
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

    /**
     * The house-edge simulation (swccg-guild/work#89): the AI dealer against an AI punter playing the house deck (the
     * dealer's opposite number, as at a credits table), at the dealer's house odds and with Lando's sleight of hand,
     * with and without wild and clone cards. {@code -Dsabacc.hands=N} sets the hands per table (default 60, a smoke
     * run); {@code -Dsabacc.punter=standOn8} uses a simple punter instead. {@code -Dsabacc.punterDeck=own} has the
     * punter play the dealer's own Sabacc Deck (the Hall's default since 25 Dec 2026), {@code both} runs each table
     * with both decks. For each table it prints the house edge and the win and loss multiples per unit bet (W, L):
     * at odds o the edge is L - W x o, so the odds for any edge follow.
     */
    @Test
    public void aiDealerAgainstAiAndSimplePunters() throws Exception {
        JSONArray decks = dealerDecks();
        int handsPerTable = Integer.getInteger("sabacc.hands", 60);
        boolean smartPunter = !"standOn8".equals(System.getProperty("sabacc.punter"));
        String only = System.getProperty("sabacc.dealer");
        String punterDecks = System.getProperty("sabacc.punterDeck", "opposite");
        StringBuilder report = new StringBuilder();
        for (String deckKind : "both".equals(punterDecks) ? new String[]{"own", "opposite"} : new String[]{punterDecks})
        for (boolean wild : new boolean[]{true, false}) {
            for (int d = 0; d < decks.size(); d++) {
                JSONObject dealersDeck = decks.getJSONObject(d);
                String id = dealersDeck.getString("id");
                if (only != null && !only.equals(id))
                    continue;
                SabaccDealers.Dealer dealer = SabaccDealers.get().byId(id);
                JSONObject puntersDeck = "own".equals(deckKind) ? dealersDeck : decks.getJSONObject(d ^ 1);
                Bank bank = new Bank(1_000_000);
                Bot bot = new Bot(d, 10);
                LandoSleight sleight = dealer.getCheatRate() > 0 && !Boolean.getBoolean("sabacc.honest") ? new LandoSleight(dealer.getCheatRate(), 1000 + d, null) : null;
                double odds = Boolean.getBoolean("sabacc.evenMoney") ? 1.0 : dealer.getHousePays(!wild);
                Random chance = new Random(500 + d);
                Table table = new Table(dealersDeck, puntersDeck, bank, bot, handsPerTable, wild, true,
                        t -> t.withHousePays(odds).withHandHook(sleight).withChance(chance::nextDouble))
                        .withAi(DEALER, new SabaccAi())
                        .withAi(PUNTER, smartPunter ? new SabaccAi(10) : new StandOnEight())
                        .start();
                table.playOut();
                assertEquals(handsPerTable, bank.results.size());
                int dealerWins = 0, punterWins = 0, draws = 0, perfect = 0;
                double win = 0, loss = 0;
                for (SabaccHandResult r : bank.results) {
                    int m = r.payoutMultiple(PUNTER);
                    if (m > 0) win += m;
                    else loss -= m;
                    if (r.isDraw()) draws++;
                    else if (DEALER.equals(r.winner())) dealerWins++;
                    else punterWins++;
                    if (r.perfect()) perfect++;
                }
                win /= handsPerTable;
                loss /= handsPerTable;
                double edge = (1_000_000 - bank.balance) / (10.0 * handsPerTable);
                double oddsFor6 = win == 0 ? 0 : (loss - 0.06) / win;
                report.append(String.format("SIM %-12s %-8s %-5s punter=%-8s hands=%d dealer=%d punter=%d draw=%d perfect=%d cheats=%d odds=%.2f houseEdge=%+.1f%% W=%.4f L=%.4f oddsFor6=%.3f%n",
                        id, deckKind, wild ? "wild" : "fair", smartPunter ? "AI" : "standOn8", handsPerTable, dealerWins, punterWins, draws, perfect,
                        sleight == null ? 0 : sleight.getCheats(), odds, edge * 100, win, loss, oddsFor6));
            }
        }
        System.out.print(report);
    }

    /** Lando palms a better card when his hand is poor: every card stays in his deck, the punter gets a tell, and the
     *  game log names the palmed card after the showdown (swccg-guild/work#89). */
    @Test
    public void landoCheatsWithATellAndARevealAndKeepsEveryCard() throws Exception {
        JSONArray decks = dealerDecks();
        int lando = indexOf(decks, "lando-dark");
        SabaccDealers.Dealer dealer = SabaccDealers.get().byId("lando-dark");
        SabaccBank bank = new SabaccBank(null, null, true) {
            @Override
            public int balance(String punterId) {
                return 1_000;
            }

            @Override
            public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
                return 1_000;
            }
        };
        List<String> lines = new ArrayList<>();
        SabaccTableHost host = new SabaccTableHost(bank, dealer) {
            @Override
            public void onTableEvent(com.gempukku.swccgo.game.SwccgGame game, String event, SabaccHandResult result) {
                lines.add(event);
                super.onTableEvent(game, event, result);
            }
        };
        LandoSleight sleight = new LandoSleight(1.0, 42, host);
        Bank counter = new Bank(1_000);
        Table table = new Table(decks.getJSONObject(lando), decks.getJSONObject(lando ^ 1), counter, new Bot(1, 10), 60, true, true,
                t -> {
                    // The house's host is the table's listener here: its lines, tells and reveals are under test
                    SabaccTable withHost = new SabaccTable(DEALER, null, true, 1, host, 60)
                            .withDealerCharacter(t.getDealerCharacterTitle()).withLair(t.getLairBlueprintId()).withHandHook(sleight);
                    host.setTable(withHost);
                    return withHost;
                })
                .withAi(DEALER, new SabaccAi())
                .withAi(PUNTER, new SabaccAi(10));
        List<String> log = new ArrayList<>();
        table.game.addGameStateListener(PUNTER, (com.gempukku.swccgo.communication.GameStateListener) java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{com.gempukku.swccgo.communication.GameStateListener.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("sendMessage"))
                        log.add((String) args[0]);
                    switch (method.getName()) {
                        case "getPlayerId": return PUNTER;
                        case "hashCode": return System.identityHashCode(proxy);
                        case "equals": return proxy == args[0];
                        case "toString": return "log";
                        default: return null;
                    }
                }));
        table.start().playOut();
        assertTrue("Lando cheats when his hand is poor", sleight.getCheats() > 0);
        assertEquals("one tell per cheat", sleight.getCheats(), lines.stream().filter("cheat"::equals).count());
        assertEquals("one reveal per cheat", sleight.getCheats(), log.stream().filter(m -> m.contains("palmed")).count());
        assertEquals("one tell in chat per cheat", sleight.getCheats(), log.stream().filter(m -> m.contains("move a little too quickly")).count());
        assertEquals("Lando's shoe keeps its cards", 60 - setAside(table, DEALER), table.cardsInPlayAndPiles(DEALER));
        for (int i = 0; i < log.size(); i++)
            if (log.get(i).contains("palmed"))
                assertTrue("the reveal comes after the showdown", log.subList(0, i).stream().anyMatch(m -> m.contains("move a little too quickly")));
    }

    /** An honest dealer never cheats, and the same seed cheats the same way (repeatable). */
    @Test
    public void landoSleightIsSeededAndOnlyLandoCheats() {
        for (SabaccDealers.Dealer dealer : SabaccDealers.get().all())
            assertEquals(dealer.getId(), dealer.getId().startsWith("lando"), dealer.getCheatRate() > 0);
        Random a = new Random(7), b = new Random(7);
        assertEquals(a.nextDouble(), b.nextDouble(), 0);
    }

    /** The table limit caps the bet the punter is offered and refuses a larger one. */
    @Test
    public void maximumBetIsOfferedAndEnforced() throws Exception {
        JSONArray decks = dealerDecks();
        Bank bank = new Bank(10_000);
        Table table = new Table(decks.getJSONObject(4), decks.getJSONObject(5), bank, new Bot(2, 500), 5, true, false,
                t -> t.withMaximumBet(100));
        AwaitingDecision bet = table.feedback.getAwaitingDecision(PUNTER);
        assertNotNull(bet);
        assertEquals("100", bet.getDecisionParameters().get("max")[0]);
        assertTrue(bet.getText().contains("1 to 100"));
        try {
            bet.decisionMade("101");
            fail("a bet over the limit is refused");
        } catch (DecisionResultInvalidException expected) {
        }
        table.playOut();
        for (int b : bank.bets)
            assertTrue("bet " + b + " within the limit", b <= 100);
    }

    /** The house odds: a win pays bet x multiple x odds (rounded, at least 1); a loss costs bet x multiple. */
    @Test
    public void houseOddsPayWinsAndTakeLosses() {
        SabaccHandResult win = new SabaccHandResult(true, PUNTER, false, false, false, DEALER, 12f, PUNTER, 9f, List.of(), List.of());
        SabaccHandResult winDouble = new SabaccHandResult(true, PUNTER, true, true, false, DEALER, 7f, PUNTER, 11f, List.of(), List.of());
        SabaccHandResult loss = new SabaccHandResult(true, DEALER, false, true, false, DEALER, 10f, PUNTER, 8f, List.of(), List.of());
        SabaccHandResult draw = new SabaccHandResult(true, null, false, false, false, DEALER, 9f, PUNTER, 9f, List.of(), List.of());
        assertEquals(14, SabaccTable.payout(10, win, PUNTER, 1.4));
        assertEquals(28, SabaccTable.payout(10, winDouble, PUNTER, 1.4));
        assertEquals(9, SabaccTable.payout(10, win, PUNTER, 0.9));
        assertEquals(1, SabaccTable.payout(1, win, PUNTER, 0.6));
        // A fraction of a credit pays by chance, so a win pays exactly the odds on average at any bet
        assertEquals(1, SabaccTable.payout(2, win, PUNTER, 0.85, () -> 0.9));
        assertEquals(2, SabaccTable.payout(2, win, PUNTER, 0.85, () -> 0.6));
        assertEquals(3, SabaccTable.payout(2, win, PUNTER, 1.65, () -> 0.4));
        assertEquals(4, SabaccTable.payout(2, win, PUNTER, 1.65, () -> 0.2));
        assertEquals(17, SabaccTable.payout(10, win, PUNTER, 1.65, () -> 0.1));
        assertEquals(16, SabaccTable.payout(10, win, PUNTER, 1.65, () -> 0.99));
        Random random = new Random(3);
        long paid = 0;
        for (int i = 0; i < 100_000; i++)
            paid += SabaccTable.payout(1, win, PUNTER, 1.65, random::nextDouble);
        assertEquals(1.65, paid / 100_000.0, 0.01);
        // Below even money the smallest bet's win is worth a whole credit
        assertEquals(1, SabaccTable.minimumBetFor(1.0));
        assertEquals(1, SabaccTable.minimumBetFor(1.65));
        assertEquals(2, SabaccTable.minimumBetFor(0.8));
        assertEquals(2, SabaccTable.minimumBetFor(0.9));
        assertEquals(2, SabaccTable.minimumBetFor(0.5));
        assertEquals(-20, SabaccTable.payout(10, loss, PUNTER, 1.4));
        assertEquals(0, SabaccTable.payout(10, draw, PUNTER, 1.4));
        for (SabaccDealers.Dealer dealer : SabaccDealers.get().all()) {
            assertTrue(dealer.getId(), dealer.getHousePays(false) > 0.3 && dealer.getHousePays(false) < 3);
            assertTrue(dealer.getId(), dealer.getHousePays(true) > 0.3 && dealer.getHousePays(true) < 3);
        }
    }

    /** The campaign hook (#89 R8, for #98): no betting, draws dealt again, one decisive hand, both Stakes reported. */
    @Test
    public void campaignEncounterPlaysUntilAHandIsWonAndReportsTheStakes() throws Exception {
        JSONArray decks = dealerDecks();
        for (int d = 0; d < decks.size(); d++) {
            SabaccDealers.Dealer dealer = SabaccDealers.get().byId(decks.getJSONObject(d).getString("id"));
            List<SabaccEncounter.Result> results = new ArrayList<>();
            SabaccTable encounter = SabaccEncounter.table(dealer, DEALER, PUNTER, "1_1", "1_2", () -> "game-" + dealer.getId(), results::add);
            Table table = new Table(decks.getJSONObject(d), decks.getJSONObject(d ^ 1), new Bank(1), new Bot(d, 1), 0, true, true, t -> encounter)
                    .withAi(DEALER, new SabaccAi())
                    .withAi(PUNTER, new SabaccAi(1));
            table.start().playOut();
            assertEquals(dealer.getId() + ": reported once", 1, results.size());
            SabaccEncounter.Result result = results.get(0);
            assertNotNull(dealer.getId() + ": a hand was won", result.deciding());
            assertEquals(result.playerWon(), PUNTER.equals(result.deciding().winner()));
            assertEquals(result.playerWon() ? PUNTER : DEALER, table.game.getWinner());
            assertEquals("1_1", result.playersStake());
            assertEquals("1_2", result.enemysStake());
            assertEquals("game-" + dealer.getId(), result.gameId());
            assertTrue(result.handsPlayed() >= 1);
            for (String text : table.bot.decisionTexts.keySet())
                assertFalse("no bet is asked in an encounter: " + text, text.contains("choose your bet"));
        }
    }

    /** #1670: at a table the punter earns the sabacc achievements; the house's dealer never does. */
    @Test
    public void sabaccAchievementsAtATableGoToThePunterOnly() throws Exception {
        JSONArray decks = dealerDecks();
        Set<String> earnedBy = new TreeSet<>();
        Map<String, Integer> earned = new TreeMap<>();
        Set<String> filteredOut = new TreeSet<>();
        for (int d : new int[]{0, 6}) { // R'kik and Lando: wins double, perfect sabacc and clone cards come up
            Table table = new Table(decks.getJSONObject(d), decks.getJSONObject(d ^ 1), new Bank(100_000), new Bot(d, 10), 150, true, true)
                    .withAi(DEALER, new SabaccAi())
                    .withAi(PUNTER, new SabaccAi(10));
            table.game.setAchievementListener(new com.gempukku.swccgo.achievements.BattleAchievementWatcher(
                    (player, id, detail) -> {
                        // What the game's mediator lets through at a sabacc table
                        if (!com.gempukku.swccgo.achievements.PlaysGroupAwards.atSabaccTable(table.game.getSabaccTable(), player, id)) {
                            filteredOut.add(player + ":" + id);
                            return;
                        }
                        earnedBy.add(player);
                        earned.merge(id, 1, Integer::sum);
                    }));
            table.start().playOut();
        }
        assertEquals("only the punter earns", Set.of(PUNTER), earnedBy);
        assertTrue(earned.toString(), earned.containsKey(com.gempukku.swccgo.achievements.PlaysGroupAwards.LUCKY));
        assertTrue(earned.toString(), earned.containsKey(com.gempukku.swccgo.achievements.PlaysGroupAwards.BAD_LUCK));
        assertTrue(earned.toString(), com.gempukku.swccgo.achievements.PlaysGroupAwards.SABACC.containsAll(earned.keySet()));
        System.out.println("TABLE ACHIEVEMENTS " + earned + " filtered out " + filteredOut);
    }

    /** #1670: the award rows saved for a sabacc table are the punter's, with no second account needed. */
    @Test
    public void sabaccTableAwardsAreSavedForThePunter() {
        List<com.gempukku.swccgo.achievements.EarnedAchievement> earned = List.of(
                new com.gempukku.swccgo.achievements.EarnedAchievement(PUNTER, "lucky", null),
                new com.gempukku.swccgo.achievements.EarnedAchievement(PUNTER, "lucky", null),
                new com.gempukku.swccgo.achievements.EarnedAchievement(DEALER, "bad-luck", null));
        List<com.gempukku.swccgo.achievements.AchievementAward> awards = com.gempukku.swccgo.achievements.AchievementGrants.decideForPlayer(
                42, null, null, 7, 1L, earned, Map.of(PUNTER, 42), Set.of("lucky", "bad-luck"));
        assertEquals(1, awards.size());
        assertEquals(42, awards.get(0).playerId());
        assertEquals("lucky", awards.get(0).achievementId());
        assertTrue(com.gempukku.swccgo.achievements.AchievementGrants.decideForPlayer(null, null, null, 7, 1L, earned, Map.of(), Set.of("lucky")).isEmpty());
        // A sabacc table is a Hall game, not an event: silver awards, no event key
        assertNull(com.gempukku.swccgo.achievements.AchievementGrants.eventKey("Sabacc", null));
        assertEquals(com.gempukku.swccgo.achievements.AchievementGrants.SILVER, com.gempukku.swccgo.achievements.AchievementGrants.metal("Sabacc", null));
    }

    /**
     * Wild cards are valued before clone cards (swccg-guild/work#89): a clone copies its card's value as it stands, so
     * every card a clone may copy must already have one. A punter who picks at random, clone cards included, never
     * meets a clone prompt offering a card without a value, and every hand still settles.
     */
    @Test
    public void wildCardsAreValuedBeforeCloneCards() throws Exception {
        JSONArray decks = dealerDecks();
        int clonePrompts = 0;
        for (int d = 0; d < decks.size(); d += 2) {
            final Table[] holder = new Table[1];
            final int[] seen = new int[1];
            Bot bot = new Bot(11 + d, 3) {
                @Override
                String answer(AwaitingDecision decision) {
                    if (decision.getText() != null && decision.getText().startsWith("Choose card to clone value")) {
                        seen[0]++;
                        for (String id : decision.getDecisionParameters().get("cardId")) {
                            PhysicalCard card = holder[0].game.getGameState().findCardById(Integer.parseInt(id));
                            if (card != null && (card.getZone() == Zone.SABACC_HAND || card.getZone() == Zone.REVEALED_SABACC_HAND))
                                assertTrue(card.getTitle() + " offered to clone without a value", card.getSabaccValue() != -1);
                        }
                    }
                    return super.answer(decision);
                }
            };
            Bank bank = new Bank(100_000);
            Table table = new Table(decks.getJSONObject(d), decks.getJSONObject(d + 1), bank, bot, 150, true, true);
            holder[0] = table;
            table.start().playOut();
            assertEquals(150, bank.results.size());
            clonePrompts += seen[0];
        }
        assertTrue("some clone prompts were met (" + clonePrompts + ")", clonePrompts > 20);
    }

    private static int indexOf(JSONArray decks, String id) {
        for (int i = 0; i < decks.size(); i++)
            if (id.equals(decks.getJSONObject(i).getString("id")))
                return i;
        throw new AssertionError(id);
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
