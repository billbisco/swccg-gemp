package com.gempukku.swccgo.logic.effects.choose;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.List;

/**
 * An effect that causes a player to choose whose zone a card is played to, with more than two players in the game.
 */
public class ChooseZoneOwnerEffect extends AbstractChoosePlayerEffect {
    private List<String> _players;

    /**
     * Creates an effect that causes a player to choose whose zone a card is played to.
     * @param action the action performing this effect
     * @param playerId the player to make the choice
     * @param players the players to choose from
     */
    public ChooseZoneOwnerEffect(Action action, String playerId, List<String> players) {
        super(action, playerId);
        _players = players;
    }

    @Override
    protected FullEffectResult playEffectReturningResult(final SwccgGame game) {
        if (_players.size() == 1) {
            choose(game, _players.get(0));
            return new FullEffectResult(true);
        }
        game.getUserFeedback().sendAwaitingDecision(_playerToMakeChoice,
                new MultipleChoiceAwaitingDecision("Choose player", _players.toArray(new String[0])) {
                    @Override
                    protected void validDecisionMade(int index, String playerChosen) {
                        choose(game, playerChosen);
                    }
                });
        return new FullEffectResult(true);
    }

    private void choose(SwccgGame game, String player) {
        if (game.getGameState().areOpponents(_playerToMakeChoice, player))
            _action.setChosenOpponent(player);
        setPlayerChosen(game, player);
    }
}
