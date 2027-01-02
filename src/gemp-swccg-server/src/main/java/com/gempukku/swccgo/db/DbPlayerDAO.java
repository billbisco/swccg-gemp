package com.gempukku.swccgo.db;

import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.security.PasswordHasher;
import com.gempukku.swccgo.security.PasswordSettings;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/**
 * A player database access object that accesses the database.
 */
public class DbPlayerDAO implements PlayerDAO {
    private final String _selectPlayer = "select id, name, password, type, last_login_reward, banned_until, create_ip, last_ip from player";
    private final String _notDeactivated = " and not type like '%" + Player.Type.DEACTIVATED + "%'";
    /** Stored in place of a hash while an account waits for a reset code. Never matches any password. */
    public static final String RESET_MARKER = "!reset";
    private DbAccess _dbAccess;
    private final PasswordHasher _passwordHasher;

    /**
     * Creates a player data access object that access the database.
     * @param dbAccess the database access
     */
    public DbPlayerDAO(DbAccess dbAccess) {
        this(dbAccess, new PasswordHasher(PasswordSettings.iterations()));
    }

    public DbPlayerDAO(DbAccess dbAccess, PasswordHasher passwordHasher) {
        _dbAccess = dbAccess;
        _passwordHasher = passwordHasher;
    }

    @Override
    public Player getPlayer(int id) {
        try {
            return getPlayerFromDBById(id);
        } catch (SQLException exp) {
            throw new RuntimeException("Error while retrieving player", exp);
        }
    }

    @Override
    public Player getPlayer(String playerName) {
        return getPlayer(playerName, false);
    }

    @Override
    public Player getPlayer(String playerName, boolean includeDeactivated) {
        try {
            return getPlayerFromDBByName(playerName, includeDeactivated);
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get player from DB", exp);
        }
    }

