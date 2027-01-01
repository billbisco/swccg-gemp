package com.gempukku.swccgo.game.setup;

import com.gempukku.swccgo.db.DeckTags;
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
    /** The deck picker: per format (and side, for a tournament) the last deck used, "mine:name" or "library:name". */
    public static final String DECKS = "decks";
    /** The format the deck builder opens on: {@code last}, the one last used there. {@code open} and {@code format} come from pages that are still open. */
    public static final String DECK_BUILDER = "deckbuilder";
    /** The format each deck was last saved with in the deck builder: the name of the deck and a code. */
    public static final String DECK_FORMATS = "deckformats";
    private static final int MAX_DECK_FORMATS = 100;
    private static final int MAX_RECENT = 5;
    private static final int MAX_DECKS = 40;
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
        if (DECKS.equals(picker))
            return lastDecks(raw);
        if (DECK_FORMATS.equals(picker))
            return deckFormats(formats, raw);
        JsonObject json = new JsonObject();
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            String value = entry.getValue() == null ? "" : entry.getValue();
            String kept = switch (picker + " " + entry.getKey()) {
                case FORMATS + " favorites" -> formatCodes(formats, value, Integer.MAX_VALUE);
                case FORMATS + " recent" -> formatCodes(formats, value, MAX_RECENT);
                case HALL + " format" -> formatCodes(formats, value, 1);
                case HALL + " player", HALL + " text" -> DeckTags.plain(value, MAX_TEXT);
                case HALL + " status" -> STATUSES.contains(value) ? value : "";
                case HALL + " sort" -> SORTS.contains(value) ? value : "";
                case DECK_BUILDER + " open" -> value.equals("last") || value.equals("chosen") ? value : "";
                case DECK_BUILDER + " last", DECK_BUILDER + " format" -> formatCodes(formats, value, 1);
                default -> throw new IllegalArgumentException("Unknown setting: " + picker + " " + entry.getKey());
            };
            if (!kept.isEmpty())
                json.addProperty(entry.getKey(), kept);
        }
        return json.toString();
    }

    /** The last ones are the newest. A key may also be a league, so only its form is checked. */
    private static String lastDecks(Map<String, String> raw) {
        JsonObject json = new JsonObject();
        int skip = raw.size() - MAX_DECKS;
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            if (skip-- > 0)
                continue;
            if (!entry.getKey().matches("[A-Za-z0-9_@. -]{1,80}") || entry.getValue() == null || !entry.getValue().matches("(mine|library):.+"))
                throw new IllegalArgumentException("Not a deck of a format: " + entry.getKey());
            json.addProperty(entry.getKey(), DeckTags.plain(entry.getValue(), MAX_TEXT));
        }
        return json.toString();
    }

    /** The last ones are the newest. A deck that was renamed or deleted elsewhere does no harm here and is dropped in time. */
    private static String deckFormats(SwccgoFormatLibrary formats, Map<String, String> raw) {
        JsonObject json = new JsonObject();
        int skip = raw.size() - MAX_DECK_FORMATS;
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            String code = formatCodes(formats, entry.getValue(), 1);
            if (skip-- <= 0 && !code.isEmpty() && entry.getKey().length() <= MAX_TEXT)
                json.addProperty(entry.getKey(), code);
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
