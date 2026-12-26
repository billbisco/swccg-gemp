package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assume;
import org.junit.Test;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

/**
 * The scenes between the campaign's tables (campaign-scenes.json, swccg-guild/work#1802): every picture and sound they
 * name exists, every flight is defined and takes a sensible time, and the Huttese in them is Huttese.
 */
public class SabaccCampaignScenesTests {
    private static final List<String> HUTTESE = List.of("Bib Fortuna", "Jabba the Hutt", "Gatekeeper droid");
    private static final Pattern FILE = Pattern.compile("\"((?:images|audio)/[^\"]+)\"");

    private static JSONObject read(String name) throws Exception {
        try (InputStream in = SabaccCampaignScenesTests.class.getResourceAsStream("/sabacc/" + name)) {
            return JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    public void everySceneIsWholeAndEndsInItsPlace() throws Exception {
        JSONObject scenes = read("campaign-scenes.json").getJSONObject("scenes");
        assertEquals(Set.of("sandcrawler", "palace-door", "malakili-before", "malakili-after", "jabba-summons"), scenes.keySet());
        for (String id : scenes.keySet()) {
            JSONObject scene = scenes.getJSONObject(id);
            assertEquals(id, scene.getString("id"));
            assertEquals("scene", scene.getString("type"));
            JSONArray beats = scene.getJSONArray("beats");
            JSONObject flights = scene.getJSONObject("flights");
            assertTrue(id + " opens on a place", beats.getJSONObject(0).containsKey("bg"));
            assertFalse(id + " doesn't end in the middle of a flight", beats.getJSONObject(beats.size() - 1).containsKey("flight"));
            for (Object b : beats) {
                JSONObject beat = (JSONObject) b;
                for (String use : new String[]{"flight", "parked"})
                    if (beat.containsKey(use))
                        assertTrue(id + ": " + beat.getString(use), flights.containsKey(beat.getString(use).replaceAll(":end$", "")));
                assertFalse(id + ": a flight's words are in its stages", beat.containsKey("flight") && beat.containsKey("text"));
            }
            if (flights == null)
                continue;
            for (String name : flights.keySet()) {
                int length = 0;
                for (Object stage : flights.getJSONObject(name).getJSONArray("stages"))
                    length += ((JSONObject) stage).getIntValue("ms");
                assertTrue(name + " takes 4 to 13 seconds, not " + length, length >= 4000 && length <= 13000);
            }
        }
    }

    @Test
    public void everyPictureAndSoundExists() throws Exception {
        File web = new File("../gemp-swccg-async/src/main/web");
        Assume.assumeTrue(web.isDirectory());
        int files = 0;
        Matcher named = FILE.matcher(read("campaign-scenes.json").toJSONString());
        while (named.find()) {
            assertTrue(named.group(1) + " exists and isn't empty", new File(web, named.group(1)).length() > 0);
            files++;
        }
        assertTrue(files > 30);
        for (String room : List.of("entrance-cavern", "antechamber", "lower-passages", "droid-workshop", "rancor-pit", "audience-chamber"))
            assertTrue(room, new File(web, "images/sabacc/campaign/rooms/" + room + ".jpg").length() > 0);
    }

    /** Bib, Jabba and the gate speak only Huttese, from the project's own word list, with a translation in brackets. */
    @Test
    public void theHuttesSpeakHuttese() throws Exception {
        JSONObject mine = read("campaign-scenes.json");
        Set<String> words = new HashSet<>(Set.of("jabba", "sabacc"));
        List<JSONArray> lists = new ArrayList<>(List.of(mine.getJSONObject("huttese").getJSONArray("words")));
        for (String file : new String[]{"dealer-lines.json", "campaign-lines.json"})
            lists.add(read(file).getJSONObject("languages").getJSONObject("huttese").getJSONArray("words"));
        for (JSONArray list : lists)
            for (Object word : list)
                words.add(((String) word).toLowerCase(Locale.ROOT));
        int lines = 0;
        for (Object s : mine.getJSONObject("scenes").values())
            for (Object b : ((JSONObject) s).getJSONArray("beats")) {
                JSONObject beat = (JSONObject) b;
                String text = beat.getString("text");
                if (text == null)
                    continue;
                assertFalse("no «» marks: " + text, text.contains("\u00ab") || text.contains("\u00bb"));
                assertNotEquals("never fair: " + text, true, text.toLowerCase(Locale.ROOT).matches(".*\\bfair\\b.*"));
                if (!HUTTESE.contains(beat.getString("speaker"))) {
                    assertFalse("Basic needs no translation: " + text, text.contains("("));
                    continue;
                }
                assertTrue("a translation: " + text, text.matches("[^()]+ \\([^()]+\\)"));
                for (String word : text.substring(0, text.indexOf('(')).toLowerCase(Locale.ROOT).split("[^a-z'-]+"))
                    assertTrue("'" + word + "' is Huttese (" + text + ")", word.isEmpty() || words.contains(word));
                lines++;
            }
        assertTrue(lines >= 9);
    }
}
