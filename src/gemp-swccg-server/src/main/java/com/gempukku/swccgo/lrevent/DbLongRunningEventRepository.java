package com.gempukku.swccgo.lrevent;

import com.gempukku.swccgo.db.DbAccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC store for a long-running event. Tables are created on first use.
 * Rollback is DROP TABLE lr_notice_seen, lr_token, lr_audit, lr_pairing, lr_format_entry, lr_participant, lr_leg, lr_event.
 * swccg-guild/work#1428.
 */
public class DbLongRunningEventRepository implements LongRunningEventRepository {
    /** Existing Play and Test tables were created before seats could be placeholders. */
    private static final String[] ALTER = {
            "ALTER TABLE lr_participant MODIFY player_id INT(11) NULL",
            "ALTER TABLE lr_participant ADD COLUMN label VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NULL",
            "ALTER TABLE lr_audit ADD COLUMN seat_id INT(11) NULL",
            "ALTER TABLE lr_audit ADD COLUMN note VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL",
            "ALTER TABLE lr_audit ADD COLUMN pairing_id INT(11) NULL"
    };

    private static final String[] CREATE = {
            "CREATE TABLE IF NOT EXISTS lr_event ("
                    + "id INT(11) NOT NULL AUTO_INCREMENT,"
                    + "name VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
                    + "description TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "status VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
                    + "scoring_config TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "td_list TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "PRIMARY KEY (id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin",
            "CREATE TABLE IF NOT EXISTS lr_leg ("
                    + "id INT(11) NOT NULL AUTO_INCREMENT,"
                    + "event_id INT(11) NOT NULL,"
                    + "leg_order INT(11) NOT NULL,"
                    + "format_code VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
                    + "game_setup TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "window_start DECIMAL(20,0) NOT NULL,"
                    + "window_end DECIMAL(20,0) NOT NULL,"
                    + "PRIMARY KEY (id),"
                    + "INDEX lr_leg_event (event_id, leg_order)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin",
            "CREATE TABLE IF NOT EXISTS lr_participant ("
                    + "id INT(11) NOT NULL AUTO_INCREMENT,"
                    + "event_id INT(11) NOT NULL,"
                    + "player_id INT(11) NULL,"
                    + "label VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "status VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
                    + "tier VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "joined_at DECIMAL(20,0) NOT NULL,"
                    + "withdrawn_at DECIMAL(20,0) NULL,"
                    + "notes VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "PRIMARY KEY (id),"
                    + "UNIQUE KEY lr_participant_once (event_id, player_id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin",
            "CREATE TABLE IF NOT EXISTS lr_format_entry ("
                    + "id INT(11) NOT NULL AUTO_INCREMENT,"
                    + "event_id INT(11) NOT NULL,"
                    + "leg_id INT(11) NOT NULL,"
                    + "player_id INT(11) NOT NULL,"
                    + "status VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
                    + "PRIMARY KEY (id),"
                    + "UNIQUE KEY lr_format_entry_once (leg_id, player_id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin",
            "CREATE TABLE IF NOT EXISTS lr_pairing ("
                    + "id INT(11) NOT NULL AUTO_INCREMENT,"
                    + "event_id INT(11) NOT NULL,"
                    + "leg_id INT(11) NOT NULL,"
                    + "player_a INT(11) NOT NULL,"
                    + "player_b INT(11) NOT NULL,"
                    + "window_start DECIMAL(20,0) NOT NULL,"
                    + "window_end DECIMAL(20,0) NOT NULL,"
                    + "state VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
                    + "game_id VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "winner_id INT(11) NULL,"
                    + "recorded_by VARCHAR(8) CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "reason VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "light_player_id INT(11) NULL,"
                    + "PRIMARY KEY (id),"
                    + "INDEX lr_pairing_event (event_id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin",
            "CREATE TABLE IF NOT EXISTS lr_audit ("
                    + "id INT(11) NOT NULL AUTO_INCREMENT,"
                    + "event_id INT(11) NOT NULL,"
                    + "actor VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
                    + "at_time DECIMAL(20,0) NOT NULL,"
                    + "action VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
                    + "before_json TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "after_json TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,"
                    + "PRIMARY KEY (id),"
                    + "INDEX lr_audit_event (event_id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin",
            "CREATE TABLE IF NOT EXISTS lr_token ("
                    + "id INT(11) NOT NULL AUTO_INCREMENT,"
                    + "event_id INT(11) NOT NULL,"
                    + "seat_id INT(11) NOT NULL,"
                    + "pairing_id INT(11) NOT NULL,"
                    + "at_time DECIMAL(20,0) NOT NULL,"
                    + "actor VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
                    + "PRIMARY KEY (id),"
                    + "INDEX lr_token_event (event_id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin",
            "CREATE TABLE IF NOT EXISTS lr_notice_seen ("
                    + "player_id INT(11) NOT NULL,"
                    + "seen_at DECIMAL(20,0) NOT NULL,"
                    + "PRIMARY KEY (player_id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin"
    };

