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
        private boolean _hall = true;
        private boolean _campaign;
        private String _species;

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

        /** True when the dealer has a table of their own in the Hall; campaign-only dealers don't (swccg-guild/work#1802). */
        public boolean isHall() {
            return _hall;
        }

        /** True for a dealer from the campaign's cast (resources/sabacc/campaign-dealers.json). */
        public boolean isCampaign() {
            return _campaign;
        }

        /** The dealer's species, for their lines ("Jawa", "Human" ...), or null. */
        public String getSpecies() {
            return _species;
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

    /** The dealer of the other side of the Force who plays the same kind of sabacc, or the same one when there is none. */
    public Dealer acrossFrom(Dealer dealer) {
        for (Dealer other : all())
            if (other.getVariant() == dealer.getVariant() && !other.getSide().equals(dealer.getSide()))
                return other;
        return dealer;
    }

    public static SabaccDealers get() {
        return INSTANCE;
    }

    /** The Hall's dealers, in the order of Bill's lists (campaign-only dealers are left out). */
    public Collection<Dealer> all() {
        List<Dealer> hall = new ArrayList<>();
        for (Dealer dealer : _dealers.values())
            if (dealer.isHall())
                hall.add(dealer);
        return hall;
    }

    /** Every dealer, the campaign's cast included. */
    public Collection<Dealer> everyone() {
        return _dealers.values();
    }

    /** The dealer with this id (any dealer, the campaign's cast included), or null. */
    public Dealer byId(String id) {
        return id == null ? null : _dealers.get(id.trim().toLowerCase(Locale.ROOT));
    }

    private static SabaccDealers load() {
        Map<String, Dealer> dealers = new LinkedHashMap<>();
        read("/sabacc/dealer-decks.json", false, dealers);
        // The campaign's cast (swccg-guild/work#1802): same entries, campaign-only unless "hall": true
        read("/sabacc/campaign-dealers.json", true, dealers);
        return new SabaccDealers(dealers);
    }

    private static void read(String resource, boolean campaign, Map<String, Dealer> dealers) {
        try (InputStream in = SabaccDealers.class.getResourceAsStream(resource)) {
            if (in == null)
                return;
            JSONObject file = JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            JSONArray decks = file.getJSONArray("decks");
            if (decks == null)
                decks = file.getJSONArray("dealers");
            if (decks == null)
                return;
            for (int i = 0; i < decks.size(); i++) {
                JSONObject deck = decks.getJSONObject(i);
                List<String> cards = new ArrayList<>();
                for (Object card : deck.getJSONArray("cards"))
                    cards.add((String) card);
                Dealer dealer = new Dealer(deck.getString("id").trim().toLowerCase(Locale.ROOT), deck.getString("dealer"), deck.getString("side"),
                        SabaccVariant.forName(deck.getString("variant")), deck.getString("art"), deck.getString("lair"), deck.getString("lairTitle"), cards);
                if (deck.containsKey("housePays"))
                    dealer._housePays = deck.getDoubleValue("housePays");
                if (deck.containsKey("housePaysFair"))
                    dealer._housePaysFair = deck.getDoubleValue("housePaysFair");
                if (deck.containsKey("cheatRate"))
                    dealer._cheatRate = deck.getDoubleValue("cheatRate");
                dealer._campaign = campaign || deck.getBooleanValue("campaign");
                dealer._hall = deck.containsKey("hall") ? deck.getBooleanValue("hall") : !campaign;
                dealer._species = deck.getString("species");
                if (dealers.containsKey(dealer.getId()))
                    throw new IllegalStateException("Two sabacc dealers have the id '" + dealer.getId() + "' (" + resource + ")");
                dealers.put(dealer.getId(), dealer);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + resource, e);
        }
    }
}
