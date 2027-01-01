package com.gempukku.swccgo.cards.set9.light;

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

/** Home One */
public class Card_9_074_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_74"); // Home One
                    put("ackbar", "9_6"); // Admiral Ackbar
                    put("pilot", "1_27"); // Rebel Pilot
                    put("xwing", "1_146"); // X-wing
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
    public void HomeOneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Home One", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(12, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getPower(), scn.epsilon);
        assertEquals(8, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(12, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        assertEquals(2, card.getIconCount(Icon.PILOT));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertTrue(card.hasPersona(Persona.HOME_ONE));
    }

    @Test
    public void HomeOnePermanentPilotsProvideAbilityOfFourAndImmunityRisesWithAckbarPiloting() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var ackbar = scn.GetLSCard("ackbar");
        var pilot = scn.GetLSCard("pilot");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        assertEquals(4, scn.GetLSAbilityAtLocation(lsSite));
        assertEquals(9, scn.GetPower(card));
        scn.BoardAsPilot(card, pilot);
        assertEquals(8, Immunity(scn, card), scn.epsilon);
        scn.BoardAsPilot(card, ackbar);
        assertEquals(10, Immunity(scn, card), scn.epsilon);
    }

    @Test
    public void HomeOneImmunityDoesNotRiseWithAckbarAsPassenger() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var ackbar = scn.GetLSCard("ackbar");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        scn.BoardAsPassenger(card, ackbar);
        assertEquals(8, Immunity(scn, card), scn.epsilon);
    }

    @Test
    public void HomeOneHasUnlimitedCapacityAndCarriesStarfighter() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var lsSite = scn.GetLSStartingLocation();

        assertEquals(Integer.MAX_VALUE, card.getBlueprint().getPilotCapacity());
        assertEquals(Integer.MAX_VALUE, card.getBlueprint().getPassengerCapacity());
        assertEquals(Integer.MAX_VALUE, card.getBlueprint().getVehicleCapacity());
        assertEquals(Integer.MAX_VALUE, card.getBlueprint().getStarfighterOrTIECapacity());
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(card, xwing));
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl starship) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), starship);
    }
}
