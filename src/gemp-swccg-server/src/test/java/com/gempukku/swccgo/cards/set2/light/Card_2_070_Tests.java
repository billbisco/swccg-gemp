package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Red 2 */
public class Card_2_070_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_70"); // Red 2
                    put("wedge", "2_23"); // Wedge Antilles
                    put("pilot", "1_27"); // Rebel Pilot
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Red2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Red 2", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.A_NEW_HOPE);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
        assertTrue(card.hasPersona(Persona.RED_2));
    }

    @Test
    public void Red2IsImmuneToAttritionLessThanThreeOnlyWithWedgePiloting() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var wedge = scn.GetLSCard("wedge");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        scn.BoardAsPilot(card, wedge);
        assertEquals(3, Immunity(scn, card), scn.epsilon);
        assertTrue(scn.IsMatchingPilot(card, wedge));
    }

    @Test
    public void Red2HasNoImmunityWithAnotherPilot() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var pilot = scn.GetLSCard("pilot");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        scn.BoardAsPilot(card, pilot);
        assertEquals(0, Immunity(scn, card), scn.epsilon);
    }

    @Test
    public void Red2AddsOnePilotAndOneAstromech() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var wedge = scn.GetLSCard("wedge");
        var droid = scn.GetLSCard("droid");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        scn.BoardAsPilot(card, wedge);
        scn.MoveCardsToLSHand(droid);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(droid);
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(card, droid));
        assertEquals(1, card.getBlueprint().getPilotCapacity());
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl starship) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), starship);
    }
}
