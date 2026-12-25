package com.gempukku.swccgo.db;

import java.util.Date;
import java.util.List;

/** Problems that players report from inside a game. Only admins read them: a report holds the decks of everybody in the game. */
public interface BugReportDAO {
    /**
     * @param id         0 for a new report
     * @param reporterId the account of the reporter, or null for a guest
     * @param reporter   the account's name now; read, never stored
     * @param log        the last lines of the game's log, or null when it could not be read
     * @param decks      JSON, or null
     * @param replays    replay ids as the page game.html takes them; empty until the game has ended
     * @param accounts   the accounts of the players in the game and of the reporter
     */
    record Report(long id, Date created, boolean open, Integer reporterId, String reporter, String gameId, String formatName, String note,
                  String log, String decks, List<String> replays, List<Integer> accounts) {
    }

    /** False when the database has no place for reports. */
    boolean isAvailable();

    /** @return the number of the new report */
    long add(Report report);

    /** Adds the replays to all the reports about this game. */
    void setReplays(String gameId, List<String> replays);

    /** Newest first. */
    List<Report> list(boolean open, int start, int count);

    int count(boolean open);

    /** @return false when there is no such report */
    boolean setOpen(long id, boolean open);
}
