package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.models.AdvancedAi;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Bots in a game for two do not draw their last Life Force into the hand. */
public class DrawLimitTests {
    private static String answer(SwccgAiController bot, int lifeForce, String... actions) {
        return answer(bot, 5, lifeForce, actions);
    }

    private static String answer(SwccgAiController bot, int turn, int lifeForce, String... actions) {
        GameState state = mock(GameState.class, RETURNS_DEEP_STUBS);
        when(state.getSeatsInPlay()).thenReturn(null);
        when(state.getCurrentPhase()).thenReturn(Phase.DRAW);
        when(state.getPlayerLifeForce(anyString())).thenReturn(lifeForce);
        when(state.getPlayersLatestTurnNumber(anyString())).thenReturn(turn);
        Map<String, String[]> params = new HashMap<>();
        String[] ids = new String[actions.length];
        for (int i = 0; i < ids.length; i++)
            ids[i] = String.valueOf(i);
        params.put("actionId", ids);
        params.put("actionText", actions);
        params.put("noPass", new String[]{"false"});
        AwaitingDecision decision = mock(AwaitingDecision.class);
        when(decision.getDecisionType()).thenReturn(AwaitingDecisionType.CARD_ACTION_CHOICE);
        when(decision.getText()).thenReturn("Choose Draw action or Pass");
        when(decision.getDecisionParameters()).thenReturn(params);
        return bot.decide("me", decision, state);
    }

    @Test
    public void theLastLifeForceStays() {
        //test1: a draw that leaves 3 Life Force is done as before; one that leaves 2 or less is not, the bot passes
        for (SwccgAiController bot : new SwccgAiController[]{new BeginnerAi(), new AdvancedAi()}) {
            assertEquals("0", answer(bot, 4, "Draw card into hand from Force Pile"));
            for (int lifeForce = 1; lifeForce <= 3; lifeForce++)
                assertEquals(bot.getClass().getSimpleName() + " with " + lifeForce, "", answer(bot, lifeForce, "Draw card into hand from Force Pile"));
        }
    }

    @Test
    public void otherActionsAreStillDone() {
        //test2: with something else to do that is done instead
        assertEquals("1", answer(new AdvancedAi(), 2, "Draw card into hand from Force Pile", "Retrieve 1 Force"));
    }

    @Test
    public void anEndlessGameComesToAnEnd() {
        //test3: two bots that both keep 3 Life Force would pass for ever; from turn 30 on they draw
        for (SwccgAiController bot : new SwccgAiController[]{new BeginnerAi(), new AdvancedAi()}) {
            assertEquals("", answer(bot, 29, 3, "Draw card into hand from Force Pile"));
            assertEquals("0", answer(bot, 30, 3, "Draw card into hand from Force Pile"));
        }
    }
}
