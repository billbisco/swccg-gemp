package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.oidc.OidcClient;
import com.gempukku.swccgo.async.oidc.OidcConfig;

import com.gempukku.swccgo.security.OriginPolicy;

import com.gempukku.polling.LongPollingSystem;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.service.LoggedUserHolder;
import io.netty.handler.codec.http.cookie.CookieHeaderNames;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Map;
import java.util.regex.Pattern;

public class RootUriRequestHandler implements UriRequestHandler {
    private final String _serverContextPath ="/gemp-swccg-server/";
    private final String _webContextPath="/gemp-swccg/";
    private final HallRequestHandler _hallRequestHandler;
    private final WebRequestHandler _webRequestHandler;
    private final StatusRequestHandler _statusRequestHandler;
    private final DeckRequestHandler _deckRequestHandler;
    private final AdminRequestHandler _adminRequestHandler;
    private final ChatRequestHandler _chatRequestHandler;
    private final CollectionRequestHandler _collectionRequestHandler;
    private final AnnouncementRequestHandler _announcementRequestHandler;
    private final NoticeRequestHandler _noticeRequestHandler;
    private final CreditsRequestHandler _creditsRequestHandler;
    private final LooksRequestHandler _looksRequestHandler;
    private final DeployRequestHandler _deployRequestHandler;
    private final DeliveryRequestHandler _deliveryRequestHandler;
    private final GameRequestHandler _gameRequestHandler;
    private final LeagueRequestHandler _leagueRequestHandler;
    private final MerchantRequestHandler _merchantRequestHandler;
    private final ReplayRequestHandler _replayRequestHandler;
    private final GameHistoryRequestHandler _gameHistoryRequestHandler;
    private final AchievementsRequestHandler _achievementsRequestHandler;
    private final SabaccRequestHandler _sabaccRequestHandler;
    private final StoryRequestHandler _storyRequestHandler;
    private final WompHuntRequestHandler _wompHuntRequestHandler;
    private final FriendRequestHandler _friendRequestHandler;
    private final FullTableRequestHandler _fullTableRequestHandler;
    private final FreeTableRequestHandler _freeTableRequestHandler;
    private final RaceTableRequestHandler _raceTableRequestHandler;
    private final PodraceRequestHandler _podraceRequestHandler;
    private final LightsaberRequestHandler _lightsaberRequestHandler;
    private final SenateRequestHandler _senateRequestHandler;
    private final SenateBattleRequestHandler _senateBattleRequestHandler;
    private final AsteroidRequestHandler _asteroidRequestHandler;
    private final OddsRequestHandler _oddsRequestHandler;
    private final LongRunningEventRequestHandler _lrEventRequestHandler;
    private final CalendarRequestHandler _calendarRequestHandler;
    private final EventHistoryRequestHandler _eventHistoryRequestHandler;
    private final ServerStatsRequestHandler _serverStatsRequestHandler;
    private final PlayerStatsRequestHandler _playerStatsRequestHandler;
    private final TournamentRequestHandler _tournamentRequestHandler;
    private SoloDraftRequestHandler _soloDraftRequestHandler;
    private final GuestRequestHandler _guestRequestHandler;
    private final CardFactsRequestHandler _cardFactsRequestHandler;
    private final BugReportRequestHandler _bugReportRequestHandler;
    private final MetricsRequestHandler _metricsRequestHandler;
    /**
     * Test-only watch scenarios. Null, so /watchScenarios answers 404, unless GEMP_WATCH_SCENARIOS=true.
     * Never set on Play. A Play host answers 404 even when the flag is on.
     */
    private final WatchScenarioRequestHandler _watchScenarioRequestHandler;
    /** Test-only look checks (lookchecks.html): the same flag and the same Play lock as the watch scenarios. */
    private final LookCheckRequestHandler _lookCheckRequestHandler;

