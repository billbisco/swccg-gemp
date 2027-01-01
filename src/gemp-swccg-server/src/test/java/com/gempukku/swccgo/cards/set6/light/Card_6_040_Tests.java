package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_6_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sicsix", "6_40");
                    put("corridor", "7_114");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("nabrun", "1_97");
                }},
                new HashMap<>() {{
                    put("imperialpilot", "1_180");
                    put("imperialpilot2", "1_180");
                    put("stormtrooper", "1_194");
                    put("helrot", "1_243");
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
    public void SicSixStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sicsix").getBlueprint();

        assertEquals("Sic-Six", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SICSIX, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SicSixSubtractsTwoFromForfeitOfOpponentsPilotsAtSameSite() {
        var scn = GetScenario();
        var sicsix = scn.GetLSCard("sicsix");
        var luke = scn.GetLSCard("luke");
        var imperialpilot = scn.GetDSCard("imperialpilot");
        var imperialpilot2 = scn.GetDSCard("imperialpilot2");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        //test1: opponent's pilot
        //test2: not another character, not your own pilot, not at another site
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), sicsix, imperialpilot, stormtrooper, luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), imperialpilot2);
        assertEquals(2 - 2, scn.GetForfeit(imperialpilot)); //test1
        assertEquals(2, scn.GetForfeit(stormtrooper)); //test2
        assertEquals(7, scn.GetForfeit(luke));
        assertEquals(2, scn.GetForfeit(imperialpilot2));
    }

    /** Three sites are on table: Chasm Walkway, the adjacent North Corridor with Sic-Six (or without) and Marketplace. */
    private void Setup(VirtualTableScenario scn, boolean sicSix) {
        var sicsix = scn.GetLSCard("sicsix");
        var corridor = scn.GetLSCard("corridor");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        if (sicSix) scn.MoveCardsToLocation(corridor, sicsix);
        assertTrue(scn.IsAdjacentTo(scn.GetLSStartingLocation(), corridor));
    }

    @Test
    public void SicSixKeepsOpponentFromUsingElisHelrotToOrFromSameOrAdjacentSite() {
        var scn = GetScenario();
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var helrot = scn.GetDSCard("helrot");
        //test1: from the adjacent site
        //test2: to it
        //test3: without Sic-Six there
        Setup(scn, true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), stormtrooper);
        scn.MoveCardsToDSHand(helrot);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(helrot)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(helrot)); //test2
        var other = GetScenario();
        Setup(other, false);
        other.MoveCardsToLocation(other.GetLSStartingLocation(), other.GetDSCard("stormtrooper"));
        other.MoveCardsToDSHand(other.GetDSCard("helrot"));
        other.SkipToPhase(Phase.CONTROL);
        assertTrue(other.DSCardPlayAvailable(other.GetDSCard("helrot"))); //test3
    }

    @Test
    public void SicSixKeepsYouFromUsingNabrunLeidsToSameSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var nabrun = scn.GetLSCard("nabrun");
        //test1: from Marketplace every other site is too close to Sic-Six
        //test2: without Sic-Six there
        Setup(scn, true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.MoveCardsToLSHand(nabrun);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(nabrun)); //test1
        var other = GetScenario();
        Setup(other, false);
        other.MoveCardsToLocation(other.GetDSStartingLocation(), other.GetLSCard("trooper"));
        other.MoveCardsToLSHand(other.GetLSCard("nabrun"));
        other.SkipToLSTurn(Phase.CONTROL);
        assertTrue(other.LSCardPlayAvailable(other.GetLSCard("nabrun"))); //test2
    }
}
