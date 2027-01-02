package com.gempukku.swccgo.podrace.eight;

import com.gempukku.swccgo.logic.podrace.PitCard;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.podrace.PodraceRacers;
import com.gempukku.swccgo.podrace.eight.RaceCards.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;

/**
 * The rules of a Podrace for two to eight (#2021), without people, clocks or a card game behind them. Each leg all draw
 * race destiny at the same time ({@link #race}); then everybody chooses one thing for the pits in secret ({@link #choose}),
 * and the choices are shown one after the other, last place first ({@link #pits}). The first race total over the target
 * that is also the highest wins, as Boonta Eve Podrace has it. docs/podrace-eight.md lists what is different from a race
 * for two.
 *
 * <p>What happens goes into {@link #events}. They hold only what everybody may see.</p>
 */
final class RaceField {
    /** A race nobody finishes by then goes to the leader. */
    static final int MOST_LEGS = 40;
    private static final int HIT_RACER_RANGE = 4, NECK_AND_NECK_RANGE = 4;

    /**
     * One thing somebody may do in the pits.
     * @param card    the pit card that is played, or null
     * @param with    the card from hand that is raced or exchanged, or null
     * @param targets the seats it can be used on, and what to say about each; empty when it needs no target
     */
    record Option(String action, String label, String detail, String cost, Card card, Card with, Map<Integer, String> targets) {
    }

    /** One Podracer in the race. */
    static final class Racer {
        final int seat;
        final PodraceRacers.Racer sheet;
        /** What its Podracer card has as destiny number: a destiny drawn to damage it must be higher. */
        final int toughness;
        /** The top card is the last one. */
        final List<Card> reserve = new ArrayList<>(), force = new ArrayList<>(), used = new ArrayList<>(), lost = new ArrayList<>();
        final List<Card> hand = new ArrayList<>(), destinies = new ArrayList<>();
        boolean damaged, noDraw;
        /** Chosen in the pits for the next leg: no race destiny but a repair, or a card from hand. */
        boolean pitStop;
        Card prepared;
        int lap = 1, place;
        /** Race destinies of this leg. */
        final List<Card> placed = new ArrayList<>();
        boolean threeChooseTwo, hit;
        List<Option> options = List.of();
        /** What they have chosen; -1 is no pit stop, null is not yet. */
        Integer choice;
        Integer target;
        /** What only they are told about their last pit stop. */
        String note;
        List<Card> seen = List.of();

        Racer(int seat, PodraceRacers.Racer sheet) {
            this.seat = seat;
            this.sheet = sheet;
            toughness = RaceCards.destiny(sheet.getPodracer());
        }

        int bonus() {
            return switch (sheet.getId()) {
                case "sebulba" -> 3;
                case "teemto" -> 2;
                case "dud", "ben" -> 1;
                default -> 0;
            };
        }

        int value(Card card) {
            return card.destiny() + bonus();
        }

        int total() {
            int total = 0;
            for (Card card : destinies)
                total += value(card);
            return total;
        }

        int draws() {
            return threeChooseTwo ? 3 : keeps();
        }

        /** How many race destinies it places in a leg. A card that takes one from a Podracer takes as many: two from Anakin's. */
        int keeps() {
            return "anakin".equals(sheet.getId()) ? 2 : 1;
        }

        Card top() {
            return destinies.isEmpty() ? null : destinies.get(destinies.size() - 1);
        }

        Card bestPlaced() {
            Card best = null;
            for (Card card : placed)
                if (destinies.contains(card) && (best == null || card.destiny() > best.destiny()))
                    best = card;
            return best;
        }

        Card inHand(PitCard pit) {
            for (Card card : hand)
                if (card.pit() == pit)
                    return card;
            return null;
        }
    }

    private final Map<Integer, Racer> _racers = new LinkedHashMap<>();
    private final Map<Integer, String> _names;
    private final int _target;
    private final Random _random;
    private final List<Map<String, Object>> _events = new ArrayList<>();
    private int _leg;
    private Integer _leader;
    private boolean _over;

