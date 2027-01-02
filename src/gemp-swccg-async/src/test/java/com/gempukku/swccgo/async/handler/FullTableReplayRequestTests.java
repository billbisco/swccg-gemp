package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.sabacc.full.FullTable;
import com.gempukku.swccgo.sabacc.full.FullTableRecords;
import com.gempukku.swccgo.sabacc.full.FullTables;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/** The sabacc tables for up to eight over HTTP: there again after a restart, and watched when they are over (#1902). */
public class FullTableReplayRequestTests {
    @TempDir
    File _root;

    private GuestHandlerFixture f;
    private long _now = 1_800_000_000_000L;

    @BeforeEach
    public void setUp() throws Exception {
        f = new GuestHandlerFixture(GuestHandlerFixture.enabled());
        restart();
    }

    private void restart() {
        f.context.put(GameRecorder.class, new GameRecorder(null, null, null, _root));
    }

    private JSONObject get(FullTableRequestHandler handler, String path, String query, String cookie) throws Exception {
        var writer = new RecordingResponseWriter();
        handler.handleRequest(path, Requests.get("/gemp-swccg-server/fullTable" + path + query, cookie), f.context, writer, null);
        return JSON.parseObject(writer.body);
    }

    private String onlyRecord() {
        return new File(_root, "records").list((dir, name) -> name.endsWith(".log.gz"))[0].replace(".log.gz", "");
    }

    @Test
    public void aTableIsThereAgainAfterARestart() throws Exception {
        String bill = f.member("Bill");
        var writer = new RecordingResponseWriter();
        new FullTableRequestHandler(f.context).handleRequest("/open",
                Requests.post("/gemp-swccg-server/fullTable/open", "house=rkik&open=false&gamblers=3", bill), f.context, writer, null);
        String code = JSON.parseObject(writer.body).getString("code");
        //test1: another handler, as after a restart: the same seat at the same table, and its chat
        f.chatServer.destroyChatRoom("Sabacc " + code);
        restart();
        FullTableRequestHandler again = new FullTableRequestHandler(f.context);
        JSONObject view = get(again, "/" + code, "", bill);
        assertEquals(4, view.getJSONArray("seats").size());
        assertNotNull(view.get("me"));
        assertNotNull(f.chatServer.getChatRoom("Sabacc " + code));
        //test2: nobody watches it while it goes on, and no address gives the record
        String id = onlyRecord();
        for (String path : new String[]{"/replay/" + id, "/replay/records", "/replay/" + id + ".log"})
            assertEquals(404, assertThrows(HttpProcessingException.class, () -> get(again, path, "", bill)).getStatus());
        //test3: the cards play another way after an update: whoever comes back reads why the table is gone
        File log = new File(_root, "records/" + id + ".log.gz");
        String steps;
        try (var in = new GZIPInputStream(Files.newInputStream(log.toPath()))) {
            steps = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        var changed = new ByteArrayOutputStream();
        try (var out = new GZIPOutputStream(changed)) {
            out.write((steps + "Bill\tdraw 1\t0000\n").getBytes(StandardCharsets.UTF_8));
        }
        Files.write(log.toPath(), changed.toByteArray());
        restart();
        assertEquals(FullTableRecords.CANT_GO_ON, get(new FullTableRequestHandler(f.context), "/" + code, "", bill).getString("stopped"));
    }

    @Test
    public void whoHasTheLinkWatchesATableThatIsOver() throws Exception {
        FullTableRecords records = ((GameRecorder) f.context.get(GameRecorder.class)).fullTables();
        FullTables tables = new FullTables(() -> _now, table -> records.closed(table, _now), records);
        FullTable table = tables.open("Bill", "doallyn", true, 2);
        for (int i = 0; i < 400; i++) {
            _now += 1500;
            Map<String, Object> view = table.view("Bill", _now);
            if (view.get("me").equals(view.get("turn")))
                if (!table.bet("Bill", 2, _now))
                    table.draw("Bill", i % 3 == 0, _now);
        }
        table.leave("Bill", _now);
        _now += 3_600_000;
        assertNull(tables.find(table.code()));
        //test1: no sign-in; the view that is asked for, else the public one
        FullTableRequestHandler handler = new FullTableRequestHandler(f.context);
        String id = onlyRecord();
        JSONObject mine = get(handler, "/replay/" + id, "?view=Bill", null), all = get(handler, "/replay/" + id, "", null);
        assertEquals("Bill", mine.getString("view"));
        assertEquals("~public", all.getString("view"));
        assertEquals(mine.getJSONArray("frames").size(), all.getJSONArray("frames").size());
        //test2: a spectator sees nobody's hand before it is turned over
        assertTrue(mine.toJSONString().contains("\"total\":") && mine.toJSONString().contains("\"deck\":"));
        assertFalse(all.toJSONString().contains("\"deck\":"));
    }
}
