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
}
