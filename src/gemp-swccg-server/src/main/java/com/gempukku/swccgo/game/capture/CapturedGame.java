package com.gempukku.swccgo.game.capture;

import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameResumer;
import com.gempukku.swccgo.game.save.GameSaveIncompatibleException;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.hall.GameFromHeader;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;

import java.util.List;

/**
 * Plays a {@link GameCapture} again in memory. Tests use it like this:
 * <pre>
 * CapturedGame game = CapturedGame.start(capture, library, formats);
 * game.playToTheLastAnswer();   // the table as it was just before
 * game.giveTheLastAnswer();     // what failed; the exception comes out here
 * </pre>
 */
public final class CapturedGame {
    private final GameCapture _capture;
    private final SaveRoot _root;

    private CapturedGame(GameCapture capture, SaveRoot root) {
        _capture = capture;
        _root = root;
    }

    public static CapturedGame start(GameCapture capture, SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats) {
        return new CapturedGame(capture, GameFromHeader.start(capture.header(), formats, library, null));
    }

    /**
     * Gives every answer that was carried out.
     * @throws IllegalStateException when the game takes another course: the code has changed since, or the capture is from
     *                               a board that somebody set up by hand
     */
    public void playToTheLastAnswer() {
        for (int i = 0; i < _capture.moves().size(); i++)
            give(_capture.moves().get(i), i);
        String asked = question();
        if (_capture.asked() != null && !_capture.asked().equals(asked))
            throw new IllegalStateException("Then the question was \"" + _capture.asked() + "\", now it is \"" + asked + "\"");
    }

    /** What the player of the last answer is asked now, or null. */
    private String question() {
        AwaitingDecision decision = _capture.last() == null ? null : asked(_capture.last());
        return decision == null ? null : decision.getText();
    }

    /** Gives the answer that was being carried out. Does nothing when there was none. */
    public void giveTheLastAnswer() {
        if (_capture.last() == null)
            return;
        give(_capture.last(), _capture.moves().size());
    }

    private void give(GameCapture.Move move, int number) {
        AwaitingDecision decision = asked(move);
        if (move.question() != null && decision != null && !move.question().equals(GameCapture.fingerprint(decision)))
            throw new IllegalStateException("The game went a different way before answer " + number + ": " + move.player() + " is asked \""
                    + decision.getText() + "\", which is not what was answered then");
        try {
            GameResumer.replay(_root, List.of(new DecisionLog.Entry(move.player(), move.answer(), null)), 0);
        } catch (GameSaveIncompatibleException exp) {
            throw new IllegalStateException("The game went a different way at answer " + number + ": " + exp.getMessage(), exp);
        }
    }

    /** What the player of this move is asked now, or null. */
    private AwaitingDecision asked(GameCapture.Move move) {
        DecisionLog.Mark mark = DecisionLog.Mark.in(move.player());
        return _root.feedback().getAwaitingDecision(mark == null ? move.player() : mark.playerIn(move.player()));
    }

    public GameCapture capture() {
        return _capture;
    }

    public DefaultSwccgGame game() {
        return _root.game();
    }

    public SaveRoot root() {
        return _root;
    }
}
