package com.gempukku.swccgo.logic.senatebattle;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.PhysicalCard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** One side of a Senate Battle: its leader, its senators, its Effects and how it stands. */
public final class Delegation {
    private int _battlesWon;
    private final String _seat;
    private final String _id;
    private final Side _side;
    private final Politician _leader;
    private final boolean _ai;

    private volatile List<Senator> _floor = List.of();
    private volatile List<EffectOnTable> _effects = List.of();
    private volatile int _damage;
    // on this motion
    private volatile Position _position;
    private volatile int _lobbies;
    private volatile int _addedDestinies;
    private volatile int _destiny;
    private volatile int _bonus;
    private volatile int _shelter;
    private volatile int _addedDamage;
    private volatile Integer _bannedDestiny;
    private volatile int _attrition;
    private volatile int _battleDamage;
    /** The titles of the unique Interrupts played on this motion. */
    private final Set<String> _played = Collections.synchronizedSet(new HashSet<>());
    /** Cards the player has seen and knows the place of; a Reserve Deck is not shuffled after the start unless a card says so. */
    private final Set<PhysicalCard> _seen = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    /**
     * @param seat   who plays
     * @param id     "amidala", "lottdod" ...
     * @param side   the side of the Force
     * @param leader the leader, at the Senate from the start
     * @param ai     whether the computer plays
     */
    public Delegation(String seat, String id, Side side, Politician leader, boolean ai) {
        _seat = seat;
        _id = id;
        _side = side;
        _leader = leader;
        _ai = ai;
    }

    public String getSeat() {
        return _seat;
    }

    public String getId() {
        return _id;
    }

    public Side getSide() {
        return _side;
    }

    public Politician getLeader() {
        return _leader;
    }

    /** The leader's name, which stands for the side. */
    public String getName() {
        return _leader.getName();
    }

    public boolean isAi() {
        return _ai;
    }

    /** The senators of this side, the leader first; also those who have crossed the floor on this motion. */
    public List<Senator> getFloor() {
        return _floor;
    }

    public void join(Senator senator) {
        List<Senator> floor = new ArrayList<>(_floor);
        floor.add(senator);
        _floor = List.copyOf(floor);
    }

    public void leave(Senator senator) {
        List<Senator> floor = new ArrayList<>(_floor);
        floor.remove(senator);
        _floor = List.copyOf(floor);
    }

    /** The senator with this card id, or null. */
    public Senator getSenator(int cardId) {
        for (Senator senator : _floor)
            if (senator.getCardId() == cardId)
                return senator;
        return null;
    }

    public Senator getLeaderOnFloor() {
        return _floor.isEmpty() ? null : _floor.get(0);
    }

    /** This politician of the side, or null when not at the Senate. */
    public Senator find(Politician politician) {
        for (Senator senator : _floor)
            if (senator.is(politician))
                return senator;
        return null;
    }

    public List<EffectOnTable> getEffects() {
        return _effects;
    }

    public void addEffect(EffectOnTable effect) {
        List<EffectOnTable> effects = new ArrayList<>(_effects);
        effects.add(effect);
        _effects = List.copyOf(effects);
    }

    public void removeEffect(EffectOnTable effect) {
        List<EffectOnTable> effects = new ArrayList<>(_effects);
        effects.remove(effect);
        _effects = List.copyOf(effects);
    }

    public int count(Tactic tactic) {
        int count = 0;
        for (EffectOnTable effect : _effects)
            if (effect.getTactic() == tactic)
                count++;
        return count;
    }

    /** A Political Effect of this kind that has not been used, or null. */
    public EffectOnTable getUnused(Tactic tactic) {
        for (EffectOnTable effect : _effects)
            if (effect.getTactic() == tactic && !effect.isUsed())
                return effect;
        return null;
    }

    /** The damage taken so far: the score, and less is better. */
    public int getDamage() {
        return _damage;
    }

    public void addDamage(int damage) {
        _damage = Math.max(0, _damage + damage);
    }

