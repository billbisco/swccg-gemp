package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.DateUtils;
import com.gempukku.swccgo.PlayerLock;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.collection.TransferDAO;
import com.gempukku.swccgo.db.DeckDAO;
import com.gempukku.swccgo.db.GempSettingDAO;
import com.gempukku.swccgo.db.PlayerDAO;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.guest.GuestIdentity;
import com.gempukku.swccgo.guest.GuestMinigames;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.guest.PlayNowGames;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.packagedProduct.ProductName;
import com.gempukku.swccgo.service.LoggedUserHolder;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.service.AuthService;
import io.netty.handler.codec.http.cookie.Cookie;
import io.netty.handler.codec.http.cookie.CookieHeaderNames;
import io.netty.handler.codec.http.cookie.DefaultCookie;
import io.netty.handler.codec.http.cookie.ServerCookieDecoder;
import io.netty.handler.codec.http.cookie.ServerCookieEncoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.multipart.Attribute;
import io.netty.handler.codec.http.multipart.InterfaceHttpData;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.util.*;


public class SwccgoServerRequestHandler {
    public static final int WEEKLY_GOLD = 1500;
    /** New-player starting money: 1,010 credits (swccg-guild/work#1646: money is shown as credits, 1 unit = 1 credit). */
    public static final int SIGNUP_CURRENCY = 1010;
    protected PlayerDAO _playerDao;
    protected LoggedUserHolder _loggedUserHolder;
    private final TransferDAO _transferDAO;
    protected final CollectionsManager _collectionManager;
    protected DeckDAO _deckDao;
    protected GempSettingDAO _gempSettingDAO;
    protected AuthService _authService;
    protected PlayNowGames _playNowGames;
    private final GuestMinigames _guestMinigames;
    protected final com.gempukku.swccgo.achievements.AchievementAwardDAO _awards;
    private final com.gempukku.swccgo.game.SwccgoServer _games;
    private final com.gempukku.swccgo.sabacc.campaign.SabaccCampaign _sabaccCampaign;
    private final com.gempukku.swccgo.metrics.MetricsRecorder _minigameMetrics;

    public SwccgoServerRequestHandler(Map<Type, Object> context) {
        _playerDao = extractObject(context, PlayerDAO.class);
        _loggedUserHolder = extractObject(context, LoggedUserHolder.class);
        _transferDAO = extractObject(context, TransferDAO.class);
        _collectionManager = extractObject(context, CollectionsManager.class);
        _deckDao = extractObject(context, DeckDAO.class);
        _gempSettingDAO = extractObject(context, GempSettingDAO.class);
        _authService = extractObject(context, AuthService.class);
        _playNowGames = extractObject(context, PlayNowGames.class);
        _guestMinigames = extractObject(context, GuestMinigames.class);
        _awards = extractObject(context, com.gempukku.swccgo.achievements.AchievementAwardDAO.class);
        _games = extractObject(context, com.gempukku.swccgo.game.SwccgoServer.class);
        _sabaccCampaign = extractObject(context, com.gempukku.swccgo.sabacc.campaign.SabaccCampaign.class);
        _minigameMetrics = extractObject(context, com.gempukku.swccgo.metrics.MetricsRecorder.class);
    }

    protected final boolean isTest() {
        return Boolean.parseBoolean(System.getProperty("test"));
    }

    protected final void processLoginReward(String loggedUser) throws Exception {
        if (loggedUser != null) {
            Player player = _playerDao.getPlayer(loggedUser);
            synchronized (PlayerLock.getLock(player)) {
                int currentDate = DateUtils.getCurrentDate();
                int latestMonday = DateUtils.getMondayBeforeOrOn(currentDate);

                Integer lastReward = player.getLastLoginReward();
                if (lastReward == null) {
                    if (_playerDao.updateLastReward(player, null, latestMonday)) {

                        // Add initial signup reward: 1,010 credits, plus Jedi Pack and Rebel Leader pack.
                        // Only runs when lastLoginReward is null (brand-new players), not on every login.
                        _collectionManager.addCurrencyToPlayerCollection(true, "Signup reward", player, CollectionType.MY_CARDS, SIGNUP_CURRENCY);
                        _collectionManager.addItemsToPlayerCollection(true, "Free Jedi Pack and Rebel Leader Pack", player, CollectionType.MY_CARDS,
                                Arrays.asList(CardCollection.Item.createItem(ProductName.JEDI_PACK, 1), CardCollection.Item.createItem(ProductName.REBEL_LEADER_PACK, 1)));
                    }
                }
                else {
                    if (latestMonday != lastReward) {
                        if (_playerDao.updateLastReward(player, lastReward, latestMonday)) {
                            _collectionManager.addCurrencyToPlayerCollection(true, "Weekly reward", player, CollectionType.MY_CARDS, WEEKLY_GOLD);
                        }
                    }
                }
            }
        }
    }

