package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Strikeforce */
public class Card_200_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_46"); // Strikeforce
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("cylinder", "213_21"); // Imperial Code Cylinder
                    put("cylinder2", "213_21"); // Imperial Code Cylinder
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
    public void StrikeforceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Strikeforce", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.GRABBER);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void StrikeforceStacksInterruptAndEveryLaterOneOfThatNameAndRetrievesStarship() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var luke = scn.GetLSCard("luke");
        var cylinder = scn.GetDSCard("cylinder");
        var cylinder2 = scn.GetDSCard("cylinder2");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToDSHand(cylinder, cylinder2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(cylinder, "Peek");
        scn.LSUseCardAction(card, "Grab");
        scn.PassAllResponses();
        scn.DSChooseOption("Light");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(card, cylinder));
        scn.LSPass();
        scn.DSPlayCard(cylinder2, "Peek");
        scn.PassAllResponses();
        scn.DSChooseOption("Light");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(card, cylinder2));
        scn.MoveCardsToTopOfLSLostPile(xwing, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(card, "Lost Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(cylinder);
        scn.PassAllResponses();
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(xwing));
        assertTrue(scn.GetLSLostPile().contains(card));
        assertTrue(scn.GetDSUsedPile().contains(cylinder));
        assertTrue(scn.GetDSUsedPile().contains(cylinder2));
    }
}
