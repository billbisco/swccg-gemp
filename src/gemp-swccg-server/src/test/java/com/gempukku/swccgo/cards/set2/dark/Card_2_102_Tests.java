package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_102_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("speeder", "1_149");
                    put("droid", "1_6");
                    put("rifle", "1_152");
                    put("luke", "1_19");
                    put("memorial", "1_45");
                    put("electrobinoculars", "1_35");
                }},
                new HashMap<>() {{
                    put("reegesk", "2_102");
                }},
                20,
                20,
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
    public void ReegeskStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("reegesk").getBlueprint();

        assertEquals("Reegesk", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THIEF);
            add(Keyword.SCAVENGER);
        }});
        assertEquals(Species.RANAT, card.getSpecies());
    }

    @Test
    public void ReegeskTakesVehicleDroidWeaponOrDeviceFromOpponentsLostPileForOneForce() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var speeder = scn.GetLSCard("speeder");
        var droid = scn.GetLSCard("droid");
        var rifle = scn.GetLSCard("rifle");
        var luke = scn.GetLSCard("luke");
        var electrobinoculars = scn.GetLSCard("electrobinoculars");
        var reegesk = scn.GetDSCard("reegesk");
        var dsSite = scn.GetDSStartingLocation();

        //test1: only vehicles, droids, weapons and devices; test2: loses 1 Force; test3: taken into own hand; test4: once each turn
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, reegesk);
        scn.MoveCardsToTopOfLSLostPile(falcon, speeder, droid, rifle, luke, electrobinoculars);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(reegesk, "Take card from Lost Pile");
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test2
        assertEquals(4, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertInHand(droid); //test3
        assertTrue(scn.GetDSHand().contains(droid)); //test3
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(reegesk)); //test4
    }

    @Test
    public void ReegeskTakenDroidMayBeDeployedAsYourOwn() {
        var scn = GetScenario();
        var droid = scn.GetLSCard("droid");
        var reegesk = scn.GetDSCard("reegesk");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, reegesk);
        scn.MoveCardsToTopOfLSLostPile(droid);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(reegesk, "Take card from Lost Pile");
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(droid, dsSite);
        assertAtLocation(dsSite, droid);
        assertEquals(VirtualTableScenario.DS, droid.getOwner());
    }

    @Test
    public void ReegeskTakesCardFromCrashSiteMemorial() {
        var scn = GetScenario();
        var droid = scn.GetLSCard("droid");
        var rifle = scn.GetLSCard("rifle");
        var memorial = scn.GetLSCard("memorial");
        var reegesk = scn.GetDSCard("reegesk");
        var dsSite = scn.GetDSStartingLocation();

        //test1: loses 1 Force; test2: taken from under the Memorial into own hand
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, reegesk);
        scn.MoveCardsToLSSideOfTable(memorial);
        scn.StackCardsOn(memorial, droid, rifle);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(reegesk, "Take card from Crash Site Memorial");
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertTrue(scn.GetDSHand().contains(droid)); //test2
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test1
    }
}
