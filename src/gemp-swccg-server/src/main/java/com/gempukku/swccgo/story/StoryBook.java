package com.gempukku.swccgo.story;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.gempukku.swccgo.logic.story.StoryScenario;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A story campaign as written in {@code story/light-prologue.json}: its scenes, choices, games, places and decks. The
 * server plays from it and the page shows from it, so the story can change without changing code (docs/story-campaign.md).
 */
public class StoryBook {
    public String id;
    public String side;
    public String title;
    public String campaign;
    /** Who a player can be, and what they did before. Each choice is a pack of fixed cards to start with. */
    public List<Background> species = new ArrayList<>();
    public List<Background> professions = new ArrayList<>();
    public Map<String, String> ranks = new LinkedHashMap<>();
    /** What the player reads about a flag in the Galactic State. */
    public Map<String, String> flags = new LinkedHashMap<>();
    /** Finished: open to everybody. Until then only the Test server and administrators have it. */
    public boolean ready;
    public String start;
    public Map<String, Scene> scenes = new LinkedHashMap<>();
    public Map<String, Choice> choices = new LinkedHashMap<>();
    public Map<String, Game> games = new LinkedHashMap<>();
    public Map<String, Place> places = new LinkedHashMap<>();
    public List<StoryScenario.Banter> banter = new ArrayList<>();
    /** The Dark Side's decks: "1_194*2", ... in order. A game takes as many from the top as the player's deck has cards. */
    public Map<String, List<String>> decks = new LinkedHashMap<>();
    /** What every player starts with beside the two packs. */
    public List<String> startDeck = new ArrayList<>();
    /** Ids of the games that are fought against enemies who walk the map. */
    public List<String> wandering = new ArrayList<>();
    /** Cards that get the player around faster, and the map's name for that. */
    public Map<String, String> vehicles = new LinkedHashMap<>();
    /** One of these for a won patrol or a delivery. */
    public List<String> pool = new ArrayList<>();
    public Map<String, String> patrolSite = new LinkedHashMap<>();
    public Sneak sneak;
    public JSONObject terminal;
    /** The planets to travel to. Their actions are what the player can go and do there. */
    public Map<String, Place> galaxy = new LinkedHashMap<>();
    public List<Objective> objectives = new ArrayList<>();
    /** Earned once the campaign has these flags (rows in achievements/catalog-b91.json). */
    public List<Achievement> achievements = new ArrayList<>();

    public static class Background {
        public String id;
        public String name;
        /** Species are shown in these groups. */
        public String group;
        /** The homeworld, if the campaign goes there. */
        public String home;
        public String text;
        /** "7_13*2": the cards of the pack. */
        public List<String> cards = new ArrayList<>();

        public Map<String, Integer> pack() {
            Map<String, Integer> pack = new LinkedHashMap<>();
            for (String card : cards) {
                String[] copies = card.split("\\*");
                pack.merge(copies[0], copies.length > 1 ? Integer.parseInt(copies[1]) : 1, Integer::sum);
            }
            return pack;
        }
    }

    public static Background find(List<Background> all, String id) {
        return all.stream().filter(one -> one.id.equals(id)).findFirst().orElse(null);
    }

    /** Whether the book still has this step: a campaign saved before the story changed may stand at one that is gone. */
    public boolean hasStep(String step) {
        String what = step.substring(step.indexOf(':') + 1);
        return switch (step.substring(0, Math.max(0, step.indexOf(':')))) {
            case "scene" -> scenes.containsKey(what);
            case "choose" -> choices.containsKey(what);
            case "game", "brief" -> games.containsKey(what);
            default -> true;
        };
    }

    /** Something that is only there with these flags and without those. */
    public static class Conditional {
        @JSONField(name = "if")
        public List<String> with = new ArrayList<>();
        public List<String> unless = new ArrayList<>();

        public boolean applies(StoryProgress progress) {
            return progress.flags.containsAll(with) && unless.stream().noneMatch(progress::has);
        }
    }

