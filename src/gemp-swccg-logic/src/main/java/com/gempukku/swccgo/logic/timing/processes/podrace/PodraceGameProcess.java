package com.gempukku.swccgo.logic.timing.processes.podrace;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.podrace.PitCard;
import com.gempukku.swccgo.logic.podrace.PodraceOption;
import com.gempukku.swccgo.logic.podrace.PodraceRacer;
import com.gempukku.swccgo.logic.podrace.PodraceShownCard;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;
import com.gempukku.swccgo.logic.timing.results.PodraceFinishedResult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;

/**
 * The whole of a Podrace game, in place of the starting effects, starting locations and turns of a normal game. See
 * {@link PodraceTable} for the rules.
 *
 * <p>Each call to {@link #process} does one step and returns; the game answers any question the step asked before it
 * calls the next one. A step that needs more than one question puts its later parts in front of what is still to do.</p>
 */
public class PodraceGameProcess implements GameProcess {
    /** A race nobody finishes by then goes to the leader. */
    private static final int MOST_LEGS = 60;
    /** How close the race totals must be for Hit Racer. */
    private static final float HIT_RACER_RANGE = 4;
    /** Neck And Neck: the difference must be less than this. */
    private static final float NECK_AND_NECK_RANGE = 4;

    private interface Step {
        void take(SwccgGame game);
    }

    private final PodraceTable _table;
    private final Deque<Step> _todo = new ArrayDeque<>();
    private final Map<PodraceRacer, String> _choices = new LinkedHashMap<>();
    private final Map<PodraceRacer, PhysicalCard> _prepared = new LinkedHashMap<>();
    /** The race destinies each racer placed this leg. */
    private final Map<PodraceRacer, List<PhysicalCard>> _placed = new LinkedHashMap<>();
    private PhysicalCard _podraceCard;
    private PodraceRacer _leader;
    /** The racer with Anakin's Podracer, in a leg that started with a lower race total. */
    private PodraceRacer _drawsThreeChoosesTwo;

    public PodraceGameProcess(PodraceTable table) {
        _table = table;
        _todo.add(this::setGrid);
    }

    @Override
    public void process(SwccgGame game) {
        Step step = _todo.poll();
        if (step != null)
            step.take(game);
    }

    @Override
    public GameProcess getNextProcess() {
        return this;
    }

    // ---- the starting grid

    private void setGrid(SwccgGame game) {
        GameState gameState = game.getGameState();
        PhysicalCard arena = null;
        for (PodraceRacer racer : _table.getRacers()) {
            PhysicalCard racersArena = null;
            PhysicalCard racersPodrace = null;
            for (PhysicalCard card : new ArrayList<>(gameState.getReserveDeck(racer.getSeat()))) {
                String id = card.getBlueprintId(true);
                if (racer.getPodracer() == null && id.equals(racer.getPodracerBlueprintId()))
                    racer.setPodracer(card);
                else if (racersArena == null && Filters.Podrace_Arena.accepts(game, card))
                    racersArena = card;
                else if (racersPodrace == null && Filters.Boonta_Eve_Podrace.accepts(game, card))
                    racersPodrace = card;
            }
            if (racer.getPodracer() == null || (arena == null && (racersArena == null || racersPodrace == null)))
                throw new IllegalStateException("The race deck of " + racer.getSeat() + " needs its Podracer, a Podrace Arena and a Boonta Eve Podrace");
            // One arena and one Boonta Eve Podrace are enough: the first racer's
            for (PhysicalCard card : new PhysicalCard[]{racersArena, racersPodrace})
                if (card != null)
                    gameState.removeCardsFromZone(List.of(card));
            if (arena == null) {
                arena = racersArena;
                _podraceCard = racersPodrace;
                List<LocationPlacement> placements = gameState.getLocationPlacement(game, arena, null, null);
                gameState.addLocationToTable(game, arena, placements.get(0));
                gameState.attachCard(_podraceCard, arena);
            }
        }
        for (PodraceRacer racer : _table.getRacers()) {
            gameState.removeCardsFromZone(List.of(racer.getPodracer()));
            gameState.playCardToLocation(racer.getPodracer(), arena, racer.getSeat());
            gameState.shuffleReserveDeck(racer.getSeat());
        }
        gameState.setPodraceStarted(_podraceCard);
        gameState.sendMessage("Podrace: " + GameUtils.getCardLink(_table.getRacers().get(0).getPodracer()) + " against "
                + GameUtils.getCardLink(_table.getRacers().get(1).getPodracer()) + ". The first race total over " + _table.getTarget() + " and ahead wins.");
        for (PodraceRacer racer : _table.getRacers()) {
            for (int i = 0; i < PodraceTable.STARTING_FORCE; i++)
                activate(game, racer);
            for (int i = 0; i < PodraceTable.STARTING_PIT_CARDS; i++)
                dealPitCard(game, racer, false);
        }
        _table.event(game, "grid", null).text("The Podracers line up at the Podrace Arena.");
        for (PodraceRacer racer : _table.getRacers())
            tell(game, "grid", racer);
        _todo.add(this::askForBet);
        _todo.add(this::startLeg);
    }

    /** In a race for credits, the player bets before the first leg. */
    private void askForBet(SwccgGame game) {
        Stakes stakes = _table.getStakes();
        if (stakes == null)
            return;
        PodraceRacer racer = _table.getRacer(stakes.getPlayer());
        int most = stakes.getMaximumBet();
        if (most < 1) {
            game.getGameState().sendMessage(racer.getSeat() + " has no credits to bet");
            return;
        }
        game.getUserFeedback().sendAwaitingDecision(racer.getSeat(), new IntegerAwaitingDecision("Choose your bet (1 to " + most + " credits)", 1, most, Math.min(10, most)) {
            @Override
            public void decisionMade(int bet) {
                stakes.setBet(bet);
                String credits = bet + " credit" + GameUtils.s(bet);
                game.getGameState().sendMessage(racer.getSeat() + " bets " + credits);
                _table.event(game, "bet", racer).with("amount", bet).text(racer.getName() + " bets " + credits + ".");
            }
        });
    }

    // ---- a leg

