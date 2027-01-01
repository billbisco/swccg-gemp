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

public class Card_8_128_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("landing", "8_77");
                    put("forest", "8_74");
                    put("speeder", "7_151");
                    put("tribesman", "8_13");
                }},
                new HashMap<>() {{
                    put("patrol", "8_128");
                    put("bunker", "8_160");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void PerimeterPatrolStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("patrol").getBlueprint();

        assertEquals("Perimeter Patrol", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void PerimeterPatrolDeploysOnBunker() {
        var scn = GetScenario();
        var patrol = scn.GetDSCard("patrol");
        var bunker = scn.GetDSCard("bunker");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToDSHand(patrol);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(patrol);
        assertTrue(scn.DSHasCardChoiceAvailable(bunker));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }

    /** Dark Side controls Bunker (or not); Light Side deploys the card to the site. Returns the Force lost. */
    private int LostAfterDeployment(VirtualTableScenario scn, boolean control, PhysicalCardImpl deployed, PhysicalCardImpl site) {
        var landing = scn.GetLSCard("landing");
        var forest = scn.GetLSCard("forest");
        var patrol = scn.GetDSCard("patrol");
        var bunker = scn.GetDSCard("bunker");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(landing);
        scn.MoveLocationToTable(forest);
        scn.AttachCardsTo(bunker, patrol);
        scn.MoveCardsToLocation(control ? bunker : scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLocation(site, stormtrooper);
        scn.MoveCardsToLSHand(deployed);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int lost = scn.GetLSLostPileCount();
        scn.LSDeployCard(deployed);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment()) scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertAtLocation(site, deployed);
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void PerimeterPatrolMakesOpponentLoseOneForceAndKeepsDeployedRebelFromMovingAndBattlingThisTurn() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var forest = scn.GetLSCard("forest");
        //test1: 1 Force
        //test2: no battle
        //test3: no move
        assertEquals(1, LostAfterDeployment(scn, true, luke, forest)); //test1
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(forest)); //test2
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(luke)); //test3
    }

    @Test
    public void PerimeterPatrolDoesNothingWhileYouDoNotControlBunker() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var forest = scn.GetLSCard("forest");

        assertEquals(0, LostAfterDeployment(scn, false, luke, forest));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(forest));
    }

    @Test
    public void PerimeterPatrolDoesNotAffectRebelLandingSiteOtherPlanetsOrNonRebels() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var landing = scn.GetLSCard("landing");
        //test1: Rebel Landing Site
        //test2: a site on another planet
        //test3: an alien
        assertEquals(0, LostAfterDeployment(scn, true, luke, landing)); //test1
        var other = GetScenario();
        assertEquals(0, LostAfterDeployment(other, true, other.GetLSCard("luke"), other.GetDSStartingLocation())); //test2
        other = GetScenario();
        assertEquals(0, LostAfterDeployment(other, true, other.GetLSCard("tribesman"), other.GetLSCard("forest"))); //test3
    }

    @Test
    public void PerimeterPatrolAffectsDeployedVehicles() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        var speeder = scn.GetLSCard("speeder");

        assertEquals(1, LostAfterDeployment(scn, true, speeder, forest));
    }
}
