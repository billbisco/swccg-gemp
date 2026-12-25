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
        try {
            GameResumer.replay(_root, _capture.moves(), 0);
        } catch (GameSaveIncompatibleException exp) {
            throw new IllegalStateException(exp.getMessage(), exp);
        }
        String asked = question();
        if (_capture.asked() != null && !_capture.asked().equals(asked))
            throw new IllegalStateException("Then the question was \"" + _capture.asked() + "\", now it is \"" + asked + "\"");
    }

    /** What the player of the last answer is asked now, or null. */
    private String question() {
        DecisionLog.Entry last = _capture.last();
        if (last == null)
            return null;
        DecisionLog.Mark mark = DecisionLog.Mark.in(last.player());
        AwaitingDecision decision = _root.feedback().getAwaitingDecision(mark == null ? last.player() : mark.playerIn(last.player()));
        return decision == null ? null : decision.getText();
    }

    /** Gives the answer that was being carried out. Does nothing when there was none. */
    public void giveTheLastAnswer() {
        if (_capture.last() == null)
            return;
        try {
            GameResumer.replay(_root, List.of(_capture.last()), 0);
        } catch (GameSaveIncompatibleException exp) {
            throw new IllegalStateException(exp.getMessage(), exp);
        }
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
