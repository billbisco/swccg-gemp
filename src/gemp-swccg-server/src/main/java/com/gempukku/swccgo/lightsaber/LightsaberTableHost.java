package com.gempukku.swccgo.lightsaber;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.achievements.EarnedAchievement;
import com.gempukku.swccgo.achievements.LightsaberAwards;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.lightsaber.DuelEvent;
import com.gempukku.swccgo.logic.lightsaber.Duelist;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTableListener;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Gives the computer's duelist a voice: now and then, when something happens to them, they say one of their lines from
 * resources/lightsaber/lines.json. They always speak at the start and when the match is over; otherwise about every
 * second time, and never twice in an exchange. It also passes on what the rounds won and lost give as achievements.
 */
public class LightsaberTableHost implements LightsaberTableListener {
    private static final JSONObject LINES = loadLines();

    private final Random _random;
    private final JSONObject _lines;
    private Consumer<EarnedAchievement> _awards;
    private int _eventsSeen;
    private String _attack;
    private boolean _lowerWins;
    private int _lastExchange = -1;
    private String _lastSaid;

    public LightsaberTableHost() {
        this(new Random(), LINES);
    }

    LightsaberTableHost(Random random, JSONObject lines) {
        _random = random;
        _lines = lines;
    }

    /** Who is told of each achievement earned, by either duelist. */
    public void setAwards(Consumer<EarnedAchievement> awards) {
        _awards = awards;
    }

    @Override
    public void onDuelEvent(SwccgGame game, LightsaberTable table, String event, String seat) {
        award(table);
        Duelist duelist = table.getDuelist(seat);
        if (duelist == null || !duelist.isAi())
            return;
        JSONObject line = lineFor(duelist.getId(), event, table.getExchange());
        if (line != null)
            table.say(game, seat, line.getString("say"), line.getString("mood"));
    }

    /** Gives the achievements of each round won since the last time. */
    private void award(LightsaberTable table) {
        List<DuelEvent> events = table.getEvents();
        for (; _eventsSeen < events.size(); _eventsSeen++) {
            DuelEvent event = events.get(_eventsSeen);
            if ("attack".equals(event.getType())) {
                _attack = String.valueOf(event.getExtra().get("kind"));
                _lowerWins = false;
            } else if ("lowerWins".equals(event.getType()))
                _lowerWins = true;
            else if ("score".equals(event.getType()) && _awards != null) {
                Duelist winner = table.getDuelist(event.getSeat());
                Duelist loser = winner != null ? table.getOther(winner) : null;
                if (loser != null)
                    for (EarnedAchievement earned : LightsaberAwards.round(_attack, winner.getSeat(), winner.getName(), loser.getSeat(), loser.getName()))
                        // the winner did not have the higher total then
                        if (!_lowerWins || !earned.achievementId().equals(LightsaberAwards.HIGHER) && !earned.achievementId().equals(LightsaberAwards.LOWEST))
                            _awards.accept(earned);
            }
        }
    }

    /** What this duelist says now, or null to stay quiet. */
    JSONObject lineFor(String duelistId, String event, int exchange) {
        boolean over = "win".equals(event) || "lose".equals(event);
        if (!over && (exchange == _lastExchange || (!"start".equals(event) && _random.nextBoolean())))
            return null;
        JSONObject duelists = _lines.getJSONObject("duelists");
        JSONObject mine = duelists != null ? duelists.getJSONObject(duelistId) : null;
        JSONArray lines = mine != null ? mine.getJSONArray(event) : null;
        if (lines == null || lines.isEmpty())
            return null;
        int pick = _random.nextInt(lines.size());
        // not the same words twice running
        if (lines.size() > 1 && lines.getJSONObject(pick).getString("say").equals(_lastSaid))
            pick = (pick + 1) % lines.size();
        JSONObject line = lines.getJSONObject(pick);
        _lastExchange = exchange;
        _lastSaid = line.getString("say");
        return line;
    }

    static JSONObject loadLines() {
        try (InputStream in = LightsaberTableHost.class.getResourceAsStream("/lightsaber/lines.json")) {
            if (in == null)
                return new JSONObject();
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return new JSONObject();
        }
    }
}
