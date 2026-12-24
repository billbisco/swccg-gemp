package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_52_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ride", "8_52");
                    put("bike", "8_83");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("dsbike", "8_169");
                    put("dsbike2", "8_169");
                    put("warrior", "1_194");
                    put("droid", "1_193");
                    put("droid2", "1_193");
                    put("skiff", "6_173");
                    put("dewback", "7_312");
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
    public void FreeRideStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ride").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void FreeRideStealsOpponentsVehicleAtLocationYouControl() {
        var scn = GetScenario();
        //test1: not your own speeder bike or another vehicle
        //test2: the speeder bike changes hands
        var ride = scn.GetLSCard("ride");
        var bike = scn.GetLSCard("bike");
        var luke = scn.GetLSCard("luke");
        var dsbike = scn.GetDSCard("dsbike");
        var dsbike2 = scn.GetDSCard("dsbike2");
        var dewback = scn.GetDSCard("dewback");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, bike, dsbike, dsbike2, dewback);
        scn.MoveCardsToLSHand(ride);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(ride, "Steal vehicle");
        assertTrue(scn.LSHasCardChoicesAvailable(dsbike, dsbike2));
        assertFalse(scn.LSHasCardChoiceAvailable(bike)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(dewback));
        scn.LSChooseCard(dsbike);
        scn.PassAllResponses();
        assertEquals(scn.LS, dsbike.getOwner()); //test2
        assertAtLocation(scn.GetDSStartingLocation(), dsbike);
        assertInZone(Zone.USED_PILE, ride);
    }

    @Test
    public void FreeRideCannotStealAtLocationYouDoNotControlOrYourOwnVehicle() {
        var scn = GetScenario();
        var ride = scn.GetLSCard("ride");
        var bike = scn.GetLSCard("bike");
        var luke = scn.GetLSCard("luke");
        var dsbike = scn.GetDSCard("dsbike");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, warrior, dsbike);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bike, scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(ride);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(ride, "Steal vehicle"));
    }

    @Test
    public void FreeRideStealsVehicleRandomlySelectedFromOpponentsHand() {
        var scn = GetScenario();
        var ride = scn.GetLSCard("ride");
        var dsbike = scn.GetDSCard("dsbike");

        scn.StartGame();
        scn.MoveCardsToDSHand(dsbike);
        scn.MoveCardsToLSHand(ride);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(ride, "Reveal random card");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(scn.LS, dsbike.getOwner());
        assertTrue(scn.GetLSHand().contains(dsbike));
        assertEquals(0, scn.GetDSHandCount());
    }

    @Test
    public void FreeRideMakesCharactersAboardStolenVehicleLost() {
        var scn = GetScenario();
        var ride = scn.GetLSCard("ride");
        var luke = scn.GetLSCard("luke");
        var skiff = scn.GetDSCard("skiff");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, skiff);
        scn.BoardAsPassenger(skiff, droid);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), droid2);
        scn.MoveCardsToLSHand(ride);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(ride, "Steal vehicle");
        scn.LSChooseCard(skiff);
        scn.PassAllResponses();
        assertEquals(scn.LS, skiff.getOwner());
        assertAtLocation(site, skiff, luke);
        assertInZone(Zone.TOP_OF_LOST_PILE, droid);
        assertAtLocation(scn.GetLSStartingLocation(), droid2);
    }
}
