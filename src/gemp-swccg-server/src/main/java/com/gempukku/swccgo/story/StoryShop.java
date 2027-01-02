package com.gempukku.swccgo.story;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The cards for sale in a story campaign and what they cost: {@code story/light-cards.json} (set, rarity, cards) is every
 * card a shop, a pack or a find can give. People of the films and the Operatives are not in it: they join in the story.
 */
public final class StoryShop {
    /** Buying a card, by rarity. Selling one pays a third. */
    public static final Map<String, Integer> PRICES = Map.of("C", 30, "U", 90, "R", 300);
    public static final int PACK_PRICE = 250;
    /** About the Light Side half of a booster pack, which is what a pack gives in a campaign of one side. */
    private static final String[] PACK = {"C", "C", "C", "C", "C", "U", "U", "R"};
    /** A shop has new cards after this many games. */
    public static final int RESTOCK = 3;

    private static final JSONObject CARDS = JSON.parseObject(StoryBook.read("/story/light-cards.json"));
    private static final Map<String, String> RARITY = new LinkedHashMap<>();

    static {
        for (String set : CARDS.keySet())
            for (String rarity : CARDS.getJSONObject(set).keySet())
                CARDS.getJSONObject(set).getJSONArray(rarity).forEach(card -> RARITY.put((String) card, rarity));
    }

    private StoryShop() {
    }

    /** What a campaign keeps of a shop. */
    public static class Stock {
        public List<String> cards = new ArrayList<>();
        /** How many games had been played when these cards came in. */
        public int since;
    }

    /** One card of this rarity from one of these sets. */
    static String any(Random random, List<Integer> sets, String rarity) {
        List<Object> all = new ArrayList<>();
        for (int set : sets) {
            JSONArray some = CARDS.getJSONObject(String.valueOf(set)).getJSONArray(rarity);
            if (some != null)
                all.addAll(some);
        }
        return (String) all.get(random.nextInt(all.size()));
    }

    /** Three commons, two uncommons and a rare, all different. */
    static List<String> stock(Random random, List<Integer> sets) {
        List<String> cards = new ArrayList<>();
        for (String rarity : List.of("C", "C", "C", "U", "U", "R")) {
            String card = any(random, sets, rarity);
            while (cards.contains(card))
                card = any(random, sets, rarity);
            cards.add(card);
        }
        return cards;
    }

    /** The Light Side cards of a booster pack of this set. */
    static List<String> pack(Random random, int set) {
        List<String> cards = new ArrayList<>();
        for (String rarity : PACK)
            cards.add(any(random, List.of(set), rarity));
        return cards;
    }

    static int price(String card) {
        return PRICES.get(RARITY.get(card));
    }

    /** What a shop pays for a card; 0 for one that it does not take (the story gave it). */
    static int worth(String card) {
        return RARITY.containsKey(card) ? price(card) / 3 : 0;
    }

    static boolean has(String card) {
        return RARITY.containsKey(card);
    }
}
