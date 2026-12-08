package com.gempukku.swccgo.achievements;

import java.util.List;

/**
 * Mega-tournament formats, earliest first. A later format counts every earlier row.
 * swccg-guild/work#1578.
 */
public final class FormatLadder {
    public static final String CLOUD_CITY = "premiere_cc_m";
    public static final String ENHANCED_JABBAS_PALACE = "premiere_ejp";
    public static final String DEATH_STAR_II = "premiere_ds2";
    public static final String JPSD = "premiere_jpsd";
    public static final String CLASSIC_NO_VIRTUAL = "classic_no_virtual";
    public static final String REFLECTIONS_GOLD = "premiere_reflections_gold";

    private static final List<String> ORDER = List.of(
            CLOUD_CITY,
            ENHANCED_JABBAS_PALACE,
            DEATH_STAR_II,
            JPSD,
            CLASSIC_NO_VIRTUAL,
            REFLECTIONS_GOLD);

    private FormatLadder() {
    }

    /** True when {@code formatCode} is {@code fromCode} or a later pool in {@link #ORDER}. */
    public static boolean allows(String formatCode, String fromCode) {
        int game = ORDER.indexOf(formatCode);
        int from = ORDER.indexOf(fromCode);
        return game >= 0 && from >= 0 && game >= from;
    }
}
