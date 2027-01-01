package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Who fights whom in a battle of a game with more than two players (docs/multiplayer-battles.md): the attacker and those
 * who help them on one side, the defenders and those who help them on the other. A battle in a game for two players has
 * none of this: {@link com.gempukku.swccgo.game.state.BattleState#getSides} is null there.
 * <p>
 * The sides do not change once the battle has started; who has left the game is for {@link SeatsInPlay} to say, and who
 * has no cards left in the battle for BattleState.
 */
public final class BattleSides implements Snapshotable<BattleSides> {
    /** The most battle destinies a side draws; there is no limit. */
    public static final int MOST_BATTLE_DESTINY = Integer.MAX_VALUE;

    // In the order they came in: the attacker or the first defender chosen, the others, then who joined
    private final List<String> _attackers = new ArrayList<>();
    private final List<String> _defenders = new ArrayList<>();
    private final List<String> _joined = new ArrayList<>();
    private final List<String> _stayedOut = new ArrayList<>();
    private final List<String> _attackersAsked = new ArrayList<>();
    private final List<String> _defendersAsked = new ArrayList<>();
    private boolean _drawn;
    private boolean _joinedLast;

    /** Needed to generate snapshot. */
    public BattleSides() {
    }

    /** @param defenders the opponents the attacker chose, at least one */
    public BattleSides(String attacker, List<String> defenders) {
        if (defenders.isEmpty() || defenders.contains(attacker))
            throw new IllegalArgumentException(attacker + " cannot battle " + defenders);
        _attackers.add(attacker);
        _defenders.addAll(defenders);
        _attackersAsked.addAll(_attackers);
        _defendersAsked.addAll(_defenders);
    }

    @Override
    public void generateSnapshot(BattleSides snapshot, SnapshotData snapshotData) {
        snapshot._attackers.addAll(_attackers);
        snapshot._defenders.addAll(_defenders);
        snapshot._joined.addAll(_joined);
        snapshot._stayedOut.addAll(_stayedOut);
        snapshot._attackersAsked.addAll(_attackersAsked);
        snapshot._defendersAsked.addAll(_defendersAsked);
        snapshot._drawn = _drawn;
        snapshot._joinedLast = _joinedLast;
    }

    /**
     * A player who was not in the battle helps one side. Who comes in after the order was drawn, with a 'react', is asked
     * last among those of the same kind: a person still before the bots.
     */
    public void join(String playerId, boolean attackersSide) {
        if (isIn(playerId))
            throw new IllegalArgumentException(playerId + " is in the battle already");
        (attackersSide ? _attackers : _defenders).add(playerId);
        (attackersSide ? _attackersAsked : _defendersAsked).add(playerId);
        _joined.add(playerId);
        if (_drawn)
            sort(attackersSide ? _attackersAsked : _defendersAsked);
    }

    /** A player who was asked to join and said no; that is final for this battle, also when a partner joined. */
    public void stayOut(String playerId) {
        _stayedOut.add(playerId);
    }

    public boolean hasStayedOut(String playerId) {
        return _stayedOut.contains(playerId);
    }

    /**
     * Draws the order in which the players of each side are asked; called once, when everybody has joined. People come
     * before bots, whose names say that they are bots ({@link Player#isBot}).
     */
    public void drawOrder(Random random) {
        drawOrder(random, false);
    }

    /**
     * @param joinedLast the attacker and the chosen defenders come before those who joined, also a bot before a person who
     *                   joined it: the rule in free-for-all
     */
    public void drawOrder(Random random, boolean joinedLast) {
        _drawn = true;
        _joinedLast = joinedLast;
        for (List<String> side : Arrays.asList(_attackersAsked, _defendersAsked)) {
            // A side of one draws nothing, so that such battles use the same random numbers as before
            if (side.size() < 2)
                continue;
            Collections.shuffle(side, random);
            sort(side);
        }
    }

    private void sort(List<String> side) {
        // Sorting keeps the drawn order among equals; the last one counts most
        side.sort(Comparator.comparing(Player::isBot));
        if (_joinedLast)
            side.sort(Comparator.comparing(this::hasJoined));
    }

    /** This player's side in the order drawn for being asked. */
    public List<String> getAskingOrder(String playerId) {
        return isAttacking(playerId) ? getAttackersInAskingOrder() : getDefendersInAskingOrder();
    }

    public String getAttacker() {
        return _attackers.get(0);
    }

    /** The attacker first, then who joined. */
    public List<String> getAttackers() {
        return Collections.unmodifiableList(_attackers);
    }

    /** The defenders in the order they were chosen, then who joined. */
    public List<String> getDefenders() {
        return Collections.unmodifiableList(_defenders);
    }

    /** The attacker's side, in the order drawn for being asked. */
    public List<String> getAttackersInAskingOrder() {
        return Collections.unmodifiableList(_attackersAsked);
    }

    /** The defenders' side, in the order drawn for being asked. */
    public List<String> getDefendersInAskingOrder() {
        return Collections.unmodifiableList(_defendersAsked);
    }

    /** Everybody in the battle, the attacker's side first. */
    public List<String> getPlayers() {
        List<String> players = new ArrayList<>(_attackers);
        players.addAll(_defenders);
        return players;
    }

    public boolean isIn(String playerId) {
        return _attackers.contains(playerId) || _defenders.contains(playerId);
    }

    public boolean isAttacking(String playerId) {
        return _attackers.contains(playerId);
    }

    /** Whether this player was not chosen but came in to help one side. */
    public boolean hasJoined(String playerId) {
        return _joined.contains(playerId);
    }

    /** Everybody on this player's side, the player too; empty for somebody who is not in the battle. */
    public List<String> sideOf(String playerId) {
        return _attackers.contains(playerId) ? getAttackers() : _defenders.contains(playerId) ? getDefenders() : Collections.<String>emptyList();
    }

    /** The others on this player's side; empty for somebody who is not in the battle. */
    public List<String> alliesOf(String playerId) {
        List<String> allies = new ArrayList<>(sideOf(playerId));
        allies.remove(playerId);
        return allies;
    }

    /** Everybody on the other side; empty for somebody who is not in the battle. */
    public List<String> enemiesOf(String playerId) {
        return _attackers.contains(playerId) ? getDefenders() : _defenders.contains(playerId) ? getAttackers() : Collections.<String>emptyList();
    }

    public boolean areEnemies(String playerId, String otherPlayerId) {
        return enemiesOf(playerId).contains(otherPlayerId);
    }

    public boolean areAllies(String playerId, String otherPlayerId) {
        return !playerId.equals(otherPlayerId) && sideOf(playerId).contains(otherPlayerId);
    }

    /** The one player who stands for this player's side where a value belongs to the side; anybody else stands for themselves. */
    public String getSideKey(String playerId) {
        List<String> side = sideOf(playerId);
        return side.isEmpty() ? playerId : side.get(0);
    }
}
