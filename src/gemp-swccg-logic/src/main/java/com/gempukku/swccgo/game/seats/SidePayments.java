package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Who is asked next to forfeit a card or lose Force in the damage segment of a battle with several players on a side
 * (docs/multiplayer-battles.md). Attrition and battle damage are one total for the side.
 * <p>
 * The sides take turns; one turn of a side is a go and ends after ONE payment. In a go the players are asked in the side's
 * order, which {@link Order} says. A player may pass to a teammate after them who can pay; the last one who can must. When a side has nothing to
 * pay, or nobody who can or wants to, it is finished, and the other side goes on alone until it is finished too.
 * <p>
 * With one player on each side this is the order of a game for two. {@link SideTurns} does the same for the weapons segment,
 * where everybody may act once in a go.
 */
public final class SidePayments implements Snapshotable<SidePayments>, Serializable {
    private static final long serialVersionUID = 1L;

    /** What a player can do about what their side owes now. */
    public enum Owes {
        /** Nothing is due, or the player has nothing to pay it with, or is out. Not asked. */
        NOTHING,
        /** Something is due that may be ignored (attrition with only immune cards): may pay, may always pass. */
        MAY,
        /** Has to pay unless a teammate after them has to. */
        MUST
    }

    /** Who of a side has the first choice in each go. In the first go it is always the order drawn when the battle started. */
    public enum Order {
        /** Whoever paid last comes first the next time: they can pass, so the others pay in turn. */
        LAST_PAYER_FIRST,
        /** The drawn order for the whole battle: the first can always pass, and the last pays until nothing is left. */
        FIXED,
        /** Whoever paid most in this battle comes first, so whoever paid least has to pay in the end. Equal: who paid last. */
        MOST_PAID_FIRST;

        public static final Order DEFAULT = MOST_PAID_FIRST;
    }

    /** Looked at anew for each question, because every payment changes it. */
    public interface Debt {
        Owes of(String player);
    }

    private final List<List<String>> _sides = new ArrayList<>(Arrays.asList(new ArrayList<>(), new ArrayList<>()));
    private Order _order = Order.DEFAULT;
    /** What each player paid in this battle: forfeit value and Force lost. */
    private final Map<String, Float> _paid = new HashMap<>();
    private int _side;
    /** Who is being asked; null between an answer and the next question. */
    private String _asked;
    private final Set<String> _passed = new HashSet<>();
    private boolean _otherSideFinished;
    private boolean _finished;

    /** Needed to generate snapshot. */
    public SidePayments() {
    }

    /**
     * @param first the side that pays first (the attacker's), in its order
     * @param second the other side, in its order
     */
    public SidePayments(Collection<String> first, Collection<String> second) {
        this(first, second, Order.DEFAULT);
    }

    /** @param order who of a side has the first choice after somebody paid */
    public SidePayments(Collection<String> first, Collection<String> second, Order order) {
        Set<String> all = new HashSet<>(first);
        all.addAll(second);
        if (first.isEmpty() || second.isEmpty() || all.size() != first.size() + second.size())
            throw new IllegalArgumentException("Two sides with different players are needed: " + first + " against " + second);
        _sides.get(0).addAll(first);
        _sides.get(1).addAll(second);
        _order = order;
    }

    @Override
    public void generateSnapshot(SidePayments snapshot, SnapshotData snapshotData) {
        for (int side = 0; side < 2; side++)
            snapshot._sides.get(side).addAll(_sides.get(side));
        snapshot._order = _order;
        snapshot._paid.putAll(_paid);
        snapshot._side = _side;
        snapshot._asked = _asked;
        snapshot._passed.addAll(_passed);
        snapshot._otherSideFinished = _otherSideFinished;
        snapshot._finished = _finished;
    }

    /**
     * Who has to choose now, or null when the segment is over. The same player until they answered, unless they cannot pay
     * any more (a response to being asked changed something).
     */
    public String next(Debt debt) {
        if (_asked != null && debt.of(_asked) == Owes.NOTHING)
            _asked = null;
        while (_asked == null && !_finished) {
            _asked = nextInGo(debt);
            if (_asked == null) {
                _finished = _otherSideFinished;
                _otherSideFinished = true;
                otherSide();
            }
        }
        return _asked;
    }

    /** Who of the side has passed since it was last asked to pay. */
    public Set<String> getPassed() {
        return new HashSet<>(_passed);
    }

    /** Whether the player who is asked may pass. */
    public boolean mayPass(Debt debt) {
        return debt.of(asked()) == Owes.MAY || !getPassTo(debt).isEmpty();
    }

    /** The teammates after the player who is asked who have to pay when the player passes; empty when there is nobody. */
    public List<String> getPassTo(Debt debt) {
        List<String> side = _sides.get(_side), after = new ArrayList<>();
        for (String player : side.subList(side.indexOf(asked()) + 1, side.size()))
            if (!_passed.contains(player) && debt.of(player) == Owes.MUST)
                after.add(player);
        return after;
    }

    /**
     * The player who was asked forfeited a card or lost Force, or another card did it for them: the other side is next.
     * @param amount the forfeit value or the Force lost; 0 when nothing was paid with
     */
    public void paid(float amount) {
        List<String> side = _sides.get(_side);
        String player = asked();
        _paid.merge(player, Math.max(0, amount), Float::sum);
        if (_order != Order.FIXED) {
            side.remove(player);
            side.add(0, player);
        }
        if (_order == Order.MOST_PAID_FIRST)
            side.sort(Comparator.comparing((String each) -> _paid.getOrDefault(each, 0f)).reversed());
        _asked = null;
        if (_otherSideFinished)
            _passed.clear();
        else
            otherSide();
    }

    /** The player who was asked passed. */
    public void passed() {
        _passed.add(asked());
        _asked = null;
    }

    private String nextInGo(Debt debt) {
        String must = null, may = null;
        for (String player : _sides.get(_side)) {
            Owes owes = debt.of(player);
            boolean passed = _passed.contains(player);
            if (owes == Owes.MUST && !passed)
                return player;
            if (owes == Owes.MUST)
                must = player;
            else if (owes == Owes.MAY && !passed && may == null)
                may = player;
        }
        // Who may ignore it is asked only when nobody of the side has to pay
        if (must == null)
            return may;
        // Everybody after them lost what they could have paid with: whoever passed last has to do it after all
        _passed.remove(must);
        return must;
    }

    private void otherSide() {
        _side = 1 - _side;
        _passed.clear();
    }

    private String asked() {
        if (_asked == null)
            throw new IllegalStateException("Nobody was asked");
        return _asked;
    }

    @Override
    public String toString() {
        return _sides.get(0) + " against " + _sides.get(1) + ", go of side " + (_side + 1) + ", asked " + _asked + ", passed " + _passed
                + (_finished ? ", finished" : _otherSideFinished ? ", other side finished" : "");
    }
}