    /**
     * @param racers the Podracers by seat
     * @param names  what to call each seat in the texts
     */
    RaceField(Map<Integer, PodraceRacers.Racer> racers, Map<Integer, String> names, int target, Random random) {
        _names = names;
        _target = target;
        _random = random;
        racers.forEach((seat, sheet) -> {
            Racer racer = new Racer(seat, sheet);
            racer.reserve.addAll(RaceCards.deck(sheet, seat));
            Collections.shuffle(racer.reserve, random);
            _racers.put(seat, racer);
        });
        for (Racer racer : _racers.values()) {
            for (int i = 0; i < PodraceTable.STARTING_FORCE; i++)
                activate(racer);
            for (int i = 0; i < PodraceTable.STARTING_PIT_CARDS; i++)
                dealPitCard(racer);
        }
        event("grid", null).put("text", "The Podracers line up at the Podrace Arena.");
    }

    Racer racer(int seat) {
        return _racers.get(seat);
    }

    List<Racer> racers() {
        return new ArrayList<>(_racers.values());
    }

    int leg() {
        return _leg;
    }

    boolean isOver() {
        return _over;
    }

    List<Map<String, Object>> events() {
        return _events;
    }

    /** From first to last; equal totals stay in the order of the seats. */
    List<Racer> order() {
        List<Racer> order = racers();
        order.sort(Comparator.comparing((Racer racer) -> racer.place == 0 ? 99 : racer.place).thenComparing(racer -> -racer.total()));
        return order;
    }

    /** How many are ahead of this racer. */
    int ahead(Racer racer) {
        int ahead = 0;
        for (Racer other : _racers.values())
            if (other.total() > racer.total())
                ahead++;
        return ahead;
    }

    // ---- a leg: everybody draws at the same time

    void race() {
        _leg++;
        // Who is behind is known before anybody draws
        for (Racer racer : _racers.values())
            racer.threeChooseTwo = "anakin".equals(racer.sheet.getId()) && isBehind(racer);
        List<Map<String, Object>> draws = new ArrayList<>();
        for (Racer racer : _racers.values()) {
            racer.placed.clear();
            racer.hit = false;
            racer.note = null;
            racer.seen = List.of();
            activate(racer);
            draws.add(race(racer));
        }
        Map<String, Object> event = event("draws", null);
        event.put("draws", draws);
        event.put("text", "Leg " + _leg + ".");
        noteTheLead();
        for (Racer racer : _racers.values()) {
            racer.choice = null;
            racer.target = null;
            racer.options = offer(racer);
        }
    }

    /** Anakin's Podracer draws 3 and keeps 2 when everybody else is ahead: among eight, somebody always is. */
    private boolean isBehind(Racer racer) {
        return 2 * ahead(racer) >= _racers.size() - 1;
    }

    private Map<String, Object> race(Racer racer) {
        Map<String, Object> draw = new LinkedHashMap<>();
        draw.put("seat", racer.seat);
        List<Card> drawn = new ArrayList<>(), kept;
        String how = "draw";
        if (racer.noDraw || racer.pitStop) {
            how = racer.pitStop || racer.damaged ? "pitstop" : "none";
            racer.noDraw = racer.pitStop = false;
            if (racer.damaged)
                racer.damaged = false;
        } else if (racer.prepared != null) {
            how = "prep";
            drawn.add(racer.prepared);
        } else
            for (int i = 0; i < racer.draws(); i++) {
                Card card = takeTop(racer);
                if (card != null)
                    drawn.add(card);
            }
        if (racer.prepared != null && !"prep".equals(how))
            racer.hand.add(racer.prepared); // could not be raced after all
        racer.prepared = null;
        kept = new ArrayList<>(drawn);
        kept.sort(Comparator.comparing(Card::destiny).reversed());
        if (racer.threeChooseTwo && kept.size() > 2)
            racer.used.add(kept.remove(2));
        int paid = 0, sum = 0;
        Set<Card> gone = new HashSet<>();
        for (Card card : kept) {
            if (racer.damaged && !payForce(racer, 1, racer.lost)) {
                owner(card).used.add(card);
                gone.add(card);
                continue;
            }
            if (racer.damaged)
                paid++;
            place(racer, card);
            racer.placed.add(card);
            sum += racer.value(card);
        }
        draw.put("how", how);
        List<Map<String, Object>> cards = new ArrayList<>();
        for (Card card : drawn) {
            Map<String, Object> shown = shown(card, racer);
            shown.put("kept", kept.contains(card) && !gone.contains(card));
            if (gone.contains(card))
                shown.put("unpaid", true);
            cards.add(shown);
        }
        draw.put("cards", cards);
        draw.put("sum", sum);
        draw.put("paid", paid);
        return draw;
    }