    private final OriginPolicy _originPolicy;
    /**
     * Play's own password sign-in (#264): null, so /login answers 404, unless CLASSIC_SIGNIN_ENABLED=true.
     * Only the CI integration test turns it on (it has no sign-in service); test and prod Play keep it off.
     */
    private final LoginRequestHandler _loginRequestHandler;
    /**
     * Test-only accounts (ticket 1476): sign-up with a name and password, for agents and testers on
     * test.swccg.com. Null, so /register and /testAccounts answer 404, unless TEST_ACCOUNTS_ENABLED=true.
     * Never set on Play.
     */
    private final RegisterRequestHandler _testAccountRegisterHandler;
    /** Sign-in through swccg-login; null (404) unless SWCCG_LOGIN_ENABLED=true. */
    private final OidcRequestHandler _oidcRequestHandler;
    private final LoggedUserHolder _loggedUserHolder;

    public RootUriRequestHandler(Map<Type, Object> context, LongPollingSystem longPollingSystem) {
        String originAllowedPattern = ApplicationConfiguration.getProperty("origin.allowed.pattern");
        _originPolicy = new OriginPolicy(originAllowedPattern);

        _hallRequestHandler = new HallRequestHandler(context, longPollingSystem);
        _deckRequestHandler = new DeckRequestHandler(context);
        String web = ApplicationConfiguration.getProperty("web.path");
        _webRequestHandler = new WebRequestHandler(web, new LinkPreviews(context, _deckRequestHandler.deckFinder(),
                new CardPictures(java.nio.file.Path.of(web == null ? "" : web, "js/gemp-016/cards/CardImages.js")), System::currentTimeMillis));
        _statusRequestHandler = new StatusRequestHandler(context);
        _adminRequestHandler = new AdminRequestHandler(context);
        _chatRequestHandler = new ChatRequestHandler(context, longPollingSystem);
        _collectionRequestHandler = new CollectionRequestHandler(context);
        _noticeRequestHandler = new NoticeRequestHandler(context);
        _creditsRequestHandler = new CreditsRequestHandler(context);
        _looksRequestHandler = new LooksRequestHandler(context);
        _deployRequestHandler = new DeployRequestHandler(context);
        _announcementRequestHandler = new AnnouncementRequestHandler(context);
        _deliveryRequestHandler = new DeliveryRequestHandler(context);
        _gameRequestHandler = new GameRequestHandler(context, longPollingSystem);
        _leagueRequestHandler = new LeagueRequestHandler(context);
        _merchantRequestHandler = new MerchantRequestHandler(context);
        _replayRequestHandler = new ReplayRequestHandler(context);
        _gameHistoryRequestHandler = new GameHistoryRequestHandler(context);
        _achievementsRequestHandler = new AchievementsRequestHandler(context);
        _sabaccRequestHandler = new SabaccRequestHandler(context);
        _storyRequestHandler = new StoryRequestHandler(context);
        _wompHuntRequestHandler = new WompHuntRequestHandler(context);
        _friendRequestHandler = new FriendRequestHandler(context);
        _fullTableRequestHandler = new FullTableRequestHandler(context);
        _freeTableRequestHandler = new FreeTableRequestHandler(context, longPollingSystem);
        _raceTableRequestHandler = new RaceTableRequestHandler(context);
        _podraceRequestHandler = new PodraceRequestHandler(context);
        _lightsaberRequestHandler = new LightsaberRequestHandler(context);
        _senateRequestHandler = new SenateRequestHandler(context);
        _senateBattleRequestHandler = new SenateBattleRequestHandler(context);
        _asteroidRequestHandler = new AsteroidRequestHandler(context);
        _oddsRequestHandler = new OddsRequestHandler(context);
        _lrEventRequestHandler = new LongRunningEventRequestHandler(context);
        _calendarRequestHandler = new CalendarRequestHandler(context);
        _eventHistoryRequestHandler = new EventHistoryRequestHandler(context);
        _serverStatsRequestHandler = new ServerStatsRequestHandler(context);
        _playerStatsRequestHandler = new PlayerStatsRequestHandler(context);
        _tournamentRequestHandler = new TournamentRequestHandler(context);
        _soloDraftRequestHandler = new SoloDraftRequestHandler(context);
        _guestRequestHandler = new GuestRequestHandler(context);
        _cardFactsRequestHandler = new CardFactsRequestHandler(context);
        _bugReportRequestHandler = new BugReportRequestHandler(context);
        _metricsRequestHandler = new MetricsRequestHandler(context);
        _oidcRequestHandler = createOidcHandler(context);
        _loggedUserHolder = (LoggedUserHolder) context.get(LoggedUserHolder.class);
        _loginRequestHandler = classicSignInEnabled() || testAccountsEnabled() ? new LoginRequestHandler(context) : null;
        _testAccountRegisterHandler = testAccountsEnabled() ? new RegisterRequestHandler(context) : null;
        _watchScenarioRequestHandler = watchScenariosEnabled() ? new WatchScenarioRequestHandler(context) : null;
        _lookCheckRequestHandler = watchScenariosEnabled() ? new LookCheckRequestHandler(context) : null;
    }

