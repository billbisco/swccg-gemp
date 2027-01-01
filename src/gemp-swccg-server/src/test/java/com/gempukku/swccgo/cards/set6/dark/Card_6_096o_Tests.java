package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_096o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("barada", "6_96o");
                    put("chamber", "6_162");
                    put("cavern", "6_165");
                    put("jabba", "6_109");
                    put("skiff", "6_173");
                    put("weequay", "6_133");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void BaradaPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("barada").getBlueprint();

        assertEquals("Barada", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BaradaPrintedDeploysOnlyToJabbasPalaceSite() {
        var scn = GetScenario();
        var barada = scn.GetDSCard("barada");
        var chamber = scn.GetDSCard("chamber");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToDSHand(barada);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(barada);
        assertFalse(scn.DSHasCardChoiceAvailable(dsSite));
        scn.DSChooseCard(chamber);
        scn.PassAllResponses();
        assertAtLocation(chamber, barada);
    }

    @Test
    public void BaradaPrintedPowerDependsOnSiteAndOnJabbaBeingOnTable() {
        var scn = GetScenario();
        var barada = scn.GetDSCard("barada");
        var chamber = scn.GetDSCard("chamber");
        var cavern = scn.GetDSCard("cavern");
        var jabba = scn.GetDSCard("jabba");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: not at a Tatooine site; test2: another Tatooine site; test3: Jabba's Palace site; test4: with Jabba on table
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(lsSite, barada);
        assertEquals(0, scn.GetPower(barada)); //test1
        scn.MoveCardsToLocation(dsSite, barada);
        assertEquals(4, scn.GetPower(barada)); //test2
        scn.MoveCardsToLocation(cavern, barada);
        assertEquals(4, scn.GetPower(barada)); //test3
        scn.MoveCardsToLocation(chamber, jabba);
        assertEquals(6, scn.GetPower(barada)); //test4
        scn.MoveCardsToLocation(dsSite, barada);
        assertEquals(4, scn.GetPower(barada));
    }

    @Test
    public void BaradaPrintedMayPlaceTransportVehicleJustLostFromSameSiteInUsedPile() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var barada = scn.GetDSCard("barada");
        var skiff = scn.GetDSCard("skiff");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, barada, skiff, luke, chewie);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(skiff);
        scn.LSPass();
        scn.DSUseCardAction(barada, "Used Pile");
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(skiff));
    }
}
