package com.gempukku.swccgo.game.formats;

/**
 * What the format picker shows about a format, from {@code swccgFormats.json}: the family it is listed under, one line
 * about it, and the title of its page on the SWCCG Wiki ({@code null} when it has none). It has no effect on the rules.
 */
public record FormatInfo(String family, String description, String wiki) {
}
