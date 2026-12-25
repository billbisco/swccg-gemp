package com.gempukku.swccgo.game.asking;

/**
 * On an optional action that would be passed for a player who is asked only about what concerns them, although they want to
 * know. Without a hint {@link AskingRule} goes by what just happened.
 */
public enum AskHint {
    /** Activating Force in opponents' turns: asked at the first chance, then not again before the player's own next turn. */
    ONCE_A_ROUND,
    /**
     * A card on table that may be used once a turn, in anybody's turn, so that a pass gives a use away ({@link OpponentsMoment}):
     * asked like {@link #ONCE_A_ROUND}, but not with "quick".
     */
    EACH_TURN,
    /** On the card: the same, but what it is good for changes from turn to turn, so a pass counts only for this turn. */
    EACH_TURN_ANEW,
    /** Possible only now, in an opponent's turn or phase or as it ends: asked once in each such turn ({@link OpponentsMoment}). */
    MOMENT,
    /** The player gains from something that happens to others. */
    GAIN,
    /** On playing a card: it works on every opponent or every player, so answers to it are about all of them. */
    EVERYBODY
}
