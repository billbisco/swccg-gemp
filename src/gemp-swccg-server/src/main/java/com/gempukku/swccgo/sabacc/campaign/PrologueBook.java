package com.gempukku.swccgo.sabacc.campaign;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Sabacc campaign's playable prologue (swccg-guild/work#1802; Bill, 25 Dec 2026), read from
 * resources/sabacc/prologue.json: a sequence of scenes (dialogue, backgrounds and transitions the page plays) and
 * scripted tables (rigged hands of real sabacc, with a coach telling the player each move).
 *
 * <pre>
 * { "music": "audio/…", "ship": {"name": "…", "card": "…"},   // "{ship}" in a beat's or coach's text is the ship's name
 *   "sequence": [
 *     { "type": "scene", "id": "…", "beats": [ {beat}, … ] },
 *     { "type": "table", "id": "…", "dealer": "lando-light", "playerDeck": "…", "purse": 200, "housePays": 1,
 *       "lair": "5_83", "lairTitle": "…",   // this table's place, instead of the dealer's lair: its site and its heading
 *       "wild": "…",   // what the rules panel says of wild cards here, instead of the variant's own list
 *       "portrait": "…", "background": "…", "music": "…",
 *       "hands": [ { "bet": 10,
 *                    "punter": ["9_xx", …], "dealer": ["9_yy", …],   // the cards each side draws, in order
 *                    "dealerDraws": 1, "dealerValues": {"9_yy": 5},  // the dealer's draws after the first two, wild values
 *                    "cheat": {"out": "9_a", "in": "9_b", "tell": "…", "reveal": "…"},
 *                    "addToPurse": 0, "marker": 0, "owesIfLost": 0,  // credits put down, borrowed, and owed if the hand is lost
 *                    "portrait": "…", "background": "…",
 *                    "sceneBefore": {"beats": […]}, "sceneAfter": {"beats": […]},
 *                    "says": {"open"|"win"|"lose"|"draw": {"say": "…", "means": "…", "mood": "…"}},
 *                    "steps": [ {"do": "bet|draw|stand|pick|wild|useWild|cloneOf|cloneValue", "answer": "…", "coach": "…"} ] } ] } ] }
 * </pre>
 *
 * A beat is free-form for the page (bg, transition, speaker, portrait, text, stake, travel, music, hold, effect); the
 * server passes it through.
 */
public final class PrologueBook {
    /** One tutorial step: the move the player must make ({@code do}), its answer, and what the coach says. */
    public record Step(String kind, String answer, String coach) {
        Map<String, Object> toJson() {
            Map<String, Object> step = new LinkedHashMap<>();
            step.put("do", kind);
            if (answer != null)
                step.put("answer", answer);
            step.put("coach", coach);
            return step;
        }
    }

    /** The house's scripted cheat at the reveal: card {@code out} of the dealer's hand is swapped for {@code in}. */
    public record Cheat(String out, String in, String tell, String reveal) {
    }

    /** A line the dealer says at a table event. */
    public record Say(String say, String means, String mood) {
    }

    /**
     * One rigged hand. Before its bet, {@code addToPurse} credits are put down for the player (the starship on the table)
     * and {@code marker} credits are lent by the house, so owed; losing the hand adds {@code owesIfLost} to the debt.
     */
    public record Hand(int bet, List<String> punterCards, List<String> dealerCards, int dealerDraws,
                       Map<String, Integer> dealerValues, Cheat cheat, int addToPurse, int marker, int owesIfLost, String portrait, String background,
                       JSONObject sceneBefore, JSONObject sceneAfter, Map<String, Say> says, List<Step> steps) {
    }

    /** An item of the prologue: a scene or a table. */
    public record Item(String type, String id, JSONObject raw, TableScript table) {
        public boolean isTable() {
            return "table".equals(type);
        }
    }

    /** A scripted table; {@code lair} (a site's blueprint) and {@code lairTitle} are null for the dealer's own lair. */
    public record TableScript(String dealerId, String lair, String lairTitle, String playerDeckId, int purse, double housePays, String portrait,
                              String background, String music, List<Hand> hands) {
    }

    private final String _music;
    private final List<Item> _sequence;
    private Map<String, Object> _ship;

    private PrologueBook(String music, List<Item> sequence) {
        _music = music;
        _sequence = sequence;
    }

    /** The player's ship, a fixed name (Bill, 25 Dec 2026) and its card: {"name": "…", "card": "…"}, or null. */
    public Map<String, Object> ship() {
        return _ship;
    }

    private static volatile PrologueBook _default;

