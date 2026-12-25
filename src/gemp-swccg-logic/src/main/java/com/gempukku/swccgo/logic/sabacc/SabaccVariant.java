package com.gempukku.swccgo.logic.sabacc;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.effects.PlaySabaccEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.HashMap;
import java.util.Map;

/**
 * The four kinds of sabacc in the card game, each played by a Light Side and a Dark Side Interrupt with the same
 * rules. The Interrupt cards and the sabacc table mode (swccg-guild/work#89) both build their sabacc game here, so
 * the wild cards, clone cards and their perks are written once, as the card text says.
 */
public enum SabaccVariant {
    /** Cloud City Sabacc (5_39 Light, 5_134 Dark). Wild cards (1-6): Lando, Weather Vane. Clone cards: locations,
     *  Ugnaughts. A gambler may clone 0. */
    CLOUD_CITY("Cloud City", "5_39", "5_134"),
    /** Dune Sea Sabacc (6_65 Light, 6_153 Dark). Wild cards (0-7): sandcrawler sites, Magnetic Suction Tube, Jawa
     *  Siesta, Jawa Pack. Clone cards: Tatooine locations, sandcrawlers, Jawa weapons, Utinni! */
    DUNE_SEA("Dune Sea", "6_65", "6_153"),
    /** Jabba's Palace Sabacc (6_67 Light, 6_156 Dark). Wild cards (1-6): Passenger Deck, deserts. Clone cards:
     *  aliens, Jabba's Palace sites. A gambler or Jabba may clone 4. */
    JABBAS_PALACE("Jabba's Palace", "6_67", "6_156"),
    /** Trooper Sabacc (7_109 Light, 7_267 Dark). Wild cards (2-7): Imperial and Rebel leaders; a trooper may treat
     *  weapons as wild. Clone cards: locations, droids. */
    TROOPER("Trooper", "7_109", "7_267");

    private final String _name;
    private final String _lightBlueprintId;
    private final String _darkBlueprintId;

    SabaccVariant(String name, String lightBlueprintId, String darkBlueprintId) {
        _name = name;
        _lightBlueprintId = lightBlueprintId;
        _darkBlueprintId = darkBlueprintId;
    }

    /** The name shown to players: "Dune Sea", "Cloud City" ... */
    public String getName() {
        return _name;
    }

    public String getLightBlueprintId() {
        return _lightBlueprintId;
    }

    public String getDarkBlueprintId() {
        return _darkBlueprintId;
    }

    /** The variant whose Interrupt has this blueprint ID, or null. */
    public static SabaccVariant forBlueprint(String blueprintId) {
        for (SabaccVariant variant : values()) {
            if (variant._lightBlueprintId.equals(blueprintId) || variant._darkBlueprintId.equals(blueprintId))
                return variant;
        }
        return null;
    }

    /** The variant with this name ("Dune Sea") or enum name ("DUNE_SEA"), or null. */
    public static SabaccVariant forName(String name) {
        if (name == null)
            return null;
        for (SabaccVariant variant : values()) {
            if (variant._name.equalsIgnoreCase(name.trim()) || variant.name().equalsIgnoreCase(name.trim()))
                return variant;
        }
        return null;
    }

    /** The cards that are wild cards in this variant (their value is chosen within {@link #wildRange()}). */
    public Filter wildCards() {
        switch (this) {
            case CLOUD_CITY:
                return Filters.or(Filters.Lando, Filters.Weather_Vane);
            case DUNE_SEA:
                return Filters.or(Filters.sandcrawler_site, Filters.Magnetic_Suction_Tube, Filters.Jawa_Siesta, Filters.Jawa_Pack);
            case JABBAS_PALACE:
                return Filters.or(Filters.Passenger_Deck, Filters.desert);
            case TROOPER:
            default:
                return Filters.and(Filters.or(Filters.Imperial, Filters.Rebel), Filters.leader);
        }
    }

    /** Extra wild cards for some sabacc players: Trooper Sabacc lets a trooper treat weapons as wild. Or null. */
    public Map<Filterable, Filterable> wildCardPerks() {
        if (this != TROOPER)
            return null;
        Map<Filterable, Filterable> perks = new HashMap<Filterable, Filterable>();
        perks.put(Filters.trooper, Filters.weapon);
        return perks;
    }

    /** The cards that are clone cards in this variant (they take the value of another card in the hand). */
    public Filter cloneCards() {
        switch (this) {
            case CLOUD_CITY:
                return Filters.or(Filters.location, Filters.Ugnaught);
            case DUNE_SEA:
                return Filters.or(Filters.Tatooine_location, Filters.sandcrawler, Filters.Jawa_weapon, Filters.Utinni);
            case JABBAS_PALACE:
                return Filters.or(Filters.alien, Filters.Jabbas_Palace_site);
            case TROOPER:
            default:
                return Filters.or(Filters.location, Filters.droid);
        }
    }

    /** A value some sabacc players may give a clone card instead: a gambler may clone 0 (Cloud City), a gambler or
     *  Jabba may clone 4 (Jabba's Palace). Or null. */
    public Map<Filterable, Integer> cloneCardPerks() {
        Map<Filterable, Integer> perks = new HashMap<Filterable, Integer>();
        if (this == CLOUD_CITY)
            perks.put(Filters.gambler, 0);
        else if (this == JABBAS_PALACE)
            perks.put(Filters.or(Filters.gambler, Filters.Jabba), 4);
        else
            return null;
        return perks;
    }

