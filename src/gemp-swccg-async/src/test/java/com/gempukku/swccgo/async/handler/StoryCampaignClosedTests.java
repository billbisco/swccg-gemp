package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.achievements.AchievementBoard;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.story.StoryCampaignDAO;
import com.gempukku.swccgo.story.StoryCampaigns;
import io.netty.handler.codec.http.FullHttpRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/** An unfinished story campaign is open on Test; on Play only administrators can tell that it is there. */
public class StoryCampaignClosedTests {
    private static final String STORY = "/gemp-swccg-server/story";
    private GuestHandlerFixture f;

    @BeforeEach
    void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        f.context.put(StoryCampaigns.class, new StoryCampaigns(new StoryCampaignDAO.InMemory()));
        flag("true");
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

    private String admin() {
        when(f.playerDao.getPlayer("Boss")).thenReturn(new Player(8, "Boss", "x", "ua", null, null, null, null));
        return "loggedUser=" + f.loggedUsers.logUser("Boss");
    }

    private void send(FullHttpRequest request, String host) throws Exception {
        request.headers().set("Host", host);
        request.headers().set("Origin", "https://test.swccg.com");
        new RootUriRequestHandler(f.context, null).handleRequest(request.uri(), request, f.context, new RecordingResponseWriter(), "10.0.0.1");
    }

    private void assertNotFound(FullHttpRequest request, String host) {
        assertEquals(404, assertThrows(HttpProcessingException.class, () -> send(request, host)).getStatus());
    }

    @Test
    public void OnPlayAPlayerFindsNothing() throws Exception {
        String player = f.member("Tester");
        for (String flag : new String[]{"true", "false"}) {
            flag(flag);
            assertNotFound(Requests.get(STORY, player), "play.swccg.com");
            assertNotFound(Requests.get(STORY + "/map", player), "play.swccg.com");
            assertNotFound(Requests.get(STORY + "/some-campaign", player), "play.swccg.com");
            assertNotFound(Requests.post(STORY + "/new", "name=Dann&species=rodian&profession=smuggler", player), "play.swccg.com");
        }
        assertNotFound(Requests.get(STORY, player), "another-name.example");
    }

    @Test
    public void OnPlayAnAdministratorCanPlayIt() throws Exception {
        flag("false");
        send(Requests.get(STORY, admin()), "play.swccg.com");
        send(Requests.post(STORY + "/new", "name=Dann&species=rodian&profession=smuggler", admin()), "play.swccg.com");
    }

    @Test
    public void OnTestEveryPlayerCanPlayIt() throws Exception {
        send(Requests.get(STORY, f.member("Tester")), "test.swccg.com");
    }

    @Test
    public void TheAchievementsBoardDoesNotTellEither() {
        List<AchievementBoard.Tile> all = AchievementBoard.tiles(AchievementCatalog.allEntries(), List.of(), "viewer");
        assertEquals(all, AchievementsRequestHandler.withoutClosedCampaign(all, true));
        List<AchievementBoard.Tile> shown = AchievementsRequestHandler.withoutClosedCampaign(all, false);
        assertEquals(all.size() - 7, shown.size());
        assertTrue(shown.stream().noneMatch(tile -> tile.description().contains("Light Side campaign")));
    }
}
