package com.gempukku.swccgo.game.setup;

import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.google.gson.JsonObject;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Checks what an account saves for the pickers of the hall and the deck builder. It is stored next to the saved game
 * settings ({@link SavedGameSettings}), under the form {@value #FORM}, one row per picker.
 */
public final class SavedPickerSettings {
    public static final String FORM = "picker";
    /** The format picker: {@code favorites} and {@code recent}, format codes separated by commas. */
    public static final String FORMATS = "formats";
    /** The filter above the hall's tables: {@code format}, {@code player}, {@code status}, {@code text} and {@code sort}. */
    public static final String HALL = "hall";
    private static final int MAX_RECENT = 5;
    private static final int MAX_TEXT = 60;
    private static final Set<String> STATUSES = Set.of("open", "playing", "watch");
    private static final Set<String> SORTS = Set.of("newest", "format", "players");

    private SavedPickerSettings() {
    }

    /**
     * The JSON to store, or {@code "{}"} when there is nothing to keep. Codes of formats that do not exist are left out.
     *
     * @throws IllegalArgumentException when there is no such picker or it has no such setting
     */
    public static String normalize(SwccgoFormatLibrary formats, String picker, Map<String, String> raw) {
        JsonObject json = new JsonObject();
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            String value = entry.getValue() == null ? "" : entry.getValue();
            String kept = switch (picker + " " + entry.getKey()) {
                case FORMATS + " favorites" -> formatCodes(formats, value, Integer.MAX_VALUE);
                case FORMATS + " recent" -> formatCodes(formats, value, MAX_RECENT);
                case HALL + " format" -> formatCodes(formats, value, 1);
                case HALL + " player", HALL + " text" -> value.substring(0, Math.min(value.length(), MAX_TEXT));
                case HALL + " status" -> STATUSES.contains(value) ? value : "";
                case HALL + " sort" -> SORTS.contains(value) ? value : "";
                default -> throw new IllegalArgumentException("Unknown setting: " + picker + " " + entry.getKey());
            };
            if (!kept.isEmpty())
                json.addProperty(entry.getKey(), kept);
        }
        return json.toString();
    }

    private static String formatCodes(SwccgoFormatLibrary formats, String list, int limit) {
        Set<String> codes = new LinkedHashSet<>();
        for (String code : list == null ? new String[0] : list.split(","))
            if (codes.size() < limit && (code.equals("all") || formats.getAllFormats().containsKey(code) || formats.isRetiredCode(code)))
                codes.add(code);
        return String.join(",", codes);
    }
}
