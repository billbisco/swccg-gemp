package com.gempukku.swccgo.stakes;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.stakes.Stakes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * How often each side of a pairing wins when the computer plays both, from many simulated games (resources
 * podrace/odds.json and lightsaber/odds.json): {"24": {"anakin": {"sebulba": 53.1, ...}, ...}, ...}, the length of the
 * game first, then yours, then theirs, in percent. What a win pays follows from it.
 */
public final class Odds {
    private final JSONObject _wins;

    private Odds(JSONObject wins) {
        _wins = wins;
    }

    public static Odds load(String resource) {
        try (InputStream in = Odds.class.getResourceAsStream(resource)) {
            return new Odds(in == null ? new JSONObject() : JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8)));
        } catch (IOException e) {
            return new Odds(new JSONObject());
        }
    }

    /** The share of games "yours" wins against "theirs", from 0 to 1; a half when the pairing is unknown. */
    public double chance(int length, String yours, String theirs) {
        JSONObject ofLength = _wins.getJSONObject(String.valueOf(length));
        JSONObject mine = ofLength != null ? ofLength.getJSONObject(yours) : null;
        Double percent = mine != null ? mine.getDouble(theirs) : null;
        return percent != null ? percent / 100 : 0.5;
    }

    public double pays(int length, String yours, String theirs) {
        return Stakes.paysFor(chance(length, yours, theirs));
    }
}
