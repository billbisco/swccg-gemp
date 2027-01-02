package com.gempukku.swccgo.logic.timing.processes.asteroid;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.asteroid.AsteroidOption;
import com.gempukku.swccgo.logic.asteroid.AsteroidTable;
import com.gempukku.swccgo.logic.asteroid.AsteroidWeapon;
import com.gempukku.swccgo.logic.asteroid.DogfightCard;
import com.gempukku.swccgo.logic.asteroid.Dogfighter;
import com.gempukku.swccgo.logic.asteroid.Dogfighter.Trait;
import com.gempukku.swccgo.logic.asteroid.ShownCard;
import com.gempukku.swccgo.logic.decisions.IntegerAwaitingDecision;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.stakes.Stakes;
import com.gempukku.swccgo.logic.timing.processes.GameProcess;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * The whole of an Asteroid Dogfight, in place of the starting effects, starting locations and turns of a normal game. See
 * {@link AsteroidTable} for the rules.
 *
 * <p>Each call to {@link #process} does one step and returns; the game answers any question the step asked before it
 * calls the next one. A step that needs more than one question puts its later parts in front of what is still to do.</p>
 */
public class AsteroidGameProcess implements GameProcess {
    private interface Step {
        void take(SwccgGame game);
    }

    /** One shot of a weapon, from aiming to the hit or miss. */
    private static final class Shot {
        private final Dogfighter _shooter;
        private final Dogfighter _target;
        private final int _x;
        private int _aim;
        private int _brace;
        private int _after;
        private int _gunner;
        private PhysicalCard _card;

        private Shot(Dogfighter shooter, Dogfighter target, int x) {
            _shooter = shooter;
            _target = target;
            _x = x;
        }
    }

    /** The cards a first game begins with, so that what there is to learn comes up. */
    private static final List<DogfightCard> FIRST_CARDS = List.of(
            DogfightCard.ASTEROID_FIELD_LIGHT, DogfightCard.A_FEW_MANEUVERS, DogfightCard.STEADY_AIM, DogfightCard.DONT_TREAD_ON_ME, DogfightCard.HOLD_TOGETHER,
            DogfightCard.ASTEROID_FIELD_DARK, DogfightCard.DARK_MANEUVERS, DogfightCard.FLAWLESS_MARKSMANSHIP, DogfightCard.SURFACE_DEFENSE, DogfightCard.CLOSE_CALL);

    private static final int CONTROL = 0;
    private static final int DEPLOY = 1;
    private static final int BATTLE = 2;
    private static final int MOVE = 3;
    private static final int DRAW = 4;
    private static final String[] PHASES = {"control", "deploy", "battle", "move", "draw"};

    private final AsteroidTable _table;
    private final Deque<Step> _todo = new ArrayDeque<>();
    /** The phase the turn is in, from the control phase on. */
    private int _phase;
    private int _passes;
    /** Who was asked about the destiny drawn last whether to dodge it. */
    private Dogfighter _dodgeAsked;

    public AsteroidGameProcess(AsteroidTable table) {
        _table = table;
        _todo.add(this::setUp);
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

    // ---- before the first turn

    private void setUp(SwccgGame game) {
        GameState gameState = game.getGameState();
        for (Dogfighter fighter : _table.getFighters()) {
            String seat = fighter.getSeat();
            PhysicalCard ship = takeFromDeck(gameState, seat, fighter.getShip());
            fighter.setShipCard(ship);
            gameState.addCardToZone(ship, Zone.SIDE_OF_TABLE, seat);
            for (String pilot : fighter.getPilots())
                gameState.attachCard(takeFromDeck(gameState, seat, pilot), ship);
            gameState.attachCard(takeFromDeck(gameState, seat, fighter.getWeapon().blueprintId()), ship);
            boolean light = fighter.getSide() == Side.LIGHT;
            PhysicalCard terminal = takeFromDeck(gameState, seat, light ? AsteroidTable.TRAFFIC_CONTROL : AsteroidTable.REACTOR_TERMINAL);
            fighter.setTerminal(terminal);
            gameState.addCardToZone(terminal, Zone.SIDE_OF_TABLE, seat);
            // The Light Side brings the system and the Big One
            if (light) {
                PhysicalCard system = takeFromDeck(gameState, seat, AsteroidTable.SYSTEM), bigOne = takeFromDeck(gameState, seat, AsteroidTable.BIG_ONE);
                gameState.addCardToZone(system, Zone.SIDE_OF_TABLE, seat);
                gameState.addCardToZone(bigOne, Zone.SIDE_OF_TABLE, seat);
                _table.setSystem(system);
                _table.addSector(bigOne);
            }
            gameState.shuffleReserveDeck(seat);
            if (_table.isTutorial())
                prepareFirstGame(gameState, fighter);
            for (int i = 0; i < AsteroidTable.STARTING_HAND; i++)
                drawIntoHand(game, fighter);
        }
        Dogfighter first = _table.getFighters().get(0), second = _table.getFighters().get(1);
        gameState.sendMessage(GameUtils.getCardLink(first.getShipCard()) + " against " + GameUtils.getCardLink(second.getShipCard()) + " in the asteroid field at "
                + GameUtils.getCardLink(_table.getSystem()) + ".");
        // Both ships are among the asteroids from the start
        _todo.add(g -> {
            for (Dogfighter fighter : _table.getFighters()) {
                fighter.arrive();
                log(g, "arrive", fighter, fighter.getName() + " flies into the asteroid field.");
            }
        });
        _todo.add(this::askForBet);
        _todo.add(g -> {
            for (Dogfighter fighter : _table.getFighters())
                tell(g, "start", fighter);
        });
        // As in the card game, the Dark Side goes first
        _todo.add(g -> startTurn(g, first.getSide() == Side.DARK ? first : second));
    }

    private static PhysicalCard takeFromDeck(GameState gameState, String seat, String blueprintId) {
        for (PhysicalCard card : gameState.getReserveDeck(seat))
            if (blueprintId.equals(card.getBlueprintId(true))) {
                gameState.removeCardsFromZone(List.of(card));
                return card;
            }
        throw new IllegalStateException("The deck of " + seat + " needs " + blueprintId);
    }

    /** In a first game the learner begins with cards to learn from, and all other asteroid sectors lie at the bottom. */
    private void prepareFirstGame(GameState gameState, Dogfighter fighter) {
        List<PhysicalCard> cards = new ArrayList<>(gameState.getReserveDeck(fighter.getSeat()));
        for (PhysicalCard card : cards)
            if (isSector(card)) {
                gameState.removeCardsFromZone(List.of(card));
                gameState.addCardToZone(card, Zone.RESERVE_DECK, card.getOwner());
            }
        if (fighter.isAi())
            return;
        for (DogfightCard wanted : FIRST_CARDS)
            for (PhysicalCard card : cards)
                if (what(card) == wanted) {
                    gameState.removeCardsFromZone(List.of(card));
                    gameState.addCardToTopOfZone(card, Zone.RESERVE_DECK, card.getOwner());
                    break;
                }
    }

    private void askForBet(SwccgGame game) {
        Stakes stakes = _table.getStakes();
        if (stakes == null)
            return;
        Dogfighter fighter = _table.getFighter(stakes.getPlayer());
        int most = stakes.getMaximumBet();
        if (most < 1) {
            game.getGameState().sendMessage(fighter.getSeat() + " has no credits to bet");
            return;
        }
        game.getUserFeedback().sendAwaitingDecision(fighter.getSeat(), new IntegerAwaitingDecision("Choose your bet (1 to " + most + " credits)", 1, most, Math.min(10, most)) {
            @Override
            public void decisionMade(int bet) {
                stakes.setBet(bet);
                String credits = bet + " credit" + GameUtils.s(bet);
                game.getGameState().sendMessage(fighter.getSeat() + " bets " + credits);
                _table.event(game, "bet", fighter).with("amount", bet).text(fighter.getName() + " bets " + credits + ".");
            }
        });
    }

    // ---- a turn: activate phase

    private void startTurn(SwccgGame game, Dogfighter active) {
        _table.nextTurn(active);
        _table.setPhase("activate");
        _phase = CONTROL;
        log(game, "turn", active, possessive(active.getName()) + " turn.");
        _todo.add(g -> askToActivate(g, active));
    }

    /** How much Force: each takes a card off the top of the Reserve Deck, so it also decides which destinies come next. */
    private void askToActivate(SwccgGame game, Dogfighter active) {
        List<PhysicalCard> reserve = game.getGameState().getReserveDeck(active.getSeat());
        int most = Math.min(_table.getForceGeneration(active), reserve.size());
        List<AsteroidOption> options = new ArrayList<>();
        for (int i = 0; i <= most; i++) {
            String next = i >= reserve.size() ? "your Reserve Deck will be empty" : !active.isKnown(reserve.get(i), false) ? "a card you have not seen"
                    : isSector(reserve.get(i)) ? title(reserve.get(i)) + "!" : "destiny " + number(destiny(reserve.get(i)));
            options.add(new AsteroidOption("activate", "activate", i == 0 ? "Activate no Force" : "Activate " + i + " Force", "Then on top: " + next + ".", 0, null, i));
        }
        ask(game, active, "activate", "Activate Force", options, index -> {
            for (int i = 0; i < index; i++)
                activate(game, active);
            AsteroidOption option = options.get(index);
            log(game, "activate", active, active.getName() + " activates " + (index == 0 ? "no" : String.valueOf(index)) + " Force" + (index < most ? ", of " + most : "") + ".")
                    .with("amount", option.value()).with("most", most);
            _passes = 0;
            _todo.add(g -> askBefore(g, active, active));
        });
    }

    /** Still in the activate phase, before the asteroids come: both may act, in turns, until both have passed. */
    private void askBefore(SwccgGame game, Dogfighter active, Dogfighter asked) {
        if (_passes >= 2) {
            _table.setPhase("control");
            _todo.addFirst(g -> drawAsteroidDestiny(g, active));
            return;
        }
        Dogfighter other = _table.getOther(asked);
        List<AsteroidOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        addDeckCards(game, asked, options, steps);
        if (asked == active) {
            PhysicalCard evasive = inHand(game, asked, DogfightCard.TAKE_EVASIVE_ACTION);
            if (evasive != null && !asked.isEvasive() && force(game, asked) >= 1)
                addCard(options, steps, "play", evasive, null, 1, 0, g -> playEvasive(g, asked, evasive));
        } else
            addAgainstShip(game, asked, options, steps);
        addConcentration(game, asked, options, steps);
        // a maneuver works after the draw as well, so nobody is asked only because of one
        if (!options.isEmpty())
            addManeuver(game, asked, options, steps);
        _passes = options.isEmpty() ? _passes + 1 : _passes;
        if (options.isEmpty()) {
            _todo.addFirst(g -> askBefore(g, active, other));
            return;
        }
        options.add(new AsteroidOption("pass", "pass", asked == active ? "Go to your control phase" : "Draw asteroid destiny", null, 0, null, 0));
        ask(game, asked, "before", asked == active ? "Your activate phase. Do something before the asteroids come?" : "You are about to draw asteroid destiny. Do something first?", options, index -> {
            _todo.addFirst(g -> askBefore(g, active, other));
            if (index >= steps.size())
                _passes++;
            else {
                _passes = 0;
                _todo.addFirst(steps.get(index));
            }
        });
    }

    /** Cards that move the top card of a Reserve Deck; playable in any phase. */
    private void addDeckCards(SwccgGame game, Dogfighter fighter, List<AsteroidOption> options, List<Step> steps) {
        Dogfighter other = _table.getOther(fighter);
        PhysicalCard milk = inHand(game, fighter, DogfightCard.BLUE_MILK);
        if (milk != null) {
            if (reserve(game, other) > 0)
                addCard(options, steps, "other", milk, other.getName() + " activates 1 Force: the card on top of their Reserve Deck is gone from there.", 0, 0, g -> playActivate(g, fighter, milk, other));
            if (reserve(game, fighter) > 0)
                addCard(options, steps, "self", milk, "You activate 1 Force: the card on top of your Reserve Deck is gone from there.", 0, 0, g -> playActivate(g, fighter, milk, fighter));
        }
        PhysicalCard ebb = inHand(game, fighter, DogfightCard.EBB_OF_BATTLE);
        if (ebb != null && reserve(game, fighter) > 0)
            addCard(options, steps, "self", ebb, null, 0, 0, g -> playActivate(g, fighter, ebb, fighter));
    }

    /** Cards that make the other ship easier to hit for the rest of the turn. */
    private void addAgainstShip(SwccgGame game, Dogfighter fighter, List<AsteroidOption> options, List<Step> steps) {
        Dogfighter other = _table.getOther(fighter);
        PhysicalCard crazy = inHand(game, fighter, DogfightCard.THEYD_BE_CRAZY);
        if (crazy != null && !other.isTargeted() && force(game, fighter) >= 1)
            addCard(options, steps, "play", crazy, null, 1, 0, g -> {
                play(g, fighter, crazy, Zone.USED_PILE);
                payForce(g, fighter, 1);
                other.setTargeted();
                log(g, "targeted", fighter, "Destiny totals against " + other.getShipName() + " are +2 this turn.");
            });
        PhysicalCard slip = inHand(game, fighter, DogfightCard.CORELLIAN_SLIP);
        if (slip != null && !other.getManeuverThisTurn().containsKey(title(slip)))
            addCard(options, steps, "play", slip, "The other ship's maneuver is -1 this turn.", 0, 0, g -> {
                play(g, fighter, slip, Zone.USED_PILE);
                other.changeManeuver(title(slip), -1);
                log(g, "maneuver", other, "The maneuver of " + other.getShipName() + " is " + other.getManeuver() + " this turn.").with("change", -1).with("value", other.getManeuver());
            });
    }

    private void playEvasive(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        play(game, fighter, card, Zone.LOST_PILE);
        payForce(game, fighter, 1);
        fighter.setEvasive();
        log(game, "evasive", fighter, "Asteroid destiny against " + fighter.getShipName() + " is -3 this turn.");
    }

    private void playActivate(SwccgGame game, Dogfighter fighter, PhysicalCard card, Dogfighter who) {
        play(game, fighter, card, Zone.USED_PILE);
        activate(game, who);
        log(game, "activate", who, who.getName() + " activates 1 Force.").with("amount", 1).with("byCard", true);
    }

    private boolean canConcentrate(SwccgGame game, Dogfighter fighter) {
        return fighter.getConcentration() != null && !fighter.hasUsed("concentrate") && force(game, fighter) >= AsteroidTable.CONCENTRATION_PRICE
                && force(game, _table.getOther(fighter)) > 0;
    }

    private void addConcentration(SwccgGame game, Dogfighter fighter, List<AsteroidOption> options, List<Step> steps) {
        if (canConcentrate(game, fighter))
            add(options, steps, "ability", "concentrate", "Use Broken Concentration", "The top card of their Force Pile goes on top of their Reserve Deck.", AsteroidTable.CONCENTRATION_PRICE,
                    ShownCard.of(fighter.getConcentration()), 0, g -> concentrate(g, fighter));
    }

    private void concentrate(SwccgGame game, Dogfighter fighter) {
        Dogfighter other = _table.getOther(fighter);
        fighter.use("concentrate");
        payForce(game, fighter, AsteroidTable.CONCENTRATION_PRICE);
        PhysicalCard top = game.getGameState().getTopOfForcePile(other.getSeat());
        if (top == null)
            return;
        game.getGameState().removeCardsFromZone(List.of(top));
        put(game, top, Zone.RESERVE_DECK);
        log(game, "concentrate", fighter, "Broken Concentration: the top card of " + possessive(other.getName()) + " Force Pile goes on top of their Reserve Deck.")
                .card(ShownCard.of(fighter.getConcentration()));
    }

    // ---- control phase: the asteroids

    private void drawAsteroidDestiny(SwccgGame game, Dogfighter target) {
        Dogfighter drawer = _table.getOther(target);
        PhysicalCard card = drawDestiny(game, drawer);
        if (card == null) {
            log(game, "noDestiny", drawer, drawer.getName() + " has no card left in the Reserve Deck: no asteroid destiny.");
            _todo.addFirst(g -> startActing(g, target));
            return;
        }
        boolean sector = isSector(card);
        float total = _table.getAsteroidTotal(target, destiny(card));
        _table.setAgainst(target, total);
        String sum = sector ? title(card) + "!" : sum(destiny(card), total);
        log(game, "asteroidDestiny", drawer, drawer.getName() + " draws asteroid destiny: " + title(card) + ", " + sum)
                .card(ShownCard.of(card)).with("target", target.getSeat()).with("sector", sector).with("value", destiny(card)).with("total", total)
                .with("sectors", _table.getSectorBonus()).with("maneuver", target.getManeuver());
        _todo.addFirst(g -> askForCloseCall(g, target, card));
    }

    private String sum(float drawn, float total) {
        int bonus = _table.getSectorBonus();
        Dogfighter target = _table.getTarget();
        StringBuilder words = new StringBuilder(number(drawn));
        if (bonus > 0)
            words.append(" + ").append(bonus).append(" sector").append(GameUtils.s(bonus));
        if (target.isTargeted())
            words.append(" + 2");
        if (target.isEvasive())
            words.append(" - 3");
        if (words.length() > number(drawn).length())
            words.append(" = ").append(number(total));
        return words + " against maneuver " + target.getManeuver() + ".";
    }

    /** Close Call may be played on any asteroid destiny: to be spared, or for a better draw against the other ship. */
    private void askForCloseCall(SwccgGame game, Dogfighter target, PhysicalCard drawn) {
        _todo.addFirst(g -> resolveAsteroid(g, target, drawn));
        for (Dogfighter fighter : _table.getFighters()) {
            PhysicalCard closeCall = inHand(game, fighter, DogfightCard.CLOSE_CALL);
            boolean harmful = isSector(drawn) || _table.getAgainst() > target.getManeuver();
            if (closeCall == null || (fighter == target) != harmful)
                continue;
            List<AsteroidOption> options = new ArrayList<>();
            options.add(new AsteroidOption("card", "play", title(closeCall), "Cancel this asteroid destiny, and it is drawn again.", 0, ShownCard.of(closeCall), 0));
            options.add(new AsteroidOption("pass", "pass", "Let it stand", null, 0, null, 0));
            ask(game, fighter, "drawn", "Asteroid destiny: " + (isSector(drawn) ? title(drawn) : number(_table.getAgainst())) + " against maneuver " + target.getManeuver(), options, index -> {
                if (index != 0)
                    return;
                _todo.addFirst(g -> {
                    play(g, fighter, closeCall, Zone.USED_PILE);
                    _todo.addFirst(h -> askToCancel(h, fighter, closeCall, DogfightCard.CLOSER, i -> {
                        // drawn again instead of resolved
                        _todo.poll();
                        log(i, "redraw", fighter, "The asteroid destiny is canceled and drawn again.");
                        _todo.addFirst(j -> drawAsteroidDestiny(j, target));
                    }));
                });
            });
        }
    }

    private void resolveAsteroid(SwccgGame game, Dogfighter target, PhysicalCard drawn) {
        Dogfighter drawer = _table.getOther(target);
        if (isSector(drawn)) {
            target.damage(target.getHull());
            log(game, "destroyed", target, "An asteroid sector was drawn: " + target.getShipName() + " flies into an asteroid and is destroyed.").card(ShownCard.of(drawn)).with("cause", "sector");
            finish(game, drawer, "sector");
            return;
        }
        float total = _table.getAgainst();
        int over = _table.getHullLost(target, total);
        if (over > 0 && canDodge(game, target)) {
            _todo.addFirst(g -> resolveAsteroid(g, target, drawn));
            askToDodge(game, target, total, "asteroid");
            return;
        }
        _table.setAgainst(null, null);
        if (over <= 0) {
            log(game, "nearMiss", target, target.getShipName() + " slips through the asteroids.");
            if (total >= target.getManeuver())
                tell(game, "nearMiss", target);
        } else if (damage(game, target, over, "asteroid", "An asteroid hits " + target.getShipName()))
            return;
        else
            tell(game, "asteroid", target);
        _todo.addFirst(g -> startActing(g, target));
    }

    /** Takes the damage off the hull. @return true if that was the end of the ship, and so of the game */
    private boolean damage(SwccgGame game, Dogfighter target, int amount, String cause, String what) {
        int before = target.getHull();
        target.damage(amount);
        String text = what + ": " + amount + " damage, hull " + target.getHull() + " of " + target.getFullHull() + ".";
        log(game, "damage", target, text).with("amount", Math.min(before, amount)).with("cause", cause);
        if (target.getHull() > 0) {
            if (target.getHull() == 1)
                tell(game, "low", target);
            return false;
        }
        log(game, "destroyed", target, target.getShipName() + ("slug".equals(cause) ? " is eaten." : " is destroyed.")).with("cause", cause);
        finish(game, _table.getOther(target), cause);
        return true;
    }

    // ---- maneuvers after a draw

    private DogfightCard maneuverCard(Dogfighter fighter) {
        return fighter.getSide() == Side.LIGHT ? DogfightCard.A_FEW_MANEUVERS : DogfightCard.DARK_MANEUVERS;
    }

    private boolean canDodge(SwccgGame game, Dogfighter fighter) {
        PhysicalCard card = inHand(game, fighter, maneuverCard(fighter));
        return card != null && _dodgeAsked != fighter && !fighter.getManeuverThisTurn().containsKey(title(card));
    }

    private void askToDodge(SwccgGame game, Dogfighter fighter, float total, String by) {
        PhysicalCard card = inHand(game, fighter, maneuverCard(fighter));
        int now = _table.getHullLost(fighter, total), then = _table.getHullLost(fighter, total - 2);
        List<AsteroidOption> options = new ArrayList<>();
        options.add(new AsteroidOption("card", "play", title(card), "Maneuver +2 this turn: " + (then == 0 ? "it misses" : then < now ? then + " damage instead of " + now : "still a hit") + ".", 0, ShownCard.of(card), 2));
        options.add(new AsteroidOption("pass", "pass", "Take the hit", "Hull " + Math.max(0, fighter.getHull() - now) + " of " + fighter.getFullHull() + ".", 0, null, now));
        // asked once for each draw
        _dodgeAsked = fighter;
        ask(game, fighter, "dodge", ("asteroid".equals(by) ? "An asteroid" : "A shot") + " is about to hit: " + number(total) + " against maneuver " + fighter.getManeuver(), options, index -> {
            if (index != 0)
                return;
            _todo.addFirst(g -> {
                play(g, fighter, card, Zone.USED_PILE);
                DogfightCard answer = fighter.getSide() == Side.LIGHT ? DogfightCard.TOO_FAST : DogfightCard.DIRECT_ASSAULT;
                _todo.addFirst(h -> askToCancel(h, fighter, card, answer, i -> maneuver(i, fighter, card)));
            });
        });
    }

    private void maneuver(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        fighter.changeManeuver(title(card), 2);
        log(game, "maneuver", fighter, "The maneuver of " + fighter.getShipName() + " is " + fighter.getManeuver() + " this turn.").with("change", 2).with("value", fighter.getManeuver());
    }

    /** A Few Maneuvers and Dark Maneuvers may be played at any time, not only to dodge. */
    private void addManeuver(SwccgGame game, Dogfighter fighter, List<AsteroidOption> options, List<Step> steps) {
        PhysicalCard card = inHand(game, fighter, maneuverCard(fighter));
        if (card == null || fighter.getManeuverThisTurn().containsKey(title(card)))
            return;
        addCard(options, steps, "play", card, "Your maneuver is +2 this turn.", 0, 2, g -> {
            play(g, fighter, card, Zone.USED_PILE);
            _todo.addFirst(h -> askToCancel(h, fighter, card, fighter.getSide() == Side.LIGHT ? DogfightCard.TOO_FAST : DogfightCard.DIRECT_ASSAULT, i -> maneuver(i, fighter, card)));
        });
    }

    /** The other player may cancel a card just played; if not, it does what it does. */
    private void askToCancel(SwccgGame game, Dogfighter owner, PhysicalCard played, DogfightCard by, Step effect) {
        Dogfighter other = _table.getOther(owner);
        PhysicalCard answer = inHand(game, other, by);
        if (answer == null) {
            effect.take(game);
            return;
        }
        List<AsteroidOption> options = new ArrayList<>();
        options.add(new AsteroidOption("card", "play", title(answer), "Cancel " + title(played) + ".", 0, ShownCard.of(answer), 0));
        options.add(new AsteroidOption("pass", "pass", "Let it happen", null, 0, null, 0));
        ask(game, other, "cancel", owner.getName() + " plays " + title(played), options, index -> {
            if (index != 0) {
                _todo.addFirst(effect);
                return;
            }
            _todo.addFirst(g -> {
                play(g, other, answer, Zone.USED_PILE);
                // A canceled card is lost
                g.getGameState().removeCardsFromZone(List.of(played));
                put(g, played, Zone.LOST_PILE);
                log(g, "canceled", other, title(played) + " is canceled.").card(ShownCard.of(played));
            });
        });
    }

    // ---- the rest of the turn

    private void startActing(SwccgGame game, Dogfighter active) {
        _table.setAgainst(null, null);
        _phase = CONTROL;
        _todo.addFirst(g -> askToAct(g, active));
    }

    /** Whether there is something to do in a phase that can't be done in another one. The turn stops in the draw phase in any case. */
    private boolean isWorthAStop(SwccgGame game, Dogfighter active, int phase) {
        int force = force(game, active);
        switch (phase) {
            case CONTROL:
                return !hand(game, active).isEmpty();
            case DEPLOY:
                return hand(game, active).stream().anyMatch(card -> canDeploy(game, active, card));
            case BATTLE:
                return slugIsHungry(active) || canAttackSlug(active) || !active.hasUsed("fire") && price(active, 0) <= force || inHand(game, active, DogfightCard.TALLON_ROLL) != null && canRoll(active);
            case MOVE:
                return active.has(Trait.FIRES_IN_MOVE_PHASE) && !active.hasUsed("moveFire") && price(active, 0) <= force;
            default:
                return true;
        }
    }

    private boolean canDeploy(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        DogfightCard what = what(card);
        if (what == null || what.getForce() > force(game, fighter))
            return false;
        return switch (what) {
            case ASTEROID_FIELD_LIGHT, ASTEROID_FIELD_DARK -> _table.hasRoom();
            case SPACE_SLUG_LIGHT, SPACE_SLUG_DARK -> fighter.getSlug() == null;
            case SPECIAL_MODIFICATIONS -> fighter.getModifications() == null;
            case BROKEN_CONCENTRATION -> fighter.getConcentration() == null;
            default -> false;
        };
    }

    private boolean canRoll(Dogfighter fighter) {
        return fighter.has(Trait.TIE_LN) && !_table.getOther(fighter).has(Trait.NO_TALLON_ROLL);
    }

    /** What a shot adding x costs. */
    private static int price(Dogfighter shooter, int x) {
        AsteroidWeapon weapon = shooter.getWeapon();
        return !weapon.x() ? weapon.force() : x == AsteroidWeapon.MOST_X && shooter.has(Trait.CHEAP_X) ? 1 : x;
    }

    /** Why a card in hand can't be played now, in a few words; null when it is only a destiny number. */
    private String whyNot(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        DogfightCard what = what(card);
        Dogfighter other = _table.getOther(fighter);
        if (what == null)
            return null;
        if (isSpent(fighter, card))
            return "Unique: once a turn";
        String when = switch (what) {
            case ASTEROID_FIELD_LIGHT, ASTEROID_FIELD_DARK -> !_table.hasRoom() ? "No more than 3 here" : "Deploy phase";
            case SPACE_SLUG_LIGHT, SPACE_SLUG_DARK -> fighter.getSlug() != null ? "One is there" : "Deploy phase";
            case SHOO_SHOO -> !fighter.has(Trait.DROID_ABOARD) ? "Needs a droid" : "When a slug attacks";
            case SPECIAL_MODIFICATIONS -> fighter.getModifications() != null ? "Unique: on table" : "Deploy phase";
            case BROKEN_CONCENTRATION -> fighter.getConcentration() != null ? "Unique: on table" : "Deploy phase";
            case STAY_SHARP -> "Control phase";
            case TALLON_ROLL -> !fighter.has(Trait.TIE_LN) ? "Needs a TIE/ln" : other.has(Trait.NO_TALLON_ROLL) ? "They are immune" : "Battle phase";
            case STEADY_AIM, FLAWLESS_MARKSMANSHIP -> "When you fire";
            case DONT_TREAD_ON_ME, SURFACE_DEFENSE -> "After you fire";
            case HOLD_TOGETHER -> "When they fire";
            case CLOSE_CALL -> "On asteroid destiny";
            case CLOSER -> "On Close Call";
            case DIRECT_ASSAULT -> "On Dark Maneuvers";
            case TOO_FAST -> "On A Few Maneuvers";
            case TAKE_EVASIVE_ACTION -> "Before the asteroids";
            case A_FEW_MANEUVERS, DARK_MANEUVERS -> "Not cumulative";
            case ON_THE_LEADER, THEYD_BE_CRAZY, CORELLIAN_SLIP -> "Before you fire";
            case DEFENSIVE_FIRE -> "Their hand is empty";
            case BLUE_MILK, EBB_OF_BATTLE -> "No card to activate";
        };
        int phase = "Control phase".equals(when) ? CONTROL : "Deploy phase".equals(when) ? DEPLOY : "Battle phase".equals(when) ? BATTLE : DRAW;
        return what.getForce() > force(game, fighter) && phase >= _phase ? "Needs " + what.getForce() + " Force" : when;
    }

    private void askToAct(SwccgGame game, Dogfighter active) {
        // a phase with nothing to do in it goes by
        while (_phase < DRAW && !isWorthAStop(game, active, _phase))
            _phase++;
        _table.setPhase(PHASES[_phase]);
        Dogfighter other = _table.getOther(active);
        List<AsteroidOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        int force = force(game, active);
        for (PhysicalCard card : hand(game, active)) {
            DogfightCard what = what(card);
            if (_phase == CONTROL)
                add(options, steps, "card", "return", "Return to Used Pile", title(active.getTerminal()) + ": it goes face down on your Used Pile, which goes under your Reserve Deck at the end of the turn.", 0,
                        ShownCard.of(card), 0, g -> returnToUsedPile(g, active, card));
            if (what == null || what.getForce() > force || isSpent(active, card))
                continue;
            boolean deploys = _phase == DEPLOY && canDeploy(game, active, card);
            switch (what) {
                case ASTEROID_FIELD_LIGHT, ASTEROID_FIELD_DARK -> {
                    if (deploys)
                        addCard(options, steps, "deploy", card, "Every asteroid destiny is +" + (_table.getSectorBonus() + 1) + " from now on, for both ships. Both may activate 1 more Force.", 0, 0, g -> deploySector(g, active, card));
                }
                case SPACE_SLUG_LIGHT, SPACE_SLUG_DARK -> {
                    if (deploys)
                        addCard(options, steps, "deploy", card, other.getSlug() != null ? "Two Space Slugs fight: each draws two destiny, and the lower total is lost."
                                : "In each of your battle phases it attacks " + other.getShipName() + ": two destiny against power " + other.getPower() + ".", 2, 0, g -> deploySlug(g, active, card));
                }
                case SPECIAL_MODIFICATIONS -> {
                    if (deploys)
                        addCard(options, steps, "deploy", card, null, 1, 0, g -> modify(g, active, card));
                }
                case BROKEN_CONCENTRATION -> {
                    if (deploys)
                        addCard(options, steps, "deploy", card, null, 0, 0, g -> {
                            deploy(g, active, card);
                            active.setConcentration(card);
                        });
                }
                case STAY_SHARP -> {
                    if (_phase == CONTROL)
                        addCard(options, steps, "play", card, null, 0, 0, g -> {
                            play(g, active, card, Zone.USED_PILE);
                            Shot shot = new Shot(active, other, active.getWeapon().x() && active.has(Trait.CHEAP_X) ? AsteroidWeapon.MOST_X : 0);
                            shot._gunner = active.has(Trait.HAN_ABOARD) ? 2 : 0;
                            fire(g, shot, 0);
                        });
                }
                case ON_THE_LEADER -> {
                    if (!active.isOnTheLeader() && canStillFire(active))
                        addCard(options, steps, "play", card, null, 0, 0, g -> {
                            play(g, active, card, Zone.LOST_PILE);
                            active.setOnTheLeader();
                            log(g, "aim", active, possessive(active.getName()) + " weapon destiny is +1 this turn.");
                        });
                }
                case TALLON_ROLL -> {
                    if (_phase == BATTLE && canRoll(active))
                        addCard(options, steps, "play", card, null, 0, 0, g -> tallonRoll(g, active, card));
                }
                case DEFENSIVE_FIRE -> {
                    if (!hand(game, other).isEmpty())
                        addCard(options, steps, "play", card, null, 0, 0, g -> defensiveFire(g, active, card));
                }
                default -> {
                }
            }
        }
        addManeuver(game, active, options, steps);
        addDeckCards(game, active, options, steps);
        if (canStillFire(active))
            addAgainstShip(game, active, options, steps);
        addConcentration(game, active, options, steps);
        if (active.has(Trait.SWAP) && !active.hasUsed("swap") && force >= AsteroidTable.SWAP_PRICE && !hand(game, active).isEmpty() && reserve(game, active) > 0)
            add(options, steps, "ability", "swap", "Use " + possessive(active.getName()) + " ability", "Put a card from hand on the bottom of your Used Pile and draw the top card of your Reserve Deck.", AsteroidTable.SWAP_PRICE,
                    null, 0, g -> askToSwap(g, active));
        if (_phase == BATTLE && !active.hasUsed("fire"))
            addShots(game, active, "Fire", "fire", options, steps);
        if (_phase == BATTLE && canAttackSlug(active))
            add(options, steps, "ability", "attackSlug", "Attack the Space Slug", "Instead of your shot. It is lost.", 0,
                    ShownCard.of(other.getSlug()), 0, g -> attackSlug(g, active));
        if (_phase == BATTLE && slugIsHungry(active))
            add(options, steps, "ability", "slug", "Space Slug attacks", "Two destiny against power " + other.getPower() + ".", 0,
                    ShownCard.of(active.getSlug()), 0, g -> slugAttacks(g, active));
        if (_phase == MOVE && active.has(Trait.FIRES_IN_MOVE_PHASE) && !active.hasUsed("moveFire"))
            addShots(game, active, "Fire with " + active.getShipName(), "moveFire", options, steps);
        if (_phase == DRAW && force > 0)
            add(options, steps, "draw", "draw", "Draw a card", "From the top of your Force Pile into your hand.", 0, null, 0, g -> {
                PhysicalCard card = g.getGameState().getTopOfForcePile(active.getSeat());
                g.getGameState().removeCardsFromZone(List.of(card));
                put(g, card, Zone.HAND);
                active.sees(card);
                log(g, "drawCard", active, active.getName() + " draws a card.").card(ShownCard.of(card)).onlyForSeat().ownText("You draw " + title(card) + ".");
            });
        // every later phase that is worth a stop, the next one first
        for (int phase = _phase + 1; phase <= DRAW; phase++)
            if (isWorthAStop(game, active, phase)) {
                int to = phase;
                add(options, steps, "phase", "next", "Go to your " + PHASES[phase] + " phase", null, 0, null, phase, g -> {
                    // A creature attacks at the latest when the battle phase ends
                    if (_phase == BATTLE && slugIsHungry(active))
                        slugAttacks(g, active);
                    _phase = to;
                });
            }
        if (_phase == DRAW)
            options.add(new AsteroidOption("end", "end", "End your turn", null, 0, null, 0));
        java.util.Map<Integer, String> why = new java.util.HashMap<>();
        for (PhysicalCard card : hand(game, active)) {
            boolean usable = options.stream().anyMatch(option -> option.card() != null && option.card().cardId() == card.getCardId() && !"return".equals(option.action()));
            String reason = usable ? null : whyNot(game, active, card);
            if (reason != null)
                why.put(card.getCardId(), reason);
        }
        ask(game, active, "turn", "Your " + PHASES[_phase] + " phase", options, index -> {
            if (index >= steps.size()) {
                _todo.addFirst(g -> endTurn(g, active));
                return;
            }
            _todo.addFirst(g -> askToAct(g, active));
            _todo.addFirst(steps.get(index));
        });
        _table.setWhyNot(active.getSeat(), why);
    }

    private boolean canStillFire(Dogfighter fighter) {
        return _phase <= BATTLE && !fighter.hasUsed("fire") || _phase <= MOVE && fighter.has(Trait.FIRES_IN_MOVE_PHASE) && !fighter.hasUsed("moveFire");
    }

    private void addShots(SwccgGame game, Dogfighter shooter, String label, String use, List<AsteroidOption> options, List<Step> steps) {
        AsteroidWeapon weapon = shooter.getWeapon();
        Dogfighter target = _table.getOther(shooter);
        int force = force(game, shooter), bonus = _table.getWeaponBonus(shooter);
        for (int x = 0; x <= (weapon.x() ? AsteroidWeapon.MOST_X : 0); x++) {
            int price = price(shooter, x);
            if (price > force || shooter.has(Trait.CHEAP_X) && (x == 1 || x == 2))
                continue;
            int add = bonus + x, added = x;
            String detail = "Draw destiny" + (add > 0 ? " and add " + add : "") + ". More than maneuver " + target.getManeuver() + " hits.";
            add(options, steps, "fire", use, label + (weapon.x() && x > 0 ? ", adding " + x : ""), detail, price, null, x, g -> {
                shooter.use(use);
                fire(g, new Shot(shooter, target, added), price);
            });
        }
    }

    private void returnToUsedPile(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.USED_PILE);
        fighter.returns(card);
        log(game, "returned", fighter, fighter.getName() + " returns a card from hand to the Used Pile.").card(ShownCard.of(card)).onlyForSeat()
                .ownText("You return " + title(card) + " to your Used Pile.");
    }

    private void deploySector(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        deploy(game, fighter, card);
        _table.addSector(card);
        log(game, "sector", fighter, "The field gets thicker: " + _table.getSectors().size() + " asteroid sectors. Each asteroid destiny is +" + _table.getSectorBonus() + ".").card(ShownCard.of(card));
    }

    // ---- the Space Slug

    /** Whether a player's Space Slug still has to attack in this battle phase. */
    private static boolean slugIsHungry(Dogfighter owner) {
        return owner.getSlug() != null && !owner.hasUsed("slug");
    }

    /** An attack on a creature: power against its defense value. It takes the place of the shot. A ship that can't win has no use for it. */
    private boolean canAttackSlug(Dogfighter fighter) {
        return _table.getOther(fighter).getSlug() != null && !fighter.hasUsed("fire") && fighter.getPower() > AsteroidTable.SLUG_DEFENSE;
    }

    private void deploySlug(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        Dogfighter other = _table.getOther(fighter);
        payForce(game, fighter, what(card).getForce());
        deploy(game, fighter, card);
        fighter.setSlug(card);
        log(game, "slug", fighter, "This is no cave! A Space Slug lives in the Big One.").card(ShownCard.of(card));
        if (other.getSlug() != null)
            _todo.addFirst(g -> slugsFight(g, fighter));
    }

    /** Creatures that are no selective creatures attack each other as soon as they meet. */
    private void slugsFight(SwccgGame game, Dogfighter fighter) {
        Dogfighter other = _table.getOther(fighter);
        List<Float> mine = drawFerocity(game, fighter), theirs = drawFerocity(game, other);
        float one = sumOf(mine), two = sumOf(theirs);
        log(game, "slugFight", fighter, "Two Space Slugs in one cave: " + number(one) + " for " + possessive(fighter.getName()) + ", " + number(two) + " for " + possessive(other.getName()) + ".")
                .with("totals", java.util.Map.of(fighter.getSeat(), one, other.getSeat(), two));
        if (one <= two)
            loseSlug(game, fighter);
        if (two <= one)
            loseSlug(game, other);
    }

    private void loseSlug(SwccgGame game, Dogfighter owner) {
        PhysicalCard slug = owner.getSlug();
        owner.setSlug(null);
        game.getGameState().removeCardsFromZone(List.of(slug));
        put(game, slug, Zone.LOST_PILE);
        log(game, "slugLost", owner, possessive(owner.getName()) + " Space Slug is lost.").card(ShownCard.of(slug));
    }

    private void attackSlug(SwccgGame game, Dogfighter fighter) {
        fighter.use("fire");
        log(game, "slugAttacked", fighter, fighter.getName() + " attacks the Space Slug: power " + fighter.getPower() + " against defense value " + AsteroidTable.SLUG_DEFENSE + ".");
        loseSlug(game, _table.getOther(fighter));
    }

    private void slugAttacks(SwccgGame game, Dogfighter owner) {
        Dogfighter target = _table.getOther(owner);
        owner.use("slug");
        log(game, "slugAttack", owner, "The Space Slug opens its mouth and goes for " + target.getShipName() + ".").card(ShownCard.of(owner.getSlug())).with("target", target.getSeat());
        PhysicalCard shoo = target.has(Trait.DROID_ABOARD) ? inHand(game, target, DogfightCard.SHOO_SHOO) : null;
        if (shoo == null) {
            _todo.addFirst(g -> drawForSlug(g, owner));
            return;
        }
        List<AsteroidOption> options = new ArrayList<>();
        options.add(new AsteroidOption("card", "play", title(shoo), "Cancel this attack.", 0, ShownCard.of(shoo), 0));
        options.add(new AsteroidOption("pass", "pass", "Let it come", null, 0, null, 0));
        ask(game, target, "shoo", "The Space Slug goes for you", options, index -> _todo.addFirst(g -> {
            if (index != 0) {
                drawForSlug(g, owner);
                return;
            }
            play(g, target, shoo, Zone.USED_PILE);
            log(g, "slugShooed", target, "The attack of the Space Slug is canceled.");
        }));
    }

    private void drawForSlug(SwccgGame game, Dogfighter owner) {
        Dogfighter target = _table.getOther(owner);
        List<Float> drawn = drawFerocity(game, owner);
        float ferocity = sumOf(drawn);
        log(game, "slugDestiny", owner, "Ferocity: " + numbers(drawn) + ", against power " + target.getPower() + ".").card(ShownCard.of(owner.getSlug()))
                .with("target", target.getSeat()).with("drawn", drawn).with("total", ferocity).with("power", target.getPower());
        if (target.getAbility() < AsteroidTable.ABILITY_FOR_DESTINY || ferocity <= target.getPower() || reserve(game, target) == 0) {
            _todo.addFirst(g -> resolveSlug(g, owner, ferocity, 0));
            return;
        }
        List<AsteroidOption> options = new ArrayList<>();
        options.add(new AsteroidOption("ability", "destiny", "Draw destiny", "Ability " + target.getAbility() + ": add it to your power. " + number(ferocity - target.getPower()) + " or more saves you.", 0, null, 0));
        options.add(new AsteroidOption("pass", "pass", "Take the hit", "Hull " + (target.getHull() - 1) + " of " + target.getFullHull() + ".", 0, null, 0));
        ask(game, target, "slug", "The Space Slug: " + number(ferocity) + " against your power " + target.getPower(), options, index -> _todo.addFirst(g -> {
            float added = 0;
            PhysicalCard card = index == 0 ? drawDestiny(g, target) : null;
            if (card != null) {
                added = destiny(card);
                log(g, "slugDefense", target, target.getName() + " draws " + title(card) + ": power " + number(target.getPower() + added) + " against " + number(ferocity) + ".").card(ShownCard.of(card)).with("value", added);
            }
            resolveSlug(g, owner, ferocity, added);
        }));
    }

    private void resolveSlug(SwccgGame game, Dogfighter owner, float ferocity, float added) {
        Dogfighter target = _table.getOther(owner);
        if (ferocity <= target.getPower() + added)
            log(game, "slugMissed", target, "The Space Slug snaps shut on nothing.");
        else if (!damage(game, target, 1, "slug", "The Space Slug bites " + target.getShipName()))
            tell(game, "slug", target);
    }

    /** Ferocity is two destiny; what can't be drawn adds nothing. */
    private List<Float> drawFerocity(SwccgGame game, Dogfighter owner) {
        List<Float> drawn = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            PhysicalCard card = drawDestiny(game, owner);
            if (card != null)
                drawn.add(destiny(card));
        }
        return drawn;
    }

    private static float sumOf(List<Float> drawn) {
        float sum = 0;
        for (float each : drawn)
            sum += each;
        return sum;
    }

    private static String numbers(List<Float> drawn) {
        return drawn.size() == 2 ? number(drawn.get(0)) + " + " + number(drawn.get(1)) + " = " + number(sumOf(drawn)) : number(sumOf(drawn));
    }

    private void modify(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        payForce(game, fighter, 1);
        game.getGameState().removeCardsFromZone(List.of(card));
        game.getGameState().attachCard(card, fighter.getShipCard());
        fighter.shows(card);
        fighter.setModifications(card);
        log(game, "modified", fighter, title(card) + ": the maneuver of " + fighter.getShipName() + " is now " + fighter.getManeuver() + ".").card(ShownCard.of(card));
    }

    private void deploy(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        game.getGameState().removeCardsFromZone(List.of(card));
        game.getGameState().addCardToZone(card, Zone.SIDE_OF_TABLE, fighter.getSeat());
        fighter.shows(card);
        log(game, "deploy", fighter, fighter.getName() + " deploys " + title(card) + ".").card(ShownCard.of(card));
    }

    private void defensiveFire(SwccgGame game, Dogfighter fighter, PhysicalCard card) {
        Dogfighter other = _table.getOther(fighter);
        play(game, fighter, card, Zone.USED_PILE);
        List<PhysicalCard> hand = hand(game, other);
        PhysicalCard taken = hand.get(game.getGameState().getRandom().nextInt(hand.size()));
        game.getGameState().removeCardsFromZone(List.of(taken));
        put(game, taken, Zone.USED_PILE);
        other.returns(taken);
        log(game, "taken", other, "A card from " + possessive(other.getName()) + " hand goes to the Used Pile, unseen.").card(ShownCard.of(taken)).onlyForSeat()
                .ownText("Your " + title(taken) + " goes to your Used Pile.");
    }

    private void askToSwap(SwccgGame game, Dogfighter fighter) {
        List<PhysicalCard> cards = hand(game, fighter);
        List<AsteroidOption> options = new ArrayList<>();
        for (PhysicalCard card : cards)
            options.add(new AsteroidOption("card", "swap", "Put it under your Used Pile", null, AsteroidTable.SWAP_PRICE, ShownCard.of(card), 0));
        options.add(new AsteroidOption("pass", "pass", "Keep them all", null, 0, null, 0));
        ask(game, fighter, "swap", "Which card goes to the bottom of your Used Pile?", options, index -> {
            if (index >= cards.size())
                return;
            PhysicalCard card = cards.get(index);
            fighter.use("swap");
            game.getGameState().removeCardsFromZone(List.of(card));
            // the bottom of the pile
            game.getGameState().addCardToZone(card, Zone.USED_PILE, card.getOwner());
            fighter.returns(card);
            payForce(game, fighter, AsteroidTable.SWAP_PRICE);
            PhysicalCard drawn = drawIntoHand(game, fighter);
            log(game, "swapped", fighter, fighter.getName() + " puts a card from hand under the Used Pile and draws one.").card(ShownCard.of(drawn)).onlyForSeat()
                    .ownText("You put " + title(card) + " under your Used Pile" + (drawn != null ? " and draw " + title(drawn) : "") + ".");
        });
    }

    private void endTurn(SwccgGame game, Dogfighter active) {
        for (Dogfighter fighter : _table.getFighters()) {
            game.getGameState().recirculate(fighter.getSeat());
            fighter.endTurn();
        }
        _table.event(game, "endTurn", active).text("The Used Piles go under the Reserve Decks.");
        Dogfighter next = _table.getOther(active);
        if (_table.getTurn() >= AsteroidTable.MOST_TURNS) {
            Dogfighter first = _table.getFighters().get(0), second = _table.getFighters().get(1);
            float one = (float) first.getHull() / first.getFullHull(), two = (float) second.getHull() / second.getFullHull();
            finish(game, one == two ? next : one > two ? first : second, "time");
            return;
        }
        _todo.add(g -> startTurn(g, next));
    }

    // ---- weapons

    private void fire(SwccgGame game, Shot shot, int price) {
        payForce(game, shot._shooter, price);
        log(game, "fire", shot._shooter, shot._shooter.getName() + " fires" + (shot._x > 0 ? ", adding " + shot._x : "") + ".").with("target", shot._target.getSeat()).with("x", shot._x);
        _todo.addFirst(g -> askToAim(g, shot));
    }

    private void askToAim(SwccgGame game, Shot shot) {
        Dogfighter shooter = shot._shooter;
        _todo.addFirst(g -> askToBrace(g, shot));
        PhysicalCard card = inHand(game, shooter, shooter.getSide() == Side.LIGHT ? DogfightCard.STEADY_AIM : DogfightCard.FLAWLESS_MARKSMANSHIP);
        if (card == null)
            return;
        List<AsteroidOption> options = new ArrayList<>();
        options.add(new AsteroidOption("card", "play", title(card) + ": add 2", "As a Used Interrupt.", 0, ShownCard.of(card), 2));
        options.add(new AsteroidOption("card", "playLost", title(card) + ": add 4", "As a Lost Interrupt: the card does not come back.", 0, ShownCard.of(card), 4));
        options.add(new AsteroidOption("pass", "pass", "Just fire", null, 0, null, 0));
        ask(game, shooter, "aim", "Aim before you draw weapon destiny?", options, index -> {
            if (index > 1)
                return;
            _todo.addFirst(g -> {
                play(g, shooter, card, index == 0 ? Zone.USED_PILE : Zone.LOST_PILE);
                shot._aim = index == 0 ? 2 : 4;
            });
        });
    }

    private void askToBrace(SwccgGame game, Shot shot) {
        Dogfighter target = shot._target;
        _todo.addFirst(g -> drawWeaponDestiny(g, shot));
        PhysicalCard card = inHand(game, target, DogfightCard.HOLD_TOGETHER);
        if (card == null)
            return;
        List<AsteroidOption> options = new ArrayList<>();
        options.add(new AsteroidOption("card", "play", title(card), "Subtract 2 from its destiny.", 0, ShownCard.of(card), 2));
        options.add(new AsteroidOption("pass", "pass", "Do nothing", null, 0, null, 0));
        int add = _table.getWeaponBonus(shot._shooter) + shot._x + shot._aim + shot._gunner;
        ask(game, target, "brace", shot._shooter.getName() + " fires at you" + (add > 0 ? ", adding " + add : ""), options, index -> {
            if (index == 0)
                _todo.addFirst(g -> {
                    play(g, target, card, Zone.USED_PILE);
                    shot._brace = 2;
                });
        });
    }

    private float total(Shot shot) {
        return Math.max(0, Math.max(0, destiny(shot._card) - shot._brace) + _table.getWeaponBonus(shot._shooter) + shot._x + shot._aim + shot._gunner + shot._after);
    }

    private void drawWeaponDestiny(SwccgGame game, Shot shot) {
        PhysicalCard card = drawDestiny(game, shot._shooter);
        if (card == null) {
            log(game, "missed", shot._shooter, "No card left to draw: the shot misses.");
            return;
        }
        shot._card = card;
        float total = total(shot);
        _table.setAgainst(shot._target, total);
        log(game, "weaponDestiny", shot._shooter, "Weapon destiny: " + title(card) + ", " + number(destiny(card)) + (total != destiny(card) ? ", in all " + number(total) : "") + ", against maneuver " + shot._target.getManeuver() + ".")
                .card(ShownCard.of(card)).with("target", shot._target.getSeat()).with("value", destiny(card)).with("total", total).with("maneuver", shot._target.getManeuver());
        _todo.addFirst(g -> askAfterShot(g, shot));
    }

    private void askAfterShot(SwccgGame game, Shot shot) {
        Dogfighter shooter = shot._shooter;
        List<AsteroidOption> options = new ArrayList<>();
        List<Step> steps = new ArrayList<>();
        PhysicalCard card = inHand(game, shooter, shooter.getSide() == Side.LIGHT ? DogfightCard.DONT_TREAD_ON_ME : DogfightCard.SURFACE_DEFENSE);
        if (card != null && shot._after == 0)
            addCard(options, steps, "play", card, "Add 1: " + number(total(shot) + 1) + " against maneuver " + shot._target.getManeuver() + ".", 0, 1, g -> {
                play(g, shooter, card, Zone.USED_PILE);
                shot._after = 1;
                _table.setAgainst(shot._target, total(shot));
                _todo.addFirst(h -> askAfterShot(h, shot));
            });
        if (shooter.has(Trait.REDRAW) && !shooter.hasUsed("redraw") && force(game, shooter) >= AsteroidTable.REDRAW_PRICE && reserve(game, shooter) > 0)
            add(options, steps, "ability", "redraw", "Draw again", possessive(shooter.getName()) + " ability: cancel this destiny and draw another.", AsteroidTable.REDRAW_PRICE, null, 0, g -> {
                shooter.use("redraw");
                payForce(g, shooter, AsteroidTable.REDRAW_PRICE);
                log(g, "redraw", shooter, shooter.getName() + " cancels the destiny and draws again.");
                _todo.addFirst(h -> drawWeaponDestiny(h, shot));
            });
        if (options.isEmpty()) {
            _todo.addFirst(g -> resolveShot(g, shot));
            return;
        }
        options.add(new AsteroidOption("pass", "pass", "Leave it at " + number(total(shot)), null, 0, null, 0));
        ask(game, shooter, "shot", "Weapon destiny: " + number(total(shot)) + " against maneuver " + shot._target.getManeuver(), options,
                index -> _todo.addFirst(index < steps.size() ? steps.get(index) : g -> resolveShot(g, shot)));
    }

    private void resolveShot(SwccgGame game, Shot shot) {
        Dogfighter target = shot._target;
        float total = total(shot);
        int over = _table.getHullLost(target, total);
        if (over > 0 && canDodge(game, target)) {
            _todo.addFirst(g -> resolveShot(g, shot));
            askToDodge(game, target, total, "weapon");
            return;
        }
        _table.setAgainst(null, null);
        if (over <= 0) {
            log(game, "missed", shot._shooter, "The shot misses " + target.getShipName() + ".");
            tell(game, "missed", shot._shooter);
            return;
        }
        if (damage(game, target, over, "weapon", shot._shooter.getName() + " hits " + target.getShipName()))
            return;
        tell(game, "hit", shot._shooter);
        tell(game, "gotHit", target);
    }

    private void tallonRoll(SwccgGame game, Dogfighter active, PhysicalCard card) {
        Dogfighter other = _table.getOther(active);
        play(game, active, card, Zone.USED_PILE);
        PhysicalCard slip = inHand(game, other, DogfightCard.CORELLIAN_SLIP);
        if (slip == null) {
            rollOut(game, active, false);
            return;
        }
        List<AsteroidOption> options = new ArrayList<>();
        int add = other.getManeuver() + other.getAbility();
        options.add(new AsteroidOption("card", "play", title(slip), "Add " + add + " to your total.", 0, ShownCard.of(slip), add));
        options.add(new AsteroidOption("pass", "pass", "Do nothing", null, 0, null, 0));
        ask(game, other, "roll", active.getName() + " initiates a Tallon Roll", options, index -> _todo.addFirst(g -> {
            if (index == 0)
                play(g, other, slip, Zone.USED_PILE);
            rollOut(g, active, index == 0);
        }));
    }

    private void rollOut(SwccgGame game, Dogfighter active, boolean slipped) {
        Dogfighter other = _table.getOther(active);
        PhysicalCard mine = drawDestiny(game, active), theirs = drawDestiny(game, other);
        float one = destiny(mine) + active.getPower() + active.getManeuver();
        float two = destiny(theirs) + other.getPower() + (slipped ? other.getManeuver() + other.getAbility() : 0);
        log(game, "tallonRoll", active, "Tallon Roll: " + number(one) + " for " + active.getName() + ", " + number(two) + " for " + other.getName() + ".")
                .with("totals", java.util.Map.of(active.getSeat(), one, other.getSeat(), two));
        if (one == two)
            return;
        Dogfighter loser = one < two ? active : other;
        damage(game, loser, 1, "weapon", loser.getShipName() + " loses the Tallon Roll");
    }

    // ---- the end

    private void finish(SwccgGame game, Dogfighter winner, String cause) {
        Dogfighter loser = _table.getOther(winner);
        _todo.clear();
        String summary = switch (cause) {
            case "sector" -> winner.getName() + " wins: an asteroid sector was drawn, and " + loser.getShipName() + " is destroyed at once.";
            case "asteroid" -> winner.getName() + " wins: the asteroids have destroyed " + loser.getShipName() + ".";
            case "slug" -> winner.getName() + " wins: the Space Slug has eaten " + loser.getShipName() + ".";
            case "weapon" -> winner.getName() + " wins: " + loser.getShipName() + " is shot down.";
            default -> winner.getName() + " wins: " + winner.getShipName() + " has more of its hull left.";
        };
        _table.setAgainst(null, null);
        _table.event(game, "finish", winner).text(summary).with("cause", cause);
        tell(game, "win", winner);
        tell(game, "lose", loser);
        _table.finished(winner.getSeat(), summary, cause);
        game.endAsteroidTable(winner.getSeat(), summary);
    }

    // ---- pieces

    private com.gempukku.swccgo.logic.asteroid.AsteroidEvent log(SwccgGame game, String type, Dogfighter fighter, String text) {
        game.getGameState().sendMessage(text);
        return _table.event(game, type, fighter).text(text);
    }

    private void ask(SwccgGame game, Dogfighter fighter, String about, String text, List<AsteroidOption> options, java.util.function.IntConsumer chosen) {
        String[] labels = new String[options.size()];
        for (int i = 0; i < labels.length; i++) {
            AsteroidOption option = options.get(i);
            labels[i] = (option.card() != null ? option.card().title() + ": " : "") + option.label() + (option.cost() > 0 ? " (Use " + option.cost() + " Force)" : "");
        }
        _table.setOptions(fighter.getSeat(), about, options);
        game.getUserFeedback().sendAwaitingDecision(fighter.getSeat(), new MultipleChoiceAwaitingDecision(text, labels) {
            @Override
            protected void validDecisionMade(int index, String result) {
                _table.setOptions(fighter.getSeat(), null, null);
                chosen.accept(index);
            }
        });
    }

    /** Adds an option with what it does; "pass" and "end" come after those and have no step. */
    private static void add(List<AsteroidOption> options, List<Step> steps, String kind, String action, String label, String detail, int cost, ShownCard card, int value, Step step) {
        options.add(new AsteroidOption(kind, action, label, detail, cost, card, value));
        steps.add(step);
    }

    private static void addCard(List<AsteroidOption> options, List<Step> steps, String action, PhysicalCard card, String detail, int cost, int value, Step step) {
        String label = switch (action) {
            case "deploy" -> "Deploy";
            case "self" -> "Play on yourself";
            case "other" -> "Play on the other player";
            default -> "Play";
        };
        add(options, steps, "card", action, label, detail != null ? detail : what(card).getText(), cost, ShownCard.of(card), value, step);
    }

    private void tell(SwccgGame game, String event, Dogfighter fighter) {
        _table.getListener().onDogfightEvent(game, _table, event, fighter);
    }

    /** An Interrupt leaves the hand, for everybody to see. */
    private void play(SwccgGame game, Dogfighter fighter, PhysicalCard card, Zone to) {
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, to);
        fighter.shows(card);
        if (isUnique(card))
            fighter.use(title(card));
        game.getGameState().sendMessage(fighter.getSeat() + " plays " + GameUtils.getCardLink(card));
        _table.event(game, "play", fighter).card(ShownCard.of(card)).with("lost", to == Zone.LOST_PILE).text(fighter.getName() + " plays " + title(card) + ".");
    }

    /** Draws destiny: the card goes face up on the Used Pile. Null when there is none to draw: the draw fails. */
    private PhysicalCard drawDestiny(SwccgGame game, Dogfighter fighter) {
        // each draw may be answered with a maneuver
        _dodgeAsked = null;
        PhysicalCard card = game.getGameState().getTopOfReserveDeck(fighter.getSeat());
        if (card == null)
            return null;
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.USED_PILE);
        fighter.shows(card);
        return card;
    }

    private static void activate(SwccgGame game, Dogfighter fighter) {
        PhysicalCard card = game.getGameState().getTopOfReserveDeck(fighter.getSeat());
        if (card == null)
            return;
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.FORCE_PILE);
    }

    private static PhysicalCard drawIntoHand(SwccgGame game, Dogfighter fighter) {
        PhysicalCard card = game.getGameState().getTopOfReserveDeck(fighter.getSeat());
        if (card == null)
            return null;
        game.getGameState().removeCardsFromZone(List.of(card));
        put(game, card, Zone.HAND);
        fighter.sees(card);
        return card;
    }

    private static void payForce(SwccgGame game, Dogfighter fighter, int amount) {
        for (int i = 0; i < amount && force(game, fighter) > 0; i++) {
            PhysicalCard card = game.getGameState().getTopOfForcePile(fighter.getSeat());
            game.getGameState().removeCardsFromZone(List.of(card));
            put(game, card, Zone.USED_PILE);
        }
    }

    /** Puts a card that is in no zone on top of one of its owner's piles, or in hand. */
    private static void put(SwccgGame game, PhysicalCard card, Zone zone) {
        if (zone == Zone.HAND)
            game.getGameState().addCardToZone(card, zone, card.getOwner());
        else
            game.getGameState().addCardToTopOfZone(card, zone, card.getOwner());
    }

    private static PhysicalCard inHand(SwccgGame game, Dogfighter fighter, DogfightCard wanted) {
        for (PhysicalCard card : game.getGameState().getHand(fighter.getSeat()))
            if (what(card) == wanted && !isSpent(fighter, card))
                return card;
        return null;
    }

    private static boolean isUnique(PhysicalCard card) {
        return card.getBlueprint().getUniqueness() == Uniqueness.UNIQUE;
    }

    /** A unique Interrupt may be played once each turn by a player, whatever copies they hold. */
    private static boolean isSpent(Dogfighter fighter, PhysicalCard card) {
        return isUnique(card) && fighter.hasUsed(title(card));
    }

    private static List<PhysicalCard> hand(SwccgGame game, Dogfighter fighter) {
        return new ArrayList<>(game.getGameState().getHand(fighter.getSeat()));
    }

    private static int force(SwccgGame game, Dogfighter fighter) {
        return game.getGameState().getForcePile(fighter.getSeat()).size();
    }

    private static int reserve(SwccgGame game, Dogfighter fighter) {
        return game.getGameState().getReserveDeckSize(fighter.getSeat());
    }

    private static DogfightCard what(PhysicalCard card) {
        return DogfightCard.forBlueprint(card.getBlueprintId(true));
    }

    public static boolean isSector(PhysicalCard card) {
        DogfightCard what = card == null ? null : what(card);
        return what != null && what.isAsteroidField();
    }

    private static String title(PhysicalCard card) {
        return card.getBlueprint().getTitle();
    }

    public static float destiny(PhysicalCard card) {
        Float destiny = card == null ? null : card.getBlueprint().getDestiny();
        return destiny != null ? destiny : 0;
    }

    private static String number(float value) {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    private static String possessive(String name) {
        return name + (name.endsWith("s") ? "'" : "'s");
    }
}
