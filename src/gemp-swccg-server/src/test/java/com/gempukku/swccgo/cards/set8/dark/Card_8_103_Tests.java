package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_103_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("sense", "1_109");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("renz", "8_103");
                    put("scum", "8_155");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("tarkin", "1_179");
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
    public void LieutenantRenzStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("renz").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void LieutenantRenzIsPowerPlusTwoWhilePresentWithAStormtrooper() {
        var scn = GetScenario();
        //test1: no bonus with another Imperial or a stormtrooper elsewhere
        //test2: +2 with one stormtrooper, still +2 with two
        var renz = scn.GetDSCard("renz");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, renz, tarkin);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper1);
        assertEquals(2, scn.GetPower(renz)); //test1
        scn.MoveCardsToLocation(site, trooper1);
        assertEquals(2 + 2, scn.GetPower(renz)); //test2
        scn.MoveCardsToLocation(site, trooper2);
        assertEquals(2 + 2, scn.GetPower(renz));
    }

    @Test
    public void LieutenantRenzIsImmuneToAttritionLessThanNumberOfStormtroopersPresent() {
        var scn = GetScenario();
        var renz = scn.GetDSCard("renz");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var query = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, renz);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), renz), scn.epsilon);
        scn.MoveCardsToLocation(site, trooper1, trooper2);
        assertEquals(2, query.getImmunityToAttritionLessThan(scn.gameState(), renz), scn.epsilon);
        scn.MoveCardsToLocation(site, trooper3);
        assertEquals(3, query.getImmunityToAttritionLessThan(scn.gameState(), renz), scn.epsilon);
    }

    /** Leia stands with two stormtroopers at the Marketplace; Light Side holds Sense. */
    private void DSPlaysYouRebelScumOnLeia(VirtualTableScenario scn, PhysicalCardImpl renzSite) {
        var leia = scn.GetLSCard("leia");
        var sense = scn.GetLSCard("sense");
        var obiwan = scn.GetLSCard("obiwan");
        var renz = scn.GetDSCard("renz");
        var scum = scn.GetDSCard("scum");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, leia, trooper1, trooper2);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obiwan);
        scn.MoveCardsToLocation(renzSite, renz);
        scn.MoveCardsToDSHand(scum);
        scn.MoveCardsToLSHand(sense);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scum);
        scn.DSChooseCard(leia);
        scn.LSExpectDecision("You Rebel Scum");
    }

    @Test
    public void LieutenantRenzMakesYouRebelScumTargetingRebelAtSameSiteUsedAndImmuneToSense() {
        var scn = GetScenario();
        //test1: Sense may not be played
        //test2: it goes to Used Pile
        var sense = scn.GetLSCard("sense");
        var scum = scn.GetDSCard("scum");

        scn.StartGame();
        DSPlaysYouRebelScumOnLeia(scn, scn.GetDSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(sense)); //test1
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scum); //test2
    }

    @Test
    public void LieutenantRenzDoesNotHelpYouRebelScumTargetingRebelAtAnotherSite() {
        var scn = GetScenario();
        var sense = scn.GetLSCard("sense");
        var scum = scn.GetDSCard("scum");

        scn.StartGame();
        DSPlaysYouRebelScumOnLeia(scn, scn.GetLSStartingLocation());
        assertTrue(scn.LSCardPlayAvailable(sense));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scum);
    }
}
