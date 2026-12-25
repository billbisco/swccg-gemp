package com.gempukku.swccgo.cards.set220.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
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

/** Millennium Falcon */
public class Card_220_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "220_7");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("anhhan", "224_16");
                    put("luke", "1_19");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MillenniumFalconVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Millennium Falcon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_20, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.A_NEW_HOPE);
            add(Icon.SCOMP_LINK);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_20);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.FALCON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MODIFIED_LIGHT_FREIGHTER);
        }});
    }

    @Test
    public void MillenniumFalconVIsImmuneToAttritionLessThanFiveWithHanOrChewieAndSevenWithBoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(0, GetImmunity(scn), scn.epsilon);
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("han"));
        assertEquals(5, GetImmunity(scn), scn.epsilon);
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("chewie"));
        assertEquals(7, GetImmunity(scn), scn.epsilon);
        scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        assertEquals(5, GetImmunity(scn), scn.epsilon);
    }

    private float GetImmunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetLSCard("card"));
    }

    @Test
    public void MillenniumFalconVDeploysHanOrChewieAboardFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("han"), scn.GetLSCard("chewie"), scn.GetLSCard("luke"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("han"), scn.GetLSCard("chewie"), scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount()); //both cards of Han, and Chewie
        scn.LSChooseCard(scn.GetLSCard("chewie"));
        if (scn.LSDecisionAvailable("capacity slot"))
            scn.LSChooseOption("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("chewie")));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void MillenniumFalconVAddsOneToForceDrainWhileANewHopeHanPilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("han"));
        float before = scn.game().getModifiersQuerying().getForceDrainAmount(scn.game().getGameState(), scn.GetLSCard("yavin"), scn.LS);
        scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("anhhan"));
        assertEquals(before + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.game().getGameState(), scn.GetLSCard("yavin"), scn.LS), scn.epsilon);
    }
}
