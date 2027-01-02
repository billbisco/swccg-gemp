package com.gempukku.swccgo.asteroid;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.asteroid.AsteroidWeapon;
import com.gempukku.swccgo.logic.asteroid.DogfightCard;
import com.gempukku.swccgo.logic.asteroid.Dogfighter;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.stakes.Odds;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** The ships of an Asteroid Dogfight, each with its pilots, its weapon and a deck of 24 cards (resources/asteroids/ships.json). */
public final class AsteroidShips {
    private static final Odds ODDS = Odds.load("/asteroids/odds.json");

    /** One ship. */
    public static final class Entry {
        private final JSONObject _data;
        private final List<String> _cards;
        private final List<String> _pilots;

        Entry(JSONObject data) {
            _data = data;
            _cards = Collections.unmodifiableList(strings(data, "cards"));
            _pilots = Collections.unmodifiableList(strings(data, "pilots"));
        }

        /** "han", "fel" ... */
        public String getId() {
            return _data.getString("id");
        }

        /** The pilot, or both of them: "Dash Rendar and Leebo". */
        public String getName() {
            return _data.getString("name");
        }

        /** The one who speaks: "Dash Rendar". */
        public String getPilotName() {
            return getName().split(" and ")[0];
        }

        /** As in a sentence: "the Outrider". */
        public String getShipName() {
            return _data.getString("shipName");
        }

        public Side getSide() {
            return Side.valueOf(_data.getString("side"));
        }

        public String getShip() {
            return _data.getString("ship");
        }

        public List<String> getPilots() {
            return _pilots;
        }

        public AsteroidWeapon getWeapon() {
            JSONObject weapon = _data.getJSONObject("weapon");
            return new AsteroidWeapon(weapon.getString("card"), weapon.getIntValue("force"), weapon.getIntValue("bonus"), weapon.getBooleanValue("x"));
        }

        /** The ship's maneuver with what its pilots add. */
        public int getManeuver() {
            return _data.getIntValue("maneuver");
        }

        /** The ship's forfeit. */
        public int getHull() {
            return AsteroidTable.HULL;
        }

        public int getPower() {
            return _data.getIntValue("power");
        }

        public int getAbility() {
            return _data.getIntValue("ability");
        }

        public Set<Dogfighter.Trait> getTraits() {
            Set<Dogfighter.Trait> traits = EnumSet.noneOf(Dogfighter.Trait.class);
            for (String trait : strings(_data, "traits"))
                traits.add(Dogfighter.Trait.valueOf(trait));
            return traits;
        }

        /** What this ship or its pilots can do, in words for players. */
        public List<String> getAbilities() {
            List<String> texts = new ArrayList<>();
            for (Dogfighter.Trait trait : getTraits())
                if (trait.getText() != null)
                    texts.add(trait.getText());
            return texts;
        }

        /** One line about the ship. */
        public String getBlurb() {
            return _data.getString("blurb");
        }

        /** Where the game departs from a card for this ship, or null. */
        public String getNote() {
            return _data.getString("note");
        }

        /** A ship that seldom wins, and pays more when it does. */
        public boolean isUnderdog() {
            return _data.getBooleanValue("underdog");
        }

        /** The 24 cards, without the ship, its pilots and weapon, and the cards that start on table. */
        public List<String> getCards() {
            return _cards;
        }

        /** The seat when the computer flies this ship, a bot name like the Hall's bots: "~Boba_Fett". */
        public String getSeatId() {
            return "~" + getPilotName().replaceAll("[^A-Za-z0-9 ]", "").trim().replaceAll("\\s+", "_");
        }

        public Dogfighter atTable(String seat, boolean ai) {
            return new Dogfighter(seat, getId(), getPilotName(), getShipName(), getSide(), ai, getShip(), getPilots(), getWeapon(), getManeuver(), getHull(), getPower(), getAbility(), getTraits());
        }

