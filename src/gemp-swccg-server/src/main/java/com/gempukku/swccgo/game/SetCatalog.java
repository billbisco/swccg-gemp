package com.gempukku.swccgo.game;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * What the Set filter of the deck builder and the merchant offers: every set by era, a choice for each whole era, and
 * the groups of card versions, with the number of cards each finds in a format. A choice's value is what the filter
 * takes after "set:", and the counts are made with the filter itself, so they are what the player will see.
 */
public class SetCatalog {
    /** Wiki articles whose title is not the name in {@link ExpansionSet}. */
    private static final Map<Integer, String> WIKI = new HashMap<>();
    /** Names of the Virtual Block releases that GEMP knows by number only. */
    private static final Map<Integer, String> RELEASES = new HashMap<>();
    /** What players also call a set. */
    private static final Map<Integer, String> SHORT = new HashMap<>();

    static {
        String[] titles = {"1", "Premiere Limited", "2", "A New Hope Limited", "3", "Hoth Limited", "4", "Dagobah Limited", "5", "Cloud City Limited",
                "6", "Jabba's Palace Limited", "8", "Endor (expansion)", "9", "Death Star II (expansion)", "10", "Reflections II: Expanding the Galaxy",
                "11", "Tatooine (expansion)", "12", "Coruscant (expansion)", "15", "Reflections Gold Remastered",
                "101", "Premiere Two-Player Introductory Game", "103", "Rebel Leader Packs", "104", "The Empire Strikes Back Introductory Two-Player Game",
                "1240", "Virtual Block 4", "1261", "Reflections IV (Virtual Block 6)", "1262", "Domain Of Evil (Virtual Block 6)", "1263", "Mercenaries (Virtual Block 6)",
                "1271", "Ultimate Power (Virtual Block 7)", "1272", "Ultimate Freedom (Virtual Block 7)", "1273", "Ultimate Conflict (Virtual Block 7)",
                "1274", "Ultimate Legacy (Virtual Block 7)", "1281", "Scoundrels (Virtual Block 8)", "1282", "Agents For Hire (Virtual Block 8)",
                "1283", "A Wretched Hive (Virtual Block 8)", "1291", "Republic At War (Virtual Block 9)", "1292", "Twilight Of The Republic (Virtual Block 9)",
                "301", "Virtual Set P"};
        for (int i = 0; i < titles.length; i += 2)
            WIKI.put(Integer.valueOf(titles[i]), titles[i + 1]);
        for (int set : new int[]{1262, 1271, 1273, 1274, 1281, 1282, 1283, 1291, 1292})
            RELEASES.put(set, WIKI.get(set).replaceAll(" \\(.*", ""));
        String[] names = {"1", "prem", "2", "anh", "4", "dag", "5", "cc", "6", "jp", "7", "se", "9", "ds2 dsii", "10", "ref2", "11", "tat", "12", "cor",
                "13", "ref3", "14", "tp", "15", "rg", "101", "2 player", "104", "esb 2 player", "105", "1st", "106", "otsd", "107", "2nd",
                "108", "ep pack", "109", "ecc", "110", "ejp", "111", "3rd", "112", "jpsd", "301", "p"};
        for (int i = 0; i < names.length; i += 2)
            SHORT.put(Integer.valueOf(names[i]), names[i + 1]);
    }

    public enum Era {
        DECIPHER("Decipher"), ORIGINAL("Virtual Original"), LEGACY("Virtual Legacy"), MODERN("Virtual Modern"), VERSIONS("Other versions");

        private final String _name;

        Era(String name) {
            _name = name;
        }

        /** The era of a set, or null for the numbers that are not sets a player looks for (withdrawn cards, playtesting). */
        static Era of(int set) {
            if (set <= 15 || (set >= 101 && set <= 112))
                return DECIPHER;
            if ((set >= 200 && set < 300) || set == ExpansionSet.DEMO_DECK.getSetNumber())
                return MODERN;
            if (set >= 1100 && set < 1200)
                return ORIGINAL;
            return set >= 1200 && set < 1300 ? LEGACY : null;
        }
    }

    /** One row of the list. label: its name below the heading of its era; name: its name standing alone. */
    public static class Choice {
        public final String value, label, name, words, wiki;
        public final Era era;
        public final boolean wholeEra;

        private Choice(Era era, boolean wholeEra, String value, String label, String name, String words, String wiki) {
            this.era = era;
            this.wholeEra = wholeEra;
            this.value = value;
            this.label = label;
            this.name = name;
            this.words = words;
            this.wiki = wiki;
        }
    }

    private final SwccgCardBlueprintLibrary _library;
    private final SwccgoFormatLibrary _formats;
    private final Collection<? extends CardItem> _pool;
    private final List<Choice> _choices = choices();
    private final Map<String, int[]> _counts = new ConcurrentHashMap<>();
    private Map<String, BitSet> _choicesOfCard;

    /** @param pool the cards that are counted: everything there is */
    public SetCatalog(SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats, Collection<? extends CardItem> pool) {
        _library = library;
        _formats = formats;
        _pool = pool;
    }

