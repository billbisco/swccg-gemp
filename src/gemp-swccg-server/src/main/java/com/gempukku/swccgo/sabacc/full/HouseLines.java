package com.gempukku.swccgo.sabacc.full;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * What is said at a full table. The house's own dealer, who deals and does not play, has lines made for it
 * (resources/sabacc/table-lines.json). The gamblers have those they say as dealers of their own (dealer-lines.json and
 * campaign-lines.json), without the ones that do not fit here.
 */
final class HouseLines {
    /** What a gambler reacts to; the other events of their files belong to a table of their own, or to the campaign. */
    static final Set<String> GAMBLER_EVENTS = Set.of("bet", "dealerWins", "dealerPerfect", "dealerBust", "punterWins", "punterPerfect");

    private static final JSONObject TABLE = load("/sabacc/table-lines.json");
    private static final Map<String, List<Map<String, Object>>> GAMBLERS = gamblers();

    private HouseLines() {
    }

    /** One of this gambler's lines for the event, or null. */
    static Map<String, Object> gambler(String dealerId, String event, Random random) {
        return pick(gamblerLines(dealerId, event), random);
    }

    /** One of the lines of the dealer of this house for the event, or null. */
    static Map<String, Object> dealer(String dealerId, String event, Random random) {
        return pick(lines(TABLE, dealerId, event), random);
    }

    /** All that this gambler may say at such an event. */
    static List<Map<String, Object>> gamblerLines(String dealerId, String event) {
        return GAMBLERS.getOrDefault(dealerId + " " + event, List.of());
    }

    private static Map<String, Object> pick(List<Map<String, Object>> lines, Random random) {
        return lines.isEmpty() ? null : new LinkedHashMap<>(lines.get(random.nextInt(lines.size())));
    }

    private static Map<String, List<Map<String, Object>>> gamblers() {
        JSONArray unfit = TABLE.getJSONArray("notHere");
        Map<String, List<Map<String, Object>>> all = new HashMap<>();
        for (String file : List.of("/sabacc/dealer-lines.json", "/sabacc/campaign-lines.json")) {
            JSONObject read = load(file), dealers = read.getJSONObject("dealers");
            if (dealers == null)
                continue;
            for (String dealer : dealers.keySet())
                for (String event : GAMBLER_EVENTS)
                    for (Map<String, Object> line : lines(read, dealer, event))
                        if (!speaksOfCredits(line) && (unfit == null || !unfit.contains(line.get("say"))))
                            all.computeIfAbsent(dealer + " " + event, key -> new ArrayList<>()).add(line);
        }
        return all;
    }

    /** A full table plays for points. */
    private static boolean speaksOfCredits(Map<String, Object> line) {
        return (line.get("say") + " " + line.get("means")).toLowerCase(Locale.ROOT).contains("credit");
    }

    private static List<Map<String, Object>> lines(JSONObject file, String dealerId, String event) {
        JSONObject dealers = file.getJSONObject("dealers");
        JSONObject mine = dealers != null ? dealers.getJSONObject(dealerId) : null;
        JSONArray lines = mine != null ? mine.getJSONArray(event) : null;
        List<Map<String, Object>> found = new ArrayList<>();
        for (int i = 0; lines != null && i < lines.size(); i++)
            found.add(lines.getJSONObject(i));
        return found;
    }

    private static JSONObject load(String resource) {
        try (InputStream in = HouseLines.class.getResourceAsStream(resource)) {
            return in == null ? new JSONObject() : JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new JSONObject();
        }
    }
}
