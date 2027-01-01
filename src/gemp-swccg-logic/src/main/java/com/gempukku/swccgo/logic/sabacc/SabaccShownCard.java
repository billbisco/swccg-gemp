package com.gempukku.swccgo.logic.sabacc;

/**
 * A card as it was revealed at the end of a sabacc hand, for showing the showdown after the hand is over.
 *
 * @param blueprintId the card's blueprint ID, for its picture
 * @param title       the card's title
 * @param value       the sabacc value it counted for, or null for a card that never got one (a perfect sabacc ended the hand first)
 * @param kind        "wild", "clone" or "fixed"
 */
public record SabaccShownCard(String blueprintId, String title, Integer value, String kind) {
}
