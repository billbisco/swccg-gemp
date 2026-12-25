package com.gempukku.swccgo.db;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * BugReportDAO on the table bug_report (db-scripts/update_add_bug_reports.sql). It never makes the table: until the script
 * has run, it says that it is not available, and looks again the next time. The same for the columns of the reports about
 * players (db-scripts/update_add_player_reports.sql).
 */
public class DbBugReportDAO implements BugReportDAO {
    private static final Logger LOG = LogManager.getLogger(DbBugReportDAO.class);

    private final DbAccess _dbAccess;
    private volatile boolean _available;
    private volatile boolean _takesPlayerReports;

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

    private static boolean hasPlayerColumns(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.COLUMNS"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'bug_report' AND COLUMN_NAME IN ('reported_id', 'reason')");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() && rs.getInt(1) == 2;
        }
    }

    @Override
    public boolean takesPlayerReports() {
        if (_takesPlayerReports)
            return true;
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            _takesPlayerReports = hasPlayerColumns(connection);
        } catch (SQLException exp) {
            LOG.warn("Unable to look for the columns of the reports about players", exp);
        }
        return _takesPlayerReports;
    }

    @Override
    public int countPlayerReports(int reporterId, Date since) {
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM bug_report"
                     + " WHERE reporter_id = ? AND reported_id IS NOT NULL AND created_at > ?")) {
            statement.setInt(1, reporterId);
            statement.setLong(2, since.getTime());
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to count the players that an account reported", exp);
        }
    }

    /** What an admin must not find: a report about themselves. */
    private String notAbout(int reader) {
        return takesPlayerReports() ? " AND (reported_id IS NULL OR reported_id <> " + reader + ")" : "";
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

    @Override
    public long add(Report report) {
        boolean aboutPlayer = report.reportedId() != null;
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("INSERT INTO bug_report"
                     + " (created_at, status, reporter_id, game_id, format_name, note, game_log, decks, replays, accounts"
                     + (aboutPlayer ? ", reported_id, reason" : "") + ")"
                     + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?" + (aboutPlayer ? ", ?, ?" : "") + ")", Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, report.created().getTime());
            statement.setString(2, status(report.open()));
            statement.setObject(3, report.reporterId());
            statement.setString(4, report.gameId());
            statement.setString(5, report.formatName());
            statement.setString(6, report.note());
            statement.setString(7, report.log());
            statement.setString(8, report.decks());
            statement.setString(9, join(report.replays()));
            statement.setString(10, accounts(report.accounts()));
            if (aboutPlayer) {
                statement.setInt(11, report.reportedId());
                statement.setString(12, report.reason());
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : 0;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to store a bug report about game " + report.gameId(), exp);
        }
    }

    @Override
    public void setReplays(String gameId, List<String> replays) {
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE bug_report SET replays = ? WHERE game_id = ?")) {
            statement.setString(1, join(replays));
            statement.setString(2, gameId);
            statement.executeUpdate();
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to store the replays for the bug reports about game " + gameId, exp);
        }
    }

    @Override
    public List<Report> list(boolean open, int start, int count, int reader) {
        boolean players = takesPlayerReports();
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT r.id, r.created_at, r.reporter_id, p.name, r.game_id,"
                     + " r.format_name, r.note, r.game_log, r.decks, r.replays, r.accounts"
                     + (players ? ", r.reported_id, about.name, r.reason" : "") + " FROM bug_report r"
                     + " LEFT JOIN player p ON p.id = r.reporter_id" + (players ? " LEFT JOIN player about ON about.id = r.reported_id" : "")
                     + " WHERE r.status = ?" + notAbout(reader) + " ORDER BY r.id DESC LIMIT ?, ?")) {
            statement.setString(1, status(open));
            statement.setInt(2, start);
            statement.setInt(3, count);
            try (ResultSet rs = statement.executeQuery()) {
                List<Report> reports = new ArrayList<>();
                while (rs.next()) {
                    int reporter = rs.getInt(3);
                    Integer reporterOrNone = rs.wasNull() ? null : reporter;
                    int about = players ? rs.getInt(12) : 0;
                    boolean aboutPlayer = players && !rs.wasNull();
                    reports.add(new Report(rs.getLong(1), new Date(rs.getLong(2)), open, reporterOrNone, rs.getString(4), rs.getString(5),
                            rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9), split(rs.getString(10), " "),
                            split(rs.getString(11), ",").stream().map(Integer::valueOf).toList(),
                            aboutPlayer ? about : null, aboutPlayer ? rs.getString(13) : null, aboutPlayer ? rs.getString(14) : null));
                }
                return reports;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read the bug reports", exp);
        }
    }

    @Override
    public int count(boolean open, int reader) {
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM bug_report WHERE status = ?" + notAbout(reader))) {
            statement.setString(1, status(open));
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to count the bug reports", exp);
        }
    }

    @Override
    public boolean setOpen(long id, boolean open, int reader) {
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE bug_report SET status = ? WHERE id = ?" + notAbout(reader))) {
            statement.setString(1, status(open));
            statement.setLong(2, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to change bug report " + id, exp);
        }
    }

    /**
     * An account is closed: its own reports go. Reports by others about a game it sat in, or about its player, keep the
     * words of the reporter, but not the log and the decks, which show the name.
     */
    static void erase(Connection connection, int playerId) throws SQLException {
        if (!hasTable(connection))
            return;
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM bug_report WHERE reporter_id = ?")) {
            statement.setInt(1, playerId);
            statement.executeUpdate();
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE bug_report SET game_log = NULL, decks = NULL WHERE INSTR(accounts, ?) > 0")) {
            statement.setString(1, "," + playerId + ",");
            statement.executeUpdate();
        }
    }

    /** An account becomes part of another one. */
    static void merge(Connection connection, int fromId, int toId) throws SQLException {
        if (!hasTable(connection))
            return;
        try (PreparedStatement statement = connection.prepareStatement("UPDATE bug_report SET reporter_id = ? WHERE reporter_id = ?")) {
            statement.setInt(1, toId);
            statement.setInt(2, fromId);
            statement.executeUpdate();
        }
        if (hasPlayerColumns(connection)) {
            try (PreparedStatement statement = connection.prepareStatement("UPDATE bug_report SET reported_id = ? WHERE reported_id = ?")) {
                statement.setInt(1, toId);
                statement.setInt(2, fromId);
                statement.executeUpdate();
            }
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

    private static String join(List<String> replays) {
        return replays.isEmpty() ? null : String.join(" ", replays);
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