    private void startLeg(SwccgGame game) {
        _table.setLeg(_table.getLeg() + 1);
        _choices.clear();
        _prepared.clear();
        _placed.clear();
        _drawsThreeChoosesTwo = null;
        for (PodraceRacer racer : _table.getRacers())
            if (Filters.Anakins_Podracer.accepts(game, racer.getPodracer()) && total(game, _table.getOther(racer)) > total(game, racer))
                _drawsThreeChoosesTwo = racer;
        game.getGameState().sendMessage("Leg " + _table.getLeg());
        for (PodraceRacer racer : _table.getRacers()) {
            racer.setUsedCard(false);
            racer.setUsedAbility(false);
            activate(game, racer);
        }
        _table.event(game, "leg", null).text("Leg " + _table.getLeg() + ". Each racer gets 1 Force.");
        _table.setPhase("draw");
        for (PodraceRacer racer : _table.getRacers())
            askForRaceDestiny(game, racer);
        _todo.add(this::drawRaceDestinies);
    }

    /** Both racers choose at the same time and see nothing of the other's choice. */
    private void askForRaceDestiny(SwccgGame game, PodraceRacer racer) {
        List<PodraceOption> options = new ArrayList<>();
        List<PhysicalCard> prepCards = new ArrayList<>();
        if (racer.isDrawsNoneNextLeg()) {
            // Nothing to draw this leg. A 'damaged' Podracer at least gets its pit stop.
            _choices.put(racer, racer.isDamaged() ? "pitstop" : "none");
            return;
        }
        int draws = numberOfDraws(game, racer);
        options.add(new PodraceOption("draw", "draw", "Draw race destiny",
                isBehindWithAnakin(racer) ? "Draw 3 and choose 2" : draws > 1 ? "Draw " + draws : null,
                racer.isDamaged() ? "Lose 1 Force for each, or it goes to the Used Pile" : null, null));
        if (racer.isDamaged())
            options.add(new PodraceOption("pitstop", "pitstop", "Pit stop", "Draw no race destiny this leg. Your Podracer is 'repaired'.", null, null));
        PhysicalCard prep = inHand(game, racer, PitCard.PODRACE_PREP);
        if (prep != null) {
            for (PhysicalCard card : hand(game, racer)) {
                if (card == prep || card.getBlueprint().getDestiny() == null)
                    continue;
                prepCards.add(card);
                options.add(new PodraceOption("prep", "prep", "Podrace Prep: race " + card.getBlueprint().getTitle(),
                        "Use this card from your hand as race destiny instead of drawing.", null, shown(game, card, racer)));
            }
        }
        ask(game, racer, "Leg " + _table.getLeg() + ": draw race destiny", options, index -> {
            String action = options.get(index).action();
            _choices.put(racer, action);
            if ("prep".equals(action))
                _prepared.put(racer, prepCards.get(index - (options.size() - prepCards.size())));
        });
    }

    private void drawRaceDestinies(SwccgGame game) {
        for (PodraceRacer racer : _table.getRacers()) {
            switch (_choices.getOrDefault(racer, "draw")) {
                case "none":
                    racer.setDrawsNoneNextLeg(false);
                    _table.event(game, "noDraw", racer).text(racer.getName() + " draws no race destiny this leg.");
                    game.getGameState().sendMessage(racer.getSeat() + " draws no race destiny this leg");
                    break;
                case "pitstop":
                    racer.setDrawsNoneNextLeg(false);
                    _table.event(game, "pitstop", racer).text(racer.getName() + " makes a pit stop and draws no race destiny.");
                    game.getGameState().sendMessage(racer.getSeat() + " makes a pit stop");
                    repair(game, racer);
                    break;
                case "prep":
                    _todo.add(g -> raceFromHand(g, racer));
                    break;
                default:
                    _todo.add(g -> drawRaceDestiny(g, racer));
                    break;
            }
        }
        _todo.add(this::openPitWindow);
    }

    private void raceFromHand(SwccgGame game, PodraceRacer racer) {
        PhysicalCard prep = inHand(game, racer, PitCard.PODRACE_PREP);
        PhysicalCard card = _prepared.get(racer);
        PodraceShownCard shownCard = shown(game, card, racer);
        racer.setUsedCard(true);
        putAway(game, prep);
        game.getGameState().sendMessage(racer.getSeat() + " plays " + GameUtils.getCardLink(prep) + " and uses " + GameUtils.getCardLink(card) + " as race destiny");
        _table.event(game, "prep", racer).card(shown(prep)).cards(List.of(shownCard))
                .text(racer.getName() + " plays Podrace Prep and races " + card.getBlueprint().getTitle() + " from hand.");
        place(game, racer, List.of(card));
    }

    private void drawRaceDestiny(SwccgGame game, PodraceRacer racer) {
        int draws = numberOfDraws(game, racer);
        int choose = isBehindWithAnakin(racer) ? draws - 1 : draws;
        List<PhysicalCard> drawn = new ArrayList<>();
        for (int i = 0; i < draws; i++) {
            PhysicalCard card = takeTopOfReserve(game, racer);
            if (card != null)
                drawn.add(card);
        }
        if (drawn.size() <= choose) {
            showDraw(game, racer, drawn, drawn);
            return;
        }
        // Draw 3 and choose 2: which one to leave out
        List<PodraceOption> options = new ArrayList<>();
        for (PhysicalCard card : drawn)
            options.add(new PodraceOption("pick", "leaveOut", "Leave out " + card.getBlueprint().getTitle(), "It goes to your Used Pile.", null, shown(game, card, racer)));
        ask(game, racer, "Draw 3 and choose 2: which one do you leave out?", options, index -> _todo.addFirst(g -> {
            List<PhysicalCard> kept = new ArrayList<>(drawn);
            kept.remove(index);
            showDraw(g, racer, drawn, kept);
        }));
    }

    private void showDraw(SwccgGame game, PodraceRacer racer, List<PhysicalCard> drawn, List<PhysicalCard> kept) {
        List<PodraceShownCard> shown = new ArrayList<>();
        for (PhysicalCard card : drawn)
            shown.add(shown(game, card, racer).withKept(kept.contains(card)));
        _table.event(game, "draw", racer).cards(shown).text(drawn.isEmpty() ? racer.getName() + " has no card left to draw."
                : racer.getName() + " draws " + words(shown) + ".");
        for (PhysicalCard card : drawn) {
            game.getGameState().sendMessage(racer.getSeat() + " draws " + GameUtils.getCardLink(card) + " for race destiny");
            if (!kept.contains(card))
                put(game, card, Zone.USED_PILE);
        }
        place(game, racer, kept);
        float sum = 0;
        for (PodraceShownCard card : shown)
            if (Boolean.TRUE.equals(card.kept()))
                sum += card.value();
        if (sum >= 8)
            tell(game, "bigDraw", racer);
        else if (sum <= 3)
            tell(game, "badDraw", racer);
    }

