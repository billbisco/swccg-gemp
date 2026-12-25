package com.gempukku.swccgo.logic.stakes;

import com.gempukku.swccgo.logic.timing.GameResultListener;

import java.util.Map;

/**
 * What one player has at stake in a game against the computer that is played for credits: one bet, placed before the
 * game begins and settled once when it is over.
 *
 * <p>Winning pays the bet times {@link #getPays()}; losing, leaving or running out of time costs the bet. A canceled game
 * costs nothing. The bet stays with the player until then, so a game that is cut off costs nothing either; in return a
 * bet counts only as far as the player still has the credits when it is settled.</p>
 */
public class Stakes implements GameResultListener {
    public static final int MAXIMUM_BET = 100;
    /** What the house keeps of a bet at the true odds. */
    public static final double HOUSE_SHARE = 0.04;

    /** Where the credits are. */
    public interface Purse {
        int balance();

        /** Adds credits (or takes them, when negative). */
        void change(int amount);
    }

    private final String _player;
    private final double _pays;
    private final Purse _purse;
    private volatile int _bet;
    private volatile Integer _change;

    /**
     * @param player the player who bets
     * @param pays   what a win pays for each credit bet
     * @param purse  the player's credits
     */
    public Stakes(String player, double pays, Purse purse) {
        _player = player;
        _pays = pays;
        _purse = purse;
    }

    /** What a win should pay for each credit bet when the player wins this share of the games. */
    public static double paysFor(double chanceToWin) {
        double chance = Math.max(0.1, Math.min(0.9, chanceToWin));
        return Math.round((1 - HOUSE_SHARE) * (1 - chance) / chance * 100) / 100.0;
    }

    public String getPlayer() {
        return _player;
    }

    public double getPays() {
        return _pays;
    }

    /** What winning with this bet pays, in whole credits. */
    public int winnings(int bet) {
        return bet <= 0 ? 0 : Math.max(1, (int) Math.round(bet * _pays));
    }

    public int getBalance() {
        return Math.max(0, _purse.balance());
    }

    /** The largest bet the player can place now; 0 without credits. */
    public int getMaximumBet() {
        return Math.min(MAXIMUM_BET, getBalance());
    }

    public int getBet() {
        return _bet;
    }

    public void setBet(int bet) {
        if (bet < 0 || bet > MAXIMUM_BET)
            throw new IllegalArgumentException("Bet from 1 to " + MAXIMUM_BET);
        _bet = bet;
    }

    /** What the player won (or lost, when negative); null until the game is over. */
    public Integer getChange() {
        return _change;
    }

    @Override
    public synchronized void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
        if (_change != null)
            return;
        int bet = Math.min(_bet, getBalance());
        int change = _player.equals(winnerPlayerId) ? winnings(bet) : -bet;
        if (change != 0)
            _purse.change(change);
        _change = change;
    }

    @Override
    public synchronized void gameCancelled() {
        if (_change == null)
            _change = 0;
    }
}
