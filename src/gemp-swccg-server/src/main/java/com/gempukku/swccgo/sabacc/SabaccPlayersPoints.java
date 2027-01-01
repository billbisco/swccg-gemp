package com.gempukku.swccgo.sabacc;

import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;

/**
 * The points of two people who play sabacc against each other (swccg-guild/work#1989): both start with the same, and a
 * hand moves points from one to the other, never more than the loser has. No account credits are at stake.
 */
public class SabaccPlayersPoints implements SabaccTableListener {
    public static final int START = 100;
    private final String _host;
    private volatile int _hosts = START;
    private volatile int _guests = START;

    /** @param host the person in the dealer's seat */
    public SabaccPlayersPoints(String host) {
        _host = host;
    }

    @Override
    public int balance(String playerId) {
        return _host.equals(playerId) ? _hosts : _guests;
    }

    @Override
    public synchronized int settle(int handNumber, int bet, SabaccHandResult result, int change) {
        int moved = Math.max(-_guests, Math.min(_hosts, change));
        _hosts -= moved;
        _guests += moved;
        return _guests;
    }

    /** Nobody can bet more than the other can pay. */
    @Override
    public int betCap() {
        return Math.min(_hosts, _guests);
    }
}