    /** Stacks race destinies on the racer's Podracer; a 'damaged' Podracer loses 1 Force for each, or it is not stacked. */
    private void place(SwccgGame game, PodraceRacer racer, List<PhysicalCard> cards) {
        List<PhysicalCard> best = new ArrayList<>(cards);
        best.sort(Comparator.comparing((PhysicalCard card) -> destinyNumber(card)).reversed());
        for (PhysicalCard card : best) {
            if (racer.isDamaged()) {
                PodraceShownCard shownCard = shown(game, card, racer);
                if (!payForce(game, racer, 1, Zone.LOST_PILE)) {
                    put(game, card, Zone.USED_PILE);
                    game.getGameState().sendMessage(racer.getSeat() + " has no Force to lose for the 'damaged' Podracer, so " + GameUtils.getCardLink(card) + " is placed in Used Pile");
                    _table.event(game, "damageLost", racer).card(shownCard.withKept(false))
                            .text("No Force left for the 'damaged' Podracer: " + card.getBlueprint().getTitle() + " goes to the Used Pile.");
                    continue;
                }
                stack(game, racer, card);
                game.getGameState().sendMessage(racer.getSeat() + " loses 1 Force to stack " + GameUtils.getCardLink(card) + " on the 'damaged' Podracer");
                _table.event(game, "damagePaid", racer).card(shownCard.withKept(true)).with("amount", 1)
                        .text(racer.getName() + " loses 1 Force to keep " + card.getBlueprint().getTitle() + " on the 'damaged' Podracer.");
            } else
                stack(game, racer, card);
            _placed.computeIfAbsent(racer, r -> new ArrayList<>()).add(card);
        }
        if (!cards.isEmpty())
            _table.event(game, "raced", racer).text(possessive(racer.getName()) + " race total is " + number(total(game, racer)) + ".");
    }

    // ---- the pit window: whoever is behind goes first

    private void openPitWindow(SwccgGame game) {
        _table.setPhase("pit");
        noteTheLead(game);
        List<PodraceRacer> order = new ArrayList<>(_table.getRacers());
        if (total(game, order.get(0)) > total(game, order.get(1))
                || (total(game, order.get(0)) == total(game, order.get(1)) && _table.getLeg() % 2 == 0))
            Collections.reverse(order);
        for (PodraceRacer racer : order)
            _todo.add(g -> askForPitCard(g, racer));
        _todo.add(this::endLeg);
    }

    private void askForPitCard(SwccgGame game, PodraceRacer racer) {
        List<PodraceOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        if (!racer.isUsedCard())
            for (PhysicalCard card : hand(game, racer))
                addPitCardOptions(game, racer, card, options, steps);
        if (!racer.isUsedAbility())
            addAbilityOption(game, racer, options, steps);
        if (options.isEmpty())
            return;
        options.add(new PodraceOption("done", "done", "Race on", "Play nothing more this leg.", null, null));
        ask(game, racer, "Play a pit card, or race on", options, index -> {
            if (index >= steps.size())
                return;
            _todo.addFirst(g -> askForPitCard(g, racer));
            _todo.addFirst(steps.get(index));
        });
    }

    private void addPitCardOptions(SwccgGame game, PodraceRacer racer, PhysicalCard card, List<PodraceOption> options, List<Step> steps) {
        PitCard pitCard = PitCard.forBlueprint(card.getBlueprintId(true));
        if (pitCard == null)
            return;
        PodraceRacer other = _table.getOther(racer);
        String title = card.getBlueprint().getTitle();
        int force = force(game, racer);
        float apart = Math.abs(total(game, racer) - total(game, other));
        switch (pitCard) {
            case PIT_DROID: {
                PhysicalCard top = topRaceDestiny(game, racer);
                if (force >= 1 && top != null)
                    add(options, steps, card, "redraw", title + ": redraw", "Lose " + top.getBlueprint().getTitle() + " (" + number(raceValue(game, top)) + ") and draw another race destiny.", "Lose 1 Force",
                            g -> playRedraw(g, racer, card));
                addRepair(game, racer, card, options, steps);
                break;
            }
            case HIT_RACER:
                if (force >= 2 && apart <= HIT_RACER_RANGE && !(other.isDamaged() && other.isDrawsNoneNextLeg()))
                    add(options, steps, card, "hit", title, "Draw destiny. More than " + number(podracersDestiny(game, other)) + ": their Podracer is 'damaged' and draws no race destiny next leg.", "Use 2 Force",
                            g -> playAttempt(g, racer, card, true));
                break;
            case PIT_CREWS:
            case LOSING_TRACK:
                if (!other.isDamaged())
                    add(options, steps, card, "attempt", title + ": damage", "Draw destiny. More than " + number(podracersDestiny(game, other)) + ": their Podracer is 'damaged'.", null,
                            g -> playAttempt(g, racer, card, false));
                addRepair(game, racer, card, options, steps);
                break;
            case PODRACER_COLLISION:
                if (force >= 1 && !raceDestinies(game, other).isEmpty())
                    add(options, steps, card, "collision", title, "One of their race destinies, at random, goes back to their hand.", "Lose 1 Force",
                            g -> playCollision(g, racer, card));
                break;
            case START_YOUR_ENGINES:
                if (game.getGameState().getReserveDeckSize(racer.getSeat()) >= 2)
                    add(options, steps, card, "peek", title, "Look at the top 3 cards of your Reserve Deck. Keep one on top for your next draw; the others are lost.", null,
                            g -> playStartYourEngines(g, racer, card));
                break;
            case TUSKEN_RAIDER:
                if (force >= 3 && bestPlacedThisLeg(game, other) != null)
                    add(options, steps, card, "shoot", title + ": shoot", "Draw destiny. More than 3: " + bestPlacedThisLeg(game, other).getBlueprint().getTitle()
                            + " (" + number(raceValue(game, bestPlacedThisLeg(game, other))) + ") goes back to their hand.", "Use 3 Force", g -> playTuskenRaider(g, racer, card));
                break;
            case A_STEP_BACKWARD:
                if (topRaceDestiny(game, other) != null)
                    add(options, steps, card, "stepBack", title, "You lose " + topValue(game, racer) + ", they lose " + topValue(game, other) + ".", null,
                            g -> playStepBackward(g, racer, card));
                break;
            case NECK_AND_NECK:
                if (force >= 1 && apart < NECK_AND_NECK_RANGE && !other.isDrawsNoneNextLeg())
                    add(options, steps, card, "neck", title, "They draw no race destiny next leg.", "Lose 1 Force", g -> {
                        play(g, racer, card, 1, Zone.LOST_PILE);
                        jam(g, other);
                    });
                break;
            case EITHER_WAY_YOU_WIN:
                if (hand(game, racer).size() > 1 && !raceDestinies(game, racer).isEmpty())
                    add(options, steps, card, "trade", title, "Exchange a card in your hand with one of your race destinies. They may do the same.", null, g -> {
                        play(g, racer, card, 0, Zone.USED_PILE);
                        _todo.addFirst(h -> askForTrade(h, other));
                        _todo.addFirst(h -> askForTrade(h, racer));
                    });
                break;
            case PODRACER_BAY: {
                PhysicalCard lost = game.getGameState().getTopOfLostPile(racer.getSeat());
                PhysicalCard top = topRaceDestiny(game, racer);
                if (lost != null && top != null && lost.getBlueprint().getDestiny() != null)
                    add(options, steps, card, "bay", title, "Exchange " + top.getBlueprint().getTitle() + " (" + number(destinyNumber(top)) + ") with "
                            + lost.getBlueprint().getTitle() + " (" + number(destinyNumber(lost)) + "), the top card of your Lost Pile.", null, g -> playPodracerBay(g, racer, card));
                break;
            }
            default:
                // Podrace Prep is played instead of drawing, Too Close For Comfort when it is needed
                break;
        }
    }

