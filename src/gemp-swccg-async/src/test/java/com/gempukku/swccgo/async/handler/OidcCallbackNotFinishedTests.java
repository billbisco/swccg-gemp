package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.oidc.OidcClient;
import com.gempukku.swccgo.async.oidc.OidcConfig;
import com.gempukku.swccgo.async.oidc.PendingStarts;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A sign-in callback that can't sign anybody in never ends on a bare error: the hall for a browser that is signed in
 * already, a page with a button to start again for anybody else.
 */
public class OidcCallbackNotFinishedTests {
    private static final String ISSUER = "https://swccg.com/login";
    private static final String BIND = "b".repeat(43);

    private GuestHandlerFixture f;
    private OidcRequestHandler oidc;
    private final List<LogEvent> logged = new ArrayList<>();
    private AbstractAppender appender;
    private Level level;

    @BeforeEach
    public void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        oidc = new OidcRequestHandler(f.context, new OidcClient(new OidcConfig(ISSUER, "gemp-play", "x".repeat(40),
                "https://swccg.com/play/gemp-swccg-server/oidc/callback", "/play/hall.html")));
        appender = new AbstractAppender("callback-test", null, null, true, Property.EMPTY_ARRAY) {
            @Override
            public void append(LogEvent event) {
                logged.add(event.toImmutable());
            }
        };
        appender.start();
        Logger logger = (Logger) LogManager.getLogger(OidcRequestHandler.class);
        level = logger.getLevel();
        logger.setLevel(Level.INFO);
        logger.addAppender(appender);
    }

    @AfterEach
    public void tearDown() {
        Logger logger = (Logger) LogManager.getLogger(OidcRequestHandler.class);
        logger.removeAppender(appender);
        logger.setLevel(level);
    }

    private RecordingResponseWriter callback(String query, String cookie) throws Exception {
        RecordingResponseWriter rw = new RecordingResponseWriter();
        oidc.handleRequest("callback", Requests.get("/gemp-swccg-server/oidc/callback?" + query, cookie), f.context, rw, "1.2.3.4");
        return rw;
    }

    /** A sign-in this browser started, waiting for its callback. */
    @SuppressWarnings("unchecked")
    private void started(String state) throws Exception {
        Field pending = OidcRequestHandler.class.getDeclaredField("_pending");
        pending.setAccessible(true);
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(BIND.getBytes()));
        assertTrue(((PendingStarts<OidcRequestHandler.Pending>) pending.get(oidc)).put(state,
                new OidcRequestHandler.Pending("nonce", "verifier", hash), "1.2.3.4", System.currentTimeMillis()));
    }

    private static void assertStartAgainPage(RecordingResponseWriter answer) {
        assertEquals(200, answer.status);
        assertNull(answer.headers.get("Location"));
        assertEquals("text/html; charset=UTF-8", answer.headers.get("content-type"));
        assertEquals("no-store", answer.headers.get("Cache-Control"));
        assertTrue(answer.body.contains("Sign-in did not finish"));
        assertTrue(answer.body.contains("href=\"/play/gemp-swccg-server/oidc/start\""));
        //no automatic retry of any kind
        assertFalse(answer.body.contains("<script") || answer.body.toLowerCase().contains("http-equiv"));
    }

    @Test
    public void AUsedOrUnknownStateShowsAPageWithAButton() throws Exception {
        //test1: what the player met on 26 December 2026: the state is used, and the sign-in service says server_error
        //test2: reloading gives the same page
        for (int i = 0; i < 2; i++)
            assertStartAgainPage(callback("error=server_error&state=gone&iss=https%3A%2F%2Fswccg.com%2Flogin", null));
        //test3: every other callback that can't be matched
        for (String query : new String[]{"", "state=gone", "code=abc&state=gone", "error=access_denied&state=gone"})
            assertStartAgainPage(callback(query, null));
        //test4: a warning with the reason each time, never an error
        assertEquals(6, logged.size());
        for (LogEvent e : logged)
            assertEquals(Level.WARN, e.getLevel());
        assertTrue(logged.get(0).getMessage().getFormattedMessage().startsWith("sso-callback result=bad_state:server_error "));
        assertTrue(logged.get(3).getMessage().getFormattedMessage().startsWith("sso-callback result=bad_state "));
    }

    @Test
    public void SomebodySignedInGoesToTheHall() throws Exception {
        String cookie = f.member("Rey Sky");
        for (String query : new String[]{"error=server_error&state=gone", "code=abc&state=gone", "state=gone"}) {
            RecordingResponseWriter answer = callback(query, cookie);
            assertEquals(302, answer.status);
            assertEquals("/play/hall.html", answer.headers.get("Location"));
        }
        //test2: a cookie of a session that is over is not a sign-in
        assertStartAgainPage(callback("error=server_error&state=gone", "loggedUser=stale"));
    }

    @Test
    public void ErrorsOfASignInThisBrowserStarted() throws Exception {
        String bind = OidcRequestHandler.BIND_COOKIE + "=" + BIND, iss = "&iss=https%3A%2F%2Fswccg.com%2Flogin";
        //test1: an error answer, an answer without a code and one from another issuer
        started("s1");
        assertStartAgainPage(callback("error=server_error&state=s1" + iss, bind));
        started("s2");
        assertStartAgainPage(callback("state=s2" + iss, bind));
        started("s3");
        assertStartAgainPage(callback("code=abc&state=s3&iss=https%3A%2F%2Fevil.example", bind));
        assertTrue(logged.get(0).getMessage().getFormattedMessage().startsWith("sso-callback result=error:server_error "));
        assertTrue(logged.get(1).getMessage().getFormattedMessage().startsWith("sso-callback result=bad_code "));
        assertTrue(logged.get(2).getMessage().getFormattedMessage().startsWith("sso-callback result=iss_mismatch "));
        //test2: signed in already: the hall
        started("s4");
        assertEquals("/play/hall.html", callback("error=access_denied&state=s4" + iss, bind + "; " + f.member("Rey Sky")).headers.get("Location"));
    }

    @Test
    public void NothingFromTheRequestIsShownOrLogged() throws Exception {
        String evil = "%3Cscript%3Ealert(1)%3C%2Fscript%3E%0Aforged";
        RecordingResponseWriter answer = callback("error=" + evil + "&error_description=" + evil + "&state=" + evil + "&code=" + evil, null);
        assertStartAgainPage(answer);
        assertFalse(answer.body.contains("alert") || answer.body.contains("forged"));
        String line = logged.get(0).getMessage().getFormattedMessage();
        assertTrue(line.startsWith("sso-callback result=bad_state:other "), line);
        assertFalse(line.contains("forged"));
    }

    @Test
    public void TheButtonFollowsWherePlayLives() {
        String page = OidcRequestHandler.notFinishedPage("https://test.swccg.com/gemp-swccg-server/oidc/callback");
        assertTrue(page.contains("href=\"/gemp-swccg-server/oidc/start\""));
        assertTrue(page.contains("href=\"/gemp-swccg/css/gemp-001/index.css\""));
    }
}