    /** Value of the named request cookie, or null. */
    protected static String getCookieValue(HttpRequest request, String name) {
        String cookieHeader = request.headers().get(HttpHeaderNames.COOKIE);
        if (cookieHeader == null)
            return null;
        for (Cookie cookie : ServerCookieDecoder.STRICT.decode(cookieHeader)) {
            if (cookie.name().equals(name))
                return cookie.value();
        }
        return null;
    }

    /**
     * Whether cookies get the Secure flag. Production is HTTPS-only behind nginx; browsers also accept
     * Secure cookies on http://localhost, so the default (true) works for local dev too.
     * Set {@code session.cookie.secure=false} only for a plain-HTTP non-localhost test host.
     */
    static boolean secureCookies() {
        String value = ApplicationConfiguration.getProperty("session.cookie.secure");
        return value == null || !value.trim().equalsIgnoreCase("false");
    }

    /**
     * Encodes a cookie with HttpOnly, SameSite and (by default) Secure set.
     * @param maxAgeSeconds max age, or Long.MIN_VALUE for a browser-session cookie; 0 deletes it
     */
    protected static String encodeProtectedCookie(String name, String value, long maxAgeSeconds, CookieHeaderNames.SameSite sameSite) {
        DefaultCookie cookie = new DefaultCookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(secureCookies());
        cookie.setSameSite(sameSite);
        cookie.setPath("/");
        if (maxAgeSeconds != Long.MIN_VALUE)
            cookie.setMaxAge(maxAgeSeconds);
        return ServerCookieEncoder.STRICT.encode(cookie);
    }

    protected final String getLoggedUser(HttpRequest request) {
        ServerCookieDecoder cookieDecoder = ServerCookieDecoder.STRICT;
        String cookieHeader = request.headers().get(HttpHeaderNames.COOKIE);
        if (cookieHeader != null) {
            Set<Cookie> cookies = cookieDecoder.decode(cookieHeader);
            for (Cookie cookie : cookies) {
                if (cookie.name().equals("loggedUser")) {
                    String value = cookie.value();
                    if (value != null) {
                        return _loggedUserHolder.getLoggedUser(value);
                    }
                }
            }
        }
        return null;
    }

    protected final void processDeliveryServiceNotification(HttpRequest request, Map<String, String> headersToAdd) {
        processDeliveryServiceNotificationForPlayer(getLoggedUser(request), headersToAdd);
    }

    protected final void processDeliveryServiceNotificationForPlayer(String playerName, Map<String, String> headersToAdd) {
        if (playerName != null && _transferDAO.hasUndeliveredPackages(playerName))
            headersToAdd.put("Delivery-Service-Package", "true");
    }

    protected final Player getResourceOwnerSafely(HttpRequest request, String participantId) throws HttpProcessingException {
        String loggedUser = getLoggedUser(request);
        if (isTest() && loggedUser == null)
            loggedUser = participantId;

        if (loggedUser == null)
            throw new HttpProcessingException(401);

        Player resourceOwner = _playerDao.getPlayer(loggedUser);

        if (resourceOwner == null)
            throw new HttpProcessingException(401);

        if (resourceOwner.getType().contains("a") && participantId != null && !participantId.equals("null") && !participantId.equals("")) {
            resourceOwner = _playerDao.getPlayer(participantId);
            if (resourceOwner == null)
                throw new HttpProcessingException(401);
        }
        return resourceOwner;
    }

    /** {@code null} for somebody who is not signed in. Only for what anybody may read. */
    protected final Player visitorOrPlayer(HttpRequest request, String participantId) {
        try {
            return getResourceOwnerSafely(request, participantId);
        } catch (HttpProcessingException notSignedIn) {
            return null;
        }
    }

    /**
     * Who plays a minigame: the account, or else a visitor under the guest id of this browser (swccg-guild/work#1988).
     * A browser with neither gets 401 and asks {@code POST /guest/visit} for a guest id first.
     */
    protected final Player playerOrGuest(HttpRequest request, String participantId) throws HttpProcessingException {
        String guestId = getLoggedUser(request) == null && guestMinigamesOpen() ? getGuestId(request) : null;
        return guestId != null ? new GuestSeatPlayer(guestId) : getResourceOwnerSafely(request, participantId);
    }

