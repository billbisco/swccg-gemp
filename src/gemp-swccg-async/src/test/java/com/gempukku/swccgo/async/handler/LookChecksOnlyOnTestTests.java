package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import io.netty.handler.codec.http.FullHttpRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;

/** Look checks need the flag, and even with it a Play host gets nothing: no list, no page, no game. */
public class LookChecksOnlyOnTestTests {
    private static final String LIST = "/gemp-swccg-server/lookChecks";
    private GuestHandlerFixture f;
    private String cookie;

    @BeforeEach
    void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        cookie = f.member("Tester");
    }

    @AfterEach
    void flagOff() throws Exception {
        flag("${GEMP_WATCH_SCENARIOS:-false}");
    }

    private static void flag(String value) throws Exception {
        ApplicationConfiguration.getProperty("watchScenarios.enabled");
        Field field = ApplicationConfiguration.class.getDeclaredField("_properties");
        field.setAccessible(true);
        ((Properties) field.get(null)).setProperty("watchScenarios.enabled", value);
    }

    private RecordingResponseWriter send(FullHttpRequest request, String host) throws Exception {
        request.headers().set("Host", host);
        request.headers().set("Origin", "https://" + host);
        RecordingResponseWriter answer = new RecordingResponseWriter();
        new RootUriRequestHandler(f.context, null).handleRequest(request.uri(), request, f.context, answer, "10.0.0.1");
        return answer;
    }

    private void assertNotFound(FullHttpRequest request, String host) {
        assertEquals(404, assertThrows(HttpProcessingException.class, () -> send(request, host)).getStatus());
    }

    @Test
    public void LookChecksAreNotFoundWithoutTheFlag() throws Exception {
        assertNotFound(Requests.get(LIST, cookie), "test.swccg.com");
        assertNotFound(Requests.post(LIST + "/open", "id=frozen-assets", cookie), "test.swccg.com");
        assertNotFound(Requests.get("/gemp-swccg/lookchecks.html", cookie), "test.swccg.com");
        verifyNoInteractions(f.swccgoServer);
    }

    @Test
    public void LookChecksAreNotFoundOnPlayEvenWithTheFlag() throws Exception {
        flag("true");
        assertNotFound(Requests.get(LIST, cookie), "play.swccg.com");
        assertNotFound(Requests.post(LIST + "/open", "id=frozen-assets", cookie), "play.swccg.com");
        assertNotFound(Requests.post(LIST + "/result", "gameId=1&looksRight=true", cookie), "play.swccg.com");
        assertNotFound(Requests.get("/gemp-swccg/lookchecks.html", cookie), "play.swccg.com");
        verifyNoInteractions(f.swccgoServer);
    }

    @Test
    public void LookChecksAreListedOnTestForASignedInPlayer() throws Exception {
        flag("true");
        RecordingResponseWriter answer = send(Requests.get(LIST, cookie), "test.swccg.com");
        assertTrue(answer.body.contains("\"frozen-assets\""));
        assertEquals(401, assertThrows(HttpProcessingException.class,
                () -> send(Requests.get(LIST, null), "test.swccg.com")).getStatus());
    }

    @Test
    public void LookCheckResultsAreForAdminsOnly() throws Exception {
        flag("true");
        assertEquals(403, assertThrows(HttpProcessingException.class,
                () -> send(Requests.get(LIST + "/results", cookie), "test.swccg.com")).getStatus());
    }
}
