package com.gempukku.swccgo.logic.sabacc;

/**
 * Something the dealer says at a sabacc table: a speech bubble on the table page and a line in chat.
 *
 * @param id          increases with each line, so the page shows each line once
 * @param text        the words as spoken (in the dealer's own language, or Basic)
 * @param translation what it means in Basic, or null if it is already Basic
 * @param mood        "happy", "angry" or "neutral" (the bubble's colour)
 * @param atMillis    when it was said
 */
public record SabaccSay(int id, String text, String translation, String mood, long atMillis) {
}
