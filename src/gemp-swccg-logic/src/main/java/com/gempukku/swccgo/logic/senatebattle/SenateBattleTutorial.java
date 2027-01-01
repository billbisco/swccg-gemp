package com.gempukku.swccgo.logic.senatebattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * What is prepared in a first game, so that everything there is to learn comes up: the cards that both sides draw before the
 * first battle. The rest of the decks is shuffled as always.
 */
public final class SenateBattleTutorial {
    /** The cards that explain themselves, in the order in which they are preferred. */
    private static final List<Tactic> FIRST_CARDS = List.of(Tactic.VOTE_NOW, Tactic.GO_BACK, Tactic.MIGHT, Tactic.LEADERSHIP, Tactic.ADD);
    /** What the other side holds: nothing that takes a senator away in the first battle. */
    private static final List<Tactic> THEIR_CARDS = List.of(Tactic.LEAVING, Tactic.HOVERCAM, Tactic.SECURITY_CONTROL, Tactic.GO_BACK, Tactic.STAY_HERE, Tactic.ALTER, Tactic.MIGHT);
    private static final int SENATORS = 5;
    private static final int THEIR_SENATORS = 2;

    private SenateBattleTutorial() {
    }

    /** The cards for the learner to begin with, by blueprint id: senators who cost little, so that the Objective soon flips. */
    public static List<String> hand(List<String> deck, int size) {
        List<Politician> senators = new ArrayList<>(politicians(deck));
        senators.removeIf(politician -> !SenateBattleTable.isSenator(politician));
        senators.sort(Comparator.comparingInt(Politician::getDeploy));
        return fill(deck, senators.subList(0, Math.min(SENATORS, senators.size())), FIRST_CARDS, size);
    }

    /** The cards for the other side: two politicians with little politics. */
    public static List<String> theirHand(List<String> deck, int size) {
        List<Politician> senators = new ArrayList<>(politicians(deck));
        senators.sort(Comparator.comparingInt(SenateBattleTable::politicsOf));
        return fill(deck, senators.subList(0, Math.min(THEIR_SENATORS, senators.size())), THEIR_CARDS, size);
    }

    private static Set<Politician> politicians(List<String> deck) {
        Set<Politician> politicians = EnumSet.noneOf(Politician.class);
        for (String card : deck)
            if (Politician.forBlueprint(card) != null)
                politicians.add(Politician.forBlueprint(card));
        return politicians;
    }

    private static List<String> fill(List<String> deck, List<Politician> senators, List<Tactic> tactics, int size) {
        List<String> hand = new ArrayList<>(), left = new ArrayList<>(deck);
        for (Politician politician : senators)
            if (hand.size() < size && left.remove(politician.getBlueprintId()))
                hand.add(politician.getBlueprintId());
        for (Tactic tactic : tactics)
            for (String id : new String[]{tactic.getLight(), tactic.getDark()})
                if (id != null && hand.size() < size && left.remove(id))
                    hand.add(id);
        // a deck without enough of them: whatever comes next that is no politician, then anything
        for (String card : new ArrayList<>(left))
            if (hand.size() < size && Politician.forBlueprint(card) == null && left.remove(card))
                hand.add(card);
        while (hand.size() < size && !left.isEmpty())
            hand.add(left.remove(0));
        return hand;
    }
}
