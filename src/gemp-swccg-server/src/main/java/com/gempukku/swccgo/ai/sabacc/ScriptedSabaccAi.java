package com.gempukku.swccgo.ai.sabacc;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.sabacc.campaign.PrologueTable;

import java.util.Map;

/**
 * The dealer at a scripted prologue table (swccg-guild/work#1802): draws exactly as often as the script says and
 * gives wild cards the script's values; anything else (who draws first, clone choices) is the ordinary
 * {@link SabaccAi}'s.
 */
public class ScriptedSabaccAi implements SwccgAiController {
    private final PrologueTable _script;
    private final SabaccAi _ai = new SabaccAi();
    private SwccgGame _game;
    private PhysicalCard _valuing;

    public ScriptedSabaccAi(PrologueTable script) {
        _script = script;
    }

    @Override
    public void setGame(SwccgGame game) {
        _game = game;
        _ai.setGame(game);
    }

    @Override
    public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
        String text = decision.getText() == null ? "" : decision.getText();
        Map<String, String[]> params = decision.getDecisionParameters();
        if (decision.getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE && text.startsWith("Do you want to draw another sabacc card"))
            return yesNo(params, _script.dealerDraws());
        String answer = _ai.decide(playerId, decision, gameState);
        if ((decision.getDecisionType() == AwaitingDecisionType.CARD_SELECTION || decision.getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS)
                && text.startsWith("Choose card to set sabacc value")) {
            _valuing = null;
            try {
                if (answer != null && !answer.isEmpty())
                    _valuing = _game.getGameState().findCardById(Integer.parseInt(answer.split(",")[0].trim()));
            } catch (NumberFormatException e) {
                _valuing = null;
            }
        }
        if (decision.getDecisionType() == AwaitingDecisionType.INTEGER && text.startsWith("Choose wild card value")) {
            Integer value = _script.dealerValue(_valuing);
            if (value != null) {
                int min = Integer.parseInt(params.get("min")[0]);
                int max = Integer.parseInt(params.get("max")[0]);
                return String.valueOf(Math.max(min, Math.min(max, value)));
            }
        }
        return answer;
    }

    private static String yesNo(Map<String, String[]> params, boolean yes) {
        String[] results = params.get("results");
        if (results != null)
            for (int i = 0; i < results.length; i++)
                if (results[i].equalsIgnoreCase(yes ? "Yes" : "No"))
                    return String.valueOf(i);
        return yes ? "0" : "1";
    }
}
