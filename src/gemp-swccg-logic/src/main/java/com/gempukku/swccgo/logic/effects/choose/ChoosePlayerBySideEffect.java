package com.gempukku.swccgo.logic.effects.choose;

import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.Arrays;
import java.util.List;

/**
 * An effect that causes the specified player to choose a player by choosing a side of the Force.
 */
public class ChoosePlayerBySideEffect extends AbstractChoosePlayerEffect {

    /**
     * Creates an effect that causes the specified player to choose a player by choosing a side of the Force.
     * @param action the action performing this effect
     * @param playerId the player to make the choice
     */
    public ChoosePlayerBySideEffect(Action action, String playerId) {
        super(action, playerId);
    }

    protected String getChoiceText() {
        return "Choose player";
    }

    @Override
    protected FullEffectResult playEffectReturningResult(final SwccgGame game) {
        GameState gameState = game.getGameState();
        // Where "Dark side" and "Light side" do not tell who is meant, the players themselves are the answers
        List<String> players = gameState.getSeatsInPlay() != null ? gameState.getPlayersFrom(_playerToMakeChoice) : Arrays.asList(game.getDarkPlayer(), game.getLightPlayer());
        String[] answers = gameState.isNamedByPlayer() ? players.toArray(new String[0]) : new String[]{"Dark side", "Light side"};
        game.getUserFeedback().sendAwaitingDecision(_playerToMakeChoice,
                new MultipleChoiceAwaitingDecision(getChoiceText(), answers) {
                    @Override
                    protected void validDecisionMade(int index, String result) {
                        setPlayerChosen(game, players.get(index));
                    }
                });
        return new FullEffectResult(true);
    }
}
