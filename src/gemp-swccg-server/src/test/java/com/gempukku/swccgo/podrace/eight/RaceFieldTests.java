package com.gempukku.swccgo.podrace.eight;

import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.podrace.PitCard;
import com.gempukku.swccgo.podrace.PodraceRacers;
import com.gempukku.swccgo.podrace.eight.RaceCards.Card;
import com.gempukku.swccgo.podrace.eight.RaceField.Option;
import com.gempukku.swccgo.podrace.eight.RaceField.Racer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The rules of a Podrace for two to eight (#2021). */
public class RaceFieldTests {
    private static RaceField field(int target, long seed, String... racers) {
        Map<Integer, PodraceRacers.Racer> by = new LinkedHashMap<>();
        Map<Integer, String> names = new LinkedHashMap<>();
        for (String id : racers) {
            names.put(by.size(), "R" + by.size());
            by.put(by.size(), PodraceRacers.get().byId(id));
        }
        return new RaceField(by, names, target, new Random(seed));
    }

    /** Puts a card of this racer's own deck into their hand, from wherever it is. */
    private static Card give(Racer racer, PitCard pit) {
        for (List<Card> pile : List.of(racer.hand, racer.reserve, racer.used, racer.lost, racer.force))
            for (Card card : pile)
                if (card.pit() == pit) {
                    pile.remove(card);
                    racer.hand.add(card);
                    return card;
                }
        throw new AssertionError("no " + pit);
    }

    /** The race total this racer has from now on, with cards out of their own deck. */
    private static void total(Racer racer, int... destinies) {
        racer.reserve.addAll(racer.destinies);
        racer.destinies.clear();
        racer.placed.clear();
        for (int destiny : destinies) {
            Card card = racer.reserve.stream().filter(one -> one.destiny() == destiny && one.pit() == null).findFirst().orElseThrow();
            racer.reserve.remove(card);
            racer.destinies.add(card);
        }
    }

    private static void fuel(Racer racer, int force) {
        while (racer.force.size() < force)
            racer.force.add(racer.reserve.remove(0));
    }

    /** Lets this racer choose the option of this name. */
    private static void choose(RaceField field, Racer racer, String action, Integer target) {
        racer.options = field.offer(racer);
        for (int i = 0; i < racer.options.size(); i++)
            if (racer.options.get(i).action().equals(action)) {
                assertTrue(field.choose(racer, i, target), action);
                return;
            }
        throw new AssertionError("no " + action + " in " + racer.options);
    }


    private static int cards(Racer racer) {
        return racer.reserve.size() + racer.force.size() + racer.used.size() + racer.lost.size() + racer.hand.size() + racer.destinies.size() + (racer.prepared == null ? 0 : 1);
    }

    @Test
    public void everyPodracerFinishesInEveryFieldWhateverIsChosen() {
        List<PodraceRacers.Racer> all = new ArrayList<>(PodraceRacers.get().all());
        Set<String> played = new HashSet<>();
        for (int seats = 2; seats <= 8; seats++)
            for (int k = 0; k < 120; k++) {
                Random random = new Random(seats * 1000L + k);
                String[] racers = new String[seats];
                for (int i = 0; i < seats; i++)
                    racers[i] = all.get((k + i * (1 + k % 3)) % 5).getId();
                RaceField field = field(k % 4 == 0 ? 49 : 24, k, racers);
                while (!field.isOver()) {
                    field.race();
                    for (Racer racer : field.racers()) {
                        if (racer.options.isEmpty() || random.nextInt(5) == 0) {
                            if (random.nextBoolean())
                                assertTrue(field.choose(racer, -1, null));
                            continue; // no answer at all is no pit stop too
                        }
                        int option = random.nextInt(racer.options.size());
                        List<Integer> targets = new ArrayList<>(racer.options.get(option).targets().keySet());
                        assertFalse(targets.contains(racer.seat), "nobody hits themselves");
                        assertTrue(field.choose(racer, option, targets.isEmpty() ? null : targets.get(random.nextInt(targets.size()))));
                        played.add(racer.options.get(option).action());
                    }
                    field.pits();
                    assertTrue(field.leg() <= RaceField.MOST_LEGS);
                    assertEquals(60 * seats, field.racers().stream().mapToInt(RaceFieldTests::cards).sum(), "no card is lost or doubled");
                }
                Set<Integer> places = new HashSet<>();
                field.racers().forEach(racer -> places.add(racer.place));
                assertEquals(seats, places.size(), "places 1 to " + seats);
                Racer first = field.order().get(0);
                assertTrue(first.total() > (k % 4 == 0 ? 49 : 24) || field.leg() == RaceField.MOST_LEGS);
                assertTrue(field.racers().stream().allMatch(racer -> racer == first || racer.total() < first.total() || field.leg() == RaceField.MOST_LEGS));
            }
        assertTrue(played.containsAll(Set.of("redraw", "repair", "hit", "attempt", "collision", "peek", "shoot", "stepBack", "neck", "trade", "bay", "prep", "pitstop", "teemto", "ben", "sebulba")), played.toString());
    }

    @Test
    public void thePrintedNumbersCount() {
        //test1: the destiny numbers and titles are those of the cards, and every deck still has 60 of them
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        for (PodraceRacers.Racer racer : PodraceRacers.get().all()) {
            List<String> deck = RaceCards.deckFor(racer);
            assertEquals(60, deck.size());
            deck.add(racer.getPodracer());
            for (String id : deck) {
                Float destiny = library.getSwccgoCardBlueprint(id).getDestiny();
                assertEquals(destiny == null ? 0 : destiny, RaceCards.destiny(id), id);
                assertEquals(library.getSwccgoCardBlueprint(id).getTitle().replaceAll("^[<>•]+", ""), RaceCards.title(id));
            }
            assertEquals(new HashSet<>(racer.getCards().stream().filter(id -> PitCard.forBlueprint(id) != null).toList()),
                    new HashSet<>(deck.stream().filter(id -> PitCard.forBlueprint(id) != null).toList()), "the same pit cards as in a race for two");
        }
        //test2: what each Podracer adds and draws
        RaceField field = field(24, 1, "anakin", "sebulba", "teemto", "dud", "ben");
        int[] bonus = {0, 3, 2, 1, 1};
        for (Racer racer : field.racers())
            assertEquals(bonus[racer.seat], racer.bonus());
        field.race();
        for (Racer racer : field.racers()) {
            assertEquals(racer.seat == 0 ? 2 : 1, racer.destinies.size());
            assertEquals(4, racer.force.size());
            assertEquals(2, racer.hand.size());
        }
        //test3: Anakin draws 3 and keeps the better 2 once half of the others are ahead of him
        field.pits();
        total(field.racer(0), 1);
        for (int i = 1; i < 3; i++)
            total(field.racer(i), 3, 3);
        for (int i = 3; i < 5; i++)
            total(field.racer(i), 0 + (i == 3 ? 3 : 0));
        field.race();
        assertTrue(field.racer(0).threeChooseTwo);
        assertEquals(3, field.racer(0).destinies.size());
    }

    @Test
    public void oneHitALegIsEnoughForAnybody() {
        //test1: two go for the same one: the one further behind is first, and the other keeps card and Force
        RaceField field = field(24, 2, "dud", "sebulba", "sebulba", "teemto");
        field.race();
        Racer victim = field.racer(0), last = field.racer(1), third = field.racer(2);
        total(victim, 6);
        total(last, 1);
        total(third, 3);
        give(last, PitCard.HIT_RACER);
        give(third, PitCard.PODRACER_COLLISION);
        fuel(last, 4);
        fuel(third, 4);
        choose(field, last, "hit", 0);
        choose(field, third, "collision", 0);
        int events = field.events().size(), force = third.force.size();
        field.pits();
        assertEquals(1, field.events().get(events).get("seat"));
        assertEquals("late", field.events().get(events + 1).get("result"));
        assertEquals(force, third.force.size());
        assertTrue(third.hand.stream().anyMatch(card -> card.pit() == PitCard.PODRACER_COLLISION));
        assertEquals(1, victim.destinies.size());
        //test2: out of reach is out of reach
        total(victim, 6, 6);
        total(last, 1);
        give(last, PitCard.HIT_RACER);
        fuel(last, 4);
        assertTrue(field.offer(last).stream().filter(option -> option.action().equals("hit")).noneMatch(option -> option.targets().containsKey(0)));
    }

    @Test
    public void tooCloseForComfortPlaysItself() {
        RaceField field = field(24, 3, "sebulba", "anakin", "dud");
        field.race();
        Racer hunter = field.racer(0), anakin = field.racer(1);
        total(hunter, 1);
        total(anakin, 3, 1);
        give(hunter, PitCard.PODRACER_COLLISION);
        Card comfort = give(anakin, PitCard.TOO_CLOSE_FOR_COMFORT);
        choose(field, hunter, "collision", 1);
        field.pits();
        assertEquals(2, anakin.destinies.size());
        assertFalse(anakin.hand.contains(comfort));
        assertFalse(hunter.hand.stream().anyMatch(card -> card.pit() == PitCard.PODRACER_COLLISION));
    }

    @Test
    public void damageCostsForceUntilItIsRepaired() {
        //test1: without Force the race destiny goes to the Used Pile
        RaceField field = field(24, 4, "sebulba", "dud");
        Racer racer = field.racer(0);
        racer.damaged = true;
        racer.reserve.addAll(racer.force);
        racer.force.clear();
        field.race();
        assertEquals(1, racer.destinies.size(), "the Force of this leg pays for one");
        assertEquals(0, racer.force.size());
        //test2: a repair stop costs the next race destiny, and then all is well
        choose(field, racer, "pitstop", null);
        field.pits();
        field.race();
        assertEquals(1, racer.destinies.size());
        assertFalse(racer.damaged);
        field.pits();
        field.race();
        assertEquals(2, racer.destinies.size());
        assertEquals(2, racer.force.size());
    }

    @Test
    public void aTieOverTheLineRacesOn() {
        RaceField field = field(24, 5, "dud", "dud", "dud");
        field.race();
        total(field.racer(0), 6, 6, 6, 4);
        total(field.racer(1), 6, 6, 6, 4);
        total(field.racer(2), 4);
        field.pits();
        assertFalse(field.isOver());
        total(field.racer(1), 6, 6, 6, 5);
        field.pits();
        assertTrue(field.isOver());
        assertEquals(1, field.racer(1).place);
        assertEquals(2, field.racer(0).place);
        assertEquals(3, field.racer(2).place);
    }

    /** More races: RaceFieldOdds. Here only that nobody is hopeless and nobody is sure to win. */
    @Test
    public void everyPodracerAndEverySeatCanWin() {
        for (int target : new int[]{24, 49})
            for (int seats : new int[]{4, 8}) {
                RaceFieldOdds odds = new RaceFieldOdds(target, seats, 700);
                odds.byRacer().forEach((id, share) -> assertTrue(share > 0.45 && share < 2, id + " wins " + share + " times its part over " + target + " with " + seats));
                for (double share : odds.bySeat())
                    assertTrue(share > 0.6 && share < 1.45, "a seat wins " + share + " times its part");
                assertTrue(odds.legs() > (target == 24 ? 4 : 8) && odds.legs() < (target == 24 ? 8 : 14), odds.legs() + " legs");
            }
    }
}
