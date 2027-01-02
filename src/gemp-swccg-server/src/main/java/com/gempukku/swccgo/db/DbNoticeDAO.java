package com.gempukku.swccgo.db;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * NoticeDAO on the table player_notice (db-scripts/update_add_feedback.sql). It never makes the table: until the script has
 * run, it says that it is not available, and looks again the next time. Who played with whom is in game_history, and for
 * more than two players in big_game_player.
 */
public class DbNoticeDAO implements NoticeDAO {
    private static final Logger LOG = LogManager.getLogger(DbNoticeDAO.class);
    /** The finished games of an account for two, from its own chair: game, other, format, end. */
    private static final String FOR_TWO = "SELECT %1$s_recording_id AS game, %3$s_id AS other, format_name, end_date FROM game_history"
            + " WHERE %2$s_id = ? AND %3$s_id IS NOT NULL AND %3$s_id <> %2$s_id AND %1$s_recording_id IS NOT NULL";
    private static final String WON = String.format(FOR_TWO, "win", "winner", "loser"), LOST = String.format(FOR_TWO, "lose", "loser", "winner");
    private static final String FOR_MORE = "SELECT mine.recording_id AS game, o.player_id AS other, g.format_name, g.end_date FROM big_game_player mine"
            + " JOIN big_game g ON g.game_id = mine.game_id JOIN big_game_player o ON o.game_id = mine.game_id AND o.player_id <> mine.player_id"
            + " WHERE mine.player_id = ? AND mine.recording_id IS NOT NULL";

    private final DbAccess _dbAccess;
    private volatile boolean _available;

