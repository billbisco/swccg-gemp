package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.ai.sabacc.SabaccHand;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccSay;
import com.gempukku.swccgo.logic.sabacc.SabaccShownCard;
import com.gempukku.swccgo.logic.sabacc.SabaccSwap;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;

import java.util.*;

/**
 * What one viewer sees at a sabacc table (swccg-guild/work#89), as plain data for the sabacc table page.
 *
 * <p>The punter sees their own hand face up and the dealer's face down until it is revealed. A spectator sees both
 * hands face down until they are revealed. Nobody is shown a card they could not see at a real table.</p>
 */
public final class SabaccTableView {
    /** The table option "Aid: Best values" in the table's info (off by default, swccg-guild/work#89). */
    public static final String BEST_VALUES_AID = "bestValuesAid";

    /** Whether a table, by its info JSON, offers the "Best values" aid; off when the info does not say so. */
    public static boolean bestValuesAid(String tableInfo) {
        if (tableInfo == null || tableInfo.isEmpty())
            return false;
        return JSON.parseObject(tableInfo).getBooleanValue(BEST_VALUES_AID);
    }

    private SabaccTableView() {
    }

    /** The view for a viewer, or null if the game is not a sabacc table. */
    public static Map<String, Object> build(SwccgGameMediator mediator, String viewer) {
        SabaccTable table = mediator.getSabaccTable();
        if (table == null)
            return null;
        return mediator.readSabaccTable(() -> {
            boolean people = table.isBetweenPlayers();
            SwccgGame game = mediator.getSwccgGame();
            GameState gameState = game.getGameState();
            String dealer = table.getDealerPlayerId();
            String punter = game.getOpponent(dealer);
            String role = viewer.equals(punter) ? "punter" : viewer.equals(dealer) ? "dealer" : "spectator";
            SabaccVariant variant = table.getPlayedVariant();

            Map<String, Object> view = new LinkedHashMap<>();
            view.put("table", mediator.getSabaccTableInfo() != null ? JSON.parseObject(mediator.getSabaccTableInfo()) : Map.of());
            view.put("role", role);
            view.put("punter", punter);
            view.put("dealerSeat", dealer);
            view.put("phase", game.isFinished() ? "closed" : table.getPhase());
            view.put("handInProgress", gameState != null && gameState.getSabaccState() != null);
            view.put("hand", table.getHandNumber());
            view.put("bet", table.getBet());
            view.put("balance", table.getPunterBalance());
            view.put("startingBalance", table.getPunterStartingBalance());
            view.put("currency", table.getListener().currency());
            view.put("closedReason", table.getClosedReason());
            view.put("finished", game.isFinished());

            if (gameState != null) {
                Map<String, Object> shoe = new LinkedHashMap<>();
                shoe.put("dealer", gameState.getReserveDeckSize(dealer));
                shoe.put("punter", gameState.getReserveDeckSize(punter));
                view.put("shoe", shoe);
                view.put("dealerHand", hand(game, dealer, viewer, variant, table));
                view.put("punterHand", hand(game, punter, viewer, variant, table));
            }

            Map<String, Object> result = lastResult(table);
            if (result != null)
                view.put("lastResult", result);

            List<Map<String, Object>> says = new ArrayList<>();
            for (SabaccSay say : table.getSays()) {
                Map<String, Object> s = new LinkedHashMap<>();
                s.put("id", say.id());
                s.put("text", say.text());
                s.put("translation", say.translation());
                s.put("mood", say.mood());
                s.put("ageMs", System.currentTimeMillis() - say.atMillis());
                says.add(s);
            }
            view.put("says", says);

            if (!"spectator".equals(role)) {
                AwaitingDecision decision = mediator.getAwaitingDecision(viewer);
                if (decision != null) {
                    Map<String, Object> d = new LinkedHashMap<>();
                    d.put("id", decision.getAwaitingDecisionId());
                    d.put("type", decision.getDecisionType().name());
                    d.put("text", decision.getText());
                    Map<String, Object> params = new LinkedHashMap<>();
                    for (Map.Entry<String, String[]> e : decision.getDecisionParameters().entrySet())
                        params.put(e.getKey(), e.getValue());
                    d.put("params", params);
                    // The cards a card choice offers, so the page can show them (a clone may copy a card on the table)
                    String[] ids = decision.getDecisionParameters().get("cardId");
                    if (ids != null && decision.getDecisionType() == com.gempukku.swccgo.logic.decisions.AwaitingDecisionType.CARD_SELECTION) {
                        List<Map<String, Object>> choices = new ArrayList<>();
                        for (String id : ids) {
                            try {
                                PhysicalCard card = gameState.findCardById(Integer.parseInt(id));
                                if (card == null)
                                    continue;
                                Map<String, Object> c = new LinkedHashMap<>();
                                c.put("cardId", card.getCardId());
                                c.put("blueprintId", card.getBlueprintId(true));
                                c.put("title", card.getBlueprint().getTitle());
                                float value = card.getSabaccCardCloned() != null ? card.getSabaccCardCloned().getSabaccValue() : card.getSabaccValue();
                                c.put("value", value >= 0 ? Math.round(value) : null);
                                choices.add(c);
                            } catch (NumberFormatException ignored) {
                            }
                        }
                        d.put("choices", choices);
                    }
                    view.put("decision", d);
                }
            }
            if (people) {
                view.put("won", game.isFinished() ? game.getWinner() : null);
                betweenPlayers(view, table, viewer);
            }
            return view;
        });
    }

