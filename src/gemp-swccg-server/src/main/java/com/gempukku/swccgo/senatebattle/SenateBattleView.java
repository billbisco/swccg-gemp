package com.gempukku.swccgo.senatebattle;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.senatebattle.Delegation;
import com.gempukku.swccgo.logic.senatebattle.EffectOnTable;
import com.gempukku.swccgo.logic.senatebattle.Issue;
import com.gempukku.swccgo.logic.senatebattle.Motion;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.Position;
import com.gempukku.swccgo.logic.senatebattle.PrintedSenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleEvent;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleOption;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.Senator;
import com.gempukku.swccgo.logic.senatebattle.ShownCard;
import com.gempukku.swccgo.logic.senatebattle.SideState;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
import com.gempukku.swccgo.logic.senatebattle.Twist;
import com.gempukku.swccgo.stakes.StakesView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What one viewer sees of a Senate battle, as plain data for its page.
 *
 * <p>The Senate, the damage, the Effects, this motion and the next are open. A player's hand, what the player knows of the own
 * deck, cards only the player has looked at and what the player is being asked are shown only to them.</p>
 */
public final class SenateBattleView {
    /** The next cards of the own Reserve Deck that the page shows, known or not. */
    private static final int NEXT = 4;

    private SenateBattleView() {
    }

    /** The view for a viewer, or null if the game is not a Senate battle. */
    public static Map<String, Object> build(SwccgGameMediator mediator, String viewer) {
        SenateBattleTable table = mediator.getSenateBattleTable();
        if (table == null)
            return null;
        return mediator.readSabaccTable(() -> build(mediator.getSwccgGame(), table, mediator.getSenateBattleInfo(), viewer, mediator.getAwaitingDecision(viewer)));
    }

    /** As above, from the parts: call it while the game stands still. */
    static Map<String, Object> build(SwccgGame game, SenateBattleTable table, String info, String viewer, AwaitingDecision decision) {
        Map<String, Object> view = new LinkedHashMap<>();
        Delegation viewers = table.getDelegation(viewer);
        view.put("info", info != null ? JSON.parseObject(info) : Map.of());
        view.put("role", viewers != null ? "player" : "spectator");
        view.put("phase", game.isFinished() ? "finished" : table.getPhase());
        view.put("number", table.getNumber());
        view.put("target", table.getTarget());
        view.put("turn", table.getTurn() != null ? table.getTurn().getSeat() : null);
        view.put("proposer", table.getProposer() != null ? table.getProposer().getSeat() : null);
        view.put("motion", motion(table, table.getMotion()));
        view.put("next", motion(table, table.getNext()));
        view.put("tutorial", table.isTutorial());
        view.put("printed", table.isPrinted());
        view.put("finished", game.isFinished());
        view.put("winner", table.getWinner() != null ? table.getWinner() : game.isFinished() ? game.getWinner() : null);
        view.put("summary", table.getSummary());
        // A game that ended before its time: who left it
        if (game.isFinished() && table.getWinner() == null && game.getWinner() != null && table.getDelegation(game.getWinner()) != null)
            view.put("left", table.getOther(table.getDelegation(game.getWinner())).getSeat());
        view.put("stakes", StakesView.of(table.getStakes(), viewer));

        List<Delegation> sides = new ArrayList<>(table.getDelegations());
        if (viewers != null && sides.get(0) != viewers)
            Collections.reverse(sides);
        List<Map<String, Object>> shownSides = new ArrayList<>();
        for (Delegation side : sides)
            shownSides.add(side(game, table, side, viewer));
        view.put("sides", shownSides);

        List<Map<String, Object>> events = new ArrayList<>();
        for (SenateBattleEvent event : table.getEvents())
            events.add(event(event, viewer));
        view.put("events", events);

        if (viewers == null || decision == null || game.isFinished())
            return view;
        Map<String, Object> bet = StakesView.bet(table.getStakes(), viewer, decision);
        List<SenateBattleOption> options = table.getOptions(viewer);
        if (bet != null)
            view.put("decision", bet);
        else if (options != null)
            view.put("decision", decision(decision, table.getAsk(viewer), options));
        return view;
    }

