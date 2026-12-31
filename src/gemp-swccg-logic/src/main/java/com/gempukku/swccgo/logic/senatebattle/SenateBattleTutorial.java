package com.gempukku.swccgo.logic.senatebattle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * What is prepared in a first game, so that everything there is to learn comes up: motions without a special rule, and
 * the cards that both sides draw before the first battle. The rest of the decks is shuffled as always.
 */
public final class SenateBattleTutorial {
    /** The cards that explain themselves, in the order in which they are preferred. */
    private static final List<Tactic> FIRST_CARDS = List.of(Tactic.BODYGUARD, Tactic.WIPE_THEM_OUT, Tactic.REDRAW, Tactic.VOTE_NOW, Tactic.MIGHT, Tactic.ADD, Tactic.LEADERSHIP);
    /** What the other side holds: nothing that takes a senator away in the first battle. */
    private static final List<Tactic> THEIR_CARDS = List.of(Tactic.LEAVING, Tactic.BRAIN_DEAD, Tactic.REDRAW, Tactic.LEADERSHIP, Tactic.GO_BACK, Tactic.SECURITY_CONTROL, Tactic.HOVERCAM, Tactic.DEFER, Tactic.STAY_HERE, Tactic.ALTER);
    private static final int SENATORS = 5;
    private static final int THEIR_SENATORS = 2;

    private SenateBattleTutorial() {
    }

    /** The motions without a special rule, the best one to begin with first: there the side has senators on message, and somebody torn. */
    public static List<Motion> motions(List<Motion> pool, Set<Politician> side, Random random) {
        List<Motion> plain = new ArrayList<>();
        for (Motion motion : pool)
            if (motion.getTwist() == Twist.NONE)
                plain.add(motion);
        Collections.shuffle(plain, random);
        plain.sort(Comparator.comparingInt(motion -> -worth(motion, best(motion, side), side)));
        return plain;
    }

    /** The position that suits a side better. */
    static Position best(Motion motion, Set<Politician> side) {
        return worth(motion, Position.FOR, side) >= worth(motion, Position.AGAINST, side) ? Position.FOR : Position.AGAINST;
    }

    private static int worth(Motion motion, Position position, Set<Politician> side) {
        int message = 0, torn = 0;
        for (Politician politician : side) {
            Standing standing = motion.standing(politician, position);
            message += standing == Standing.MESSAGE ? 1 : 0;
            torn += standing == Standing.TORN ? 1 : 0;
        }
        return 3 * Math.min(4, message) + (torn > 0 ? 2 : 0);
    }

    /** The cards for the learner to begin with, by blueprint id: senators first, most of them on message and one torn. */
    public static List<String> hand(List<String> deck, Motion motion, Set<Politician> side, int size) {
        Position position = best(motion, side);
        List<Politician> senators = new ArrayList<>(politicians(deck));
        senators.sort(Comparator.comparingInt(Politician::getDeploy));
        List<Politician> chosen = new ArrayList<>();
        for (Politician politician : senators)
            if (chosen.isEmpty() && motion.standing(politician, position) == Standing.TORN)
                chosen.add(politician);
        for (Standing standing : new Standing[]{Standing.MESSAGE, Standing.PLAIN, Standing.TORN})
            for (Politician politician : senators)
                if (chosen.size() < SENATORS && !chosen.contains(politician) && motion.standing(politician, position) == standing)
                    chosen.add(politician);
        return fill(deck, chosen, FIRST_CARDS, size);
    }

    /** The cards for the other side: two senators with little politics. */
    public static List<String> theirHand(List<String> deck, int size) {
        List<Politician> senators = new ArrayList<>(politicians(deck));
        senators.sort(Comparator.comparingInt(Politician::getPolitics));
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
