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
    private static final int MAX_RECENT = 5;

    private SavedPickerSettings() {
    }

    /**
     * The JSON to store, or {@code "{}"} when there is nothing to keep. Codes of formats that do not exist are left out.
     *
     * @throws IllegalArgumentException when there is no such picker or it has no such setting
     */
    public static String normalize(SwccgoFormatLibrary formats, String picker, Map<String, String> raw) {
        if (!FORMATS.equals(picker))
            throw new IllegalArgumentException("Unknown picker: " + picker);
        JsonObject json = new JsonObject();
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            boolean recent = "recent".equals(entry.getKey());
            if (!recent && !"favorites".equals(entry.getKey()))
                throw new IllegalArgumentException("Unknown setting: " + entry.getKey());
            String codes = formatCodes(formats, entry.getValue(), recent ? MAX_RECENT : Integer.MAX_VALUE);
            if (!codes.isEmpty())
                json.addProperty(entry.getKey(), codes);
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
