package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yotts", "11_15");
                    put("failure", "7_70");
                    put("ride", "8_52");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("walker", "3_155");
                    put("tempest2", "8_171");
                    put("tempest", "8_171");
                    put("vader", "1_168");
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
    public void YottsOrrenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("yotts").getBlueprint();

        assertEquals("Yotts Orren", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NIKTO, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void YottsOrrenAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var yotts = scn.GetLSCard("yotts");
        var speeder = scn.GetLSCard("speeder");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, speeder);
        int power = speeder.getBlueprint().getPower().intValue();
        scn.BoardAsPilot(speeder, yotts);
        assertEquals(power + 2, scn.GetPower(speeder));
    }

    @Test
    public void YottsOrrenOpponentsCombatVehiclesAtSameSiteAreEachPowerMinusTwo() {
        var scn = GetScenario();
        //test1: each combat vehicle of opponent's there; nothing else
        //test2: not one at another site
        var yotts = scn.GetLSCard("yotts");
        var speeder = scn.GetLSCard("speeder");
        var walker = scn.GetDSCard("walker");
        var tempest2 = scn.GetDSCard("tempest2");
        var tempest = scn.GetDSCard("tempest");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, yotts, walker, tempest, vader, speeder);
        scn.MoveCardsToLocation(lsLocation, tempest2);
        assertEquals(6 - 2, scn.GetPower(walker)); //test1
        assertEquals(tempest.getBlueprint().getPower() - 2, scn.GetPower(tempest), scn.epsilon);
        assertEquals(6, scn.GetPower(vader));
        assertEquals(speeder.getBlueprint().getPower(), scn.GetPower(speeder), scn.epsilon);
        assertEquals(tempest.getBlueprint().getPower(), scn.GetPower(tempest2), scn.epsilon); //test2
    }

    @Test
    public void YottsOrrenTakesMechanicalFailureAndFreeRideIntoHandOncePerGame() {
        var scn = GetScenario();
        var yotts = scn.GetLSCard("yotts");
        var failure = scn.GetLSCard("failure");
        var ride = scn.GetLSCard("ride");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, yotts);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(failure, ride);
        scn.LSUseCardAction(yotts);
        scn.LSChooseCards(failure, ride);
        scn.PassAllResponses();
        assertInHand(failure, ride);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(yotts));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(yotts));
    }

    @Test
    public void YottsOrrenMayTakeOnlyOneOfMechanicalFailureAndFreeRide() {
        var scn = GetScenario();
        var yotts = scn.GetLSCard("yotts");
        var failure = scn.GetLSCard("failure");
        var ride = scn.GetLSCard("ride");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, yotts);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(failure, ride);
        scn.LSUseCardAction(yotts);
        scn.LSChooseCard(ride);
        scn.LSChooseCard(ride); // confirms the choice of one card
        scn.PassAllResponses();
        assertInHand(ride);
        assertInZone(Zone.RESERVE_DECK, failure);
    }
}