    /** A book of scripted tables in this resource (e.g. /sabacc/last-stand.json), or an empty one if there is none. */
    public static PrologueBook load(String resource) {
        try (InputStream in = PrologueBook.class.getResourceAsStream(resource)) {
            return in == null ? new PrologueBook(null, List.of()) : parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + resource, e);
        }
    }

    /** The item with this id, or null. */
    public Item item(String id) {
        for (Item item : _sequence)
            if (item.id().equals(id))
                return item;
        return null;
    }

    /** The prologue in resources/sabacc/prologue.json (an empty one if there is no file). */
    public static PrologueBook get() {
        PrologueBook book = _default;
        if (book == null) {
            try (InputStream in = PrologueBook.class.getResourceAsStream("/sabacc/prologue.json")) {
                book = in == null ? new PrologueBook(null, List.of()) : parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read the sabacc prologue", e);
            }
            _default = book;
        }
        return book;
    }

    public static PrologueBook parse(String json) {
        JSONObject root = JSON.parseObject(json);
        List<Item> sequence = new ArrayList<>();
        JSONArray items = root.getJSONArray("sequence");
        if (items != null)
            for (int i = 0; i < items.size(); i++) {
                JSONObject item = items.getJSONObject(i);
                String type = item.getString("type");
                String id = item.getString("id") != null ? item.getString("id") : type + "-" + i;
                TableScript table = "table".equals(type) ? table(item) : null;
                if (!"table".equals(type) && !"scene".equals(type))
                    throw new IllegalArgumentException("Prologue item " + id + " is neither a scene nor a table");
                sequence.add(new Item(type, id, item, table));
            }
        PrologueBook book = new PrologueBook(root.getString("music"), Collections.unmodifiableList(sequence));
        JSONObject ship = root.getJSONObject("ship");
        if (ship != null)
            book._ship = Collections.unmodifiableMap(new LinkedHashMap<>(ship));
        return book;
    }

    private static TableScript table(JSONObject item) {
        List<Hand> hands = new ArrayList<>();
        JSONArray array = item.getJSONArray("hands");
        if (array != null)
            for (int i = 0; i < array.size(); i++)
                hands.add(hand(array.getJSONObject(i)));
        if (hands.isEmpty())
            throw new IllegalArgumentException("Prologue table " + item.getString("id") + " has no hands");
        return new TableScript(lower(item.getString("dealer")), item.getString("lair"), item.getString("lairTitle"), lower(item.getString("playerDeck")),
                item.containsKey("purse") ? item.getIntValue("purse") : 100,
                item.containsKey("housePays") ? item.getDoubleValue("housePays") : 1.0,
                item.getString("portrait"), item.getString("background"), item.getString("music"),
                Collections.unmodifiableList(hands));
    }

    private static Hand hand(JSONObject h) {
        Map<String, Integer> values = new LinkedHashMap<>();
        JSONObject v = h.getJSONObject("dealerValues");
        if (v != null)
            for (String key : v.keySet())
                values.put(key, v.getIntValue(key));
        JSONObject c = h.getJSONObject("cheat");
        Cheat cheat = c == null ? null : new Cheat(c.getString("out"), c.getString("in"), c.getString("tell"), c.getString("reveal"));
        Map<String, Say> says = new LinkedHashMap<>();
        JSONObject s = h.getJSONObject("says");
        if (s != null)
            for (String event : s.keySet()) {
                JSONObject line = s.getJSONObject(event);
                says.put(event, new Say(line.getString("say"), line.getString("means"), line.getString("mood")));
            }
        List<Step> steps = new ArrayList<>();
        JSONArray st = h.getJSONArray("steps");
        if (st != null)
            for (int i = 0; i < st.size(); i++) {
                JSONObject step = st.getJSONObject(i);
                steps.add(new Step(step.getString("do"), step.getString("answer"), step.getString("coach")));
            }
        return new Hand(h.containsKey("bet") ? h.getIntValue("bet") : 0, strings(h.getJSONArray("punter")),
                strings(h.getJSONArray("dealer")), h.getIntValue("dealerDraws"), Collections.unmodifiableMap(values), cheat,
                h.getIntValue("addToPurse"), h.getIntValue("marker"), h.getIntValue("owesIfLost"), h.getString("portrait"), h.getString("background"),
                h.getJSONObject("sceneBefore"), h.getJSONObject("sceneAfter"), Collections.unmodifiableMap(says),
                Collections.unmodifiableList(steps));
    }

    private static List<String> strings(JSONArray array) {
        List<String> list = new ArrayList<>();
        if (array != null)
            for (Object o : array)
                list.add(String.valueOf(o));
        return Collections.unmodifiableList(list);
    }

    private static String lower(String s) {
        return s == null ? null : s.toLowerCase();
    }

    /** True if there is a prologue to play. */
    public boolean exists() {
        return !_sequence.isEmpty();
    }

    public String music() {
        return _music;
    }

    public List<Item> sequence() {
        return _sequence;
    }

    /** The item at this step, or null past the end. */
    public Item item(int step) {
        return step >= 0 && step < _sequence.size() ? _sequence.get(step) : null;
    }
}
