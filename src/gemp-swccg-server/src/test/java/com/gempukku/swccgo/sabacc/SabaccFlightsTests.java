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
 * defined, its pictures exist, it takes a sensible time, and the scene goes on after it.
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
        int flown = 0;
        for (JSONObject scene : scenes()) {
            JSONArray beats = scene.getJSONArray("beats");
            for (int i = 0; i < beats.size(); i++) {
                JSONObject beat = beats.getJSONObject(i);
                for (String use : new String[]{"parked", "flight"})
                    if (beat.get(use) instanceof String name)
                        assertTrue(use + " " + name + " is defined", scene.getJSONObject("flights").containsKey(name));
                if (beat.containsKey("flight")) {
                    flown++;
                    assertFalse("a flight's words are in its stages", beat.containsKey("text"));
                    assertTrue("the scene goes on after the flight", i + 1 < beats.size());
                    assertTrue("and in a new place", beats.getJSONObject(i + 1).containsKey("bg"));
                }
            }
        }
        assertEquals("the exile's flight from Bespin to Tatooine", 1, flown);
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
                List<String> pictures = new ArrayList<>(List.of(craft.getString("image"), craft.getString("wing"), craft.getString("gear")));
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
                        assertTrue(name + ": a layer shows something", layer.containsKey("image") || layer.containsKey("fill") || puffs != null);
                        if (layer.containsKey("image"))
                            pictures.add(layer.getString("image"));
                        if (puffs != null)
                            for (Object image : puffs.getJSONArray("images"))
                                pictures.add((String) image);
                    }
                }
                for (String picture : pictures)
                    assertTrue(name + ": picture " + picture + " exists", new File(web, picture).isFile());
                assertTrue(name + " takes 14 to 18 seconds, not " + length + " ms", length >= 14000 && length <= 18000);
            }
        }
    }
}