    /**
     * A table of two people (swccg-guild/work#1989): each of them sees the other where the dealer would sit, with the
     * face the other plays as, and themselves as the one who plays. For the one in the dealer's seat everything turns round.
     */
    @SuppressWarnings("unchecked")
    private static void betweenPlayers(Map<String, Object> view, SabaccTable table, String viewer) {
        String host = (String) view.get("dealerSeat"), guest = (String) view.get("punter");
        boolean turned = host.equals(viewer);
        Map<String, Object> info = new LinkedHashMap<>((Map<String, Object>) view.get("table"));
        String across = turned ? guest : host;
        info.put("dealer", across);
        info.put("portrait", info.get(turned ? "guestPortrait" : "portrait"));
        info.put("seat", info.get(turned ? "guestSeat" : "hostSeat"));
        view.put("table", info);
        view.put("theirBalance", table.getListener().balance(across));
        if (!turned)
            return;
        view.put("role", "punter");
        view.put("punter", host);
        view.put("dealerSeat", guest);
        view.put("balance", table.getListener().balance(host));
        swap(view, "dealerHand", "punterHand");
        if (view.get("shoe") instanceof Map)
            swap((Map<String, Object>) view.get("shoe"), "dealer", "punter");
        if (view.get("lastResult") instanceof Map) {
            Map<String, Object> result = (Map<String, Object>) view.get("lastResult");
            swap(result, "dealerTotal", "punterTotal");
            swap(result, "dealerCards", "punterCards");
            result.put("change", -((Number) result.get("change")).intValue());
            Object winner = result.get("winner");
            result.put("winner", "dealer".equals(winner) ? "punter" : "punter".equals(winner) ? "dealer" : winner);
        }
    }

    private static void swap(Map<String, Object> map, String a, String b) {
        Object was = map.get(a);
        map.put(a, map.get(b));
        map.put(b, was);
    }

    /** The last hand's showdown, or null before any: both hands as revealed, and the card the dealer changed, if any. */
    static Map<String, Object> lastResult(SabaccTable table) {
        SabaccHandResult last = table.getLastResult();
        if (last == null)
            return null;
        String dealer = table.getDealerPlayerId();
        Map<String, Object> result = new LinkedHashMap<>();
        // The hand this result is for: during a Call the cheat prompt it's the hand being decided (#1828)
        result.put("hand", table.getLastResultHand() > 0 ? table.getLastResultHand() : table.getHandNumber());
        result.put("callPending", "call".equals(table.getPhase()));
        result.put("winner", last.isDraw() ? "draw" : last.winner().equals(dealer) ? "dealer" : "punter");
        result.put("perfect", last.perfect());
        result.put("winsDouble", last.winsDouble());
        result.put("dealerTotal", last.dealersTotal());
        result.put("punterTotal", last.puntersTotal());
        result.put("dealerCards", shown(last.dealersCards()));
        result.put("punterCards", shown(last.puntersCards()));
        result.put("change", table.getLastChange());
        SabaccSwap swap = table.getLastSwap();
        if (swap != null) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("index", swap.index());
            s.put("from", shown(List.of(swap.from())).get(0));
            s.put("to", shown(List.of(swap.to())).get(0));
            s.put("totalBefore", swap.totalBefore());
            s.put("totalAfter", swap.totalAfter());
            s.put("tell", swap.tell());
            result.put("swap", s);
        }
        return result;
    }

    private static List<Map<String, Object>> shown(List<SabaccShownCard> cards) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (cards == null)
            return out;
        for (SabaccShownCard card : cards) {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("blueprintId", card.blueprintId());
            c.put("title", card.title());
            c.put("value", card.value());
            c.put("kind", card.kind());
            out.add(c);
        }
        return out;
    }

    /** One player's sabacc hand as this viewer may see it. */
    private static Map<String, Object> hand(SwccgGame game, String owner, String viewer, SabaccVariant variant, SabaccTable table) {
        GameState gameState = game.getGameState();
        List<PhysicalCard> cards = new ArrayList<>(gameState.getSabaccHand(owner));
        Map<String, Object> hand = new LinkedHashMap<>();
        hand.put("count", cards.size());
        boolean revealed = !cards.isEmpty() && cards.get(0).getZone() == Zone.REVEALED_SABACC_HAND;
        boolean visible = revealed || owner.equals(viewer);
        hand.put("revealed", revealed);
        if (!visible)
            return hand;
        SabaccHand read = SabaccHand.read(game, owner, variant, table.isWildAndCloneCards(), cards);
        SabaccHand.Plan best = read.best();
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < cards.size(); i++) {
            PhysicalCard card = cards.get(i);
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("cardId", card.getCardId());
            c.put("blueprintId", card.getBlueprintId(true));
            c.put("title", card.getBlueprint().getTitle());
            float value = card.getSabaccCardCloned() != null ? card.getSabaccCardCloned().getSabaccValue() : card.getSabaccValue();
            c.put("value", value >= 0 ? Math.round(value) : null);
            c.put("kind", read.kindOf(i));
            if (card.getSabaccCardCloned() != null)
                c.put("clones", card.getSabaccCardCloned().getBlueprint().getTitle());
            list.add(c);
        }
        hand.put("cards", list);
        if (best != null) {
            hand.put("best", best.total);
            hand.put("low", read.lowest());
            hand.put("high", read.highest());
        }
        return hand;
    }
}
