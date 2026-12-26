package com.gempukku.swccgo.logic.senate;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** One side of a debate: its leader, its delegates on the floor and how it stands. */
public final class Delegation {
    private final String _seat;
    private final String _id;
    private final Side _side;
    private final Politician _leader;
    private final LeaderAbility _ability;
    private final boolean _ai;

    private volatile List<Delegate> _floor = List.of();
    private volatile List<Motion> _laws = List.of();
    private volatile int _carried;
    private volatile int _votes;
    private volatile int _speeches;
    private volatile int _nextBonus;
    private volatile int _nextRancor;
    private volatile boolean _hovercam;
    private volatile boolean _hushed;
    private volatile boolean _abilityUsed;
    private volatile boolean _appealUsed;
    private volatile boolean _deflected;
    /** Cards of this deck the player has seen; the deck is not shuffled after the start. */
    private final Set<PhysicalCard> _seen = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    /**
     * @param seat    who plays
     * @param id      "amidala", "lottdod" ...
     * @param side    the side of the Force
     * @param leader  the leader, on the floor from the start
     * @param ability what the leader does for the side
     * @param ai      whether the computer plays
     */
    public Delegation(String seat, String id, Side side, Politician leader, LeaderAbility ability, boolean ai) {
        _seat = seat;
        _id = id;
        _side = side;
        _leader = leader;
        _ability = ability;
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

    public LeaderAbility getAbility() {
        return _ability;
    }

    public boolean has(LeaderAbility ability) {
        return _ability == ability;
    }

    public boolean isAi() {
        return _ai;
    }

    /** The delegates on the floor, the leader first. */
    public List<Delegate> getFloor() {
        return _floor;
    }

    public void join(Delegate delegate) {
        List<Delegate> floor = new ArrayList<>(_floor);
        floor.add(delegate);
        _floor = List.copyOf(floor);
    }

    public void leave(Delegate delegate) {
        List<Delegate> floor = new ArrayList<>(_floor);
        floor.remove(delegate);
        _floor = List.copyOf(floor);
    }

    /** The delegate with this card id, or null. */
    public Delegate getDelegate(int cardId) {
        for (Delegate delegate : _floor)
            if (delegate.getCard().getCardId() == cardId)
                return delegate;
        return null;
    }

    public Delegate getLeaderOnFloor() {
        return _floor.isEmpty() ? null : _floor.get(0);
    }

    public boolean hasOnFloor(Politician politician) {
        for (Delegate delegate : _floor)
            if (delegate.getPolitician() == politician)
                return true;
        return false;
    }

    /** The motions this side has carried that still are law. */
    public List<Motion> getLaws() {
        return _laws;
    }

    public int count(Law law) {
        int count = 0;
        for (Motion motion : _laws)
            if (motion.getLaw() == law)
                count++;
        return count;
    }

    public void addLaw(Motion motion) {
        List<Motion> laws = new ArrayList<>(_laws);
        laws.add(motion);
        _laws = List.copyOf(laws);
    }

    public void removeLaw(Motion motion) {
        List<Motion> laws = new ArrayList<>(_laws);
        laws.remove(motion);
        _laws = List.copyOf(laws);
    }

    /** How many motions have gone this side's way. */
    public int getWins() {
        return _carried;
    }

    public void win() {
        _carried++;
    }

    /** The votes on the motion on the floor. */
    public int getVotes() {
        return _votes;
    }

    public void setVotes(int votes) {
        _votes = Math.max(0, votes);
    }

    /** How often this side has spoken on the motion on the floor. */
    public int getSpeeches() {
        return _speeches;
    }

    public void spoke() {
        _speeches++;
    }

    /** What is added to the next speech; less than 0 when it is worth less. */
    public int getNextBonus() {
        return _nextBonus;
    }

    public void addNextBonus(int bonus) {
        _nextBonus += bonus;
    }

    /** By how much the next speech raises the rancor besides. */
    public int getNextRancor() {
        return _nextRancor;
    }

    public void addNextRancor(int rancor) {
        _nextRancor += rancor;
    }

    public void clearNext() {
        _nextBonus = 0;
        _nextRancor = 0;
    }

    public boolean hasHovercam() {
        return _hovercam;
    }

    public void setHovercam() {
        _hovercam = true;
    }

    /** Whether this side may not thunder on this motion. */
    public boolean isHushed() {
        return _hushed;
    }

    public void setHushed() {
        _hushed = true;
    }

    /** Whether the leader's ability was used on this motion. */
    public boolean isAbilityUsed() {
        return _abilityUsed;
    }

    public void setAbilityUsed() {
        _abilityUsed = true;
    }

    public boolean isAppealUsed() {
        return _appealUsed;
    }

    public void setAppealUsed() {
        _appealUsed = true;
    }

    /** Whether the leader has blamed somebody else in this match. */
    public boolean hasDeflected() {
        return _deflected;
    }

    public void setDeflected() {
        _deflected = true;
    }

    /** A new motion: everybody may speak again. */
    void newMotion() {
        _votes = 0;
        _speeches = 0;
        clearNext();
        _hovercam = false;
        _hushed = false;
        _abilityUsed = false;
        _appealUsed = false;
        for (Delegate delegate : _floor) {
            delegate.setSpoken(false);
            delegate.setShamed(false);
        }
    }

    public void sees(PhysicalCard card) {
        _seen.add(card);
    }

    /** Whether the player knows where this card is in the own deck. */
    public boolean knows(PhysicalCard card) {
        return _seen.contains(card);
    }
}
