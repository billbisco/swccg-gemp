package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;

/**
 * Plays as the bot does, but passes in other players' phases, as people mostly do. A bot uses an Effect or a Defensive
 * Shield the first time it can, and is not asked about it again; somebody who keeps it is asked every time.
 */
final class PatientPlayer implements SwccgAiController {
    private final SwccgAiController _bot;

    PatientPlayer(SwccgAiController bot) {
        _bot = bot;
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        String answer = _bot.decide(playerId, decision, gameState);
        boolean phase = decision instanceof CardActionSelectionDecision && decision.getText().startsWith("Choose ") && decision.getText().contains(" action or Pass");
        return phase && !playerId.equals(gameState.getCurrentPlayerId()) ? "" : answer;
    }

    @Override
    public void setGame(SwccgGame game) {
        _bot.setGame(game);
    }

    @Override
    public String getChatMessage() {
        return _bot.getChatMessage();
    }
}
