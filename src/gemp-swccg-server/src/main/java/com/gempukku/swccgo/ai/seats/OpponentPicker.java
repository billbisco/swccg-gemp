package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.game.PhysicalCard;

import java.util.List;

/**
 * Which of several opponents a bot turns to. A bot that should think differently brings its own; {@link WeakestFirst}
 * is the one every bot uses now. Only asked in games with more than two seats.
 */
public interface OpponentPicker {
    enum Reason {
        /** Who to battle. */
        FIGHT,
        /** Who loses Force to a Force drain. */
        DRAIN,
        /** Who a card means by "opponent". */
        TARGET
    }

    /**
     * Picks one opponent.
     * @param opponents the opponents to choose from, at least one; never a teammate
     * @param location where it happens, or null when it is not about one location
     */
    String choose(Reason reason, String player, List<String> opponents, PhysicalCard location, TableFacts table);

    /** Whether a battle against this opponent here is worth starting. */
    boolean isBeatable(String player, String opponent, PhysicalCard location, TableFacts table);

    /**
     * Whether a card is well placed here when any of the opponents may battle there: seen for all of them, not for one.
     * @param added the power the card brings along
     */
    boolean isSafe(String player, List<String> opponents, PhysicalCard location, float added, TableFacts table);

    /** The few facts about the table a choice is made on. */
    interface TableFacts {
        /** The power a player has at the location, or on the whole table when it is null. */
        float getPower(String player, PhysicalCard location);

        int getLifeForce(String player);
    }
}
