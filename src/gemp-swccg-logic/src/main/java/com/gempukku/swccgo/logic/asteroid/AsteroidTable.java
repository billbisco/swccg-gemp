package com.gempukku.swccgo.logic.asteroid;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.stakes.Stakes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Settings and state of a game played as an Asteroid Dogfight rather than a normal game of the card game.
 *
 * <p>Two starships, one Light and one Dark, are in the asteroid field of Roche. The printed rules apply: in each of your
 * control phases your opponent draws asteroid destiny against your ship, 1 higher for each further asteroid sector at the
 * system; an asteroid sector drawn for it destroys the ship. What is different from the card game:</p>
 * <ul>
 *   <li>Every ship has 3 hull. A destiny total over its maneuver takes 1, by however much it is over; the ship is lost at
 *       0. An asteroid sector drawn ignores the hull.</li>
 *   <li>Nobody leaves the asteroid field. Both ships are at the Big One all the time.</li>
 *   <li>Instead of a battle, a ship may fire its weapon once in each of its battle phases. An attack on the other player's
 *       Space Slug takes the place of that shot.</li>
 *   <li>The Asteroid Cave stays out of the game, so a ship the Space Slug defeats is never in its Belly: it loses 1 hull.</li>
 *   <li>The Big One, weapons and Traffic Control or Reactor Terminal start on table, and hands and decks are smaller.</li>
 * </ul>
 * <p>Both ships are in the asteroid field from the start, and the Dark Side goes first. A turn has the phases of the card
 * game; one in which its player has nothing to do that belongs there goes by.</p>
 */
public class AsteroidTable {
    /** There is one length of game; the odds are listed under it. */
    public static final int GAME = 1;
    public static final int STARTING_HAND = 5;
    public static final int HULL = 3;
    /** The Big One, limited to 1 at a system, and Asteroid Field, limited to 3. */
    public static final int MOST_SECTORS = 4;
    /** The printed defense value of a Space Slug. */
    public static final int SLUG_DEFENSE = 3;
    /** From this ability on a ship attacked by a creature, or attacking one, adds a destiny to its power. */
    public static final int ABILITY_FOR_DESTINY = 4;
    public static final int REDRAW_PRICE = 1;
    public static final int SWAP_PRICE = 1;
    public static final int CONCENTRATION_PRICE = 2;
    /** A game nobody has won after this many turns goes to the ship with more of its hull. */
    public static final int MOST_TURNS = 80;
    public static final String SYSTEM = "7_124";
    public static final String BIG_ONE = "4_82";
    public static final String TRAFFIC_CONTROL = "1_66";
    public static final String REACTOR_TERMINAL = "1_228";

    private final List<Dogfighter> _fighters;
    private final AsteroidTableListener _listener;
    private final List<AsteroidEvent> _events = new CopyOnWriteArrayList<>();
    private final Map<String, List<AsteroidOption>> _options = new ConcurrentHashMap<>();
    private final Map<String, String> _asks = new ConcurrentHashMap<>();
    private final Map<String, Map<Integer, String>> _whyNot = new ConcurrentHashMap<>();
    private final List<PhysicalCard> _sectors = new CopyOnWriteArrayList<>();
    private volatile PhysicalCard _system;
    private volatile String _phase = "start";
    private volatile int _turn;
    private volatile Dogfighter _active;
    private volatile Dogfighter _target;
    private volatile Float _against;
    private volatile String _winner;
    private volatile String _summary;
    private volatile String _cause;
    private volatile boolean _tutorial;
    private volatile Stakes _stakes;

    public AsteroidTable(Dogfighter first, Dogfighter second, AsteroidTableListener listener) {
        if (first.getSide() == second.getSide())
            throw new IllegalArgumentException("A dogfight needs a Light and a Dark ship");
        _fighters = List.of(first, second);
        _listener = listener != null ? listener : new AsteroidTableListener() {
        };
    }

    public List<Dogfighter> getFighters() {
        return _fighters;
    }

    /** The fighter in this seat, or null for somebody who only watches. */
    public Dogfighter getFighter(String seat) {
        for (Dogfighter fighter : _fighters)
            if (fighter.getSeat().equals(seat))
                return fighter;
        return null;
    }

    public Dogfighter getOther(Dogfighter fighter) {
        return _fighters.get(0) == fighter ? _fighters.get(1) : _fighters.get(0);
    }

    public AsteroidTableListener getListener() {
        return _listener;
    }

    public Stakes getStakes() {
        return _stakes;
    }

    public void setStakes(Stakes stakes) {
        _stakes = stakes;
    }

    /** A first game: the computer plays gently and the page explains each step. */
    public boolean isTutorial() {
        return _tutorial;
    }

    public void setTutorial(boolean tutorial) {
        _tutorial = tutorial;
    }

    /** "start", "activate", "control", "deploy", "battle", "move", "draw" or "finished". */
    public String getPhase() {
        return _phase;
    }

    public void setPhase(String phase) {
        _phase = phase;
    }

    /** The turns of both players together, from 1. */
    public int getTurn() {
        return _turn;
    }

    /** Whose turn it is. */
    public Dogfighter getActive() {
        return _active;
    }

