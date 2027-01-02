package com.gempukku.swccgo.podrace;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.podrace.PodraceRacer;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.podrace.PodraceTableListener;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * Gives the computer's racer a voice: now and then, when something happens to them, they say one of their lines from
 * resources/podrace/lines.json. They always speak on the grid and when the race is over; otherwise about every second
 * time, and never twice in a leg.
 */
public class PodraceTableHost implements PodraceTableListener {
    private static final JSONObject LINES = loadLines();

    private final Random _random;
    private final JSONObject _lines;
    private int _lastLeg = -1;
    private String _lastSaid;

    public PodraceTableHost() {
        this(new Random(), LINES);
    }

    PodraceTableHost(Random random, JSONObject lines) {
        _random = random;
        _lines = lines;
    }

    @Override
    public void onRaceEvent(SwccgGame game, PodraceTable table, String event, String seat) {
        PodraceRacer racer = table.getRacer(seat);
        if (racer == null || !racer.isAi())
            return;
        JSONObject line = lineFor(racer.getRacerId(), event, table.getLeg());
        if (line != null)
            table.say(game, seat, line.getString("say"), line.getString("means"), line.getString("mood"));
    }

    /** What this racer says now, or null to stay quiet. */
    JSONObject lineFor(String racerId, String event, int leg) {
        boolean over = "win".equals(event) || "lose".equals(event);
        if (!over && (leg == _lastLeg || (!"grid".equals(event) && _random.nextBoolean())))
            return null;
        JSONObject racers = _lines.getJSONObject("racers");
        JSONObject mine = racers != null ? racers.getJSONObject(racerId) : null;
        JSONArray lines = mine != null ? mine.getJSONArray(event) : null;
        if (lines == null || lines.isEmpty())
            return null;
        int pick = _random.nextInt(lines.size());
        // not the same words twice running
        if (lines.size() > 1 && lines.getJSONObject(pick).getString("say").equals(_lastSaid))
            pick = (pick + 1) % lines.size();
        JSONObject line = lines.getJSONObject(pick);
        _lastLeg = leg;
        _lastSaid = line.getString("say");
        return line;
    }

    public static JSONObject loadLines() {
        try (InputStream in = PodraceTableHost.class.getResourceAsStream("/podrace/lines.json")) {
            if (in == null)
                return new JSONObject();
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new JSONObject();
        }
    }
}
