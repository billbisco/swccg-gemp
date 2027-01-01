package com.gempukku.swccgo.game.save;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.common.GameEndReason;

import java.util.HashSet;
import java.util.Set;

/**
 * Applies one answer the way a headless game does: an invalid answer re-asks the same decision. Recording and
 * replay both go through here so they behave the same.
 */
public final class DecisionApplier {
    private DecisionApplier() {
    }

    /**
     * Repeats one logged entry: an answer, or something else that changed a game for more than two players.
     * @throws IllegalStateException if the game is not at the point where this happened
     */
    static void replay(DefaultSwccgGame game, DefaultUserFeedback feedback, DecisionLog.Entry entry) {
        DecisionLog.Mark mark = DecisionLog.Mark.in(entry.player());
        if (mark == null) {
            apply(game, feedback, entry.player(), entry.answer());
            return;
        }
        String player = mark.playerIn(entry.player());
        switch (mark) {
            case PASS -> {
                AwaitingDecision decision = feedback.takeToBePassed(player);
                if (decision == null || !DefaultUserFeedback.hasNoChoice(decision))
                    throw new IllegalStateException("Nothing to pass for " + player);
                try {
                    decision.decisionMade("");
                } catch (DecisionResultInvalidException e) {
                    throw new IllegalStateException("No pass for " + player, e);
                }
                game.carryOutPendingActionsUntilDecisionNeeded();
            }
            case OUT -> {
                game.playerLost(player, GameEndReason.valueOf(entry.answer()));
                game.carryOutPendingActionsUntilDecisionNeeded();
            }
            case AUTO -> game.setPlayerAutoPassSettings(player, phases(entry.answer()));
            case LOADED -> game.forgetSnapshots();
        }
    }

    /** Phases as the log writes them. */
    public static String phasesText(Set<Phase> phases) {
        StringBuilder text = new StringBuilder();
        for (Phase phase : Phase.values())
            if (phases.contains(phase))
                text.append(text.length() == 0 ? "" : ",").append(phase.name());
        return text.toString();
    }

    private static Set<Phase> phases(String text) {
        Set<Phase> phases = new HashSet<>();
        for (String name : text.split(","))
            if (!name.isEmpty())
                phases.add(Phase.valueOf(name));
        return phases;
    }

    /**
     * Applies an answer and runs the game to its next decision.
     * @return true if the answer was accepted
     */
    public static boolean apply(DefaultSwccgGame game, DefaultUserFeedback feedback, String player, String answer) {
        AwaitingDecision decision = feedback.getAwaitingDecision(player);
        if (decision == null) {
            throw new IllegalStateException("No decision pending for " + player);
        }
        feedback.participantDecided(player);
        boolean accepted = true;
        try {
            decision.decisionMade(answer);
        } catch (DecisionResultInvalidException e) {
            feedback.sendAwaitingDecision(player, decision);
            accepted = false;
        }
        game.carryOutPendingActionsUntilDecisionNeeded();
        return accepted;
    }
}