    public void nextTurn(Dogfighter active) {
        _turn++;
        _active = active;
    }

    public PhysicalCard getSystem() {
        return _system;
    }

    public void setSystem(PhysicalCard system) {
        _system = system;
    }

    /** The asteroid sectors at the system, in the order they were deployed. */
    public List<PhysicalCard> getSectors() {
        return new ArrayList<>(_sectors);
    }

    public void addSector(PhysicalCard sector) {
        _sectors.add(sector);
    }

    /** Whether one more Asteroid Field may be at the system; the first sector is the Big One. */
    public boolean hasRoom() {
        return _sectors.size() < MOST_SECTORS;
    }

    /** What the asteroid sectors beside the one the ships are in add to each asteroid destiny. */
    public int getSectorBonus() {
        return Math.max(0, _sectors.size() - 1);
    }

    /** What a fighter may activate: 1, the Force icons on their side of each location, and what a pilot adds. The Big One is the Light Side's and has an icon only for that side. */
    public int getForceGeneration(Dogfighter fighter) {
        return 2 + _sectors.size() - (fighter.getSide() == Side.DARK ? 1 : 0) + (fighter.has(Dogfighter.Trait.MORE_FORCE) ? 1 : 0);
    }

    /** What an asteroid destiny with this number comes to against this ship now. */
    public float getAsteroidTotal(Dogfighter target, float number) {
        return Math.max(0, number + getSectorBonus() + (target.isTargeted() ? 2 : 0) - (target.isEvasive() ? 3 : 0));
    }

    /** What a destiny total against this ship takes off its hull: 1 when it is over the maneuver, by however much. */
    public int getHullLost(Dogfighter target, double total) {
        return total > target.getManeuver() ? 1 : 0;
    }

    /** What is added to a weapon destiny of this fighter, besides cards played for the one shot. */
    public int getWeaponBonus(Dogfighter shooter) {
        return shooter.getWeapon().bonus() + (shooter.isOnTheLeader() ? 1 : 0) + (getOther(shooter).isTargeted() ? 2 : 0);
    }

    /** The ship a destiny was just drawn against, and its total; null and null when nothing is being resolved. */
    public Dogfighter getTarget() {
        return _target;
    }

    public Float getAgainst() {
        return _against;
    }

    public void setAgainst(Dogfighter target, Float total) {
        _target = target;
        _against = total;
    }

    /** The winner's seat, or null while the game is on. */
    public String getWinner() {
        return _winner;
    }

    public String getSummary() {
        return _summary;
    }

    /** What decided the game: "sector", "asteroid", "weapon", "slug" or "time". */
    public String getCause() {
        return _cause;
    }

    public void finished(String winner, String summary, String cause) {
        _winner = winner;
        _summary = summary;
        _cause = cause;
        _phase = "finished";
    }

    public List<AsteroidEvent> getEvents() {
        return new ArrayList<>(_events);
    }

    /** Notes something that happened; the caller adds the details. */
    public AsteroidEvent event(SwccgGame game, String type, Dogfighter fighter) {
        Map<String, Integer> hull = new LinkedHashMap<>();
        Map<String, Integer> force = new LinkedHashMap<>();
        for (Dogfighter each : _fighters) {
            hull.put(each.getSeat(), each.getHull());
            force.put(each.getSeat(), game.getGameState().getForcePile(each.getSeat()).size());
        }
        AsteroidEvent event = new AsteroidEvent(_events.size() + 1, _turn, type, fighter != null ? fighter.getSeat() : null, _sectors.size(), hull, force);
        event.with("phase", _phase);
        _events.add(event);
        return event;
    }

    /** A pilot says something: a speech bubble on the page and a line in the game log. */
    public void say(SwccgGame game, Dogfighter pilot, String text) {
        if (pilot == null || text == null)
            return;
        event(game, "say", pilot).text(text);
        game.getGameState().sendMessage(pilot.getName() + ": " + text);
    }

    /** What the player asked now may choose, in the order of the answers; null when nothing is asked. */
    public List<AsteroidOption> getOptions(String seat) {
        return _options.get(seat);
    }

    /** What the question is about: "activate", "before", "drawn", "cancel", "turn", "aim", "brace", "shot", "dodge", "swap", "shoo" or "slug". */
    public String getAsk(String seat) {
        return _asks.get(seat);
    }

    /** Why cards in hand can't be played now, by card id, while this player is asked about their turn. */
    public Map<Integer, String> getWhyNot(String seat) {
        return _whyNot.getOrDefault(seat, Map.of());
    }

    public void setWhyNot(String seat, Map<Integer, String> reasons) {
        _whyNot.put(seat, Map.copyOf(reasons));
    }

    public void setOptions(String seat, String ask, List<AsteroidOption> options) {
        if (options == null) {
            _options.remove(seat);
            _asks.remove(seat);
            _whyNot.remove(seat);
        } else {
            _asks.put(seat, ask);
            _options.put(seat, List.copyOf(options));
        }
    }

    @Override
    public String toString() {
        return "Asteroid Dogfight " + _fighters.get(0).getName() + " against " + _fighters.get(1).getName();
    }
}
