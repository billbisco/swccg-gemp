package com.gempukku.swccgo.ai;

import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.ai.models.rando.RandoCalAi;
import com.gempukku.swccgo.ai.models.rando.strategy.BattleOdds;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SharpBotTests {
    @Test
    public void oneBattleDestinyFromAbilityOfFour() {
        assertEquals(0, BattleOdds.margin(4, 4, 4, 9), "more ability than 4 draws no more");
        assertEquals(-3, BattleOdds.margin(4, 3, 4, 4));
        assertEquals(2, BattleOdds.margin(3, 5, 4, 2));
    }

    @Test
    public void yodaPlansAndTheStorysBotIsNotOffered() {
        assertTrue(PlayNowBot.YODA.newController() instanceof RandoCalAi);
        assertTrue(PlayNowBot.OZZEL.newController() instanceof BeginnerAi);
        assertEquals(PlayNowBot.STORY, PlayNowBot.fromCode("story"), "for saved games");
        assertNull(PlayNowBot.fromChoice("story", null));
        assertNull(new RandoCalAi(true).getChatMessage());
    }

    @Test
    public void aPassAskedTwiceIsAPass() {
        YesNoDecision question = new YesNoDecision("You have not activated Force. Do you want to Pass?") {
        };
        GameState state = org.mockito.Mockito.mock(GameState.class);
        org.mockito.Mockito.when(state.getPlayersLatestTurnNumber("bot")).thenReturn(3);
        BeginnerAi bot = new BeginnerAi();
        bot.decide("bot", question, state);
        assertEquals("0", bot.decide("bot", question, state), "Yes is the first answer");
    }
}
