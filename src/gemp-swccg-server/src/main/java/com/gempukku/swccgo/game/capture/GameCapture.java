package com.gempukku.swccgo.game.capture;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A game as it was when something went wrong: enough to play it again up to that point (docs/errors.md). It names nobody:
 * the players are called by their seats ({@link GameTape}). It does hold every deck and the seed, so while the game runs it is
 * as secret as the players' hands.
 * @param kind   what made it: {@link #ERROR}, {@link #BOT}, {@link #REPORT} or {@link #RESUME}
 * @param moves  the answers that were given and carried out
 * @param last   the answer that was being carried out, or null
 * @param asked  the text of the question that {@code last} answers, or null
 * @param error  what went wrong, or null
 * @param moment the line of the log that a player's report is about, as JSON {turn, after, line}, or null
 */
public record GameCapture(String id, String kind, long time, String gameId, GameSaveHeader header, List<Move> moves,
                          Move last, String asked, Failure error, String moment) {
    public GameCapture(String id, String kind, long time, String gameId, GameSaveHeader header, List<Move> moves, Move last, String asked, Failure error) {
        this(id, kind, time, gameId, header, moves, last, asked, error, null);
    }

    /**
     * One answer.
     * @param player   who gave it, as {@link DecisionLog.Entry} has it
     * @param question what kind of question it answered ({@link #fingerprint}), or null when that is not known
     */
    public record Move(String player, String answer, String question) {
    }

    /**
     * Tells one question from another without naming anybody: its type, how many choices it has, and the cards in it. A game
     * played again that is asked something else has taken another course, even when the old answers still fit by chance.
     */
    public static String fingerprint(AwaitingDecision decision) {
        int hash = decision.getDecisionType().name().hashCode();
        for (Map.Entry<String, String[]> choice : new TreeMap<>(decision.getDecisionParameters()).entrySet()) {
            String[] values = choice.getValue();
            hash = 31 * hash + choice.getKey().hashCode();
            hash = 31 * hash + (values == null ? -1 : values.length);
            if (values != null && (choice.getKey().equals("cardId") || choice.getKey().equals("blueprintId")))
                hash = 31 * hash + Arrays.hashCode(values);
        }
        return Integer.toHexString(hash);
    }

    /** The engine failed on an answer; the game was called off. */
    public static final String ERROR = "error";
    /** A bot's code failed; the bot passed and the game went on. */
    public static final String BOT = "bot";
    /** A player reported a problem. */
    public static final String REPORT = "report";
    /** A saved game could not go on after a restart. */
    public static final String RESUME = "resume";

    /**
     * An exception, for grouping and reading.
     * @param type  the class of the innermost cause
     * @param where the innermost place in our own code, "Class.method"
     * @param line  the line there
     * @param stack the innermost cause's stack, one frame per line
     */
    public record Failure(String type, String message, String where, int line, List<String> stack) {
        private static final int MOST_FRAMES = 60;

        public static Failure of(Throwable failure) {
            Throwable cause = failure;
            for (int i = 0; i < 20 && cause.getCause() != null && cause.getCause() != cause; i++)
                cause = cause.getCause();
            StackTraceElement[] frames = cause.getStackTrace();
            StackTraceElement ours = null;
            List<String> stack = new ArrayList<>();
            for (StackTraceElement frame : frames) {
                if (ours == null && frame.getClassName().startsWith("com.gempukku."))
                    ours = frame;
                if (stack.size() < MOST_FRAMES)
                    stack.add(frame.toString());
            }
            String message = cause.getMessage();
            return new Failure(cause.getClass().getName(), message == null || message.length() <= 500 ? message : message.substring(0, 500),
                    ours == null ? "?" : ours.getClassName().substring(ours.getClassName().lastIndexOf('.') + 1) + "." + ours.getMethodName(),
                    ours == null ? 0 : ours.getLineNumber(), stack);
        }

        /** The same for every occurrence of one fault: the message and the line change too easily. */
        public String group() {
            return type.substring(type.lastIndexOf('.') + 1) + " at " + where;
        }
    }

    public String group() {
        return error == null ? kind : error.group();
    }

    public String toJson() {
        JSONObject json = new JSONObject(true);
        json.put("id", id);
        json.put("kind", kind);
        json.put("time", time);
        json.put("gameId", gameId);
        if (error != null) {
            JSONObject failure = new JSONObject(true);
            failure.put("type", error.type());
            failure.put("message", error.message());
            failure.put("where", error.where());
            failure.put("line", error.line());
            failure.put("stack", error.stack());
            json.put("error", failure);
        }
        if (moment != null)
            json.put("moment", JSON.parseObject(moment));
        json.put("asked", asked);
        json.put("last", last == null ? null : texts(last));
        json.put("header", JSON.parseObject(header.toJson()));
        List<List<String>> played = new ArrayList<>();
        for (Move move : moves)
            played.add(texts(move));
        json.put("moves", played);
        // Without this a name that comes twice is written as a reference to its first place
        return JSON.toJSONString(json, SerializerFeature.DisableCircularReferenceDetect);
    }

    public static GameCapture fromJson(String text) {
        JSONObject json = JSON.parseObject(text);
        List<Move> moves = new ArrayList<>();
        JSONArray played = json.getJSONArray("moves");
        for (int i = 0; i < played.size(); i++)
            moves.add(move(played.getJSONArray(i)));
        JSONObject failure = json.getJSONObject("error");
        return new GameCapture(json.getString("id"), json.getString("kind"), json.getLongValue("time"), json.getString("gameId"),
                GameSaveHeader.fromJson(json.getJSONObject("header").toJSONString()), moves, move(json.getJSONArray("last")), json.getString("asked"),
                failure == null ? null : new Failure(failure.getString("type"), failure.getString("message"), failure.getString("where"),
                        failure.getIntValue("line"), failure.getJSONArray("stack").stream().map(String::valueOf).toList()),
                json.getString("moment"));
    }

    private static List<String> texts(Move move) {
        String answer = move.answer() == null ? "" : move.answer();
        return move.question() == null ? List.of(move.player(), answer) : List.of(move.player(), answer, move.question());
    }

    private static Move move(JSONArray move) {
        return move == null ? null : new Move(move.getString(0), move.getString(1), move.size() > 2 ? move.getString(2) : null);
    }
}
