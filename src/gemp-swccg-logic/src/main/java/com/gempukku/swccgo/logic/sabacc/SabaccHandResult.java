package com.gempukku.swccgo.logic.sabacc;

/**
 * How one hand at a sabacc table ended.
 *
 * @param played          false if the hand could not start (a Reserve Deck had fewer than two cards)
 * @param winner          the player who won the hand, or null for a draw (or a hand that was not played)
 * @param perfect         true if the winner had a perfect sabacc (11 on the first two cards, no wild or clone cards)
 * @param winsDouble      true if the winner "wins double" (a perfect sabacc, or a character who wins double)
 * @param usedClone       true if the winning hand used a clone card
 * @param dealer          the player who played the sabacc Interrupt (the dealer at a table)
 * @param dealersTotal    the dealer's final total, or null if not reached (a perfect sabacc ended the hand before a wild or clone card got its value)
 * @param punter          the other player
 * @param puntersTotal    the punter's final total, or null if not reached, as for the dealer
 * @param dealersCards    the dealer's hand as revealed (empty if the hand was not played)
 * @param puntersCards    the punter's hand as revealed
 */
public record SabaccHandResult(boolean played, String winner, boolean perfect, boolean winsDouble, boolean usedClone,
                               String dealer, Float dealersTotal, String punter, Float puntersTotal,
                               java.util.List<SabaccShownCard> dealersCards, java.util.List<SabaccShownCard> puntersCards) {

    /** True if neither player won the hand. */
    public boolean isDraw() {
        return winner == null;
    }

    /** What a player's bet pays: +1 (or +2 for winning double) per unit bet, -1 (or -2) when they lose, 0 on a draw. */
    public int payoutMultiple(String playerId) {
        if (winner == null)
            return 0;
        int multiple = winsDouble ? 2 : 1;
        return winner.equals(playerId) ? multiple : -multiple;
    }
}
