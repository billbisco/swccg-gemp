package com.gempukku.swccgo.ai.sabacc;

import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;

import java.util.*;

/**
 * One player's sabacc hand as the AI sees it: each card is a fixed number, a wild card (any value in a range), an
 * optional wild card (a perk: its destiny, or any value in the range), or a clone card (the value of another card in
 * the hand, or a perk value). Only the player's own hand and own deck are read, never the opponent's hidden cards.
 *
 * <p>The best plan is the assignment of values whose total is closest to 11 without going over; if every assignment
 * goes over, the lowest total (between two hands over 11, the lower one wins).</p>
 */
public final class SabaccHand {
    enum Kind {FIXED, WILD, OPTIONAL_WILD, CLONE}

    static final class Slot {
        final PhysicalCard card;
        final Kind kind;
        final int value;        // FIXED value, or the printed destiny of an OPTIONAL_WILD card
        final Integer cloneValue; // a CLONE card's optional perk value, or null

        Slot(PhysicalCard card, Kind kind, int value, Integer cloneValue) {
            this.card = card;
            this.kind = kind;
            this.value = value;
            this.cloneValue = cloneValue;
        }
    }

    /** A chosen value for every card in the hand. */
    public static final class Plan {
        public final int total;
        final Map<PhysicalCard, Integer> values;
        final Set<PhysicalCard> usedAsWild;

        Plan(int total, Map<PhysicalCard, Integer> values, Set<PhysicalCard> usedAsWild) {
            this.total = total;
            this.values = values;
            this.usedAsWild = usedAsWild;
        }

        public Integer valueOf(PhysicalCard card) {
            return values.get(card);
        }

        public boolean usesAsWild(PhysicalCard card) {
            return usedAsWild.contains(card);
        }
    }

    final List<Slot> slots;
    final int wildLow;
    final int wildHigh;

    SabaccHand(List<Slot> slots, int wildLow, int wildHigh) {
        this.slots = slots;
        this.wildLow = wildLow;
        this.wildHigh = wildHigh;
    }

    /** Is a total better than another for its owner? Closest to 11 without going over; otherwise the lower total. */
    public static boolean better(int total, int than) {
        if (total <= 11 && than <= 11)
            return total > than;
        if (total <= 11)
            return true;
        if (than <= 11)
            return false;
        return total < than;
    }

    /** Reads a player's sabacc hand (or the hand plus extra cards, for looking ahead at a draw). */
    public static SabaccHand read(SwccgGame game, String playerId, SabaccVariant variant, boolean wildAndClone,
                           Collection<PhysicalCard> hand) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiers = game.getModifiersQuerying();
        PhysicalCard character = sabaccCharacter(game, playerId);
        Filterable wild = wildAndClone && variant != null ? variant.wildCards() : Filters.none;
        Filterable clone = wildAndClone && variant != null ? variant.cloneCards() : Filters.none;
        Filterable optionalWild = Filters.none;
        Integer clonePerk = null;
        // At a sabacc table both players have the variant's perks, whoever is seated (ticket 89)
        boolean perksForEveryone = game.getSabaccTable() != null;
        if (wildAndClone && variant != null && (character != null || perksForEveryone)) {
            Map<Filterable, Filterable> wildPerks = variant.wildCardPerks();
            if (wildPerks != null)
                for (Map.Entry<Filterable, Filterable> perk : wildPerks.entrySet())
                    if (perksForEveryone || Filters.and(perk.getKey()).accepts(gameState, modifiers, character))
                        optionalWild = perk.getValue();
            Map<Filterable, Integer> clonePerks = variant.cloneCardPerks();
            if (clonePerks != null)
                for (Map.Entry<Filterable, Integer> perk : clonePerks.entrySet())
                    if (perksForEveryone || Filters.and(perk.getKey()).accepts(gameState, modifiers, character))
                        clonePerk = perk.getValue();
        }
        boolean mayNotUseWild = !SabaccTable.mayUseWildCards(game, playerId);
        int[] range = variant != null ? variant.wildRange() : new int[]{1, 6};