    /** Test-only name + password accounts (#1476). Off unless TEST_ACCOUNTS_ENABLED=true; Play never sets it. */
    static boolean testAccountsEnabled() {
        String value = ApplicationConfiguration.getProperty("testAccounts.enabled");
        return value != null && Boolean.parseBoolean(value.trim());
    }

    static boolean classicSignInEnabled() {
        String value = ApplicationConfiguration.getProperty("classicSignIn.enabled");
        return value != null && Boolean.parseBoolean(value.trim());
    }

    /**
     * Sabacc tables are open on Test and Play as a Beta (Bill, 19 Dec 2026, ticket 1641). The switch
     * {@code sabacc.enabled=false} in gemp-swccg.properties turns them off again (the Hall then cannot reach a table).
     */
    static boolean sabaccEnabled() {
        String value = ApplicationConfiguration.getProperty("sabacc.enabled");
        return value == null || value.trim().isEmpty() || Boolean.parseBoolean(value.trim());
    }

    /** The free table (#2017) is open; {@code freetable.enabled=false} in gemp-swccg.properties closes it. */
    static boolean freeTableEnabled() {
        String value = ApplicationConfiguration.getProperty("freetable.enabled");
        return value == null || value.trim().isEmpty() || Boolean.parseBoolean(value.trim());
    }

    /** Podraces are open as a Beta; {@code podrace.enabled=false} in gemp-swccg.properties turns them off. */
    static boolean podraceEnabled() {
        String value = ApplicationConfiguration.getProperty("podrace.enabled");
        return value == null || value.trim().isEmpty() || Boolean.parseBoolean(value.trim());
    }

    /** Lightsaber Combat Dueling is open as a Beta; {@code lightsaber.enabled=false} in gemp-swccg.properties turns it off. */
    static boolean lightsaberEnabled() {
        String value = ApplicationConfiguration.getProperty("lightsaber.enabled");
        return value == null || value.trim().isEmpty() || Boolean.parseBoolean(value.trim());
    }

    /** Senate Politics is open as a Beta; {@code senatebattle.enabled=false} in gemp-swccg.properties turns it off. */
    static boolean senateBattleEnabled() {
        String value = ApplicationConfiguration.getProperty("senatebattle.enabled");
        return value == null || value.trim().isEmpty() || Boolean.parseBoolean(value.trim());
    }

    /** Asteroid Dogfight is open as a Beta; {@code asteroids.enabled=false} in gemp-swccg.properties turns it off. */
    static boolean asteroidsEnabled() {
        String value = ApplicationConfiguration.getProperty("asteroids.enabled");
        return value == null || value.trim().isEmpty() || Boolean.parseBoolean(value.trim());
    }

    /**
     * Never Tell Me The Odds is first open only where test accounts are (the Test server), until it has been played
     * there; {@code odds.enabled=true} in gemp-swccg.properties opens it anywhere and {@code false} closes it. The Hall
     * and the minigames page show it when GET /odds/setup answers.
     */
    static boolean oddsEnabled() {
        return oddsEnabled(ApplicationConfiguration.getProperty("odds.enabled"), testAccountsEnabled());
    }

    static boolean oddsEnabled(String value, boolean testServer) {
        return value == null || value.trim().isEmpty() ? testServer : Boolean.parseBoolean(value.trim());
    }

