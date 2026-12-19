package com.gempukku.swccgo.lrevent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The game settings a format (leg) stores in {@code lr_leg.game_setup}: minutes per side and minutes to act.
 * A game opened from a pairing uses its leg's settings and the players cannot change them
 * (swccg-guild/work#1429 R1). Legs stored as {@code {}} before this existed read as 45/5.
 */
public record LegSettings(int gameMinutes, int decisionMinutes) {
    public static final LegSettings DEFAULT = new LegSettings(45, 5);
    public static final int MIN_GAME = 10;
    public static final int MAX_GAME = 180;
    public static final int MIN_DECISION = 1;
    public static final int MAX_DECISION = 30;

    private static final Pattern GAME = Pattern.compile("\"gameMinutes\"\\s*:\\s*(\\d+)");
    private static final Pattern DECISION = Pattern.compile("\"decisionMinutes\"\\s*:\\s*(\\d+)");

    public LegSettings {
        if (gameMinutes < MIN_GAME || gameMinutes > MAX_GAME)
            throw new IllegalArgumentException("Game time must be " + MIN_GAME + " to " + MAX_GAME + " minutes a side");
        if (decisionMinutes < MIN_DECISION || decisionMinutes > MAX_DECISION)
            throw new IllegalArgumentException("The action timer must be " + MIN_DECISION + " to " + MAX_DECISION + " minutes");
    }

    /** Reads a leg's stored setup; anything missing or unreadable is the league default. */
    public static LegSettings parse(String json) {
        if (json == null)
            return DEFAULT;
        int game = read(GAME, json, DEFAULT.gameMinutes);
        int decision = read(DECISION, json, DEFAULT.decisionMinutes);
        try {
            return new LegSettings(game, decision);
        } catch (IllegalArgumentException ex) {
            return DEFAULT;
        }
    }

    private static int read(Pattern pattern, String json, int fallback) {
        Matcher m = pattern.matcher(json);
        if (!m.find())
            return fallback;
        try {
            return Integer.parseInt(m.group(1));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    public String toJson() {
        return "{\"gameMinutes\":" + gameMinutes + ",\"decisionMinutes\":" + decisionMinutes + "}";
    }

    public int gameSeconds() {
        return gameMinutes * 60;
    }

    public int decisionSeconds() {
        return decisionMinutes * 60;
    }

    /** For people: "45 min a side, 5 min to act". */
    public String label() {
        return gameMinutes + " min a side, " + decisionMinutes + " min to act";
    }
}
