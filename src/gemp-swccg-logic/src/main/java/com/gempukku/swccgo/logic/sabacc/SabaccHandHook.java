package com.gempukku.swccgo.logic.sabacc;

import com.gempukku.swccgo.game.SwccgGame;

/**
 * Something the house does during a hand at a sabacc table (swccg-guild/work#89), such as Lando's sleight of hand.
 * The engine calls it once both players have finished drawing, before any wild or clone value is chosen and before
 * the hands are revealed.
 */
public interface SabaccHandHook {
    /**
     * Both players have finished drawing.
     * @param game   the game
     * @param dealer the dealer's player id
     * @param punter the punter's player id
     */
    void afterDrawing(SwccgGame game, String dealer, String punter);

    /**
     * A hand is about to be dealt (the shoe has been refilled if it needed to be): a scripted table stacks its shoe here.
     * @param game   the game
     * @param dealer the dealer's player id
     * @param punter the punter's player id
     */
    default void beforeDeal(SwccgGame game, String dealer, String punter) {
    }

    /**
     * Every wild and clone value has been chosen and the hands are about to be revealed: the last moment the house can
     * change a card (a scripted cheat, such as the prologue's Lando turning a 5 into a 6).
     * @param game   the game
     * @param dealer the dealer's player id
     * @param punter the punter's player id
     */
    default void beforeReveal(SwccgGame game, String dealer, String punter) {
    }

    /** The card the dealer changed this hand (a cheat), or null. The table shows it only once that gives nothing away. */
    default SabaccSwap swapThisHand() {
        return null;
    }
}