        List<Slot> slots = new ArrayList<>();
        for (PhysicalCard card : hand) {
            PhysicalCard cloned = card.getSabaccCardCloned();
            float set = card.getSabaccValue();
            int destiny = Math.round(modifiers.getDestiny(gameState, card));
            if (cloned != null && isInSabaccHand(card)) // in the deck it is what it copied in an earlier hand
                slots.add(new Slot(card, Kind.FIXED, Math.round(cloned.getSabaccValue()), null));
            else if (set >= 0 && isInSabaccHand(card))
                slots.add(new Slot(card, Kind.FIXED, Math.round(set), null));
            else if (!mayNotUseWild && Filters.and(wild).accepts(gameState, modifiers, card))
                slots.add(new Slot(card, Kind.WILD, 0, null));
            else if (Filters.and(clone).accepts(gameState, modifiers, card))
                slots.add(new Slot(card, Kind.CLONE, 0, clonePerk));
            else if (!mayNotUseWild && Filters.and(optionalWild).accepts(gameState, modifiers, card))
                slots.add(new Slot(card, Kind.OPTIONAL_WILD, destiny, null));
            else
                slots.add(new Slot(card, Kind.FIXED, destiny, null));
        }
        return new SabaccHand(slots, range[0], range[1]);
    }

    /** A card in the sabacc hand whose value has been set (by the engine for fixed cards, or by a choice). Cards
     *  not yet in a sabacc hand (looked-ahead draws) are never assigned. */
    private static boolean isInSabaccHand(PhysicalCard card) {
        return card.getZone() == com.gempukku.swccgo.common.Zone.SABACC_HAND
                || card.getZone() == com.gempukku.swccgo.common.Zone.REVEALED_SABACC_HAND;
    }

    static PhysicalCard sabaccCharacter(SwccgGame game, String playerId) {
        if (game.getGameState().getSabaccState() == null)
            return null;
        for (PhysicalCard character : game.getGameState().getSabaccState().getSabaccPlayers())
            if (character != null && playerId.equals(character.getOwner()))
                return character;
        return null;
    }

    /** The best assignment of values to the whole hand. */
    public Plan best() {
        List<Slot> free = new ArrayList<>();
        List<Slot> clones = new ArrayList<>();
        int fixed = 0;
        Map<PhysicalCard, Integer> values = new HashMap<>();
        List<Integer> fixedValues = new ArrayList<>();
        for (Slot slot : slots) {
            if (slot.kind == Kind.FIXED) {
                fixed += slot.value;
                values.put(slot.card, slot.value);
                fixedValues.add(slot.value);
            } else if (slot.kind == Kind.CLONE)
                clones.add(slot);
            else
                free.add(slot);
        }
        Plan[] bestPlan = {null};
        assign(free, 0, fixed, new HashMap<>(values), new HashSet<>(), new ArrayList<>(fixedValues), clones, bestPlan);
        return bestPlan[0];
    }

    private void assign(List<Slot> free, int index, int total, Map<PhysicalCard, Integer> values, Set<PhysicalCard> wilds,
                        List<Integer> nonCloneValues, List<Slot> clones, Plan[] bestPlan) {
        if (index == free.size()) {
            assignClones(clones, 0, total, values, wilds, nonCloneValues, bestPlan);
            return;
        }
        Slot slot = free.get(index);
        List<Integer> options = new ArrayList<>();
        if (slot.kind == Kind.OPTIONAL_WILD)
            options.add(-1 - slot.value); // encodes "not used as wild": its destiny
        for (int v = wildLow; v <= wildHigh; v++)
            options.add(v);
        for (int option : options) {
            boolean asWild = option >= 0;
            int v = asWild ? option : -1 - option;
            values.put(slot.card, v);
            if (asWild)
                wilds.add(slot.card);
            nonCloneValues.add(v);
            assign(free, index + 1, total + v, values, wilds, nonCloneValues, clones, bestPlan);
            nonCloneValues.remove(nonCloneValues.size() - 1);
            wilds.remove(slot.card);
        }
        values.remove(slot.card);
    }

    private void assignClones(List<Slot> clones, int index, int total, Map<PhysicalCard, Integer> values,
                              Set<PhysicalCard> wilds, List<Integer> nonCloneValues, Plan[] bestPlan) {
        if (index == clones.size()) {
            if (bestPlan[0] == null || better(total, bestPlan[0].total))
                bestPlan[0] = new Plan(total, new HashMap<>(values), new HashSet<>(wilds));
            return;
        }
        Slot slot = clones.get(index);
        Set<Integer> options = new TreeSet<>(nonCloneValues);
        if (slot.cloneValue != null)
            options.add(slot.cloneValue);
        if (options.isEmpty())
            options.add(0); // nothing to clone: the engine has no card to copy (should not happen with a 2-card hand)
        for (int v : options) {
            values.put(slot.card, v);
            assignClones(clones, index + 1, total + v, values, wilds, nonCloneValues, bestPlan);
        }
        values.remove(slot.card);
    }

    /** "fixed", "wild", "optionalWild" or "clone", for the card at this place in the hand. */
    public String kindOf(int index) {
        switch (slots.get(index).kind) {
            case WILD: return "wild";
            case OPTIONAL_WILD: return "optionalWild";
            case CLONE: return "clone";
            default: return "fixed";
        }
    }

    /** The lowest total this hand can be valued at. */
    public int lowest() {
        return extreme(false);
    }

    /** The highest total this hand can be valued at. */
    public int highest() {
        return extreme(true);
    }

    private int extreme(boolean high) {
        int total = 0;
        List<Integer> values = new ArrayList<>();
        for (Slot slot : slots) {
            int v;
            if (slot.kind == Kind.FIXED)
                v = slot.value;
            else if (slot.kind == Kind.WILD)
                v = high ? wildHigh : wildLow;
            else if (slot.kind == Kind.OPTIONAL_WILD)
                v = high ? Math.max(slot.value, wildHigh) : Math.min(slot.value, wildLow);
            else
                continue;
            values.add(v);
            total += v;
        }
        for (Slot slot : slots) {
            if (slot.kind != Kind.CLONE)
                continue;
            Integer v = null;
            for (int other : values)
                v = v == null ? other : high ? Math.max(v, other) : Math.min(v, other);
            if (slot.cloneValue != null)
                v = v == null ? slot.cloneValue : high ? Math.max(v, slot.cloneValue) : Math.min(v, slot.cloneValue);
            total += v == null ? 0 : v;
        }
        return total;
    }

    public int size() {
        return slots.size();
    }
}
