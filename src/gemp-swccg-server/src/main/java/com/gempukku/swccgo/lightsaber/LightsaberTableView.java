package com.gempukku.swccgo.lightsaber;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.lightsaber.Attack;
import com.gempukku.swccgo.logic.lightsaber.DuelEvent;
import com.gempukku.swccgo.logic.lightsaber.DuelOption;
import com.gempukku.swccgo.logic.lightsaber.DuelShownCard;
import com.gempukku.swccgo.logic.lightsaber.Duelist;
import com.gempukku.swccgo.logic.lightsaber.FightCard;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.timing.processes.lightsaber.LightsaberGameProcess;
import com.gempukku.swccgo.stakes.StakesView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * What one viewer sees of a lightsaber match, as plain data for its page.
 *
 * <p>Everything on the table is open. A duelist's hand, the combat cards until they are used and what the duelist is
 * being asked are shown only to them.</p>
 */
public final class LightsaberTableView {
    private LightsaberTableView() {
    }

    /** The view for a viewer, or null if the game is not a lightsaber match. */
    public static Map<String, Object> build(SwccgGameMediator mediator, String viewer) {
        LightsaberTable table = mediator.getLightsaberTable();
        if (table == null)
            return null;
        return mediator.readSabaccTable(() -> build(mediator.getSwccgGame(), table, mediator.getLightsaberInfo(), viewer, mediator.getAwaitingDecision(viewer)));
    }

    /** As above, from the parts: call it while the game stands still. */
    static Map<String, Object> build(SwccgGame game, LightsaberTable table, String info, String viewer, AwaitingDecision decision) {
        Map<String, Object> view = new LinkedHashMap<>();
        Duelist viewersDuelist = table.getDuelist(viewer);
        view.put("info", info != null ? JSON.parseObject(info) : Map.of());
        view.put("role", viewersDuelist != null ? "duelist" : "spectator");
        view.put("phase", game.isFinished() ? "finished" : table.getPhase());
        view.put("round", table.getRound());
        view.put("exchange", table.getExchange());
        view.put("site", table.getSite());
        view.put("target", table.getTarget());
        view.put("finished", game.isFinished());
        view.put("winner", table.getWinner() != null ? table.getWinner() : game.isFinished() ? game.getWinner() : null);
        view.put("summary", table.getSummary());
        // A duel that ended before its time: who left it
        if (game.isFinished() && table.getWinner() == null && game.getWinner() != null && table.getDuelist(game.getWinner()) != null)
            view.put("left", table.getOther(table.getDuelist(game.getWinner())).getSeat());
        view.put("stakes", StakesView.of(table.getStakes(), viewer));
        if (table.getAttack() != null) {
            Map<String, Object> attack = new LinkedHashMap<>();
            attack.put("kind", table.getAttack().getId());
            attack.put("attacker", table.getAttacker().getSeat());
            attack.put("defender", table.getOther(table.getAttacker()).getSeat());
            attack.put("need", table.getAttack() == Attack.STRIKE ? table.getNeed() : null);
            attack.put("riposte", table.isStrikeBack());
            attack.put("lowerWins", table.isLowerWins());
            attack.put("leader", table.getLeader() != null ? table.getLeader().getSeat() : null);
            view.put("attack", attack);
        }

        List<Duelist> duelists = new ArrayList<>(table.getDuelists());
        if (viewersDuelist != null && duelists.get(0) != viewersDuelist)
            Collections.reverse(duelists);
        List<Map<String, Object>> shownDuelists = new ArrayList<>();
        for (Duelist duelist : duelists)
            shownDuelists.add(duelist(game, table, duelist, viewer));
        view.put("duelists", shownDuelists);

        List<Map<String, Object>> events = new ArrayList<>();
        for (DuelEvent event : table.getEvents())
            events.add(event(event, viewer));
        view.put("events", events);

        if (viewersDuelist == null || decision == null || game.isFinished())
            return view;
        Map<String, Object> bet = StakesView.bet(table.getStakes(), viewer, decision);
        List<DuelOption> options = table.getOptions(viewer);
        if (bet != null)
            view.put("decision", bet);
        else if (options != null) {
            Map<String, Object> asked = new LinkedHashMap<>();
            asked.put("id", decision.getAwaitingDecisionId());
            asked.put("type", decision.getDecisionType().name());
            asked.put("text", decision.getText());
            asked.put("ask", table.getAsk(viewer));
            List<Map<String, Object>> shownOptions = new ArrayList<>();
            for (int i = 0; i < options.size(); i++) {
                DuelOption option = options.get(i);
                Map<String, Object> o = new LinkedHashMap<>();
                o.put("index", i);
                o.put("kind", option.kind());
                o.put("action", option.action());
                o.put("label", option.label());
                o.put("detail", option.detail());
                o.put("cost", option.cost());
                o.put("card", card(option.card()));
                shownOptions.add(o);
            }
            asked.put("options", shownOptions);
            view.put("decision", asked);
        }
        return view;
    }