    private static Map<String, Object> decision(AwaitingDecision decision, String ask, List<SenateBattleOption> options) {
        Map<String, Object> asked = new LinkedHashMap<>();
        asked.put("id", decision.getAwaitingDecisionId());
        asked.put("type", decision.getDecisionType().name());
        asked.put("text", decision.getText());
        asked.put("ask", ask);
        List<Map<String, Object>> shown = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            SenateBattleOption option = options.get(i);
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
            if (option.value() != null)
                o.put("value", option.value());
            shown.add(o);
        }
        asked.put("options", shown);
        return asked;
    }

    private static Map<String, Object> motion(SenateBattleTable table, Motion motion) {
        if (motion == null)
            return null;
        Twist twist = motion.getTwist();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", motion.getId());
        m.put("blueprintId", motion.getBlueprintId());
        m.put("title", motion.getTitle());
        m.put("issue", motion.getIssue().getName());
        m.put("pro", motion.getPro().getId());
        m.put("resolution", motion.getResolution());
        // by the printed rules nobody agrees or disagrees with a motion
        m.put("for", table.isPrinted() ? List.of() : SenateBattleLeaders.agendas(motion.getAgendas(Position.FOR)));
        m.put("against", table.isPrinted() ? List.of() : SenateBattleLeaders.agendas(motion.getAgendas(Position.AGAINST)));
        m.put("twist", twist == Twist.NONE ? null : twist.getName());
        m.put("twistId", twist == Twist.NONE ? null : twist.name());
        m.put("twistText", twist == Twist.NONE ? null : twist.getText());
        return m;
    }

    private static Map<String, Object> side(SwccgGame game, SenateBattleTable table, Delegation side, String viewer) {
        GameState gameState = game.getGameState();
        SenateBattleLeaders.Entry sheet = SenateBattleLeaders.get().byId(side.getId());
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
        s.put("position", side.getPosition() != null ? side.getPosition().getId() : null);
        s.put("damage", side.getDamage());
        s.put("majority", table.hasMajority(side));
        s.put("politics", table.politics(side));
        s.put("ability", table.ability(side));
        s.put("destiny", side.getDestiny());
        s.put("total", table.total(side));
        s.put("attrition", side.getAttrition());
        s.put("battleDamage", side.getBattleDamage());
        s.put("battleDestinies", table.battleDestinies(side));
        s.put("lobbyLeft", table.getLobbiesLeft(side));
        List<Map<String, Object>> effects = new ArrayList<>();
        for (EffectOnTable effect : side.getEffects())
            effects.add(effect(table, effect));
        s.put("effects", effects);
        if (table instanceof PrintedSenateBattleTable printed) {
            Map<String, Object> objective = new LinkedHashMap<>();
            objective.put("blueprintId", printed.getObjective(side));
            objective.put("title", printed.getObjectiveTitle(side));
            objective.put("text", printed.getObjectiveText(side));
            objective.put("flipped", printed.isFlipped(side));
            objective.put("senators", printed.countSenators(side));
            s.put("objective", objective);
        }
        List<Map<String, Object>> floor = new ArrayList<>();
        for (Senator senator : side.getFloor())
            floor.add(senator(table, side, senator));
        s.put("floor", floor);
        if (gameState == null)
            return s;
        s.put("force", gameState.getForcePile(seat).size());
        s.put("reserve", gameState.getReserveDeckSize(seat));
        s.put("lost", gameState.getLostPile(seat).size());
        List<PhysicalCard> hand = gameState.getHand(seat);
        s.put("handCount", hand.size());
        if (!own)
            return s;
        List<Map<String, Object>> cards = new ArrayList<>();
        for (PhysicalCard card : hand)
            cards.add(inHand(table, side, card));
        s.put("hand", cards);
        List<Object> next = new ArrayList<>();
        List<PhysicalCard> reserve = gameState.getReserveDeck(seat);
        for (PhysicalCard card : reserve.subList(0, Math.min(NEXT, reserve.size())))
            next.add(side.knows(card) ? card.getBlueprint().getDestiny() : null);
        s.put("next", next);
        return s;
    }

    private static Map<String, Object> inHand(SenateBattleTable table, Delegation side, PhysicalCard card) {
        String id = card.getBlueprintId(true);
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("cardId", card.getCardId());
        c.put("blueprintId", id);
        c.put("title", card.getBlueprint().getTitle());
        c.put("destiny", card.getBlueprint().getDestiny());
        c.put("barred", side.barredAsUnique(card));
        Politician politician = Politician.forBlueprint(id);
        Tactic tactic = Tactic.forBlueprint(id);
        if (politician != null) {
            c.put("short", SenateBattleLeaders.about(politician, table.isPrinted()));
            c.put("when", Tactic.When.TURN.getText());
            c.put("cost", politician.getDeploy());
            Map<String, Object> p = politician(table, politician);
            p.put("standing", table.standing(side, politician).getId());
            c.put("politician", p);
        } else if (tactic != null) {
            c.put("short", table.textOf(tactic, id));
            c.put("when", table.whenFor(tactic));
            c.put("cost", table.cost(table.forceFor(tactic)));
        }
        return c;
    }

    private static Map<String, Object> senator(SenateBattleTable table, Delegation side, Senator senator) {
        Map<String, Object> d = politician(table, senator.getPolitician());
        d.put("cardId", senator.getCardId());
        d.put("politics", table.politics(senator));
        d.put("forfeit", table.forfeit(senator));
        d.put("leader", senator.isLeader());
        d.put("standing", table.standing(side, senator.getPolitician()).getId());
        d.put("whipped", senator.isWhipped());
        d.put("crossed", senator.hasCrossed());
        d.put("discredited", senator.isDiscredited());
        d.put("silenced", senator.isSilenced());
        d.put("textActive", table.isTextActive(senator));
        return d;
    }

    /** A politician as printed. */
    private static Map<String, Object> politician(SenateBattleTable table, Politician politician) {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("blueprintId", politician.getBlueprintId());
        p.put("name", politician.getName());
        p.put("portrait", SenateBattleLeaders.portrait(politician));
        p.put("politics", table.politicsOf(politician));
        p.put("printedPolitics", table.politicsOf(politician));
        p.put("ability", politician.getAbility());
        p.put("forfeit", politician.getForfeit());
        p.put("agendas", SenateBattleLeaders.agendas(table.agendasOf(politician)));
        List<Map<String, Object>> conscience = new ArrayList<>();
        for (Map.Entry<Issue, Position> stance : (table.isPrinted() ? Map.<Issue, Position>of() : politician.getConscience()).entrySet()) {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("issue", stance.getKey().getName());
            c.put("stance", stance.getValue().getId());
            conscience.add(c);
        }
        p.put("conscience", conscience);
        p.put("text", table.textOf(politician));
        p.put("senator", table.isPrinted() && PrintedSenateBattleTable.isSenator(politician));
        return p;
    }

    private static Map<String, Object> effect(SenateBattleTable table, EffectOnTable effect) {
        PhysicalCard card = effect.getCard(), senator = effect.getSenator();
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("cardId", card.getCardId());
        e.put("blueprintId", card.getBlueprintId(true));
        e.put("title", card.getBlueprint().getTitle());
        e.put("text", table.textOf(effect.getTactic(), card.getBlueprintId(true)));
        e.put("used", effect.isUsed());
        Politician politician = senator != null ? Politician.forBlueprint(senator.getBlueprintId(true)) : null;
        if (politician != null) {
            Map<String, Object> p = politician(table, politician);
            p.put("cardId", senator.getCardId());
            e.put("senator", p);
        } else
            e.put("senator", null);
        return e;
    }

    private static Map<String, Object> event(SenateBattleEvent event, String viewer) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("id", event.getId());
        e.put("motion", event.getMotion());
        e.put("type", event.getType());
        e.put("seat", event.getSeat());
        Map<String, Object> state = new LinkedHashMap<>();
        for (Map.Entry<String, SideState> each : event.getState().entrySet())
            state.put(each.getKey(), state(each.getValue()));
        e.put("state", state);
        if (event.isOnlyForSeat() && !viewer.equals(event.getSeat())) {
            // the words may name the cards
            e.put("count", event.getCards() != null ? event.getCards().size() : 0);
            return e;
        }
        if (event.getCard() != null)
            e.put("card", card(event.getCard()));
        if (event.getCards() != null) {
            List<Map<String, Object>> cards = new ArrayList<>();
            for (ShownCard card : event.getCards())
                cards.add(card(card));
            e.put("cards", cards);
        }
        e.putAll(event.getExtra());
        e.put("text", event.getText());
        return e;
    }

    private static Map<String, Object> state(SideState state) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("damage", state.damage());
        s.put("force", state.force());
        s.put("politics", state.politics());
        s.put("ability", state.ability());
        s.put("destiny", state.destiny());
        s.put("draws", state.draws());
        s.put("attrition", state.attrition());
        s.put("battleDamage", state.battleDamage());
        return s;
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
