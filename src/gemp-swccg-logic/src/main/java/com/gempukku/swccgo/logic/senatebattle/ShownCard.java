package com.gempukku.swccgo.logic.senatebattle;

/**
 * A card as it was when something happened to it in a Senate Battle, for showing it afterwards.
 *
 * @param cardId      the card's id at that moment
 * @param blueprintId the card's blueprint id, for its picture
 * @param title       the card's title
 * @param destiny     its destiny number, or null when it does not matter
 */
public record ShownCard(int cardId, String blueprintId, String title, Float destiny) {
}
