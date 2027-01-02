package com.gempukku.swccgo.podrace.eight;

import com.gempukku.swccgo.podrace.eight.RaceCards.Card;
import com.gempukku.swccgo.podrace.eight.RaceField.Option;
import com.gempukku.swccgo.podrace.eight.RaceField.Racer;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * What a racer of the house does in the pits. It knows what a player knows: everything on the table, its own hand and
 * which cards are still in its own Reserve Deck, not their order. Each option is worth what it should change in the race;
 * the best one is taken when it is worth more than keeping the card.
 */
final class HouseRacer {
    /** What a pit card should gain before it is worth playing now, and what 1 Force is worth in race total. */
    private static final double WORTH_PLAYING = 1.6, FORCE = 0.6;
    /** So far the worth of an option may be off: the house is no calculator, and not all of it picks the same victim. */
    private static final double MOOD = 1.6;
    /** The house's racers don't all go for the same one: only the first hit in a leg counts. */
    private static final double TAKEN = 1.5;

    private final RaceField _field;
    private final int _target;
    private final Random _random;
    /** Who has chosen for the house in this leg. */
    private final Set<Integer> _picked = new HashSet<>();
    private int _leg;

    HouseRacer(RaceField field, int target, Random random) {
        _field = field;
        _target = target;
        _random = random;
    }

    void choose(Racer me) {
        if (_leg != _field.leg())
            _picked.clear();
        _leg = _field.leg();
        int best = -1;
        Integer bestTarget = null;
        double bestWorth = 0;
        for (int i = 0; i < me.options.size(); i++) {
            Option option = me.options.get(i);
            if (option.targets().isEmpty()) {
                double worth = worth(me, option) + _random.nextDouble() * MOOD - MOOD / 2;
                if (worth > bestWorth) {
                    bestWorth = worth;
                    best = i;
                    bestTarget = null;
                }
            } else
                for (int seat : option.targets().keySet()) {
                    double worth = worth(me, option, _field.racer(seat)) + _random.nextDouble() * MOOD - MOOD / 2 - (isTaken(seat) ? TAKEN : 0);
                    if (worth > bestWorth) {
                        bestWorth = worth;
                        best = i;
                        bestTarget = seat;
                    }
                }
        }
        _field.choose(me, best, bestTarget);
        _picked.add(me.seat);
    }

    private boolean isTaken(int seat) {
        for (Racer racer : _field.racers())
            if (_picked.contains(racer.seat) && racer.target != null && racer.target == seat)
                return true;
        return false;
    }

    /** The end is near: a card kept is a card wasted. */
    private boolean isClosing() {
        return _field.order().get(0).total() + 6 > _target;
    }

    private double worth(Racer me, Option option) {
        double average = average(me) + me.bonus(), keep = isClosing() ? 0.2 : WORTH_PLAYING;
        return switch (option.action()) {
            case "redraw" -> average - me.value(me.top()) - FORCE - keep;
            case "teemto" -> average - me.total() / (double) me.destinies.size() - FORCE - (isClosing() ? 0 : 0.8);
            case "repair" -> 1.5 * me.draws() - FORCE + (isClosing() ? -2 : 0);
            case "pitstop" -> isClosing() ? -1 : Math.max(0, legsLeft(me) * me.draws() - me.force.size() - legsLeft(me)) * average * 0.8 - 1;
            case "peek" -> spread(me) - (isClosing() ? 0.4 : 1.2);
            case "stepBack" -> {
                // everybody ahead and right behind loses something, and so do I
                double theirs = 0;
                int near = 0;
                for (Racer other : _field.racers())
                    if (other != me && other.total() >= me.total() - 3 && other.top() != null) {
                        theirs += other.keeps() * other.value(other.top());
                        near++;
                    }
                yield near == 0 ? -1 : theirs / near - (me.top() == null ? 0 : me.keeps() * me.value(me.top())) - keep;
            }
            case "trade", "bay" -> {
                int gain = option.with() != null ? option.with().destiny() : me.lost.get(me.lost.size() - 1).destiny();
                Card out = option.with() != null ? me.destinies.stream().min(java.util.Comparator.comparing(Card::destiny)).orElseThrow() : me.top();
                yield gain - out.destiny() - keep;
            }
            case "prep" -> isClosing() && _field.order().get(0).total() > _target ? -1 : me.value(option.with()) - average * me.draws() - keep / 2;
            default -> 0;
        };
    }

    private double worth(Racer me, Option option, Racer other) {
        double keep = isClosing() ? 0.2 : WORTH_PLAYING, leg = (average(other) + other.bonus()) * Math.min(2, other.draws()), gain;
        switch (option.action()) {
            case "attempt" -> gain = chance(me, other.toughness) * 2.5 - (isClosing() ? 1.5 : 0);
            case "hit" -> gain = chance(me, other.toughness) * (leg + 1.5);
            case "collision" -> gain = other.keeps() * other.total() / (double) other.destinies.size();
            case "shoot" -> gain = chance(me, 3) * other.placed.stream().filter(other.destinies::contains).mapToInt(other::value).sum();
            case "ben" -> {
                int more = other.top().destiny() - me.top().destiny();
                return more * (1 + threat(me, other)) - 2 * FORCE - (isClosing() ? 0 : 1);
            }
            default -> gain = other.pitStop ? 0 : leg;
        }
        int force = switch (option.action()) {
            case "hit", "sebulba" -> 2;
            case "shoot" -> 3;
            case "collision", "neck" -> 1;
            default -> 0;
        };
        return gain * threat(me, other) - force * FORCE * 0.7 - (option.card() == null ? 0 : keep * 0.5);
    }

    /** How much it helps me when somebody else loses 1: the more the further ahead they are; all of it when they are about to win. */
    private double threat(Racer me, Racer other) {
        int ahead = _field.ahead(other);
        if (ahead == 0 && other.total() > _target)
            return 1.2;
        double rank = ahead == 0 ? 0.8 : ahead == 1 ? 0.65 : ahead == 2 ? 0.5 : 0.3;
        return other.total() >= me.total() - 3 ? rank : rank / 2;
    }

    private double legsLeft(Racer me) {
        return Math.max(1, (_target + 1 - _field.order().get(0).total()) / 6.0);
    }

    /** What is left in a Reserve Deck, on average: everybody knows the race decks. */
    private static double average(Racer racer) {
        return racer.reserve.stream().mapToInt(Card::destiny).average().orElse(3);
    }

    private static double spread(Racer racer) {
        double average = average(racer);
        return Math.sqrt(racer.reserve.stream().mapToDouble(card -> Math.pow(card.destiny() - average, 2)).average().orElse(0)) * 0.85;
    }

    private static double chance(Racer racer, int need) {
        List<Card> cards = racer.reserve;
        return cards.isEmpty() ? 0 : cards.stream().filter(card -> card.destiny() > need).count() / (double) cards.size();
    }
}