    // ---- the pits

    /** What this racer may do now, the best known thing first to last in the order of their hand. */
    List<Option> offer(Racer racer) {
        List<Option> options = new ArrayList<>();
        for (Card card : racer.hand)
            if (card.pit() != null)
                addPitCard(racer, card, options);
        addAbility(racer, options);
        if (racer.damaged)
            options.add(new Option("pitstop", "Repair stop", "Your Podracer is 'repaired'. You draw no race destiny next leg.", null, null, null, Map.of()));
        return options;
    }

    private void addPitCard(Racer racer, Card card, List<Option> options) {
        String title = card.title();
        int force = racer.force.size();
        Predicate<Racer> free = other -> true;
        switch (card.pit()) {
            case PIT_DROID -> {
                Card top = racer.top();
                if (force >= 1 && top != null)
                    options.add(new Option("redraw", title + ": redraw", "Lose " + top.title() + " (" + racer.value(top) + ") and draw another race destiny.", "Lose 1 Force", card, null, Map.of()));
                addRepair(racer, card, options);
            }
            case HIT_RACER -> {
                if (force >= 2)
                    addTargeted("hit", title, "Draw destiny. If it beats their Podracer, it is 'damaged' and draws no race destiny next leg.", "Use 2 Force", card, racer,
                            other -> Math.abs(other.total() - racer.total()) <= HIT_RACER_RANGE && !(other.damaged && other.noDraw), options);
            }
            case PIT_CREWS, LOSING_TRACK -> {
                addTargeted("attempt", title + ": damage", "Draw destiny. If it beats their Podracer, it is 'damaged'.", null, card, racer, other -> !other.damaged, options);
                addRepair(racer, card, options);
            }
            case PODRACER_COLLISION -> {
                if (force >= 1)
                    addTargeted("collision", title, "One of their race destinies, at random, goes back to hand.", "Lose 1 Force", card, racer, other -> !other.destinies.isEmpty(), options);
            }
            case START_YOUR_ENGINES -> {
                if (racer.reserve.size() >= 2)
                    options.add(new Option("peek", title, "Look at the top 3 cards of your Reserve Deck. The highest stays on top for your next draw, the others are lost.", null, card, null, Map.of()));
            }
            case TUSKEN_RAIDER -> {
                if (force >= 3)
                    addTargeted("shoot", title + ": shoot", "Draw destiny. More than 3: what they placed this leg goes back to hand.", "Use 3 Force", card, racer, other -> other.bestPlaced() != null, options);
            }
            case A_STEP_BACKWARD -> {
                if (_racers.values().stream().anyMatch(other -> other != racer && other.top() != null))
                    options.add(new Option("stepBack", title, "The top race destiny of every Podracer goes to the Used Pile, yours too" + (racer.top() == null ? "." : " (" + racer.value(racer.top()) + ")."), null, card, null, Map.of()));
            }
            case NECK_AND_NECK -> {
                if (force >= 1)
                    addTargeted("neck", title, "They draw no race destiny next leg.", "Lose 1 Force", card, racer,
                            other -> Math.abs(other.total() - racer.total()) < NECK_AND_NECK_RANGE && !other.noDraw, options);
            }
            case EITHER_WAY_YOU_WIN -> {
                Card low = lowest(racer);
                for (Card other : racer.hand)
                    if (other != card && low != null && other.destiny() > low.destiny())
                        options.add(new Option("trade", title + ": race " + other.title(), "It takes the place of " + low.title() + " (" + racer.value(low) + "), which comes back to your hand.", null, card, other, Map.of()));
            }
            case PODRACER_BAY -> {
                Card lost = racer.lost.isEmpty() ? null : racer.lost.get(racer.lost.size() - 1), top = racer.top();
                if (lost != null && top != null && lost.destiny() > top.destiny())
                    options.add(new Option("bay", title, "Exchange " + top.title() + " (" + racer.value(top) + ") with " + lost.title() + " (" + racer.value(lost) + "), the top card of your Lost Pile.", null, card, null, Map.of()));
            }
            case PODRACE_PREP -> {
                for (Card other : racer.hand)
                    if (other != card && !racer.noDraw)
                        options.add(new Option("prep", title + ": race " + other.title(), "Next leg you race this card instead of drawing.", null, card, other, Map.of()));
            }
            default -> {
                // Too Close For Comfort plays itself when it is needed
            }
        }
    }

