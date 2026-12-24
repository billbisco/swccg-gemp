package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.logic.timing.SnapshotData;
import com.gempukku.swccgo.logic.timing.Snapshotable;

import java.util.ArrayList;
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
    // In the order they came in: the attacker or the first defender chosen, the others, then who joined
    private final List<String> _attackers = new ArrayList<>();
    private final List<String> _defenders = new ArrayList<>();
    private final List<String> _joined = new ArrayList<>();
    private final List<String> _attackersAsked = new ArrayList<>();
    private final List<String> _defendersAsked = new ArrayList<>();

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
        snapshot._attackersAsked.addAll(_attackersAsked);
        snapshot._defendersAsked.addAll(_defendersAsked);
    }

    /** A player at the location who was not in the battle helps one side. */
    public void join(String playerId, boolean attackersSide) {
        if (isIn(playerId))
            throw new IllegalArgumentException(playerId + " is in the battle already");
        (attackersSide ? _attackers : _defenders).add(playerId);
        (attackersSide ? _attackersAsked : _defendersAsked).add(playerId);
        _joined.add(playerId);
    }

    /**
     * Draws the order in which the players of each side are asked; called once, when everybody has joined. People come
     * before bots, whose names say that they are bots ({@link Player#isBot}).
     */
    public void drawOrder(Random random) {
        // A side of one draws nothing, so that such battles use the same random numbers as before
        if (_attackersAsked.size() > 1)
            draw(_attackersAsked, random);
        if (_defendersAsked.size() > 1)
            draw(_defendersAsked, random);
    }

    private static void draw(List<String> side, Random random) {
        Collections.shuffle(side, random);
        // Keeps the drawn order among people and among bots
        side.sort(Comparator.comparing(Player::isBot));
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

    /**
     * What each player of a side has to take of a whole: evenly in whole numbers, and what does not divide, a fraction
     * too, goes to the first ones.
     * @param players the players to share it, the most power first
     */
    public static float getShare(float whole, List<String> players, String playerId) {
        int place = players.indexOf(playerId);
        if (place < 0 || whole <= 0)
            return 0;
        int full = (int) Math.floor(whole);
        float share = full / players.size() + (place < full % players.size() ? 1 : 0);
        return place == 0 ? share + (whole - full) : share;
    }
}
