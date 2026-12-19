package com.gempukku.swccgo.sabacc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * The eight sabacc dealers (swccg-guild/work#89): each a character with a 60-card deck built for their variant of
 * sabacc, from Bill's dealer lists (resources/sabacc/dealer-decks.json). A dealer's deck is the house's deck at a
 * table, and players without a deck of their own may borrow one ("Library deck").
 */
public final class SabaccDealers {
    /** One dealer. */
    public static final class Dealer {
        private final String _id;
        private final String _name;
        private final String _side;
        private final SabaccVariant _variant;
        private final String _art;
        private final String _lair;
        private final String _lairTitle;
        private final List<String> _cards;
        private double _housePays = 1.0;
        private double _housePaysFair = 1.0;
        private double _cheatRate;

        Dealer(String id, String name, String side, SabaccVariant variant, String art, String lair, String lairTitle, List<String> cards) {
            _id = id;
            _name = name;
            _side = side;
            _variant = variant;
            _art = art;
            _lair = lair;
            _lairTitle = lairTitle;
            _cards = Collections.unmodifiableList(cards);
        }

        /** A short id: "rkik", "lando-dark" ... */
        public String getId() {
            return _id;
        }

        /** The dealer character's name, as the card's title begins: "R'kik D'nec". */
        public String getName() {
            return _name;
        }

        /** "LIGHT" or "DARK". */
        public String getSide() {
            return _side;
        }

        public SabaccVariant getVariant() {
            return _variant;
        }

        /** The dealer's picture in /gemp-swccg/images/sabacc/ (also the lair background's key). */
        public String getArt() {
            return _art;
        }

        /** The dealer's seat at a table, a bot name like the Hall's bots: "~Rkik_Dnec", "~Lando_Calrissian". */
        public String getSeatId() {
            return "~" + _name.replaceAll("[^A-Za-z0-9 ]", "").trim().replaceAll("\\s+", "_");
        }

        /** The blueprint ID of the dealer's lair, the site laid on the table. */
        public String getLair() {
            return _lair;
        }

        /** The lair's card title: "Tatooine: Dune Sea". */
        public String getLairTitle() {
            return _lairTitle;
        }

        /** What a punter's win pays per unit bet at this dealer's table (the house odds, tuned per dealer so each
         *  table keeps a small house edge; see the "house" notes in dealer-decks.json). */
        public double getHousePays() {
            return _housePays;
        }

        /** The house odds at this dealer's table: with wild and clone cards, or with none ("no wild or clone cards"). */
        public double getHousePays(boolean fairDecks) {
            return fairDecks ? _housePaysFair : _housePays;
        }

        /** How often this dealer palms a better card when his hand is poor (Lando only); 0 for an honest dealer. */
        public double getCheatRate() {
            return _cheatRate;
        }

        public List<String> getCards() {
            return _cards;
        }

        /** A fresh copy of the dealer's deck. */
        public SwccgDeck deck(String deckName) {
            SwccgDeck deck = new SwccgDeck(deckName);
            for (String card : _cards)
                deck.addCard(card);
            return deck;
        }
    }

    private static final SabaccDealers INSTANCE = load();
    private final Map<String, Dealer> _dealers;

    private SabaccDealers(Map<String, Dealer> dealers) {
        _dealers = dealers;
    }

    public static SabaccDealers get() {
        return INSTANCE;
    }

    /** All dealers, in the order of Bill's lists. */
    public Collection<Dealer> all() {
        return _dealers.values();
    }

    /** The dealer with this id, or null. */
    public Dealer byId(String id) {
        return id == null ? null : _dealers.get(id.trim().toLowerCase(Locale.ROOT));
    }

    private static SabaccDealers load() {
        Map<String, Dealer> dealers = new LinkedHashMap<>();
        try (InputStream in = SabaccDealers.class.getResourceAsStream("/sabacc/dealer-decks.json")) {
            if (in == null)
                return new SabaccDealers(dealers);
            JSONArray decks = JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getJSONArray("decks");
            for (int i = 0; i < decks.size(); i++) {
                JSONObject deck = decks.getJSONObject(i);
                List<String> cards = new ArrayList<>();
                for (Object card : deck.getJSONArray("cards"))
                    cards.add((String) card);
                Dealer dealer = new Dealer(deck.getString("id"), deck.getString("dealer"), deck.getString("side"),
                        SabaccVariant.forName(deck.getString("variant")), deck.getString("art"), deck.getString("lair"), deck.getString("lairTitle"), cards);
                if (deck.containsKey("housePays"))
                    dealer._housePays = deck.getDoubleValue("housePays");
                if (deck.containsKey("housePaysFair"))
                    dealer._housePaysFair = deck.getDoubleValue("housePaysFair");
                if (deck.containsKey("cheatRate"))
                    dealer._cheatRate = deck.getDoubleValue("cheatRate");
                dealers.put(dealer.getId(), dealer);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the sabacc dealer decks", e);
        }
        return new SabaccDealers(dealers);
    }
}
