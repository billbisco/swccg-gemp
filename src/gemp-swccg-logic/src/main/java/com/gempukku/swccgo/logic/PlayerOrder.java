package com.gempukku.swccgo.logic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * A class to represent a player order.
 */
public class PlayerOrder {
    private List<String> _turnOrder;
    private List<String> _players;

    /**
     * Creates a player order with the specified order.
     * @param turnOrder the order
     */
    public PlayerOrder(List<String> turnOrder) {
        this(turnOrder, Collections.<String>emptySet());
    }

    /**
     * Creates a player order without the players who left the game.
     * @param turnOrder the order everyone sat down in
     * @param out the players who are out
     */
    public PlayerOrder(List<String> turnOrder, Collection<String> out) {
        _turnOrder = turnOrder;
        _players = new ArrayList<String>(turnOrder);
        _players.removeAll(out);
    }

    /**
     * Gets the players in order.
     * @return the players
     */
    public List<String> getAllPlayers() {
        return Collections.unmodifiableList(_players);
    }

    /**
     * Gets a play order starting with the specified player.
     * @param startingPlayerId the first player in the order; when that player is out, the next one starts
     * @param looped true if the play order repeats, otherwise false
     * @return the play order
     */
    public PlayOrder getPlayOrder(String startingPlayerId, boolean looped) {
        int start = Math.max(0, _turnOrder.indexOf(startingPlayerId));
        List<String> playOrder = new ArrayList<String>();
        for (int step = 0; step < _turnOrder.size(); step++) {
            String player = _turnOrder.get((start + step) % _turnOrder.size());
            if (_players.contains(player))
                playOrder.add(player);
        }
        return new PlayOrder(playOrder, looped);
    }

    /** The next player in order after this one. */
    public String getPlayerAfter(String playerId) {
        return neighbor(playerId, 1);
    }

    /** The player in order before this one. */
    public String getPlayerBefore(String playerId) {
        return neighbor(playerId, -1);
    }

    private String neighbor(String playerId, int step) {
        int index = _turnOrder.indexOf(playerId);
        do {
            index = Math.floorMod(index + step, _turnOrder.size());
        } while (!_players.contains(_turnOrder.get(index)));
        return _turnOrder.get(index);
    }
}