    private void addRepair(SwccgGame game, PodraceRacer racer, PhysicalCard card, List<PodraceOption> options, List<Step> steps) {
        if (racer.isDamaged() && force(game, racer) >= 1)
            add(options, steps, card, "repair", card.getBlueprint().getTitle() + ": 'repair'", "Your Podracer is no longer 'damaged'.", "Use 1 Force", g -> {
                play(g, racer, card, 1, Zone.USED_PILE);
                repair(g, racer);
            });
    }

    private static void add(List<PodraceOption> options, List<Step> steps, PhysicalCard card, String action, String label, String detail, String cost, Step step) {
        options.add(new PodraceOption("card", action, label, detail, cost, shown(card)));
        steps.add(step);
    }

    /** The Podracer's own game text that a racer may use in the pit window. */
    private void addAbilityOption(SwccgGame game, PodraceRacer racer, List<PodraceOption> options, List<Step> steps) {
        PodraceRacer other = _table.getOther(racer);
        int force = force(game, racer);
        PodraceShownCard podracer = shown(racer.getPodracer());
        switch (racer.getPodracerBlueprintId()) {
            case "11_98":
                if (force >= 1 && !raceDestinies(game, racer).isEmpty()) {
                    options.add(new PodraceOption("ability", "teemto", "Replace a race destiny", "One of your race destinies, at random, goes to your Used Pile. Draw another.", "Use 1 Force", podracer));
                    steps.add(g -> {
                        ability(g, racer, 1, Zone.USED_PILE, "uses his Podracer to replace a race destiny");
                        removeRaceDestiny(g, racer, random(g, raceDestinies(g, racer)), Zone.USED_PILE);
                        _todo.addFirst(h -> drawOneMore(h, racer));
                    });
                }
                break;
            case "11_95":
                if (force >= 2 && topRaceDestiny(game, racer) != null && topRaceDestiny(game, other) != null) {
                    options.add(new PodraceOption("ability", "ben", "Exchange the top race destinies", "Your " + number(destinyNumber(topRaceDestiny(game, racer))) + " for their "
                            + number(destinyNumber(topRaceDestiny(game, other))) + ".", "Lose 2 Force", podracer));
                    steps.add(g -> {
                        ability(g, racer, 2, Zone.LOST_PILE, "exchanges the top race destinies");
                        PhysicalCard mine = topRaceDestiny(g, racer);
                        PhysicalCard theirs = topRaceDestiny(g, other);
                        g.getGameState().removeCardsFromZone(List.of(mine, theirs));
                        stack(g, racer, theirs);
                        stack(g, other, mine);
                        _table.event(g, "swap", racer).target(other.getSeat()).cards(List.of(shown(g, theirs, racer), shown(g, mine, other)))
                                .text(racer.getName() + " takes " + theirs.getBlueprint().getTitle() + " and gives " + mine.getBlueprint().getTitle() + ".");
                        g.getGameState().sendMessage(racer.getSeat() + " exchanges " + GameUtils.getCardLink(mine) + " with " + GameUtils.getCardLink(theirs));
                    });
                }
                break;
            case "11_97":
                if (force >= 2 && total(game, racer) == total(game, other) && total(game, racer) > 0 && !other.isDrawsNoneNextLeg()) {
                    options.add(new PodraceOption("ability", "sebulba", "Flame emitter", "The race totals are equal: they draw no race destiny next leg.", "Use 2 Force", podracer));
                    steps.add(g -> {
                        ability(g, racer, 2, Zone.USED_PILE, "uses his Podracer: the race totals are equal");
                        jam(g, other);
                    });
                }
                break;
            default:
                break;
        }
    }

    // ---- what the pit cards do

    private void playRedraw(SwccgGame game, PodraceRacer racer, PhysicalCard card) {
        play(game, racer, card, 1, Zone.LOST_PILE);
        removeRaceDestiny(game, racer, topRaceDestiny(game, racer), Zone.LOST_PILE);
        _todo.addFirst(g -> drawOneMore(g, racer));
    }

    /** One more race destiny, drawn in the pit window. */
    private void drawOneMore(SwccgGame game, PodraceRacer racer) {
        PhysicalCard drawn = takeTopOfReserve(game, racer);
        showDraw(game, racer, drawn == null ? List.of() : List.of(drawn), drawn == null ? List.of() : List.of(drawn));
    }

