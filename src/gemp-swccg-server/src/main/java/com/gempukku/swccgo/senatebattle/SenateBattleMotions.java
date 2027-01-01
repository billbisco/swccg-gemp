package com.gempukku.swccgo.senatebattle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.senatebattle.Issue;
import com.gempukku.swccgo.logic.senatebattle.Motion;
import com.gempukku.swccgo.logic.senatebattle.Position;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The motions the Senate votes on, with what is said about each (resources/senatebattle/motions.json). */
public final class SenateBattleMotions {
    private static final SenateBattleMotions INSTANCE = load();

    private final Map<String, Motion> _motions = new LinkedHashMap<>();
    private final Map<String, JSONObject> _words = new LinkedHashMap<>();

    private SenateBattleMotions(JSONArray list) {
        for (int i = 0; i < list.size(); i++) {
            JSONObject data = list.getJSONObject(i);
            Motion motion = new Motion(data.getString("id"), data.getString("blueprintId"), data.getString("title"), Issue.valueOf(data.getString("issue")),
                    data.getString("resolution"));
            if (_motions.put(motion.id(), motion) != null)
                throw new IllegalStateException("There are two motions " + motion.id());
            _words.put(motion.id(), data);
        }
    }

    public static SenateBattleMotions get() {
        return INSTANCE;
    }

    /** All motions, in the order of the file: what a game draws from. */
    public List<Motion> all() {
        return List.copyOf(_motions.values());
    }

    /** The motion with this id, or null. */
    public Motion byId(String id) {
        return _motions.get(id);
    }

    /** How many exchanges there are about a motion. */
    int banters(Motion motion) {
        JSONArray banter = words(motion).getJSONArray("banter");
        return banter == null ? 0 : banter.size();
    }

    /** One half of an exchange: the one for the motion speaks, the one against it answers. */
    String banter(Motion motion, int pair, Position position) {
        return words(motion).getJSONArray("banter").getJSONArray(pair).getString(position == Position.FOR ? 0 : 1);
    }

    List<String> closing(Motion motion, Position position) {
        JSONObject closing = words(motion).getJSONObject("closing");
        return closing == null ? List.of() : SenateBattleDialogue.strings(closing.getJSONArray(position.getId()));
    }

    String headline(Motion motion, boolean carried) {
        return words(motion).getString(carried ? "carried" : "defeated");
    }

    private JSONObject words(Motion motion) {
        return _words.get(motion.id());
    }

    private static SenateBattleMotions load() {
        try (InputStream in = SenateBattleMotions.class.getResourceAsStream("/senatebattle/motions.json")) {
            if (in == null)
                throw new IllegalStateException("There are no motions for the Senate");
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the motions for the Senate", e);
        }
    }

    static SenateBattleMotions parse(String json) {
        return new SenateBattleMotions(JSON.parseObject(json).getJSONArray("motions"));
    }
}