    @Override
    public synchronized boolean registerPlayer(String playerName, String password, String remoteAddr) throws SQLException, LoginInvalidException, RegisterNotAllowedException {
        // Accounts in the reset state are no longer re-claimed here. That old path let anyone who knew
        // the name set a new password; a reset is now finished only with a one-time code (AuthService).
        if (!validateNewUser(playerName)) {
            return false;
        }

        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "INSERT INTO player (name, password, type, create_ip) VALUES (?, ?, ?, ?)")) {
                statement.setString(1, playerName);
                statement.setString(2, _passwordHasher.hash(password));
                statement.setString(3, Player.Type.UNBANNED.getValue());
                statement.setString(4, remoteAddr);
                statement.execute();
                return true;
            }
        }
    }

    @Override
    public Player findPlayerForLogin(String login) throws SQLException {
        if (login == null || login.isEmpty() || login.length() > 64)
            return null;
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    _selectPlayer + " WHERE LOWER(name)=LOWER(?) LIMIT 10")) {
                statement.setString(1, login);
                try (ResultSet rs = statement.executeQuery()) {
                    List<Player> matches = new ArrayList<>();
                    while (rs.next()) {
                        matches.add(getPlayerFromResultSet(rs));
                    }
                    for (Player match : matches) {
                        if (match.getName().equals(login))
                            return match;
                    }
                    return matches.size() == 1 ? matches.get(0) : null;
                }
            }
        }
    }

    @Override
    public boolean updatePasswordHash(int playerId, String expectedCurrentHash, String newHash) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "UPDATE player SET password=? WHERE id=? AND password=?")) {
                statement.setString(1, newHash);
                statement.setInt(2, playerId);
                statement.setString(3, expectedCurrentHash);
                return statement.executeUpdate() == 1;
            }
        }
    }

    @Override
    public java.util.Map<Integer, String> getLegacyPasswordHashes() throws SQLException {
        java.util.Map<Integer, String> result = new java.util.LinkedHashMap<>();
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "SELECT id, password FROM player WHERE CHAR_LENGTH(password)=64 AND password REGEXP '^[0-9a-f]{64}$'")) {
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next())
                        result.put(rs.getInt(1), rs.getString(2));
                }
            }
        }
        return result;
    }

    @Override
    public int countPlayersCreatedFromIpSince(String ip, long sinceMillis) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "SELECT COUNT(*) FROM player WHERE create_ip=? AND account_creation_date >= NOW() - INTERVAL ? SECOND")) {
                // Window computed by the DB against its own NOW(), so DB/JVM time zones cannot skew it.
                statement.setString(1, ip);
                statement.setLong(2, Math.max(0, (System.currentTimeMillis() - sinceMillis) / 1000));
                try (ResultSet rs = statement.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        }
    }

    @Override
    public void storePasswordResetCode(int playerId, String codeHash, long expiresAt, String createdBy) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "REPLACE INTO player_password_reset (player_id, code_hash, expires_at, created_by, created_at) VALUES (?, ?, ?, ?, ?)")) {
                statement.setInt(1, playerId);
                statement.setString(2, codeHash);
                statement.setLong(3, expiresAt);
                statement.setString(4, createdBy);
                statement.setLong(5, System.currentTimeMillis());
                statement.executeUpdate();
            }
        }
    }

    @Override
    public PasswordResetCode getPasswordResetCode(int playerId) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "SELECT code_hash, expires_at FROM player_password_reset WHERE player_id=?")) {
                statement.setInt(1, playerId);
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next())
                        return new PasswordResetCode(playerId, rs.getString(1), rs.getLong(2));
                    return null;
                }
            }
        }
    }

    @Override
    public void deletePasswordResetCode(int playerId) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "DELETE FROM player_password_reset WHERE player_id=?")) {
                statement.setInt(1, playerId);
                statement.executeUpdate();
            }
        }
    }

    @Override
    public synchronized boolean updateLastLoginIp(String playerName, String remoteAddr) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement("update player set last_ip=? where name=?")) {
                statement.setString(1, remoteAddr);
                statement.setString(2, playerName);
                return (statement.executeUpdate() == 1);
            }
        }
    }

    @Override
    public synchronized boolean claimFirstPlaySession(String playerName, String remoteAddr, int maxAgeSeconds) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement("update player set last_ip=? where name=? and last_ip is null"
                    + " and account_creation_date >= NOW() - INTERVAL ? SECOND")) {
                statement.setString(1, remoteAddr);
                statement.setString(2, playerName);
                statement.setInt(3, maxAgeSeconds);
                return (statement.executeUpdate() == 1);
            }
        }
    }

    @Override
    public synchronized boolean updateLastReward(Player player, Integer previousReward, int currentReward) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "update player set last_login_reward=? where id=?" + (previousReward != null ? " and last_login_reward=?" : ""))) {
                statement.setInt(1, currentReward);
                statement.setInt(2, player.getId());
                if (previousReward != null) {
                    statement.setInt(3, previousReward);
                }
                if (statement.executeUpdate() == 1) {
                    player.setLastLoginReward(currentReward);
                    return true;
                }
                return false;
            }
        }
    }

    @Override
    public synchronized boolean resetUserPassword(String playerName) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement("UPDATE player SET password=? WHERE name=?")) {
                statement.setString(1, RESET_MARKER);
                statement.setString(2, playerName);
                return statement.executeUpdate() == 1;
            }
        }
    }


    @Override
    public synchronized boolean setPlayerFlag(String playerName, Player.Type flag, boolean status) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            final Player player = getPlayerFromDBByName(playerName, true);
            if (player == null) {
                return false;
            }

            // Add/remove type
            List<Player.Type> types = Player.Type.getTypes(player.getType());
            if (status) {
                if (!types.contains(flag)) {
                    types.add(flag);
                }
            } else {
                types.remove(flag);
            }

            try (PreparedStatement statement = conn.prepareStatement("UPDATE player SET type=? WHERE id=?")) {
                statement.setString(1, Player.Type.getTypeString(types));
                statement.setInt(2, player.getId());
                return statement.executeUpdate() == 1;
            }
        }
    }

    @Override
    public List<String> findPlayerNamesByPrefix(String prefix, int limit) {
        if (prefix == null || prefix.isEmpty() || limit <= 0) {
            return Collections.emptyList();
        }
        String escaped = prefix.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "select name from player where name like ? escape '!' " + _notDeactivated
                            + " order by name limit ?")) {
                statement.setString(1, escaped);
                statement.setInt(2, limit);
                try (ResultSet rs = statement.executeQuery()) {
                    List<String> names = new LinkedList<>();
                    while (rs.next()) {
                        names.add(rs.getString(1));
                    }
                    return names;
                }
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to search players by prefix", exp);
        }
    }

    @Override
    public List<Player> findPlayersWithFlag(Player.Type flag) {
        try {
            List<Player> players = new LinkedList<Player>();
            try (Connection conn = _dbAccess.getDataSource().getConnection()) {
                try (PreparedStatement statement = conn.prepareStatement(
                        _selectPlayer + " WHERE type LIKE '%" + flag + "%'" )) {
                    try (ResultSet rs = statement.executeQuery()) {
                        while (rs.next()) {
                            players.add(getPlayerFromResultSet(rs));
                        }
                        return players;
                    }
                }
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Error while retrieving players with flag " + flag, exp);
        }
    }

    @Override
    public boolean banPlayerPermanently(String playerName) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            final Player player = getPlayerFromDBByName(playerName, true);
            if (player == null) {
                return false;
            }

            // Remove unbanned type (and set banned_until to null)
            List<Player.Type> types = Player.Type.getTypes(player.getType());
            types.remove(Player.Type.UNBANNED);

            try (PreparedStatement statement = conn.prepareStatement(
                    "update player set type=?, banned_until=null where id=?")) {
                statement.setString(1, Player.Type.getTypeString(types));
                statement.setInt(2, player.getId());
                return statement.executeUpdate() == 1;
            }
        }
    }

    @Override
    public boolean banPlayerTemporarily(String playerName, long dateTo) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            final Player player = getPlayerFromDBByName(playerName, true);
            if (player == null) {
                return false;
            }

            // Remove unbanned type (and set banned_until to specified date)
            List<Player.Type> types = Player.Type.getTypes(player.getType());
            types.remove(Player.Type.UNBANNED);

            try (PreparedStatement statement = conn.prepareStatement(
                    "update player set type=?, banned_until=? where id=?")) {
                statement.setString(1, Player.Type.getTypeString(types));
                statement.setLong(2, dateTo);
                statement.setInt(3, player.getId());
                return statement.executeUpdate() == 1;
            }
        }
    }

    @Override
    public boolean unBanPlayer(String playerName) throws SQLException {
        Connection conn = _dbAccess.getDataSource().getConnection();
        try {
            final Player player = getPlayerFromDBByName(playerName, true);
            if (player == null) {
                return false;
            }

            // Add unbanned type (and set banned_until to null)
            List<Player.Type> types = Player.Type.getTypes(player.getType());
            types.add(Player.Type.UNBANNED);

            try (PreparedStatement statement = conn.prepareStatement(
                    "update player set type=?, banned_until=null where id=?")) {
                statement.setString(1, Player.Type.getTypeString(types));
                statement.setInt(2, player.getId());
                return statement.executeUpdate() == 1;
            }
        } finally {
            conn.close();
        }
    }

    @Override
    public List<Player> findSimilarAccounts(String playerName) {
        try {
            Player player = getPlayerFromDBByName(playerName, true);
            if (player == null) {
                return Collections.emptyList();
            }
            Set<Player> players = new HashSet<>();
            players.add(player);
            int prevCount = 0;
            int curCount = players.size();
            while (curCount > prevCount) {
                players.addAll(findSimilarAccountsInner(players));
                prevCount = curCount;
                curCount = players.size();
            }
            return Collections.unmodifiableList(new LinkedList<>(players));
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to find similar accounts from DB", exp);
        }
    }

    /**
     * Find all accounts that share various factors with the given player.  Looks for matching
     * creation/login IP addresses.
     * This is intended to be used progressively, so that the return value is fed back into the function until no further
     * accounts are found.  This is to find similar accounts, and accounts similar to those accounts, and so on until
     * no further suspicious activity is found.
     * This was temporarily (for five years) kneecapped due to IP addresses not being forwarded properly, meaning that
     * the server's IP was used instead of the user's IP.
     * This has likely poisoned the player db to the point that automatic signup prevention probably cannot be used with
     * this function. See: https://github.com/PlayersCommittee/gemp-swccg/pull/87
     * @param players the player accounts to compare against the existing player base
     * @return the similar player accounts found
     */
    private Set<Player> findSimilarAccountsInner(Set<Player> players) throws SQLException {
        Set<Player> similarPlayers = new HashSet<>(players);
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            Set<String> ipAddresses = new HashSet<>();

            // Determine IP addresses to compare
            for (Player player : players) {
                if (player.getCreateIp() != null) {
                    ipAddresses.add(player.getCreateIp());
                }
                if (player.getLastIp() != null) {
                    ipAddresses.add(player.getLastIp());
                }
            }
            if (ipAddresses.isEmpty()) {
                return similarPlayers;
            }

            // Bind every IP as a parameter. These values came from request headers in the past, so they
            // must never be spliced into the SQL text. (Password matching was dropped: salted hashes
            // never match across accounts, and comparing legacy hashes only leaks password reuse.)
            List<String> ips = new ArrayList<>(ipAddresses);
            String placeholders = String.join(", ", Collections.nCopies(ips.size(), "?"));
            String sql = _selectPlayer + " WHERE create_ip IN (" + placeholders + ") OR last_ip IN (" + placeholders + ")"
                    + " LIMIT 200";

            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                int idx = 1;
                for (int pass = 0; pass < 2; pass++) {
                    for (String ip : ips) {
                        statement.setString(idx++, ip);
                    }
                }
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        similarPlayers.add(getPlayerFromResultSet(rs));
                    }
                    return similarPlayers;
                }
            }
        }
    }

    /**
     * Generate a player from the result set.
     * @param rs the result set.
     * @return the player
     * @throws SQLException an SQL exception
     */
    private Player getPlayerFromResultSet(ResultSet rs) throws SQLException {
        int id = rs.getInt(1);
        String name = rs.getString(2);
        String password = rs.getString(3);
        String type = rs.getString(4);
        Integer lastLoginReward = rs.getInt(5);
        if (rs.wasNull())
            lastLoginReward = null;
        Long bannedUntilLong = rs.getLong(6);
        if (rs.wasNull())
            bannedUntilLong = null;

        Date bannedUntil = null;
        if (bannedUntilLong != null)
            bannedUntil = new Date(bannedUntilLong);
        String createIp = rs.getString(7);
        String lastIp = rs.getString(8);

        return new Player(id, name, password, type, lastLoginReward, bannedUntil, createIp, lastIp);
    }

    /**
     * Checks to see if the requested username is a valid new player name.
     * @param playerName the player name
     * @return true if valid, otherwise false
     * @throws SQLException an SQL exception
     * @throws LoginInvalidException an invalid login exception
     */
    private boolean validateNewUser(String playerName) throws SQLException, LoginInvalidException, RegisterNotAllowedException {
        // The site's name rule (1-32 characters, spaces allowed; ticket 249, t122u).
        if (!com.gempukku.swccgo.service.PlayerNames.isWellFormed(playerName)) {
            throw new LoginInvalidException();
        }
        // Reserved prefixes, bots, and the guest seat names in both spellings.
        if (com.gempukku.swccgo.service.PlayerNames.isReserved(playerName)) {
            return false;
        }

        // Names are unique ignoring case, so "Bill" cannot be registered next to "bill".
        if (isNameTakenIgnoringCase(playerName))
            throw new LoginInvalidException();

        //Deactivating the automatic rejection.  Practically everyone has the same server IP as their origin, so
        // this comparison doesn't work.

//        int tickMarks = 0;
//        for (Player similarPlayer : findSimilarAccounts(playerName)) {
//            if (similarPlayer.getId() != 0) {
//                if (!similarPlayer.hasType(Player.Type.UNBANNED) && similarPlayer.getBannedUntil() == null){
//                    tickMarks+=10;
//                }
//                else {
//                    tickMarks++;
//                }
//            }
//        }

//        if (tickMarks >= 10) {
//            throw new RegisterNotAllowedException();
//        }
        return true;
    }

    private boolean isNameTakenIgnoringCase(String playerName) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    "select 1 from player where LOWER(name)=LOWER(?) limit 1")) {
                statement.setString(1, playerName);
                try (ResultSet rs = statement.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    /**
     * Gets the player from the database by ID.
     * @param id the ID
     * @return the player, or null if no player found
     * @throws SQLException an SQL exception
     */
    @Override
    public Player getPlayerIncludingDeactivated(int id) {
        try (Connection conn = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = conn.prepareStatement(_selectPlayer + " where id=?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? getPlayerFromResultSet(rs) : null;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Error while retrieving player", exp);
        }
    }

    private Player getPlayerFromDBById(int id) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(_selectPlayer + " where id=?" + _notDeactivated)) {
                statement.setInt(1, id);
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        return getPlayerFromResultSet(rs);
                    } else {
                        return null;
                    }
                }
            }
        }
    }

    /**
     * Gets the player from the database by name.
     * @param playerName the player name
     * @param includeDeactivated true to include deactivated, otherwise false
     * @return the player, or null if no player found
     * @throws SQLException an SQL exception
     */
    private Player getPlayerFromDBByName(String playerName, boolean includeDeactivated) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            try (PreparedStatement statement = conn.prepareStatement(
                    _selectPlayer + " where name=?" + (!includeDeactivated ? _notDeactivated : ""))) {
                statement.setString(1, playerName);
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        return getPlayerFromResultSet(rs);
                    } else {
                        return null;
                    }
                }
            }
        }
    }

    /** Tables whose name column holds the player's current name; game_history is left as it was at the table. */
    /** Lines in other players' credit histories that name this player: "Game with Rey", "Gift from Rey: ...", "Gift to Rey: ...". */
    private static void renameInCreditHistories(Connection conn, String oldName, String newName) throws SQLException {
        exec(conn, "UPDATE transfer SET reason=? WHERE reason=?", "Game with " + newName, "Game with " + oldName);
        for (String gift : new String[]{"Gift from ", "Gift to "}) {
            String old = gift + oldName + ": ";
            exec(conn, "UPDATE transfer SET reason=CONCAT(?, SUBSTRING(reason, ?)) WHERE LEFT(reason, ?)=?", gift + newName + ": ", old.length() + 1, old.length(), old);
        }
    }

    static final String[][] RENAME_COLUMNS = {
            {"league_participation", "player_name"},
            {"league_match", "winner"}, {"league_match", "loser"},
            {"tournament_player", "player"},
            {"tournament_match", "player_one"}, {"tournament_match", "player_two"}, {"tournament_match", "winner"},
            {"transfer", "player"},
            {"game_save", "owner"}
    };

    @Override
    public synchronized String renamePlayer(int playerId, String newName) throws SQLException {
        if (!com.gempukku.swccgo.service.PlayerNames.isAllowedNewName(newName))
            return "name_invalid";
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String oldName;
                try (PreparedStatement statement = conn.prepareStatement("SELECT name FROM player WHERE id=? FOR UPDATE")) {
                    statement.setInt(1, playerId);
                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "not_found";
                        }
                        oldName = rs.getString(1);
                    }
                }
                if (oldName.equals(newName)) {
                    conn.rollback();
                    return null;
                }
                try (PreparedStatement statement = conn.prepareStatement(
                        "SELECT 1 FROM player WHERE LOWER(name)=LOWER(?) AND id<>? LIMIT 1")) {
                    statement.setString(1, newName);
                    statement.setInt(2, playerId);
                    try (ResultSet rs = statement.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            return "name_taken";
                        }
                    }
                }
                try (PreparedStatement statement = conn.prepareStatement("UPDATE player SET name=? WHERE id=?")) {
                    statement.setString(1, newName);
                    statement.setInt(2, playerId);
                    statement.executeUpdate();
                }
                for (String[] tc : RENAME_COLUMNS) {
                    try (PreparedStatement statement = conn.prepareStatement(
                            "UPDATE " + tc[0] + " SET " + tc[1] + "=? WHERE " + tc[1] + "=?")) {
                        statement.setString(1, newName);
                        statement.setString(2, oldName);
                        statement.executeUpdate();
                    }
                }
                com.gempukku.swccgo.decks.DbDeckCatalogDAO.renamed(conn, oldName, newName);
                renameInCreditHistories(conn, oldName, newName);
                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    /** Name-as-text columns that show the placeholder after a close (#524), besides RENAME_COLUMNS. */
    static final String[][] ERASE_ID_COLUMNS = {
            {"game_history", "winner", "winner_id"}, {"game_history", "loser", "loser_id"}
    };

    /** A game counts as League or Tournament when it has a league type or a non-casual event name. */
    static final String COMPETITIVE = "(league_type<>'' OR (tournament IS NOT NULL AND tournament<>'' AND tournament NOT LIKE 'Casual%'))";

    @Override
    public synchronized String erasePlayer(int playerId, String placeholder) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String oldName;
                try (PreparedStatement st = conn.prepareStatement("SELECT name FROM player WHERE id=? FOR UPDATE")) {
                    st.setInt(1, playerId);
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "not_found";
                        }
                        oldName = rs.getString(1);
                    }
                }
                try (PreparedStatement st = conn.prepareStatement("SELECT 1 FROM player WHERE LOWER(name)=LOWER(?) AND id<>? LIMIT 1")) {
                    st.setString(1, placeholder);
                    st.setInt(2, playerId);
                    try (ResultSet rs = st.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            return "name_taken";
                        }
                    }
                }
                DbDeckExtrasDAO.erase(conn, playerId);
                // Decks: keep the ones used in a League or Tournament game (locked league decks, tournament
                // entries, or the deck name of a competitive game in the history); delete the rest.
                exec(conn, "DELETE FROM deck WHERE player_id=? AND name NOT IN ("
                        + " SELECT locked_ls_deck_name FROM league_participation WHERE player_name IN (?,?) AND locked_ls_deck_name IS NOT NULL"
                        + " UNION SELECT locked_ds_deck_name FROM league_participation WHERE player_name IN (?,?) AND locked_ds_deck_name IS NOT NULL"
                        + " UNION SELECT deck_name FROM tournament_player WHERE player IN (?,?) AND deck_name IS NOT NULL"
                        + " UNION SELECT winner_deck_name FROM game_history WHERE winner_id=? AND winner_deck_name IS NOT NULL AND " + COMPETITIVE
                        + " UNION SELECT loser_deck_name FROM game_history WHERE loser_id=? AND loser_deck_name IS NOT NULL AND " + COMPETITIVE + ")",
                        playerId, oldName, placeholder, oldName, placeholder, oldName, placeholder, playerId, playerId);
                exec(conn, "DELETE FROM collection WHERE player_id=?", playerId);
                exec(conn, "DELETE FROM game_save WHERE owner IN (?,?,?)", oldName, placeholder, String.valueOf(playerId));
                if (!oldName.equals(placeholder))
                    rewriteGames(conn, oldName, placeholder);
                exec(conn, "DELETE FROM player_password_reset WHERE player_id=?", playerId);
                exec(conn, "DELETE FROM player_game_settings WHERE player_id=?", playerId);
                exec(conn, "UPDATE league_participation SET join_ip=NULL WHERE player_name IN (?,?)", oldName, placeholder);
                exec(conn, "UPDATE player SET name=?, password='', last_ip=NULL, create_ip=NULL WHERE id=?", placeholder, playerId);
                if (!oldName.equals(placeholder)) {
                    for (String[] tc : RENAME_COLUMNS)
                        exec(conn, "UPDATE " + tc[0] + " SET " + tc[1] + "=? WHERE " + tc[1] + "=?", placeholder, oldName);
                    com.gempukku.swccgo.decks.DbDeckCatalogDAO.renamed(conn, oldName, placeholder);
                    renameInCreditHistories(conn, oldName, placeholder);
                }
                for (String[] tc : ERASE_ID_COLUMNS)
                    exec(conn, "UPDATE " + tc[0] + " SET " + tc[1] + "=? WHERE " + tc[2] + "=?", placeholder, playerId);
                if (DbBigGameDAO.hasTables(conn))
                    exec(conn, "UPDATE big_game_player SET player_name=? WHERE player_id=?", placeholder, playerId);
                DbBugReportDAO.erase(conn, playerId);
                DbNoticeDAO.erase(conn, playerId);
                com.gempukku.swccgo.credits.DbCreditRewardDAO.erase(conn, playerId);
                com.gempukku.swccgo.looks.DbLookDAO.erase(conn, playerId);
                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    @Override
    public int gamesOf(int playerId) throws SQLException {
        try (Connection conn = _dbAccess.getDataSource().getConnection();
             PreparedStatement st = conn.prepareStatement("SELECT COUNT(*) FROM game_history g JOIN player p ON p.id=?"
                     + " WHERE g.winner_id=p.id OR g.loser_id=p.id"
                     + " OR (g.winner_id IS NULL AND g.winner=p.name) OR (g.loser_id IS NULL AND g.loser=p.name)")) {
            st.setInt(1, playerId);
            try (ResultSet rs = st.executeQuery()) {
                return (rs.next() ? rs.getInt(1) : 0) + bigGamesOf(conn, playerId);
            }
        }
    }

    private static int bigGamesOf(Connection conn, int playerId) throws SQLException {
        if (!DbBigGameDAO.hasTables(conn))
            return 0;
        try (PreparedStatement st = conn.prepareStatement("SELECT COUNT(DISTINCT game_id) FROM big_game_player WHERE player_id=?")) {
            st.setInt(1, playerId);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public synchronized String mergePlayer(int fromId, int toId) throws SQLException {
        if (fromId == toId)
            return "not_found";
        try (Connection conn = _dbAccess.getDataSource().getConnection()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String fromName = null, toName = null;
                try (PreparedStatement st = conn.prepareStatement("SELECT id, name FROM player WHERE id IN (?,?) ORDER BY id FOR UPDATE")) {
                    st.setInt(1, fromId);
                    st.setInt(2, toId);
                    try (ResultSet rs = st.executeQuery()) {
                        while (rs.next()) {
                            if (rs.getInt(1) == fromId)
                                fromName = rs.getString(2);
                            else
                                toName = rs.getString(2);
                        }
                    }
                }
                if (fromName == null || toName == null) {
                    conn.rollback();
                    return "not_found";
                }
                // Games: the seat becomes the target (id and name), and the name inside stored setups and saves.
                exec(conn, "UPDATE game_history SET winner=?, winner_id=? WHERE winner_id=?", toName, toId, fromId);
                exec(conn, "UPDATE game_history SET loser=?, loser_id=? WHERE loser_id=?", toName, toId, fromId);
                if (DbBigGameDAO.hasTables(conn))
                    exec(conn, "UPDATE big_game_player SET player_name=?, player_id=? WHERE player_id=?", toName, toId, fromId);
                rewriteGames(conn, fromName, toName);
                DbBugReportDAO.merge(conn, fromId, toId);
                DbNoticeDAO.merge(conn, fromId, toId);
                com.gempukku.swccgo.credits.DbCreditRewardDAO.merge(conn, fromId, toId);
                com.gempukku.swccgo.looks.DbLookDAO.merge(conn, fromId, toId);
                renameInCreditHistories(conn, fromName, toName);
                com.gempukku.swccgo.achievements.DbAchievementAwardDAO.merge(conn, fromId, toId);
                // League, Tournament, transfers, saved games: by name. A row the target already has stays with the source.
                for (String[] tc : RENAME_COLUMNS)
                    exec(conn, "UPDATE IGNORE " + tc[0] + " SET " + tc[1] + "=? WHERE " + tc[1] + "=?", toName, fromName);
                // Decks: a name the target already uses gets " (from #id)" (cut to fit 45 characters).
                String suffix = " (from #" + fromId + ")";
                exec(conn, "UPDATE deck SET name=CONCAT(LEFT(name, ?), ?) WHERE player_id=? AND name IN (SELECT n FROM (SELECT name AS n FROM deck WHERE player_id=?) t)",
                        45 - suffix.length(), suffix, fromId, toId);
                exec(conn, "UPDATE IGNORE deck SET player_id=? WHERE player_id=?", toId, fromId);
                // Collections: only the kinds the target doesn't have.
                exec(conn, "UPDATE IGNORE collection SET player_id=? WHERE player_id=?", toId, fromId);
                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    /**
     * The old name in stored game setups and in other members' saved games becomes the placeholder (#524 follow-up).
     * A saved game whose header can't be read is deleted rather than left holding the name.
     */
    private static void rewriteGames(Connection conn, String oldName, String placeholder) throws SQLException {
        if (DbBigGameDAO.hasTables(conn)) {
            try (PreparedStatement st = conn.prepareStatement("SELECT game_id, game_setup FROM big_game WHERE INSTR(game_setup, ?)>0 FOR UPDATE")) {
                st.setString(1, oldName);
                try (ResultSet rs = st.executeQuery()) {
                    while (rs.next()) {
                        String json = EraseRewriter.setup(rs.getString(2), oldName, placeholder);
                        if (json != null)
                            exec(conn, "UPDATE big_game SET game_setup=? WHERE game_id=?", json, rs.getString(1));
                    }
                }
            }
        }
        try (PreparedStatement st = conn.prepareStatement("SELECT id, game_setup FROM game_history WHERE INSTR(game_setup, ?)>0 FOR UPDATE")) {
            st.setString(1, oldName);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    String json = EraseRewriter.setup(rs.getString(2), oldName, placeholder);
                    if (json != null)
                        exec(conn, "UPDATE game_history SET game_setup=? WHERE id=?", json, rs.getLong(1));
                }
            }
        }
        try (PreparedStatement st = conn.prepareStatement("SELECT game_id, header, move_log FROM game_save WHERE INSTR(header, ?)>0 FOR UPDATE")) {
            st.setString(1, oldName);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    String gameId = rs.getString(1);
                    EraseRewriter.Save save;
                    try {
                        save = EraseRewriter.save(rs.getString(2), rs.getBytes(3), oldName, placeholder);
                    } catch (RuntimeException e) {
                        exec(conn, "DELETE FROM game_save WHERE game_id=?", gameId);
                        continue;
                    }
                    if (save != null)
                        exec(conn, "UPDATE game_save SET header=?, move_log=?, snapshot=NULL, snapshot_log_size=0, snapshot_fingerprint=NULL WHERE game_id=?",
                                save.header(), save.log(), gameId);
                }
            }
        }
    }

    private static void exec(Connection conn, String sql, Object... args) throws SQLException {
        try (PreparedStatement st = conn.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++)
                st.setObject(i + 1, args[i]);
            st.executeUpdate();
        }
    }

    @Override
    public List<String[]> replaysOf(int playerId) throws SQLException {
        List<String[]> out = new java.util.ArrayList<>();
        try (Connection conn = _dbAccess.getDataSource().getConnection();
             PreparedStatement st = conn.prepareStatement(
                     "SELECT winner_id, winner, win_recording_id, loser_id, loser, lose_recording_id FROM game_history WHERE winner_id=? OR loser_id=?")) {
            st.setInt(1, playerId);
            st.setInt(2, playerId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    for (int side = 0; side < 2; side++) {
                        int o = side * 3;
                        int id = rs.getInt(1 + o);
                        String folder = rs.wasNull() ? rs.getString(2 + o) : String.valueOf(id);
                        String rec = rs.getString(3 + o);
                        if (folder != null && rec != null)
                            out.add(new String[]{folder, rec});
                    }
                }
            }
            if (DbBigGameDAO.hasTables(conn)) {
                // The replays of everyone in the games this player sat in: each shows the player's name
                try (PreparedStatement big = conn.prepareStatement("SELECT player_id, player_name, recording_id FROM big_game_player"
                        + " WHERE recording_id IS NOT NULL AND game_id IN (SELECT game_id FROM (SELECT game_id FROM big_game_player WHERE player_id=?) mine)")) {
                    big.setInt(1, playerId);
                    try (ResultSet rs = big.executeQuery()) {
                        while (rs.next()) {
                            int id = rs.getInt(1);
                            out.add(new String[]{rs.wasNull() ? rs.getString(2) : String.valueOf(id), rs.getString(3)});
                        }
                    }
                }
            }
        }
        return out;
    }
}
