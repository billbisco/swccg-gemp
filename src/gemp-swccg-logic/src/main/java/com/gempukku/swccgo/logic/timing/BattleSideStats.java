package com.gempukku.swccgo.logic.timing;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.state.BattleState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * One side of a battle with several players on a side, for the game page (docs/multiplayer.md). A battle of one player
 * against one has none: each player's numbers are the side's there.
 *
 * @param players in the order in which they are asked
 * @param joined who of them was not in the battle at first but came to help
 * @param immuneToRemainingAttrition every card that could still be forfeited is immune to it
 * @param turn who is asked for the side now, or null; then nobody of it has acted or passed
 */
public record BattleSideStats(boolean attackers, List<String> players, List<String> joined, float power, int numBattleDestiny,
                              int numDestinyToPower, int numDestinyToAttrition, float damageRemaining, float attritionRemaining,
                              boolean immuneToRemainingAttrition, String turn, List<String> acted, List<String> passed) {

    static boolean isWithSeveral(BattleState battle) {
        return battle != null && battle.getSides() != null && battle.getSides().getPlayers().size() > 2;
    }

    /** The attackers and the defenders, or nothing. */
    static List<BattleSideStats> ofBattle(SwccgGame game) {
        BattleState battle = game.getGameState().getBattleState();
        if (!isWithSeveral(battle))
            return Collections.emptyList();
        BattleSides sides = battle.getSides();
        return Arrays.asList(of(game, battle, true, sides.getAttackersInAskingOrder()), of(game, battle, false, sides.getDefendersInAskingOrder()));
    }

    private static BattleSideStats of(SwccgGame game, BattleState battle, boolean attackers, List<String> players) {
        String first = players.get(0);
        // Attrition is only shown while somebody has a card for it
        float attrition = 0;
        boolean immune = true;
        for (String player : players) {
            float remaining = GuiUtils.getBattleAttritionRemaining(game, player);
            if (remaining > 0) {
                attrition = Math.max(attrition, remaining);
                immune &= GuiUtils.isImmuneToRemainingAttrition(game, player);
            }
        }
        boolean asked = players.contains(battle.getAsked());
        return new BattleSideStats(attackers, players, only(players, battle.getSides()::hasJoined), GuiUtils.getBattleTotalPower(game, first),
                GuiUtils.getNumBattleDestinyLeftToDraw(game, first), GuiUtils.getNumDestinyToTotalPowerLeftToDraw(game, first),
                GuiUtils.getNumDestinyToAttritionLeftToDraw(game, first), GuiUtils.getBattleDamageRemaining(game, first),
                attrition, attrition > 0 && immune, asked ? battle.getAsked() : null,
                asked ? only(players, battle::hasActed) : Collections.emptyList(), asked ? only(players, battle::hasPassed) : Collections.emptyList());
    }

    private static List<String> only(List<String> players, java.util.function.Predicate<String> test) {
        List<String> some = new ArrayList<>(players);
        some.removeIf(test.negate());
        return some;
    }
}
