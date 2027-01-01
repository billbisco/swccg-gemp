package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_111_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("cruiser", "9_79");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("beam", "2_111");
                    put("deathstar", "2_143");
                    put("bay327", "1_285");
                    put("bay94", "1_291");
                    put("advanced", "1_303");
                    put("tie", "1_304");
                    put("destroyer", "2_155");
                    put("vanguard", "2_154");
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
    public void DeathStarTractorBeamStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("beam").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TRACTOR_BEAM);
            add(Keyword.DEPLOYS_ON_SITE);
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void DeathStarTractorBeamDeploysForTwoForceOnDockingBay327Only() {
        var scn = GetScenario();
        var beam = scn.GetDSCard("beam");
        var bay327 = scn.GetDSCard("bay327");
        var bay94 = scn.GetDSCard("bay94");

        scn.StartGame();
        scn.MoveLocationToTable(bay327);
        scn.MoveLocationToTable(bay94);
        scn.MoveCardsToDSHand(beam);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(beam);
        assertTrue(scn.DSHasCardChoicesNotAvailable(bay94, scn.GetDSStartingLocation()));
        scn.DSChooseCard(bay327);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bay327, beam));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** A TIE Advanced and a TIE Fighter battle an X-wing of the same power; the battle comes to its end. */
    private void FightEvenBattleAt(VirtualTableScenario scn, PhysicalCardImpl system) {
        var beam = scn.GetDSCard("beam");
        var bay327 = scn.GetDSCard("bay327");
        var advanced = scn.GetDSCard("advanced");
        var tie = scn.GetDSCard("tie");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveLocationToTable(bay327);
        scn.AttachCardsTo(bay327, beam);
        scn.MoveCardsToLocation(system, advanced, tie, xwing);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
    }

    @Test
    public void DeathStarTractorBeamCapturesOpponentsStarshipAtEndOfBattleWhenTotalDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: costs 2 Force
        //test2: 3 + 2 against maneuver 4; the captured X-wing has no character aboard, so Dark Side takes it over at once
        var xwing = scn.GetLSCard("xwing");
        var beam = scn.GetDSCard("beam");
        var deathstar = scn.GetDSCard("deathstar");

        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        FightEvenBattleAt(scn, deathstar);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(beam, "Use tractor beam");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test1
        assertTrue(xwing.isStolen()); //test2
    }

    @Test
    public void DeathStarTractorBeamDoesNotCaptureWhenTotalDestinyOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var beam = scn.GetDSCard("beam");
        var deathstar = scn.GetDSCard("deathstar");

        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        FightEvenBattleAt(scn, deathstar);
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(beam, "Use tractor beam");
        scn.PassAllResponses();
        assertFalse(xwing.isStolen());
        assertAtLocation(deathstar, xwing);
    }

    @Test
    public void DeathStarTractorBeamDoesNothingAfterBattleAtAnotherSystem() {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var beam = scn.GetDSCard("beam");
        var deathstar = scn.GetDSCard("deathstar");

        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(yavin);
        FightEvenBattleAt(scn, yavin);
        assertTrue(scn.AwaitingLSBattlePhaseActions());
        assertInZone(Zone.ATTACHED, beam);
    }

    @Test
    public void DeathStarTractorBeamMayNotTargetMonCalamariStarCruiser() {
        var scn = GetScenario();
        //test1: the X-wing is the only possible target; captured without a character aboard, it is taken over at once
        var xwing = scn.GetLSCard("xwing");
        var cruiser = scn.GetLSCard("cruiser");
        var beam = scn.GetDSCard("beam");
        var deathstar = scn.GetDSCard("deathstar");
        var destroyer = scn.GetDSCard("destroyer");
        var vanguard = scn.GetDSCard("vanguard");

        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveCardsToLocation(deathstar, cruiser, destroyer, vanguard);
        FightEvenBattleAt(scn, deathstar);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(beam, "Use tractor beam");
        scn.PassAllResponses();
        assertTrue(xwing.isStolen()); //test1
        assertFalse(cruiser.isStolen());
    }
}
