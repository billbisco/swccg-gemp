package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.sabacc.campaign.PrologueBook;
import org.junit.Assume;
import org.junit.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * The prologue's flights (sabaccScenes.js, "Flights"; swccg-guild/work#1802, point 7): every flight a beat names is
 * defined, its pictures exist, it takes a sensible time, and the scene goes on after it. The same for the pictures and
 * sounds of the other beats (cuts, thrown credits, sound effects).
 */
public class SabaccFlightsTests {
    private static List<JSONObject> scenes() {
        List<JSONObject> scenes = new ArrayList<>();
        for (PrologueBook.Item item : PrologueBook.get().sequence())
            if (!item.isTable())
                scenes.add(item.raw());
        return scenes;
    }

    @Test
    public void everyFlightABeatNamesIsDefinedAndTheSceneGoesOnAfterIt() {
        List<String> flown = new ArrayList<>();
        for (JSONObject scene : scenes()) {
            JSONArray beats = scene.getJSONArray("beats");
            for (int i = 0; i < beats.size(); i++) {
                JSONObject beat = beats.getJSONObject(i);
                for (String use : new String[]{"parked", "flight"})
                    if (beat.get(use) instanceof String name)
                        assertTrue(use + " " + name + " is defined", scene.getJSONObject("flights").containsKey(name.replaceAll(":end$", "")));
                if (beat.containsKey("flight")) {
                    flown.add(beat.getString("flight"));
                    assertFalse("a flight's words are in its stages", beat.containsKey("text"));
                    assertTrue("the scene goes on after the flight", i + 1 < beats.size());
                }
            }
        }
        assertEquals("in at Cloud City, out to Tatooine, set down in the desert, left there, and found",
                List.of("arrival", "bespin-tatooine", "desert-landing", "desert-liftoff", "farmer-walk"), flown);
    }

    /** The pilot is heard, not seen, in the desert, and the 50 credits come from him before his craft leaves. */
    @Test
    public void theDesertShowsThePlaceAndNotThePilot() {
        JSONArray beats = PrologueBook.get().item("exile").raw().getJSONArray("beats");
        int landing = -1, toss = -1, away = -1, cuts = 0;
        for (int i = 0; i < beats.size(); i++) {
            JSONObject beat = beats.getJSONObject(i);
            if ("desert-landing".equals(beat.getString("flight")))
                landing = i;
            if ("desert-liftoff".equals(beat.getString("flight")))
                away = i;
            if (landing >= 0 && String.valueOf(beat.getString("speaker")).startsWith("Bom Vimdin"))
                assertFalse("no picture of the pilot in the desert", beat.containsKey("portrait") || beat.containsKey("cast"));
            if (beat.containsKey("toss")) {
                toss = i;
                assertEquals(50, beat.getJSONObject("toss").getIntValue("credits"));
                assertTrue("they are heard", beat.containsKey("sound"));
            }
            if (beat.containsKey("cut")) {
                cuts++;
                assertTrue("a cut has a line and goes on by itself", beat.containsKey("text") && beat.getIntValue("hold") >= 2000);
            }
        }
        assertTrue("landing, credits, lift-off", 0 <= landing && landing < toss && toss < away);
        assertEquals("Lando, the ship, the credits", 3, cuts);
    }

    @Test
    public void everyPictureAndSoundOfABeatExists() {
        File web = new File("../gemp-swccg-async/src/main/web");
        Assume.assumeTrue(web.isDirectory());
        int sounds = 0;
        for (JSONObject scene : scenes()) {
            List<String> files = new ArrayList<>();
            for (Object b : scene.getJSONArray("beats")) {
                JSONObject beat = (JSONObject) b;
                for (String key : new String[]{"cut", "sound", "music", "bg"})
                    if (beat.containsKey(key))
                        files.add(beat.getString(key));
                if (beat.containsKey("sound"))
                    sounds++;
                if (beat.containsKey("toss"))
                    for (Object image : beat.getJSONObject("toss").getJSONArray("images"))
                        files.add((String) image);
            }
            JSONObject flights = scene.getJSONObject("flights");
            if (flights != null)
                for (String name : flights.keySet())
                    for (Object stage : flights.getJSONObject(name).getJSONArray("stages"))
                        if (((JSONObject) stage).containsKey("sound")) {
                            files.add(((JSONObject) stage).getString("sound"));
                            sounds++;
                        }
            for (String file : files)
                assertTrue(file + " exists and isn't empty", new File(web, file).length() > 0);
        }
        assertTrue("credits, landings and lift-offs are heard", sounds >= 5);
    }

    @Test
    public void everyFlightHasItsPicturesAndItsStages() {
        File web = new File("../gemp-swccg-async/src/main/web");
        Assume.assumeTrue(web.isDirectory());
        for (JSONObject scene : scenes()) {
            JSONObject flights = scene.getJSONObject("flights");
            if (flights == null)
                continue;
            for (String name : flights.keySet()) {
                JSONObject flight = flights.getJSONObject(name);
                JSONObject craft = flight.getJSONObject("craft");
                List<String> pictures = new ArrayList<>();
                if (craft != null)
                    for (String part : new String[]{"image", "wing", "gear"})
                        if (craft.containsKey(part) || "image".equals(part))
                            pictures.add(craft.getString(part));
                int length = 0;
                for (Object s : flight.getJSONArray("stages")) {
                    JSONObject stage = (JSONObject) s;
                    assertTrue(name + ": a stage takes time", stage.getIntValue("ms") > 0);
                    length += stage.getIntValue("ms");
                    JSONArray layers = stage.getJSONArray("layers");
                    if (layers == null)
                        continue;
                    for (Object l : layers) {
                        JSONObject layer = (JSONObject) l;
                        JSONObject puffs = layer.getJSONObject("puffs");
                        assertTrue(name + ": a layer shows something", layer.containsKey("image") || layer.containsKey("fill") || layer.containsKey("frames") || puffs != null);
                        if (layer.containsKey("frames"))
                            for (Object image : layer.getJSONObject("frames").getJSONArray("images"))
                                pictures.add((String) image);
                        if (layer.containsKey("image"))
                            pictures.add(layer.getString("image"));
                        if (puffs != null)
                            for (Object image : puffs.getJSONArray("images"))
                                pictures.add((String) image);
                    }
                }
                for (String picture : pictures)
                    assertTrue(name + ": picture " + picture + " exists", new File(web, picture).isFile());
                int most = name.equals("bespin-tatooine") ? 18000 : name.equals("arrival") ? 11000 : 7000;
                assertTrue(name + " takes 4 to " + most / 1000 + " seconds, not " + length + " ms", length >= 4000 && length <= most);
            }
        }
    }
}
