package com.gempukku.swccgo.odds;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.odds.OddsCard;
import com.gempukku.swccgo.logic.odds.OddsSide;
import com.gempukku.swccgo.logic.odds.OddsTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The two ready-made decks of Never Tell Me The Odds: 30 cards each, with three inserts. The two characters that start
 * on table are among the 30; the sites are extra.
 */
public final class OddsDecks {
    /** One side and its deck. */
    public static final class Entry {
        private final String _id;
        private final Side _side;
        private final String _name;
        private final List<String> _cards;

        private Entry(String id, Side side, String name, List<String> cards) {
            _id = id;
            _side = side;
            _name = name;
            _cards = List.copyOf(cards);
        }

        /** "light" or "dark". */
        public String getId() {
            return _id;
        }

        public Side getSide() {
            return _side;
        }

        /** Who leads this side: "Han Solo", "Grand Moff Tarkin". */
        public String getName() {
            return _name;
        }

        /** The 30 cards. */
        public List<String> getCards() {
            return _cards;
        }

        /** The seat when the computer plays this side, a bot name like the Hall's bots: "~Han_Solo". */
        public String getSeatId() {
            return "~" + _name.replaceAll("\\s+", "_");
        }

        public OddsSide atTable(String seat, boolean ai) {
            return new OddsSide(seat, _name, _side, ai);
        }

        /** A fresh copy of the deck: the sites this side brings, then the 30 cards. */
        public SwccgDeck deck(String deckName) {
            SwccgDeck deck = new SwccgDeck(deckName);
            if (_side == Side.LIGHT) {
                deck.addCard(OddsTable.SITE_CARDS[0]);
                deck.addCard(OddsTable.SITE_CARDS[1]);
            } else
                deck.addCard(OddsTable.SITE_CARDS[2]);
            for (String card : _cards)
                deck.addCard(card);
            return deck;
        }

        /** The 30 cards as the page shows them, each with "blueprintId", "title", "destiny", "text" and "count". */
        public List<Map<String, Object>> shownDeck(SwccgCardBlueprintLibrary library) {
            Map<String, Map<String, Object>> deck = new LinkedHashMap<>();
            for (String card : _cards) {
                Map<String, Object> shown = deck.get(card);
                if (shown != null) {
                    shown.put("count", (Integer) shown.get("count") + 1);
                    continue;
                }
                SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(card);
                shown = new LinkedHashMap<>();
                shown.put("blueprintId", card);
                shown.put("title", blueprint.getTitle());
                shown.put("destiny", blueprint.getDestiny());
                shown.put("text", OddsView.text(blueprint, OddsCard.forBlueprint(card)));
                shown.put("count", 1);
                deck.put(card, shown);
            }
            return new ArrayList<>(deck.values());
        }
    }

    private static final OddsDecks INSTANCE = new OddsDecks();

    private final Map<String, Entry> _decks = new LinkedHashMap<>();

    private OddsDecks() {
        _decks.put("light", new Entry("light", Side.LIGHT, "Han Solo", cards(
                // numbers and ability both: Luke Skywalker, Jedi Knight (6)
                "9_24", 1,
                // droids, numbers only: Artoo (6), R2-D2 (5), 8D8 (5), R4-E1 (4), R5-D4 (4), C-3PO
                "6_3", 1, "2_14", 1, "6_1", 1, "1_25", 2, "2_15", 2, "1_5", 1,
                // mining droids for the Timer Mines: LIN-V8K (3)
                "1_18", 3,
                // ability, low numbers: Han Solo, Leia Organa, Lieutenant Page, Corporal Janse, Lieutenant Greeve, Endor Scout Trooper
                "1_11", 1, "1_17", 1, "8_19", 1, "8_6", 1, "8_18", 1, "8_10", 2,
                // Never Tell Me The Odds, Timer Mine, A280 Sharpshooter Rifle
                "4_27", 6, "1_162", 4, "8_84", 3,
                // Lost In The Wilderness; Battle Plan starts on table
                "8_57", 2, "8_35", 1)));
        _decks.put("dark", new Entry("dark", Side.DARK, "Grand Moff Tarkin", cards(
                // numbers and ability both: Emperor Palpatine (6), Tech Mo'r (6)
                "9_109", 1, "2_105", 1,
                // droids, numbers only: CZ-4 (4), R4-M9 (4), R5-A2 (4)
                "6_100", 2, "1_193", 2, "2_101", 2,
                // mining droids for the Timer Mines: LIN-V8M (3)
                "1_186", 3,
                // ability, low numbers: Darth Vader, Grand Moff Tarkin, Commander Igar, Corporal Drazin, Navy Trooper
                "1_168", 1, "1_179", 1, "8_94", 1, "8_96", 1, "8_107", 2,
                // 3,720 To 1, Timer Mine, Assault Rifle
                "4_114", 6, "1_322", 4, "1_311", 3,
                // Always Thinking With Your Stomach, Program Trap; Battle Order starts on table
                "8_135", 2, "2_124", 2, "8_118", 1)));
    }

    private static List<String> cards(Object... pairs) {
        List<String> cards = new ArrayList<>();
        for (int i = 0; i < pairs.length; i += 2)
            for (int n = 0; n < (Integer) pairs[i + 1]; n++)
                cards.add((String) pairs[i]);
        return cards;
    }

    public static OddsDecks get() {
        return INSTANCE;
    }

    public Collection<Entry> all() {
        return _decks.values();
    }

    /** The side with this id ("light", "dark"), or null. */
    public Entry byId(String id) {
        return id == null ? null : _decks.get(id.trim().toLowerCase());
    }

    public Entry opponentOf(Entry entry) {
        return entry.getSide() == Side.LIGHT ? _decks.get("dark") : _decks.get("light");
    }

    /** What a win pays for each credit bet: the sides are taken as even until there are numbers that say otherwise. */
    public double pays() {
        return Stakes.paysFor(0.5);
    }
}
