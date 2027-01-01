package com.gempukku.swccgo.asteroid;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.asteroid.AsteroidTableListener;
import com.gempukku.swccgo.logic.asteroid.Dogfighter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * Gives the computer's pilot a voice: now and then they say one of their lines from resources/asteroids/lines.json, always
 * at the start and the end, and never twice in a turn.
 */
public class AsteroidPilots implements AsteroidTableListener {
    private static final JSONObject LINES = load();

    private final Random _random;
    private int _lastTurn = -1;

    public AsteroidPilots() {
        this(new Random());
    }

    AsteroidPilots(Random random) {
        _random = random;
    }

    @Override
    public void onDogfightEvent(SwccgGame game, AsteroidTable table, String event, Dogfighter pilot) {
        if (!pilot.isAi())
            return;
        boolean always = "start".equals(event) || "win".equals(event) || "lose".equals(event);
        if (!always && (table.getTurn() == _lastTurn || _random.nextInt(3) == 0))
            return;
        String line = line(pilot.getId(), event);
        if (line == null)
            return;
        _lastTurn = table.getTurn();
        table.say(game, pilot, line);
    }

    /** One of the lines of a pilot for an event, or null. */
    String line(String pilot, String event) {
        JSONObject lines = LINES.getJSONObject(pilot);
        JSONArray choices = lines != null ? lines.getJSONArray(event) : null;
        return choices == null || choices.isEmpty() ? null : choices.getString(_random.nextInt(choices.size()));
    }

    private static JSONObject load() {
        try (InputStream in = AsteroidPilots.class.getResourceAsStream("/asteroids/lines.json")) {
            return in == null ? new JSONObject() : JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new JSONObject();
        }
    }
}
