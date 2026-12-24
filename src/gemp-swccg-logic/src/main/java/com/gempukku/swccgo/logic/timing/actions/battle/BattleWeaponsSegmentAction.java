package com.gempukku.swccgo.logic.timing.actions.battle;

import java.util.List;
import java.util.ArrayList;

import com.gempukku.swccgo.game.seats.SideTurns;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.PlayOrder;
import com.gempukku.swccgo.logic.actions.SystemQueueAction;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.SnapshotData;

/**
 * An action that carries out the weapon segment of a battle.
 */
public class BattleWeaponsSegmentAction extends SystemQueueAction {
    private PlayOrder _playOrder;
    private int _consecutivePasses;
    private boolean _firstAction = true;
    /** Who is asked next with more than two players (docs/multiplayer-battles.md); null in a game for two. */
    private SideTurns _sideTurns;

    /**
     * Needed to generate snapshot.
     */
    public BattleWeaponsSegmentAction() {
    }

    @Override
    public void generateSnapshot(Action selfSnapshot, SnapshotData snapshotData) {
        super.generateSnapshot(selfSnapshot, snapshotData);
        BattleWeaponsSegmentAction snapshot = (BattleWeaponsSegmentAction) selfSnapshot;

        snapshot._playOrder = snapshotData.getDataForSnapshot(_playOrder);
        snapshot._consecutivePasses = _consecutivePasses;
        snapshot._firstAction = _firstAction;
        snapshot._sideTurns = snapshotData.getDataForSnapshot(_sideTurns);
    }

    /**
     * Creates an action that carries out the weapon segment of a battle.
     * @param game the game
     */
    public BattleWeaponsSegmentAction(SwccgGame game) {
        String first = game.getModifiersQuerying().getPlayerToTakeFirstBattleWeaponsSegmentAction(game.getGameState());
        BattleSides sides = game.getGameState().getBattleState().getSides();
        if (sides == null)
            _playOrder = game.getGameState().getPlayerOrder().getPlayOrder(first, true);
        else {
            _sideTurns = new SideTurns(sides.getAttackersInAskingOrder(), sides.getDefendersInAskingOrder());
            updateSides(game);
            if (isInBattle(game, first)) {
                if (game.getGameState().getBattleState().isTakingFirstTwoWeaponsSegmentActions(first))
                    _sideTurns.takesFirstTwoActions(first);
                else if (!first.equals(sides.getAttacker()))
                    _sideTurns.takesFirstAction(first);
            }
        }
        appendEffect(
                new BattleCheckIfWeaponsSegmentFinishedEffect(this));
    }

    /** More than two players: whoever has no card in the battle any more, or is out of the game, is not asked. */
    void updateSides(SwccgGame game) {
        BattleSides sides = game.getGameState().getBattleState().getSides();
        List<String> attackers = new ArrayList<String>(sides.getAttackersInAskingOrder()), defenders = new ArrayList<String>(sides.getDefendersInAskingOrder());
        attackers.removeIf(player -> !isInBattle(game, player));
        defenders.removeIf(player -> !isInBattle(game, player));
        _sideTurns.update(attackers, defenders);
    }

    private static boolean isInBattle(SwccgGame game, String player) {
        if (!game.getGameState().getSeatsInPlay().isIn(player))
            return false;
        for (PhysicalCard card : game.getGameState().getBattleState().getAllCardsParticipating())
            if (player.equals(card.getOwner()))
                return true;
        return false;
    }

    /** The order of asking with more than two players, or null. */
    SideTurns getSideTurns() {
        return _sideTurns;
    }

    /**
     * Sets the play order.
     * @param playOrder the play order
     */
    public void setPlayOrder(PlayOrder playOrder) {
        _playOrder = playOrder;
    }

    /**
     * Gets the play order.
     * @return the play order
     */
    public PlayOrder getPlayOrder() {
        return _playOrder;
    }

    /**
     * Sets the number of consecutive passes.
     * @param consecutivePasses the number of consecutive passes
     */
    public void setConsecutivePasses(int consecutivePasses) {
        _consecutivePasses = consecutivePasses;
    }

    /**
     * Gets the number of consecutive passes.
     * @return the number of consecutive passes
     */
    public int getConsecutivePasses() {
        return _consecutivePasses;
    }

    /**
     * Sets whether it is the first action of weapons segment.
     * @param firstAction true or false
     */
    public void setFirstAction(boolean firstAction) {
        _firstAction = firstAction;
    }

    /**
     * Determines if first action of weapons segment.
     * @return true or false
     */
    public boolean isFirstAction() {
        return _firstAction;
    }
}
