package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.db.PlayerGameSettingsDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.hall.Announcements;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** The announcement pop-up over HTTP: the administrator's form and the players' answers. AdminAuthorizationTests has who may. */
public class AnnouncementRequestTests {
    private static final String URL = "/gemp-swccg-server/";
    private GuestHandlerFixture f;
    private AdminRequestHandler admin;
    private AnnouncementRequestHandler players;
    private String boss, leia;

    @BeforeEach
    public void setup() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        f.context.put(Announcements.class, new Announcements(mock(PlayerGameSettingsDAO.class)));
        admin = new AdminRequestHandler(f.context);
        players = new AnnouncementRequestHandler(f.context);
        leia = f.member("Leia");
        when(f.playerDao.getPlayer("Boss")).thenReturn(new Player(1, "Boss", "x", "au", null, null, null, null));
        boss = "loggedUser=" + f.loggedUsers.logUser("Boss");
    }

    private JsonObject admin(String action, String body) throws Exception {
        var writer = new RecordingResponseWriter();
        admin.handleRequest("/announcement/" + action, Requests.post(URL + "admin/announcement/" + action, body, boss), f.context, writer, null);
        return JsonParser.parseString(writer.body).getAsJsonObject();
    }

    private JsonObject seen(String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        players.handleRequest("", Requests.get(URL + "announcement", cookie), f.context, writer, null);
        return JsonParser.parseString(writer.body).getAsJsonObject();
    }

    private void answer(String how, String id) throws Exception {
        players.handleRequest("/" + how, Requests.post(URL + "announcement/" + how, "id=" + id, leia), f.context, new RecordingResponseWriter(), null);
    }

    private static String form(String text) {
        return "title=News&text=" + text + "&start=&end=" + (System.currentTimeMillis() + 3_600_000);
    }

    @Test
    public void APreviewIsForTheAdministratorOnlyAndAPostForEverybody() throws Exception {
        assertEquals("Hello", admin("preview", form("Hello")).get("text").getAsString());
        assertFalse(seen(leia).has("id"));
        verify(f.hall, never()).refreshEverybody();
        admin("post", form("%3Cscript%3Ex%3C%2Fscript%3E"));
        assertEquals("<script>x</script>", seen(leia).get("text").getAsString());
        verify(f.hall).refreshEverybody();
        admin("end", "x=1");
        assertFalse(seen(leia).has("id"));
    }

    @Test
    public void AnAnswerCountsForThePlayerWhoGaveIt() throws Exception {
        for (String how : new String[]{"read", "later"}) {
            String id = admin("post", form("Hello")).get("id").getAsString();
            assertTrue(seen(leia).has("id"));
            answer(how, id);
            assertFalse(seen(leia).has("id"), how);
            assertTrue(seen(boss).has("id"), how);
        }
    }

    @Test
    public void ABadFormIsAnsweredWithTheReason() throws Exception {
        assertTrue(admin("post", "title=News&text=Hello&start=&end=").get("error").getAsString().contains("end"));
        assertTrue(admin("post", "title=News&text=Hello&start=soon&end=1").get("error").getAsString().contains("time"));
        assertTrue(admin("preview", "x=1").get("error").getAsString().contains("title"));
        assertFalse(seen(leia).has("id"));
    }

    @Test
    public void SignedOutIsRefused() {
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> seen(null)).getStatus());
    }
}