    private void playAttempt(SwccgGame game, PodraceRacer racer, PhysicalCard card, boolean hitRacer) {
        PodraceRacer other = _table.getOther(racer);
        play(game, racer, card, hitRacer ? 2 : 0, Zone.USED_PILE);
        Step attempt = g -> {
            float need = podracersDestiny(g, other);
            if (drawDestiny(g, racer, need)) {
                damage(g, other);
                if (hitRacer)
                    jam(g, other);
                tell(g, "hit", racer);
                tell(g, "gotHit", other);
            }
        };
        if (hitRacer)
            mayBeCanceled(game, other, card, attempt);
        else
            _todo.addFirst(attempt);
    }

    private void playCollision(SwccgGame game, PodraceRacer racer, PhysicalCard card) {
        PodraceRacer other = _table.getOther(racer);
        play(game, racer, card, 1, Zone.LOST_PILE);
        mayBeCanceled(game, other, card, g -> {
            removeRaceDestiny(g, other, random(g, raceDestinies(g, other)), Zone.HAND);
            tell(g, "hit", racer);
            tell(g, "gotHit", other);
        });
    }

    /** Too Close For Comfort: the other racer may cancel a Hit Racer or Podracer Collision. */
    private void mayBeCanceled(SwccgGame game, PodraceRacer other, PhysicalCard played, Step otherwise) {
        PhysicalCard comfort = inHand(game, other, PitCard.TOO_CLOSE_FOR_COMFORT);
        if (comfort == null) {
            _todo.addFirst(otherwise);
            return;
        }
        List<PodraceOption> options = List.of(
                new PodraceOption("cancel", "cancel", "Cancel it with Too Close For Comfort", null, null, shown(comfort)),
                new PodraceOption("keep", "allow", "Let it happen", null, null, null));
        ask(game, other, played.getBlueprint().getTitle() + " is played on you", options, index -> {
            if (index != 0) {
                _todo.addFirst(otherwise);
                return;
            }
            _todo.addFirst(g -> {
                PodraceShownCard shownCard = shown(comfort);
                putAway(g, comfort);
                g.getGameState().sendMessage(other.getSeat() + " plays " + GameUtils.getCardLink(comfort) + " to cancel " + GameUtils.getCardLink(played));
                _table.event(g, "cancel", other).card(shownCard).cards(List.of(shown(played)))
                        .text(other.getName() + " cancels " + played.getBlueprint().getTitle() + " with Too Close For Comfort.");
            });
        });
    }

    private void playStartYourEngines(SwccgGame game, PodraceRacer racer, PhysicalCard card) {
        GameState gameState = game.getGameState();
        play(game, racer, card, 0, Zone.USED_PILE);
        List<PhysicalCard> top = new ArrayList<>(gameState.getReserveDeck(racer.getSeat()).subList(0, Math.min(3, gameState.getReserveDeckSize(racer.getSeat()))));
        List<PodraceOption> options = new ArrayList<>();
        List<PodraceShownCard> shown = new ArrayList<>();
        for (PhysicalCard each : top) {
            shown.add(shown(game, each, racer));
            options.add(new PodraceOption("pick", "keepOnTop", "Keep " + each.getBlueprint().getTitle(), "Your next draw. The others are lost.", null, shown(game, each, racer)));
        }
        _table.event(game, "peek", racer).cards(shown).onlyForSeat().text(racer.getName() + " looks at the top " + top.size() + " cards of the Reserve Deck.");
        ask(game, racer, "Keep one card on top of your Reserve Deck", options, index -> _todo.addFirst(g -> {
            for (int i = 0; i < top.size(); i++)
                if (i != index) {
                    g.getGameState().removeCardsFromZone(List.of(top.get(i)));
                    put(g, top.get(i), Zone.LOST_PILE);
                }
            g.getGameState().sendMessage(racer.getSeat() + " keeps one card on top of Reserve Deck and places " + (top.size() - 1) + " in Lost Pile");
        }));
    }

    private void playTuskenRaider(SwccgGame game, PodraceRacer racer, PhysicalCard card) {
        PodraceRacer other = _table.getOther(racer);
        play(game, racer, card, 3, Zone.USED_PILE);
        _todo.addFirst(g -> {
            if (drawDestiny(g, racer, 3)) {
                removeRaceDestiny(g, other, bestPlacedThisLeg(g, other), Zone.HAND);
                tell(g, "hit", racer);
                tell(g, "gotHit", other);
            }
        });
    }

    private void playStepBackward(SwccgGame game, PodraceRacer racer, PhysicalCard card) {
        play(game, racer, card, 0, Zone.USED_PILE);
        for (PodraceRacer each : List.of(_table.getOther(racer), racer))
            if (topRaceDestiny(game, each) != null)
                removeRaceDestiny(game, each, topRaceDestiny(game, each), Zone.USED_PILE);
    }

    private void playPodracerBay(SwccgGame game, PodraceRacer racer, PhysicalCard card) {
        GameState gameState = game.getGameState();
        // Podracer Bay goes to the Used Pile, so the top card of the Lost Pile stays the one that was offered
        play(game, racer, card, 0, Zone.USED_PILE);
        PhysicalCard lost = gameState.getTopOfLostPile(racer.getSeat());
        PhysicalCard top = topRaceDestiny(game, racer);
        PodraceShownCard given = shown(game, top, racer);
        gameState.removeCardsFromZone(List.of(top));
        gameState.removeCardsFromZone(List.of(lost));
        put(game, top, Zone.LOST_PILE);
        stack(game, racer, lost);
        gameState.sendMessage(racer.getSeat() + " exchanges " + GameUtils.getCardLink(top) + " with " + GameUtils.getCardLink(lost));
        _table.event(game, "swap", racer).cards(List.of(shown(game, lost, racer), given)).with("to", "lost")
                .text(racer.getName() + " exchanges " + top.getBlueprint().getTitle() + " with " + lost.getBlueprint().getTitle() + " from the Lost Pile.");
    }

