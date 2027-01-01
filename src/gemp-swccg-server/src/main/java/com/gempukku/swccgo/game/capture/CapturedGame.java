package com.gempukku.swccgo.game.capture;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameResumer;
import com.gempukku.swccgo.game.save.GameSaveIncompatibleException;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.hall.GameFromHeader;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;

import java.lang.reflect.Proxy;
import java.util.List;

/**
 * Plays a {@link GameCapture} again in memory. Tests use it like this:
 * <pre>
 * CapturedGame game = CapturedGame.start(capture, library, formats);
 * game.playToTheLastAnswer();   // the table as it was just before
 * game.giveTheLastAnswer();     // what failed; the exception comes out here
 * game.playToTheMoment();       // or: the table as it was at the moment that a player's report names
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

    /**
     * Plays only until the line of the log that the player's report is about has come: the table is then as it was at the next
     * question. Instead of {@link #playToTheLastAnswer}.
     * @return false when the line does not come; then every answer has been given
     */
    public boolean playToTheMoment() {
        if (_capture.moment() == null)
            return false;
        JSONObject moment = JSON.parseObject(_capture.moment());
        String turn = moment.getString("turn"), wanted = moment.getString("line");
        int after = moment.getIntValue("after");
        boolean[] come = new boolean[1];
        int[] lines = {turn.isEmpty() ? 0 : -1};   // since the turn's first line; -1 before it
        GameStateListener listener = (GameStateListener) Proxy.newProxyInstance(CapturedGame.class.getClassLoader(), new Class<?>[]{GameStateListener.class}, (proxy, method, values) -> {
            if (method.getName().equals("sendMessage")) {
                String line = lineText((String) values[0]);
                if (!turn.isEmpty())
                    lines[0] = line.equals(turn) ? 0 : lines[0] < 0 ? -1 : lines[0] + 1;
                come[0] |= line.equals(wanted) && (turn.isEmpty() || lines[0] == after);
            }
            return method.getName().equals("hashCode") ? (Object) System.identityHashCode(proxy) : method.getName().equals("equals") ? (Object) (proxy == values[0])
                    : method.getReturnType() == boolean.class ? (Object) false : null;
        });
        game().addGameStateListener(_capture.header().seats.get(0).playerId, listener);
        for (int i = 0; i < _capture.moves().size() && !come[0]; i++)
            give(_capture.moves().get(i), i);
        game().removeGameStateListener(listener);
        return come[0];
    }

    /** A line of the log as the page has it (ReplayControls.lineText). */
    static String lineText(String message) {
        String text = message.replaceAll("<[^>]*>", "").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'").replace("&nbsp;", " ").replace("&amp;", "&")
                .replaceAll("\\s+", " ").trim();
        return text.length() > 160 ? text.substring(0, 160) : text;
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
