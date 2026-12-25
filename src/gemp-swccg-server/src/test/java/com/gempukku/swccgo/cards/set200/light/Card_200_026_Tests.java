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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Don't Do That Again */
public class Card_200_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_26"); // Don't Do That Again
                    put("atrocity", "7_65"); // Imperial Atrocity
                    put("alter", "1_71"); // Alter
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                    put("desert", "7_281"); // Desert
                    put("sandwhirl", "6_148"); // Sandwhirl
                    put("mobilization", "9_129"); // Mobilization Points
                    put("storm", "3_104"); // Ice Storm
                    put("hoth", "3_143"); // Hoth
                    put("perimeter", "3_144"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("tie", "1_304"); // TIE Fighter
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
    public void DontDoThatAgainStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Don't Do That Again", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DontDoThatAgainCancelsSandwhirlAndIceStormOnTable() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var desert = scn.GetDSCard("desert");
        var sandwhirl = scn.GetDSCard("sandwhirl");
        var storm = scn.GetDSCard("storm");
        var hoth = scn.GetDSCard("hoth");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToDSHand(sandwhirl, storm);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(sandwhirl);
        scn.DSChooseCard(desert);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(sandwhirl));
        scn.LSPass();
        scn.DSDeployCard(storm);
        scn.DSChooseCard(perimeter);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(storm));
    }

    @Test
    public void DontDoThatAgainTakesImmediateEffectIntoHandOncePerGame() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var atrocity = scn.GetLSCard("atrocity");
        var alter = scn.GetLSCard("alter");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(atrocity, alter);
        scn.LSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(atrocity);
        scn.PassAllResponses();
        assertInHand(atrocity);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void DontDoThatAgainSuspendsMobilizationPointsUnlessOpponentOccupiesBattlegroundSystem() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var yavin = scn.GetLSCard("yavin");
        var mobilization = scn.GetDSCard("mobilization");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToDSSideOfTable(mobilization);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(mobilization.isSuspended());
        scn.MoveCardsToLocation(yavin, tie);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(mobilization.isSuspended());
    }
}
