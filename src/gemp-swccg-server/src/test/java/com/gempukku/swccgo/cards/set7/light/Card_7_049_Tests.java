package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("uutkik", "7_49");
                    put("yavin", "1_137");
                }},
                new HashMap<>() {{
                    put("crawler", "1_309");
                    put("rifle", "1_312");
                    put("comlink", "1_201");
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
    public void UutkikStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("uutkik").getBlueprint();

        assertEquals("Uutkik", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.JAWA, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THIEF);
        }});
    }

    @Test
    public void UutkikDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var uutkik = scn.GetLSCard("uutkik");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLSHand(uutkik);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(uutkik);
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(dsLocation);
        scn.PassAllResponses();
        assertAtLocation(dsLocation, uutkik);
    }

    @Test
    public void UutkikStealsCardIntoHandFromOpponentsLostPileForOneForceOncePerControlPhase() {
        var scn = GetScenario();
        //test1: a transport vehicle, character weapon or device; not a character
        //test2: loses 1 Force, takes the card, once this phase
        var uutkik = scn.GetLSCard("uutkik");
        var crawler = scn.GetDSCard("crawler");
        var rifle = scn.GetDSCard("rifle");
        var comlink = scn.GetDSCard("comlink");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, uutkik);
        scn.MoveCardsToTopOfDSLostPile(crawler, rifle, comlink, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(uutkik);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, rifle); //test2
        assertEquals(scn.LS, rifle.getOwner());
        assertEquals(1, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(uutkik));
    }

    @Test
    public void UutkikMayNotStealDuringOpponentsControlPhase() {
        var scn = GetScenario();
        var uutkik = scn.GetLSCard("uutkik");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, uutkik);
        scn.MoveCardsToTopOfDSLostPile(rifle);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(uutkik));
    }
}
