package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;

import java.util.ArrayList;
import java.util.List;

/** Game-end rows. Life Force here is Reserve Deck + Force Pile + Used Pile. */
public final class GameAwards {
    public static final String SHELL_HOLD = "shell-hold-together";
    public static final String WHY_YOU_FAIL = "that-is-why-you-fail";

    private GameAwards() {
    }

    /**
     * The winner's Life Force is exactly 1. The winner earns She'll Hold Together.
     * The loser earns That Is Why You Fail. Any win reason counts.
     */
    public static List<EarnedAchievement> oneLifeForce(SwccgGame game, String winner) {
        return oneLifeForce(game, winner, GameEndReason.WIN__OPPONENT_FORCE_DEPLETED.getHumanReadable());
    }

    /**
     * As above, but only when {@code winReason} is the loser's Life Force running out. A concession or a timeout
     * while the winner has 1 Life Force left earns nothing.
     */
    public static List<EarnedAchievement> oneLifeForce(SwccgGame game, String winner, String winReason) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (game == null || winner == null || game.getGameState() == null)
            return awards;
        if (!GameEndReason.WIN__OPPONENT_FORCE_DEPLETED.getHumanReadable().equals(winReason))
            return awards;
        if (lifeForce(game.getGameState(), winner) != 1)
            return awards;
        awards.add(new EarnedAchievement(winner, SHELL_HOLD, null));
        String loser = game.getOpponent(winner);
        if (loser != null && !loser.equals(winner))
            awards.add(new EarnedAchievement(loser, WHY_YOU_FAIL, null));
        return awards;
    }

    public static int lifeForce(GameState state, String player) {
        return state.getReserveDeckSize(player) + state.getForcePileSize(player) + state.getUsedPile(player).size();
    }
}
