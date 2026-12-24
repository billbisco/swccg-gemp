package com.gempukku.swccgo.logic.timing.results;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.logic.timing.EffectResult;

/**
 * The effect result that is emitted when the winner and loser of a battle are determined.
 */
public class BattleResultDeterminedResult extends EffectResult {
    private String _winner;
    private String _loser;
    private PhysicalCard _location;
    private BattleSides _sides;

    /**
     * Creates an effect result that is emitted when the winner and loser of a battle are determined.
     * @param winner the winner, or null if battle is a tie
     * @param loser the loser, or null if battle is a tie
     * @param location the battle location
     * @param sides who fought whom in a game with more than two players, otherwise null
     */
    public BattleResultDeterminedResult(String winner, String loser, PhysicalCard location, BattleSides sides) {
        super(Type.BATTLE_RESULT_DETERMINED, null);
        _winner = winner;
        _loser = loser;
        _location = location;
        _sides = sides;
    }

    /**
     * Gets the winning player.
     * @return the winning player, or null if battle is a tie
     */
    public String getWinner() {
        return _winner;
    }

    /**
     * Gets the losing player.
     * @return the losing player, or null if battle is a tie
     */
    public String getLoser() {
        return _loser;
    }

    /** Everybody on the winning side won. */
    public boolean isWinner(String playerId) {
        return isOnSideOf(_winner, playerId);
    }

    /** Everybody on the losing side lost. */
    public boolean isLoser(String playerId) {
        return isOnSideOf(_loser, playerId);
    }

    private boolean isOnSideOf(String player, String playerId) {
        return player != null && (player.equals(playerId) || _sides != null && _sides.areAllies(player, playerId));
    }

    /**
     * Gets the battle location.
     * @return the battle location
     */
    public PhysicalCard getLocation() {
        return _location;
    }

    /**
     * Gets the text to show to describe the effect result.
     * @param game the game
     * @return the text
     */
    @Override
    public String getText(SwccgGame game) {
        return "Battle winner and loser determined";
    }
}
