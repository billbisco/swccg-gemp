package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.seats.BattleStart;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.timing.results.BattleResultDeterminedResult;

/**
 * An effect that determines the winner of the current battle.
 */
public class DetermineBattleWinnerEffect extends AbstractSuccessfulEffect {
    public enum Result {
        TIE, DARK_WINS, LIGHT_WINS
    }

    /**
     * Creates an effect that determines the winner of the current battle.
     * @param action the action performing this effect
     */
    public DetermineBattleWinnerEffect(Action action) {
        super(action);
    }

    @Override
    protected void doPlayEffect(SwccgGame game) {
        BattleState battleState = game.getGameState().getBattleState();
        // Check if battle can continue
        if (!battleState.canContinue(game))
            return;

        Result result = getUpcomingResult(game);

        battleState.setCardsParticipatingWhenResultDetermined();
        recordAbility(game, battleState, game.getDarkPlayer());
        recordAbility(game, battleState, game.getLightPlayer());

        if (result == Result.TIE) {
            game.getGameState().sendMessage("Battle results in a tie");
            game.getActionsEnvironment().emitEffectResult(
                    new BattleResultDeterminedResult(null, null, battleState.getBattleLocation(), battleState.getSides()));
        }
        else if (result == Result.DARK_WINS) {
            battleState.setWinner(game.getDarkPlayer());
            battleState.setLoser(game.getLightPlayer());
            game.getGameState().sendMessage(nameOf(game.getGameState(), game.getDarkPlayer()) + winsBattle(battleState, game.getDarkPlayer()));
            game.getActionsEnvironment().emitEffectResult(
                    new BattleResultDeterminedResult(game.getDarkPlayer(), game.getLightPlayer(), battleState.getBattleLocation(), battleState.getSides()));
        }
        else {
            battleState.setWinner(game.getLightPlayer());
            battleState.setLoser(game.getDarkPlayer());
            game.getGameState().sendMessage(nameOf(game.getGameState(), game.getLightPlayer()) + winsBattle(battleState, game.getLightPlayer()));
            game.getActionsEnvironment().emitEffectResult(
                    new BattleResultDeterminedResult(game.getLightPlayer(), game.getDarkPlayer(), battleState.getBattleLocation(), battleState.getSides()));
        }
    }

    /**
     * Determines the result of the current battle and sets the base battle damage.
     * @param game the game
     * @return the result
     */
    private static void recordAbility(SwccgGame game, BattleState battleState, String playerId) {
        float total = 0;
        for (PhysicalCard card : battleState.getCardsParticipatingOnSideWhenResultDetermined(playerId)) {
            if (card != null && Filters.character.accepts(game, card))
                total += game.getModifiersQuerying().getAbility(game.getGameState(), card);
        }
        battleState.setAbilityWhenResultDetermined(playerId, total);
    }

    /** Several players of one side are all named. */
    private static String nameOf(GameState gameState, String playerId) {
        BattleSides sides = gameState.getBattleState().getSides();
        return sides == null || sides.alliesOf(playerId).isEmpty() ? gameState.getSideOrPlayer(playerId) : BattleStart.names(sides.sideOf(playerId));
    }

    private static String winsBattle(BattleState battleState, String playerId) {
        return battleState.getSides() == null || battleState.getSides().alliesOf(playerId).isEmpty() ? " wins battle" : " win battle";
    }

    private static String totalPowerOf(GameState gameState, String playerId) {
        return nameOf(gameState, playerId) + (gameState.isNamedByPlayer() ? "'s" : "") + " total power: ";
    }

    private Result getUpcomingResult(SwccgGame game) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        BattleState battleState = gameState.getBattleState();
        float darkSideTotalPower = GuiUtils.getBattleTotalPower(game, game.getDarkPlayer());
        float lightSideTotalPower = GuiUtils.getBattleTotalPower(game, game.getLightPlayer());
        gameState.sendMessage(totalPowerOf(gameState, game.getDarkPlayer()) + GuiUtils.formatAsString(darkSideTotalPower));
        gameState.sendMessage(totalPowerOf(gameState, game.getLightPlayer()) + GuiUtils.formatAsString(lightSideTotalPower));

        // Set battle damage and return result
        if (darkSideTotalPower == lightSideTotalPower) {
            return Result.TIE;
        }
        else if (darkSideTotalPower > lightSideTotalPower) {
            String lightPlayer = game.getLightPlayer();
            if (!modifiersQuerying.isTakesNoBattleDamage(gameState, lightPlayer)) {
                battleState.setBaseBattleDamage(lightPlayer, darkSideTotalPower - lightSideTotalPower);
            }
            return Result.DARK_WINS;
        }
        else {
            String darkPlayer = game.getDarkPlayer();
            if (!modifiersQuerying.isTakesNoBattleDamage(gameState, darkPlayer)) {
                battleState.setBaseBattleDamage(darkPlayer, lightSideTotalPower - darkSideTotalPower);
            }
            return Result.LIGHT_WINS;
        }
    }
}