    /** The first version of Senate Politics is off; {@code senate.enabled=true} in gemp-swccg.properties turns it on. */
    static boolean senateEnabled() {
        String value = ApplicationConfiguration.getProperty("senate.enabled");
        return value != null && Boolean.parseBoolean(value.trim());
    }

    /** Test-only watch scenarios. Off unless GEMP_WATCH_SCENARIOS=true; Play never sets it. */
    static boolean watchScenariosEnabled() {
        String value = ApplicationConfiguration.getProperty("watchScenarios.enabled");
        return value != null && Boolean.parseBoolean(value.trim());
    }

    /** Play's public hosts never serve watch scenarios, even when the flag is on. */
    static boolean isPlayHost(HttpRequest request) {
        String host = request.headers().get("Host");
        if (host == null)
            return false;
        host = host.trim().toLowerCase(java.util.Locale.ROOT);
        int colon = host.lastIndexOf(':');
        if (colon > 0 && host.indexOf(']') < 0)
            host = host.substring(0, colon);
        return "play.swccg.com".equals(host) || "www.play.swccg.com".equals(host);
    }

    /** The two locks of the look checks: the flag is on, and this is not a Play host. */
    static boolean lookChecksOpen(HttpRequest request) {
        return watchScenariosEnabled() && !isPlayHost(request);
    }

    private boolean isLocalSignOut(String uri, HttpRequest request) {
        String path = uri;
        int q = path.indexOf('?');
        if (q >= 0)
            path = path.substring(0, q);
        return path.equals(_serverContextPath + "oidc/logout") && request.method() == HttpMethod.POST;
    }

    /** Sign out when swccg-login is off: end this GEMP session, clear its cookie, 303 to the front page. */
    private void localSignOut(HttpRequest request, ResponseWriter responseWriter) throws HttpProcessingException {
        // Same CSRF rule as the swccg-login Sign out: only from our own pages.
        if (!_originPolicy.allowsOnlyFromOurPages("POST", request.headers().get("Origin"), request.headers().get("Referer")))
            throw new HttpProcessingException(403);
        String sessionId = SwccgoServerRequestHandler.getCookieValue(request, "loggedUser");
        boolean ended = _loggedUserHolder != null && _loggedUserHolder.logoutSession(sessionId);
        Map<String, String> h = new java.util.HashMap<>();
        h.put("Location", "/");
        h.put(HttpHeaderNames.SET_COOKIE.toString(), SwccgoServerRequestHandler.encodeProtectedCookie(
                "loggedUser", "", 0, CookieHeaderNames.SameSite.Lax));
        h.put("Cache-Control", "no-store");
        org.apache.logging.log4j.LogManager.getLogger(RootUriRequestHandler.class)
                .info("Sign out without swccg-login (session ended: " + ended + ")");
        responseWriter.writeError(303, h);
    }

