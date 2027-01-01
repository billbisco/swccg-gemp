package com.gempukku.swccgo.lightsaber;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.lightsaber.Duelist;
import com.gempukku.swccgo.logic.lightsaber.FightCard;
import com.gempukku.swccgo.logic.lightsaber.LightsaberTable;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.stakes.Odds;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * The duelists of Lightsaber Combat Dueling, each a character with a lightsaber and a deck of 24 cards, and the sites
 * they fight at (resources/lightsaber/duelists.json).
 */
public final class Duelists {
    private static final Odds ODDS = Odds.load("/lightsaber/odds.json");

    /** One duelist. */
    public static final class Entry {
        private final JSONObject _data;
        private final List<String> _cards;

        Entry(JSONObject data) {
            _data = data;
            List<String> cards = new ArrayList<>();
            for (Object card : data.getJSONArray("cards"))
                cards.add((String) card);
            _cards = Collections.unmodifiableList(cards);
        }

        /** A short id: "luke", "vader" ... */
        public String getId() {
            return _data.getString("id");
        }

        public String getName() {
            return _data.getString("name");
        }

        /** The name without its title: "Luke Skywalker" for "Luke Skywalker, Jedi Knight". */
        public String getShortName() {
            return getName().split(",")[0].trim();
        }

        /** "LIGHT" or "DARK". */
        public String getSide() {
            return _data.getString("side");
        }

        /** The blueprint id of the character. */
        public String getCharacter() {
            return _data.getString("character");
        }

        /** The blueprint id of the lightsaber, or null for a duelist without one. */
        public String getLightsaber() {
            return _data.getString("lightsaber");
        }

        public int getPower() {
            return _data.getIntValue("power");
        }

        public int getAbility() {
            return _data.getIntValue("ability");
        }

        public int getDefense() {
            return _data.getIntValue("defense");
        }

        /** What is added to a total in lightsaber combat. */
        public int getCombatBonus() {
            return _data.getIntValue("combatBonus");
        }

        /** What is added to a total in a duel. */
        public int getDuelBonus() {
            return _data.getIntValue("duelBonus");
        }

        /** What is added to each strike destiny. */
        public int getStrikeBonus() {
            return _data.getIntValue("strikeBonus");
        }

        /** The name of what only this duelist can do, for the engine. */
        public String getPerk() {
            return _data.getString("perk");
        }

        /** The same in words, for players. */
        public String getPerkText() {
            return _data.getString("perkText");
        }

        /** One line about the duelist. */
        public String getBlurb() {
            return _data.getString("blurb");
        }

        /** The color of the blade, "#ff2a2a", or null without a lightsaber. */
        public String getBlade() {
            return _data.getString("blade");
        }

        /** The card of the site where this duelist is at home. */
        public String getHome() {
            return _data.getString("home");
        }

        public String getPortrait() {
            return "images/lightsaber/duelist-" + getId() + ".webp";
        }

        public String getSprite() {
            return "images/lightsaber/sprite-" + getId() + ".webp";
        }

        /** The duelist's seat when the computer plays them, a bot name like the Hall's bots: "~Lord_Vader". */
        public String getSeatId() {
            return "~" + getShortName().replaceAll("[^A-Za-z0-9 ]", "").trim().replaceAll("\\s+", "_");
        }

        /** This duelist as they sit down for a match. */
        public Duelist atTable(String seat, boolean ai) {
            return new Duelist(seat, getId(), getShortName(), getCharacter(), getLightsaber(), ai)
                    .numbers(getPower(), getAbility(), getDefense())
                    .bonuses(getCombatBonus(), getDuelBonus(), getStrikeBonus());
        }

        /** The 24 cards of the deck, without the character and the lightsaber. */
        public List<String> getCards() {
            return _cards;
        }

