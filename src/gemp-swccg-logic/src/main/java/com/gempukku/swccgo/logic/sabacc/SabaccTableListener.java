package com.gempukku.swccgo.logic.sabacc;

/**
 * What a sabacc table needs from outside the game: the punter's balance for bets, and somewhere to settle each hand.
 * The server supplies one that moves silver and gold (or for-fun points); tests supply one that keeps a running total.
 */
public interface SabaccTableListener {

    /** The most the punter may bet on the next hand (their balance in the table's currency). */
    int balance(String punterId);

    /**
     * A hand is over. Settle the bet: the punter's balance changes by {@code bet * result.payoutMultiple(punter)},
     * never below zero.
     * @param handNumber the hand, counting from 1
     * @param bet        what the punter bet on this hand
     * @param result     how the hand ended
     * @return the punter's balance after settling
     */
    int settle(int handNumber, int bet, SabaccHandResult result);

    /** The name of the table's currency, for messages: "points", "silver" ... */
    default String currency() {
        return "points";
    }
}
