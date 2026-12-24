package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;

import java.util.Locale;

/**
 * Where the time goes in a game with more than two seats, in real time: written to the log when it ends or is closed
 * (docs/multiplayer-bots.md). Not thread safe: the game's lock guards it.
 */
public final class SeatPace {
    private final long _started = System.nanoTime();
    private int _bots, _botsNothing, _people, _peopleNothing, _peopleSkipped;
    private long _botWaits, _botThinks, _botEngine, _peopleTake, _peopleNothingTake, _peopleEngine;

    /** Whether a question offers no choice at all: "Optional responses" to someone who has none. */
    public static boolean isNothingToChoose(AwaitingDecision decision) {
        if (decision.getDecisionType() != AwaitingDecisionType.CARD_ACTION_CHOICE)
            return false;
        String[] actions = decision.getDecisionParameters().get("actionId");
        String[] noPass = decision.getDecisionParameters().get("noPass");
        return actions != null && actions.length == 0 && (noPass == null || !"true".equals(noPass[0]));
    }

    /** @param waited nanoseconds between the bots' last answer and this one's start (other games, people, the lock) */
    public void bot(AwaitingDecision decision, long waited, long thought, long engine) {
        _bots++;
        if (isNothingToChoose(decision))
            _botsNothing++;
        _botWaits += waited;
        _botThinks += thought;
        _botEngine += engine;
    }

    /** @param took nanoseconds from the question to the answer, the page and the network included */
    public void person(AwaitingDecision decision, long took, long engine) {
        _people++;
        _peopleTake += took;
        if (isNothingToChoose(decision)) {
            _peopleNothing++;
            _peopleNothingTake += took;
        }
        _peopleEngine += engine;
    }

    /** A person was not asked a question without a choice. */
    public void personSkipped() {
        _peopleSkipped++;
    }

    /** One line for the log. */
    public String summary(int rounds) {
        double all = seconds(System.nanoTime() - _started);
        return String.format(Locale.ROOT, "%.1f s, %d rounds, %.1f s a round; bots: %d answers (%d with nothing to choose), "
                        + "waited %.1f s, thought %.1f s, engine %.1f s; people: %d answers in %.1f s (%d with nothing to choose in %.1f s, "
                        + "%d more not asked), engine %.1f s",
                all, rounds, rounds == 0 ? 0 : all / rounds, _bots, _botsNothing, seconds(_botWaits), seconds(_botThinks), seconds(_botEngine),
                _people, seconds(_peopleTake), _peopleNothing, seconds(_peopleNothingTake), _peopleSkipped, seconds(_peopleEngine));
    }

    private static double seconds(long nanos) {
        return nanos / 1e9;
    }
}