    private void addTargeted(String action, String label, String detail, String cost, Card card, Racer racer, Predicate<Racer> fits, List<Option> options) {
        Map<Integer, String> targets = new LinkedHashMap<>();
        for (Racer other : _racers.values())
            if (other != racer && fits.test(other))
                targets.put(other.seat, switch (action) {
                    case "hit", "attempt" -> "More than " + other.toughness;
                    case "shoot" -> "Loses " + other.placed.stream().filter(other.destinies::contains).mapToInt(other::value).sum();
                    case "ben" -> "Your " + racer.top().destiny() + " for " + other.top().destiny();
                    case "collision" -> "Loses " + Math.min(other.keeps(), other.destinies.size()) + " of " + other.destinies.size();
                    default -> "";
                });
        if (!targets.isEmpty())
            options.add(new Option(action, label, detail, cost, card, null, targets));
    }

    private static void addRepair(Racer racer, Card card, List<Option> options) {
        if (racer.damaged && !racer.force.isEmpty())
            options.add(new Option("repair", card.title() + ": 'repair'", "Your Podracer is no longer 'damaged'.", "Use 1 Force", card, null, Map.of()));
    }

    private void addAbility(Racer racer, List<Option> options) {
        int force = racer.force.size();
        switch (racer.sheet.getId()) {
            case "teemto" -> {
                if (force >= 1 && !racer.destinies.isEmpty())
                    options.add(new Option("teemto", "Replace a race destiny", "One of yours, at random, goes to your Used Pile. Draw another.", "Use 1 Force", null, null, Map.of()));
            }
            case "ben" -> {
                if (force >= 2 && racer.top() != null)
                    addTargeted("ben", "Exchange top race destinies", "Yours for theirs.", "Lose 2 Force", null, racer, other -> other.top() != null && isNext(racer, other), options);
            }
            case "sebulba" -> {
                if (force >= 2 && racer.total() > 0)
                    addTargeted("sebulba", "Flame emitter", "Your race totals are equal: they draw no race destiny next leg.", "Use 2 Force", null, racer, other -> other.total() == racer.total() && !other.noDraw, options);
            }
            default -> {
            }
        }
    }

    /** Ben Quadinaros reaches those right ahead of him and right behind him, not the whole field. */
    private boolean isNext(Racer racer, Racer other) {
        int from = Math.min(racer.total(), other.total()), to = Math.max(racer.total(), other.total());
        for (Racer between : _racers.values())
            if (between.total() > from && between.total() < to)
                return false;
        return true;
    }

