package com.gempukku.swccgo.senatebattle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.senatebattle.Delegation;
import com.gempukku.swccgo.logic.senatebattle.Motion;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.Position;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleScript;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.Senator;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * What is said in one game: the voices of the politicians, the leaders and the Chair from resources/senatebattle/lines.json, and
 * what is said about a motion from motions.json. Nothing is said twice in a game as long as there is something else.
 */
public class SenateBattleDialogue implements SenateBattleScript {
    private static final JSONObject LINES = load();

    private final SenateBattleMotions _motions;
    private final JSONObject _lines;
    private final Set<String> _said = new HashSet<>();

    public SenateBattleDialogue() {
        this(SenateBattleMotions.get(), LINES);
    }

    SenateBattleDialogue(SenateBattleMotions motions, JSONObject lines) {
        _motions = motions;
        _lines = lines;
    }

    /** The headlines that run through the news bar all the time. */
    public static List<String> ticker() {
        return Collections.unmodifiableList(strings(LINES.getJSONArray("ticker")));
    }

    @Override
    public String speaker(SenateBattleTable table, String event, Senator speaker, Random random) {
        return pick(lines("speakers", speaker.getPolitician().name(), event), random);
    }

    @Override
    public String leader(SenateBattleTable table, String event, Delegation side, Random random) {
        return pick(lines("leaders", side.getId(), event), random);
    }

    @Override
    public String chair(SenateBattleTable table, String event, Random random) {
        return pick(lines("chair", null, event), random);
    }

    @Override
    public int banters(Motion motion) {
        return _motions.banters(motion);
    }

    @Override
    public String banter(Motion motion, int pair, Position position, Politician speaker) {
        return spokenBy(speaker, _motions.banter(motion, pair, position));
    }

    @Override
    public String closing(SenateBattleTable table, Motion motion, Position position, Politician speaker, Random random) {
        return spokenBy(speaker, pick(_motions.closing(motion, position), random));
    }

    @Override
    public String torn(SenateBattleTable table, Motion motion, Senator senator, Random random) {
        return spokenBy(senator.getPolitician(), pick(_motions.torn(motion), random));
    }

    /** What a Wookiee says, and what it means; everybody else speaks for themselves. */
    private static String spokenBy(Politician speaker, String line) {
        return line != null && speaker == Politician.YARUA ? "Hrrn. (" + line + ")" : line;
    }

    @Override
    public String headline(Motion motion, boolean carried) {
        return _motions.headline(motion, carried);
    }

    /** The lines for an event; none, and so silence, when some are missing (a test finds that). */
    private List<String> lines(String group, String who, String event) {
        JSONObject voice = _lines.getJSONObject(group);
        if (voice != null && who != null)
            voice = voice.getJSONObject(who);
        return voice == null ? List.of() : strings(voice.getJSONArray(event));
    }

    /** One of these lines, new if there is a new one; null when there are none. */
    private String pick(List<String> lines, Random random) {
        if (lines.isEmpty())
            return null;
        List<String> fresh = new ArrayList<>(lines);
        fresh.removeAll(_said);
        if (fresh.isEmpty())
            fresh = lines;
        String line = fresh.get(random.nextInt(fresh.size()));
        _said.add(line);
        return line;
    }

    static List<String> strings(JSONArray array) {
        List<String> strings = new ArrayList<>();
        for (int i = 0; array != null && i < array.size(); i++)
            strings.add(array.getString(i));
        return strings;
    }

    static JSONObject load() {
        try (InputStream in = SenateBattleDialogue.class.getResourceAsStream("/senatebattle/lines.json")) {
            if (in == null)
                throw new IllegalStateException("There are no lines for the Senate");
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the lines for the Senate", e);
        }
    }
}
