package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Location, Location, Location */
public class Card_4_126_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lkessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("locationLocationLocation", "4_126");
                    put("tatooine", "1_289"); // Tatooine
                    put("kessel", "1_288"); // Kessel
                    put("alderaan", "1_281"); // Alderaan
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
    public void LocationLocationLocationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("locationLocationLocation").getBlueprint();
        
        assertEquals("Location, Location, Location", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LocationLocationLocationPlayerLosesOneForceAtEndOfTheirDeployPhaseWithoutDeployingALocation() {
        var scn = GetScenario();
        //test1: Dark Side
        //test2: Light Side
        var locationLocationLocation = scn.GetDSCard("locationLocationLocation");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(locationLocationLocation);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassDeployActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment()); //test1
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertFalse(scn.AwaitingLSForceLossPayment());
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PassDeployActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment()); //test2
    }

    @Test
    public void LocationLocationLocationPlayerWhoDeployedALocationLosesNoForce() {
        var scn = GetScenario();
        var locationLocationLocation = scn.GetDSCard("locationLocationLocation");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(locationLocationLocation);
        scn.MoveCardsToDSHand(tatooine);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(tatooine);
        scn.PassAllResponses();
        scn.PassDeployActions();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(Phase.BATTLE, scn.GetCurrentPhase());
    }

    @Test
    public void LocationLocationLocationIsCanceledIfAnyPlayerDeploysThreeLocationsInATurn() {
        var scn = GetScenario();
        var locationLocationLocation = scn.GetDSCard("locationLocationLocation");
        var tatooine = scn.GetDSCard("tatooine");
        var kessel = scn.GetDSCard("kessel");
        var alderaan = scn.GetDSCard("alderaan");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(locationLocationLocation);
        scn.MoveCardsToDSHand(tatooine, kessel, alderaan);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(tatooine);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployLocation(kessel);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, locationLocationLocation);
        scn.LSPass();
        scn.DSDeployLocation(alderaan);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, locationLocationLocation);
    }
}
