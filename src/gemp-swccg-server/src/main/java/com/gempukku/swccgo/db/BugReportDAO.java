package com.gempukku.swccgo.db;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * Feedback: something a player likes, an idea, something that is broken, and reports about a player. Only admins read them: a report holds the
 * decks of everybody in the game. An admin ("reader") neither gets nor changes the reports about themselves.
 */
public interface BugReportDAO {
    String LIKE = "like", IDEA = "idea", BROKEN = "broken";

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
     * @param reasons    the codes of the reasons to report a player
     * @param games      the games that a report about a player names
     * @param kind       LIKE, IDEA or BROKEN; a report about a player is BROKEN too
     * @param mayQuote   the sender agreed to be quoted, without a name
     * @param moment     the place in the game's log that it is about, as JSON (BugReports.moment), or null
     * @param cardId     the card that it is about, or null
     */
    record Report(long id, Date created, boolean open, Integer reporterId, String reporter, String gameId, String formatName, String note,
                  String log, String decks, List<String> replays, List<Integer> accounts, Integer reportedId, String reported,
                  List<String> reasons, List<String> games, String kind, boolean mayQuote, String moment, String cardId) {
        /** A problem in a game. */
        public Report(long id, Date created, boolean open, Integer reporterId, String reporter, String gameId, String formatName, String note,
                      String log, String decks, List<String> replays, List<Integer> accounts, String moment, String cardId) {
            this(id, created, open, reporterId, reporter, gameId, formatName, note, log, decks, replays, accounts, null, null, List.of(), List.of(), BROKEN, false, moment, cardId);
        }

        /** A problem in a game, without a moment. */
        public Report(long id, Date created, boolean open, Integer reporterId, String reporter, String gameId, String formatName, String note,
                      String log, String decks, List<String> replays, List<Integer> accounts) {
            this(id, created, open, reporterId, reporter, gameId, formatName, note, log, decks, replays, accounts, null, null);
        }

        /** A report about a player. */
        public static Report player(Date created, int reporterId, int reportedId, String reason, String note, List<String> games) {
            return new Report(0, created, true, reporterId, null, "", null, note, null, null, List.of(), List.of(reporterId, reportedId),
                    reportedId, null, List.of(reason), games, BROKEN, false, null, null);
        }

        /** Words alone, without a game. */
        public static Report feedback(Date created, String kind, Integer reporterId, String note, boolean mayQuote, String cardId) {
            return new Report(0, created, true, reporterId, null, "", null, note, null, null, List.of(), reporterId == null ? List.of() : List.of(reporterId),
                    null, null, List.of(), List.of(), kind, mayQuote, null, cardId);
        }
    }

    /** Which reports about players: a part of the player's and of the sender's name, and a reason; each null for all. */
    record Filter(String player, String sender, String reason) {
        public static final Filter ALL = new Filter(null, null, null);
    }

    /** An account that may not send reports. */
    record Blocked(int id, String name, Date since) {
    }

    /** False when the database has no place for reports. */
    boolean isAvailable();

    /** False when the database has no place for reports about players and for blocked accounts. */
    boolean takesPlayerReports();

    /** False when the database has no place for what players like and for ideas. */
    boolean takesFeedback();

    /** @return the number of the new report */
    long add(Report report);

    /** These are the replays of this game, in all the reports about it. */
    void setReplays(String gameId, List<String> replays);

    /** The replays that reports about a problem in this game have already. */
    List<String> replaysOf(String gameId);

    /** Whether any report has this replay. */
    boolean hasReplay(String replay);

    /** How many reports about players this account has sent since then. */
    int countPlayerReports(int reporterId, Date since);

    /** The latest report by this account about that one since then, or null. */
    Report findPlayerReport(int reporterId, int reportedId, Date since);

    /** Stores the words, reasons and games of a report about a player again, and opens it. False when it is gone. */
    boolean changePlayerReport(long id, String note, List<String> reasons, List<String> games);

    /** Of one kind, without the reports about players, newest first. @param sender a part of the name, or null for all */
    List<Report> ofKind(String kind, boolean open, String sender, int start, int count);

    int countOfKind(String kind, boolean open, String sender);

    /** Whether an open report is about this card. */
    boolean isCardReported(String cardId);

    /** These reports, without those about the admin who reads them. */
    List<Report> find(Collection<Long> ids, int reader);

    /** Open and done, newest first, for a download. @param kind LIKE, IDEA or BROKEN; null for the reports about players */
    List<Report> all(String kind, int most, int reader);

    /** The reported accounts, the one with the newest report first. */
    List<Integer> reportedPlayers(boolean open, Filter filter, int start, int count, int reader);

    int countReportedPlayers(boolean open, Filter filter, int reader);

    /** The reports about this account, newest first. */
    List<Report> aboutPlayer(int reportedId, boolean open, Filter filter, int most, int reader);

    /** Everything that this account has sent, of both kinds, open and done. */
    List<Long> sentBy(int reporterId, int reader);

    /** @return how many reports there were */
    int setOpen(Collection<Long> ids, boolean open, int reader);

    /** @return the reports that are gone now */
    List<Long> delete(Collection<Long> ids, int reader);

    boolean isBlocked(int account);

    void setBlocked(int account, boolean blocked, Date now);

    List<Blocked> blocked();
}