    /** As {@link #playerOrGuest} at a table; somebody who signed up in the middle of a game finishes it as the guest they were. */
    protected final Player playerOrGuestAt(HttpRequest request, com.gempukku.swccgo.game.SwccgGameMediator game) throws HttpProcessingException {
        Player guest = guestAt(request, game);
        return guest != null ? guest : playerOrGuest(request, null);
    }

    private Player guestAt(HttpRequest request, com.gempukku.swccgo.game.SwccgGameMediator game) {
        String guestId = guestMinigamesOpen() ? getGuestId(request) : null;
        return guestId != null && game != null && game.isPlayerPlaying(guestId)
                ? new GuestSeatPlayer(guestId, getLoggedUser(request)) : null;
    }

    protected final boolean guestMinigamesOpen() {
        return _guestMinigames != null && _guestMinigames.enabled();
    }

    /** Called before a minigame is opened for this player; throws what to tell a visitor who may not start one now. */
    protected final void checkGuestStart(Player player, String remoteIp) throws com.gempukku.swccgo.hall.HallException {
        String refused = GuestSeatPlayer.isGuest(player) ? _guestMinigames.refuseStart(remoteIp) : null;
        if (refused != null)
            throw new com.gempukku.swccgo.hall.HallException(refused);
    }

    /** Called with every minigame that was opened: counts it, so that the best liked can be shown first. */
    protected final String minigameStarted(HttpRequest request, Player player, String remoteIp, String game, String gameId) {
        boolean guest = GuestSeatPlayer.isGuest(player);
        if (guest)
            _guestMinigames.started(gameId, remoteIp);
        if (_minigameMetrics != null)
            _minigameMetrics.record(com.gempukku.swccgo.metrics.MetricsEventType.MINIGAME_START, null, null, !guest,
                    MetricsRequestHandler.asksNotToTrack(request), Map.of("game", game));
        return gameId;
    }

    /** The guest id from a valid guestSession cookie, or null. A guest cookie is never a login. */
    protected static String getGuestId(HttpRequest request) {
        String token = getCookieValue(request, GuestIdentity.COOKIE);
        return GuestIdentity.isToken(token) ? GuestIdentity.guestIdFor(token) : null;
    }

    /**
     * Who is acting in a game.
     * <ul>
     * <li>The owner of a Play now game sitting as a guest seat acts as that seat: a guest (guestSession cookie, no
     * login), or a guest who signed up and carries on under their account.</li>
     * <li>A guest in the look check they opened themselves acts as their seat there (Test server only).</li>
     * <li>A visitor in a minigame they play themselves acts as their guest id there.</li>
     * <li>A guest cookie opens nothing else: 401.</li>
     * <li>Everyone else as {@link #getResourceOwnerSafely}.</li>
     * </ul>
     */
    protected final Player resolveGameParticipant(HttpRequest request, String participantId, String gameId) throws HttpProcessingException {
        String loggedUser = getLoggedUser(request);
        String guestId = loggedUser == null ? getGuestId(request) : null;
        String owner = loggedUser != null ? loggedUser : guestId;
        if (owner != null && _playNowGames != null) {
            PlayNowGames.Entry game = _playNowGames.get(gameId);
            if (game != null && game.getOwner().equals(owner) && !game.getSeatId().equals(owner))
                return new GuestSeatPlayer(game.getSeatId(), loggedUser);
        }
        if (guestId != null && _playNowGames != null && RootUriRequestHandler.lookChecksOpen(request)) {
            String seatId = _playNowGames.lookSeatFor(gameId, guestId);
            if (seatId != null)
                return new GuestSeatPlayer(seatId);
        }
        Player minigameGuest = _games == null ? null : guestAt(request, _games.getGameById(gameId));
        if (minigameGuest != null)
            return minigameGuest;
        if (guestId != null)
            throw new HttpProcessingException(401);
        return getResourceOwnerSafely(request, participantId);
    }

    protected final Player getLibrarian() throws HttpProcessingException {
        Player resourceOwner = _playerDao.getPlayer("Librarian");

        if (resourceOwner == null)
            throw new HttpProcessingException(401);

        return resourceOwner;
    }

    protected String getQueryParameterSafely(QueryStringDecoder queryStringDecoder, String parameterName) {
        List<String> parameterValues = queryStringDecoder.parameters().get(parameterName);
        if (parameterValues != null && !parameterValues.isEmpty())
            return parameterValues.get(0);
        else
            return null;
    }