    private static Map<String, Object> duelist(SwccgGame game, LightsaberTable table, Duelist duelist, String viewer) {
        GameState gameState = game.getGameState();
        Duelists.Entry sheet = Duelists.get().byId(duelist.getId());
        String seat = duelist.getSeat();
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("seat", seat);
        d.put("duelistId", duelist.getId());
        d.put("name", duelist.getName());
        d.put("you", seat.equals(viewer));
        d.put("ai", duelist.isAi());
        d.put("power", duelist.getPower());
        d.put("ability", duelist.getAbility());
        d.put("defense", table.getAttack() == Attack.STRIKE && table.getAttacker() != duelist ? table.getNeed() : duelist.getDefense());
        d.put("perkUsed", duelist.isPerkUsed());
        if (sheet != null) {
            d.put("side", sheet.getSide());
            d.put("perk", sheet.getPerkText());
            d.put("portrait", sheet.getPortrait());
            d.put("sprite", sheet.getSprite());
            d.put("blade", duelist.isLightsaberThrown() ? null : sheet.getBlade());
        }
        d.put("rounds", duelist.getRounds());
        if (gameState == null || duelist.getCharacter() == null)
            return d;
        d.put("character", physical(duelist.getCharacter()));
        d.put("lightsaber", physical(duelist.getLightsaber()));
        d.put("terminal", physical(duelist.getTerminal()));
        d.put("force", gameState.getForcePile(seat).size());
        d.put("reserve", gameState.getReserveDeckSize(seat));
        d.put("used", gameState.getUsedPile(seat).size());
        d.put("lost", gameState.getLostPile(seat).size());
        d.put("combatCards", duelist.getCombatCards().size());
        d.put("pressPrice", table.getAttack() == null ? Integer.valueOf(LightsaberTable.PRESS_PRICE) : duelist.getPresses() < LightsaberTable.MOST_PRESSES ? Integer.valueOf(table.getPressPrice()) : null);
        // Darth Sidious sees the other's combat cards
        Duelist viewers = table.getDuelist(viewer);
        if (viewers != null && viewers != duelist && viewers.getId().equals("sidious")) {
            List<Map<String, Object>> seen = new ArrayList<>();
            for (PhysicalCard card : duelist.getCombatCards())
                seen.add(physical(card));
            d.put("seenCombatCards", seen);
        }
        d.put("deck", deck(gameState, table, duelist, viewer));
        if (seat.equals(viewer) && "clash".equals(table.getAsk(viewer)))
            d.put("pressOutcome", pressOutcome(gameState, table, duelist));
        List<Map<String, Object>> destinies = new ArrayList<>();
        for (Duelist.Destiny destiny : duelist.getDestinies()) {
            Map<String, Object> shown = card(destiny.getCard());
            shown.put("value", destiny.getValue());
            shown.put("canceled", destiny.isCanceled());
            destinies.add(shown);
        }
        d.put("destinies", destinies);
        List<Map<String, Object>> extras = new ArrayList<>();
        for (Duelist.Extra extra : duelist.getExtras()) {
            Map<String, Object> shown = new LinkedHashMap<>();
            shown.put("label", extra.label());
            shown.put("value", extra.value());
            extras.add(shown);
        }
        d.put("extras", extras);
        d.put("total", duelist.getTotal());
        List<PhysicalCard> hand = gameState.getHand(seat);
        d.put("handCount", hand.size());
        if (seat.equals(viewer)) {
            List<Map<String, Object>> combatCards = new ArrayList<>();
            for (PhysicalCard card : duelist.getCombatCards())
                combatCards.add(physical(card));
            d.put("myCombatCards", combatCards);
            List<Map<String, Object>> cards = new ArrayList<>();
            for (PhysicalCard card : hand) {
                Map<String, Object> c = physical(card);
                FightCard fightCard = FightCard.forBlueprint(card.getBlueprintId(true));
                c.put("short", fightCard != null ? fightCard.getText() : null);
                c.put("cost", fightCard != null ? fightCard.getCost() : null);
                c.put("when", fightCard != null ? fightCard.getWhen().getText() : null);
                // nothing but its destiny number
                c.put("plain", fightCard == null);
                c.put("ready", fightCard != null && fightCard.getWhen() == FightCard.When.READY);
                c.put("lost", fightCard != null && fightCard.isLostWhenPlayed());
                cards.add(c);
            }
            d.put("hand", cards);
        }
        return d;
    }

