package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Your Eyes Can Deceive You */
public class Card_1_233_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("yourEyesCanDeceiveYou", "1_233");
                    put("storm", "1_194"); // Stormtrooper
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
    public void YourEyesCanDeceiveYouStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("yourEyesCanDeceiveYou").getBlueprint();
        
        assertEquals("Your Eyes Can Deceive You", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YourEyesCanDeceiveYouDeploysBesideEitherLostPileAndTurnsItFaceDown() {
        var scn = GetScenario();
        //test1: beside opponent's Lost Pile
        //test2: not the other Lost Pile
        var yourEyesCanDeceiveYou = scn.GetDSCard("yourEyesCanDeceiveYou");
        scn.StartGame();
        scn.MoveCardsToDSHand(yourEyesCanDeceiveYou);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.gameState().isLostPileTurnedOver(scn.LS));
        System.out.println("DBG "+scn.GetDSAvailableActions());
        scn.DSPlayCard(yourEyesCanDeceiveYou);
        System.out.println("DBG " + scn.DescribeDecision(scn.DS) + " || " + scn.DescribeDecision(scn.LS));
        scn.PassResponses();
        assertTrue(scn.gameState().isLostPileTurnedOver(scn.LS)); //test1
        assertFalse(scn.gameState().isLostPileTurnedOver(scn.DS)); //test2
    }
}
