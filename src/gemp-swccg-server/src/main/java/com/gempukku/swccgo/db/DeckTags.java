package com.gempukku.swccgo.db;

import java.util.LinkedHashMap;
import java.util.Map;

/** The tags a player gives a saved deck: a few short words, kept as one text separated by commas. */
public final class DeckTags {
    public static final int MAX_TAGS = 8;
    public static final int MAX_LENGTH = 24;

    private DeckTags() {
    }

    /** The tags to store: tidied, each once whatever its capitals, at most {@value #MAX_TAGS} of {@value #MAX_LENGTH} characters. */
    public static String normalize(String typed) {
        Map<String, String> tags = new LinkedHashMap<>();
        for (String part : typed == null ? new String[0] : typed.split(",")) {
            String tag = plain(part, MAX_LENGTH);
            if (!tag.isEmpty() && tags.size() < MAX_TAGS)
                tags.putIfAbsent(tag.toLowerCase(), tag);
        }
        return String.join(",", tags.values());
    }

    /** A short text a player typed, on one line, without the characters (emoji) that the database's utf8 columns refuse. */
    public static String plain(String text, int maxLength) {
        String tidy = text.replaceAll("[\\p{Cntrl}\\p{Cs}]", " ").replaceAll("[^\\x{0}-\\x{FFFF}]", "").replaceAll("\\s+", " ").trim();
        return tidy.substring(0, Math.min(tidy.length(), maxLength)).trim();
    }
}
