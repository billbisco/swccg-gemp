package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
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

/** IG-2000 */
public class Card_4_169_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "4_169"); // IG-2000
                    put("ig88", "4_101"); // IG-88
                    put("pilot", "1_180"); // Imperial Pilot
                    put("merc", "112_13"); // Mercenary Pilot
                    put("ion", "1_318"); // Ion Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IG2000StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("IG-2000", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DAGOBAH);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.IG2000);
        }});
        assertEquals(1, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
    }

    @Test
    public void IG2000MayOnlyAddSmugglerOrBountyHunterAsPilot() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("pilot"), scn.GetDSCard("merc"), scn.GetDSCard("ig88"));
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        for (String name : new String[] {"pilot", "ig88", "merc"}) {
            scn.DSDeployCard(scn.GetDSCard(name));
            scn.DSChooseCard(scn.GetDSCard("card"));
            scn.PassAllResponses();
            if (scn.DSDecisionAvailable("capacity slot")) scn.DSChoose(name.equals("merc") ? "Passenger" : "Pilot");
            scn.PassAllResponses();
            scn.LSPass();
        }
        assertTrue(scn.IsAboardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("pilot")));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("ig88")));
    }
    @Test
    public void IG2000IonCannonMayDeployAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("ig88"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ion"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("ion"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("card"), scn.GetDSCard("ion")));
    }

    @Test
    public void IG2000ManeuverPlusThreeAndImmunityToAttritionOnlyWhileIG88Piloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("merc"));
        scn.BoardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("ig88"));
        assertEquals(3, scn.GetManeuver(scn.GetDSCard("card")));
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("ig88"), scn.GetDSCard("merc"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("ig88"));
        assertEquals(3 + 3, scn.GetManeuver(scn.GetDSCard("card")));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }
}
