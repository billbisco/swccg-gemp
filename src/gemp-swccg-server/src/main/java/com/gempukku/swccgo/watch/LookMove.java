package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

import java.util.ArrayList;
import java.util.List;

/**
 * One answer a seat gives in a look check. The same move is played by the JUnit test, by the computer seat of the
 * live game, and by "Do this step for me" in the game page.
 */
public final class LookMove {
    interface Answer {
        /** The answer to send, or null while this decision is not the one the move is for. */
        String to(LookTable table, String player, AwaitingDecision decision);
    }

    private final Side _side;
    private final String _what;
    private final Answer _answer;
    private final Side _untilTurnOf;
    private final Phase _untilPhase;

    private LookMove(Side side, String what, Answer answer, Side untilTurnOf, Phase untilPhase) {
        _side = side;
        _what = what;
        _answer = answer;
        _untilTurnOf = untilTurnOf;
        _untilPhase = untilPhase;
    }

    /** Uses the action of this card whose text contains the given words (play it from hand, deploy it, use it). */
    public static LookMove use(Side side, String cardName, String actionText) {
        return new LookMove(side, "use " + cardName + " (" + actionText + ")", (table, player, decision) -> {
            String[] actionIds = decision.getDecisionParameters().get("actionId");
            String[] cardIds = decision.getDecisionParameters().get("cardId");
            String[] texts = decision.getDecisionParameters().get("actionText");
            if (actionIds == null || cardIds == null || texts == null)
                return null;
            String cardId = String.valueOf(table.card(cardName).getCardId());
            for (int i = 0; i < actionIds.length; i++)
                if (cardId.equals(cardIds[i]) && texts[i].contains(actionText))
                    return actionIds[i];
            return null;
        }, null, null);
    }

    /** Uses the first action whose text contains the given words, whichever card it is on ("Activate Force"). */
    public static LookMove action(Side side, String actionText) {
        return new LookMove(side, actionText, (table, player, decision) -> {
            String[] actionIds = decision.getDecisionParameters().get("actionId");
            String[] texts = decision.getDecisionParameters().get("actionText");
            if (actionIds == null || texts == null)
                return null;
            for (int i = 0; i < actionIds.length; i++)
                if (texts[i].contains(actionText))
                    return actionIds[i];
            return null;
        }, null, null);
    }

    /** Chooses these cards, on the table or in a list, when the question contains the given words. */
    public static LookMove pick(Side side, String question, String... cardNames) {
        return new LookMove(side, "pick " + String.join(", ", cardNames), (table, player, decision) -> {
            String[] ids = decision.getDecisionParameters().get("cardId");
            if (ids == null || decision.getDecisionParameters().containsKey("actionId") || !asks(decision, question))
                return null;
            String[] blueprints = decision.getDecisionParameters().get("blueprintId");
            String[] selectable = decision.getDecisionParameters().get("selectable");
            List<String> chosen = new ArrayList<>();
            for (String name : cardNames) {
                String wanted = blueprints != null ? table.card(name).getBlueprintId(true) : String.valueOf(table.card(name).getCardId());
                String found = null;
                for (int i = 0; i < ids.length && found == null; i++) {
                    if (wanted.equals(blueprints != null ? blueprints[i] : ids[i]) && !chosen.contains(ids[i])
                            && (selectable == null || Boolean.parseBoolean(selectable[i])))
                        found = ids[i];
                }
                if (found == null)
                    return null;
                chosen.add(found);
            }
            return String.join(",", chosen);
        }, null, null);
    }

    /** Presses the button (or picks the list entry) that contains the given words. */
    public static LookMove choose(Side side, String question, String option) {
        return new LookMove(side, "choose " + option, (table, player, decision) -> {
            String[] results = decision.getDecisionParameters().get("results");
            if (results == null || !asks(decision, question))
                return null;
            for (int i = 0; i < results.length; i++)
                if (results[i].contains(option))
                    return String.valueOf(i);
            return null;
        }, null, null);
    }

    /** Types a number. */
    public static LookMove number(Side side, String question, int number) {
        return new LookMove(side, "number " + number, (table, player, decision) ->
                decision.getDecisionParameters().containsKey("results") || decision.getDecisionParameters().containsKey("cardId")
                        || !asks(decision, question) ? null : String.valueOf(number), null, null);
    }

    /** Passes once at "Choose ... action or Pass", which ends that side's turn to act in the phase. */
    public static LookMove endPhase(Side side) {
        return new LookMove(side, "pass the phase", (table, player, decision) ->
                LookTable.isPhaseAction(decision) ? "" : null, null, null);
    }

    /** Keeps passing until it is this phase of this side's turn. */
    public static LookMove passUntil(Side side, Side turnOf, Phase phase) {
        return new LookMove(side, "pass until " + turnOf + " " + phase, null, turnOf, phase);
    }

    private static boolean asks(AwaitingDecision decision, String question) {
        return decision.getText() != null && decision.getText().toLowerCase().contains(question.toLowerCase());
    }

    public Side side() {
        return _side;
    }

    boolean isPassing() {
        return _untilPhase != null;
    }

    boolean hasArrived(LookTable table) {
        return isPassing() && table.isTurnAndPhase(_untilTurnOf, _untilPhase);
    }

    String answer(LookTable table, String player, AwaitingDecision decision) {
        return _answer == null ? null : _answer.to(table, player, decision);
    }

    @Override
    public String toString() {
        return _side + " " + _what;
    }
}