    public DbNoticeDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    private static boolean hasTable(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.TABLES"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'player_notice'");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() && rs.getInt(1) == 1;
        }
    }

    @Override
    public boolean isAvailable() {
        if (_available)
            return true;
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            _available = hasTable(connection);
        } catch (SQLException exp) {
            LOG.warn("Unable to look for the table of the notices", exp);
        }
        return _available;
    }

    private interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    private <T> T with(Work<T> work) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            return work.run(connection);
        } catch (SQLException exp) {
            throw new RuntimeException("The notices of the players", exp);
        }
    }

    private static PreparedStatement prepare(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++)
            statement.setObject(i + 1, values[i]);
        return statement;
    }

    @Override
    public List<Partner> partners(int account, int games) {
        return with(connection -> {
            List<Partner> partners = new ArrayList<>();
            List<String> sources = new ArrayList<>(List.of(WON, LOST));
            if (DbBigGameDAO.hasTables(connection))
                sources.add(FOR_MORE);
            for (String source : sources)
                try (PreparedStatement statement = prepare(connection, "SELECT t.game, t.other, p.name, t.format_name, t.end_date FROM ("
                        + source + " ORDER BY end_date DESC LIMIT ?) t JOIN player p ON p.id = t.other"
                        + " WHERE NOT EXISTS (SELECT 1 FROM player_notice k WHERE k.from_id = ? AND k.to_id = t.other AND k.game = t.game)", account, games, account);
                     ResultSet rs = statement.executeQuery()) {
                    while (rs.next())
                        partners.add(new Partner(rs.getString(1), rs.getInt(2), rs.getString(3), rs.getString(4), new Date(rs.getLong(5))));
                }
            partners.sort(Comparator.comparing(Partner::end, Collections.reverseOrder()).thenComparing(Partner::player));
            return partners.subList(0, Math.min(games, partners.size()));
        });
    }

    @Override
    public boolean playedTogether(int account, String game, int other) {
        return with(connection -> {
            List<String> sources = new ArrayList<>(List.of(WON, LOST));
            if (DbBigGameDAO.hasTables(connection))
                sources.add(FOR_MORE);
            for (String source : sources)
                try (PreparedStatement statement = prepare(connection, "SELECT 1 FROM (" + source + ") t WHERE t.game = ? AND t.other = ?", account, game, other);
                     ResultSet rs = statement.executeQuery()) {
                    if (rs.next())
                        return true;
                }
            return false;
        });
    }

    @Override
    public boolean addThanks(int from, int to, String game, String words, Date now) {
        return add(THANKS, from, to, game, words, now);
    }

    @Override
    public boolean addFixed(int to, long reportId, String words, Date now) {
        return add(FIXED, 0, to, "report-" + reportId, words, now);
    }

    private <T> T inTransaction(Work<T> work) {
        try {
            Connection connection = CollectionTxn.currentOrNew(_dbAccess);
            try {
                return work.run(connection);
            } finally {
                if (!CollectionTxn.isCurrent(connection))
                    connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("The gifts of the players", exp);
        }
    }

    @Override
    public boolean addGift(int from, int to, String item, String words, Date now) {
        return inTransaction(connection -> insert(connection, GIFT, from, to, item, words, now));
    }

    @Override
    public int giftsSince(int from, Date since) {
        return inTransaction(connection -> {
            try (PreparedStatement statement = prepare(connection, "SELECT COUNT(*) FROM player_notice WHERE from_id = ? AND kind = ? AND created_at >= ?", from, GIFT, since.getTime());
                 ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        });
    }

    private boolean add(String kind, int from, int to, String about, String words, Date now) {
        return with(connection -> insert(connection, kind, from, to, about, words, now));
    }

    private static boolean insert(Connection connection, String kind, int from, int to, String about, String words, Date now) throws SQLException {
        try (PreparedStatement statement = prepare(connection, "INSERT IGNORE INTO player_notice (created_at, kind, from_id, to_id, game, words) VALUES (?, ?, ?, ?, ?, ?)",
                now.getTime(), kind, from, to, about, words)) {
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public List<Notice> to(int account, int most) {
        return with(connection -> {
            List<Notice> notices = new ArrayList<>();
            try (PreparedStatement statement = prepare(connection, "SELECT t.id, t.created_at, t.kind, p.name, t.words, t.seen FROM player_notice t"
                    + " LEFT JOIN player p ON p.id = t.from_id WHERE t.to_id = ? ORDER BY t.id DESC LIMIT ?", account, most);
                 ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    notices.add(new Notice(rs.getLong(1), new Date(rs.getLong(2)), rs.getString(3), rs.getString(4), rs.getString(5), rs.getBoolean(6)));
            }
            return notices;
        });
    }

    @Override
    public int countUnseen(int account) {
        return with(connection -> {
            try (PreparedStatement statement = prepare(connection, "SELECT COUNT(*) FROM player_notice WHERE to_id = ? AND seen = 0", account);
                 ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        });
    }

    @Override
    public void setSeen(int account) {
        with(connection -> {
            try (PreparedStatement statement = prepare(connection, "UPDATE player_notice SET seen = 1 WHERE to_id = ? AND seen = 0", account)) {
                return statement.executeUpdate();
            }
        });
    }

    private static void update(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = prepare(connection, sql, values)) {
            statement.executeUpdate();
        }
    }

    /** An account is closed: its notices and the thanks that it sent go. */
    static void erase(Connection connection, int playerId) throws SQLException {
        if (hasTable(connection))
            update(connection, "DELETE FROM player_notice WHERE from_id = ? OR to_id = ?", playerId, playerId);
    }

    /** An account becomes part of another one, with its notices; what the two sent each other goes. */
    static void merge(Connection connection, int fromId, int toId) throws SQLException {
        if (!hasTable(connection))
            return;
        update(connection, "DELETE FROM player_notice WHERE (from_id = ? AND to_id = ?) OR (from_id = ? AND to_id = ?)", fromId, toId, toId, fromId);
        update(connection, "UPDATE IGNORE player_notice SET from_id = ? WHERE from_id = ?", toId, fromId);
        update(connection, "UPDATE IGNORE player_notice SET to_id = ? WHERE to_id = ?", toId, fromId);
        update(connection, "DELETE FROM player_notice WHERE from_id = ? OR to_id = ?", fromId, fromId);
    }
}
