package com.gempukku.swccgo.podrace;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.SeatLook;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.podrace.PitCard;
import com.gempukku.swccgo.logic.podrace.PodraceEvent;
import com.gempukku.swccgo.logic.podrace.PodraceOption;
import com.gempukku.swccgo.logic.podrace.PodraceRacer;
import com.gempukku.swccgo.logic.podrace.PodraceShownCard;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.stakes.StakesView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What one viewer sees of a Podrace, as plain data for the race page.
 *
 * <p>Everything on the table is open. A racer's hand, the cards they look at and the pit cards they take are shown only to
 * them, and what they are being asked too.</p>
 */
public final class PodraceTableView {
    private PodraceTableView() {
    }

    /** The view for a viewer, or null if the game is not a Podrace. */
    public static Map<String, Object> build(SwccgGameMediator mediator, String viewer) {
        PodraceTable table = mediator.getPodraceTable();
        if (table == null)
            return null;
        return mediator.readSabaccTable(() -> build(mediator.getSwccgGame(), table, mediator.getPodraceInfo(), viewer, mediator.getAwaitingDecision(viewer)));
    }

    /** As above, from the parts: call it while the game stands still. */
    static Map<String, Object> build(SwccgGame game, PodraceTable table, String info, String viewer, AwaitingDecision decision) {
        Map<String, Object> view = new LinkedHashMap<>();
        PodraceRacer viewersRacer = table.getRacer(viewer);
        view.put("info", info != null ? JSON.parseObject(info) : Map.of());
        view.put("role", viewersRacer != null ? "racer" : "spectator");
        view.put("phase", game.isFinished() ? "finished" : table.getPhase());
        view.put("leg", table.getLeg());
        view.put("target", table.getTarget());
        view.put("finished", game.isFinished());
        view.put("winner", table.getWinner() != null ? table.getWinner() : game.isFinished() ? game.getWinner() : null);
        view.put("summary", table.getSummary());
        // A race that ended before anybody finished: who left it
        if (game.isFinished() && table.getWinner() == null && game.getWinner() != null && table.getRacer(game.getWinner()) != null)
            view.put("left", table.getOther(table.getRacer(game.getWinner())).getSeat());
        view.put("stakes", StakesView.of(table.getStakes(), viewer));

        List<PodraceRacer> racers = new ArrayList<>(table.getRacers());
        if (viewersRacer != null && racers.get(0) != viewersRacer)
            java.util.Collections.reverse(racers);
        List<Map<String, Object>> shownRacers = new ArrayList<>();
        for (PodraceRacer racer : racers)
            shownRacers.add(racer(game, table, racer, viewer));
        view.put("racers", shownRacers);

        List<Map<String, Object>> events = new ArrayList<>();
        for (PodraceEvent event : table.getEvents())
            events.add(event(event, viewer));
        view.put("events", events);

        Map<String, Object> bet = viewersRacer != null && !game.isFinished() ? StakesView.bet(table.getStakes(), viewer, decision) : null;
        if (bet != null)
            view.put("decision", bet);
        List<PodraceOption> options = table.getOptions(viewer);
        if (viewersRacer != null && decision != null && options != null && !game.isFinished()) {
            Map<String, Object> asked = new LinkedHashMap<>();
            asked.put("id", decision.getAwaitingDecisionId());
            asked.put("type", decision.getDecisionType().name());
            asked.put("text", decision.getText());
            List<Map<String, Object>> shownOptions = new ArrayList<>();
            for (int i = 0; i < options.size(); i++) {
                PodraceOption option = options.get(i);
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

    private static Map<String, Object> racer(SwccgGame game, PodraceTable table, PodraceRacer racer, String viewer) {
        GameState gameState = game.getGameState();
        PodraceRacers.Racer sheet = PodraceRacers.get().byId(racer.getRacerId());
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("seat", racer.getSeat());
        r.put("racerId", racer.getRacerId());
        r.put("name", racer.getName());
        r.put("you", racer.getSeat().equals(viewer));
        r.put("ai", racer.isAi());
        if (sheet != null) {
            r.put("side", sheet.getSide());
            r.put("bonusText", sheet.getBonusText());
            r.putAll(sheet.pictures());
        }
        SeatLook look = gameState == null ? null : gameState.getLook(racer.getSeat());
        if (look != null && !look.pod().isEmpty())
            r.put("paint", look.pod());
        if (gameState == null || racer.getPodracer() == null)
            return r;
        Map<String, Object> podracer = new LinkedHashMap<>();
        podracer.put("cardId", racer.getPodracer().getCardId());
        podracer.put("blueprintId", racer.getPodracer().getBlueprintId(true));
        podracer.put("title", racer.getPodracer().getBlueprint().getTitle());
        r.put("podracer", podracer);
        float total = PodraceTable.getTotal(game, racer);
        r.put("total", total);
        r.put("lap", racer.getLap());
        r.put("progress", table.progressOf(total));
        r.put("damaged", racer.isDamaged());
        r.put("noDraw", racer.isDrawsNoneNextLeg());
        r.put("force", gameState.getForcePile(racer.getSeat()).size());
        r.put("reserve", gameState.getReserveDeckSize(racer.getSeat()));
        r.put("used", gameState.getUsedPile(racer.getSeat()).size());
        r.put("lost", gameState.getLostPile(racer.getSeat()).size());
        List<Map<String, Object>> destinies = new ArrayList<>();
        for (PhysicalCard card : PodraceTable.getRaceDestinies(game, racer)) {
            float printed = card.getDestinyNumberToUse();
            float value = game.getModifiersQuerying().getRaceDestiny(gameState, card);
            destinies.add(card(new PodraceShownCard(card.getCardId(), card.getBlueprintId(true), card.getBlueprint().getTitle(), printed, value - printed, value, null)));
        }
        r.put("destinies", destinies);
        List<PhysicalCard> hand = gameState.getHand(racer.getSeat());
        r.put("handCount", hand.size());
        if (racer.getSeat().equals(viewer)) {
            List<Map<String, Object>> cards = new ArrayList<>();
            for (PhysicalCard card : hand) {
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("cardId", card.getCardId());
                c.put("blueprintId", card.getBlueprintId(true));
                c.put("title", card.getBlueprint().getTitle());
                c.put("printed", card.getBlueprint().getDestiny());
                PitCard pitCard = PitCard.forBlueprint(card.getBlueprintId(true));
                c.put("short", pitCard != null ? pitCard.getText() : "No racing text: Podrace Prep or Either Way, You Win can race it.");
                c.put("cost", pitCard != null ? pitCard.getCost() : null);
                cards.add(c);
            }
            r.put("hand", cards);
        }
        return r;
    }

    private static Map<String, Object> event(PodraceEvent event, String viewer) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("id", event.getId());
        e.put("leg", event.getLeg());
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
                for (PodraceShownCard card : event.getCards())
                    cards.add(card(card));
                e.put("cards", cards);
            }
        }
        e.putAll(event.getExtra());
        e.put("text", event.getText());
        e.put("totals", event.getTotals());
        e.put("force", event.getForce());
        return e;
    }

    private static Map<String, Object> card(PodraceShownCard card) {
        if (card == null)
            return null;
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("cardId", card.cardId());
        c.put("blueprintId", card.blueprintId());
        c.put("title", card.title());
        c.put("printed", card.printed());
        if (card.bonus() != null)
            c.put("bonus", card.bonus());
        if (card.value() != null)
            c.put("value", card.value());
        if (card.kept() != null)
            c.put("kept", card.kept());
        return c;
    }
}
