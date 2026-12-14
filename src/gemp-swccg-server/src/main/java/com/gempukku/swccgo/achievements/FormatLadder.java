package com.gempukku.swccgo.achievements;

import java.util.List;

/**
 * Mega-tournament formats, earliest first.
 * <p>
 * Achievements are earned in any game of any format (Bill, 14 Dec 2026). A format only matters through the cards
 * it makes legal: an achievement that needs a Death Star II card can only happen where that card can be played.
 * The constants stay as names for those formats; {@link #allows} no longer gates anything.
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
    /** Always true: every format earns every achievement. Kept so existing detectors need no change. */
    public static boolean allows(String formatCode, String fromCode) {
        return true;
    }

    /** True when {@code formatCode} is one of the mega-tournament formats, in ladder order. Not a gate. */
    public static boolean isLadderFormat(String formatCode) {
        return ORDER.contains(formatCode);
    }
}