        /**
         * The 24 cards as the Hall shows them: first the power cards, which do something in a match, then the filler, both
         * from the lowest destiny to the highest. Each has "blueprintId", "title", "destiny" and "text" (null for filler).
         */
        public List<Map<String, Object>> shownDeck(SwccgCardBlueprintLibrary library) {
            List<Map<String, Object>> deck = new ArrayList<>();
            for (String card : _cards) {
                SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(card);
                FightCard fightCard = FightCard.forBlueprint(card);
                Map<String, Object> shown = new LinkedHashMap<>();
                shown.put("blueprintId", card);
                shown.put("title", blueprint.getTitle());
                shown.put("destiny", blueprint.getDestiny());
                shown.put("text", fightCard != null ? fightCard.getText() : null);
                deck.add(shown);
            }
            deck.sort(Comparator.comparing((Map<String, Object> card) -> card.get("text") == null)
                    .thenComparing(card -> (Float) card.get("destiny"), Comparator.nullsFirst(Comparator.naturalOrder()))
                    .thenComparing(card -> (String) card.get("title")).thenComparing(card -> (String) card.get("blueprintId")));
            return deck;
        }

        /** A fresh copy of the deck: the character, the lightsaber if there is one, Traffic Control or Reactor Terminal, then the 24 cards. */
        public SwccgDeck deck(String deckName) {
            SwccgDeck deck = new SwccgDeck(deckName);
            deck.addCard(getCharacter());
            if (getLightsaber() != null)
                deck.addCard(getLightsaber());
            deck.addCard("LIGHT".equals(getSide()) ? LightsaberTable.TRAFFIC_CONTROL : LightsaberTable.REACTOR_TERMINAL);
            for (String card : _cards)
                deck.addCard(card);
            return deck;
        }
    }

    private static final Duelists INSTANCE = load();

    private final Map<String, Entry> _duelists;
    private final List<Map<String, Object>> _sites;

    private Duelists(Map<String, Entry> duelists, List<Map<String, Object>> sites) {
        _duelists = duelists;
        _sites = Collections.unmodifiableList(sites);
    }

    public static Duelists get() {
        return INSTANCE;
    }

    /** All duelists, in the order of the file. */
    public Collection<Entry> all() {
        return Collections.unmodifiableCollection(_duelists.values());
    }

    /** The duelist with this id, or null. */
    public Entry byId(String id) {
        return id == null ? null : _duelists.get(id.trim().toLowerCase(Locale.ROOT));
    }

    /** Those this duelist can fight: the ones of the other side of the Force. */
    public List<Entry> opponentsOf(Entry duelist) {
        List<Entry> opponents = new ArrayList<>();
        for (Entry other : all())
            if (!other.getSide().equals(duelist.getSide()))
                opponents.add(other);
        return opponents;
    }

    /** The sites of one match in order: first the home of one of the two, then the others at random. */
    public List<Map<String, Object>> sitesFor(Entry yours, Entry theirs, Random random) {
        List<Map<String, Object>> sites = new ArrayList<>(_sites);
        Collections.shuffle(sites, random);
        String home = (random.nextBoolean() ? yours : theirs).getHome();
        sites.sort(Comparator.comparing(site -> !site.get("card").equals(home)));
        return sites;
    }

    /** All sites, each with "card", "title" and "image". */
    public List<Map<String, Object>> getSites() {
        return _sites;
    }

    /** What winning a match for credits pays for each credit bet: less for the favorite, more against the odds. */
    public double pays(int target, Entry yours, Entry theirs) {
        return ODDS.pays(target, yours.getId(), theirs.getId());
    }

    private static Duelists load() {
        try (InputStream in = Duelists.class.getResourceAsStream("/lightsaber/duelists.json")) {
            if (in == null)
                return new Duelists(new LinkedHashMap<>(), new ArrayList<>());
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the duelists", e);
        }
    }

    static Duelists parse(String json) {
        JSONObject root = JSON.parseObject(json);
        Map<String, Entry> duelists = new LinkedHashMap<>();
        JSONArray list = root.getJSONArray("duelists");
        for (int i = 0; i < list.size(); i++) {
            Entry entry = new Entry(list.getJSONObject(i));
            duelists.put(entry.getId(), entry);
        }
        List<Map<String, Object>> sites = new ArrayList<>();
        JSONArray places = root.getJSONArray("sites");
        for (int i = 0; places != null && i < places.size(); i++)
            sites.add(new LinkedHashMap<>(places.getJSONObject(i)));
        return new Duelists(duelists, sites);
    }
}
