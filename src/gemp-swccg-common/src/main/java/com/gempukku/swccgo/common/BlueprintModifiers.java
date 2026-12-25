package com.gempukku.swccgo.common;

/**
 * The markers after a blueprint id that name another printing of the same card: {@code ^} alternate image, {@code *}
 * foil, {@code ~} large (the oversized cards, drawn at twice the size). They combine; the canonical order is
 * {@code ^*~} ("7_297*~"). Any order is read. A marked id is a separate entry in a collection and in the deck
 * builder, and the same card as the bare id for deck rules and in the game.
 */
public final class BlueprintModifiers {
    public static final char ALTERNATE_IMAGE = '^';
    public static final char FOIL = '*';
    public static final char LARGE = '~';
    /** Every marker, in canonical order. */
    public static final String ALL = "^*~";

    private BlueprintModifiers() {
    }

    /** The id without markers, wherever they stand ("7_297~_BACK" -> "7_297_BACK"). */
    public static String strip(String blueprintId) {
        return blueprintId.replace("^", "").replace("*", "").replace("~", "");
    }

    /** The markers of an id in canonical order, each once ("7_297~*" -> "*~"), or an empty string. */
    public static String of(String blueprintId) {
        StringBuilder markers = new StringBuilder();
        for (int i = 0; i < ALL.length(); i++) {
            if (blueprintId.indexOf(ALL.charAt(i)) >= 0)
                markers.append(ALL.charAt(i));
        }
        return markers.toString();
    }

    /** The canonical spelling of a card id ("7_297~*" -> "7_297*~"). Anything that is not a card id is unchanged. */
    public static String normalize(String blueprintId) {
        if (blueprintId == null || blueprintId.isEmpty() || !Character.isDigit(blueprintId.charAt(0)) || blueprintId.indexOf('_') < 0 || blueprintId.indexOf('/') >= 0)
            return blueprintId;
        return strip(blueprintId) + of(blueprintId);
    }

    public static boolean isModified(String blueprintId) {
        return !of(blueprintId).isEmpty();
    }

    public static boolean isFoil(String blueprintId) {
        return blueprintId.indexOf(FOIL) >= 0;
    }

    public static boolean isAlternateImage(String blueprintId) {
        return blueprintId.indexOf(ALTERNATE_IMAGE) >= 0;
    }

    public static boolean isLarge(String blueprintId) {
        return blueprintId.indexOf(LARGE) >= 0;
    }

    /** True if a marker is written twice ("1_80**"), which names no card. */
    public static boolean hasRepeatedModifier(String blueprintId) {
        return blueprintId.length() - strip(blueprintId).length() != of(blueprintId).length();
    }
}
