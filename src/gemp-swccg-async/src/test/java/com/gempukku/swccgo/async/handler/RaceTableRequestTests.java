package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.state.SeatLook;
import com.gempukku.swccgo.looks.Looks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** A Podrace for up to eight over HTTP (#2021). */
public class RaceTableRequestTests {
    @TempDir
    File _root;

    private GuestHandlerFixture f;
    private RaceTableRequestHandler _handler;

    @BeforeEach
    public void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        restart();
    }

    private void restart() {
        f.context.put(GameRecorder.class, new GameRecorder(null, null, null, _root));
        _handler = new RaceTableRequestHandler(f.context);
    }

    private JSONObject get(String path, String query, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        _handler.handleRequest(path, Requests.get("/gemp-swccg-server/raceTable" + path + query, cookie), f.context, writer, null);
        return JSON.parseObject(writer.body);
    }

    private JSONObject post(String path, String form, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        _handler.handleRequest(path, Requests.post("/gemp-swccg-server/raceTable" + path, form, cookie), f.context, writer, null);
        return JSON.parseObject(writer.body);
    }

    @Test
    public void thePaintComesWithThePage() throws Exception {
        //test: what a player bought (#2003) is on their Podracer once they look at the race, and only asked for then
        Looks looks = mock(Looks.class);
        when(looks.atTable("Rey", null)).thenReturn(new SeatLook("", "", "", "pod-red-five"));
        f.context.put(Looks.class, looks);
        restart();
        String bill = f.member("Bill"), rey = f.member("Rey"), link = "/" + post("/open", "racer=sebulba&house=1", bill).getString("code");
        post(link + "/sit", "", rey);
        String race = get(link, "", rey).getString("race");
        for (int i = 0; i < 3; i++)
            get(link, "?race=" + race + "&since=0", rey);
        verify(looks, times(1)).atTable("Rey", null);
        List<Object> paints = get(link, "", bill).getJSONArray("seats").stream().map(seat -> ((JSONObject) seat).get("paint")).filter(Objects::nonNull).toList();
        assertEquals(List.of("pod-red-five"), paints);
    }

    @Test
    public void fromTheLinkToTheStart() throws Exception {
        String bill = f.member("Bill"), rey = f.member("Rey");
        String code = post("/open", "racer=sebulba&longRace=true&open=true&house=7", bill).getString("code"), link = "/" + code;
        assertNotNull(f.chatServer.getChatRoom("Podrace " + code));
        //test1: it is on the list, and somebody without a seat sees who races and nothing else
        assertEquals(code, get("", "", null).getJSONArray("tables").getJSONObject(0).getString("code"));
        JSONObject door = get(link, "", rey);
        assertEquals("Rey", door.getString("viewer"));
        assertFalse(door.containsKey("seats"));
        assertFalse(get(link, "", null).containsKey("viewer"), "a visitor needs an account");
        assertEquals(401, assertThrows(HttpProcessingException.class, () -> post(link + "/sit", "", null)).getStatus());
        assertEquals(400, assertThrows(HttpProcessingException.class, () -> post("/open", "racer=maul", bill)).getStatus());
        //test2: the friend sits down, and the host starts
        JSONObject view = post(link + "/sit", "", rey);
        assertEquals(8, view.getJSONArray("seats").size());
        assertEquals(49, view.getIntValue("target"));
        assertEquals("grid", post(link + "/start", "", rey).getString("phase"), "only the host starts");
        view = post(link + "/start", "", bill);
        assertEquals("draw", view.getString("phase"));
        assertEquals(1, view.getJSONArray("events").size());
        //test3: only what is new of the race the page shows, all of another one
        assertEquals(0, get(link, "?race=" + view.getString("race") + "&since=1", bill).getJSONArray("events").size());
        assertEquals(1, get(link, "?race=5&since=1", bill).getJSONArray("events").size());
        //test4: there again after a restart, with its chat; no address gives the record or a replay of a race that is on
        f.chatServer.destroyChatRoom("Podrace " + code);
        restart();
        assertEquals("draw", get(link, "", rey).getString("phase"));
        assertNotNull(f.chatServer.getChatRoom("Podrace " + code));
        String id = new File(_root, "records").list((dir, name) -> name.endsWith(".log.gz"))[0].replace(".log.gz", "");
        for (String path : new String[]{"/replay/" + id, "/replay/records", "/NOCODE"})
            assertEquals(404, assertThrows(HttpProcessingException.class, () -> get(path, "", bill)).getStatus());
        //test5: who leaves is out, and sees the door again
        assertTrue(post(link + "/leave", "", rey).getBooleanValue("left"));
        assertFalse(get(link, "", rey).containsKey("seats"));
    }
}
