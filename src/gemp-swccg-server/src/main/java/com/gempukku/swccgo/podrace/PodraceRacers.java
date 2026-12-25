package com.gempukku.swccgo.podrace;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.stakes.Odds;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The racers of the Podracing game mode, each with a Podracer card and a race deck of 60 cards, and the course they
 * race on (resources/podrace/racers.json).
 */
public final class PodraceRacers {
    private static final String ARENA_LIGHT = "11_44";
    private static final String ARENA_DARK = "11_94";
    private static final String BOONTA_EVE_LIGHT = "11_24";
    private static final String BOONTA_EVE_DARK = "11_79";

    /** Whose pictures there are in images/podrace, by kind of picture: "pod-sebulba.webp" ... */
    private static final Map<String, Set<String>> PICTURES = Map.of(
            "pod", Set.of("anakin", "sebulba", "teemto", "dud", "ben"),
            "sprite", Set.of("anakin", "sebulba", "teemto", "dud", "ben"),
            "race", Set.of("anakin", "sebulba"),
            "pilot", Set.of("anakin", "sebulba", "teemto"));

    private static final Odds ODDS = Odds.load("/podrace/odds.json");

    /** What winning a race for credits pays for each credit bet: less for the favorite, more against the odds. */
    public double pays(int target, Racer yours, Racer theirs) {
        return ODDS.pays(target, yours.getId(), theirs.getId());
    }

    /** One racer. */
    public static final class Racer {
        private final String _id;
        private final String _name;
        private final String _side;
        private final String _podracer;
        private final String _bonusText;
        private final String _blurb;
        private final List<String> _cards;

        Racer(String id, String name, String side, String podracer, String bonusText, String blurb, List<String> cards) {
            _id = id;
            _name = name;
            _side = side;
            _podracer = podracer;
            _bonusText = bonusText;
            _blurb = blurb;
            _cards = Collections.unmodifiableList(cards);
        }

        /** A short id: "anakin", "sebulba" ... */
        public String getId() {
            return _id;
        }

        public String getName() {
            return _name;
        }

        /** "LIGHT" or "DARK". */
        public String getSide() {
            return _side;
        }

        /** The blueprint id of the Podracer card. */
        public String getPodracer() {
            return _podracer;
        }

        /** The racer's seat when the computer races, a bot name like the Hall's bots: "~Sebulba". */
        public String getSeatId() {
            return "~" + _name.replaceAll("[^A-Za-z0-9 ]", "").trim().replaceAll("\\s+", "_");
        }

        /** The Podracer's printed bonus: "+3 to each race destiny". */
        public String getBonusText() {
            return _bonusText;
        }

        /** One line about the racer. */
        public String getBlurb() {
            return _blurb;
        }

        /** The racer's pictures on the web site, only those there are: "pod", "sprite", and for some "race" and "pilot". */
        public Map<String, Object> pictures() {
            Map<String, Object> pictures = new LinkedHashMap<>();
            for (Map.Entry<String, Set<String>> kind : PICTURES.entrySet())
                if (kind.getValue().contains(_id))
                    pictures.put(kind.getKey(), "images/podrace/" + kind.getKey() + "-" + _id + ".webp");
            return pictures;
        }

        /** The 60 cards of the race deck, without the three cards that start on the table. */
        public List<String> getCards() {
            return _cards;
        }

        /** A fresh copy of the race deck: the Podracer, the Podrace Arena and Boonta Eve Podrace, then the 60 cards. */
        public SwccgDeck deck(String deckName) {
            boolean light = "LIGHT".equals(_side);
            SwccgDeck deck = new SwccgDeck(deckName);
            deck.addCard(_podracer);
            deck.addCard(light ? ARENA_LIGHT : ARENA_DARK);
            deck.addCard(light ? BOONTA_EVE_LIGHT : BOONTA_EVE_DARK);
            for (String card : _cards)
                deck.addCard(card);
            return deck;
        }
    }

    private static final PodraceRacers INSTANCE = load();

    private final Map<String, Racer> _racers;
    private final List<Map<String, Object>> _course;

    private PodraceRacers(Map<String, Racer> racers, List<Map<String, Object>> course) {
        _racers = racers;
        _course = Collections.unmodifiableList(course);
    }

    public static PodraceRacers get() {
        return INSTANCE;
    }

    /** All racers, in the order of the file. */
    public Collection<Racer> all() {
        return Collections.unmodifiableCollection(_racers.values());
    }

    /** The racer with this id, or null. */
    public Racer byId(String id) {
        return id == null ? null : _racers.get(id.trim().toLowerCase(Locale.ROOT));
    }

    /** The sectors of the course in order, each with "card", "title" and "image"; it starts and ends at the Arena. */
    public List<Map<String, Object>> getCourse() {
        return _course;
    }

    private static PodraceRacers load() {
        try (InputStream in = PodraceRacers.class.getResourceAsStream("/podrace/racers.json")) {
            if (in == null)
                return new PodraceRacers(new LinkedHashMap<>(), new ArrayList<>());
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the Podracers", e);
        }
    }

    static PodraceRacers parse(String json) {
        JSONObject root = JSON.parseObject(json);
        Map<String, Racer> racers = new LinkedHashMap<>();
        JSONArray list = root.getJSONArray("racers");
        for (int i = 0; i < list.size(); i++) {
            JSONObject racer = list.getJSONObject(i);
            List<String> cards = new ArrayList<>();
            for (Object card : racer.getJSONArray("cards"))
                cards.add((String) card);
            racers.put(racer.getString("id"), new Racer(racer.getString("id"), racer.getString("name"), racer.getString("side"),
                    racer.getString("podracer"), racer.getString("bonusText"), racer.getString("blurb"), cards));
        }
        List<Map<String, Object>> course = new ArrayList<>();
        JSONArray sectors = root.getJSONArray("course");
        for (int i = 0; sectors != null && i < sectors.size(); i++)
            course.add(new LinkedHashMap<>(sectors.getJSONObject(i)));
        return new PodraceRacers(racers, course);
    }
}