    /**
     * Takes a choice for the pits, or another one as long as they are open.
     * @param option the number of the option, or -1 for no pit stop
     * @return false when it can't be chosen
     */
    boolean choose(Racer racer, int option, Integer target) {
        if (option < -1 || option >= racer.options.size())
            return false;
        boolean needs = option >= 0 && !racer.options.get(option).targets().isEmpty();
        if (needs && (target == null || !racer.options.get(option).targets().containsKey(target)))
            return false;
        racer.choice = option;
        racer.target = needs ? target : null;
        return true;
    }

    /** Everybody's choice, last place first, then the laps and maybe the finish. Who has not chosen makes no pit stop. */
    void pits() {
        List<Racer> order = racers();
        Collections.shuffle(order, _random);
        order.sort(Comparator.comparing(Racer::total));
        for (Racer racer : order) {
            Option option = racer.choice == null || racer.choice < 0 ? null : racer.options.get(racer.choice);
            if (option != null)
                play(racer, option, racer.target == null ? null : _racers.get(racer.target));
        }
        for (Racer racer : _racers.values())
            racer.options = List.of();
        endLeg();
    }

    /** "Repair stop" and the like hit nobody; these do, and only the first of them counts for each racer in a leg. */
    private static final Set<String> HITS = Set.of("hit", "attempt", "collision", "shoot", "neck", "ben", "sebulba");

