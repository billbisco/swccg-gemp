package com.gempukku.swccgo.senatebattle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.senatebattle.Delegation;
import com.gempukku.swccgo.logic.senatebattle.Issue;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.Position;
import com.gempukku.swccgo.logic.senatebattle.PrintedSenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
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

/** The leaders of Senate Politics, each a politician with a deck of 26 cards (resources/senatebattle/leaders.json). */
public final class SenateBattleLeaders {
    private static final Odds ODDS = Odds.load("/senatebattle/odds.json");
    private static final SenateBattleLeaders INSTANCE = load();

    /** One leader. */
    public static final class Entry {
        private final JSONObject _data;
        private final Politician _politician;
        private final Side _side;
        private final List<String> _cards;
        private final List<String> _printedCards;

        Entry(JSONObject data) {
            _data = data;
            _politician = Politician.valueOf(data.getString("politician"));
            _side = Side.valueOf(data.getString("side"));
            _cards = cards(data, "cards");
            _printedCards = cards(data, "printedCards");
        }

        private static List<String> cards(JSONObject data, String deck) {
            List<String> cards = new ArrayList<>();
            for (Object card : data.getJSONArray(deck))
                cards.add((String) card);
            return Collections.unmodifiableList(cards);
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

        /** The 26 cards of the deck, without the leader. */
        public List<String> getCards() {
            return _cards;
        }

        /** The 26 cards of the deck for a game by the printed rules. */
        public List<String> getPrintedCards() {
            return _printedCards;
        }

        /** The leader's seat when the computer plays, a bot name like the Hall's bots: "~Lott_Dod". */
        public String getSeatId() {
            return "~" + getName().replaceAll("[^A-Za-z0-9 ]", "").trim().replaceAll("\\s+", "_");
        }

        /** This leader's side as it sits down for a game. */
        public Delegation atTable(String seat, boolean ai) {
            return new Delegation(seat, getId(), _side, _politician, ai);
        }

        /** A fresh copy of the deck: the leader, then the 26 cards. */
        public SwccgDeck deck(String deckName) {
            return deck(deckName, false);
        }

        public SwccgDeck deck(String deckName, boolean printed) {
            SwccgDeck deck = new SwccgDeck(deckName);
            deck.addCard(_politician.getBlueprintId());
            for (String card : printed ? _printedCards : _cards)
                deck.addCard(card);
            return deck;
        }

        /** The deck as the Hall shows it, each different card once: first the politicians, then the other cards. */
        public List<Map<String, Object>> shownDeck(SwccgCardBlueprintLibrary library, boolean printed) {
            Map<String, Map<String, Object>> shown = new LinkedHashMap<>();
            for (boolean politicians : new boolean[]{true, false})
                for (String card : printed ? _printedCards : _cards) {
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
                    c.put("text", politician != null ? about(politician, printed) : printed ? PrintedSenateBattleTable.text(Tactic.forBlueprint(card), card) : Tactic.forBlueprint(card).getText());
                    c.put("count", 1);
                    shown.put(card, c);
                }
            return new ArrayList<>(shown.values());
        }
    }

    private final Map<String, Entry> _leaders;

    private SenateBattleLeaders(Map<String, Entry> leaders) {
        _leaders = leaders;
    }

    public static SenateBattleLeaders get() {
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

    /** Those this leader can play against: the ones of the other side of the Force. */
    public List<Entry> opponentsOf(Entry leader) {
        List<Entry> opponents = new ArrayList<>();
        for (Entry other : all())
            if (other.getSide() != leader.getSide())
                opponents.add(other);
        return opponents;
    }

    /** What winning a game of this many motions for credits pays for each credit bet: less for the favorite, more against the odds. */
    public double pays(int target, Entry yours, Entry theirs) {
        return ODDS.pays(target, yours.getId(), theirs.getId());
    }

    /** The picture of a politician, as the HoloNet shows them. */
    public static String portrait(Politician politician) {
        return "images/senate/" + politician.name().toLowerCase(Locale.ROOT).replace('_', '-') + ".webp";
    }

    /** The printed agendas in words. */
    static List<String> agendas(Collection<Agenda> agendas) {
        List<String> words = new ArrayList<>();
        for (Agenda agenda : agendas)
            words.add(agenda.getHumanReadable().toLowerCase(Locale.ROOT));
        return words;
    }

    /** A politician in a line: politics, agendas, what the conscience says and the game text. */
    public static String about(Politician politician) {
        return about(politician, false);
    }

    public static String about(Politician politician, boolean printed) {
        if (printed) {
            boolean leader = PrintedSenateBattleTable.isLeaderOfWar(politician), none = politician == Politician.RUNE_HAAKO || politician.isGuard();
            return (PrintedSenateBattleTable.isSenator(politician) ? "Senator. " : "") + (leader ? "Politics 4." : none ? "No politics." : "Politics " + politician.getPolitics() + ".")
                    + (leader || none ? "" : " Agenda: " + String.join(", ", agendas(politician.getAgendas())) + ".") + " " + PrintedSenateBattleTable.text(politician);
        }
        StringBuilder about = new StringBuilder("Politics " + politician.getPolitics() + ". Agenda: " + String.join(", ", agendas(politician.getAgendas())) + ".");
        for (Map.Entry<Issue, Position> stance : politician.getConscience().entrySet())
            about.append(stance.getValue() == Position.FOR ? " For " : " Against ").append(stance.getKey().getName().toLowerCase(Locale.ROOT)).append(".");
        return about.append(" ").append(politician.getText()).toString();
    }

    private static SenateBattleLeaders load() {
        try (InputStream in = SenateBattleLeaders.class.getResourceAsStream("/senatebattle/leaders.json")) {
            if (in == null)
                throw new IllegalStateException("There are no Senate leaders");
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the Senate leaders", e);
        }
    }

    static SenateBattleLeaders parse(String json) {
        Map<String, Entry> leaders = new LinkedHashMap<>();
        JSONArray list = JSON.parseObject(json).getJSONArray("leaders");
        for (int i = 0; i < list.size(); i++) {
            Entry entry = new Entry(list.getJSONObject(i));
            leaders.put(entry.getId(), entry);
        }
        return new SenateBattleLeaders(leaders);
    }
}
