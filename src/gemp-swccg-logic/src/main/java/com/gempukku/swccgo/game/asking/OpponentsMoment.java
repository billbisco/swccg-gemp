package com.gempukku.swccgo.game.asking;

/**
 * Finds the actions a card has only in an opponent's turn or phase ({@link AskHint#MOMENT}). A card asks a condition such as
 * "during opponent's deploy phase" just before it makes the action, so the condition leaves a note here and the next
 * action made takes it. The note is thrown away before the next card is looked at.
 */
public final class OpponentsMoment {
    private static final ThreadLocal<Boolean> NOTED = new ThreadLocal<>();

    private OpponentsMoment() {
    }

    /** @return the condition itself */
    public static boolean is(boolean opponentsMoment) {
        if (opponentsMoment)
            NOTED.set(true);
        return opponentsMoment;
    }

    /** The hint for the action that is made now, or null. */
    public static AskHint take() {
        if (NOTED.get() == null)
            return null;
        NOTED.remove();
        return AskHint.MOMENT;
    }

    public static void forget() {
        NOTED.remove();
    }
}
