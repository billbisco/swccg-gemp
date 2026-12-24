package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_078_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fire", "6_78");
                    put("amidala", "14_25");
                    put("tycho", "9_30");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("scout", "8_171");
                    put("walker", "3_157");
                    put("bantha", "1_307");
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
    public void UnfriendlyFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fire").getBlueprint();

        assertEquals("Unfriendly Fire", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side wins a battle at the Marketplace; Dark Side forfeits the vehicle. */
    private void ForfeitVehicle(VirtualTableScenario scn, PhysicalCardImpl vehicle) {
        var fire = scn.GetLSCard("fire");
        var amidala = scn.GetLSCard("amidala");
        var tycho = scn.GetLSCard("tycho");
        var wedge = scn.GetLSCard("wedge");
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(fire);
        scn.MoveCardsToLocation(dsLocation, vehicle, scn.GetDSFiller(1), amidala, tycho, wedge, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(lsLocation, scn.GetDSFiller(2));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(vehicle);
        scn.LSExpectDecision("ptional responses");
    }

    @Test
    public void UnfriendlyFireAllCardsAtSiteWithDrawnDestinyAreLost() {
        var scn = GetScenario();
        //test1: Stormtrooper and Rebel Trooper (destiny 1) are lost
        //test2: cards with another destiny stay, and so does a Stormtrooper elsewhere
        var fire = scn.GetLSCard("fire");
        var amidala = scn.GetLSCard("amidala");
        var tycho = scn.GetLSCard("tycho");
        var wedge = scn.GetLSCard("wedge");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        ForfeitVehicle(scn, scout);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(fire);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSFiller(1), scn.GetLSFiller(1)));
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSFiller(1), scn.GetLSFiller(1)); //test1
        assertAtLocation(dsLocation, amidala, tycho, wedge); //test2
        assertAtLocation(lsLocation, scn.GetDSFiller(2));
    }

    @Test
    public void UnfriendlyFireMayBePlayedWhenATATIsLost() {
        var scn = GetScenario();
        var fire = scn.GetLSCard("fire");
        var walker = scn.GetDSCard("walker");

        scn.StartGame();
        ForfeitVehicle(scn, walker);
        assertTrue(scn.LSCardPlayAvailable(fire));
    }

    @Test
    public void UnfriendlyFireMayNotBePlayedWhenAnotherVehicleIsLost() {
        var scn = GetScenario();
        var fire = scn.GetLSCard("fire");
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        ForfeitVehicle(scn, bantha);
        assertFalse(scn.LSCardPlayAvailable(fire));
    }
}
