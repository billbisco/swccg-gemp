package com.gempukku.swccgo.stakes;

import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.stakes.Stakes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What a game page shows of a bet: everybody sees the bet, only the player their credits. */
public final class StakesView {
    private StakesView() {
    }

    /** The "stakes" of a view. Without stakes the game is for fun. */
    public static Map<String, Object> of(Stakes stakes, String viewer) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("forFun", stakes == null);
        if (stakes == null)
            return view;
        view.put("bet", stakes.getBet());
        view.put("pays", stakes.getPays());
        view.put("change", stakes.getChange());
        if (stakes.getPlayer().equals(viewer))
            view.put("balance", stakes.getBalance());
        return view;
    }

    /** The question for the bet as the page wants it, or null when something else (or nothing) is asked. */
    public static Map<String, Object> bet(Stakes stakes, String viewer, AwaitingDecision decision) {
        if (stakes == null || decision == null || !stakes.getPlayer().equals(viewer) || decision.getDecisionType() != AwaitingDecisionType.INTEGER)
            return null;
        Map<String, Object> bet = new LinkedHashMap<>();
        bet.put("min", 1);
        bet.put("max", Integer.parseInt(decision.getDecisionParameters().get("max")[0]));
        bet.put("balance", stakes.getBalance());
        bet.put("pays", stakes.getPays());
        bet.put("currency", "credits");
        Map<String, Object> asked = new LinkedHashMap<>();
        asked.put("id", decision.getAwaitingDecisionId());
        asked.put("type", decision.getDecisionType().name());
        asked.put("text", "Choose your bet");
        asked.put("ask", "bet");
        asked.put("options", List.of());
        asked.put("bet", bet);
        return asked;
    }
}
