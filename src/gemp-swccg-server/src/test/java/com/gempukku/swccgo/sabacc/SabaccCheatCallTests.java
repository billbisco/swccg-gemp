package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.sabacc.SabaccAi;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.sabacc.SabaccCheatWatch;
import com.gempukku.swccgo.logic.sabacc.SabaccHandHook;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static com.gempukku.swccgo.sabacc.SabaccTableTests.*;
import static org.junit.Assert.*;

/**
 * Calling the dealer's cheat (swccg-guild/work#1828, Bill 25 Dec 2026): when a tell showed and the dealer won the hand,
 * the punter may call it. A real cheat is exposed and the hand goes to the punter; a false tell costs the bet again.
 */
public class SabaccCheatCallTests {

    /** A hook that shows a tell every hand, real or not as the test says (it changes no cards). */
    static class Tells implements SabaccHandHook, SabaccCheatWatch {
        final boolean real;
        int hands;

        Tells(boolean real) {
            this.real = real;
        }

        @Override
        public void afterDrawing(SwccgGame game, String dealer, String punter) {
            hands++;
        }

        @Override
        public boolean tellThisHand() {
            return true;
        }

        @Override
        public boolean cheatedThisHand() {
            return real;
        }
    }

    /** Records the table's events and settles like {@link Bank}. */
    static class Events extends Bank {
        final List<String> events = new ArrayList<>();

        Events() {
            super(100_000);
        }

        @Override
        public void onTableEvent(SwccgGame game, String event, SabaccHandResult result) {
            events.add(event);
        }
    }

    private static Table table(Tells tells, Events bank, boolean withCalls) throws Exception {
        JSONArray decks = dealerDecks();
        JSONObject dealer = null, punter = null;
        for (int i = 0; i < decks.size(); i++) {
            if ("lando-dark".equals(decks.getJSONObject(i).getString("id")))
                dealer = decks.getJSONObject(i);
            if ("lando-light".equals(decks.getJSONObject(i).getString("id")))
                punter = decks.getJSONObject(i);
        }
        return new Table(dealer, punter, bank, new Bot(7, 10), 40, true, true,
                t -> {
                    SabaccTable with = t.withHandHook(tells);
                    return withCalls ? with.withCheatCalls(tells) : with;
                })
                .withAi(DEALER, new SabaccAi())
                .withAi(PUNTER, new SabaccAi(10));
    }

    private static long asked(Table table) {
        return table.bot.decisionTexts.entrySet().stream()
                .filter(e -> e.getKey().contains("Call the cheat?")).mapToLong(e -> e.getValue()).sum();
    }

    @Test
    public void callingARealCheatGivesThePunterTheHand() throws Exception {
        Tells tells = new Tells(true);
        Events bank = new Events();
        Table table = table(tells, bank, true);
        table.start().playOut();
        long calls = bank.events.stream().filter("cheatCalled"::equals).count();
        assertTrue("the dealer won some hands, and each time the punter was asked", calls > 0);
        assertEquals("asked once per dealer win", calls, asked(table));
        for (SabaccHandResult result : bank.results)
            assertTrue("a called cheat never leaves the dealer the winner", result.isDraw() || PUNTER.equals(result.winner()));
        assertFalse("no dealerWins once every win is called", bank.events.contains("dealerWins"));
        for (int i = 0; i < bank.results.size(); i++)
            if (!bank.results.get(i).isDraw())
                assertTrue("the punter is paid for a called cheat", bank.changes.get(i) > 0);
    }

    @Test
    public void callingAFalseTellCostsTheBetAgain() throws Exception {
        Tells tells = new Tells(false);
        Events bank = new Events();
        Table table = table(tells, bank, true);
        table.start().playOut();
        long falseCalls = bank.events.stream().filter("falseCall"::equals).count();
        assertTrue(falseCalls > 0);
        assertEquals(falseCalls, asked(table));
        int checked = 0;
        for (int i = 0; i < bank.results.size(); i++) {
            SabaccHandResult result = bank.results.get(i);
            if (DEALER.equals(result.winner())) {
                assertEquals("double the loss", -2 * bank.bets.get(i) * (result.winsDouble() ? 2 : 1), (int) bank.changes.get(i));
                checked++;
            }
        }
        assertEquals(falseCalls, checked);
    }

    @Test
    public void tablesWithoutCallsNeverAsk() throws Exception {
        Events bank = new Events();
        Table table = table(new Tells(true), bank, false);
        table.start().playOut();
        assertEquals(0, asked(table));
        assertTrue(bank.events.contains("dealerWins"));
        assertFalse(bank.events.contains("cheatCalled"));
    }

