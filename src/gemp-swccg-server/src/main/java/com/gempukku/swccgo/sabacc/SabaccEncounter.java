package com.gempukku.swccgo.sabacc;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.sabacc.SabaccHandResult;
import com.gempukku.swccgo.logic.sabacc.SabaccTable;
import com.gempukku.swccgo.logic.sabacc.SabaccTableListener;

import java.util.function.Consumer;

/**
 * The campaign hook of sabacc (swccg-guild/work#89 R8, for #98 "Sabacc enemies"): an enemy challenges the player to
 * sabacc for the Stake instead of a game of SWCCG.
 *
 * <p>An encounter is a sabacc table against one of the house's dealers (the enemy's table, side and deck), played
 * for each side's Stake card rather than money: there is no betting, draws are dealt again, and the table closes after
 * the first hand someone wins. The result goes to the callback once, with both Stake cards, so the campaign applies
 * its Stake rules exactly as after a duel (#93).</p>
 *
 * <p>Use {@code HallServer.createSabaccEncounter(...)} to open one for a player; {@link #table} builds the table
 * itself (tests use it directly).</p>
 */
public final class SabaccEncounter {
    /** How an encounter ended. */
    public record Result(String gameId, String player, String dealerId, boolean playerWon, int handsPlayed,
                         String playersStake, String enemysStake, SabaccHandResult deciding) {
    }

    private SabaccEncounter() {
    }

    /**
     * A table for one encounter.
     * @param dealer        the enemy's dealer (table, side, deck)
     * @param dealerSeat    the dealer's player id at the table
     * @param player        the campaign player
     * @param playersStake  the blueprint id of the player's Stake card
     * @param enemysStake   the blueprint id of the enemy's Stake card
     * @param gameId        the game's id, passed back in the result (may be null in tests)
     * @param onResult      told once, when a hand has been won
     * @return the table, ready to give to the game
     */
    public static SabaccTable table(SabaccDealers.Dealer dealer, String dealerSeat, String player, String playersStake,
                                    String enemysStake, java.util.function.Supplier<String> gameId, Consumer<Result> onResult) {
        Listener listener = new Listener(dealer, player, playersStake, enemysStake, gameId, onResult);
        SabaccTable table = new SabaccTable(dealerSeat, dealer.getVariant(), true, 1, listener, 0)
                .withDealerCharacter(dealer.getName())
                .withLair(dealer.getLair())
                .withFixedBet(1)
                .withPlayUntilDecided(true);
        listener._table = table;
        return table;
    }

    /** Keeps no money: the Stake cards are what is at stake. Reports the deciding hand. */
    private static final class Listener implements SabaccTableListener {
        private final SabaccDealers.Dealer _dealer;
        private final String _player;
        private final String _playersStake;
        private final String _enemysStake;
        private final java.util.function.Supplier<String> _gameId;
        private final Consumer<Result> _onResult;
        private SabaccTable _table;
        private SabaccHandResult _deciding;
        private int _hands;
        private boolean _reported;

        Listener(SabaccDealers.Dealer dealer, String player, String playersStake, String enemysStake,
                 java.util.function.Supplier<String> gameId, Consumer<Result> onResult) {
            _dealer = dealer;
            _player = player;
            _playersStake = playersStake;
            _enemysStake = enemysStake;
            _gameId = gameId;
            _onResult = onResult;
        }

        @Override
        public int balance(String punterId) {
            return 1;
        }

        @Override
        public int settle(int handNumber, int bet, SabaccHandResult result, int change) {
            _hands = handNumber;
            if (!result.isDraw())
                _deciding = result;
            return 1;
        }

        @Override
        public String currency() {
            return "Stake";
        }

        @Override
        public void onTableEvent(SwccgGame game, String event, SabaccHandResult result) {
            if (!"close".equals(event) || _reported)
                return;
            _reported = true;
            boolean playerWon = _deciding != null && _player.equals(_deciding.winner());
            if (_onResult != null)
                _onResult.accept(new Result(_gameId != null ? _gameId.get() : null, _player, _dealer.getId(), playerWon,
                        _hands, _playersStake, _enemysStake, _deciding));
        }
    }
}
