package com.gempukku.swccgo.logic.asteroid;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** One side of a dogfight: the starship, its pilots and weapon as printed, and how it stands. */
public final class Dogfighter {
    private final String _seat;
    private final String _id;
    private final String _name;
    private final String _shipName;
    private final Side _side;
    private final boolean _ai;
    private final String _ship;
    private final List<String> _pilots;
    private final AsteroidWeapon _weapon;
    private final int _maneuver;
    private final int _power;
    private final int _ability;
    private final Set<Trait> _traits;
    private volatile int _hull;
    private volatile int _fullHull;

    private volatile boolean _arrived;
    private volatile PhysicalCard _shipCard;
    private volatile PhysicalCard _terminal;
    private volatile PhysicalCard _modifications;
    private volatile PhysicalCard _concentration;
    private volatile PhysicalCard _slug;
    private volatile Map<String, Integer> _maneuverThisTurn = Map.of();
    private volatile boolean _evasive;
    private volatile boolean _targeted;
    private volatile boolean _onTheLeader;
    private volatile Set<String> _usedThisTurn = Set.of();

    /** Cards of this deck the player has seen, and those everybody has seen since they were last hidden in a hand. */
    private final Set<PhysicalCard> _seen = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    private final Set<PhysicalCard> _seenByAll = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    /** Cards the player put back from hand face down: everybody saw that it was done, and can count where they are now. */
    private final Set<PhysicalCard> _returned = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    /** What a ship or pilot prints that matters here. */
    public enum Trait {
        /** Han Solo: may use 1 Force to draw the own weapon destiny again. */
        REDRAW("Once per turn, use 1 Force to draw your weapon destiny again."),
        /** Stay Sharp! adds 2. */
        HAN_ABOARD(null),
        /** Gold Squadron 1. */
        NO_TALLON_ROLL("Immune to Tallon Roll."),
        /** Mirax Terrik. */
        SWAP("Once per turn, use 1 Force to put a card from hand on the bottom of your Used Pile and draw the top card of your Reserve Deck."),
        /** Luke Skywalker away from Tatooine. */
        MORE_FORCE("Your Force generation is +1."),
        /** Saber 1: 1 Force makes X = 3. */
        CHEAP_X("When firing, use only 1 Force to add 3."),
        /** Scythe 1. */
        FIRES_IN_MOVE_PHASE("In each of your move phases, this ship may fire once more."),
        /** A TIE/ln may do a Tallon Roll. */
        TIE_LN(null),
        /** Shoo! Shoo! needs a droid on table: Leebo. */
        DROID_ABOARD(null);

        private final String _text;

        Trait(String text) {
            _text = text;
        }

        /** In words for players, or null when it is not worth a line. */
        public String getText() {
            return _text;
        }
    }

    public Dogfighter(String seat, String id, String name, String shipName, Side side, boolean ai, String ship, List<String> pilots, AsteroidWeapon weapon,
                      int maneuver, int hull, int power, int ability, Set<Trait> traits) {
        _seat = seat;
        _id = id;
        _name = name;
        _shipName = shipName;
        _side = side;
        _ai = ai;
        _ship = ship;
        _pilots = List.copyOf(pilots);
        _weapon = weapon;
        _maneuver = maneuver;
        _hull = hull;
        _fullHull = hull;
        _power = power;
        _ability = ability;
        _traits = Set.copyOf(traits);
    }

    public String getSeat() {
        return _seat;
    }

    /** "han", "fel" ... */
    public String getId() {
        return _id;
    }

    /** The pilot's name. */
    public String getName() {
        return _name;
    }

    public String getShipName() {
        return _shipName;
    }

    public Side getSide() {
        return _side;
    }

    public boolean isAi() {
        return _ai;
    }

    public String getShip() {
        return _ship;
    }

    public List<String> getPilots() {
        return _pilots;
    }

    public AsteroidWeapon getWeapon() {
        return _weapon;
    }

    public int getPower() {
        return _power;
    }

    /** The highest ability of a pilot aboard. */
    public int getAbility() {
        return _ability;
    }

    public boolean has(Trait trait) {
        return _traits.contains(trait);
    }

    public Set<Trait> getTraits() {
        return _traits;
    }

    /** The maneuver now. */
    public int getManeuver() {
        int maneuver = _maneuver + (_modifications != null ? 2 : 0);
        for (int change : _maneuverThisTurn.values())
            maneuver += change;
        return Math.max(0, maneuver);
    }

