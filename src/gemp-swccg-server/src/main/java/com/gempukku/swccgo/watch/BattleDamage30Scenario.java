package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SystemQueueAction;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;

/**
 * The dealer deals 30 battle damage at a location already on the table.
 * That is the 30+ step (Intensify Forward Firepower) and the two steps under it.
 * A VirtualTableScenario test and the live Test seat both call {@link #play}.
 */
public final class BattleDamage30Scenario implements GameScenario {
    public static final BattleDamage30Scenario INSTANCE = new BattleDamage30Scenario();
    public static final String ID = "battle-damage-30";
    public static final String NAME = "30 battle damage";
    public static final float DAMAGE = 30f;

    private BattleDamage30Scenario() {
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public void play(SwccgGame game, String humanId) {
        deal(game, humanId);
    }

    /** Ends one battle in which {@code dealer}'s opponent owes {@link #DAMAGE}. */
    public static void deal(SwccgGame game, String dealer) {
        deal(game, dealer, DAMAGE);
    }

    /** Ends one battle in which {@code dealer}'s opponent owes {@code damage}. */
    public static void deal(SwccgGame game, String dealer, float damage) {
        String opponent = game.getOpponent(dealer);
        if (opponent == null)
            throw new IllegalStateException("No opponent for " + dealer);
        PhysicalCard site = siteOnTable(game);
        if (site == null)
            throw new IllegalStateException("No location on the table");
        GameState state = game.getGameState();
        try {
            state.beginBattle(dealer, site, false, null, null);
            if (state.getBattleState() == null || state.getBattleState().isCanceled())
                return;
            state.getBattleState().setBaseBattleDamage(opponent, damage);
            state.sendMessage("Battle at " + GameUtils.getCardLink(site) + " ends");
            SystemQueueAction action = new SystemQueueAction();
            action.setPerformingPlayer(dealer);
            game.getActionsEnvironment().emitEffectResult(
                    new BattleEndedResult(action, site, state.getBattleState()));
        } finally {
            state.endBattle();
        }
    }

    private static PhysicalCard siteOnTable(SwccgGame game) {
        for (PhysicalCard card : game.getGameState().getTopLocations())
            return card;
        return null;
    }
}
