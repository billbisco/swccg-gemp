package com.gempukku.swccgo.logic.podrace;

/**
 * A card as it was when something happened to it in the race, for showing it afterwards.
 *
 * @param cardId      the card's id at that moment
 * @param blueprintId the card's blueprint id, for its picture
 * @param title       the card's title
 * @param printed     its destiny number, or null when it does not matter
 * @param bonus       what the Podracer adds to it as a race destiny, or null
 * @param value       what it counts for, or null
 * @param kept        false for a race destiny that was drawn but not chosen or not placed; null when it does not matter
 */
public record PodraceShownCard(int cardId, String blueprintId, String title, Float printed, Float bonus, Float value, Boolean kept) {
    public PodraceShownCard withKept(boolean isKept) {
        return new PodraceShownCard(cardId, blueprintId, title, printed, bonus, value, isKept);
    }
}
