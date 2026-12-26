package com.gempukku.swccgo.senate;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.senate.Delegate;
import com.gempukku.swccgo.logic.senate.Delegation;
import com.gempukku.swccgo.logic.senate.HouseRule;
import com.gempukku.swccgo.logic.senate.Motion;
import com.gempukku.swccgo.logic.senate.Politician;
import com.gempukku.swccgo.logic.senate.SenateEvent;
import com.gempukku.swccgo.logic.senate.SenateOption;
import com.gempukku.swccgo.logic.senate.SenateTable;
import com.gempukku.swccgo.logic.senate.ShownCard;
import com.gempukku.swccgo.logic.senate.Tactic;
import com.gempukku.swccgo.logic.timing.processes.senate.SenateGameProcess;
import com.gempukku.swccgo.stakes.StakesView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What one viewer sees of a Senate debate, as plain data for its page.
 *
 * <p>The floor, the votes and the rancor are open. A player's hand, what the player knows of the own deck and what the
 * player is being asked are shown only to them.</p>
 */
public final class SenateTableView {
    /** The next cards of the own Reserve Deck that the page shows, known or not. */
    private static final int NEXT = 4;

    private SenateTableView() {
    }

    /** The view for a viewer, or null if the game is not a Senate debate. */
    public static Map<String, Object> build(SwccgGameMediator mediator, String viewer) {
        SenateTable table = mediator.getSenateTable();
        if (table == null)
            return null;
        return mediator.readSabaccTable(() -> build(mediator.getSwccgGame(), table, mediator.getSenateInfo(), viewer, mediator.getAwaitingDecision(viewer)));
    }

    /** As above, from the parts: call it while the game stands still. */
    static Map<String, Object> build(SwccgGame game, SenateTable table, String info, String viewer, AwaitingDecision decision) {
        Map<String, Object> view = new LinkedHashMap<>();
        Delegation viewers = table.getDelegation(viewer);
        view.put("info", info != null ? JSON.parseObject(info) : Map.of());
        view.put("role", viewers != null ? "player" : "spectator");
        view.put("phase", game.isFinished() ? "finished" : table.getPhase());
        view.put("number", table.getNumber());
        view.put("target", table.getTarget());
        view.put("rancor", table.getRancor());
        view.put("turn", table.getTurn() != null ? table.getTurn().getSeat() : null);
        view.put("proposer", table.getProposer() != null ? table.getProposer().getSeat() : null);
        view.put("motion", table.getMotion() != null ? motion(table.getMotion()) : null);
        view.put("finished", game.isFinished());
        view.put("winner", table.getWinner() != null ? table.getWinner() : game.isFinished() ? game.getWinner() : null);
        view.put("summary", table.getSummary());
        view.put("stakes", StakesView.of(table.getStakes(), viewer));

        List<Delegation> sides = new ArrayList<>(table.getDelegations());
        if (viewers != null && sides.get(0) != viewers)
            Collections.reverse(sides);
        List<Map<String, Object>> shownSides = new ArrayList<>();
        for (Delegation side : sides)
            shownSides.add(side(game, table, side, viewer));
        view.put("sides", shownSides);

        List<Map<String, Object>> events = new ArrayList<>();
        for (SenateEvent event : table.getEvents())
            events.add(event(event, viewer));
        view.put("events", events);

        if (viewers == null || decision == null || game.isFinished())
            return view;
        Map<String, Object> bet = StakesView.bet(table.getStakes(), viewer, decision);
        List<SenateOption> options = table.getOptions(viewer);
        if (bet != null)
            view.put("decision", bet);
        else if (options != null)
            view.put("decision", decision(decision, table.getAsk(viewer), options));
        return view;
    }

