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

public class Card_2_115_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                    put("calamari", "9_79");
                }},
                new HashMap<>() {{
                    put("card", "2_115");
                    put("destroyer", "1_302");
                    put("tyrant", "3_153");
                    put("stinger", "10_49");
                }},
                15, 15,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TractorBeamStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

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
        }});
    }

    @Test
    public void TractorBeamDeploysOnYourStarDestroyerForTwoForce() {
        var scn = GetScenario();
        //test1: not on another starship
        var beam = scn.GetDSCard("card");
        var destroyer = scn.GetDSCard("destroyer");
        var tyrant = scn.GetDSCard("tyrant");
        var stinger = scn.GetDSCard("stinger");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer, tyrant, stinger);
        scn.MoveCardsToDSHand(beam);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(beam);
        assertTrue(scn.DSHasCardChoicesAvailable(destroyer, tyrant));
        assertFalse(scn.DSHasCardChoiceAvailable(stinger)); //test1
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(destroyer, beam));
        assertEquals(2, before - scn.GetDSForcePileCount());
    }

    /** Battles at Dantooine and stops where the Tractor Beam would be offered. */
    private void BattleWithBeam(VirtualTableScenario scn, PhysicalCardImpl... opponents) {
        var system = scn.GetDSStartingLocation();
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveCardsToLocation(system, destroyer, scn.GetDSCard("tyrant"));
        scn.MoveCardsToLocation(system, opponents);
        scn.AttachCardsTo(destroyer, scn.GetDSCard("card"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToDamageSegment(false);
        if (scn.AwaitingLSBattleDamagePayment()) {
            scn.LSPayRemainingBattleDamageFromReserveDeck();
        }
    }

    @Test
    public void TractorBeamCapturesStarshipWhenDestinyExceedsDefenseValueForTwoForce() {
        var scn = GetScenario();
        //test1: X-wing (maneuver 4) against destiny 5
        //test2: uses 2 Force
        var xwing = scn.GetLSCard("xwing");
        BattleWithBeam(scn, xwing);
        int before = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(VirtualTableScenario.DS, xwing.getOwner()); //test1
        assertEquals(2, before - scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void TractorBeamDoesNotCaptureStarshipWhenDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        BattleWithBeam(scn, xwing);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(VirtualTableScenario.LS, xwing.getOwner());
        assertAtLocation(scn.GetDSStartingLocation(), xwing);
    }

    @Test
    public void TractorBeamMayNotTargetMonCalamariStarCruiser() {
        var scn = GetScenario();
        //test1: with a Corellian Corvette there too, only that one is a legal target
        var corvette = scn.GetLSCard("corvette");
        var calamari = scn.GetLSCard("calamari");
        BattleWithBeam(scn, corvette, calamari);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(VirtualTableScenario.DS, corvette.getOwner()); //test1
        assertEquals(VirtualTableScenario.LS, calamari.getOwner());
    }

    @Test
    public void TractorBeamMayNotBeUsedWithoutTwoForce() {
        var scn = GetScenario();
        BattleWithBeam(scn, scn.GetLSCard("xwing"));
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card")));

        var scn2 = GetScenario();
        BattleWithBeamAndForce(scn2, 1);
        assertFalse(scn2.DSAnyDecisionsAvailable() && scn2.DSCardActionAvailable(scn2.GetDSCard("card")));
    }

    private void BattleWithBeamAndForce(VirtualTableScenario scn, int remaining) {
        var system = scn.GetDSStartingLocation();
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveCardsToLocation(system, destroyer, scn.GetLSCard("xwing"));
        scn.AttachCardsTo(destroyer, scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.DrainDSForcePileTo(remaining);
        scn.SkipToDamageSegment(false);
        if (scn.AwaitingLSBattleDamagePayment()) {
            scn.LSPayRemainingBattleDamageFromReserveDeck();
        }
    }
}