    /** Either Way, You Win: a card in hand for a race destiny, or neither. */
    private void askForTrade(SwccgGame game, PodraceRacer racer) {
        List<PhysicalCard> cards = new ArrayList<>();
        List<PodraceOption> options = new ArrayList<>();
        if (!raceDestinies(game, racer).isEmpty())
            for (PhysicalCard card : hand(game, racer))
                if (card.getBlueprint().getDestiny() != null) {
                    cards.add(card);
                    options.add(new PodraceOption("pick", "tradeIn", "Race " + card.getBlueprint().getTitle(), null, null, shown(game, card, racer)));
                }
        if (cards.isEmpty())
            return;
        options.add(new PodraceOption("keep", "keep", "Exchange nothing", null, null, null));
        ask(game, racer, "Either Way, You Win: choose a card in your hand to race", options, index -> {
            if (index < cards.size())
                _todo.addFirst(g -> askWhatToTrade(g, racer, cards.get(index)));
        });
    }

    private void askWhatToTrade(SwccgGame game, PodraceRacer racer, PhysicalCard fromHand) {
        List<PhysicalCard> destinies = raceDestinies(game, racer);
        List<PodraceOption> options = new ArrayList<>();
        for (PhysicalCard card : destinies)
            options.add(new PodraceOption("pick", "tradeOut", "Take back " + card.getBlueprint().getTitle(), null, null, shown(game, card, racer)));
        ask(game, racer, "Which race destiny comes back to your hand?", options, index -> _todo.addFirst(g -> {
            PhysicalCard back = destinies.get(index);
            PodraceShownCard given = shown(g, back, racer);
            g.getGameState().removeCardsFromZone(List.of(back));
            g.getGameState().removeCardsFromZone(List.of(fromHand));
            put(g, back, Zone.HAND);
            stack(g, racer, fromHand);
            g.getGameState().sendMessage(racer.getSeat() + " exchanges " + GameUtils.getCardLink(back) + " with " + GameUtils.getCardLink(fromHand) + " from hand");
            _table.event(g, "swap", racer).cards(List.of(shown(g, fromHand, racer), given)).with("to", "hand")
                    .text(racer.getName() + " exchanges " + back.getBlueprint().getTitle() + " with " + fromHand.getBlueprint().getTitle() + " from hand.");
        }));
    }

    // ---- the end of a leg

    private void endLeg(SwccgGame game) {
        for (PodraceRacer racer : _table.getRacers()) {
            int lap = _table.lapOf(total(game, racer));
            while (racer.getLap() < lap) {
                racer.setLap(racer.getLap() + 1);
                _table.event(game, "lap", racer).with("amount", racer.getLap()).text(racer.getName() + " starts lap " + racer.getLap() + ".");
                game.getGameState().sendMessage(racer.getSeat() + " starts lap " + racer.getLap());
                dealPitCard(game, racer, true);
                tell(game, "lap", racer);
            }
        }
        noteTheLead(game);
        PodraceRacer first = _table.getRacers().get(0);
        PodraceRacer second = _table.getRacers().get(1);
        float firstTotal = total(game, first);
        float secondTotal = total(game, second);
        PodraceRacer ahead = firstTotal > secondTotal ? first : secondTotal > firstTotal ? second : null;
        if (ahead != null && (Math.max(firstTotal, secondTotal) > _table.getTarget() || _table.getLeg() >= MOST_LEGS))
            _todo.add(g -> finish(g, ahead));
        else if (_table.getLeg() >= MOST_LEGS * 2)
            _todo.add(g -> finish(g, second));
        else
            _todo.add(this::startLeg);
    }

    private void finish(SwccgGame game, PodraceRacer winner) {
        GameState gameState = game.getGameState();
        PodraceRacer loser = _table.getOther(winner);
        String score = number(total(game, winner)) + " to " + number(total(game, loser));
        String summary = winner.getName() + " wins the Podrace, " + score + ", in " + _table.getLeg() + " leg" + GameUtils.s(_table.getLeg()) + ".";
        _table.event(game, "finish", winner).target(loser.getSeat()).text(summary);
        tell(game, "win", winner);
        tell(game, "lose", loser);
        gameState.setPodraceFinishing();
        gameState.setPodraceWinner(winner.getSeat());
        gameState.setPodraceWinnerRaceTotal(total(game, winner));
        gameState.setPodraceLoser(loser.getSeat());
        gameState.setPodraceLoserRaceTotal(total(game, loser));
        game.getActionsEnvironment().emitEffectResult(new PodraceFinishedResult(
                new TopLevelGameTextAction(_podraceCard, _podraceCard.getOwner(), _podraceCard.getCardId())));
        _todo.add(g -> {
            g.getGameState().setPodraceFinished();
            _table.finished(winner.getSeat(), summary);
            g.endPodraceTable(winner.getSeat(), summary);
        });
    }

    /** Tells when the lead changes hands. */
    private void noteTheLead(SwccgGame game) {
        PodraceRacer first = _table.getRacers().get(0);
        PodraceRacer second = _table.getRacers().get(1);
        float difference = total(game, first) - total(game, second);
        PodraceRacer leader = difference > 0 ? first : difference < 0 ? second : _leader;
        if (leader != null && leader != _leader) {
            boolean change = _leader != null;
            _leader = leader;
            if (change) {
                tell(game, "lead", leader);
                tell(game, "behind", _table.getOther(leader));
            }
        }
    }

    // ---- pieces

    private void ask(SwccgGame game, PodraceRacer racer, String text, List<PodraceOption> options, IntConsumer chosen) {
        List<PodraceOption> asked = List.copyOf(options);
        String[] labels = new String[asked.size()];
        for (int i = 0; i < labels.length; i++) {
            PodraceOption option = asked.get(i);
            labels[i] = option.label() + (option.cost() != null ? " (" + option.cost() + ")" : "");
        }
        _table.setOptions(racer.getSeat(), asked);
        game.getUserFeedback().sendAwaitingDecision(racer.getSeat(), new MultipleChoiceAwaitingDecision(text, labels) {
            @Override
            protected void validDecisionMade(int index, String result) {
                _table.setOptions(racer.getSeat(), null);
                chosen.accept(index);
            }
        });
    }

    private void tell(SwccgGame game, String event, PodraceRacer racer) {
        _table.getListener().onRaceEvent(game, _table, event, racer.getSeat());
    }

