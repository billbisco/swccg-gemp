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
     * Whom to battle when several players may be battled at once.
     * @param choices the opponents of each choice; a team is battled as a whole
     * @return the index of a choice, or -1 for no battle
     */
    int chooseBattle(String player, List<List<String>> choices, PhysicalCard location, TableFacts table);

    /**
     * Others battle where the player has cards too: help one side or stay out.
     * @return 0 to stay out, 1 to help the attackers, 2 to help the defenders
     */
    int chooseSide(String player, List<String> attackers, List<String> defenders, PhysicalCard location, TableFacts table);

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
