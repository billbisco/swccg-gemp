package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Who is asked next in the weapons segment of a battle with several players on a side (docs/multiplayer-battles.md).
 * <p>
 * The sides take turns; one turn of a side is a go. In a go the side's players are asked one after another, in the side's
 * order. Everybody may do at most one action in it. Whoever passed is asked again when somebody of the side acts after
 * that pass. The go is over when everybody acted, or passed since the side's last action. The segment is over when both
 * sides, one after the other, had a go without an action, or when a side has nobody left.
 * <p>
 * With one player on each side this is the order of a game for two: an action or a pass hands over to the other player, and
 * two passes in a row end the segment.
 */
public final class SideTurns implements Snapshotable<SideTurns>, Serializable {
    private static final long serialVersionUID = 1L;

    private final List<List<String>> _sides = new ArrayList<>(Arrays.asList(new ArrayList<>(), new ArrayList<>()));
    private int _side;
    /** Who is being asked; null between an answer and the next question. */
    private String _asked;
    /** The last player asked in this go: the search for the next one starts after them. */
    private String _last;
    /** After the last player asked left: who came after them, to go on with. Otherwise null. */
    private String _goOnWith;
    private final Set<String> _acted = new HashSet<>();
    private final Set<String> _passed = new HashSet<>();
    private int _goesWithoutAction;
    /** Takes the first two actions of the segment; null when nobody does or both are over. */
    private String _firstTwo;

    /** Needed to generate snapshot. */
    public SideTurns() {
    }

    /**
     * @param first the side that begins, in its order
     * @param second the other side, in its order
     */
    public SideTurns(Collection<String> first, Collection<String> second) {
        _sides.get(0).addAll(first);
        _sides.get(1).addAll(second);
        Set<String> all = new HashSet<>(first);
        all.addAll(second);
        if (first.isEmpty() || second.isEmpty() || all.size() != first.size() + second.size())
            throw new IllegalArgumentException("Two sides with different players are needed: " + first + " against " + second);
    }

    @Override
    public void generateSnapshot(SideTurns snapshot, SnapshotData snapshotData) {
        copyTo(snapshot);
    }

    /** The same state, independent of this one. */
    public SideTurns copy() {
        SideTurns copy = new SideTurns();
        copyTo(copy);
        return copy;
    }

    private void copyTo(SideTurns copy) {
        for (int side = 0; side < 2; side++)
            copy._sides.get(side).addAll(_sides.get(side));
        copy._side = _side;
        copy._asked = _asked;
        copy._last = _last;
        copy._goOnWith = _goOnWith;
        copy._acted.addAll(_acted);
        copy._passed.addAll(_passed);
        copy._goesWithoutAction = _goesWithoutAction;
        copy._firstTwo = _firstTwo;
    }

    /**
     * A card says that this player takes the first action: their side begins, and they are asked first in it. Only before
     * anybody was asked.
     */
    public void takesFirstAction(String player) {
        if (_asked != null || _last != null)
            throw new IllegalStateException("The segment has begun");
        _side = sideOf(player);
        List<String> side = _sides.get(_side);
        side.remove(player);
        side.add(0, player);
    }

    /** A card says that this player takes the first two actions. Their first one counts as a go of its own. */
    public void takesFirstTwoActions(String player) {
        takesFirstAction(player);
        _firstTwo = player;
    }

    /** Who has to choose an action or pass now, or null when the segment is over. The same player until they answered. */
    public String next() {
        while (_asked == null && !isOver()) {
            _asked = nextInGo();
            if (_asked == null)
                endGo();
        }
        return isOver() ? null : _asked;
    }

    /** The player who was asked did an action. */
    public void acted() {
        answered();
        _acted.add(_last);
        _passed.clear();
        endFirstOfTwo();
    }

    /** The player who was asked passed. */
    public void passed() {
        answered();
        _passed.add(_last);
        endFirstOfTwo();
    }

    /** What the player began came to nothing, or the game went back: they are asked again. Nothing else changes. */
    public void askAgain() {
        if (_asked == null)
            throw new IllegalStateException("Nobody was asked");
    }

    /**
     * Who is in the battle now. A player who is not in it any more is not asked again; somebody new is asked last in their
     * side. The order of the others stays.
     */
    public void update(Collection<String> oneSide, Collection<String> otherSide) {
        // The callers' sides may come in either order: match them by the players already known
        boolean swapped = common(_sides.get(0), otherSide) + common(_sides.get(1), oneSide)
                > common(_sides.get(0), oneSide) + common(_sides.get(1), otherSide);
        List<Collection<String>> now = swapped ? Arrays.asList(otherSide, oneSide) : Arrays.asList(oneSide, otherSide);
        for (int side = 0; side < 2; side++) {
            for (String player : new ArrayList<>(_sides.get(side)))
                if (!now.get(side).contains(player))
                    leaves(player);
        }
        for (int side = 0; side < 2; side++)
            for (String player : now.get(side))
                if (!_sides.get(side).contains(player))
                    _sides.get(side).add(player);
    }

