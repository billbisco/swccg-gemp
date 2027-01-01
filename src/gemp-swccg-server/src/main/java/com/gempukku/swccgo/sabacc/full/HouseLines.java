package com.gempukku.swccgo.sabacc.full;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** The lines of the house's gamblers at a full table: those they have as dealers (resources/sabacc/dealer-lines.json). */
final class HouseLines {
    private static final JSONObject LINES = load();

    private HouseLines() {
    }

    /** One of this gambler's lines for the event, or null. */
    static Map<String, Object> pick(String dealerId, String event, Random random) {
        JSONObject dealers = LINES.getJSONObject("dealers");
        JSONObject mine = dealers != null ? dealers.getJSONObject(dealerId) : null;
        JSONArray lines = mine != null ? mine.getJSONArray(event) : null;
        return lines == null || lines.isEmpty() ? null : new LinkedHashMap<>(lines.getJSONObject(random.nextInt(lines.size())));
    }

    private static JSONObject load() {
        try (InputStream in = HouseLines.class.getResourceAsStream("/sabacc/dealer-lines.json")) {
            return in == null ? new JSONObject() : JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new JSONObject();
        }
    }
}
