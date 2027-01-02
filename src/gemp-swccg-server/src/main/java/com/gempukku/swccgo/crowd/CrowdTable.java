package com.gempukku.swccgo.crowd;

import java.util.Map;

/**
 * A table of a minigame for up to eight that is no game of the card engine: sabacc (FullTable) and Podracing (RaceTable).
 * The same seed and the same steps at the same times make the same table again, so {@link CrowdRecords} can keep it.
 */
public interface CrowdTable {
    /** Is told each step that changed the table, right after it. */
    interface Keeper {
        /**
         * @param who  the person, or the table's sign for its clock
         * @param what the step, its details and its time, as {@link #again} reads them
         */
        void played(CrowdTable table, String who, String what);
    }

    String code();

    /** From now on the steps are kept there; null keeps them nowhere. */
    void keepIn(Keeper keeper);

    /** Repeats a step that was kept. @throws IllegalStateException when the table is not where it was then */
    void again(String who, String what);

    /** The server was away: whoever is up has all their time again, and nobody was gone. */
    void back(long now);

    /** Short for where the table is: two tables with the same one play on alike. */
    String hash();

    /** One moment of a replay: "at", "view" (as anybody may see it, with "seats") and "own" (what only each seat knows). */
    Map<String, Object> frame();
}