    /** The player left the battle or the game. */
    public void leaves(String player) {
        for (List<String> side : _sides) {
            int index = side.indexOf(player);
            if (index < 0)
                continue;
            side.remove(index);
            if (player.equals(_goOnWith) || _goOnWith == null && (player.equals(_asked) || player.equals(_last) && _asked == null))
                _goOnWith = side.isEmpty() ? null : side.get(index % side.size());
        }
        _acted.remove(player);
        _passed.remove(player);
        if (player.equals(_asked))
            _asked = null;
        if (player.equals(_firstTwo))
            _firstTwo = null;
    }

    /** Who of the side has done an action in this go. */
    public Set<String> getActed() {
        return new HashSet<>(_acted);
    }

    /** Who of the side has passed since its last action in this go. */
    public Set<String> getPassed() {
        return new HashSet<>(_passed);
    }

    public boolean isFinished() {
        return next() == null;
    }

    private boolean isOver() {
        return _asked == null && _goesWithoutAction >= 2 || _sides.get(0).isEmpty() || _sides.get(1).isEmpty();
    }

    /** The players of the side whose go it is, in its order. */
    public List<String> getSideNow() {
        return new ArrayList<>(_sides.get(_side));
    }

    /**
     * In which order the players are asked for responses to what a player did in the battle: the other side in its order,
     * then the player's own side in its order, beginning after the player, who comes last. Others at the table follow.
     * @param playerFirst a card gives the player the first response: then that side comes first, beginning with the player
     */
    public static List<String> responseOrder(List<String> attackers, List<String> defenders, String player, boolean playerFirst, Collection<String> everybody) {
        List<String> own = attackers.contains(player) ? attackers : defenders, other = own == attackers ? defenders : attackers;
        Set<String> order = new LinkedHashSet<>(playerFirst ? Collections.<String>emptyList() : other);
        int first = own.indexOf(player) + (playerFirst ? 0 : 1);
        for (int step = 0; step < own.size(); step++)
            order.add(own.get(Math.floorMod(first + step, own.size())));
        order.addAll(other);
        order.addAll(everybody);
        order.retainAll(new HashSet<>(everybody));
        return new ArrayList<>(order);
    }

    private String nextInGo() {
        List<String> side = _sides.get(_side);
        int last = _goOnWith != null && side.contains(_goOnWith) ? side.indexOf(_goOnWith) - 1 : side.indexOf(_last);
        for (int step = 1; step <= side.size(); step++) {
            String player = side.get(Math.floorMod(last + step, side.size()));
            if (!_acted.contains(player) && !_passed.contains(player))
                return player;
        }
        return null;
    }

    private void answered() {
        if (_asked == null)
            throw new IllegalStateException("Nobody was asked");
        _last = _asked;
        _asked = _goOnWith = null;
    }

    private void endGo() {
        _goesWithoutAction = _acted.isEmpty() ? _goesWithoutAction + 1 : 0;
        _acted.clear();
        _passed.clear();
        _side = 1 - _side;
        _goOnWith = null;
    }

    /** After the first of two actions the same player is asked once more, before anybody else. */
    private void endFirstOfTwo() {
        if (_firstTwo == null)
            return;
        String player = _firstTwo;
        _firstTwo = null;
        boolean passed = _acted.isEmpty();
        endGo();
        _side = 1 - _side;
        // One against one a pass counts, as in a game for two. With more players the others had no say yet, so it does not
        if (passed && _sides.get(0).size() + _sides.get(1).size() > 2)
            _goesWithoutAction = 0;
        _asked = player;
    }

    private int sideOf(String player) {
        for (int side = 0; side < 2; side++)
            if (_sides.get(side).contains(player))
                return side;
        throw new IllegalArgumentException(player + " is not in the battle");
    }

    private static int common(Collection<String> some, Collection<String> others) {
        int common = 0;
        for (String player : some)
            if (others.contains(player))
                common++;
        return common;
    }

    @Override
    public String toString() {
        return _sides.get(0) + " against " + _sides.get(1) + ", go of side " + (_side + 1) + ", asked " + _asked + ", acted " + _acted
                + ", passed " + _passed + ", goes without action " + _goesWithoutAction;
    }
}
