package com.gempukku.swccgo.service;

import com.gempukku.swccgo.db.LoginInvalidException;
import com.gempukku.swccgo.db.PasswordResetCode;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.RegisterNotAllowedException;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.security.PasswordHasher;
import com.gempukku.swccgo.security.PasswordPolicy;
import com.gempukku.swccgo.security.ResetCodes;
import com.gempukku.swccgo.security.SignupGuard;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * The single place that checks GEMP credentials.
 *
 * <p>Used by the login handler today, and meant to be called by the internal
 * auth-check endpoint for the wiki ({@link #verifyCredentials}) so both sites share
 * one hash format, one rehash path, one throttle and one ban check.</p>
 *
 * <p>Also owns the admin one-time reset code flow:
 * {@link #issueResetCode} (admin) -> player logs in with the code ->
 * {@link #createResetTicket} (short-lived, held in an HttpOnly cookie) ->
 * {@link #completeReset} sets the new password and burns the code.</p>
 */
public class AuthService {
    private static final Logger LOG = LogManager.getLogger(AuthService.class);

    public enum Status {
        /** Name and password are right and the account may play. */
        OK,
        /** Unknown name or wrong password (deliberately not distinguished). */
        INVALID,
        /** The password was a valid admin reset code; the player must choose a new password. */
        RESET_REQUIRED,
        BANNED,
        TEMP_BANNED,
        DEACTIVATED,
        /** Too many recent failures for this account or IP; try again later. */
        THROTTLED
    }

    public static final class AuthResult {
        private final Status _status;
        private final Player _player;

        AuthResult(Status status, Player player) {
            _status = status;
            _player = player;
        }

        public Status getStatus() {
            return _status;
        }

        /** True only for {@link Status#OK}. */
        public boolean isOk() {
            return _status == Status.OK;
        }

        /** The player for OK / RESET_REQUIRED / ban states; null for INVALID and THROTTLED. */
        public Player getPlayer() {
            return _player;
        }

        /** Canonical stored name (exact case), or null. Callers must use this, not the typed login. */
        public String getCanonicalName() {
            return _player != null ? _player.getName() : null;
        }

        public Date getBannedUntil() {
            return _player != null ? _player.getBannedUntil() : null;
        }
    }

    public enum ResetOutcome { OK, INVALID_TICKET, WEAK_PASSWORD }

    static final long RESET_TICKET_TTL_MILLIS = 15L * 60 * 1000;
    public static final String RESET_COOKIE = "gempPasswordReset";

    private final PlayerDAO _playerDAO;
    private final PasswordHasher _hasher;
    private final LoginThrottle _throttle;
    private final SignupGuard _signupGuard;
    private final LongSupplier _clock;
    private final SecureRandom _random = new SecureRandom();
    private final Map<String, ResetTicket> _resetTickets = new ConcurrentHashMap<>();
    /** Burned on unknown names so a miss costs about the same time as a hit. */
    private final String _dummyHash;

    private static final class ResetTicket {
        final int playerId;
        final String playerName;
        final long expiresAt;

        ResetTicket(int playerId, String playerName, long expiresAt) {
            this.playerId = playerId;
            this.playerName = playerName;
            this.expiresAt = expiresAt;
        }
    }

    public AuthService(PlayerDAO playerDAO, PasswordHasher hasher, LoginThrottle throttle) {
        this(playerDAO, hasher, throttle, SignupGuard.fromConfiguration(), System::currentTimeMillis);
    }

    public AuthService(PlayerDAO playerDAO, PasswordHasher hasher, LoginThrottle throttle, LongSupplier clock) {
        this(playerDAO, hasher, throttle, new SignupGuard(SignupGuard.DEFAULT_MAX_PER_IP_PER_DAY, null), clock);
    }

    public AuthService(PlayerDAO playerDAO, PasswordHasher hasher, LoginThrottle throttle, SignupGuard signupGuard, LongSupplier clock) {
        _signupGuard = signupGuard;
        _playerDAO = playerDAO;
        _hasher = hasher;
        _throttle = throttle;
        _clock = clock;
        _dummyHash = hasher.hash("dummy-password-for-timing");
    }

    /**
     * Checks a name + password. Handles both the new PBKDF2 hashes and legacy unsalted SHA-256
     * (upgrading the latter in place on success), admin reset codes, bans and deactivation,
     * and per-(account, IP) / per-IP failure throttling. Per account there is no lock, only
     * {@link #accountDelayMillis}.
     *
     * @param login the name as typed (matched case-insensitively)
     * @param password the password as typed
     * @param remoteIp the client IP (already resolved through trusted proxies), for throttling
     */
    public AuthResult verifyCredentials(String login, String password, String remoteIp) throws SQLException {
        if (login == null || password == null || password.length() > 1024)
            return new AuthResult(Status.INVALID, null);

        long now = _clock.getAsLong();
        if (_throttle.isBlocked(login, remoteIp, now))
            return new AuthResult(Status.THROTTLED, null);

        Player player = _playerDAO.findPlayerForLogin(login);
        if (player == null) {
            _hasher.verify(password, _dummyHash);
            _throttle.recordFailure(login, remoteIp, now);
            return new AuthResult(Status.INVALID, null);
        }

        String stored = player.getPassword();
        boolean passwordOk = _hasher.verify(password, stored);

        if (!passwordOk) {
            if (isResetCodeValid(player, password, now)) {
                _throttle.recordSuccess(login, remoteIp);
                return new AuthResult(Status.RESET_REQUIRED, player);
            }
            _throttle.recordFailure(login, remoteIp, now);
            return new AuthResult(Status.INVALID, null);
        }

        _throttle.recordSuccess(login, remoteIp);

        if (_hasher.needsRehash(stored)) {
            // Lazy upgrade. Compare-and-set so a reset that raced this login is not undone.
            // Never fatal: the password was right, so a failed upgrade must not block the login.
            try {
                _playerDAO.updatePasswordHash(player.getId(), stored, _hasher.hash(password));
            } catch (Exception exp) {
                LOG.warn("Password rehash failed for player id " + player.getId() + "; will retry on next login", exp);
            }
        }

        if (player.hasType(Player.Type.DEACTIVATED))
            return new AuthResult(Status.DEACTIVATED, player);

        if (!player.hasType(Player.Type.UNBANNED)) {
            Date bannedUntil = player.getBannedUntil();
            if (bannedUntil == null)
                return new AuthResult(Status.BANNED, player);
            if (bannedUntil.after(new Date(now)))
                return new AuthResult(Status.TEMP_BANNED, player);
        }
        return new AuthResult(Status.OK, player);
    }

    /**
     * How long a caller should hold a sign-in try for this name before checking it (#564): a capped
     * slow-down once the name has had many failures from any IPs. Never a lock.
     */
    public long accountDelayMillis(String login) {
        return login == null ? 0 : _throttle.delayMillis(login, _clock.getAsLong());
    }

    private boolean isResetCodeValid(Player player, String candidate, long now) throws SQLException {
        if (!ResetCodes.looksLikeCode(candidate))
            return false;
        PasswordResetCode code = _playerDAO.getPasswordResetCode(player.getId());
        if (code == null)
            return false;
        if (code.isExpired(now)) {
            _playerDAO.deletePasswordResetCode(player.getId());
            return false;
        }
        return MessageDigest.isEqual(
                code.getCodeHash().getBytes(StandardCharsets.US_ASCII),
                ResetCodes.hash(candidate).getBytes(StandardCharsets.US_ASCII));
    }

    /**
     * Admin reset: the old password stops working and a one-time code is returned for the admin
     * to pass to the player privately. The code expires after 24 hours and works once.
     * @return the plain code (shown once, never stored), or null if the player does not exist
     */
    public String issueResetCode(String playerName, String adminName) throws SQLException {
        Player player = _playerDAO.getPlayer(playerName, true);
        if (player == null)
            return null;
        if (!_playerDAO.resetUserPassword(player.getName()))
            return null;
        String code = ResetCodes.newCode();
        _playerDAO.storePasswordResetCode(player.getId(), ResetCodes.hash(code),
                _clock.getAsLong() + ResetCodes.DEFAULT_TTL_MILLIS, adminName);
        _resetTickets.values().removeIf(t -> t.playerId == player.getId());
        return code;
    }

    /** Called after {@link Status#RESET_REQUIRED}; the value goes into an HttpOnly cookie. */
    public String createResetTicket(Player player) {
        purgeExpiredTickets();
        byte[] bytes = new byte[32];
        _random.nextBytes(bytes);
        String ticket = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        _resetTickets.put(ticket, new ResetTicket(player.getId(), player.getName(), _clock.getAsLong() + RESET_TICKET_TTL_MILLIS));
        return ticket;
    }

    /** True if this ticket is live and belongs to the named account (case-insensitive). */
    public boolean hasValidResetTicket(String ticket, String login) {
        ResetTicket t = ticket != null ? _resetTickets.get(ticket) : null;
        return t != null && t.expiresAt > _clock.getAsLong() && login != null && t.playerName.equalsIgnoreCase(login);
    }

    /**
     * Sets the new password for a player holding a valid reset ticket, then burns the ticket and code.
     */
    public ResetOutcome completeReset(String ticket, String login, String newPassword) throws SQLException {
        if (!hasValidResetTicket(ticket, login))
            return ResetOutcome.INVALID_TICKET;
        if (!PasswordPolicy.isAcceptable(newPassword))
            return ResetOutcome.WEAK_PASSWORD;
        ResetTicket t = _resetTickets.remove(ticket);
        if (t == null)
            return ResetOutcome.INVALID_TICKET;
        Player player = _playerDAO.getPlayer(t.playerId);
        if (player == null) {
            player = _playerDAO.findPlayerForLogin(t.playerName);
        }
        if (player == null || player.getId() != t.playerId || _playerDAO.getPasswordResetCode(t.playerId) == null)
            return ResetOutcome.INVALID_TICKET;
        if (!_playerDAO.updatePasswordHash(t.playerId, player.getPassword(), _hasher.hash(newPassword)))
            return ResetOutcome.INVALID_TICKET;
        // Burn the code only once the new hash is stored, so a failed write leaves the code usable.
        _playerDAO.deletePasswordResetCode(t.playerId);
        _throttle.recordSuccess(t.playerName, null);
        return ResetOutcome.OK;
    }

    /**
     * swccg-login self-service reset (the player proved a confirmed email to swccg-login): sets a
     * new password for the player by id. Compare-and-set on the stored hash, like a reset. Also
     * burns any admin one-time code and open reset tickets, which the new password replaces.
     * Nothing else changes (bans, types, decks, passkeys and linked accounts stay as they are).
     * @return the player, or null if there is no such player or the hash changed meanwhile
     * @throws WeakPasswordException if the password breaks {@link PasswordPolicy}
     */
    public Player setPassword(int playerId, String newPassword) throws SQLException, WeakPasswordException {
        if (!PasswordPolicy.isAcceptable(newPassword))
            throw new WeakPasswordException();
        Player player = _playerDAO.getPlayer(playerId);
        if (player == null || player.getId() != playerId || Player.isBot(player.getName()))
            return null;
        if (!_playerDAO.updatePasswordHash(playerId, player.getPassword(), _hasher.hash(newPassword)))
            return null;
        if (_playerDAO.getPasswordResetCode(playerId) != null)
            _playerDAO.deletePasswordResetCode(playerId);
        _resetTickets.values().removeIf(t -> t.playerId == playerId);
        _throttle.recordSuccess(player.getName(), null);
        return player;
    }

    /**
     * Registers a new account after applying the password policy and the per-IP signup limit
     * (RegisterNotAllowedException when the IP already made its quota today).
     * @throws WeakPasswordException if the password breaks {@link PasswordPolicy}
     */
    public boolean register(String login, String password, String remoteIp)
            throws SQLException, LoginInvalidException, RegisterNotAllowedException, WeakPasswordException {
        if (!PasswordPolicy.isAcceptable(password))
            throw new WeakPasswordException();
        if (remoteIp != null && !_signupGuard.allows(remoteIp,
                _playerDAO.countPlayersCreatedFromIpSince(remoteIp, _clock.getAsLong() - SignupGuard.WINDOW_MILLIS)))
            throw new RegisterNotAllowedException();
        return _playerDAO.registerPlayer(login, password, remoteIp);
    }

    /**
     * swccg-login signup: {@link #register} and return the new player.
     * @return the new player, or null if the name is reserved
     */
    public Player registerAndGet(String login, String password, String remoteIp)
            throws SQLException, LoginInvalidException, RegisterNotAllowedException, WeakPasswordException {
        if (!register(login, password, remoteIp))
            return null;
        return _playerDAO.getPlayer(login);
    }

    /**
     * swccg-login signup with Google, Discord or a passkey: a player with no password anyone knows.
     * The stored hash is of 32 random bytes that are thrown away, so a password login can never
     * succeed until an admin reset gives the player a password of their own. Same name rules and
     * per-IP signup cap as {@link #register}.
     * @return the new player, or null if the name is reserved
     */
    public Player createPlayerWithoutPassword(String login, String remoteIp)
            throws SQLException, LoginInvalidException, RegisterNotAllowedException {
        if (remoteIp != null && !_signupGuard.allows(remoteIp,
                _playerDAO.countPlayersCreatedFromIpSince(remoteIp, _clock.getAsLong() - SignupGuard.WINDOW_MILLIS)))
            throw new RegisterNotAllowedException();
        byte[] b = new byte[32];
        _random.nextBytes(b);
        String unusable = java.util.HexFormat.of().formatHex(b);
        if (!_playerDAO.registerPlayer(login, unusable, remoteIp))
            return null;
        return _playerDAO.getPlayer(login);
    }

    /** The player with exactly this name (deactivated included), or null. */
    public Player getPlayerByName(String name) {
        return _playerDAO.getPlayer(name, true);
    }

    /** The player with this id, or null (the database lookup leaves out deactivated players). */
    public Player getPlayer(int playerId) {
        return _playerDAO.getPlayer(playerId);
    }

    /** The player with this id, deactivated included, or null (close account, #524). */
    public Player getPlayerIncludingDeactivated(int playerId) {
        return _playerDAO.getPlayerIncludingDeactivated(playerId);
    }

    /**
     * swccg-login rename (#261, #264): renames the player by id. Bots and deactivated players can't be renamed.
     * Game history keeps the name that was at the table; see {@link PlayerDAO#renamePlayer}.
     * @return the renamed player, or a {@link RenameRefused} with the reason
     */
    public Player renameAccount(int playerId, String newName) throws SQLException, RenameRefused {
        Player player = _playerDAO.getPlayer(playerId);
        if (player == null || player.getId() != playerId || Player.isBot(player.getName()))
            throw new RenameRefused("not_found");
        if (player.hasType(Player.Type.DEACTIVATED))
            throw new RenameRefused("deactivated");
        String refused = _playerDAO.renamePlayer(playerId, newName);
        if (refused != null)
            throw new RenameRefused(refused);
        Player renamed = _playerDAO.getPlayer(playerId);
        if (renamed == null)
            throw new RenameRefused("not_found");
        return renamed;
    }

    /** Why a rename was refused: one of the swccg-login error codes (not_found, deactivated, name_invalid, name_taken). */
    public static class RenameRefused extends Exception {
        public RenameRefused(String code) {
            super(code);
        }

        public String code() {
            return getMessage();
        }
    }

    /**
     * swccg-login self-serve close (#261): deactivates the player by id. Nothing is deleted; decks,
     * games and the name stay, and an admin can reactivate the player. Bots can't be closed.
     * @return the player, or null if there is no such player (or it is a bot)
     */
    public Player closeAccount(int playerId) throws SQLException {
        // Includes a player already deactivated, so a retried close (or an older disable-only close) still
        // answers with the player rather than not_found (#524 follow-up).
        Player player = _playerDAO.getPlayerIncludingDeactivated(playerId);
        if (player == null || player.getId() != playerId || Player.isBot(player.getName()))
            return null;
        if (!player.hasType(Player.Type.DEACTIVATED)
                && !_playerDAO.setPlayerFlag(player.getName(), Player.Type.DEACTIVATED, true))
            return null;
        _resetTickets.values().removeIf(t -> t.playerId == playerId);
        return player;
    }

    /**
     * The five Close-account placeholder prefixes (#524), a space and the account's own number, with an optional
     * short suffix ("Mynock 3901-2") used when every plain placeholder is already somebody's chosen name. Members may
     * choose names of this shape (Bill, 2026-11-16), so it is never reserved.
     */
    public static final java.util.regex.Pattern PLACEHOLDER = java.util.regex.Pattern.compile(
            "^(Frozen in Carbonite|Lost to the Sarlacc|One with the Force|Dewback Rider|Mynock) ([0-9]{1,12})(-[0-9]{1,2})?$");

    private volatile java.io.File _replayRoot;

    /** Where replays live (default: application.root/replays). */
    public void setReplayRoot(java.io.File root) {
        _replayRoot = root;
    }

    private java.io.File replayRoot() {
        java.io.File r = _replayRoot;
        return r != null ? r : new java.io.File(com.gempukku.swccgo.common.ApplicationConfiguration.getProperty("application.root"), "replays");
    }

    /**
     * Close account, Play's part (ticket 524): rewrites the old name in every replay of the player's games
     * (both seats), then in one transaction renames the player to the placeholder and removes their personal data
     * (see {@link PlayerDAO#erasePlayer}). Safe to retry.
     * @return null when done, else "not_found", "name_invalid" or "name_taken"
     */
    public String eraseAccount(int playerId, String placeholder) throws Exception {
        java.util.regex.Matcher m = PLACEHOLDER.matcher(placeholder == null ? "" : placeholder);
        if (!m.matches() || !m.group(2).equals(String.valueOf(playerId)))
            return "name_invalid";
        Player player = _playerDAO.getPlayerIncludingDeactivated(playerId);
        if (player == null || player.getId() != playerId || Player.isBot(player.getName()))
            return "not_found";
        String oldName = player.getName();
        if (!oldName.equals(placeholder)) {
            java.io.File root = replayRoot();
            List<String[]> replays = _playerDAO.replaysOf(playerId);
            for (String[] ref : replays) {
                java.io.File f = new java.io.File(new java.io.File(root, ref[0]), ref[1] + ".xml.gz");
                com.gempukku.swccgo.game.ReplayNameRewriter.rewrite(f, oldName, placeholder);
            }
            com.gempukku.swccgo.game.KeptGameNames.rewrite(root, playerId, oldName, playerId, placeholder, replays);
        }
        String refused = _playerDAO.erasePlayer(playerId, placeholder);
        if (refused != null)
            return refused;
        _resetTickets.values().removeIf(t -> t.playerId == playerId);
        return null;
    }

    /** #247: games the player sat in (0 = no Play history). */
    public int gamesOf(int playerId) throws SQLException {
        return _playerDAO.gamesOf(playerId);
    }

    /**
     * #247 staff merge, Play's part: the source player's replays get the target's name and move to the target's
     * folder, then the games and the rest move in one transaction ({@link PlayerDAO#mergePlayer}). Safe to retry.
     * @return null when done, else "not_found"
     */
    public String mergeAccounts(int fromId, int toId) throws Exception {
        Player from = _playerDAO.getPlayerIncludingDeactivated(fromId);
        Player to = _playerDAO.getPlayerIncludingDeactivated(toId);
        if (fromId == toId || from == null || to == null || from.getId() != fromId || to.getId() != toId
                || Player.isBot(from.getName()) || Player.isBot(to.getName()))
            return "not_found";
        java.io.File root = replayRoot();
        List<String[]> replays = _playerDAO.replaysOf(fromId);
        for (String[] ref : replays) {
            java.io.File f = new java.io.File(new java.io.File(root, ref[0]), ref[1] + ".xml.gz");
            com.gempukku.swccgo.game.ReplayNameRewriter.rewrite(f, from.getName(), to.getName());
            if (ref[0].equals(String.valueOf(fromId)) && f.isFile()) {
                java.io.File dir = new java.io.File(root, String.valueOf(toId));
                java.io.File dest = new java.io.File(dir, f.getName());
                if (!dest.exists() && (dir.isDirectory() || dir.mkdirs()))
                    java.nio.file.Files.move(f.toPath(), dest.toPath());
            }
        }
        com.gempukku.swccgo.game.KeptGameNames.rewrite(root, fromId, from.getName(), toId, to.getName(), replays);
        return _playerDAO.mergePlayer(fromId, toId);
    }

    /**
     * Whether an account may sign in right now (ban, temporary ban, deactivation), by id.
     * No password is checked: swccg-login calls this for passkey, social and silent sign-ins.
     * Status INVALID means no such account.
     */
    public AuthResult accountStatus(int playerId) {
        Player player = _playerDAO.getPlayer(playerId);
        if (player == null)
            return new AuthResult(Status.INVALID, null);
        if (player.hasType(Player.Type.DEACTIVATED))
            return new AuthResult(Status.DEACTIVATED, player);
        if (!player.hasType(Player.Type.UNBANNED)) {
            Date bannedUntil = player.getBannedUntil();
            if (bannedUntil == null)
                return new AuthResult(Status.BANNED, player);
            if (bannedUntil.after(new Date(_clock.getAsLong())))
                return new AuthResult(Status.TEMP_BANNED, player);
        }
        return new AuthResult(Status.OK, player);
    }

    public static class WeakPasswordException extends Exception {
        public WeakPasswordException() {
            super(PasswordPolicy.rejectionMessage());
        }
    }

    private void purgeExpiredTickets() {
        long now = _clock.getAsLong();
        Iterator<Map.Entry<String, ResetTicket>> it = _resetTickets.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue().expiresAt <= now)
                it.remove();
        }
    }
}
