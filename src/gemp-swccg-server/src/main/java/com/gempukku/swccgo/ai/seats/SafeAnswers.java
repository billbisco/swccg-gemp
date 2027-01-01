package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Answers to try when a bot has no usable one of its own: passing first, then every plain choice. Used when a bot's
 * answer is refused, when its code fails, and to end a loop.
 */
public final class SafeAnswers {
    private static final int MOST = 60;

    private SafeAnswers() {
    }

    /** The answers to try, in order. Never empty. */
    public static List<String> of(AwaitingDecision decision) {
        Set<String> answers = new LinkedHashSet<>();
        Map<String, String[]> params = decision.getDecisionParameters();
        AwaitingDecisionType type = decision.getDecisionType();
        if (type == AwaitingDecisionType.MULTIPLE_CHOICE) {
            // "You have not activated Force. Do you want to Pass?": here No goes back to the question before
            String text = decision.getText() == null ? "" : decision.getText().toLowerCase(Locale.ROOT);
            String[] results = params.get("results");
            for (int i = 0; text.contains("want to pass") && results != null && i < results.length; i++)
                if ("yes".equalsIgnoreCase(results[i]))
                    answers.add(String.valueOf(i));
            addIndexes(answers, params.get("results"));
            answers.add("0");
        } else if (type == AwaitingDecisionType.INTEGER) {
            for (String name : new String[]{"min", "defaultValue", "max"})
                if (params.get(name) != null)
                    answers.add(params.get(name)[0]);
            answers.add("0");
        } else if (type == AwaitingDecisionType.ACTION_CHOICE || type == AwaitingDecisionType.CARD_ACTION_CHOICE) {
            answers.add("");
            addIndexes(answers, params.get("actionText"));
        } else {
            answers.add("");
            addCards(answers, params);
        }
        List<String> list = new ArrayList<>(answers);
        return list.size() > MOST ? list.subList(0, MOST) : list;
    }

    /** The position of each choice, those that decline first. */
    private static void addIndexes(Set<String> answers, String[] texts) {
        if (texts == null)
            return;
        for (int i = 0; i < texts.length; i++)
            if (isDeclining(texts[i]))
                answers.add(String.valueOf(i));
        for (int i = 0; i < texts.length; i++)
            answers.add(String.valueOf(i));
    }

    static boolean isDeclining(String text) {
        String lower = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        return lower.equals("pass") || lower.equals("no") || lower.equals("cancel") || lower.equals("done");
    }

    /** The fewest cards allowed, starting at each card in turn. */
    private static void addCards(Set<String> answers, Map<String, String[]> params) {
        String[] ids = params.get("cardId");
        if (ids == null)
            return;
        String[] selectable = params.get("selectable");
        List<String> free = new ArrayList<>();
        for (int i = 0; i < ids.length; i++)
            if (selectable == null || i >= selectable.length || Boolean.parseBoolean(selectable[i]))
                free.add(ids[i]);
        int count = Math.max(1, number(params.get("min"), 0));
        if (count > free.size())
            return;
        for (int start = 0; start < free.size(); start++) {
            List<String> chosen = new ArrayList<>();
            for (int i = 0; i < count; i++)
                chosen.add(free.get((start + i) % free.size()));
            answers.add(String.join(",", chosen));
        }
    }

    static int number(String[] value, int otherwise) {
        try {
            return value == null || value.length == 0 || value[0] == null ? otherwise : Integer.parseInt(value[0]);
        } catch (NumberFormatException e) {
            return otherwise;
        }
    }
}