    /** Plays a pit card: it leaves the hand, its Force is paid and it goes where a played card goes. */
    private void play(SwccgGame game, PodraceRacer racer, PhysicalCard card, int force, Zone forceGoesTo) {
        PodraceShownCard shownCard = shown(card);
        racer.setUsedCard(true);
        payForce(game, racer, force, forceGoesTo);
        putAway(game, card);
        game.getGameState().sendMessage(racer.getSeat() + " plays " + GameUtils.getCardLink(card));
        _table.event(game, "play", racer).card(shownCard).with("amount", force).text(racer.getName() + " plays " + card.getBlueprint().getTitle() + ".");
    }

    private void ability(SwccgGame game, PodraceRacer racer, int force, Zone forceGoesTo, String what) {
        racer.setUsedAbility(true);
        payForce(game, racer, force, forceGoesTo);
        game.getGameState().sendMessage(racer.getSeat() + " uses " + GameUtils.getCardLink(racer.getPodracer()));
        _table.event(game, "ability", racer).card(shown(racer.getPodracer())).with("amount", force).text(racer.getName() + " " + what + ".");
    }

    private void putAway(SwccgGame game, PhysicalCard card) {
        game.getGameState().removeCardsFromZone(List.of(card));
        PitCard pitCard = PitCard.forBlueprint(card.getBlueprintId(true));
        put(game, card, pitCard != null && pitCard.isLostWhenPlayed() ? Zone.LOST_PILE : Zone.USED_PILE);
    }

    /** Draws destiny for an attempt; the card goes to the Used Pile. */
    private boolean drawDestiny(SwccgGame game, PodraceRacer racer, float need) {
        PhysicalCard card = takeTopOfReserve(game, racer);
        if (card == null)
            return false;
        float value = destinyNumber(card);
        boolean success = value > need;
        put(game, card, Zone.USED_PILE);
        game.getGameState().sendMessage(racer.getSeat() + " draws " + GameUtils.getCardLink(card) + " for destiny: " + number(value) + ", " + (success ? "succeeds" : "fails") + " (needs more than " + number(need) + ")");
        _table.event(game, "destiny", racer).card(shown(card)).with("value", value).with("need", need).with("success", success)
                .text("Destiny " + number(value) + ", needs more than " + number(need) + ": " + (success ? "it works." : "it fails."));
        return success;
    }

    private void damage(SwccgGame game, PodraceRacer racer) {
        if (racer.isDamaged())
            return;
        racer.getPodracer().setDamaged(true);
        game.getGameState().invertCard(game, racer.getPodracer(), true);
        game.getGameState().sendMessage(GameUtils.getCardLink(racer.getPodracer()) + " is 'damaged'");
        _table.event(game, "damaged", racer).text(possessive(racer.getName()) + " Podracer is 'damaged': each race destiny costs 1 Force until it is 'repaired'.");
        tell(game, "damaged", racer);
    }

    private void repair(SwccgGame game, PodraceRacer racer) {
        racer.getPodracer().setDamaged(false);
        game.getGameState().invertCard(game, racer.getPodracer(), false);
        game.getGameState().sendMessage(GameUtils.getCardLink(racer.getPodracer()) + " is 'repaired'");
        _table.event(game, "repaired", racer).text(possessive(racer.getName()) + " Podracer is 'repaired'.");
    }

    private void jam(SwccgGame game, PodraceRacer racer) {
        racer.setDrawsNoneNextLeg(true);
        game.getGameState().sendMessage(racer.getSeat() + " draws no race destiny next leg");
        _table.event(game, "jam", racer).text(racer.getName() + " draws no race destiny next leg.");
    }

