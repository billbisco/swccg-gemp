package com.gempukku.swccgo.podrace;

import com.gempukku.swccgo.ai.podrace.PodraceAi;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.podrace.PitCard;
import com.gempukku.swccgo.logic.podrace.PodraceEvent;
import com.gempukku.swccgo.logic.podrace.PodraceOption;
import com.gempukku.swccgo.logic.podrace.PodraceRacer;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Podraces played headless on the real game engine: every pairing to the finish, the rules of the race, what the pit
 * cards do, and what each viewer is shown.
 */
public class PodraceTableTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final SwccgoFormatLibrary FORMATS = new SwccgoFormatLibrary(LIBRARY);
    private static final String YOU = "you";
    private static final String THEM = "~them";

    private interface Player {
        int choose(Race race, String seat, AwaitingDecision decision, List<PodraceOption> options);
    }

    /** A race between two seats, each played by the AI, at random, or by a test. */
    private static class Race {
        final DefaultSwccgGame game;
        final DefaultUserFeedback feedback = new DefaultUserFeedback();
        final PodraceTable table;
        final Map<String, Player> players = new HashMap<>();
        final Set<String> actions = new TreeSet<>();
        final Map<String, Integer> played = new TreeMap<>();
        int decisions;

        Race(String yours, String theirs, int target) {
            PodraceRacers.Racer you = PodraceRacers.get().byId(yours);
            PodraceRacers.Racer them = PodraceRacers.get().byId(theirs);
            Map<String, SwccgDeck> decks = new HashMap<>();
            decks.put(YOU, you.deck(YOU));
            decks.put(THEM, them.deck(THEM));
            Map<String, Integer> clocks = new HashMap<>(Map.of(YOU, 0, THEM, 0));
            game = new DefaultSwccgGame(FORMATS.getFormat("open"), decks, feedback, LIBRARY, clocks, false);
            feedback.setGame(game);
            table = new PodraceTable(new PodraceRacer(YOU, yours, you.getName(), you.getPodracer(), false),
                    new PodraceRacer(THEM, theirs, them.getName(), them.getPodracer(), true), target, null);
            game.setPodraceTable(table);
            ai(YOU);
            ai(THEM);
        }

        Race ai(String seat) {
            PodraceAi ai = new PodraceAi();
            ai.setGame(game);
            players.put(seat, (race, player, decision, options) -> Integer.parseInt(ai.decide(player, decision, game.getGameState())));
            return this;
        }

        Race random(String seat, long seed) {
            Random random = new Random(seed);
            players.put(seat, (race, player, decision, options) -> random.nextInt(options.size()));
            return this;
        }

        /** Shuffles as this seed has it; the same races every time the tests run. */
        Race seed(long seed) {
            game.getGameState().setRandomSeed(seed);
            return this;
        }

        Race start() {
            game.startGame();
            return this;
        }

        /** Answers what is asked now, once for each racer who is asked. */
        void answer() {
            for (String seat : new ArrayList<>(feedback.getUsersPendingDecision())) {
                AwaitingDecision decision = feedback.getAwaitingDecision(seat);
                List<PodraceOption> options = table.getOptions(seat);
                assertNotNull("No options for \"" + decision.getText() + "\"", options);
                assertEquals(options.size(), decision.getDecisionParameters().get("results").length);
                int index = players.get(seat).choose(this, seat, decision, options);
                actions.add(options.get(index).action());
                played.merge(racer(seat).getRacerId() + " " + options.get(index).action(), 1, Integer::sum);
                feedback.participantDecided(seat);
                try {
                    decision.decisionMade(String.valueOf(index));
                } catch (DecisionResultInvalidException e) {
                    throw new AssertionError(e);
                }
                assertTrue("The race seems stuck", ++decisions < 2000);
            }
            game.carryOutPendingActionsUntilDecisionNeeded();
        }

        Race playOut() {
            while (game.getWinner() == null) {
                assertFalse("Nobody is asked anything but the race is not over", feedback.getUsersPendingDecision().isEmpty());
                answer();
            }
            return this;
        }

        PodraceRacer racer(String seat) {
            return table.getRacer(seat);
        }

        float total(String seat) {
            return PodraceTable.getTotal(game, racer(seat));
        }

        int force(String seat) {
            return game.getGameState().getForcePile(seat).size();
        }

        /** Every card of a racer, wherever it is. */
        int cards(String seat) {
            int count = game.getGameState().getHand(seat).size() + force(seat) + game.getGameState().getReserveDeckSize(seat)
                    + game.getGameState().getUsedPile(seat).size() + game.getGameState().getLostPile(seat).size();
            for (PodraceRacer racer : table.getRacers())
                for (PhysicalCard card : PodraceTable.getRaceDestinies(game, racer))
                    if (card.getOwner().equals(seat))
                        count++;
            return count;
        }

        /** Gives a racer exactly these cards in hand, from the top of the library; the old hand goes to the Used Pile. */
        void hand(String seat, String... blueprintIds) {
            for (PhysicalCard card : new ArrayList<>(game.getGameState().getHand(seat)))
                move(card, Zone.USED_PILE);
            for (String id : blueprintIds)
                move(find(seat, id), Zone.HAND);
        }

        /** Stacks the racer's Reserve Deck: a card with each of these destinies, the first one on top. */
        void nextDestinies(String seat, float... destinies) {
            List<PhysicalCard> found = new ArrayList<>();
            for (float destiny : destinies) {
                PhysicalCard match = null;
                for (Zone zone : List.of(Zone.RESERVE_DECK, Zone.USED_PILE))
                    for (PhysicalCard card : zone == Zone.RESERVE_DECK ? game.getGameState().getReserveDeck(seat) : game.getGameState().getUsedPile(seat))
                        if (match == null && !found.contains(card) && card.getBlueprint().getDestiny() == destiny)
                            match = card;
                assertNotNull(seat + " has no destiny " + destiny, match);
                found.add(match);
            }
            Collections.reverse(found);
            for (PhysicalCard card : found)
                move(card, Zone.RESERVE_DECK);
        }

        private PhysicalCard find(String seat, String blueprintId) {
            for (List<PhysicalCard> pile : List.of(game.getGameState().getReserveDeck(seat), game.getGameState().getUsedPile(seat), game.getGameState().getLostPile(seat)))
                for (PhysicalCard card : pile)
                    if (card.getBlueprintId(true).equals(blueprintId))
                        return card;
            throw new AssertionError(seat + " has no " + blueprintId);
        }

        private void move(PhysicalCard card, Zone zone) {
            game.getGameState().removeCardsFromZone(List.of(card));
            if (zone == Zone.HAND)
                game.getGameState().addCardToZone(card, zone, card.getOwner());
            else
                game.getGameState().addCardToTopOfZone(card, zone, card.getOwner());
        }

        /** Answers with the option that does this. */
        void choose(String seat, String action) {
            List<PodraceOption> options = table.getOptions(seat);
            assertNotNull(seat + " is asked nothing", options);
            for (int i = 0; i < options.size(); i++)
                if (options.get(i).action().equals(action)) {
                    int index = i;
                    AwaitingDecision decision = feedback.getAwaitingDecision(seat);
                    feedback.participantDecided(seat);
                    try {
                        decision.decisionMade(String.valueOf(index));
                    } catch (DecisionResultInvalidException e) {
                        throw new AssertionError(e);
                    }
                    game.carryOutPendingActionsUntilDecisionNeeded();
                    return;
                }
            throw new AssertionError(seat + " cannot " + action + ": " + options);
        }

        boolean offers(String seat, String action) {
            List<PodraceOption> options = table.getOptions(seat);
            return options != null && options.stream().anyMatch(option -> option.action().equals(action));
        }

        List<PodraceEvent> events(String type) {
            return table.getEvents().stream().filter(event -> event.getType().equals(type)).toList();
        }
    }

    private static final List<String> RACERS = List.of("anakin", "sebulba", "teemto", "dud", "ben");

    @Test
    public void everyPairingRacesToTheFinish() {
        Set<String> actions = new TreeSet<>();
        for (String yours : RACERS)
            for (String theirs : RACERS)
                if (!yours.equals(theirs))
                    for (int i = 0; i < 12; i++) {
                        Race race = new Race(yours, theirs, i % 3 == 2 ? PodraceTable.LONG_RACE : PodraceTable.BOONTA_EVE).seed(101L * i + yours.hashCode() - theirs.hashCode());
                        if (i % 2 == 0)
                            race.random(YOU, i * 31L + yours.hashCode());
                        race.start();
                        int yourCards = race.cards(YOU);
                        assertEquals(60, yourCards);
                        race.playOut();
                        String winner = race.game.getWinner();
                        String loser = winner.equals(YOU) ? THEM : YOU;
                        assertTrue(race.total(winner) > race.table.getTarget());
                        assertTrue(race.total(winner) > race.total(loser));
                        assertEquals("finished", race.table.getPhase());
                        assertEquals(winner, race.table.getWinner());
                        assertEquals("No card is lost track of", 60, race.cards(YOU));
                        assertEquals(60, race.cards(THEM));
                        for (int id = 0; id < race.table.getEvents().size(); id++)
                            assertEquals(id + 1, race.table.getEvents().get(id).getId());
                        actions.addAll(race.actions);
                    }
        // Everything a racer can do came up somewhere
        assertTrue(actions.toString(), actions.containsAll(List.of("draw", "done", "redraw", "attempt", "hit", "collision", "peek", "keepOnTop",
                "shoot", "stepBack", "neck", "trade", "bay", "prep", "teemto", "ben", "pitstop", "leaveOut", "cancel")));
    }

    @Test
    public void raceDestiniesAddUpWithThePodracersOwnBonus() {
        Race race = new Race("sebulba", "anakin", PodraceTable.BOONTA_EVE).start();
        race.hand(YOU);
        race.hand(THEM);
        assertEquals(PodraceTable.STARTING_FORCE + 1, race.force(YOU));
        race.nextDestinies(YOU, 2);
        race.nextDestinies(THEM, 3, 4);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        assertEquals("2 + 3", 5, race.total(YOU), 0.01);
        assertEquals("Anakin's Podracer draws 2", 7, race.total(THEM), 0.01);
        assertEquals("Nothing to play: straight to the next leg", 2, race.table.getLeg());
        assertEquals(PodraceTable.STARTING_FORCE + 2, race.force(YOU));
    }

    @Test
    public void anakinDrawsThreeAndChoosesTwoWhenBehind() {
        Race race = new Race("anakin", "sebulba", PodraceTable.BOONTA_EVE).start();
        race.hand(YOU);
        race.hand(THEM);
        race.nextDestinies(YOU, 0, 1);
        race.nextDestinies(THEM, 4);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        assertEquals(1, race.total(YOU), 0.01);
        race.hand(YOU);
        race.nextDestinies(YOU, 4, 1, 5);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        List<PodraceOption> options = race.table.getOptions(YOU);
        assertEquals(3, options.size());
        assertEquals("leaveOut", options.get(1).action());
        race.players.put(YOU, (r, seat, decision, choices) -> 1);
        race.answer();
        assertEquals("1 + 4 + 5", 10, race.total(YOU), 0.01);
    }

    @Test
    public void aRaceTotalOfTwentyFourIsNotEnough() {
        Race race = new Race("dud", "ben", PodraceTable.BOONTA_EVE);
        assertEquals(24, race.table.getTarget());
        assertEquals(1, race.table.lapOf(8));
        assertEquals(2, race.table.lapOf(9));
        assertEquals(3, race.table.lapOf(17));
        assertEquals(1, race.table.progressOf(25), 0.001);
        race.start().playOut();
        assertTrue(race.total(race.game.getWinner()) >= 25);
    }

    @Test
    public void pitDroidRedraws() {
        Race race = new Race("sebulba", "dud", PodraceTable.BOONTA_EVE).start();
        race.hand(THEM);
        race.hand(YOU, "11_60");
        race.nextDestinies(YOU, 0, 4);
        race.nextDestinies(THEM, 4);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        assertEquals(3, race.total(YOU), 0.01);
        assertFalse("Not 'damaged', so nothing to 'repair'", race.offers(YOU, "repair"));
        int lost = race.game.getGameState().getLostPile(YOU).size();
        race.choose(YOU, "redraw");
        assertEquals(7, race.total(YOU), 0.01);
        assertEquals("1 Force and the race destiny", lost + 2, race.game.getGameState().getLostPile(YOU).size());
    }

    @Test
    public void hitRacerDamagesAndStopsTheNextDraw() {
        Race race = new Race("sebulba", "dud", PodraceTable.BOONTA_EVE).start();
        race.hand(THEM);
        race.hand(YOU, "11_81");
        race.nextDestinies(YOU, 2, 4);
        race.nextDestinies(THEM, 4);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        int force = race.force(YOU);
        race.choose(YOU, "hit");
        assertEquals("Uses 2, and 1 more for the new leg", force - 1, race.force(YOU));
        assertTrue(race.racer(THEM).isDamaged());
        assertTrue(race.racer(THEM).isDrawsNoneNextLeg());
        float total = race.total(THEM);
        assertNull("Nothing to ask the racer who draws none", race.table.getOptions(THEM));
        race.choose(YOU, "draw");
        assertEquals(total, race.total(THEM), 0.01);
        assertFalse("The pit stop 'repaired' it", race.racer(THEM).isDamaged());
        assertFalse(race.racer(THEM).isDrawsNoneNextLeg());
    }

    @Test
    public void hitRacerFailsOnALowDestinyAndCanBeCanceled() {
        Race race = new Race("sebulba", "anakin", PodraceTable.BOONTA_EVE).start();
        race.hand(THEM, "11_40");
        race.hand(YOU, "11_81");
        race.nextDestinies(YOU, 2, 1);
        race.nextDestinies(THEM, 2, 3);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        race.choose(YOU, "hit");
        assertTrue(race.offers(THEM, "cancel"));
        race.choose(THEM, "cancel");
        assertFalse(race.racer(THEM).isDamaged());
        assertEquals(1, race.events("cancel").size());
        assertEquals("No destiny is drawn for a canceled card", 0, race.events("destiny").size());
    }

    @Test
    public void aDamagedPodracerPaysForEachRaceDestiny() {
        Race race = new Race("anakin", "dud", PodraceTable.BOONTA_EVE).start();
        race.hand(YOU);
        race.hand(THEM, "11_84");
        race.nextDestinies(YOU, 3, 3);
        race.nextDestinies(THEM, 4, 5);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        race.choose(THEM, "attempt");
        assertTrue(race.racer(YOU).isDamaged());
        assertTrue(race.offers(YOU, "pitstop"));
        while (race.force(YOU) > 1)
            race.move(race.game.getGameState().getTopOfForcePile(YOU), Zone.USED_PILE);
        race.hand(THEM);
        race.nextDestinies(YOU, 2, 4);
        race.nextDestinies(THEM, 4);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        assertEquals("1 Force keeps the better of the two", 10, race.total(YOU), 0.01);
        assertEquals(1, race.events("damagePaid").size());
        assertEquals(1, race.events("damageLost").size());
        race.choose(YOU, "pitstop");
        race.choose(THEM, "draw");
        assertFalse(race.racer(YOU).isDamaged());
        assertEquals(10, race.total(YOU), 0.01);
    }

    @Test
    public void podracerCollisionSendsARaceDestinyBackToHand() {
        Race race = new Race("teemto", "ben", PodraceTable.BOONTA_EVE).start();
        race.hand(THEM);
        race.hand(YOU, "11_85");
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        assertTrue(race.total(THEM) > 0);
        race.choose(YOU, "collision");
        assertEquals(0, race.total(THEM), 0.01);
        assertEquals(1, race.game.getGameState().getHand(THEM).size());
        assertTrue(race.events("remove").get(0).getText().startsWith("Ben Quadinaros' race destiny "));
    }

    @Test
    public void podracePrepRacesACardFromHand() {
        Race race = new Race("anakin", "dud", PodraceTable.BOONTA_EVE).start();
        // Pit cards are asked for before the first draw, so the hand is set for the second leg
        race.hand(YOU);
        race.hand(THEM);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        race.hand(YOU, "11_39", "11_37");
        race.hand(THEM);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        while (race.table.getLeg() < 3 && race.game.getWinner() == null)
            race.choose(YOU, race.offers(YOU, "leaveOut") ? "leaveOut" : "done");
        float total = race.total(YOU);
        assertTrue(race.offers(YOU, "prep"));
        race.choose(YOU, "prep");
        race.choose(THEM, "draw");
        assertEquals("Losing Track is a 6", total + 6, race.total(YOU), 0.01);
    }

    @Test
    public void benExchangesTheTopRaceDestinies() {
        Race race = new Race("ben", "sebulba", PodraceTable.BOONTA_EVE).start();
        race.hand(YOU);
        race.hand(THEM);
        race.nextDestinies(YOU, 0);
        race.nextDestinies(THEM, 4);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        race.choose(YOU, "ben");
        assertEquals("4 + 1", 5, race.total(YOU), 0.01);
        assertEquals("0 + 3", 3, race.total(THEM), 0.01);
        race.playOut();
        assertEquals("An exchanged card goes back to its owner's piles in the end or stays where it raced", 60, race.cards(YOU));
    }

    @Test
    public void aRacersHandAndPrivateCardsAreHidden() {
        Race race = new Race("sebulba", "anakin", PodraceTable.BOONTA_EVE).start();
        race.hand(YOU, "11_87");
        race.hand(THEM);
        race.choose(YOU, "draw");
        race.choose(THEM, "draw");
        race.choose(YOU, "peek");
        for (String viewer : List.of(YOU, THEM, "somebody")) {
            Map<String, Object> view = PodraceTableView.build(race.game, race.table, null, viewer, race.feedback.getAwaitingDecision(viewer));
            List<Map<String, Object>> racers = racersOf(view);
            assertEquals(viewer.equals("somebody") ? "spectator" : "racer", view.get("role"));
            assertEquals(viewer.equals(THEM) ? THEM : YOU, racers.get(0).get("seat"));
            assertEquals(viewer.equals("somebody"), !racers.get(0).containsKey("hand"));
            assertFalse(racers.get(1).containsKey("hand"));
            assertEquals(viewer.equals(YOU), view.containsKey("decision"));
            String peek = String.valueOf(eventsOf(view).stream().filter(e -> "peek".equals(e.get("type"))).findFirst().orElseThrow());
            assertEquals(viewer.equals(YOU), peek.contains("blueprintId"));
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> racersOf(Map<String, Object> view) {
        return (List<Map<String, Object>>) view.get("racers");
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> eventsOf(Map<String, Object> view) {
        return (List<Map<String, Object>>) view.get("events");
    }

    @Test
    public void everyPitCardIsARealCard() {
        for (PitCard card : PitCard.values())
            assertNotNull(card.name(), LIBRARY.getSwccgoCardBlueprint(card.getBlueprintId()));
    }

    /** No Podracer is hopeless or unbeatable. More races for tuning the decks: PODRACE_RACES=400 */
    @Test
    public void thePodracersAreEvenlyMatched() {
        String more = System.getenv("PODRACE_RACES");
        int races = more != null ? Integer.parseInt(more) : 40;
        StringBuilder report = new StringBuilder("\n");
        Map<String, Double> average = new LinkedHashMap<>();
        Map<Integer, Map<String, Map<String, Double>>> odds = new TreeMap<>();
        for (int target : new int[]{PodraceTable.BOONTA_EVE, PodraceTable.LONG_RACE}) {
            int legs = 0, count = 0, decisions = 0;
            Map<String, Integer> played = new TreeMap<>();
            Map<String, float[]> pace = new TreeMap<>();
            for (String yours : RACERS) {
                report.append(String.format("%-8s over %d:", yours, target));
                double sum = 0;
                for (String theirs : RACERS) {
                    if (yours.equals(theirs)) {
                        report.append("     -");
                        continue;
                    }
                    int wins = 0;
                    for (int i = 0; i < races; i++) {
                        Race race = new Race(yours, theirs, target).seed(7919L * i + 31 * yours.hashCode() + theirs.hashCode()).start().playOut();
                        if (YOU.equals(race.game.getWinner()))
                            wins++;
                        race.played.forEach((action, times) -> played.merge(action, times, Integer::sum));
                        for (PodraceRacer racer : race.table.getRacers()) {
                            float[] sums = pace.computeIfAbsent(racer.getRacerId(), id -> new float[2]);
                            sums[0] += race.total(racer.getSeat());
                            sums[1] += race.table.getLeg();
                        }
                        legs += race.table.getLeg();
                        decisions += race.decisions;
                        count++;
                    }
                    double rate = 100.0 * wins / races;
                    report.append(String.format(" %5.1f", rate));
                    odds.computeIfAbsent(target, t -> new TreeMap<>()).computeIfAbsent(yours, y -> new TreeMap<>()).put(theirs, Math.round(rate * 10) / 10.0);
                    sum += rate;
                }
                average.put(yours + target, sum / (RACERS.size() - 1));
                report.append(String.format("  average %.1f%%%n", sum / (RACERS.size() - 1)));
            }
            report.append(String.format("legs %.1f, decisions a racer %.1f%n", (double) legs / count, decisions / 2.0 / count));
            pace.forEach((racer, sums) -> report.append(String.format("%s %.2f a leg  ", racer, sums[0] / sums[1])));
            report.append(String.format("%n%s%n", played));
        }
        System.out.println(report);
        System.out.println("odds.json " + com.alibaba.fastjson.JSON.toJSONString(odds));
        for (Map.Entry<String, Double> entry : average.entrySet())
            assertTrue(report.toString(), entry.getValue() > 30 && entry.getValue() < 70);
    }
}