    /** What drawing one more destiny would do, for a duelist who knows the next card and may draw it; otherwise null. */
    private static Map<String, Object> pressOutcome(GameState gameState, LightsaberTable table, Duelist duelist) {
        PhysicalCard next = gameState.getTopOfReserveDeck(duelist.getSeat());
        if (next == null || !duelist.isKnown(next, false) || !table.canPress(duelist, gameState.getForcePile(duelist.getSeat()).size()))
            return null;
        // the Force for it comes off the Force Pile, so this is the card that is drawn
        Map<String, Object> outcome = new LinkedHashMap<>();
        outcome.put("feint", table.isFeint(duelist, number(next)));
        outcome.put("value", table.getPressWorth(duelist, number(next)));
        return outcome;
    }

    /** What somebody who has kept track knows of a duelist's Reserve Deck and Force Pile, from the top. */
    private static Map<String, Object> deck(GameState gameState, LightsaberTable table, Duelist duelist, String viewer) {
        boolean own = duelist.getSeat().equals(viewer);
        Map<String, Object> deck = new LinkedHashMap<>();
        Map<Integer, Integer> unseen = new TreeMap<>();
        double sum = 0;
        int count = 0;
        List<PhysicalCard> hidden = new ArrayList<>();
        for (boolean reserve : new boolean[]{true, false}) {
            List<Object> pile = new ArrayList<>();
            for (PhysicalCard card : reserve ? gameState.getReserveDeck(duelist.getSeat()) : gameState.getForcePile(duelist.getSeat())) {
                boolean known = table.isKnownTo(viewer, duelist, card);
                pile.add(known ? physical(card) : null);
                if (!known)
                    hidden.add(card);
                else if (reserve) {
                    sum += number(card);
                    count++;
                }
            }
            deck.put(reserve ? "reserve" : "force", pile);
        }
        if (!own)
            return deck;
        // The numbers not seen yet are known to whoever knows the deck, but not where they are
        double hiddenSum = 0;
        for (PhysicalCard card : hidden) {
            unseen.merge(Math.round(number(card)), 1, Integer::sum);
            hiddenSum += number(card);
        }
        List<Map<String, Object>> numbers = new ArrayList<>();
        unseen.forEach((destiny, times) -> numbers.add(Map.of("destiny", destiny, "count", times)));
        deck.put("unseen", numbers);
        int size = gameState.getReserveDeckSize(duelist.getSeat());
        if (size > 0)
            deck.put("average", Math.round((sum + (hidden.isEmpty() ? 0 : hiddenSum / hidden.size() * (size - count))) / size * 10) / 10.0);
        return deck;
    }

    private static float number(PhysicalCard card) {
        return LightsaberGameProcess.destinyNumber(card);
    }

    private static Map<String, Object> physical(PhysicalCard card) {
        if (card == null)
            return null;
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("cardId", card.getCardId());
        c.put("blueprintId", card.getBlueprintId(true));
        c.put("title", card.getBlueprint().getTitle());
        c.put("printed", card.getBlueprint().getDestiny());
        return c;
    }

    private static Map<String, Object> event(DuelEvent event, String viewer) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("id", event.getId());
        e.put("round", event.getRound());
        e.put("exchange", event.getExchange());
        e.put("type", event.getType());
        e.put("seat", event.getSeat());
        if (event.getTarget() != null)
            e.put("target", event.getTarget());
        if (event.getCard() != null)
            e.put("card", card(event.getCard()));
        if (event.getCards() != null) {
            if (event.isOnlyForSeat() && !viewer.equals(event.getSeat()))
                e.put("count", event.getCards().size());
            else {
                List<Map<String, Object>> cards = new ArrayList<>();
                for (DuelShownCard card : event.getCards())
                    cards.add(card(card));
                e.put("cards", cards);
            }
        }
        e.putAll(event.getExtra());
        e.put("text", event.getText());
        e.put("totals", event.getTotals());
        e.put("force", event.getForce());
        e.put("rounds", event.getRounds());
        return e;
    }

    private static Map<String, Object> card(DuelShownCard card) {
        if (card == null)
            return null;
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("cardId", card.cardId());
        c.put("blueprintId", card.blueprintId());
        c.put("title", card.title());
        c.put("printed", card.printed());
        if (card.value() != null)
            c.put("value", card.value());
        if (card.source() != null)
            c.put("source", card.source());
        if ("left".equals(card.source()))
            c.put("canceled", true);
        return c;
    }
}
