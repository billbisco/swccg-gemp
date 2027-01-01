package com.gempukku.swccgo.logic.senate;

import java.util.List;
import java.util.Random;

/** The words of a debate: what the delegates, the Chair and the gallery say. The rules do not depend on them. */
public interface SenateScript {
    /**
     * An accusation and what can be said to it.
     *
     * @param text      the accusation
     * @param comebacks three answers, of which one fits
     * @param right     the place of the one that fits
     */
    record Accusation(String text, List<String> comebacks, int right) {
    }

    /** What a delegate says when making the case or thundering for or against the motion on the floor. */
    default String speech(SenateTable table, Delegate speaker, Tone tone, Random random) {
        return null;
    }

    /** What a delegate says to a delegate of the other side. */
    default Accusation accusation(SenateTable table, Delegate accuser, Delegate accused, Random random) {
        return new Accusation("You are a disgrace to this chamber.", List.of("I learned from watching you.", "The chamber has survived worse.", "No further questions."), 0);
    }

    /**
     * What is said when something happens, by one of a side or by the Chair.
     *
     * @param event "start", "propose", "join", "shamed", "comeback", "heckle", "behind", "ahead", "carried", "defeated", "uproar", "win" or "lose" for a side;
     *              "opening", "heated", "boiling", "uproar", "rollCall", "carried" or "defeated" for the Chair
     * @param side  the side whose leader (or the named speaker) speaks, or null for the Chair
     */
    default String remark(SenateTable table, String event, Delegation side, Delegate speaker, Random random) {
        return null;
    }
}
