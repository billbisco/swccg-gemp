package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.List;

/**
 * "Requires Force from each player's Force Pile" with more than two players (docs/multiplayer-special-cards.md): besides
 * the player who deploys the card, ONE other player uses Force. The player chooses who; it may be a teammate.
 */
public class OneOtherPlayerUsesForceEffect extends AbstractSubActionEffect {
    private final String _playerId;
    private final float _amount;
    private final float _amountForPlayer;

    /**
     * @param playerId the player who deploys the card and chooses
     * @param amount the Force the other player uses
     * @param amountForPlayer the Force the player still has to use after that
     */
    public OneOtherPlayerUsesForceEffect(Action action, String playerId, float amount, float amountForPlayer) {
        super(action);
        _playerId = playerId;
        _amount = amount;
        _amountForPlayer = amountForPlayer;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return !getPlayers(game).isEmpty();
    }

    private List<String> getPlayers(SwccgGame game) {
        return game.getModifiersQuerying().getOthersWhoCanUseForce(game.getGameState(), _playerId, _amount, _amountForPlayer);
    }

    @Override
    protected SubAction getSubAction(SwccgGame game) {
        SubAction subAction = new SubAction(_action, _playerId);
        String[] players = getPlayers(game).toArray(new String[0]);
        if (players.length == 1) {
            subAction.appendEffect(new UseForceEffect(subAction, players[0], _amount));
        }
        else if (players.length > 1) {
            subAction.appendEffect(new PlayoutDecisionEffect(subAction, _playerId,
                    new MultipleChoiceAwaitingDecision("Choose whose Force is used too", players) {
                        @Override
                        protected void validDecisionMade(int index, String result) {
                            subAction.appendEffect(new UseForceEffect(subAction, players[index], _amount));
                        }
                    }));
        }
        return subAction;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return true;
    }
}
