package com.gempukku.swccgo.sabacc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * One sabacc hand against the dealer. Cards are drawn from the two shoes.
 * A perfect sabacc (11 on the first two cards) and a sixth card both end the hand at once.
 * The dealer then draws until the total is more than 7 or the dealer has six cards.
 */
public final class SabaccTable {
    public enum Outcome { PLAYING, PLAYER, DEALER, DRAW }

    private final List<SabaccCard> _playerShoe;
    private final List<SabaccCard> _dealerShoe;
    private final List<SabaccCard> _player = new ArrayList<>();
    private final List<SabaccCard> _dealer = new ArrayList<>();
    private Outcome _outcome = Outcome.PLAYING;
    private boolean _perfect;

    public SabaccTable(List<SabaccCard> playerDeck, List<SabaccCard> dealerDeck, Random random) {
        _playerShoe = new ArrayList<>(playerDeck);
        _dealerShoe = new ArrayList<>(dealerDeck);
        Collections.shuffle(_playerShoe, random);
        Collections.shuffle(_dealerShoe, random);
    }

    /** Null when the bet is allowed. A bet may be the whole balance, which can finish at 0. */
    public static String betProblem(int balance, int bet) {
        if (balance <= 0)
            return "You have no silver left.";
        if (bet < 1)
            return "Bet at least 1 silver.";
        if (bet > balance)
            return "That bet is more silver than you have.";
        return null;
    }

    /** Profit on a win. A perfect sabacc pays 3 to 2. A loss is the bet, negative. A draw is 0. */
    public static int payout(Outcome outcome, boolean perfect, int bet) {
        if (outcome == Outcome.DRAW || outcome == Outcome.PLAYING)
            return 0;
        if (outcome == Outcome.DEALER)
            return -bet;
        return perfect ? (int) Math.round(bet * 1.5) : bet;
    }

    public void deal() {
        _player.clear();
        _dealer.clear();
        _outcome = Outcome.PLAYING;
        _perfect = false;
        take(_player, _playerShoe);
        take(_player, _playerShoe);
        take(_dealer, _dealerShoe);
        take(_dealer, _dealerShoe);
        if (_player.size() == 2 && total(_player) == 11)
            finish();
    }

    public void hit() {
        if (_outcome != Outcome.PLAYING || _player.size() >= 6)
            return;
        take(_player, _playerShoe);
        if (_player.size() >= 6)
            finish();
    }

    public void stand() {
        if (_outcome == Outcome.PLAYING)
            finish();
    }

    public Outcome outcome() { return _outcome; }
    public boolean perfect() { return _perfect; }
    public boolean settled() { return _outcome != Outcome.PLAYING; }
    public List<SabaccCard> playerCards() { return List.copyOf(_player); }
    public List<SabaccCard> dealerCards(boolean reveal) {
        if (reveal || _dealer.isEmpty())
            return List.copyOf(_dealer);
        return List.of(_dealer.get(0));
    }
    public int playerTotal() { return total(_player); }
    public int dealerTotal(boolean reveal) {
        if (!reveal)
            return _dealer.isEmpty() ? 0 : _dealer.get(0).destiny();
        return total(_dealer);
    }

    private void finish() {
        _perfect = _player.size() == 2 && total(_player) == 11;
        while (total(_dealer) <= 7 && _dealer.size() < 6)
            take(_dealer, _dealerShoe);
        int playerDistance = Math.abs(11 - total(_player));
        int dealerDistance = Math.abs(11 - total(_dealer));
        if (playerDistance < dealerDistance || (playerDistance == dealerDistance && _player.size() < _dealer.size()))
            _outcome = Outcome.PLAYER;
        else if (playerDistance == dealerDistance && _player.size() == _dealer.size())
            _outcome = Outcome.DRAW;
        else
            _outcome = Outcome.DEALER;
    }

    private static void take(List<SabaccCard> hand, List<SabaccCard> shoe) {
        if (!shoe.isEmpty())
            hand.add(shoe.remove(shoe.size() - 1));
    }

    private static int total(List<SabaccCard> cards) {
        int sum = 0;
        for (SabaccCard card : cards)
            sum += card.destiny();
        return sum;
    }
}