        /** The 24 cards as the Hall shows them: those that do something first, each with "blueprintId", "title", "destiny", "text" (null for a mere number) and "count". */
        public List<Map<String, Object>> shownDeck(SwccgCardBlueprintLibrary library) {
            Map<String, Map<String, Object>> deck = new LinkedHashMap<>();
            for (String card : _cards) {
                Map<String, Object> shown = deck.get(card);
                if (shown != null) {
                    shown.put("count", (Integer) shown.get("count") + 1);
                    continue;
                }
                SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(card);
                DogfightCard what = DogfightCard.forBlueprint(card);
                shown = new LinkedHashMap<>();
                shown.put("blueprintId", card);
                shown.put("title", blueprint.getTitle());
                shown.put("destiny", blueprint.getDestiny());
                shown.put("text", what != null ? what.getText() : null);
                shown.put("count", 1);
                deck.put(card, shown);
            }
            List<Map<String, Object>> cards = new ArrayList<>(deck.values());
            cards.sort(Comparator.comparing((Map<String, Object> card) -> card.get("text") == null)
                    .thenComparing(card -> (Float) card.get("destiny"), Comparator.nullsFirst(Comparator.naturalOrder())).thenComparing(card -> (String) card.get("title")));
            return cards;
        }

        /** A fresh copy of the deck: what starts on table, then the 24 cards. */
        public SwccgDeck deck(String deckName) {
            SwccgDeck deck = new SwccgDeck(deckName);
            deck.addCard(getShip());
            for (String pilot : _pilots)
                deck.addCard(pilot);
            deck.addCard(getWeapon().blueprintId());
            boolean light = getSide() == Side.LIGHT;
            deck.addCard(light ? AsteroidTable.TRAFFIC_CONTROL : AsteroidTable.REACTOR_TERMINAL);
            if (light) {
                deck.addCard(AsteroidTable.SYSTEM);
                deck.addCard(AsteroidTable.BIG_ONE);
            }
            for (String card : _cards)
                deck.addCard(card);
            return deck;
        }
    }

    private static final AsteroidShips INSTANCE = load();

    private final Map<String, Entry> _ships;

    private AsteroidShips(Map<String, Entry> ships) {
        _ships = ships;
    }

    public static AsteroidShips get() {
        return INSTANCE;
    }

    /** All ships, in the order of the file. */
    public Collection<Entry> all() {
        return Collections.unmodifiableCollection(_ships.values());
    }

    /** The ship with this id, or null. */
    public Entry byId(String id) {
        return id == null ? null : _ships.get(id.trim().toLowerCase(Locale.ROOT));
    }

    /** Those this ship can fight: the ones of the other side of the Force. */
    public List<Entry> opponentsOf(Entry ship) {
        List<Entry> opponents = new ArrayList<>();
        for (Entry other : all())
            if (other.getSide() != ship.getSide())
                opponents.add(other);
        return opponents;
    }

    /** What winning a game for credits pays for each credit bet: less for the favorite, more against the odds. */
    public double pays(Entry yours, Entry theirs) {
        return ODDS.pays(AsteroidTable.GAME, yours.getId(), theirs.getId());
    }

    private static List<String> strings(JSONObject data, String key) {
        List<String> strings = new ArrayList<>();
        for (Object each : data.getJSONArray(key))
            strings.add((String) each);
        return strings;
    }

    private static AsteroidShips load() {
        try (InputStream in = AsteroidShips.class.getResourceAsStream("/asteroids/ships.json")) {
            if (in == null)
                throw new IllegalStateException("No asteroids/ships.json");
            JSONArray list = JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getJSONArray("ships");
            Map<String, Entry> ships = new LinkedHashMap<>();
            for (int i = 0; i < list.size(); i++) {
                Entry entry = new Entry(list.getJSONObject(i));
                ships.put(entry.getId(), entry);
            }
            return new AsteroidShips(ships);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the ships", e);
        }
    }
}