    private void play(Racer racer, Option option, Racer target) {
        String name = name(racer), what = option.card() != null ? option.card().title() : "their Podracer";
        Map<String, Object> event = event("pit", racer);
        event.put("action", option.action());
        event.put("card", option.card() != null ? shown(option.card(), null) : podracer(racer));
        if (target != null)
            event.put("target", target.seat);
        if (HITS.contains(option.action())) {
            boolean late = target.hit || switch (option.action()) {
                case "attempt" -> target.damaged;
                case "hit" -> target.damaged && target.noDraw;
                case "neck", "sebulba" -> target.noDraw;
                case "shoot" -> target.bestPlaced() == null;
                case "ben" -> target.top() == null || racer.top() == null;
                default -> target.destinies.isEmpty();
            };
            if (late) {
                event.put("result", "late");
                event.put("text", name + " goes for " + name(target) + ", but somebody was faster. " + (option.card() != null ? "The card goes back to hand." : "Nothing is paid."));
                after(event);
                return;
            }
            target.hit = true;
        } else if (isNothingLeft(racer, option)) {
            event.put("result", "late");
            event.put("text", name + " has nothing left to use " + what + " on, and keeps it.");
            after(event);
            return;
        }
        pay(racer, option);
        if (option.card() != null)
            putAway(racer, option.card());
        event.put("result", "done");
        String on = target == null ? "" : " on " + name(target);
        String text = name + (option.card() != null ? " plays " + what + on + "." : "");
        switch (option.action()) {
            case "redraw" -> {
                Card old = racer.top();
                toPile(racer, old, owner(old).lost);
                text += " " + redrawn(racer, old, event);
            }
            case "teemto" -> {
                Card old = racer.destinies.get(_random.nextInt(racer.destinies.size()));
                toPile(racer, old, owner(old).used);
                text = redrawn(racer, old, event);
            }
            case "repair" -> {
                racer.damaged = false;
                text += " The Podracer is 'repaired'.";
            }
            case "attempt" -> {
                if (drawDestiny(racer, target.toughness, event)) {
                    target.damaged = true;
                    text += " It is 'damaged'.";
                } else
                    text += " It holds.";
            }
            case "hit" -> {
                if (canceled(target, event))
                    text += " " + name(target) + " was Too Close For Comfort, and gets away.";
                else if (drawDestiny(racer, target.toughness, event)) {
                    target.damaged = target.noDraw = true;
                    text += " 'Damaged', and no race destiny next leg.";
                } else
                    text += " It misses.";
            }
            case "collision" -> {
                if (canceled(target, event))
                    text += " " + name(target) + " was Too Close For Comfort, and gets away.";
                else
                    text += " " + backToHand(target, some(target.destinies, target.keeps()), event);
            }
            case "shoot" -> {
                if (drawDestiny(racer, 3, event))
                    text += " " + backToHand(target, target.placed.stream().filter(target.destinies::contains).toList(), event);
                else
                    text += " It misses.";
            }
            case "neck", "sebulba" -> {
                target.noDraw = true;
                text = (text.isEmpty() ? name + " opens the flame emitter on " + name(target) + "." : text) + " No race destiny next leg.";
            }
            case "stepBack" -> {
                for (Racer each : _racers.values())
                    for (int i = 0; i < each.keeps() && each.top() != null; i++)
                        toPile(each, each.top(), owner(each.top()).used);
                text += " Every Podracer loses its top race destiny.";
            }
            case "ben" -> {
                Card mine = racer.top(), theirs = target.top();
                racer.destinies.set(racer.destinies.size() - 1, theirs);
                target.destinies.set(target.destinies.size() - 1, mine);
                event.put("cards", List.of(shown(theirs, racer), shown(mine, target)));
                text = name + " takes " + theirs.title() + " (" + theirs.destiny() + ") from " + name(target) + " and leaves " + mine.title() + " (" + mine.destiny() + ").";
            }
            case "peek" -> {
                List<Card> top = new ArrayList<>();
                for (int i = 0; i < 3 && !racer.reserve.isEmpty(); i++)
                    top.add(racer.reserve.remove(racer.reserve.size() - 1));
                Card best = Collections.max(top, Comparator.comparing(Card::destiny));
                for (Card card : top)
                    if (card != best)
                        racer.lost.add(card);
                racer.reserve.add(best);
                racer.seen = top;
                racer.note = best.title() + " (" + racer.value(best) + ") is your next draw.";
                text += " One of " + top.size() + " cards stays on top, the others are lost.";
            }
            case "trade" -> {
                Card low = lowest(racer);
                racer.hand.remove(option.with());
                racer.destinies.set(racer.destinies.indexOf(low), option.with());
                owner(low).hand.add(low);
                event.put("cards", List.of(shown(option.with(), racer), shown(low, racer)));
                text += " " + option.with().title() + " (" + racer.value(option.with()) + ") takes the place of " + low.title() + " (" + racer.value(low) + ").";
            }
            case "bay" -> {
                // what lay on top when it was chosen; a card just put there is not it
                Card top = racer.top(), lost = racer.lost.remove(racer.lost.size() - 1);
                racer.destinies.remove(racer.destinies.size() - 1);
                owner(top).lost.add(top);
                place(racer, lost);
                event.put("cards", List.of(shown(lost, racer), shown(top, racer)));
                text += " " + lost.title() + " (" + racer.value(lost) + ") takes the place of " + top.title() + " (" + racer.value(top) + ").";
            }
            case "prep" -> {
                racer.hand.remove(option.with());
                racer.prepared = option.with();
                text += " The next race destiny comes from hand.";
            }
            default -> { // a repair stop
                racer.pitStop = true;
                text = name + " pulls in for repairs and draws no race destiny next leg.";
            }
        }
        event.put("text", text.trim());
        after(event);
        noteTheLead();
    }

    /** What could be done when it was chosen, and can't be done any more. */
    private boolean isNothingLeft(Racer racer, Option option) {
        if (option.with() != null && !racer.hand.contains(option.with()))
            return true; // Too Close For Comfort was played in between
        return switch (option.action()) {
            case "redraw", "teemto" -> racer.destinies.isEmpty();
            case "stepBack" -> _racers.values().stream().allMatch(each -> each.top() == null);
            case "trade" -> lowest(racer) == null || lowest(racer).destiny() >= option.with().destiny();
            case "bay" -> racer.top() == null || racer.lost.isEmpty() || racer.lost.get(racer.lost.size() - 1).destiny() <= racer.top().destiny();
            case "prep" -> racer.noDraw;
            default -> false;
        };
    }