    private final DbAccess dbAccess;
    private volatile boolean tablesReady;

    public DbLongRunningEventRepository(DbAccess dbAccess) {
        this.dbAccess = dbAccess;
    }

    @Override
    public int insertEvent(LongRunningEvent event) {
        return insert("INSERT INTO lr_event (name, description, status, scoring_config, td_list) VALUES (?,?,?,?,?)",
                statement -> {
                    statement.setString(1, event.name());
                    statement.setString(2, event.description());
                    statement.setString(3, event.status().name());
                    statement.setString(4, event.scoringConfig());
                    statement.setString(5, event.tdList());
                });
    }

    @Override
    public void updateEvent(LongRunningEvent event) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE lr_event SET name=?, description=?, status=?, scoring_config=?, td_list=? WHERE id=?")) {
                statement.setString(1, event.name());
                statement.setString(2, event.description());
                statement.setString(3, event.status().name());
                statement.setString(4, event.scoringConfig());
                statement.setString(5, event.tdList());
                statement.setInt(6, event.id());
                statement.executeUpdate();
                return null;
            }
        });
    }

    @Override
    public List<LongRunningEvent> listEvents() {
        return query("SELECT id, name, description, status, scoring_config, td_list FROM lr_event ORDER BY id",
                statement -> { },
                results -> new LongRunningEvent(
                        results.getInt("id"),
                        results.getString("name"),
                        results.getString("description"),
                        EventStatus.valueOf(results.getString("status")),
                        results.getString("scoring_config"),
                        results.getString("td_list")));
    }

    @Override
    public int insertLeg(EventLeg leg) {
        return insert("INSERT INTO lr_leg (event_id, leg_order, format_code, game_setup, window_start, window_end) VALUES (?,?,?,?,?,?)",
                statement -> {
                    statement.setInt(1, leg.eventId());
                    statement.setInt(2, leg.order());
                    statement.setString(3, leg.formatCode());
                    statement.setString(4, leg.gameSetup());
                    statement.setLong(5, leg.windowStart());
                    statement.setLong(6, leg.windowEnd());
                });
    }

    @Override
    public List<EventLeg> listLegs(int eventId) {
        return query("SELECT id, event_id, leg_order, format_code, game_setup, window_start, window_end FROM lr_leg WHERE event_id=? ORDER BY leg_order, id",
                statement -> statement.setInt(1, eventId),
                results -> new EventLeg(
                        results.getInt("id"), results.getInt("event_id"), results.getInt("leg_order"),
                        results.getString("format_code"), results.getString("game_setup"),
                        results.getLong("window_start"), results.getLong("window_end")));
    }

    @Override
    public void updateLeg(EventLeg leg) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE lr_leg SET leg_order=?, format_code=?, game_setup=?, window_start=?, window_end=? WHERE id=?")) {
                statement.setInt(1, leg.order());
                statement.setString(2, leg.formatCode());
                statement.setString(3, leg.gameSetup());
                statement.setLong(4, leg.windowStart());
                statement.setLong(5, leg.windowEnd());
                statement.setInt(6, leg.id());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public int insertParticipant(EventParticipant participant) {
        return insert("INSERT INTO lr_participant (event_id, player_id, label, status, tier, joined_at, withdrawn_at, notes) VALUES (?,?,?,?,?,?,?,?)",
                statement -> {
                    statement.setInt(1, participant.eventId());
                    if (participant.playerId() == null)
                        statement.setNull(2, java.sql.Types.INTEGER);
                    else
                        statement.setInt(2, participant.playerId());
                    statement.setString(3, participant.label());
                    statement.setString(4, participant.status().name());
                    statement.setString(5, participant.tier());
                    statement.setLong(6, participant.joinedAt());
                    if (participant.withdrawnAt() == null)
                        statement.setNull(7, java.sql.Types.BIGINT);
                    else
                        statement.setLong(7, participant.withdrawnAt());
                    statement.setString(8, participant.notes());
                });
    }

    @Override
    public List<EventParticipant> listParticipants(int eventId) {
        return query("SELECT id, event_id, player_id, label, status, tier, joined_at, withdrawn_at, notes FROM lr_participant WHERE event_id=? ORDER BY id",
                statement -> statement.setInt(1, eventId),
                results -> {
                    int account = results.getInt("player_id");
                    Integer playerId = results.wasNull() ? null : account;
                    long withdrawn = results.getLong("withdrawn_at");
                    Long withdrawnAt = results.wasNull() ? null : withdrawn;
                    return new EventParticipant(
                            results.getInt("id"), results.getInt("event_id"), playerId, results.getString("label"),
                            ParticipantStatus.valueOf(results.getString("status")),
                            results.getString("tier"), results.getLong("joined_at"), withdrawnAt, results.getString("notes"));
                });
    }

    @Override
    public void updateParticipant(EventParticipant participant) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE lr_participant SET player_id=?, label=?, status=?, tier=?, withdrawn_at=?, notes=? WHERE id=?")) {
                if (participant.playerId() == null)
                    statement.setNull(1, java.sql.Types.INTEGER);
                else
                    statement.setInt(1, participant.playerId());
                statement.setString(2, participant.label());
                statement.setString(3, participant.status().name());
                statement.setString(4, participant.tier());
                if (participant.withdrawnAt() == null)
                    statement.setNull(5, java.sql.Types.DECIMAL);
                else
                    statement.setLong(5, participant.withdrawnAt());
                statement.setString(6, participant.notes());
                statement.setInt(7, participant.id());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public int insertEntry(FormatEntry entry) {
        return insert("INSERT INTO lr_format_entry (event_id, leg_id, player_id, status) VALUES (?,?,?,?)",
                statement -> {
                    statement.setInt(1, entry.eventId());
                    statement.setInt(2, entry.legId());
                    statement.setInt(3, entry.playerId());
                    statement.setString(4, entry.status().name());
                });
    }

    @Override
    public void updateEntry(FormatEntry entry) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE lr_format_entry SET status=? WHERE id=?")) {
                statement.setString(1, entry.status().name());
                statement.setInt(2, entry.id());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public List<FormatEntry> listEntries(int eventId) {
        return query("SELECT id, event_id, leg_id, player_id, status FROM lr_format_entry WHERE event_id=? ORDER BY id",
                statement -> statement.setInt(1, eventId),
                results -> new FormatEntry(
                        results.getInt("id"), results.getInt("event_id"), results.getInt("leg_id"),
                        results.getInt("player_id"), ParticipantStatus.valueOf(results.getString("status"))));
    }

    @Override
    public int insertPairing(EventPairing pairing) {
        return insert("INSERT INTO lr_pairing (event_id, leg_id, player_a, player_b, window_start, window_end, state, game_id, winner_id, recorded_by, reason, light_player_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)",
                statement -> bindPairing(statement, pairing));
    }

    @Override
    public void updatePairing(EventPairing pairing) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE lr_pairing SET event_id=?, leg_id=?, player_a=?, player_b=?, window_start=?, window_end=?, state=?, game_id=?, winner_id=?, recorded_by=?, reason=?, light_player_id=? WHERE id=?")) {
                bindPairing(statement, pairing);
                statement.setInt(13, pairing.id());
                statement.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public List<EventPairing> listPairings(int eventId) {
        return query("SELECT id, event_id, leg_id, player_a, player_b, window_start, window_end, state, game_id, winner_id, recorded_by, reason, light_player_id FROM lr_pairing WHERE event_id=? ORDER BY id",
                statement -> statement.setInt(1, eventId),
                this::readPairing);
    }

    @Override
    public int insertAudit(EventAudit audit) {
        return insert("INSERT INTO lr_audit (event_id, actor, at_time, action, before_json, after_json, seat_id, note, pairing_id) VALUES (?,?,?,?,?,?,?,?,?)",
                statement -> {
                    statement.setInt(1, audit.eventId());
                    statement.setString(2, audit.actor());
                    statement.setLong(3, audit.at());
                    statement.setString(4, audit.action());
                    statement.setString(5, audit.beforeJson());
                    statement.setString(6, audit.afterJson());
                    if (audit.seatId() == null)
                        statement.setNull(7, java.sql.Types.INTEGER);
                    else
                        statement.setInt(7, audit.seatId());
                    statement.setString(8, audit.note());
                    if (audit.pairingId() == null)
                        statement.setNull(9, java.sql.Types.INTEGER);
                    else
                        statement.setInt(9, audit.pairingId());
                });
    }

    @Override
    public List<EventAudit> listAudit(int eventId) {
        return query("SELECT id, event_id, actor, at_time, action, before_json, after_json, seat_id, note, pairing_id FROM lr_audit WHERE event_id=? ORDER BY id",
                statement -> statement.setInt(1, eventId),
                results -> {
                    int seat = results.getInt("seat_id");
                    Integer seatId = results.wasNull() ? null : seat;
                    int pairing = results.getInt("pairing_id");
                    Integer pairingId = results.wasNull() ? null : pairing;
                    return new EventAudit(
                            results.getInt("id"), results.getInt("event_id"), results.getString("actor"),
                            results.getLong("at_time"), results.getString("action"),
                            results.getString("before_json"), results.getString("after_json"),
                            seatId, results.getString("note"), pairingId);
                });
    }

    @Override
    public int insertToken(ExtensionToken token) {
        return insert("INSERT INTO lr_token (event_id, seat_id, pairing_id, at_time, actor) VALUES (?,?,?,?,?)",
                statement -> {
                    statement.setInt(1, token.eventId());
                    statement.setInt(2, token.seatId());
                    statement.setInt(3, token.pairingId());
                    statement.setLong(4, token.at());
                    statement.setString(5, token.actor());
                });
    }

    @Override
    public List<ExtensionToken> listTokens(int eventId) {
        return query("SELECT id, event_id, seat_id, pairing_id, at_time, actor FROM lr_token WHERE event_id=? ORDER BY id",
                statement -> statement.setInt(1, eventId),
                results -> new ExtensionToken(
                        results.getInt("id"), results.getInt("event_id"), results.getInt("seat_id"),
                        results.getInt("pairing_id"), results.getLong("at_time"), results.getString("actor")));
    }

    @Override
    public long noticesSeen(int accountId) {
        List<Long> rows = query("SELECT seen_at FROM lr_notice_seen WHERE player_id=?",
                statement -> statement.setInt(1, accountId), results -> results.getLong("seen_at"));
        return rows.isEmpty() ? 0L : rows.get(0);
    }

    @Override
    public void markNoticesSeen(int accountId, long at) {
        withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO lr_notice_seen (player_id, seen_at) VALUES (?,?) ON DUPLICATE KEY UPDATE seen_at=VALUES(seen_at)")) {
                statement.setInt(1, accountId);
                statement.setLong(2, at);
                statement.executeUpdate();
                return null;
            }
        });
    }

    private EventPairing readPairing(ResultSet results) throws SQLException {
        int winner = results.getInt("winner_id");
        Integer winnerId = results.wasNull() ? null : winner;
        String recorded = results.getString("recorded_by");
        return new EventPairing(
                results.getInt("id"), results.getInt("event_id"), results.getInt("leg_id"),
                results.getInt("player_a"), results.getInt("player_b"),
                results.getLong("window_start"), results.getLong("window_end"),
                PairingState.valueOf(results.getString("state")),
                results.getString("game_id"), winnerId,
                recorded == null ? null : RecordedBy.valueOf(recorded),
                results.getString("reason"),
                lightId(results));
    }

    private static Integer lightId(ResultSet results) throws SQLException {
        int light = results.getInt("light_player_id");
        return results.wasNull() ? null : light;
    }

    private static void bindPairing(PreparedStatement statement, EventPairing pairing) throws SQLException {
        statement.setInt(1, pairing.eventId());
        statement.setInt(2, pairing.legId());
        statement.setInt(3, pairing.playerA());
        statement.setInt(4, pairing.playerB());
        statement.setLong(5, pairing.windowStart());
        statement.setLong(6, pairing.windowEnd());
        statement.setString(7, pairing.state().name());
        statement.setString(8, pairing.gameId());
        if (pairing.winnerId() == null)
            statement.setNull(9, java.sql.Types.INTEGER);
        else
            statement.setInt(9, pairing.winnerId());
        if (pairing.recordedBy() == null)
            statement.setNull(10, java.sql.Types.VARCHAR);
        else
            statement.setString(10, pairing.recordedBy().name());
        statement.setString(11, pairing.reason());
        if (pairing.lightPlayerId() == null)
            statement.setNull(12, java.sql.Types.INTEGER);
        else
            statement.setInt(12, pairing.lightPlayerId());
    }

    private int insert(String sql, Binder binder) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                binder.bind(statement);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next())
                        throw new SQLException("No generated key");
                    return keys.getInt(1);
                }
            }
        });
    }

    private <T> List<T> query(String sql, Binder binder, RowReader<T> reader) {
        return withConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                binder.bind(statement);
                try (ResultSet results = statement.executeQuery()) {
                    List<T> rows = new ArrayList<>();
                    while (results.next())
                        rows.add(reader.read(results));
                    return rows;
                }
            }
        });
    }

    private <T> T withConnection(ConnectionWork<T> work) {
        try (Connection connection = dbAccess.getDataSource().getConnection()) {
            ensureTables(connection);
            return work.run(connection);
        } catch (SQLException e) {
            throw new RuntimeException("Long-running event store failed", e);
        }
    }

    private void ensureTables(Connection connection) throws SQLException {
        if (tablesReady)
            return;
        synchronized (this) {
            if (tablesReady)
                return;
            try (Statement statement = connection.createStatement()) {
                for (String sql : CREATE)
                    statement.execute(sql);
                for (String sql : ALTER) {
                    try {
                        statement.execute(sql);
                    } catch (SQLException already) {
                        if (already.getErrorCode() != 1060)
                            throw already;
                    }
                }
            }
            tablesReady = true;
        }
    }

    @FunctionalInterface
    private interface Binder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    @FunctionalInterface
    private interface RowReader<T> {
        T read(ResultSet results) throws SQLException;
    }

    @FunctionalInterface
    private interface ConnectionWork<T> {
        T run(Connection connection) throws SQLException;
    }
}
