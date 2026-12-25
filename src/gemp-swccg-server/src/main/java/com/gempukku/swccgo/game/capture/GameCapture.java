package com.gempukku.swccgo.game.capture;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.game.save.DecisionLog;
import com.gempukku.swccgo.game.save.GameSaveHeader;

import java.util.ArrayList;
import java.util.List;

/**
 * A game as it was when something went wrong: enough to play it again up to that point (docs/errors.md). It names nobody:
 * the players are called by their seats ({@link GameTape}). It does hold every deck and the seed, so while the game runs it is
 * as secret as the players' hands.
 * @param kind   what made it: {@link #ERROR}, {@link #BOT}, {@link #REPORT} or {@link #RESUME}
 * @param moves  the answers that were given and carried out
 * @param last   the answer that was being carried out, or null
 * @param asked  the text of the question that {@code last} answers, or null
 * @param error  what went wrong, or null
 */
public record GameCapture(String id, String kind, long time, String gameId, GameSaveHeader header, List<DecisionLog.Entry> moves,
                          DecisionLog.Entry last, String asked, Failure error) {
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
        json.put("asked", asked);
        json.put("last", last == null ? null : List.of(last.player(), last.answer() == null ? "" : last.answer()));
        json.put("header", JSON.parseObject(header.toJson()));
        List<List<String>> played = new ArrayList<>();
        for (DecisionLog.Entry move : moves)
            played.add(List.of(move.player(), move.answer() == null ? "" : move.answer()));
        json.put("moves", played);
        // Without this a name that comes twice is written as a reference to its first place
        return JSON.toJSONString(json, SerializerFeature.DisableCircularReferenceDetect);
    }

    public static GameCapture fromJson(String text) {
        JSONObject json = JSON.parseObject(text);
        List<DecisionLog.Entry> moves = new ArrayList<>();
        JSONArray played = json.getJSONArray("moves");
        for (int i = 0; i < played.size(); i++)
            moves.add(entry(played.getJSONArray(i)));
        JSONObject failure = json.getJSONObject("error");
        return new GameCapture(json.getString("id"), json.getString("kind"), json.getLongValue("time"), json.getString("gameId"),
                GameSaveHeader.fromJson(json.getJSONObject("header").toJSONString()), moves, entry(json.getJSONArray("last")), json.getString("asked"),
                failure == null ? null : new Failure(failure.getString("type"), failure.getString("message"), failure.getString("where"),
                        failure.getIntValue("line"), failure.getJSONArray("stack").stream().map(String::valueOf).toList()));
    }

    private static DecisionLog.Entry entry(JSONArray move) {
        return move == null ? null : new DecisionLog.Entry(move.getString(0), move.getString(1), null);
    }
}