    private String redrawn(Racer racer, Card old, Map<String, Object> event) {
        Card card = takeTop(racer);
        if (card != null)
            place(racer, card);
        event.put("cards", card == null ? List.of() : List.of(shown(card, racer), shown(old, racer)));
        return name(racer) + " swaps " + old.title() + " (" + racer.value(old) + ") for " + (card == null ? "nothing" : card.title() + " (" + racer.value(card) + ")") + ".";
    }

    /** So many of these cards, by lot. */
    private List<Card> some(List<Card> cards, int many) {
        List<Card> some = new ArrayList<>(cards);
        Collections.shuffle(some, _random);
        return new ArrayList<>(some.subList(0, Math.min(many, some.size())));
    }

    private String backToHand(Racer target, List<Card> cards, Map<String, Object> event) {
        List<Map<String, Object>> shown = new ArrayList<>();
        List<String> words = new ArrayList<>();
        for (Card card : cards) {
            shown.add(shown(card, target));
            words.add(card.title() + " (" + target.value(card) + ")");
            toPile(target, card, owner(card).hand);
        }
        event.put("cards", shown);
        return String.join(" and ", words) + (words.size() > 1 ? " go back to hand." : " goes back to hand.");
    }

    private boolean canceled(Racer target, Map<String, Object> event) {
        Card comfort = target.inHand(PitCard.TOO_CLOSE_FOR_COMFORT);
        if (comfort == null)
            return false;
        putAway(target, comfort);
        event.put("result", "canceled");
        event.put("canceledBy", shown(comfort, null));
        return true;
    }

    /** Draws destiny for an attempt; the card goes to the Used Pile. */
    private boolean drawDestiny(Racer racer, int need, Map<String, Object> event) {
        Card card = takeTop(racer);
        boolean success = card != null && card.destiny() > need;
        if (card != null) {
            racer.used.add(card);
            event.put("destiny", shown(card, null));
        }
        event.put("need", need);
        event.put("result", success ? "hit" : "missed");
        return success;
    }

    private void pay(Racer racer, Option option) {
        switch (option.action()) {
            case "redraw", "collision", "neck" -> payForce(racer, 1, racer.lost);
            case "ben" -> payForce(racer, 2, racer.lost);
            case "hit", "sebulba" -> payForce(racer, 2, racer.used);
            case "shoot" -> payForce(racer, 3, racer.used);
            case "repair", "teemto" -> payForce(racer, 1, racer.used);
            default -> {
            }
        }
    }

    private void endLeg() {
        for (Racer racer : _racers.values()) {
            int lap = lapOf(racer.total());
            for (; racer.lap < lap; racer.lap++)
                dealPitCard(racer);
        }
        noteTheLead();
        List<Racer> order = racers();
        order.sort(Comparator.comparing(racer -> -racer.total()));
        boolean alone = order.get(0).total() > order.get(1).total();
        if (!(alone && order.get(0).total() > _target) && _leg < MOST_LEGS)
            return;
        // Places by race total; equal ones by the photo of the finish, which is to say by lot
        Collections.shuffle(order, _random);
        order.sort(Comparator.comparing(racer -> -racer.total()));
        List<Map<String, Object>> places = new ArrayList<>();
        for (Racer racer : order) {
            racer.place = places.size() + 1;
            places.add(Map.of("seat", racer.seat, "total", racer.total()));
        }
        _over = true;
        Map<String, Object> event = event("finish", order.get(0));
        event.put("places", places);
        event.put("text", name(order.get(0)) + " wins the Podrace with " + order.get(0).total() + ", in " + _leg + (_leg == 1 ? " leg." : " legs."));
    }

    int lapOf(int total) {
        return Math.max(1, Math.min(PodraceTable.LAPS, 1 + total * PodraceTable.LAPS / (_target + 1)));
    }

