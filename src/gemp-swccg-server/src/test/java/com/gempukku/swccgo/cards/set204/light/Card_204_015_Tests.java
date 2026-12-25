package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leaving", "204_15");
                    put("arena", "11_44");
                    put("race", "11_24");
                    put("podracer", "11_47");
                    put("credits", "12_42");
                    put("lost1", "1_28");
                    put("lost2", "1_28");
                }},
                new HashMap<>() {{
                    put("dsPodracer", "11_97");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void WereLeavingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leaving").getBlueprint();

        assertEquals("We're Leaving", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WereLeavingKeepsOpponentWithoutAPodracerFromGeneratingForceAtPodraceArena() {
        var scn = GetScenario();
        var leaving = scn.GetLSCard("leaving");
        var arena = scn.GetLSCard("arena");
        var podracer = scn.GetLSCard("podracer");
        var dsPodracer = scn.GetDSCard("dsPodracer");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(leaving);
        scn.MoveLocationToTable(arena);
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), arena, scn.DS), scn.epsilon);
        scn.AttachCardsTo(arena, podracer);
        assertEquals(0, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), arena, scn.DS), scn.epsilon);
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), arena, scn.LS), scn.epsilon);
        scn.AttachCardsTo(arena, dsPodracer);
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), arena, scn.DS), scn.epsilon);
    }

    @Test
    public void WereLeavingStacksBottomCardOfLostPileOnCreditsWillDoFineWhileWinningAPodrace() {
        var scn = GetScenario();
        var leaving = scn.GetLSCard("leaving");
        var arena = scn.GetLSCard("arena");
        var race = scn.GetLSCard("race");
        var podracer = scn.GetLSCard("podracer");
        var credits = scn.GetLSCard("credits");
        var lost1 = scn.GetLSCard("lost1");
        var lost2 = scn.GetLSCard("lost2");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(leaving, credits);
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, race, podracer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(lost1, lost2);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(leaving));
        scn.LSUseCardAction(race);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(race, "Draw race destiny");
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(leaving, "Stack bottom card");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(credits, scn.GetStackedCards(credits).getFirst()));
        assertEquals(1, scn.GetStackedCards(credits).size());
        assertEquals(1, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(leaving));
    }
}