    private static OidcRequestHandler createOidcHandler(Map<Type, Object> context) {
        try {
            OidcConfig cfg = OidcConfig.fromEnvironment();
            if (cfg == null)
                return null;
            return new OidcRequestHandler(context, new OidcClient(cfg));
        } catch (Exception e) {
            // Misconfigured: stay off. The classic login is unaffected.
            org.apache.logging.log4j.LogManager.getLogger(RootUriRequestHandler.class)
                    .error("swccg-login sign-in disabled: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (uri.startsWith(_webContextPath + "lookchecks.html") && (_lookCheckRequestHandler == null || isPlayHost(request))) {
            throw new HttpProcessingException(404);
        } else if (uri.startsWith(_webContextPath)) {
            _webRequestHandler.handleRequest(uri.substring(_webContextPath.length()), request, context, responseWriter, remoteIp);
        } else if (uri.equals("/gemp-swccg")) {
            responseWriter.writeError(301, Collections.singletonMap("Location", "/gemp-swccg/"));
        } else if (uri.startsWith(_serverContextPath + "oidc/")) {
            // Top-level navigations from swccg-login (GET) and its server-to-server back-channel
            // logout (POST, signed token, no Origin), so outside the Origin check below.
            if (_oidcRequestHandler == null) {
                // Test server accounts (#1476) sign in without swccg-login. The hall's Sign out button still
                // posts to oidc/logout, so end this GEMP session here and land on this host's front page.
                if (isLocalSignOut(uri, request)) {
                    localSignOut(request, responseWriter);
                    return;
                }
                throw new HttpProcessingException(404);
            }
            // Sign out (#504) is a state-changing browser POST: only from our own pages.
            if (uri.startsWith(_serverContextPath + "oidc/logout")
                    && !_originPolicy.allowsOnlyFromOurPages("POST", request.headers().get("Origin"), request.headers().get("Referer")))
                throw new HttpProcessingException(403);
            _oidcRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 5), request, context,
                    responseWriter, remoteIp);
        } else if (uri.equals(_serverContextPath)) {
            _statusRequestHandler.handleRequest(uri.substring(_serverContextPath.length()), request, context, responseWriter, remoteIp);
        } else {
            // CSRF: state-changing requests must come from one of our own sites (Origin, else Referer).
            // The guest endpoints, the look checks and the bug reports are open to guests, so they also refuse a POST with neither header.
            // GET /guest/start is the swccg.com form: it starts a game, so treat it like a POST.
            String method = request.method().name();
            String origin = request.headers().get("Origin");
            String referer = request.headers().get("Referer");
            boolean guestStart = uri.startsWith(_serverContextPath + "guest/start");
            String csrfMethod = guestStart ? "POST" : method;
            boolean allowed = uri.startsWith(_serverContextPath + "guest") || uri.startsWith(_serverContextPath + "lookChecks")
                    || uri.startsWith(_serverContextPath + "bugReports") || uri.startsWith(_serverContextPath + "metrics")
                    || uri.startsWith(_serverContextPath + "deploy")
                    ? (uri.startsWith(_serverContextPath + "deploy") || _originPolicy.allowsOnlyFromOurPages(csrfMethod, origin, referer))
                    : _originPolicy.allows(method, origin, referer);
            if (!allowed)
                throw new HttpProcessingException(403);

            // These APIs are protected by same Origin protection
            if (uri.startsWith(_serverContextPath + "hall")) {
                _hallRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 4), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "deck")) {
                _deckRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 4), request, context,
                        responseWriter, remoteIp);
            } else if (_loginRequestHandler != null && uri.startsWith(_serverContextPath + "login")) {
                // CI integration test only (CLASSIC_SIGNIN_ENABLED=true); see _loginRequestHandler.
                _loginRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 5), request, context,
                        responseWriter, remoteIp);
            } else if (_testAccountRegisterHandler != null && uri.startsWith(_serverContextPath + "register")) {
                // Test server only (TEST_ACCOUNTS_ENABLED=true, #1476); see _testAccountRegisterHandler.
                _testAccountRegisterHandler.handleRequest(uri.substring(_serverContextPath.length() + 8), request, context,
                        responseWriter, remoteIp);
            } else if (_testAccountRegisterHandler != null && uri.startsWith(_serverContextPath + "testAccounts")) {
                // Lets the sign-in page show the test-account form (#1476). 404 everywhere else.
                responseWriter.writeXmlResponse(null);
            } else if (uri.startsWith(_serverContextPath + "login") || uri.startsWith(_serverContextPath + "register")) {
                // #264: Play's own password sign-in and sign-up are closed. Everyone signs in and signs up at
                // swccg.com/login (OIDC); the sign-in service checks passwords through the signed internal API.
                throw new HttpProcessingException(404);
            } else if (uri.startsWith(_serverContextPath + "replay")) {
                _replayRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 6), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "lr-event")) {
                _lrEventRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "lr-event".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "friend")) {
                if (!sabaccEnabled())
                    throw new HttpProcessingException(404);
                _friendRequestHandler.handleRequest(new io.netty.handler.codec.http.QueryStringDecoder(uri).path().substring(_serverContextPath.length() + "friend".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "fullTable")) {
                if (!sabaccEnabled())
                    throw new HttpProcessingException(404);
                _fullTableRequestHandler.handleRequest(new io.netty.handler.codec.http.QueryStringDecoder(uri).path().substring(_serverContextPath.length() + "fullTable".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "freeTable")) {
                if (!freeTableEnabled())
                    throw new HttpProcessingException(404);
                _freeTableRequestHandler.handleRequest(new io.netty.handler.codec.http.QueryStringDecoder(uri).path().substring(_serverContextPath.length() + "freeTable".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "raceTable")) {
                if (!podraceEnabled())
                    throw new HttpProcessingException(404);
                _raceTableRequestHandler.handleRequest(new io.netty.handler.codec.http.QueryStringDecoder(uri).path().substring(_serverContextPath.length() + "raceTable".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "wompHunt")) {
                _wompHuntRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "wompHunt".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "sabacc")) {
                // Sabacc (ticket 89): a Beta on Test and Play, off with sabacc.enabled=false
                if (!sabaccEnabled())
                    throw new HttpProcessingException(404);
                _sabaccRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "sabacc".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.equals(_serverContextPath + "story") || uri.startsWith(_serverContextPath + "story/")) {
                _storyRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "story".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "podrace")) {
                if (!podraceEnabled())
                    throw new HttpProcessingException(404);
                _podraceRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "podrace".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "lightsaber")) {
                if (!lightsaberEnabled())
                    throw new HttpProcessingException(404);
                _lightsaberRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "lightsaber".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "asteroids")) {
                if (!asteroidsEnabled())
                    throw new HttpProcessingException(404);
                _asteroidRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "asteroids".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "odds")) {
                if (!oddsEnabled())
                    throw new HttpProcessingException(404);
                _oddsRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "odds".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "senatebattle")) {
                // before "senate", which it starts with
                if (!senateBattleEnabled())
                    throw new HttpProcessingException(404);
                _senateBattleRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "senatebattle".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "senate")) {
                if (!senateEnabled())
                    throw new HttpProcessingException(404);
                _senateRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "senate".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "achievements")) {
                _achievementsRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "achievements".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "gameHistory")) {
                _gameHistoryRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 11), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "cardFacts")) {
                _cardFactsRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "cardFacts".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "metrics")) {
                _metricsRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "metrics".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "bugReports")) {
                _bugReportRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "bugReports".length()), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "calendar")) {
                _calendarRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 8), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "eventHistory")) {
                _eventHistoryRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 12), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "stats")) {
                _serverStatsRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 5), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "playerStats")) {
                _playerStatsRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 11), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "playerCollectionStats")) {
                _collectionRequestHandler.handleRequest(uri.substring(_serverContextPath.length()), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "admin")) {
                _adminRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 5), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "chat")) {
                _chatRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 4), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "collection")) {
                _collectionRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 10), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "announcement")) {
                _announcementRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 12), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "deploy")) {
                _deployRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 6), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "notices")) {
                _noticeRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 7), request, context,
                        responseWriter, remoteIp);
            } else if (uri.equals(_serverContextPath + "credits")) {
                _creditsRequestHandler.handleRequest("", request, context, responseWriter, remoteIp);
            } else if (uri.equals(_serverContextPath + "looks") || uri.startsWith(_serverContextPath + "looks/")) {
                _looksRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 5), request, context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "delivery")) {
                _deliveryRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 8), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "game")) {
                _gameRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 4), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "league")) {
                _leagueRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 6), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "merchant")) {
                _merchantRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 8), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "tournament")) {
                _tournamentRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 10), request,
                        context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "guest")) {
                _guestRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 5), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "soloDraft")) {
                _soloDraftRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + 9), request, context, responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "watchScenarios")) {
                if (_watchScenarioRequestHandler == null || isPlayHost(request))
                    throw new HttpProcessingException(404);
                _watchScenarioRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "watchScenarios".length()), request, context,
                        responseWriter, remoteIp);
            } else if (uri.startsWith(_serverContextPath + "lookChecks")) {
                if (_lookCheckRequestHandler == null || isPlayHost(request))
                    throw new HttpProcessingException(404);
                _lookCheckRequestHandler.handleRequest(uri.substring(_serverContextPath.length() + "lookChecks".length()), request, context,
                        responseWriter, remoteIp);
            } else {
                responseWriter.writeError(404);
            }
        }
    }
}
