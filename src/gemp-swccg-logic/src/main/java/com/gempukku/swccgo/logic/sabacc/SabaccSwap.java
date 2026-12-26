package com.gempukku.swccgo.logic.sabacc;

/**
 * A card the dealer changed after the drawing was over (a cheat), so the table page can show the hand as it stood and
 * then the card turning into another (swccg-guild/work#1802). The dealer's revealed hand holds the card that came in, at
 * the place of the one that went out.
 *
 * @param index       the changed card's position in the dealer's hand
 * @param from        the card that went out, with the value it counted for
 * @param to          the card that came in, as revealed; null until the hand is
 * @param totalBefore the dealer's total with the card that went out
 * @param totalAfter  the dealer's total as revealed; null until the hand is
 * @param tell        what gave it away ("Lando's hands move a little too quickly..."), or null
 */
public record SabaccSwap(int index, SabaccShownCard from, SabaccShownCard to, int totalBefore, Integer totalAfter, String tell) {

    /** This swap with the card and total the hand was revealed with, or null if that hand has no such card. */
    public SabaccSwap revealedIn(SabaccHandResult result) {
        if (result == null || result.dealersTotal() == null || result.dealersCards() == null || index < 0 || index >= result.dealersCards().size())
            return null;
        return new SabaccSwap(index, from, result.dealersCards().get(index), totalBefore, Math.round(result.dealersTotal()), tell);
    }
}
