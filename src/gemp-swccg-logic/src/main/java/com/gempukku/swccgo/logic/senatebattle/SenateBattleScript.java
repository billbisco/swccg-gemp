package com.gempukku.swccgo.logic.senatebattle;

import java.util.Random;

/** The words of a Senate Battle: what the senators, the leaders and the Chair say. The rules do not depend on them; null is silence. */
public interface SenateBattleScript {
    /** What a politician says about itself: "deploy", "battle", "whipped", "cross", "lobbied", "forfeit", "win" or "lose". */
    default String speaker(SenateBattleTable table, String event, Senator speaker, Random random) {
        return null;
    }

    /** What the leader of a side says about the game: "start", "ahead", "behind", "win" or "lose". */
    default String leader(SenateBattleTable table, String event, Delegation side, Random random) {
        return null;
    }

    /** What the Chair says: "opening", "rollCall", "tie", "attrition", "last" or "extra". */
    default String chair(SenateBattleTable table, String event, Random random) {
        return null;
    }

    /** How many exchanges there are about a motion. */
    default int banters(Motion motion) {
        return 0;
    }

    /** One half of an exchange about a motion. The one for it speaks first, and the one against it answers. */
    default String banter(Motion motion, int pair, Position position, Politician speaker) {
        return null;
    }

    /** What the winner of the battle shouts, by the position that has won. */
    default String closing(SenateBattleTable table, Motion motion, Position position, Politician speaker, Random random) {
        return null;
    }

    /** What a senator says who crosses the floor on this motion because of its conscience. */
    default String torn(SenateBattleTable table, Motion motion, Senator senator, Random random) {
        return null;
    }

    /** The news afterwards. */
    default String headline(Motion motion, boolean carried) {
        return null;
    }
}
