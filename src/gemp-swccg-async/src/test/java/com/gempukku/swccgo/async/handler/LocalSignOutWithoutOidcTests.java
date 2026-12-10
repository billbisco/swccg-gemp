package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import io.netty.handler.codec.http.FullHttpRequest;
import org.junit.jupiter.api.BeforeEach;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test server accounts (#1476) sign in without swccg-login, so the OIDC handler is null there. The hall's Sign out
 * button still posts to /gemp-swccg-server/oidc/logout; that must end the GEMP session instead of answering 404.
 */
public class LocalSignOutWithoutOidcTests {
    private static final String LOGOUT = "/gemp-swccg-server/oidc/logout";
    private GuestHandlerFixture f;
    private RootUriRequestHandler root;

    @BeforeEach
    public void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        root = new RootUriRequestHandler(f.context, null);
    }

    private static int status(ThrowingRequest call) {
        return assertThrows(HttpProcessingException.class, call::run).getStatus();
    }

    private static String header(RecordingResponseWriter rw, String name) {
        for (Map.Entry<String, String> e : rw.headers.entrySet())
            if (e.getKey().equalsIgnoreCase(name))
                return e.getValue();
        return null;
    }

    private interface ThrowingRequest {
        void run() throws Exception;
    }

    @Test
    public void SignOutFromOurHallEndsTheSessionAndLandsOnTheFrontPage() throws Exception {
        String sessionId = f.loggedUsers.logUser("Tester");
        FullHttpRequest request = Requests.post(LOGOUT, "", "loggedUser=" + sessionId);
        request.headers().set("Origin", "https://test.swccg.com");
        RecordingResponseWriter rw = new RecordingResponseWriter();
        root.handleRequest(LOGOUT, request, f.context, rw, "1.2.3.4");

        assertEquals(303, rw.status);
        assertEquals("/", rw.headers.get("Location"));
        String cookie = header(rw, "set-cookie");
        assertTrue(cookie.startsWith("loggedUser=;"), cookie);
        assertTrue(cookie.contains("Max-Age=0"), cookie);
        assertNull(f.loggedUsers.getLoggedUser(sessionId));
    }

    @Test
    public void SignOutFromAnotherSiteIsRefused() {
        String sessionId = f.loggedUsers.logUser("Tester");
        assertEquals(403, status(() -> {
            FullHttpRequest request = Requests.post(LOGOUT, "", "loggedUser=" + sessionId);
            request.headers().set("Origin", "https://evil.example");
            root.handleRequest(LOGOUT, request, f.context, new RecordingResponseWriter(), "1.2.3.4");
        }));
        assertEquals(403, status(() -> root.handleRequest(LOGOUT, Requests.post(LOGOUT, "", null), f.context,
                new RecordingResponseWriter(), "1.2.3.4")));
        assertEquals("Tester", f.loggedUsers.getLoggedUser(sessionId));
    }

    @Test
    public void OtherOidcPathsStayNotFound() {
        assertEquals(404, status(() -> root.handleRequest(LOGOUT, Requests.get(LOGOUT, null), f.context,
                new RecordingResponseWriter(), "1.2.3.4")));
        String start = "/gemp-swccg-server/oidc/start";
        assertEquals(404, status(() -> root.handleRequest(start, Requests.get(start, null), f.context,
                new RecordingResponseWriter(), "1.2.3.4")));
    }
}
