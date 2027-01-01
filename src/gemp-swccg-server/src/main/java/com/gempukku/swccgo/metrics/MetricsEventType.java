package com.gempukku.swccgo.metrics;

import com.gempukku.swccgo.common.Phase;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The events GEMP is allowed to count. Extra keys and anything that could identify a person
 * (IP, username, email, user agent, location, chat, decklists) are refused. Every value is a number or one of a
 * fixed list, so that no name or free text can get in through a value either.
 */
public enum MetricsEventType {
    /** One per browser, page and day (js/gemp-016/visitStats.js). */
    VISIT("visit", Set.of("page")),
    PLAY_CLICK("play_click", Set.of("source")),
    /** A minigame was opened, by an account or a visitor: shows which are played the most. */
    MINIGAME_START("minigame_start", Set.of("game")),
    GAME_START("game_start", Set.of("side", "bot")),
    TURN_REACHED("turn_reached", Set.of("turn", "phase")),
    GAME_END("game_end", Set.of("result", "turns", "active_minutes", "total_minutes")),
    GAME_ABANDONED("game_abandoned", Set.of("last_turn", "last_phase", "waiting_for", "active_minutes", "total_minutes")),
    /** The one tap after a game: how did it run? The server fills in the bot and the format. */
    GAME_FEEDBACK("game_feedback", Set.of("answer", "bot", "format")),
    GAME_RESUME("game_resume", Set.of("days_since_last_visit")),
    SIGNUP_AFTER_GUEST("signup_after_guest", Set.of("turns_played")),
    OUTBOUND_CLICK("outbound_click", Set.of("target", "path"));

    private static final Set<String> FORBIDDEN = Set.of(
            "ip", "ip_address", "username", "name", "email", "user_agent", "useragent", "ua",
            "location", "chat", "deck", "decklist", "password", "token");

    private final String wireName;
    private final Set<String> allowedKeys;

    MetricsEventType(String wireName, Set<String> allowedKeys) {
        this.wireName = wireName;
        this.allowedKeys = allowedKeys;
    }

    public String wireName() {
        return wireName;
    }

    public Set<String> allowedKeys() {
        return allowedKeys;
    }

    public static MetricsEventType fromWire(String wireName) {
        for (MetricsEventType type : values()) {
            if (type.wireName.equals(wireName)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown metrics event: " + wireName);
    }

    /**
     * Returns a copy of {@code details} with only this event's keys, after checking that nothing forbidden
     * was passed and that every required key is present.
     */
    public Map<String, String> validatedDetails(Map<String, String> details) {
        Map<String, String> incoming = details == null ? Map.of() : details;
        for (String key : incoming.keySet()) {
            if (key == null) {
                throw new IllegalArgumentException("Metrics details cannot have a null key");
            }
            String lower = key.toLowerCase(Locale.ROOT);
            if (FORBIDDEN.contains(lower)) {
                throw new IllegalArgumentException("Metrics details cannot include " + key);
            }
            if (!allowedKeys.contains(key)) {
                throw new IllegalArgumentException("Metrics event " + wireName + " does not store " + key);
            }
        }
        Map<String, String> clean = new LinkedHashMap<>();
        for (String key : allowedKeys) {
            String value = incoming.get(key);
            if (value == null || value.isEmpty()) {
                throw new IllegalArgumentException("Metrics event " + wireName + " needs " + key);
            }
            clean.put(key, value);
        }
        validateValues(clean);
        return Collections.unmodifiableMap(clean);
    }

    private void validateValues(Map<String, String> details) {
        switch (this) {
            case VISIT -> requireOneOf(details, "page", "hall", "start");
            case PLAY_CLICK -> requireOneOf(details, "source", "frontpage", "direct", "other");
            case MINIGAME_START -> requireOneOf(details, "game", "sabacc", "podrace", "lightsaber", "senate", "womphunt", "asteroids", "odds");
            case GAME_START -> {
                requireOneOf(details, "side", "light", "dark", "both");
                requireOneOf(details, "bot", "ozzel", "yoda", "rando", "none", "several");
            }
            case TURN_REACHED -> {
                requireNumber(details, "turn");
                requirePhase(details, "phase");
            }
            case GAME_END -> {
                requireOneOf(details, "result", "person_won", "bot_won", "finished", "cancelled");
                requireNumber(details, "turns");
                requireNumber(details, "active_minutes");
                requireNumber(details, "total_minutes");
            }
            case GAME_ABANDONED -> {
                requireNumber(details, "last_turn");
                requirePhase(details, "last_phase");
                requireOneOf(details, "waiting_for", "person", "bot", "nobody");
                requireNumber(details, "active_minutes");
                requireNumber(details, "total_minutes");
            }
            case GAME_FEEDBACK -> {
                requireOneOf(details, "answer", "fine", "off");
                requireOneOf(details, "bot", "ozzel", "yoda", "rando", "none", "several");
                // The code of a format of this server, never what a browser sent
                if (!details.get("format").matches("[a-z][a-z0-9_]{0,39}"))
                    throw new IllegalArgumentException("Metrics detail format is not a format");
            }
            case GAME_RESUME -> requireNumber(details, "days_since_last_visit");
            case SIGNUP_AFTER_GUEST -> requireNumber(details, "turns_played");
            case OUTBOUND_CLICK -> {
                requireOneOf(details, "target", "wiki", "site");
                // The kind of page, never its address: an address can hold a player's name
                requireOneOf(details, "path", "/", "/card", "/article", "/forum", "/login", "/other");
            }
        }
    }

    private static void requireNumber(Map<String, String> details, String key) {
        if (!details.get(key).matches("[0-9]{1,6}")) {
            throw new IllegalArgumentException("Metrics detail " + key + " is not a number");
        }
    }

    private static void requirePhase(Map<String, String> details, String key) {
        String value = details.get(key);
        for (Phase phase : Phase.values()) {
            if (phase.name().equals(value)) {
                return;
            }
        }
        throw new IllegalArgumentException("Metrics detail " + key + " is not a phase");
    }

    private static void requireOneOf(Map<String, String> details, String key, String... allowed) {
        String value = details.get(key);
        for (String option : allowed) {
            if (option.equals(value)) {
                return;
            }
        }
        throw new IllegalArgumentException("Metrics detail " + key + " is not an allowed value");
    }
}