    public static class Achievement extends Conditional {
        public String id;
    }

    public static class Scene {
        /** Words that roll up the screen before the first line: a title and lines. */
        public JSONObject crawl;
        public List<JSONObject> beats = new ArrayList<>();
        @JSONField(name = "do")
        public List<String> effects = new ArrayList<>();
        public String next;
    }

    public static class Choice {
        public String bg;
        public String portrait;
        public String text;
        public boolean checkpoint;
        public List<Option> options = new ArrayList<>();
    }

    public static class Option extends Conditional {
        public String id;
        public String label;
        public String hint;
        /** Credits the player needs for it and pays. */
        public int cost;
        /** True for what moves the story on. */
        public boolean story;
        @JSONField(name = "do")
        public List<String> effects = new ArrayList<>();
        public String next;
    }

    public static class Place {
        public String name;
        /** The card whose site a patrol near here is fought at. */
        public String site;
        public String bg;
        public String text;
        public String town;
        public boolean delivery;
        /** Cards are bought and sold here. */
        public Shop shop;
        public Integer x;
        public Integer y;
        public Map<String, Place> spots = new LinkedHashMap<>();
        public List<Option> actions = new ArrayList<>();
    }

    public static class Shop {
        public String keeper;
        public List<Integer> sets = new ArrayList<>();
        /** The set of its booster packs, if it has any. */
        public Integer pack;
        /** With this flag everything costs a fifth less: these people remember the player. */
        public String friend;
    }

    public static class Objective extends Conditional {
        public String text;
        public String place;
    }

    public static class Sneak {
        public String bg;
        public List<Guard> guards = new ArrayList<>();
        public List<String> done = new ArrayList<>();
        public String next;
        public String caught;
    }

    public static class Guard {
        public String portrait;
        public boolean watching;
    }

    public static class Game {
        public String format;
        public String title;
        public String opponent;
        public String goal;
        /** The Dark Side's deck in {@link #decks}. The Light Side plays the player's own. */
        public String dark;
        /** "1_129>106_8": one copy of the first card of the Dark Side's deck is replaced by the second. */
        public List<String> swap = new ArrayList<>();
        /** What the enemy says when they stop the player, and their picture. */
        public String greeting;
        public String portrait;
        /** What a win pays, and what a loss costs (never more than the player has). */
        public int credits;
        public int fee;
        /** Cards the Light Side cannot do without: lent for the game, on top of the deck, if it lacks them. */
        public List<String> essential = new ArrayList<>();
        /** Fought where the player is. */
        public boolean place;
        public boolean banter;
        /** The enemy plans ahead instead of playing whatever comes to hand. */
        public boolean clever;
        /** What the briefing says about how the player knows where the enemies are. */
        public String intel;
        /** Where "Not yet" leads from the briefing. */
        public String back = "map";
        public StoryScenario scenario;
        /** By outcome: "won", "lost", "withdrew", "lostEarly" (before help came). */
        public Map<String, Result> results = new LinkedHashMap<>();
    }

    public static class Result {
        @JSONField(name = "do")
        public List<String> effects = new ArrayList<>();
        /** Only the first time the game is won. */
        public List<String> first = new ArrayList<>();
        /** Where it goes on after the next times; null for the same as the first time. */
        public String again;
        public String next;
    }

    static String read(String path) {
        try (InputStream in = StoryBook.class.getResourceAsStream(path)) {
            if (in == null)
                throw new IllegalStateException(path + " is missing");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exp) {
            throw new IllegalStateException("Unable to read " + path, exp);
        }
    }

    public static StoryBook lightPrologue() {
        return JSON.parseObject(read("/story/light-prologue.json"), StoryBook.class);
    }

    /** The overworld, for the page: places, roads, pictures and speeds. */
    public static String tatooineMap() {
        return read("/story/tatooine-map.json");
    }
}
