package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.Collection;
import java.util.LinkedHashSet;

/**
 * Causes one of several players to lose Force. A battle can have more than one defender, and a card that says "defender
 * loses 1 Force" means one of them.
 */
public class OneOfPlayersLosesForceEffect extends AbstractSubActionEffect {
    private final String _choosingPlayer;
    private final String[] _players;
    private final float _amount;

    /**
     * @param choosingPlayer the player to ask; nobody is asked when there is only one who can lose the Force
     * @param players the players of whom one loses the Force
     */
    public OneOfPlayersLosesForceEffect(Action action, String choosingPlayer, Collection<String> players, float amount) {
        super(action);
        _choosingPlayer = choosingPlayer;
        _players = new LinkedHashSet<>(players).toArray(new String[0]);
        _amount = amount;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(SwccgGame game) {
        SubAction subAction = new SubAction(_action);
        if (_players.length == 1) {
            subAction.appendEffect(new LoseForceEffect(subAction, _players[0], _amount));
        }
        else if (_players.length > 1) {
            subAction.appendEffect(new PlayoutDecisionEffect(subAction, _choosingPlayer,
                    new MultipleChoiceAwaitingDecision("Choose who loses Force", _players) {
                        @Override
                        protected void validDecisionMade(int index, String result) {
                            subAction.appendEffect(new LoseForceEffect(subAction, _players[index], _amount));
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