    public static List<Choice> choices() {
        List<Choice> result = new ArrayList<>();
        for (Era era : Era.values()) {
            if (era == Era.VERSIONS)
                continue;
            List<Choice> sets = new ArrayList<>();
            for (ExpansionSet set : ExpansionSet.values())
                if (Era.of(set.getSetNumber()) == era)
                    sets.add(choice(era, set));
            // 601 finds every Legacy card, also the two of no release
            String all = era == Era.LEGACY ? String.valueOf(ExpansionSet.LEGACY.getSetNumber())
                    : sets.stream().map(set -> set.value).collect(Collectors.joining(","));
            String label = "All " + era._name + " sets";
            result.add(new Choice(era, true, all, label, label, "", null));
            result.addAll(sets);
        }
        result.add(version(SortAndFilterCards.LEGACY_VERSIONS_SET_FILTER, "Legacy cards before their errata", "pre-errata versions"));
        result.add(version("701,702", "Withdrawn Virtual cards", "replaced blanked"));
        result.add(version(SortAndFilterCards.TEXT_STATES_SET_FILTER, "Older card texts", "printed decipher errata"));
        result.add(version(String.valueOf(ExpansionSet.PLAYTESTING.getSetNumber()), "Playtesting", ""));
        return Collections.unmodifiableList(result);
    }

    private static Choice version(String value, String name, String words) {
        return new Choice(Era.VERSIONS, false, value, name, name, words, null);
    }

    private static Choice choice(Era era, ExpansionSet set) {
        int number = set.getSetNumber();
        String full = set.getHumanReadable(), label = full, name = full, words = SHORT.getOrDefault(number, ""), wiki = full;
        if (era == Era.ORIGINAL) {
            label = full.replaceFirst("^Virtual Set:? ", number == ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS.getSetNumber() ? "" : "Set ");
            name = "Original Virtual " + label;
            int release = number - 1100;
            words = release == 0 ? "shields" : "ovs" + release + " vs" + release + " v" + release;
        } else if (era == Era.LEGACY) {
            if (RELEASES.containsKey(number))
                full += ": " + RELEASES.get(number);
            label = full.replaceFirst("^Virtual Block", "Block");
            name = "Legacy " + full;
            words = "vb" + full.replaceFirst("^Virtual Block ", "").replaceFirst(":.*", "");
        } else if (era == Era.MODERN && number < 300) {
            int release = number - 200;
            name = "Modern Virtual " + full;
            words = "vs" + release + " v" + release;
            wiki = "Virtual " + full;
        }
        return new Choice(era, false, String.valueOf(number), label, name, words, WIKI.getOrDefault(number, wiki));
    }

    /** For each of {@link #choices()} how many cards the filter finds with this format and that choice, and all of them last. */
    public int[] counts(String format) {
        return _counts.computeIfAbsent(format, this::count);
    }

    private int[] count(String format) {
        Map<String, BitSet> choicesOfCard = choicesOfCard();
        int[] result = new int[_choices.size() + 1];
        for (CardItem item : new SortAndFilterCards().process("product:card format:" + format, _pool, _library, _formats, Collections.emptyMap())) {
            result[_choices.size()]++;
            choicesOfCard.get(item.getBlueprintId()).stream().forEach(i -> result[i]++);
        }
        return result;
    }

    /** Which choices find a card does not depend on the format, so it is worked out once. */
    private synchronized Map<String, BitSet> choicesOfCard() {
        if (_choicesOfCard == null) {
            SortAndFilterCards filter = new SortAndFilterCards();
            Map<String, BitSet> result = new HashMap<>();
            for (CardItem item : _pool) {
                BitSet found = new BitSet();
                for (int i = 0; i < _choices.size(); i++)
                    if (filter.isInSets(item.getBlueprintId(), _choices.get(i).value.split(","), _library, _formats))
                        found.set(i);
                result.put(item.getBlueprintId(), found);
            }
            _choicesOfCard = result;
        }
        return _choicesOfCard;
    }

    /** {all, sets: [{era, value, label, name, words, wiki, whole, count}]}, the eras one after the other. */
    public JsonObject json(String format) {
        int[] counts = counts(format);
        JsonArray sets = new JsonArray();
        for (int i = 0; i < _choices.size(); i++) {
            Choice choice = _choices.get(i);
            JsonObject set = new JsonObject();
            set.addProperty("era", choice.era._name);
            set.addProperty("value", choice.value);
            set.addProperty("label", choice.label);
            set.addProperty("name", choice.name);
            set.addProperty("words", choice.words);
            if (choice.wiki != null)
                set.addProperty("wiki", choice.wiki);
            if (choice.wholeEra)
                set.addProperty("whole", true);
            set.addProperty("count", counts[i]);
            sets.add(set);
        }
        JsonObject result = new JsonObject();
        result.addProperty("all", counts[_choices.size()]);
        result.add("sets", sets);
        return result;
    }
}
