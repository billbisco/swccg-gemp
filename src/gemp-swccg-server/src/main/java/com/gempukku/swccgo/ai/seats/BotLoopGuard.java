package com.gempukku.swccgo.ai.seats;

/**
 * Notices bots that answer and answer without the game going on. It counts the bots' answers in one phase of one
 * turn; an answer from a person, or the next phase, starts the count again. Not thread safe: the game's lock guards it.
 */
public final class BotLoopGuard {
    public enum Advice {
        /** All is well. */
        PLAY,
        /** Too many answers in this phase: pass wherever that is allowed. */
        PASS,
        /** Passing did not help either: the bot that is asked has to leave the game. */
        GIVE_UP
    }

    private final int _most;
    private String _phase = "";
    private int _answers;

    /** @param seats the players in the game: more players answer more often in one phase */
    public BotLoopGuard(int seats) {
        _most = 500 + 250 * Math.max(0, seats - 2);
    }

    /** The answers in one phase after which the bots pass. */
    public int getMost() { return _most; }
    public int getAnswers() { return _answers; }

    /**
     * What the next bot to answer should do.
     * @param phase names the turn and phase the game is in now
     */
    public Advice next(String phase) {
        if (!phase.equals(_phase)) {
            _phase = phase;
            _answers = 0;
        }
        _answers++;
        return _answers <= _most ? Advice.PLAY : _answers <= 2 * _most ? Advice.PASS : Advice.GIVE_UP;
    }

    /** The bot that was told to give up is out; let the others play. */
    public void gaveUp() {
        _answers = 0;
    }

    /** A person answered. */
    public void personAnswered() {
        _answers = 0;
    }
}
