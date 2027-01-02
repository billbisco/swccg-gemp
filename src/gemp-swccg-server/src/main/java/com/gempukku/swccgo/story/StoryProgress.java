package com.gempukku.swccgo.story;

import com.alibaba.fastjson.JSON;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One story campaign: who the player is in it, what has happened (the "Galactic State" that later chapters read), and
 * where it stands. Saved as JSON after every step. Plain fields, so that it reads and writes as JSON.
 */
public class StoryProgress {
    public int version = 1;
    public String id;
    /** The book it is played from ("biggs-recruit"). */
    public String story;
    public String name;
    public String species;
    public String rank = "contact";
    public String profession;
    // For later: not asked in the prologue
    public String outfit;
    public String portraitOverride;
    public String family;

    /**
     * Where it stands: "scene:id", "game:id", "choose:id", "brief:id", "map", "sneak", "terminal" or "galaxy". The same
     * words as "next" in the book.
     */
    public String step;
    /** The line of the scene the player has got to. */
    public int beat;
    public Set<String> flags = new LinkedHashSet<>();
    /** Places that are hidden on the map until something reveals them, and have been. */
    public Set<String> revealed = new LinkedHashSet<>();
    /** The place the player is at or went to last, and where the token stands on the map (null: outside that place). */
    public String at;
    public Integer x;
    public Integer y;
    /** No patrol comes until the player has been somewhere. */
    public boolean safe = true;

    /** Cards owned in this campaign: blueprint id, copies. */
    public Map<String, Integer> collection = new LinkedHashMap<>();
    /** What the last steps gave, for the page to show once. */
    public List<String> news = new ArrayList<>();
    /** The same as cards: blueprint id, copies. */
    public Map<String, Integer> newCards = new LinkedHashMap<>();
    /** Achievements earned in this campaign, and of those the ones the page has not shown yet. */
    public List<String> achievements = new ArrayList<>();
    public List<String> newAchievements = new ArrayList<>();
    public String deliveryFrom;
    public int deliveries;
    public Sneak sneak;
    public Running running;
    /** The player's decks, and the one in use. The first is made when the story gives the starting cards. */
    public List<Map<String, Integer>> decks = new ArrayList<>();
    public int deck;
    public int credits;
    /** Credits the last game cost, for the page to show once. */
    public int lost;
    /** Force Links: each lets a deck have one card more. */
    public int links;
    /** Games that were played to their end. */
    public int games;
    public Map<String, StoryShop.Stock> shops = new LinkedHashMap<>();
    /** The campaign as it was before the answer to Biggs, so that it can be taken back. */
    public String checkpoint;
    public long startedAt;
    public long updatedAt;

    /** Three guards, one after the other. */
    public static class Sneak {
        public int guard;
        /** One letter a guard: w (watching) or a (looking away). */
        public String looks = "";
        public boolean crateUsed;
        public boolean dodgeUsed;
        /** The guard has seen the player, who may still dodge. */
        public boolean spotted;

        boolean isWatching(int which) {
            return looks.charAt(which) == 'w';
        }

        void look(int which, boolean watching) {
            looks = looks.substring(0, which) + (watching ? 'w' : 'a') + looks.substring(which + 1);
        }
    }

    /** The SWCCG game being played. */
    public static class Running {
        public String game;
        public String gameId;
        /** The site of a patrol. */
        public String site;
        /** False while the player has not decided yet: a patrol that stopped them. */
        public boolean accepted = true;
    }

    public boolean has(String flag) {
        return flags.contains(flag);
    }

    public int copies(String blueprintId) {
        return collection.getOrDefault(blueprintId, 0);
    }

    public String toJson() {
        return JSON.toJSONString(this);
    }

    public static StoryProgress fromJson(String json) {
        return JSON.parseObject(json, StoryProgress.class);
    }
}