    private void noteTheLead() {
        List<Racer> order = racers();
        order.sort(Comparator.comparing(racer -> -racer.total()));
        if (order.get(0).total() == order.get(1).total())
            return;
        int first = order.get(0).seat;
        if (_leader != null && _leader != first)
            _events.get(_events.size() - 1).put("lead", first);
        _leader = first;
    }

    // ---- cards and piles

    /** One more pit card from the deck, never one they hold already. */
    private void dealPitCard(Racer racer) {
        List<Card> pits = new ArrayList<>();
        for (Card card : racer.reserve)
            if (card.pit() != null && racer.inHand(card.pit()) == null)
                pits.add(card);
        if (pits.isEmpty())
            return;
        Card card = pits.get(_random.nextInt(pits.size()));
        racer.reserve.remove(card);
        racer.hand.add(card);
        Collections.shuffle(racer.reserve, _random);
    }

    private void activate(Racer racer) {
        Card card = takeTop(racer);
        if (card != null)
            racer.force.add(card);
    }

    private static boolean payForce(Racer racer, int amount, List<Card> to) {
        if (racer.force.size() < amount)
            return false;
        for (int i = 0; i < amount; i++)
            to.add(racer.force.remove(racer.force.size() - 1));
        return true;
    }

    /** The top card of the Reserve Deck; the Used Pile is shuffled back in when there is none. */
    private Card takeTop(Racer racer) {
        if (racer.reserve.isEmpty()) {
            racer.reserve.addAll(racer.used);
            racer.used.clear();
            Collections.shuffle(racer.reserve, _random);
        }
        return racer.reserve.isEmpty() ? null : racer.reserve.remove(racer.reserve.size() - 1);
    }

    private void putAway(Racer racer, Card card) {
        racer.hand.remove(card);
        (card.pit().isLostWhenPlayed() ? owner(card).lost : owner(card).used).add(card);
    }

    private static void place(Racer racer, Card card) {
        racer.destinies.add(card);
    }

    private static void toPile(Racer racer, Card card, List<Card> pile) {
        racer.destinies.remove(card);
        pile.add(card);
    }

    private Racer owner(Card card) {
        return _racers.get(card.owner());
    }

    private static Card lowest(Racer racer) {
        return racer.destinies.isEmpty() ? null : Collections.min(racer.destinies, Comparator.comparing(Card::destiny));
    }

    // ---- what is told

    private String name(Racer racer) {
        return _names.get(racer.seat);
    }

    private Map<String, Object> event(String type, Racer racer) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("id", _events.size() + 1);
        event.put("leg", _leg);
        event.put("type", type);
        if (racer != null)
            event.put("seat", racer.seat);
        _events.add(event);
        after(event);
        return event;
    }

    /** Where everybody is once this is over: race total, Force, 'damaged', no race destiny next leg. */
    private void after(Map<String, Object> event) {
        Map<String, Object> after = new LinkedHashMap<>();
        for (Racer racer : _racers.values())
            after.put(String.valueOf(racer.seat), List.of(racer.total(), racer.force.size(), racer.damaged ? 1 : 0, racer.noDraw ? 1 : 0));
        event.put("after", after);
    }

    private static Map<String, Object> podracer(Racer racer) {
        Map<String, Object> shown = new LinkedHashMap<>();
        shown.put("cardId", racer.seat);
        shown.put("blueprintId", racer.sheet.getPodracer());
        shown.put("title", RaceCards.title(racer.sheet.getPodracer()));
        return shown;
    }

    /** @param racer whose Podracer adds its bonus, or null when it is not raced */
    static Map<String, Object> shown(Card card, Racer racer) {
        Map<String, Object> shown = new LinkedHashMap<>();
        shown.put("cardId", card.id());
        shown.put("blueprintId", card.blueprintId());
        shown.put("title", card.title());
        shown.put("printed", card.destiny());
        if (racer != null) {
            shown.put("bonus", racer.bonus());
            shown.put("value", racer.value(card));
        }
        return shown;
    }
}
