package com.gempukku.swccgo.game.setup;

import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.seats.Multiplayer;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.setup.GameOption.Scope;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A game's setup (swccg-guild/work#114/#116): the format, the mode, and the options chosen at setup. Only values that
 * differ from the format's defaults are kept, so an empty setup is "the format as it is". Immutable.
 * <p>
 * Stored as versioned JSON: {@code {"v":1,"format":"open","mode":"1v1","options":{"deckSize":"100"}}}, plus
 * {@code "pool":{...}} when a tournament has a custom card pool (#222, {@link CardPool}).
 */
public final class GameSetup {
    public static final int VERSION = 1;
    public static final String MODE_1V1 = "1v1";

    private final String _formatCode;
    private final String _mode;
    private final Map<String, String> _values;
    private final CardPool _pool;

    private GameSetup(String formatCode, String mode, Map<String, String> values) {
        this(formatCode, mode, values, CardPool.NONE);
    }

    private GameSetup(String formatCode, String mode, Map<String, String> values, CardPool pool) {
        _formatCode = formatCode;
        _values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
        // The "players" option is the mode; a setup without it keeps the mode it was stored with
        String players = _values.get(GameOptions.PLAYERS);
        _mode = players != null ? players : mode == null || mode.isEmpty() ? MODE_1V1 : mode;
        _pool = pool == null ? CardPool.NONE : pool;
    }

    /** The format with every option at its default. */
    public static GameSetup defaults(String formatCode) {
        return new GameSetup(formatCode, MODE_1V1, Collections.emptyMap());
    }

    /**
     * Builds a setup from values typed or picked at setup. Empty values mean "the default"; values equal to the format's
     * default are dropped.
     *
     * @throws IllegalArgumentException with a message for the player when an option is unknown, not available for this
     *                                  format, not allowed in this kind of game, or out of range
     */
    public static GameSetup of(SwccgFormat format, Map<String, String> raw, Scope scope) {
        Map<String, String> values = new LinkedHashMap<>();
        if (raw != null) {
            for (Map.Entry<String, String> entry : raw.entrySet()) {
                String value = entry.getValue();
                if (value == null || value.trim().isEmpty())
                    continue;
                GameOption option = GameOptions.get(entry.getKey());
                if (option == null)
                    throw new IllegalArgumentException("Unknown game option: " + entry.getKey());
                if (option.getKind() == GameOption.Kind.MODE && !Multiplayer.enabled()) {
                    if (value.trim().equals(option.getDefault(format)))
                        continue;
                    throw new IllegalArgumentException(Multiplayer.OFF_MESSAGE);
                }
                if (!option.isAvailable(format))
                    throw new IllegalArgumentException("\"" + option.getLabel() + "\" is not used in " + format.getName());
                String normalized = option.normalize(value, format);
                if (normalized.equals(option.getDefault(format)))
                    continue;
                if (scope != null && !option.isAllowedIn(scope))
                    throw new IllegalArgumentException("\"" + option.getLabel() + "\" can't be changed in this kind of game");
                values.put(option.getId(), normalized);
            }
        }
        SeatPlan.Mode seats = SeatPlan.Mode.of(values.get(GameOptions.PLAYERS));
        for (String onlyForTeams : new String[]{GameOptions.TEAM_NO_DUPLICATES, GameOptions.TEAM_FORCE_DRAINS, GameOptions.PARTNERS_JOIN_ATTACK})
            if (values.containsKey(onlyForTeams) && (seats == null || !seats.isTeams()))
                throw new IllegalArgumentException("\"" + GameOptions.get(onlyForTeams).getLabel() + "\" is only for games with teams");
        for (String onlyForMore : new String[]{GameOptions.BATTLE_PAYMENTS, GameOptions.TRUE_OUT_OF_PLAY})
            if (values.containsKey(onlyForMore) && (seats == null || seats.getSeats() <= 2))
                throw new IllegalArgumentException("\"" + GameOptions.get(onlyForMore).getLabel() + "\" is only for more than two players");
        return new GameSetup(format.getBaseCode(), MODE_1V1, values);
    }

    public String getFormatCode() { return _formatCode; }
    public String getMode() { return _mode; }

    /** How many seats the table has and how they are teamed. */
    public SeatPlan.Mode getSeatMode() {
        SeatPlan.Mode mode = SeatPlan.Mode.of(_mode);
        return mode != null ? mode : SeatPlan.Mode.ONE_ON_ONE;
    }

    /** The values that differ from the format's defaults, by option id. */
    public Map<String, String> getValues() { return _values; }

    public boolean isDefault() {
        return _values.isEmpty() && MODE_1V1.equals(_mode) && _pool.isNone();
    }

    /** The event's custom card pool (#222), or {@link CardPool#NONE} for the format's own pool. */
    public CardPool getPool() { return _pool; }

    /**
     * A copy with this custom card pool (#222). Not checked against the card library here: the format library's
     * {@code checkPool} does that before an event is created.
     */
    public GameSetup withPool(CardPool pool) {
        return new GameSetup(_formatCode, _mode, _values, pool);
    }

    /** The chosen value, or {@code null} when the option is at the format's default. */
    public String getChosen(String optionId) {
        return _values.get(optionId);
    }

    /** The value in effect: the chosen one, or the format's default (which may itself be {@code null}). */
    public String get(String optionId, SwccgFormat format) {
        String chosen = _values.get(optionId);
        if (chosen != null)
            return chosen;
        GameOption option = GameOptions.get(optionId);
        return option == null ? null : option.getDefault(format);
    }

    /** A copy with one more value (or with it removed when {@code value} is null). Not re-validated. */
    public GameSetup with(String optionId, String value) {
        Map<String, String> values = new LinkedHashMap<>(_values);
        if (value == null)
            values.remove(optionId);
        else
            values.put(optionId, value);
        return new GameSetup(_formatCode, _mode, values, _pool);
    }

    /** A copy for another format code (for example a tournament product's format). */
    public GameSetup forFormat(String formatCode) {
        return new GameSetup(formatCode, _mode, _values, _pool);
    }

    /** The chip a custom card pool (#222) adds; the full pool is in the event's rules summary. */
    public static final String POOL_CHIP = "Custom card pool";

    /** Short labels of the non-default options, in display order ("100 cards", "Blitz"). */
    public List<String> chips() {
        List<String> chips = new ArrayList<>();
        for (GameOption option : GameOptions.all()) {
            String value = _values.get(option.getId());
            if (value != null)
                chips.add(option.getShortLabel(value));
        }
        if (!_pool.isNone())
            chips.add(POOL_CHIP);
        return chips;
    }

    /** The chips joined for a list cell, or "" when every option is at its default. */
    public String chipsText() {
        return String.join(" · ", chips());
    }

    /** List text with a qualified bundle name when the actual choices match. */
    public String chipsText(SwccgFormat format) {
        var preset = format == null ? null : GameRulePresets.matching(this, format);
        return preset == null ? chipsText() : preset.label() + " · " + chipsText();
    }

    /** Every option that applies to the format, with its value in effect, for the full setup view. */
    public Map<String, String> describe(SwccgFormat format) {
        Map<String, String> result = new LinkedHashMap<>();
        GameRulePresets.Preset preset = GameRulePresets.matching(this, format);
        if (preset != null)
            result.put("Partial rules bundle", preset.label() + " — " + GameRulePresets.LIMITATION);
        for (GameOption option : GameOptions.all()) {
            if (!option.isAvailable(format))
                continue;
            String chosen = _values.get(option.getId());
            // a game for two is described as it always was
            if (chosen == null && option.getKind() == GameOption.Kind.MODE)
                continue;
            result.put(option.getLabel(), chosen != null ? option.getValueLabel(chosen) : option.getDefaultLabel(format) + " (default)");
        }
        return result;
    }

    private static final Gson GSON = new Gson();

    /** Frozen, read-only rules labels for a game and its replay. */
    public String summaryJson(SwccgFormat format) {
        JsonObject root = new JsonObject();
        root.addProperty("format", format.getName());
        root.add("options", GSON.toJsonTree(describe(format)));
        return GSON.toJson(root);
    }

    public String toJson() {
        JsonObject root = new JsonObject();
        root.addProperty("v", VERSION);
        root.addProperty("format", _formatCode);
        root.addProperty("mode", _mode);
        JsonObject options = new JsonObject();
        for (Map.Entry<String, String> entry : _values.entrySet())
            options.addProperty(entry.getKey(), entry.getValue());
        root.add("options", options);
        if (!_pool.isNone())
            root.add("pool", _pool.toJsonObject());
        return GSON.toJson(root);
    }

    /**
     * Reads a stored setup. {@code null} or empty JSON means the format's defaults (rows from before #116). Unknown
     * options are kept, so a newer build's setup survives a round trip through an older one.
     */
    public static GameSetup fromJson(String json, String formatCode) {
        if (json == null || json.trim().isEmpty())
            return defaults(formatCode);
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        String format = root.has("format") && !root.get("format").isJsonNull() ? root.get("format").getAsString() : formatCode;
        String mode = root.has("mode") && !root.get("mode").isJsonNull() ? root.get("mode").getAsString() : MODE_1V1;
        Map<String, String> values = new LinkedHashMap<>();
        if (root.has("options") && root.get("options").isJsonObject()) {
            for (Map.Entry<String, com.google.gson.JsonElement> entry : root.getAsJsonObject("options").entrySet())
                values.put(entry.getKey(), entry.getValue().getAsString());
        }
        CardPool pool = root.has("pool") && root.get("pool").isJsonObject()
                ? CardPool.fromJsonObject(root.getAsJsonObject("pool")) : CardPool.NONE;
        return new GameSetup(format, mode, values, pool);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof GameSetup))
            return false;
        GameSetup other = (GameSetup) o;
        return Objects.equals(_formatCode, other._formatCode) && _mode.equals(other._mode) && _values.equals(other._values)
                && _pool.equals(other._pool);
    }

    @Override
    public int hashCode() {
        return Objects.hash(_formatCode, _mode, _values, _pool);
    }

    @Override
    public String toString() {
        return toJson();
    }
}