    protected List<String> getFormMultipleParametersSafely(HttpPostRequestDecoder postRequestDecoder, String parameterName) throws HttpPostRequestDecoder.NotEnoughDataDecoderException, IOException {
        List<String> result = new LinkedList<String>();
        List<InterfaceHttpData> datas = postRequestDecoder.getBodyHttpDatas(parameterName);
        if (datas == null)
            return Collections.emptyList();
        for (InterfaceHttpData data : datas) {
            if (data.getHttpDataType() == InterfaceHttpData.HttpDataType.Attribute) {
                Attribute attribute = (Attribute) data;
                result.add(attribute.getValue());
            }

        }
        return result;
    }

    protected String getFormParameterSafely(HttpPostRequestDecoder postRequestDecoder, String parameterName) throws IOException, HttpPostRequestDecoder.NotEnoughDataDecoderException {
        InterfaceHttpData data = postRequestDecoder.getBodyHttpData(parameterName);
        if (data == null)
            return null;
        if (data.getHttpDataType() == InterfaceHttpData.HttpDataType.Attribute) {
            Attribute attribute = (Attribute) data;
            return attribute.getValue();
        } else {
            return null;
        }
    }

    protected List<String> getFormParametersSafely(HttpPostRequestDecoder postRequestDecoder, String parameterName) throws IOException, HttpPostRequestDecoder.NotEnoughDataDecoderException {
        List<InterfaceHttpData> datas = postRequestDecoder.getBodyHttpDatas(parameterName);
        if (datas == null)
            return null;
        List<String> result = new LinkedList<String>();
        for (InterfaceHttpData data : datas) {
            if (data.getHttpDataType() == InterfaceHttpData.HttpDataType.Attribute) {
                Attribute attribute = (Attribute) data;
                result.add(attribute.getValue());
            }
        }
        return result;
    }

    protected <T> T extractObject(Map<Type, Object> context, Class<T> clazz) {
        Object value = context.get(clazz);
        return clazz.cast(value);
    }

    /** Response header with a plain-text notice for the player, on an otherwise successful response. */
    public static final String GUEST_NOTICE_HEADER = "X-Guest-Notice";

    /**
     * Moves this browser's guest Play now games (if any) to the account. This never fails the request: the account
     * already exists, so if the move fails the error is logged, the games stay the guest's, exactly as they were,
     * and the player gets a notice instead.
     * @param failureNotice what to tell the player if the move fails
     * @return the response headers, with the notice added when the move failed
     */
    protected final Map<String, String> adoptGuestGamesSafely(HallServer hallServer, HttpRequest request, String account,
                                                              Map<String, String> headers, String failureNotice) {
        String guestId = getGuestId(request);
        if (guestId == null || hallServer == null || account == null)
            return headers;
        try {
            if (_sabaccCampaign != null)
                _sabaccCampaign.adopt(guestId, account);
            Player newAccount = _awards != null ? _playerDao.getPlayer(account) : null;
            if (newAccount != null)
                _awards.adoptGuest(guestId, newAccount.getId());
            hallServer.adoptGuestGames(guestId, account);
            return headers;
        } catch (RuntimeException exp) {
            org.apache.logging.log4j.LogManager.getLogger(SwccgoServerRequestHandler.class)
                    .error("Couldn't move guest " + guestId + "'s Play now games to " + account, exp);
            Map<String, String> withNotice = new HashMap<>(headers);
            withNotice.put(GUEST_NOTICE_HEADER, failureNotice);
            return withNotice;
        }
    }

    protected Map<String, String> logUserReturningHeaders(String remoteIp, String login) throws SQLException {
        return logUserReturningHeaders(remoteIp, login, null, null);
    }

    /** As above, keeping the swccg.com ID token and sid with the session (server-side only, #504/#506). */
    protected Map<String, String> logUserReturningHeaders(String remoteIp, String login, String idToken, String sid) throws SQLException {
        _playerDao.updateLastLoginIp(login, remoteIp);

        String sessionId = (idToken == null && sid == null) ? _loggedUserHolder.logUser(login) : _loggedUserHolder.logUser(login, idToken, sid);
        // HttpOnly: page scripts (and any injected script) cannot read the session.
        // SameSite=Lax: other sites cannot make the browser send it on POSTs (CSRF).
        // Secure: HTTPS only (see secureCookies()).
        return Collections.singletonMap(
                HttpHeaderNames.SET_COOKIE.toString(),
                encodeProtectedCookie("loggedUser", sessionId, Long.MIN_VALUE, CookieHeaderNames.SameSite.Lax));
    }
}