    /** The maneuver printed on the ship with what its pilots add. */
    public int getBaseManeuver() {
        return _maneuver;
    }

    /** What changes the maneuver this turn, by card title. */
    public Map<String, Integer> getManeuverThisTurn() {
        return _maneuverThisTurn;
    }

    /** Changes the maneuver until the end of the turn; cards of the same title are not cumulative. */
    public void changeManeuver(String title, int change) {
        Map<String, Integer> changes = new LinkedHashMap<>(_maneuverThisTurn);
        changes.put(title, change);
        _maneuverThisTurn = Collections.unmodifiableMap(changes);
    }

    public int getHull() {
        return _hull;
    }

    public int getFullHull() {
        return _fullHull;
    }

    public void damage(int amount) {
        _hull = Math.max(0, _hull - amount);
    }

    public void strengthen(int amount) {
        _hull += amount;
        _fullHull += amount;
    }

    /** Whether the ship is in the asteroid field: it comes in its first turn, after the control phase. */
    public boolean hasArrived() {
        return _arrived;
    }

    public void arrive() {
        _arrived = true;
    }

    public PhysicalCard getShipCard() {
        return _shipCard;
    }

    public void setShipCard(PhysicalCard shipCard) {
        _shipCard = shipCard;
    }

    /** Traffic Control or Reactor Terminal. */
    public PhysicalCard getTerminal() {
        return _terminal;
    }

    public void setTerminal(PhysicalCard terminal) {
        _terminal = terminal;
    }

    /** Special Modifications on the ship, or null. */
    public PhysicalCard getModifications() {
        return _modifications;
    }

    public void setModifications(PhysicalCard modifications) {
        _modifications = modifications;
    }

    /** Broken Concentration on table, or null. */
    public PhysicalCard getConcentration() {
        return _concentration;
    }

    public void setConcentration(PhysicalCard concentration) {
        _concentration = concentration;
    }

    /** This player's Space Slug at the Big One, or null. */
    public PhysicalCard getSlug() {
        return _slug;
    }

    public void setSlug(PhysicalCard slug) {
        _slug = slug;
    }

    /** Take Evasive Action: 3 less for each asteroid destiny against this ship this turn. */
    public boolean isEvasive() {
        return _evasive;
    }

    public void setEvasive() {
        _evasive = true;
    }

    /** They'd Be Crazy To Follow Us: 2 more for each destiny total against this ship this turn. */
    public boolean isTargeted() {
        return _targeted;
    }

    public void setTargeted() {
        _targeted = true;
    }

    public boolean isOnTheLeader() {
        return _onTheLeader;
    }

    public void setOnTheLeader() {
        _onTheLeader = true;
    }

    /** Whether something that may be done once per turn was done: "fire", "moveFire", "redraw", "swap", "concentrate", "slug". */
    public boolean hasUsed(String what) {
        return _usedThisTurn.contains(what);
    }

    public void use(String what) {
        Set<String> used = new java.util.HashSet<>(_usedThisTurn);
        used.add(what);
        _usedThisTurn = Set.copyOf(used);
    }

    /** At the end of every turn. */
    public void endTurn() {
        _maneuverThisTurn = Map.of();
        _evasive = false;
        _targeted = false;
        _onTheLeader = false;
        _usedThisTurn = Set.of();
    }

    // ---- who knows which card

    /** The card comes to hand: its player sees it, and nobody else can tell where it goes from here. */
    public void sees(PhysicalCard card) {
        _seen.add(card);
        _seenByAll.remove(card);
        _returned.remove(card);
    }

    /** Everybody sees this card: drawn for destiny or played. */
    public void shows(PhysicalCard card) {
        _seen.add(card);
        _seenByAll.add(card);
        _returned.remove(card);
    }

    /** The card goes from hand to the Used Pile face down. */
    public void returns(PhysicalCard card) {
        sees(card);
        _returned.add(card);
    }

    /**
     * Whether somebody who has paid attention knows this card in a pile. Decks are never shuffled after the start, so
     * whoever has seen a card go by knows where it is. Cards activated or drawn from the Reserve Deck face down stay unknown.
     * @param byAll true for what everybody knows, false for what its owner knows
     */
    public boolean isKnown(PhysicalCard card, boolean byAll) {
        return (byAll ? _seenByAll : _seen).contains(card);
    }

    /** Whether the card was put back from hand face down since it was last seen. */
    public boolean isReturned(PhysicalCard card) {
        return _returned.contains(card);
    }
}