    /**
     * The sabacc game this variant plays.
     *
     * @param action             the action playing sabacc; its source is the sabacc Interrupt
     * @param playersCharacter   the character playing sabacc for the player performing the action, or null
     * @param opponentsCharacter the opponent's character playing sabacc, or null (an "unseen adversary")
     * @param stakes             the cards the winner may take, as the Interrupt says; Filters.none at a sabacc table
     * @param wildAndCloneCards  false for no wild cards, clone cards or their perks
     */
    public PlaySabaccEffect playSabacc(Action action, PhysicalCard playersCharacter, PhysicalCard opponentsCharacter,
                                       Filterable stakes, boolean wildAndCloneCards) {
        int[] range = wildRange();
        if (!wildAndCloneCards)
            return new PlaySabaccEffect(action, playersCharacter, opponentsCharacter, Filters.none, range[0], range[1],
                    Filters.none, stakes);
        Map<Filterable, Filterable> wildCardPerks = wildCardPerks();
        Map<Filterable, Integer> cloneCardPerks = cloneCardPerks();
        if (wildCardPerks != null)
            return new PlaySabaccEffect(action, playersCharacter, opponentsCharacter, wildCards(), range[0], range[1], wildCardPerks, cloneCards(), stakes);
        if (cloneCardPerks != null)
            return new PlaySabaccEffect(action, playersCharacter, opponentsCharacter, wildCards(), range[0], range[1], cloneCards(), cloneCardPerks, stakes);
        return new PlaySabaccEffect(action, playersCharacter, opponentsCharacter, wildCards(), range[0], range[1], cloneCards(), stakes);
    }

    /** The house rules in plain words, as on the Interrupt: what is wild (and from what to what), what clones. */
    public String describeRules() {
        int[] range = wildRange();
        String wild;
        String clone;
        switch (this) {
            case CLOUD_CITY:
                wild = "Lando and Weather Vane";
                clone = "locations and Ugnaughts. A gambler may clone 0";
                break;
            case DUNE_SEA:
                wild = "sandcrawler sites, Magnetic Suction Tube, Jawa Siesta and Jawa Pack";
                clone = "Tatooine locations, sandcrawlers, Jawa weapons and Utinni!";
                break;
            case JABBAS_PALACE:
                wild = "Passenger Deck and deserts";
                clone = "aliens and Jabba's Palace sites. A gambler or Jabba may clone 4";
                break;
            case TROOPER:
            default:
                wild = "Imperial and Rebel leaders, and weapons for troopers (both players at a table)";
                clone = "locations and droids";
                break;
        }
        return "Wild, any value " + range[0] + "\u2013" + range[1] + ": " + wild + ". Clone, copies a card in your hand: " + clone
                + (clone.endsWith("!") ? "" : ".");
    }

    /** The wild cards in a few words, for the table's rules panel: "Wild 0\u20137: sandcrawler sites, ...". */
    public String shortWild() {
        int[] range = wildRange();
        String wild;
        switch (this) {
            case CLOUD_CITY: wild = "Lando, Weather Vane"; break;
            case DUNE_SEA: wild = "sandcrawler sites, Magnetic Suction Tube, Jawa Siesta, Jawa Pack"; break;
            case JABBAS_PALACE: wild = "Passenger Deck, deserts"; break;
            case TROOPER:
            default: wild = "Imperial and Rebel leaders, weapons"; break;
        }
        return "Wild " + range[0] + "\u2013" + range[1] + ": " + wild;
    }

    /** The clone cards in a few words, for the table's rules panel: "Clone: locations, droids". */
    public String shortClone() {
        switch (this) {
            case CLOUD_CITY: return "Clone: locations, Ugnaughts";
            case DUNE_SEA: return "Clone: Tatooine locations, sandcrawlers, Jawa weapons, Utinni!";
            case JABBAS_PALACE: return "Clone: aliens, Jabba's Palace sites";
            case TROOPER:
            default: return "Clone: locations, droids";
        }
    }

    /** {@link #describeTablePerks} in one short line: "You're a gambler: you may clone 0". */
    public String shortTablePerk(boolean wildAndCloneCards) {
        if (!wildAndCloneCards)
            return "No wild or clone cards: every card counts its destiny";
        switch (this) {
            case CLOUD_CITY: return "You're a gambler: you may clone 0";
            case JABBAS_PALACE: return "You're a gambler: you may clone 4";
            case TROOPER: return "You're a trooper: weapons are wild for you";
            case DUNE_SEA:
            default: return "You're a gambler (no extra perk here)";
        }
    }

    /**
     * At a sabacc table (swccg-guild/work#89) the player and the dealer both count as gamblers (and, at Trooper
     * Sabacc, as troopers), so each card's "a gambler may ..." perk is theirs. This says so in plain words, with the
     * perk it gives in this variant; {@code wildAndCloneCards} false (no wild or clone cards) has no perks.
     */
    public String describeTablePerks(boolean wildAndCloneCards) {
        String who = "At this table you count as a gambler, and so does the dealer";
        if (!wildAndCloneCards)
            return who + ". With no wild or clone cards there are no perks.";
        switch (this) {
            case CLOUD_CITY:
                return who + ", so \u201cA gambler may clone 0\u201d applies to you: either of you may give a clone card the value 0.";
            case JABBAS_PALACE:
                return who + ", so \u201cA gambler may clone 4\u201d applies to you: either of you may give a clone card the value 4.";
            case TROOPER:
                return who + ", and both of you count as troopers, so weapons are wild cards for both of you.";
            case DUNE_SEA:
            default:
                return who + ". Dune Sea Sabacc gives gamblers no extra perk.";
        }
    }

    /** The values a wild card may take in this variant, as {lowest, highest}. */
    public int[] wildRange() {
        switch (this) {
            case DUNE_SEA:
                return new int[]{0, 7};
            case TROOPER:
                return new int[]{2, 7};
            case CLOUD_CITY:
            case JABBAS_PALACE:
            default:
                return new int[]{1, 6};
        }
    }
}
