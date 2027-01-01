package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.guest.GuestIdentity;
import com.gempukku.swccgo.guest.GuestMinigames;
import com.gempukku.swccgo.guest.GuestSettings;
import com.gempukku.swccgo.game.SwccgGameMediator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** The minigames over HTTP for somebody without an account (swccg-guild/work#1988). */
public class VisitorMinigameHandlerTests {
    private static final String TOKEN = "ABCDEFGHIJKLMNOPQRSTUVWXYZ123456";
    private static final String GUEST = GuestIdentity.guestIdFor(TOKEN);
    private static final String COOKIE = GuestIdentity.COOKIE + "=" + TOKEN;

    private static GuestHandlerFixture fixture(GuestSettings settings) throws Exception {
        GuestHandlerFixture f = new GuestHandlerFixture(settings);
        f.context.put(GuestMinigames.class, new GuestMinigames(settings, id -> false, System::currentTimeMillis));
        when(f.hall.createPodrace(any(), any(), any(), anyBoolean(), anyBoolean(), anyBoolean())).thenReturn("race1");
        return f;
    }

    private static RecordingResponseWriter race(GuestHandlerFixture f, String cookie) throws Exception {
        RecordingResponseWriter rw = new RecordingResponseWriter();
        new PodraceRequestHandler(f.context).handleRequest("/race", Requests.post("/gemp-swccg-server/podrace/race",
                "racer=anakin&opponent=sebulba&stakes=credits&isPrivate=false", cookie), f.context, rw, "1.2.3.4");
        return rw;
    }

    private static RecordingResponseWriter visit(GuestHandlerFixture f, String cookie) throws Exception {
        RecordingResponseWriter rw = new RecordingResponseWriter();
        new GuestRequestHandler(f.context).handleRequest("/visit", Requests.post("/gemp-swccg-server/guest/visit", "", cookie), f.context, rw, "1.2.3.4");
        return rw;
    }

    @Test
    public void aVisitGivesAGuestIdAndKeepsOneThatIsThere() throws Exception {
        GuestHandlerFixture f = fixture(GuestHandlerFixture.enabled());
        RecordingResponseWriter first = visit(f, null);
        assertTrue(first.body.contains("\"guest\":true"), first.body);
        assertTrue(first.headers.get("set-cookie").startsWith(GuestIdentity.COOKIE + "="));
        assertTrue(visit(f, COOKIE).headers.get("set-cookie").contains(TOKEN));

        RecordingResponseWriter member = visit(f, f.member("luke"));
        assertTrue(member.body.contains("\"loggedIn\":true") && member.body.contains("\"guest\":false"), member.body);
        assertNull(member.headers.get("set-cookie"));
        assertNull(visit(fixture(GuestSettings.defaults()), null).headers.get("set-cookie"), "guests are off");
    }

    @Test
    public void aVisitorRacesForFunAndInPrivateWhateverTheyAskFor() throws Exception {
        GuestHandlerFixture f = fixture(GuestHandlerFixture.enabled());
        assertTrue(race(f, COOKIE).body.contains("race1"));
        verify(f.hall).createPodrace(argThat(p -> GUEST.equals(p.getName())), eq("anakin"), eq("sebulba"), eq(false), eq(true), eq(true));
    }

    @Test
    public void anAccountStillRacesAsItAsks() throws Exception {
        GuestHandlerFixture f = fixture(GuestHandlerFixture.enabled());
        race(f, f.member("luke") + "; " + COOKIE);
        verify(f.hall).createPodrace(argThat(p -> "luke".equals(p.getName())), eq("anakin"), eq("sebulba"), eq(false), eq(false), eq(false));
    }

    @Test
    public void nobodyPlaysWithoutAGuestIdOrWhileGuestsAreOff() throws Exception {
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> race(fixture(GuestHandlerFixture.enabled()), null)).getStatus());
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> race(fixture(GuestSettings.defaults()), COOKIE)).getStatus());
    }

    @Test
    public void aVisitorActsOnlyInTheirOwnGame() throws Exception {
        GuestHandlerFixture f = fixture(GuestHandlerFixture.enabled());
        SwccgGameMediator mine = mock(SwccgGameMediator.class), other = mock(SwccgGameMediator.class);
        when(mine.isPlayerPlaying(GUEST)).thenReturn(true);
        when(f.swccgoServer.getGameById("mine")).thenReturn(mine);
        when(f.swccgoServer.getGameById("other")).thenReturn(other);
        GuestRequestHandler handler = new GuestRequestHandler(f.context);
        assertEquals(GUEST, handler.resolveGameParticipant(Requests.post("/x", "", COOKIE), null, "mine").getName());
        assertEquals(401, assertThrows(HttpProcessingException.class,
                () -> handler.resolveGameParticipant(Requests.post("/x", "", COOKIE), null, "other")).getStatus());
        // Signed up in the middle of the game: it is finished as the visitor they were
        assertEquals(GUEST, handler.resolveGameParticipant(Requests.post("/x", "", f.member("luke") + "; " + COOKIE), null, "mine").getName());
        assertEquals("luke", handler.resolveGameParticipant(Requests.post("/x", "", f.member("luke") + "; " + COOKIE), null, "other").getName());
    }

    @Test
    public void whatAVisitorEarnedIsNamedAndGoesToTheirAccount() throws Exception {
        GuestHandlerFixture f = fixture(GuestHandlerFixture.enabled());
        com.gempukku.swccgo.achievements.MemoryAchievementAwardDAO awards = new com.gempukku.swccgo.achievements.MemoryAchievementAwardDAO();
        f.context.put(com.gempukku.swccgo.achievements.AchievementAwardDAO.class, awards);
        awards.keepForGuest(GUEST, java.util.List.of("lucky"), 5000);
        awards.keepForGuest(GUEST, java.util.List.of("lucky", "wild-card"), 6000);
        assertTrue(visit(f, COOKIE).body.contains("\"earned\":[\"" + com.gempukku.swccgo.achievements.AchievementCatalog.name("lucky") + "\","));
        f.member("luke");
        new GuestRequestHandler(f.context).adoptGuestGamesSafely(f.hall, Requests.post("/x", "", COOKIE), "luke", new java.util.HashMap<>(), "no");
        assertEquals(java.util.Set.of("lucky", "wild-card"), awards.ownedAchievementIds(7));
        assertTrue(visit(f, COOKIE).body.contains("\"earned\":[]"));
    }

    @Test
    public void aFriendSitsDownThroughTheLink() throws Exception {
        GuestHandlerFixture f = fixture(GuestHandlerFixture.enabled());
        when(f.hall.createSabaccTableForTwo(any(), any(), any(), anyBoolean())).thenReturn("table1");
        FriendRequestHandler friends = new FriendRequestHandler(f.context);
        String host = f.member("luke"), guest = f.member("leia");
        String code = com.alibaba.fastjson.JSON.parseObject(friend(f, friends, "/open", "table=rkik&open=false", host).body).getString("code");
        assertTrue(friend(f, friends, "/" + code, null, COOKIE).body.contains("\"host\":\"luke\""), "a visitor sees who waits");
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> friend(f, friends, "/" + code + "/join", "", COOKIE)).getStatus());
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> friend(f, friends, "/open", "table=rkik", COOKIE)).getStatus());
        assertEquals("{\"seats\":[]}", friend(f, friends, "", null, null).body, "a friend's seat is on no list");
        assertTrue(friend(f, friends, "/" + code + "/join", "", guest).body.contains("table1"));
        verify(f.hall).createSabaccTableForTwo(argThat(p -> "luke".equals(p.getName())), argThat(p -> "leia".equals(p.getName())), eq("rkik"), eq(true));
        assertTrue(friend(f, friends, "/" + code, null, host).body.contains("\"gameId\":\"table1\""));
        String stranger = friend(f, friends, "/" + code, null, f.member("han")).body;
        assertTrue(stranger.contains("\"taken\":true") && !stranger.contains("table1"), stranger);
    }

    private static RecordingResponseWriter friend(GuestHandlerFixture f, FriendRequestHandler friends, String uri, String form, String cookie) throws Exception {
        RecordingResponseWriter rw = new RecordingResponseWriter();
        friends.handleRequest(uri, form == null ? Requests.get("/gemp-swccg-server/friend" + uri, cookie) : Requests.post("/gemp-swccg-server/friend" + uri, form, cookie), f.context, rw, "1.2.3.4");
        return rw;
    }
}
