package com.gempukku.swccgo.freetable;

import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The free tables of a server (#2017): there again after a restart, and not for ever. */
public class FreeTablesTests {
    private long _now = 1_800_000_000_000L;
    private final List<String> _open = new ArrayList<>();

    private FreeTables server(File folder) {
        return new FreeTables(FreeTableTests.KINDS, () -> _now, folder, _open::add, _open::remove);
    }

    private static List<String> deck() {
        List<String> cards = new ArrayList<>();
        for (int i = 1; i <= 60; i++)
            cards.add("1_" + i);
        return cards;
    }

    @Test
    public void aTableIsThereAgainAfterARestart(@TempDir File folder) {
        FreeTables tables = server(folder);
        FreeTable table = tables.open("Bill", false);
        assertTrue(table.sit("Lisa", _now));
        assertNull(table.bringDeck("Bill", deck(), List.of(), _now));
        JSONObject draw = new JSONObject(java.util.Map.of("do", "put", "p", table.view("Bill", null, _now).getJSONArray("things").getJSONObject(0).getString("i"), "k", 7, "to", "hand", "n", "1"));
        assertNull(table.act("Bill", draw, _now));
        String at = table.view("Bill", null, _now).getString("at");
        tables.flush();

        //test1: the same seats and cards, in the same order; the hand too
        FreeTable again = server(folder).find(table.code().toLowerCase());
        assertEquals(List.of("Bill", "Lisa"), again.people());
        assertEquals(table.allCards(), again.allCards());
        //test2: a page from before gets everything anew, and its last step is not done twice
        JSONObject view = again.view("Bill", at, _now);
        assertTrue(view.getBooleanValue("whole"));
        assertEquals(7, view.getJSONArray("hand").size());
        assertNull(again.act("Bill", draw, _now));
        assertEquals(7, again.view("Bill", null, _now).getJSONArray("hand").size());
    }

    @Test
    public void aTableThatNobodyLooksAtRestsInItsFileAndGoesInTheEnd(@TempDir File folder) {
        FreeTables tables = server(folder);
        String code = tables.open("Bill", true).code();
        assertEquals(List.of(code), _open);
        assertEquals(1, tables.waiting().size());
        tables.flush();
        _now += FreeTables.REST_MS + 1;
        assertEquals(0, tables.waiting().size());
        assertEquals(List.of(), _open);
        assertEquals(List.of(code), new ArrayList<>(tables.of("Bill").keySet()));
        assertNotNull(tables.find(code));
        assertEquals(List.of(code), _open);
        _now += FreeTables.KEPT_MS + 1;
        assertNull(tables.find(code));
        tables.flush();
        assertEquals(0, folder.list().length);
    }

    @Test
    public void aTableWithoutPeopleIsGoneAndNobodyHasTooMany(@TempDir File folder) {
        FreeTables tables = server(folder);
        List<FreeTable> mine = new ArrayList<>();
        for (int i = 0; i < FreeTables.EACH; i++)
            mine.add(tables.open("Bill", false));
        assertNull(tables.open("Bill", false));
        assertNull(mine.get(0).act("Bill", new JSONObject(java.util.Map.of("do", "getUp")), _now));
        tables.leftEmpty(mine.get(0));
        assertNull(tables.find(mine.get(0).code()));
        assertNotNull(tables.open("Bill", false));
        tables.flush();
        assertEquals(FreeTables.EACH, folder.list((dir, name) -> name.endsWith(".json.gz")).length);
    }

    @Test
    public void aNewNameIsTheNameAtTheTable(@TempDir File root) throws Exception {
        File folder = new File(root, FreeTables.FOLDER);
        FreeTables tables = server(folder);
        FreeTable table = tables.open("Bill", false);
        com.gempukku.swccgo.game.KeptGameNames.rewrite(root, 1, "Bill", 1, "Mynock 1", List.of());
        assertEquals(List.of("Mynock 1"), table.people());
        assertEquals("Mynock 1", table.host());
        assertFalse(table.save().toJSONString().contains("Bill"));
        //test1: also in a file that can't be read by a server that doesn't run: nothing is lost
        Files.write(new File(folder, "BROKEN.json.gz").toPath(), new byte[]{1, 2, 3});
        assertNull(server(folder).find("BROKEN"));
        assertTrue(new File(folder, "BROKEN.json.gz").isFile());
    }
}