    /** For or against the motion, or null while that is open. */
    public Position getPosition() {
        return _position;
    }

    public void setPosition(Position position) {
        _position = position;
    }

    /** How often this side has lobbied on this motion. */
    public int getLobbies() {
        return _lobbies;
    }

    public void lobbied() {
        _lobbies++;
    }

    /** Battle destinies that cards have added on this motion. */
    public int getAddedDestinies() {
        return _addedDestinies;
    }

    public void addDestinyDraw() {
        _addedDestinies++;
    }

    /** The motions this side has won in battle. */
    public int getBattlesWon() {
        return _battlesWon;
    }

    public void wonBattle() {
        _battlesWon++;
    }

    /** The sum of the battle destinies drawn on this motion. */
    public int getDestiny() {
        return _destiny;
    }

    public void addDestiny(int destiny) {
        _destiny += destiny;
    }

    /** What has been added to the total besides; it does not count for attrition. */
    public int getBonus() {
        return _bonus;
    }

    public void addBonus(int bonus) {
        _bonus += bonus;
    }

    /** By how much attrition against this side is lower. */
    public int getShelter() {
        return _shelter;
    }

    public void addShelter(int shelter) {
        _shelter += shelter;
    }

    /** What cards add to the battle damage if this side wins. */
    public int getAddedDamage() {
        return _addedDamage;
    }

    public void addToDamage(int damage) {
        _addedDamage += damage;
    }

    /** If the next battle destiny of this side is this number, it is 0; or null. */
    public Integer getBannedDestiny() {
        return _bannedDestiny;
    }

    public void setBannedDestiny(Integer destiny) {
        _bannedDestiny = destiny;
    }

    /** Attrition still to satisfy. */
    public int getAttrition() {
        return _attrition;
    }

    public void setAttrition(int attrition) {
        _attrition = Math.max(0, attrition);
    }

    /** Battle damage still to satisfy. */
    public int getBattleDamage() {
        return _battleDamage;
    }

    public void setBattleDamage(int damage) {
        _battleDamage = Math.max(0, damage);
    }

    /** A new motion: everybody is home again. */
    void newMotion() {
        _position = null;
        _lobbies = 0;
        _addedDestinies = 0;
        _destiny = 0;
        _bonus = 0;
        _shelter = 0;
        _addedDamage = 0;
        _bannedDestiny = null;
        _attrition = 0;
        _battleDamage = 0;
        _played.clear();
        for (Senator senator : _floor)
            senator.newMotion();
    }

    /** Notes that an Interrupt is played; also one that is canceled has been played. */
    public void plays(PhysicalCard card) {
        if (isUnique(card))
            _played.add(card.getBlueprint().getTitle());
    }

    /**
     * Why uniqueness forbids this card of the side now, or null: "played", a copy of this unique Interrupt has been played on
     * this motion, which is a turn here; "table", a copy of this unique Effect is on the table; "here", this politician is at
     * the Senate.
     */
    public String barredAsUnique(PhysicalCard card) {
        Politician politician = Politician.forBlueprint(card.getBlueprintId(true));
        if (politician != null)
            return find(politician) != null ? "here" : null;
        Tactic tactic = Tactic.forBlueprint(card.getBlueprintId(true));
        if (tactic == null || !isUnique(card))
            return null;
        if (tactic.isInterrupt())
            return _played.contains(card.getBlueprint().getTitle()) ? "played" : null;
        return tactic.stays() && count(tactic) > 0 ? "table" : null;
    }

    private static boolean isUnique(PhysicalCard card) {
        return card.getBlueprint().getUniqueness() == Uniqueness.UNIQUE;
    }

    public void sees(PhysicalCard card) {
        _seen.add(card);
    }

    /** Whether the player knows where this card is. */
    public boolean knows(PhysicalCard card) {
        return _seen.contains(card);
    }

    /** These cards have been shuffled. */
    public void forgets(Collection<PhysicalCard> cards) {
        for (PhysicalCard card : cards)
            _seen.remove(card);
    }
}
