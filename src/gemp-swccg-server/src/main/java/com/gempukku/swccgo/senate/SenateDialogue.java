package com.gempukku.swccgo.senate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.senate.Delegate;
import com.gempukku.swccgo.logic.senate.Delegation;
import com.gempukku.swccgo.logic.senate.Politician;
import com.gempukku.swccgo.logic.senate.SenateScript;
import com.gempukku.swccgo.logic.senate.SenateTable;
import com.gempukku.swccgo.logic.senate.Tone;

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
 * What is said in one debate, from resources/senate/lines.json: every politician has a voice, every motion its arguments,
 * and every accusation one comeback that fits. Nothing is said twice in a match as long as there is something else.
 */
public class SenateDialogue implements SenateScript {
    private static final JSONObject LINES = load();

    private final JSONObject _lines;
    private final Set<String> _said = new HashSet<>();

    public SenateDialogue() {
        this(LINES);
    }

    SenateDialogue(JSONObject lines) {
        _lines = lines;
    }

    @Override
    public String speech(SenateTable table, Delegate speaker, Tone tone, Random random) {
        JSONObject voice = _lines.getJSONObject("speakers").getJSONObject(speaker.getPolitician().name());
        List<String> own = strings(voice.getJSONArray(tone.getId()));
        // the arguments about the motion itself go with a case; Yarua makes them in his own way
        if (tone == Tone.CASE && speaker.getPolitician() != Politician.YARUA && table.getMotion() != null) {
            boolean proposes = table.getProposer().getFloor().contains(speaker);
            List<String> arguments = strings(_lines.getJSONObject("motions").getJSONObject(table.getMotion().name()).getJSONArray(proposes ? "for" : "against"));
            arguments.removeAll(_said);
            if (!arguments.isEmpty() && (random.nextInt(3) > 0 || _said.containsAll(own)))
                return pick(arguments, random);
        }
        return pick(own, random);
    }

    @Override
    public Accusation accusation(SenateTable table, Delegate accuser, Delegate accused, Random random) {
        JSONArray all = _lines.getJSONArray("accusations"), against = _lines.getJSONObject("accusationsAgainst").getJSONArray(accused.getPolitician().name());
        List<JSONObject> choice = new ArrayList<>();
        for (JSONArray list : new JSONArray[]{random.nextInt(3) == 0 ? against : null, all}) {
            for (int i = 0; list != null && i < list.size(); i++)
                if (!_said.contains(list.getJSONObject(i).getString("say")))
                    choice.add(list.getJSONObject(i));
            if (!choice.isEmpty())
                break;
        }
        if (choice.isEmpty())
            for (int i = 0; i < all.size(); i++)
                choice.add(all.getJSONObject(i));
        JSONObject chosen = choice.get(random.nextInt(choice.size()));
        _said.add(chosen.getString("say"));
        Set<String> comebacks = new HashSet<>();
        List<String> answers = new ArrayList<>();
        answers.add(chosen.getString("answer"));
        comebacks.add(chosen.getString("answer"));
        while (answers.size() < 3) {
            String other = all.getJSONObject(random.nextInt(all.size())).getString("answer");
            if (comebacks.add(other))
                answers.add(other);
        }
        Collections.shuffle(answers, random);
        int right = answers.indexOf(chosen.getString("answer"));
        if (accused.getPolitician() == Politician.YARUA)
            answers.replaceAll(answer -> translated("Hrrn.", answer));
        return new Accusation(accuser.getPolitician() == Politician.YARUA ? translated("Rrraugh!", chosen.getString("say")) : chosen.getString("say"), answers, right);
    }

    /** What a Wookiee says, and what it means. */
    private static String translated(String roar, String words) {
        return words.startsWith("Rrr") ? words : roar + " (" + words + ")";
    }

    @Override
    public String remark(SenateTable table, String event, Delegation side, Delegate speaker, Random random) {
        if (side == null)
            return pick(strings(_lines.getJSONObject("chair").getJSONArray(event)), random);
        if ("heckle".equals(event) || "shamed".equals(event))
            return pick(strings(_lines.getJSONArray(event)), random);
        if ("join".equals(event))
            return pick(strings(_lines.getJSONObject("speakers").getJSONObject(speaker.getPolitician().name()).getJSONArray(event)), random);
        return pick(strings(_lines.getJSONObject("leaders").getJSONObject(side.getId()).getJSONArray(event)), random);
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

    private static List<String> strings(JSONArray array) {
        List<String> strings = new ArrayList<>();
        for (int i = 0; array != null && i < array.size(); i++)
            strings.add(array.getString(i));
        return strings;
    }

    static JSONObject load() {
        try (InputStream in = SenateDialogue.class.getResourceAsStream("/senate/lines.json")) {
            if (in == null)
                throw new IllegalStateException("There are no lines for the Senate");
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the lines for the Senate", e);
        }
    }
}
