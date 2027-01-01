package com.gempukku.swccgo.sabacc.full;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.ai.sabacc.SabaccHand;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import com.gempukku.swccgo.sabacc.SabaccDealers;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * What the cards of a house deck count at sabacc, without a card game behind it (#91): resources/sabacc/card-values.json,
 * which a test compares with the rules of the card game. At a full table every hand counts at its best by itself: nobody
 * waits while five others choose the values of their wild cards.
 */
public final class SabaccValues {
    private static final JSONObject FILE = load();

    enum Kind {FIXED, WILD, OPTIONAL_WILD, CLONE}

    /** A card of the deck. {@code value}: of a fixed card, or of an optional wild card that is not used as one. */
    public record Card(String blueprintId, String title, Kind kind, int value) {
        /** Whether its value is never printed on it: no perfect sabacc with one of these. */
        boolean isVariable() {
            return kind == Kind.WILD || kind == Kind.CLONE;
        }
    }

    /** A hand at its best: the total, and what each card counts. */
    public record Best(int total, int[] values) {
    }

    private final SabaccDealers.Dealer _dealer;
    private final Map<String, Card> _cards = new HashMap<>();
    private final List<Card> _deck = new ArrayList<>();
    private final int _wildLow;
    private final int _wildHigh;
    private final Integer _clonePerk;

    private SabaccValues(SabaccDealers.Dealer dealer, JSONObject cards) {
        _dealer = dealer;
        SabaccVariant variant = dealer.getVariant();
        _wildLow = variant.wildRange()[0];
        _wildHigh = variant.wildRange()[1];
        _clonePerk = variant.cloneCardPerks() != null ? variant.cloneCardPerks().values().iterator().next() : null;
        for (String id : cards.keySet()) {
            JSONObject card = cards.getJSONObject(id);
            Kind kind = switch (card.getString("kind")) {
                case "wild" -> Kind.WILD;
                case "optionalWild" -> Kind.OPTIONAL_WILD;
                case "clone" -> Kind.CLONE;
                default -> Kind.FIXED;
            };
            _cards.put(id, new Card(id, card.getString("title"), kind, card.getIntValue("value")));
        }
        for (String id : dealer.getCards())
            if (_cards.containsKey(id))
                _deck.add(_cards.get(id));
    }

    /** The values of this house's deck, or null for a house without a full table. */
    public static SabaccValues of(String dealerId) {
        JSONObject cards = dealerId == null ? null : FILE.getJSONObject(dealerId);
        SabaccDealers.Dealer dealer = cards == null ? null : SabaccDealers.get().byId(dealerId);
        return dealer == null ? null : new SabaccValues(dealer, cards);
    }

    public SabaccDealers.Dealer dealer() {
        return _dealer;
    }

    /** The cards that can be dealt: the house deck without what lies on the table. */
    public List<Card> deck() {
        return _deck;
    }

    /** 11 with the first two cards, none of them wild or a clone. */
    public boolean isPerfect(List<Card> hand) {
        return hand.size() == 2 && !hand.get(0).isVariable() && !hand.get(1).isVariable() && hand.get(0).value + hand.get(1).value == 11;
    }

    /** The hand at its best: closest to 11 without going over, else the lowest. */
    public Best best(List<Card> hand) {
        Best[] best = {null};
        assign(hand, 0, 0, new int[hand.size()], best);
        return best[0];
    }

    private void assign(List<Card> hand, int at, int total, int[] values, Best[] best) {
        if (at == hand.size()) {
            clones(hand, total, values, best);
            return;
        }
        Card card = hand.get(at);
        if (card.kind == Kind.CLONE) {
            assign(hand, at + 1, total, values, best);
            return;
        }
        if (card.kind != Kind.WILD) {
            values[at] = card.value;
            assign(hand, at + 1, total + card.value, values, best);
        }
        if (card.kind != Kind.FIXED)
            for (int v = _wildLow; v <= _wildHigh; v++) {
                values[at] = v;
                assign(hand, at + 1, total + v, values, best);
            }
    }

    /** Every clone card copies another card of the hand that is none, or takes the value the variant allows a gambler; alone it counts 0. */
    private void clones(List<Card> hand, int total, int[] values, Best[] best) {
        List<Integer> clones = new ArrayList<>();
        TreeSet<Integer> options = new TreeSet<>();
        for (int i = 0; i < values.length; i++)
            if (hand.get(i).kind == Kind.CLONE)
                clones.add(i);
            else
                options.add(values[i]);
        if (_clonePerk != null)
            options.add(_clonePerk);
        if (options.isEmpty())
            options.add(0);
        clone(clones, 0, options, total, values, best);
    }

    private void clone(List<Integer> clones, int at, TreeSet<Integer> options, int total, int[] values, Best[] best) {
        if (at == clones.size()) {
            if (best[0] == null || SabaccHand.better(total, best[0].total))
                best[0] = new Best(total, values.clone());
            return;
        }
        for (int v : options) {
            values[clones.get(at)] = v;
            clone(clones, at + 1, options, total + v, values, best);
        }
    }

    private static JSONObject load() {
        try (InputStream in = SabaccValues.class.getResourceAsStream("/sabacc/card-values.json")) {
            return in == null ? new JSONObject() : JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the sabacc card values", e);
        }
    }
}
