package com.gempukku.swccgo.async.handler;

import org.junit.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** One player's tokens on two games list the name twice, never as {"$ref": ...} (#1426 batch 3 check on Test). */
public class LeagueJsonRepeatedNameTests {
    @Test
    public void aRepeatedListIsWrittenOutEachTime() {
        String name = "claudesabacc3";
        List<String> first = new ArrayList<>();
        first.add(name);
        Map<String, Object> a = new LinkedHashMap<>();
        a.put("tokens", first);
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("tokens", first);
        List<Object> games = new ArrayList<>();
        games.add(a);
        games.add(b);
        String json = LongRunningEventRequestHandler.toJson(Map.of("games", games));
        assertFalse(json, json.contains("$ref"));
        assertTrue(json, json.indexOf(name) != json.lastIndexOf(name));
    }
}