    private void removeRaceDestiny(SwccgGame game, PodraceRacer racer, PhysicalCard card, Zone to) {
        if (card == null)
            return;
        PodraceShownCard shownCard = shown(game, card, racer);
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, to);
        String where = to == Zone.HAND ? "hand" : to == Zone.LOST_PILE ? "lost" : "used";
        String words = to == Zone.HAND ? "goes back to hand" : to == Zone.LOST_PILE ? "is lost" : "goes to the Used Pile";
        game.getGameState().sendMessage(racer.getSeat() + "'s race destiny " + GameUtils.getCardLink(card) + " " + words);
        _table.event(game, "remove", racer).card(shownCard).with("to", where)
                .text(possessive(racer.getName()) + " race destiny " + card.getBlueprint().getTitle() + " (" + number(shownCard.value()) + ") " + words + ".");
    }

    private void dealPitCard(SwccgGame game, PodraceRacer racer, boolean tell) {
        GameState gameState = game.getGameState();
        Set<String> held = new HashSet<>();
        for (PhysicalCard card : hand(game, racer))
            held.add(card.getBlueprintId(true));
        List<PhysicalCard> pitCards = new ArrayList<>();
        for (PhysicalCard card : gameState.getReserveDeck(racer.getSeat()))
            if (PitCard.forBlueprint(card.getBlueprintId(true)) != null && !held.contains(card.getBlueprintId(true)))
                pitCards.add(card);
        if (pitCards.isEmpty())
            return;
        PhysicalCard card = random(game, pitCards);
        gameState.removeCardsFromZone(List.of(card));
        put(game, card, Zone.HAND);
        gameState.shuffleReserveDeck(racer.getSeat());
        if (tell) {
            gameState.sendMessage(racer.getSeat() + " takes a pit card into hand");
            _table.event(game, "pitCard", racer).cards(List.of(shown(card))).onlyForSeat().text(racer.getName() + " takes a pit card into hand.");
        }
    }

    private void activate(SwccgGame game, PodraceRacer racer) {
        PhysicalCard card = takeTopOfReserve(game, racer);
        if (card != null)
            put(game, card, Zone.FORCE_PILE);
    }

    /** Pays Force from the Force Pile: used Force goes to the Used Pile, lost Force to the Lost Pile. */
    private static boolean payForce(SwccgGame game, PodraceRacer racer, int amount, Zone to) {
        if (force(game, racer) < amount)
            return false;
        for (int i = 0; i < amount; i++) {
            PhysicalCard card = game.getGameState().getTopOfForcePile(racer.getSeat());
            game.getGameState().removeCardsFromZone(List.of(card));
            put(game, card, to);
        }
        return true;
    }

    /** The top card of the Reserve Deck, taken off it; the Used Pile is shuffled back in when the Reserve Deck is empty. */
    private static PhysicalCard takeTopOfReserve(SwccgGame game, PodraceRacer racer) {
        GameState gameState = game.getGameState();
        if (gameState.getTopOfReserveDeck(racer.getSeat()) == null && !gameState.getUsedPile(racer.getSeat()).isEmpty()) {
            gameState.recirculate(racer.getSeat());
            gameState.shuffleReserveDeck(racer.getSeat());
        }
        PhysicalCard card = gameState.getTopOfReserveDeck(racer.getSeat());
        if (card != null)
            gameState.removeCardsFromZone(List.of(card));
        return card;
    }

    /** Puts a card that is in no zone on top of one of its owner's piles, or in hand. */
    private static void put(SwccgGame game, PhysicalCard card, Zone zone) {
        if (zone == Zone.HAND)
            game.getGameState().addCardToZone(card, zone, card.getOwner());
        else
            game.getGameState().addCardToTopOfZone(card, zone, card.getOwner());
    }

    /** Stacks a card on the racer's Podracer as race destiny. */
    private static void stack(SwccgGame game, PodraceRacer racer, PhysicalCard card) {
        if (card.getZone() != null)
            game.getGameState().removeCardsFromZone(List.of(card));
        game.getGameState().stackCard(card, racer.getPodracer(), false, false, false);
        card.setRaceDestinyForPlayer(racer.getSeat());
        card.setDestinyValueToUse(card.getBlueprint().getDestiny());
    }

    private int numberOfDraws(SwccgGame game, PodraceRacer racer) {
        if (isBehindWithAnakin(racer))
            return 3;
        return Math.max(1, game.getModifiersQuerying().getNumRaceDestinyToDraw(game.getGameState(), racer.getSeat(), racer.getPodracer()));
    }

    /** Anakin's Podracer: "if opponent has a higher race total than Anakin's Podracer, draw 3 race destiny next turn and choose 2". */
    private boolean isBehindWithAnakin(PodraceRacer racer) {
        return racer == _drawsThreeChoosesTwo;
    }

    private PhysicalCard bestPlacedThisLeg(SwccgGame game, PodraceRacer racer) {
        PhysicalCard best = null;
        List<PhysicalCard> placed = _placed.getOrDefault(racer, List.of());
        for (PhysicalCard card : raceDestinies(game, racer))
            if (placed.contains(card) && (best == null || destinyNumber(card) > destinyNumber(best)))
                best = card;
        return best;
    }

    private static List<PhysicalCard> hand(SwccgGame game, PodraceRacer racer) {
        return new ArrayList<>(game.getGameState().getHand(racer.getSeat()));
    }

    private static PhysicalCard inHand(SwccgGame game, PodraceRacer racer, PitCard pitCard) {
        for (PhysicalCard card : hand(game, racer))
            if (pitCard.getBlueprintId().equals(card.getBlueprintId(true)))
                return card;
        return null;
    }

    private static List<PhysicalCard> raceDestinies(SwccgGame game, PodraceRacer racer) {
        return PodraceTable.getRaceDestinies(game, racer);
    }

    private static PhysicalCard topRaceDestiny(SwccgGame game, PodraceRacer racer) {
        List<PhysicalCard> destinies = raceDestinies(game, racer);
        return destinies.isEmpty() ? null : destinies.get(destinies.size() - 1);
    }

    private static String topValue(SwccgGame game, PodraceRacer racer) {
        PhysicalCard top = topRaceDestiny(game, racer);
        return top == null ? "nothing" : number(raceValue(game, top));
    }

    private static float raceValue(SwccgGame game, PhysicalCard raceDestiny) {
        return game.getModifiersQuerying().getRaceDestiny(game.getGameState(), raceDestiny);
    }

    private static float total(SwccgGame game, PodraceRacer racer) {
        return PodraceTable.getTotal(game, racer);
    }

    private static int force(SwccgGame game, PodraceRacer racer) {
        return game.getGameState().getForcePile(racer.getSeat()).size();
    }

    private static float podracersDestiny(SwccgGame game, PodraceRacer racer) {
        return game.getModifiersQuerying().getDestiny(game.getGameState(), racer.getPodracer());
    }

    private static float destinyNumber(PhysicalCard card) {
        Float destiny = card.getBlueprint().getDestiny();
        return destiny != null ? destiny : 0;
    }

    private static PhysicalCard random(SwccgGame game, List<PhysicalCard> cards) {
        return cards.get(game.getGameState().getRandom().nextInt(cards.size()));
    }

    private static PodraceShownCard shown(PhysicalCard card) {
        return new PodraceShownCard(card.getCardId(), card.getBlueprintId(true), card.getBlueprint().getTitle(), destinyNumber(card), null, null, null);
    }

    /** A card with what it counts for as a race destiny of this racer. */
    private static PodraceShownCard shown(SwccgGame game, PhysicalCard card, PodraceRacer racer) {
        float printed = destinyNumber(card);
        float value = racer.getSeat().equals(card.getRaceDestinyForPlayer()) ? raceValue(game, card) : printed + bonusOf(racer);
        return new PodraceShownCard(card.getCardId(), card.getBlueprintId(true), card.getBlueprint().getTitle(), printed, value - printed, value, null);
    }

    /** What the Podracer's game text adds to each race destiny on it. */
    public static int bonusOf(PodraceRacer racer) {
        switch (racer.getPodracerBlueprintId()) {
            case "11_97":
                return 3;
            case "11_98":
                return 2;
            case "11_95":
            case "11_96":
                return 1;
            default:
                return 0;
        }
    }

    private static String words(List<PodraceShownCard> cards) {
        StringBuilder words = new StringBuilder();
        for (PodraceShownCard card : cards) {
            if (words.length() > 0)
                words.append(cards.indexOf(card) == cards.size() - 1 ? " and " : ", ");
            words.append(card.title()).append(" (").append(number(card.printed()));
            if (card.bonus() != null && card.bonus() != 0)
                words.append(" + ").append(number(card.bonus()));
            words.append(")");
        }
        return words.toString();
    }

    /** "Sebulba's", "Ben Quadinaros'": as the Podracer cards have it. */
    private static String possessive(String name) {
        return name + (name.endsWith("s") ? "'" : "'s");
    }

    private static String number(float value) {
        return GuiUtils.formatAsString(value);
    }
}
