package com.gempukku.swccgo.db;

import java.util.Date;
import java.util.List;

/**
 * Problems that players report from inside a game, and reports about a player. Only admins read them: a report holds the
 * decks of everybody in the game. An admin does not get the reports about themselves.
 */
public interface BugReportDAO {
    /**
     * @param id         0 for a new report
     * @param reporterId the account of the reporter, or null for a guest
     * @param reporter   the account's name now; read, never stored
     * @param log        the last lines of the game's log, or null when it could not be read
     * @param decks      JSON, or null
     * @param replays    replay ids as the page game.html takes them; empty until the game has ended
     * @param accounts   the accounts of the players in the game and of the reporter
     * @param reportedId the account that the report is about; null for a problem in a game
     * @param reported   that account's name now; read, never stored
     * @param reason     the code of the reason to report a player, or null
     */
    record Report(long id, Date created, boolean open, Integer reporterId, String reporter, String gameId, String formatName, String note,
                  String log, String decks, List<String> replays, List<Integer> accounts, Integer reportedId, String reported, String reason) {
        /** A problem in a game. */
        public Report(long id, Date created, boolean open, Integer reporterId, String reporter, String gameId, String formatName, String note,
                      String log, String decks, List<String> replays, List<Integer> accounts) {
            this(id, created, open, reporterId, reporter, gameId, formatName, note, log, decks, replays, accounts, null, null, null);
        }
    }

    /** False when the database has no place for reports. */
    boolean isAvailable();

    /** False when the database has no place for reports about players. */
    boolean takesPlayerReports();

    /** How many players this account has reported since then. */
    int countPlayerReports(int reporterId, Date since);

    /** @return the number of the new report */
    long add(Report report);

    /** Adds the replays to all the reports about this game. */
    void setReplays(String gameId, List<String> replays);

    /** Newest first, without those about the admin who reads them. */
    List<Report> list(boolean open, int start, int count, int reader);

    int count(boolean open, int reader);

    /** @return false when there is no such report for this admin */
    boolean setOpen(long id, boolean open, int reader);
}
