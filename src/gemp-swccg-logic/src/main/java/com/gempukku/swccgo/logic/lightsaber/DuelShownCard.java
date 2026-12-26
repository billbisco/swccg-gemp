package com.gempukku.swccgo.logic.lightsaber;

/**
 * A card as it was when something happened to it in a match, for showing it afterwards.
 *
 * @param cardId      the card's id at that moment
 * @param blueprintId the card's blueprint id, for its picture
 * @param title       the card's title
 * @param printed     its destiny number, or null when it does not matter
 * @param value       what it counts for, or null
 * @param source      where a destiny came from: "deck", "combat" or "added"; "left" for a card drawn but not used; null when it does not matter
 */
public record DuelShownCard(int cardId, String blueprintId, String title, Float printed, Float value, String source) {
}
