package com.gempukku.swccgo.db;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * BugReportDAO on the table bug_report (db-scripts/update_add_bug_reports.sql). It never makes the table: until the script
 * has run, it says that it is not available, and looks again the next time. The same for what the reports about players
 * need (db-scripts/update_add_player_reports.sql).
 */
public class DbBugReportDAO implements BugReportDAO {
    private static final Logger LOG = LogManager.getLogger(DbBugReportDAO.class);

    private final DbAccess _dbAccess;
    private volatile boolean _available;
    private volatile boolean _takesPlayerReports;
    private volatile boolean _takesFeedback;

    public DbBugReportDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    /** Whether the table is there. */
    static boolean hasTable(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.TABLES"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'bug_report'");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() && rs.getInt(1) == 1;
        }
    }

    /** The columns and the table of db-scripts/update_add_player_reports.sql, all of them. */
    private static boolean hasPlayerReports(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT (SELECT COUNT(*) FROM information_schema.COLUMNS"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'bug_report' AND COLUMN_NAME IN ('reported_id', 'reason', 'games'))"
                + " + (SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'report_blocked')");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() && rs.getInt(1) == 4;
        }
    }

    @Override
    public boolean takesPlayerReports() {
        if (_takesPlayerReports)
            return true;
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            _takesPlayerReports = hasPlayerReports(connection);
        } catch (SQLException exp) {
            LOG.warn("Unable to look for the columns of the reports about players", exp);
        }
        return _takesPlayerReports;
    }

    /** The columns of db-scripts/update_add_feedback.sql, all of them. */
    private static boolean hasFeedback(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.COLUMNS"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'bug_report' AND COLUMN_NAME IN ('kind', 'may_quote', 'moment', 'card_id')");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() && rs.getInt(1) == 4;
        }
    }

    @Override
    public boolean takesFeedback() {
        if (_takesFeedback)
            return true;
        if (!takesPlayerReports())
            return false;
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            _takesFeedback = hasFeedback(connection);
        } catch (SQLException exp) {
            LOG.warn("Unable to look for the columns of the feedback", exp);
        }
        return _takesFeedback;
    }

    @Override
    public boolean isAvailable() {
        if (_available)
            return true;
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            _available = hasTable(connection);
        } catch (SQLException exp) {
            LOG.warn("Unable to look for the table of the bug reports", exp);
        }
        return _available;
    }

    private interface Work<T> {
        T run(PreparedStatement statement) throws SQLException;
    }

    private <T> T with(String sql, List<?> values, Work<T> work) {
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < values.size(); i++)
                statement.setObject(i + 1, values.get(i));
            return work.run(statement);
        } catch (SQLException exp) {
            throw new RuntimeException("The reports of the players: " + sql, exp);
        }
    }

    private int number(String sql, List<?> values) {
        return with(sql, values, statement -> {
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        });
    }

    private <N> List<N> column(String sql, List<?> values, Class<N> type) {
        return with(sql, values, statement -> {
            List<N> found = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    found.add(type.cast(type == Long.class ? (Object) rs.getLong(1) : type == String.class ? rs.getString(1) : (Object) rs.getInt(1)));
            }
            return found;
        });
    }

    @Override
    public long add(Report report) {
        boolean aboutPlayer = report.reportedId() != null;
        List<Object> values = new ArrayList<>(Arrays.asList(report.created().getTime(), status(report.open()), report.reporterId(), report.gameId(),
                report.formatName(), report.note(), report.log(), report.decks(), join(report.replays()), accounts(report.accounts())));
        if (aboutPlayer)
            values.addAll(Arrays.asList(report.reportedId(), String.join(",", report.reasons()), games(report.games())));
        boolean feedback = !BROKEN.equals(report.kind());
        if (feedback)
            values.addAll(List.of(report.kind(), report.mayQuote()));
        // Without its column the report is worth keeping all the same
        boolean moment = report.moment() != null && takesFeedback();
        if (moment)
            values.add(report.moment());
        boolean card = report.cardId() != null && takesFeedback();
        if (card)
            values.add(report.cardId());
        return with("INSERT INTO bug_report (created_at, status, reporter_id, game_id, format_name, note, game_log, decks, replays, accounts"
                + (aboutPlayer ? ", reported_id, reason, games" : "") + (feedback ? ", kind, may_quote" : "") + (moment ? ", moment" : "") + (card ? ", card_id" : "")
                + ") VALUES (" + String.join(", ", Collections.nCopies(values.size(), "?")) + ")", values, statement -> {
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : 0L;
            }
        });
    }

    @Override
    public void setReplays(String gameId, List<String> replays) {
        with("UPDATE bug_report SET replays = ? WHERE game_id = ?", Arrays.asList(join(replays), gameId), PreparedStatement::executeUpdate);
        // A report about a player can name several games, each with its replays. Told twice, they are there once
        if (!replays.isEmpty() && takesPlayerReports())
            with("UPDATE bug_report SET replays = CONCAT_WS(' ', replays, ?) WHERE reported_id IS NOT NULL AND INSTR(games, ?) > 0"
                    + " AND INSTR(IFNULL(replays, ''), ?) = 0", List.of(join(replays), " " + gameId + " ", join(replays.subList(0, 1))), PreparedStatement::executeUpdate);
    }

    @Override
    public List<String> replaysOf(String gameId) {
        List<String> all = column("SELECT replays FROM bug_report WHERE game_id = ? AND replays IS NOT NULL ORDER BY id LIMIT 1", List.of(gameId), String.class);
        return all.isEmpty() ? List.of() : replays(all.get(0));
    }

    @Override
    public boolean hasReplay(String replay) {
        return number("SELECT COUNT(*) FROM bug_report WHERE INSTR(CONCAT(' ', replays, ' '), ?) > 0", List.of(" " + join(List.of(replay)) + " ")) > 0;
    }

    @Override
    public int countPlayerReports(int reporterId, Date since) {
        return number("SELECT COUNT(*) FROM bug_report WHERE reporter_id = ? AND reported_id IS NOT NULL AND created_at > ?",
                List.of(reporterId, since.getTime()));
    }

    @Override
    public Report findPlayerReport(int reporterId, int reportedId, Date since) {
        List<Report> found = reports(" WHERE r.reporter_id = ? AND r.reported_id = ? AND r.created_at > ? ORDER BY r.id DESC LIMIT 1",
                List.of(reporterId, reportedId, since.getTime()));
        return found.isEmpty() ? null : found.get(0);
    }

    @Override
    public boolean changePlayerReport(long id, String note, List<String> reasons, List<String> games) {
        return with("UPDATE bug_report SET note = ?, reason = ?, games = ?, status = 'open' WHERE id = ?",
                Arrays.asList(note, String.join(",", reasons), games(games), id), PreparedStatement::executeUpdate) > 0;
    }

    /** @param rest what follows "FROM bug_report r" and the names: p is the sender, about the reported account */
    private List<Report> reports(String rest, List<?> values) {
        boolean players = takesPlayerReports(), feedback = takesFeedback();
        return with("SELECT r.id, r.created_at, r.status, r.reporter_id, p.name, r.game_id, r.format_name, r.note, r.game_log, r.decks, r.replays, r.accounts"
                + (players ? ", r.reported_id, about.name, r.reason, r.games" : "") + (feedback ? ", r.kind, r.may_quote, r.moment, r.card_id" : "") + from(players) + rest, values, statement -> {
            List<Report> reports = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    boolean about = players && rs.getObject(13) != null;
                    reports.add(new Report(rs.getLong(1), new Date(rs.getLong(2)), "open".equals(rs.getString(3)),
                            rs.getObject(4) == null ? null : (Integer) rs.getInt(4), rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8),
                            rs.getString(9), rs.getString(10), replays(rs.getString(11)), split(rs.getString(12), ",").stream().map(Integer::valueOf).toList(),
                            about ? (Integer) rs.getInt(13) : null, about ? rs.getString(14) : null,
                            about ? split(rs.getString(15), ",") : List.of(), about ? split(rs.getString(16), " ") : List.of(),
                            feedback && rs.getString("kind") != null ? rs.getString("kind") : BROKEN, feedback && rs.getBoolean("may_quote"), feedback ? rs.getString("moment") : null, feedback ? rs.getString("card_id") : null));
                }
            }
            return reports;
        });
    }

    private static String from(boolean players) {
        return " FROM bug_report r LEFT JOIN player p ON p.id = r.reporter_id" + (players ? " LEFT JOIN player about ON about.id = r.reported_id" : "");
    }

    /** The condition for one kind; its values go into the list. */
    private String kindWhere(String kind, boolean open, String sender, List<Object> values) {
        values.add(status(open));
        String where = " WHERE r.status = ?" + (takesPlayerReports() ? " AND r.reported_id IS NULL" : "") + named("p", sender, values);
        if (BROKEN.equals(kind))
            return where + (takesFeedback() ? " AND r.kind IS NULL" : "");
        values.add(kind);
        return where + (takesFeedback() ? " AND r.kind = ?" : " AND ? IS NULL");
    }

    @Override
    public List<Report> ofKind(String kind, boolean open, String sender, int start, int count) {
        List<Object> values = new ArrayList<>();
        String where = kindWhere(kind, open, sender, values);
        values.addAll(List.of(start, count));
        return reports(where + " ORDER BY r.id DESC LIMIT ?, ?", values);
    }

    @Override
    public int countOfKind(String kind, boolean open, String sender) {
        List<Object> values = new ArrayList<>();
        return number("SELECT COUNT(*)" + from(false) + kindWhere(kind, open, sender, values), values);
    }

    @Override
    public boolean isCardReported(String cardId) {
        return takesFeedback() && number("SELECT COUNT(*) FROM bug_report WHERE card_id = ? AND status = 'open'", List.of(cardId)) > 0;
    }

    @Override
    public List<Report> find(Collection<Long> ids, int reader) {
        List<Long> found = found(ids, reader);
        return found.isEmpty() ? List.of() : reports(" WHERE r.id IN (" + found.stream().map(String::valueOf).collect(Collectors.joining(",")) + ")", List.of());
    }

    @Override
    public List<Report> all(String kind, int most, int reader) {
        if (kind == null)
            return takesPlayerReports() ? reports(" WHERE r.reported_id <> ? ORDER BY r.id DESC LIMIT ?", List.of(reader, most)) : List.of();
        if (BROKEN.equals(kind))
            return reports(" WHERE 1 = 1" + (takesPlayerReports() ? " AND r.reported_id IS NULL" : "") + (takesFeedback() ? " AND r.kind IS NULL" : "")
                    + " ORDER BY r.id DESC LIMIT ?", List.of(most));
        return takesFeedback() ? reports(" WHERE r.kind = ? ORDER BY r.id DESC LIMIT ?", List.of(kind, most)) : List.of();
    }

    private static String named(String table, String part, List<Object> values) {
        if (part == null)
            return "";
        values.add(part.toLowerCase(Locale.ROOT));
        return " AND INSTR(LOWER(" + table + ".name), ?) > 0";
    }

    private static String playersWhere(boolean open, Filter filter, int reader, List<Object> values) {
        values.addAll(List.of(status(open), reader));
        String where = " WHERE r.status = ? AND r.reported_id <> ?" + named("about", filter.player(), values) + named("p", filter.sender(), values);
        if (filter.reason() == null)
            return where;
        values.add(filter.reason());
        return where + " AND FIND_IN_SET(?, r.reason) > 0";
    }

    @Override
    public List<Integer> reportedPlayers(boolean open, Filter filter, int start, int count, int reader) {
        List<Object> values = new ArrayList<>();
        String where = playersWhere(open, filter, reader, values);
        values.addAll(List.of(start, count));
        return column("SELECT r.reported_id" + from(true) + where + " GROUP BY r.reported_id ORDER BY MAX(r.id) DESC LIMIT ?, ?", values, Integer.class);
    }

    @Override
    public int countReportedPlayers(boolean open, Filter filter, int reader) {
        List<Object> values = new ArrayList<>();
        return number("SELECT COUNT(DISTINCT r.reported_id)" + from(true) + playersWhere(open, filter, reader, values), values);
    }

    @Override
    public List<Report> aboutPlayer(int reportedId, boolean open, Filter filter, int most, int reader) {
        List<Object> values = new ArrayList<>();
        String where = playersWhere(open, filter, reader, values);
        values.addAll(List.of(reportedId, most));
        return reports(where + " AND r.reported_id = ? ORDER BY r.id DESC LIMIT ?", values);
    }

    /** What an admin must not find: a report about themselves. */
    private String notAbout(int reader) {
        return takesPlayerReports() ? " AND (reported_id IS NULL OR reported_id <> " + reader + ")" : "";
    }

    @Override
    public List<Long> sentBy(int reporterId, int reader) {
        return column("SELECT id FROM bug_report WHERE reporter_id = ?" + notAbout(reader) + " ORDER BY id DESC", List.of(reporterId), Long.class);
    }

    private static String in(Collection<Long> ids) {
        return " WHERE id IN (" + ids.stream().map(String::valueOf).collect(Collectors.joining(",")) + ")";
    }

    @Override
    public int setOpen(Collection<Long> ids, boolean open, int reader) {
        // Found, not changed: a report that is done already counts as well
        List<Long> found = found(ids, reader);
        if (!found.isEmpty())
            with("UPDATE bug_report SET status = ?" + in(found), List.of(status(open)), PreparedStatement::executeUpdate);
        return found.size();
    }

    @Override
    public List<Long> delete(Collection<Long> ids, int reader) {
        List<Long> found = found(ids, reader);
        if (!found.isEmpty())
            with("DELETE FROM bug_report" + in(found), List.of(), PreparedStatement::executeUpdate);
        return found;
    }

    private List<Long> found(Collection<Long> ids, int reader) {
        return ids.isEmpty() ? List.of() : column("SELECT id FROM bug_report" + in(ids) + notAbout(reader), List.of(), Long.class);
    }

    @Override
    public boolean isBlocked(int account) {
        return takesPlayerReports() && number("SELECT COUNT(*) FROM report_blocked WHERE player_id = ?", List.of(account)) > 0;
    }

    @Override
    public void setBlocked(int account, boolean blocked, Date now) {
        with(blocked ? "INSERT IGNORE INTO report_blocked (player_id, created_at) VALUES (?, ?)" : "DELETE FROM report_blocked WHERE player_id = ?",
                blocked ? List.of(account, now.getTime()) : List.of(account), PreparedStatement::executeUpdate);
    }

    @Override
    public List<Blocked> blocked() {
        return with("SELECT b.player_id, p.name, b.created_at FROM report_blocked b JOIN player p ON p.id = b.player_id ORDER BY b.created_at DESC",
                List.of(), statement -> {
            List<Blocked> blocked = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    blocked.add(new Blocked(rs.getInt(1), rs.getString(2), new Date(rs.getLong(3))));
            }
            return blocked;
        });
    }

    /**
     * An account is closed: its own reports go. Reports by others about a game it sat in, or about its player, keep the
     * words of the reporter, but not the log, its moment and the decks, which show the name. A closed account
     * can't send anything, so it leaves the list of the blocked ones.
     */
    static void erase(Connection connection, int playerId) throws SQLException {
        if (!hasTable(connection))
            return;
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM bug_report WHERE reporter_id = ?")) {
            statement.setInt(1, playerId);
            statement.executeUpdate();
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE bug_report SET game_log = NULL, decks = NULL"
                + (hasFeedback(connection) ? ", moment = NULL" : "") + " WHERE INSTR(accounts, ?) > 0")) {
            statement.setString(1, "," + playerId + ",");
            statement.executeUpdate();
        }
        if (hasPlayerReports(connection))
            update(connection, "DELETE FROM report_blocked WHERE player_id = ?", playerId);
    }

    private static void update(Connection connection, String sql, int... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++)
                statement.setInt(i + 1, values[i]);
            statement.executeUpdate();
        }
    }

    /**
     * An account becomes part of another one. If one of them may not send reports, the other may not either: a merger is no
     * way around it. What one of them said about the other stays as it is, about and by the same account.
     */
    static void merge(Connection connection, int fromId, int toId) throws SQLException {
        if (!hasTable(connection))
            return;
        try (PreparedStatement statement = connection.prepareStatement("UPDATE bug_report SET reporter_id = ? WHERE reporter_id = ?")) {
            statement.setInt(1, toId);
            statement.setInt(2, fromId);
            statement.executeUpdate();
        }
        if (hasPlayerReports(connection)) {
            update(connection, "UPDATE bug_report SET reported_id = ? WHERE reported_id = ?", toId, fromId);
            update(connection, "UPDATE IGNORE report_blocked SET player_id = ? WHERE player_id = ?", toId, fromId);
            update(connection, "DELETE FROM report_blocked WHERE player_id = ?", fromId);
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE bug_report SET accounts = REPLACE(accounts, ?, ?) WHERE INSTR(accounts, ?) > 0")) {
            statement.setString(1, "," + fromId + ",");
            statement.setString(2, "," + toId + ",");
            statement.setString(3, "," + fromId + ",");
            statement.executeUpdate();
        }
    }

    private static String status(boolean open) {
        return open ? "open" : "done";
    }

    /** Separated by spaces. The seat of a guest has one in its name: "Light Side$..." is stored as "Light%20Side$...". */
    private static String join(List<String> replays) {
        return replays.isEmpty() ? null : replays.stream().map(id -> id.replace(" ", "%20")).collect(java.util.stream.Collectors.joining(" "));
    }

    private static List<String> replays(String text) {
        return split(text, " ").stream().map(id -> id.replace("%20", " ")).toList();
    }

    /** With a space on both sides, so that " 12 " finds game 12 and no other. */
    private static String games(List<String> games) {
        return games.isEmpty() ? null : " " + String.join(" ", games) + " ";
    }

    /** With a comma on both sides, so that ",12," finds account 12 and no other. */
    private static String accounts(Collection<Integer> accounts) {
        StringBuilder text = new StringBuilder(",");
        for (Integer account : accounts)
            text.append(account).append(',');
        return text.toString();
    }

    private static List<String> split(String text, String by) {
        List<String> parts = new ArrayList<>();
        if (text != null)
            for (String part : text.split(by))
                if (!part.isEmpty())
                    parts.add(part);
        return parts;
    }
}
