package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Somebody who tries everything: any allowed answer, picked by a random number with a fixed seed. Uses cards and responses
 * the bots leave alone. Passes now and then, so that turns end.
 */
final class ScriptedPerson implements SwccgAiController {
    private final Random _random;

    ScriptedPerson(long seed) {
        _random = new Random(seed);
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        Map<String, String[]> params = decision.getDecisionParameters();
        switch (decision.getDecisionType()) {
            case CARD_ACTION_CHOICE:
            case ACTION_CHOICE: {
                String[] actions = params.get("actionId");
                boolean mayPass = params.get("noPass") != null && !"true".equals(params.get("noPass")[0]);
                if (actions == null || actions.length == 0 || mayPass && _random.nextInt(5) < 2)
                    return "";
                return String.valueOf(_random.nextInt(actions.length));
            }
            case MULTIPLE_CHOICE: {
                String[] results = params.get("results");
                String text = String.valueOf(decision.getText()).toLowerCase(Locale.ROOT);
                if (text.contains("want to pass") || text.contains("start game"))
                    return "0";
                return String.valueOf(_random.nextInt(results.length));
            }
            case INTEGER: {
                int min = SafeAnswers.number(params.get("min"), 0), max = SafeAnswers.number(params.get("max"), min);
                return String.valueOf(max <= min ? min : min + _random.nextInt(max - min + 1));
            }
            case CARD_SELECTION:
            case ARBITRARY_CARDS: {
                String[] ids = params.get("cardId"), selectable = params.get("selectable");
                List<String> free = new ArrayList<>();
                for (int i = 0; ids != null && i < ids.length; i++)
                    if (selectable == null || i >= selectable.length || Boolean.parseBoolean(selectable[i]))
                        free.add(ids[i]);
                int min = Math.min(SafeAnswers.number(params.get("min"), 0), free.size());
                int max = Math.min(SafeAnswers.number(params.get("max"), free.size()), free.size());
                Collections.shuffle(free, _random);
                int count = Math.max(min, Math.min(max, min + _random.nextInt(2)));
                return String.join(",", free.subList(0, count));
            }
            default:
                return "";
        }
    }
}