    private static Map<String, Object> decision(AwaitingDecision decision, String ask, List<SenateOption> options) {
        Map<String, Object> asked = new LinkedHashMap<>();
        asked.put("id", decision.getAwaitingDecisionId());
        asked.put("type", decision.getDecisionType().name());
        asked.put("text", decision.getText());
        asked.put("ask", ask);
        List<Map<String, Object>> shown = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            SenateOption option = options.get(i);
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("index", i);
            o.put("kind", option.kind());
            o.put("action", option.action());
            o.put("label", option.label());
            o.put("detail", option.detail());
            o.put("cost", option.cost());
            o.put("card", card(option.card()));
            o.put("actor", option.actor());
            o.put("target", option.target());
            // which comeback fits is for the player to find out
            if (option.value() != null && !"comeback".equals(option.kind()))
                o.put("value", option.value());
            if ("motion".equals(option.kind()))
                o.put("motion", motion(Motion.values()[option.value()]));
            shown.add(o);
        }
        asked.put("options", shown);
        return asked;
    }

    private static Map<String, Object> motion(Motion motion) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("blueprintId", motion.getBlueprintId());
        m.put("title", motion.getTitle());
        m.put("resolution", motion.getResolution());
        m.put("agenda", motion.getAgenda().getHumanReadable());
        m.put("patience", motion.getPatience());
        m.put("rule", motion.getRule() == HouseRule.NONE ? null : motion.getRule().getName());
        m.put("ruleText", motion.getRule() == HouseRule.NONE ? null : motion.getRule().getText());
        m.put("law", motion.getLaw().getText());
        return m;
    }

    private static Map<String, Object> side(SwccgGame game, SenateTable table, Delegation side, String viewer) {
        GameState gameState = game.getGameState();
        SenateLeaders.Entry sheet = SenateLeaders.get().byId(side.getId());
        String seat = side.getSeat();
        boolean own = seat.equals(viewer);
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("seat", seat);
        s.put("leaderId", side.getId());
        s.put("name", side.getName());
        s.put("world", sheet != null ? sheet.getWorld() : null);
        s.put("side", side.getSide().name());
        s.put("you", own);
        s.put("ai", side.isAi());
        s.put("ability", side.getAbility().getText());
        s.put("abilityUsed", side.isAbilityUsed() || side.hasDeflected());
        s.put("wins", side.getWins());
        s.put("votes", side.getVotes());
        s.put("nextBonus", side.getNextBonus());
        s.put("nextRancor", side.getNextRancor());
        s.put("hovercam", side.hasHovercam());
        s.put("hushed", side.isHushed());
        List<Map<String, Object>> laws = new ArrayList<>();
        for (Motion law : side.getLaws())
            laws.add(motion(law));
        s.put("laws", laws);
        List<Map<String, Object>> floor = new ArrayList<>();
        for (Delegate delegate : side.getFloor()) {
            Map<String, Object> d = new LinkedHashMap<>(politician(delegate.getPolitician()));
            d.put("cardId", delegate.getCard().getCardId());
            d.put("politics", table.politics(side, delegate));
            d.put("leader", delegate.isLeader());
            d.put("spoken", delegate.hasSpoken());
            d.put("shamed", delegate.isShamed());
            d.put("onTopic", table.isOnTopic(delegate));
            floor.add(d);
        }
        s.put("floor", floor);
        if (gameState == null)
            return s;
        s.put("force", gameState.getForcePile(seat).size());
        s.put("reserve", gameState.getReserveDeckSize(seat));
        List<PhysicalCard> hand = gameState.getHand(seat);
        s.put("handCount", hand.size());
        if (!own)
            return s;
        List<Map<String, Object>> cards = new ArrayList<>();
        for (PhysicalCard card : hand) {
            String id = card.getBlueprintId(true);
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("cardId", card.getCardId());
            c.put("blueprintId", id);
            c.put("title", card.getBlueprint().getTitle());
            c.put("destiny", card.getBlueprint().getDestiny());
            Politician politician = Politician.forBlueprint(id);
            Tactic tactic = Tactic.forBlueprint(id);
            if (politician != null) {
                c.put("short", SenateLeaders.about(politician));
                c.put("cost", table.costToJoin(side, politician));
                c.put("politician", politician(politician));
            } else if (tactic != null) {
                c.put("short", tactic.getText());
                c.put("when", tactic.getWhen().getText());
                c.put("cost", tactic.getForce());
            }
            cards.add(c);
        }
        s.put("hand", cards);
        List<Object> next = new ArrayList<>();
        List<PhysicalCard> reserve = gameState.getReserveDeck(seat);
        for (PhysicalCard card : reserve.subList(0, Math.min(NEXT, reserve.size())))
            next.add(side.knows(card) ? (Object) SenateGameProcess.destinyNumber(card) : null);
        s.put("next", next);
        return s;
    }

    private static Map<String, Object> politician(Politician politician) {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("blueprintId", politician.getBlueprintId());
        p.put("name", politician.getName());
        p.put("politics", politician.getPolitics());
        List<String> agendas = new ArrayList<>();
        for (Agenda agenda : politician.getAgendas())
            agendas.add(agenda.getHumanReadable().toLowerCase(Locale.ROOT));
        p.put("agendas", agendas);
        p.put("perk", politician.getPerk().getText());
        p.put("portrait", SenateLeaders.portrait(politician));
        return p;
    }

    private static Map<String, Object> event(SenateEvent event, String viewer) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("id", event.getId());
        e.put("motion", event.getMotion());
        e.put("type", event.getType());
        e.put("seat", event.getSeat());
        e.put("rancor", event.getRancor());
        e.put("votes", event.getVotes());
        e.put("force", event.getForce());
        e.put("wins", event.getWins());
        if (event.getCard() != null)
            e.put("card", card(event.getCard()));
        if (event.getCards() != null) {
            if (event.isOnlyForSeat() && !viewer.equals(event.getSeat()))
                e.put("count", event.getCards().size());
            else {
                List<Map<String, Object>> cards = new ArrayList<>();
                for (ShownCard card : event.getCards())
                    cards.add(card(card));
                e.put("cards", cards);
            }
        }
        e.putAll(event.getExtra());
        e.put("text", event.getText());
        return e;
    }

    private static Map<String, Object> card(ShownCard card) {
        if (card == null)
            return null;
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("cardId", card.cardId());
        c.put("blueprintId", card.blueprintId());
        c.put("title", card.title());
        c.put("destiny", card.destiny());
        return c;
    }
}
