package com.gempukku.swccgo.async.handler;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** #630: Play's sign-in callback line carries the tracking id and the state fingerprint, and ids only. */
public class OidcCallbackLogTests {
    @Test
    public void goodSignInLineHasTrackingIdAndPlayer() {
        assertEquals("sso-callback result=ok tid=0123456789abcdef0123456789abcdef sfp=ba7816bf8f01cfea player=3841",
                OidcRequestHandler.callbackLine("ok", "0123456789abcdef0123456789abcdef", "abc", 3841));
    }

    @Test
    public void refusalLineHasStateFingerprintNotState() {
        String line = OidcRequestHandler.callbackLine("bad_state", null, "abc", null);
        assertEquals("sso-callback result=bad_state tid=- sfp=ba7816bf8f01cfea player=-", line);
        assertFalse(line.contains("=abc"));
    }

    @Test
    public void anythingOddIsReplaced() {
        assertEquals("sso-callback result=other tid=- sfp=- player=-",
                OidcRequestHandler.callbackLine("a b <x>", "name@example.org", "", null));
        assertEquals("sso-callback result=other tid=- sfp=- player=-",
                OidcRequestHandler.callbackLine(null, null, null, null));
    }

    @Test
    public void NobodySignedInLeadsToTheFrontPageEvenWhenAnotherTabAskedToo() throws Exception {
        GuestHandlerFixture f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        OidcRequestHandler handler = new OidcRequestHandler(f.context, new com.gempukku.swccgo.async.oidc.OidcClient(new com.gempukku.swccgo.async.oidc.OidcConfig(
                "https://swccg.com/login", "gemp", "x".repeat(40), "https://swccg.com/play/gemp-swccg-server/oidc/callback", null)));
        //test1: the state is not known any more (a second tab's cookie replaced it), and nobody is signed in
        RecordingResponseWriter answer = new RecordingResponseWriter();
        String query = "callback?error=login_required&state=gone";
        handler.handleRequest(query, Requests.get("/gemp-swccg-server/oidc/" + query, null), f.context, answer, "1.2.3.4");
        org.junit.jupiter.api.Assertions.assertTrue(answer.status == 302 || answer.status == 303, String.valueOf(answer.status));
        //test2: anything else with an unknown state is still refused
        for (String other : new String[]{"callback?code=abc&state=gone", "callback?error=access_denied&state=gone"})
            assertEquals(400, org.junit.jupiter.api.Assertions.assertThrows(com.gempukku.swccgo.async.HttpProcessingException.class, () -> handler.handleRequest(other,
                    Requests.get("/gemp-swccg-server/oidc/" + other, null), f.context, new RecordingResponseWriter(), "1.2.3.4")).getStatus());
    }
}
