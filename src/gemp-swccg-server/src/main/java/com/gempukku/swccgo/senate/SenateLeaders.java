package com.gempukku.swccgo.senate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.senate.Delegation;
import com.gempukku.swccgo.logic.senate.LeaderAbility;
import com.gempukku.swccgo.logic.senate.Motion;
import com.gempukku.swccgo.logic.senate.Perk;
import com.gempukku.swccgo.logic.senate.Politician;
import com.gempukku.swccgo.logic.senate.Tactic;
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

/** The leaders of Senate Politics, each a politician with a deck of 26 cards (resources/senate/leaders.json). */
public final class SenateLeaders {
    private static final Odds ODDS = Odds.load("/senate/odds.json");
    private static final SenateLeaders INSTANCE = load();

    /** One leader. */
    public static final class Entry {
        private final JSONObject _data;
        private final Politician _politician;
        private final LeaderAbility _ability;
        private final Side _side;
        private final List<String> _cards;

        Entry(JSONObject data) {
            _data = data;
            _politician = Politician.valueOf(data.getString("politician"));
            _ability = LeaderAbility.valueOf(data.getString("ability"));
            _side = Side.valueOf(data.getString("side"));
            List<String> cards = new ArrayList<>();
            for (Object card : data.getJSONArray("cards"))
                cards.add((String) card);
            _cards = Collections.unmodifiableList(cards);
        }

        /** A short id: "amidala", "lottdod" ... */
        public String getId() {
            return _data.getString("id");
        }

        public String getName() {
            return _politician.getName();
        }

        public Politician getPolitician() {
            return _politician;
        }

        public LeaderAbility getAbility() {
            return _ability;
        }

        public Side getSide() {
            return _side;
        }

        /** Whom the leader speaks for, as the caption under the picture says it. */
        public String getWorld() {
            return _data.getString("world");
        }

        public String getBlurb() {
            return _data.getString("blurb");
        }

        public String getPortrait() {
            return portrait(_politician);
        }

        /** The 26 cards of the deck, without the leader and the motions. */
        public List<String> getCards() {
            return _cards;
        }

        /** The leader's seat when the computer plays, a bot name like the Hall's bots: "~Lott_Dod". */
        public String getSeatId() {
            return "~" + getName().replaceAll("[^A-Za-z0-9 ]", "").trim().replaceAll("\\s+", "_");
        }

        /** This leader's side as it sits down for a match. */
        public Delegation atTable(String seat, boolean ai) {
            return new Delegation(seat, getId(), _side, _politician, _ability, ai);
        }

        /** A fresh copy of the deck: the leader, the motions of the side, then the 26 cards. */
        public SwccgDeck deck(String deckName) {
            SwccgDeck deck = new SwccgDeck(deckName);
            deck.addCard(_politician.getBlueprintId());
            for (Motion motion : Motion.of(_side))
                deck.addCard(motion.getBlueprintId());
            for (String card : _cards)
                deck.addCard(card);
            return deck;
        }

        /** The deck as the Hall shows it, each different card once: first the politicians, then the other cards. */
        public List<Map<String, Object>> shownDeck(SwccgCardBlueprintLibrary library) {
            Map<String, Map<String, Object>> shown = new LinkedHashMap<>();
            for (boolean politicians : new boolean[]{true, false})
                for (String card : _cards) {
                    Politician politician = Politician.forBlueprint(card);
                    if ((politician != null) != politicians)
                        continue;
                    Map<String, Object> before = shown.get(card);
                    if (before != null) {
                        before.put("count", (Integer) before.get("count") + 1);
                        continue;
                    }
                    SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(card);
                    Map<String, Object> c = new LinkedHashMap<>();
                    c.put("blueprintId", card);
                    c.put("title", blueprint.getTitle());
                    c.put("destiny", blueprint.getDestiny());
                    c.put("politician", politician != null);
                    c.put("text", politician != null ? about(politician) : Tactic.forBlueprint(card).getText());
                    c.put("count", 1);
                    shown.put(card, c);
                }
            return new ArrayList<>(shown.values());
        }
    }

    private final Map<String, Entry> _leaders;

    private SenateLeaders(Map<String, Entry> leaders) {
        _leaders = leaders;
    }

    public static SenateLeaders get() {
        return INSTANCE;
    }

    /** All leaders, in the order of the file. */
    public Collection<Entry> all() {
        return Collections.unmodifiableCollection(_leaders.values());
    }

    /** The leader with this id, or null. */
    public Entry byId(String id) {
        return id == null ? null : _leaders.get(id.trim().toLowerCase(Locale.ROOT));
    }

    /** Those this leader can debate with: the ones of the other side of the Force. */
    public List<Entry> opponentsOf(Entry leader) {
        List<Entry> opponents = new ArrayList<>();
        for (Entry other : all())
            if (other.getSide() != leader.getSide())
                opponents.add(other);
        return opponents;
    }

    /** What winning a match for credits pays for each credit bet: less for the favorite, more against the odds. */
    public double pays(int target, Entry yours, Entry theirs) {
        return ODDS.pays(target, yours.getId(), theirs.getId());
    }

    /** The picture of a politician, as the HoloNet shows them. */
    public static String portrait(Politician politician) {
        return "images/senate/" + politician.name().toLowerCase(Locale.ROOT).replace('_', '-') + ".webp";
    }

    /** A politician in a line: politics, agendas and what is special. */
    public static String about(Politician politician) {
        List<String> agendas = new ArrayList<>();
        for (Agenda agenda : politician.getAgendas())
            agendas.add(agenda.getHumanReadable().toLowerCase(Locale.ROOT));
        return "Politics " + politician.getPolitics() + ". Agenda: " + String.join(", ", agendas) + "." + (politician.getPerk() == Perk.NONE ? "" : " " + politician.getPerk().getText());
    }

    private static SenateLeaders load() {
        try (InputStream in = SenateLeaders.class.getResourceAsStream("/senate/leaders.json")) {
            if (in == null)
                throw new IllegalStateException("There are no Senate leaders");
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the Senate leaders", e);
        }
    }

    static SenateLeaders parse(String json) {
        Map<String, Entry> leaders = new LinkedHashMap<>();
        JSONArray list = JSON.parseObject(json).getJSONArray("leaders");
        for (int i = 0; i < list.size(); i++) {
            Entry entry = new Entry(list.getJSONObject(i));
            leaders.put(entry.getId(), entry);
        }
        return new SenateLeaders(leaders);
    }
}
