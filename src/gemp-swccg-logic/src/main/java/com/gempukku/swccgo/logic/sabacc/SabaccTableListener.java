package com.gempukku.swccgo.logic.sabacc;

/**
 * What a sabacc table needs from outside the game: the punter's balance for bets, and somewhere to settle each hand.
 * The server supplies one that moves silver and gold (or for-fun points); tests supply one that keeps a running total.
 */
public interface SabaccTableListener {

    /** The most the punter may bet on the next hand (their balance in the table's currency). */
    int balance(String punterId);

    /**
     * A hand is over. Settle the bet: the punter's balance changes by {@code change} (see
     * {@link SabaccTable#payout}), never below zero.
     * @param handNumber the hand, counting from 1
     * @param bet        what the punter bet on this hand
     * @param result     how the hand ended
     * @param change     what the hand pays the punter (negative for a loss), at the table's odds
     * @return the punter's balance after settling
     */
    int settle(int handNumber, int bet, SabaccHandResult result, int change);

    /**
     * Something happened at the table that the house may react to (the dealer's lines, swccg-guild/work#89).
     * @param game   the game
     * @param event  "open", "bet", "dealerWins", "punterWins", "draw", "close", and "cheat" (the dealer's sleight of hand, before the reveal)
     * @param result the hand's result for the win, lose and draw events, otherwise null
     */
    default void onTableEvent(com.gempukku.swccgo.game.SwccgGame game, String event, SabaccHandResult result) {
    }

    /** The name of the table's currency, for messages: "points", "credits" ... */
    default String currency() {
        return "points";
    }

    /**
     * Why the table should close before the next bet, or null to keep dealing (a campaign table closes when the
     * dealer's bank is broken, swccg-guild/work#1802).
     */
    default String closeReason() {
        return null;
    }

    /**
     * The next bet is about to be asked for: the house may put more on the punter's side of the table first (a scripted
     * table's marker or starship, swccg-guild/work#1802). It is not part of the last hand's win or loss.
     * @param balance the punter's balance after the last hand
     * @return the punter's balance for this bet
     */
    default int beforeBet(String punterId, int balance) {
        return balance;
    }

    /** The most the punter may bet on the next hand beyond the table's own limit (a campaign dealer's bank left). */
    default int betCap() {
        return Integer.MAX_VALUE;
    }
}
