package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Answers the decisions of a player who is out while the action in progress is finished: pass when that is allowed,
 * otherwise the first legal answer.
 */
public final class ForcedAnswers {
    private ForcedAnswers() {
    }

    /** @return false when none of the simple answers is legal */
    public static boolean answer(AwaitingDecision decision) {
        for (String answer : answers(decision)) {
            try {
                decision.decisionMade(answer);
                return true;
            } catch (DecisionResultInvalidException e) {
                // not a legal answer to this one: try the next
            }
        }
        return false;
    }

    /** The simple answers to try, in order. */
    public static List<String> answers(AwaitingDecision decision) {
        Map<String, String[]> parameters = decision.getDecisionParameters();
        List<String> answers = new ArrayList<>();
        switch (decision.getDecisionType()) {
            case INTEGER:
                answers.add(first(parameters.get("min"), "0"));
                answers.add(first(parameters.get("defaultValue"), "0"));
                break;
            case MULTIPLE_CHOICE:
                String[] results = parameters.get("results");
                for (int i = 0; results != null && i < results.length; i++)
                    answers.add(String.valueOf(i));
                break;
            case ARBITRARY_CARDS:
            case CARD_SELECTION:
                answers.add(cards(parameters));
                break;
            case CARD_ACTION_CHOICE:
            case ACTION_CHOICE:
                answers.add("");
                answers.add("0");
                break;
            default:
                answers.add("");
        }
        return answers;
    }

    private static String cards(Map<String, String[]> parameters) {
        int needed = Integer.parseInt(first(parameters.get("min"), "0"));
        String[] cards = parameters.get("cardId");
        String[] selectable = parameters.get("selectable");
        List<String> chosen = new ArrayList<>();
        for (int i = 0; cards != null && i < cards.length && chosen.size() < needed; i++) {
            if (selectable == null || i >= selectable.length || Boolean.parseBoolean(selectable[i]))
                chosen.add(cards[i]);
        }
        return String.join(",", chosen);
    }

    private static String first(String[] values, String otherwise) {
        return values == null || values.length == 0 ? otherwise : values[0];
    }
}
