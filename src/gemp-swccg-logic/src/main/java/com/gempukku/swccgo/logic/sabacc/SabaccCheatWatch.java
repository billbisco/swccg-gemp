package com.gempukku.swccgo.logic.sabacc;

/**
 * What a sabacc table needs to let the punter call the dealer's cheat (swccg-guild/work#1828, Bill 25 Dec 2026:
 * "Call the cheat"). The dealer's hand hook knows whether a tell showed this hand and whether it was real.
 *
 * <p>When a tell showed and the dealer won the hand, the table asks the punter whether to call it. Calling a real
 * cheat exposes it and the hand goes to the punter; calling a false tell costs the bet again.</p>
 */
public interface SabaccCheatWatch {

    /** True if the dealer's tell showed this hand (real or not). */
    boolean tellThisHand();

    /** True if the dealer really cheated this hand. */
    boolean cheatedThisHand();
}