    /** Lando's false tells look exactly like real ones in chat, and only real cheats are revealed. */
    @Test
    public void landoShowsFalseTellsOnlyWhenTheyAreOn() throws Exception {
        SabaccDealers.Dealer dealer = SabaccDealers.get().byId("lando-dark");
        List<String> events = new ArrayList<>();
        int[] falseTells = {0};
        LandoSleight.Listener listener = new LandoSleight.Listener() {
            @Override
            public void cheated(SwccgGame game, com.gempukku.swccgo.game.PhysicalCard palmed, com.gempukku.swccgo.game.PhysicalCard ditched) {
                events.add("cheat");
            }

            @Override
            public void falseTell(SwccgGame game) {
                falseTells[0]++;
            }
        };
        LandoSleight sleight = new LandoSleight(dealer.getCheatRate(), 3, listener).withFalseTells(0.5);
        Events bank = new Events();
        JSONArray decks = dealerDecks();
        JSONObject lando = null, other = null;
        for (int i = 0; i < decks.size(); i++) {
            if ("lando-dark".equals(decks.getJSONObject(i).getString("id")))
                lando = decks.getJSONObject(i);
            if ("lando-light".equals(decks.getJSONObject(i).getString("id")))
                other = decks.getJSONObject(i);
        }
        Table table = new Table(lando, other, bank, new Bot(3, 10), 60, true, true, t -> t.withHandHook(sleight).withCheatCalls(sleight))
                .withAi(DEALER, new SabaccAi())
                .withAi(PUNTER, new SabaccAi(10));
        table.start().playOut();
        assertTrue("false tells at a calling table", falseTells[0] > 0);
        assertEquals("real tells are his cheats", sleight.getCheats(), events.size());
        long called = bank.events.stream().filter(e -> e.equals("cheatCalled") || e.equals("falseCall")).count();
        assertEquals("every call is asked", called, asked(table));

        LandoSleight plain = new LandoSleight(dealer.getCheatRate(), 3, listener);
        assertFalse("no tell before any hand", plain.tellThisHand());
        assertEquals(0.06, LandoSleight.CAMPAIGN_FALSE_TELLS, 1e-9);
    }

    /** At an ordinary table the changed card is shown once the hand is settled, never while the punter is deciding. */
    @SuppressWarnings("unchecked")
    @Test
    public void theSwappedCardIsShownOnlyOnceTheHandIsSettled() throws Exception {
        LandoSleight sleight = new LandoSleight(1, 3, null).withFalseTells(0.5);
        SabaccTable[] seated = new SabaccTable[1];
        int[] asked = {0}, shown = {0};
        Events bank = new Events() {
            @Override
            public void onTableEvent(SwccgGame game, String event, SabaccHandResult result) {
                super.onTableEvent(game, event, result);
                if (result == null)
                    return;
                java.util.Map<String, Object> last = SabaccTableView.lastResult(seated[0]);
                java.util.Map<String, Object> swap = (java.util.Map<String, Object>) last.get("swap");
                assertEquals(event + ": shown exactly when he cheated", sleight.cheatedThisHand(), swap != null);
                if (swap == null)
                    return;
                shown[0]++;
                List<java.util.Map<String, Object>> cards = (List<java.util.Map<String, Object>>) last.get("dealerCards");
                assertEquals(swap.get("to"), cards.get((Integer) swap.get("index")));
                assertEquals(Math.round(result.dealersTotal()), swap.get("totalAfter"));
                assertNotEquals(swap.get("totalBefore"), swap.get("totalAfter"));
                if (cards.stream().allMatch(c -> "fixed".equals(c.get("kind"))) && "fixed".equals(((java.util.Map<String, Object>) swap.get("from")).get("kind"))) {
                    int before = (Integer) swap.get("totalAfter") - (Integer) ((java.util.Map<String, Object>) swap.get("to")).get("value")
                            + (Integer) ((java.util.Map<String, Object>) swap.get("from")).get("value");
                    assertEquals("the cards add up to the total before", swap.get("totalBefore"), before);
                }
            }
        };
        JSONArray decks = dealerDecks();
        JSONObject lando = null, other = null;
        for (int i = 0; i < decks.size(); i++) {
            if ("lando-dark".equals(decks.getJSONObject(i).getString("id")))
                lando = decks.getJSONObject(i);
            if ("lando-light".equals(decks.getJSONObject(i).getString("id")))
                other = decks.getJSONObject(i);
        }
        Table table = new Table(lando, other, bank, new Bot(3, 10), 60, true, true, t -> seated[0] = t.withHandHook(sleight).withCheatCalls(sleight))
                .withAi(DEALER, new SabaccAi())
                .withAi(PUNTER, new SabaccAi(10) {
                    @Override
                    public String decide(String playerId, com.gempukku.swccgo.logic.decisions.AwaitingDecision decision, com.gempukku.swccgo.game.state.GameState gameState) {
                        if (decision.getText().contains("Call the cheat?")) {
                            asked[0]++;
                            assertFalse("the answer isn't given away", SabaccTableView.lastResult(seated[0]).containsKey("swap"));
                        }
                        return super.decide(playerId, decision, gameState);
                    }
                });
        table.start().playOut();
        assertTrue("asked while he had cheated", asked[0] > 0 && shown[0] > 0);
    }

    /** The campaign's Lando lines cover a call either way. */
    @Test
    public void landoHasLinesForACall() throws Exception {
        JSONObject lines = SabaccCampaignContentTests.resource("campaign-lines.json").getJSONObject("dealers");
        for (String id : new String[]{"lando-light", "lando-dark"}) {
            assertFalse(id, lines.getJSONObject(id).getJSONArray("cheatCalled").isEmpty());
            assertFalse(id, lines.getJSONObject(id).getJSONArray("falseCall").isEmpty());
        }
        assertNotNull(SabaccTableListener.class);
    }
}
