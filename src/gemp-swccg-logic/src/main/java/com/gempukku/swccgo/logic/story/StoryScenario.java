package com.gempukku.swccgo.logic.story;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How a game of a story campaign starts and how it can end, apart from the two decks. It comes from the campaign's own
 * file (JSON) and never changes during a game; what happens in the game is in {@link StoryState}.
 * <p>
 * Sites are named by their place in {@link #sites} (0 is the first). Plain fields, so that it reads and writes as JSON.
 */
public class StoryScenario {
    public static final String LIGHT = "light";
    public static final String DARK = "dark";

    /** The Light Side player controls the site at the end of any turn. */
    public static final String CONTROL_AT_END_OF_TURN = "control";
    /** No Dark Side character is left at the site. */
    public static final String CLEAR_SITE = "clearSite";
    /** No Dark Side character is left on the table. */
    public static final String CLEAR_TABLE = "clearTable";

    public String id;
    /** Where generic sites are. */
    public String planet = "Tatooine";
    /** The locations, in the order they lie on the table. A system lies apart from the sites. */
    public List<Site> sites = new ArrayList<>();
    public List<Placement> start = new ArrayList<>();
    /** Cards that are in the opening hand, by side; the rest of the hand is drawn. */
    public Map<String, List<String>> hands = new LinkedHashMap<>();
    public Rescue rescue;
    public Reinforcement reinforcement;
    public Ship ship;
    /** How the Light Side wins besides the Dark Side running out of Force: one of the constants above, or null. */
    public String lightWins;
    public int lightWinsAt;
    /** What people say when something happens: "rescue", "takeover". */
    public Map<String, List<Line>> lines = new LinkedHashMap<>();
    public List<Banter> banter = new ArrayList<>();

    public static class Site {
        public String card;
        /** Whose deck it comes from: "light" or "dark". */
        public String side;
    }

    /** A card that is on the table when the game starts. */
    public static class Placement {
        public String card;
        public String side;
        public int site;
        /** Cards on or aboard it, from the same deck: a weapon it carries, the rider of a creature vehicle. */
        public List<String> with = new ArrayList<>();
    }

    /** Somebody who comes to help: free, once, at the start of a Light Side turn. */
    public static class Rescue {
        public String card;
        public int site;
        /** The Light Side turn from which they come if at most half of the starting Life Force is left. */
        public int earlyTurn;
        /** The Light Side turn at which they come anyway. */
        public int lateTurn;
        /** Once they are here, the Light Side may leave with them in its move phase. */
        public boolean withdraw;
    }

    /** One more Dark Side card, free, at the end of a Dark Side turn. None if there is none left. */
    public static class Reinforcement {
        public String card;
        public int site;
        public int endOfTurn;
    }

    /** The starship to take: it stands at its site, out of the game, until a Light Side pilot takes it over. */
    public static class Ship {
        public String card;
        public String side;
        public int site;
        /** The location to reach with a pilot aboard. */
        public int goal;
    }

    public static class Line {
        public String speaker;
        public String text;
    }

    /** People who say something the first time they are together. */
    public static class Banter {
        public String id;
        /** Titles of cards that are at the same site, or (battle) in the same battle. */
        public List<String> together = new ArrayList<>();
        /** The title of the site, or null for any. */
        public String at;
        /** True when the ship that was taken over has to be there too. */
        public boolean ship;
        public boolean battle;
        public List<Line> lines = new ArrayList<>();
    }
}
