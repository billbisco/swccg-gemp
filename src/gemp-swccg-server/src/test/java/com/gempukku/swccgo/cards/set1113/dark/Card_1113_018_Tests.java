package com.gempukku.swccgo.cards.set1113.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class Card_1113_018_Tests {
    private static final String RETRIEVE = "Retrieve 2 Force";

    private VirtualTableScenario Started() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("r2", "2_14", "luke", "1_19", "han", "1_11")),
                new HashMap<>(Map.of("prison", "1113_18", "trooper", "1_194", "bounty", "5_125", "ig88", "109_11")),
                40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("prison"));
        return scn;
    }

    private VirtualTableScenario EscortToPrison(String captiveName) {
        var scn = Started();
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSCard("prison"), trooper);
        scn.CaptureCardWith(trooper, scn.GetLSCard(captiveName));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSActionAvailable("Deliver captive to prison"));
        scn.DSChooseAction("Deliver captive to prison");
        return scn;
    }

    /** Passes responses until the Dungeon retrieve is offered (true) or the delivery has resolved (false). */
    private boolean ReachReward(VirtualTableScenario scn) {
        var prison = scn.GetDSCard("prison");
        for (int step = 0; step < 14; step++) {
            if (scn.DSDecisionAvailable("optional response") && scn.DSCardActionAvailable(prison, RETRIEVE)) return true;
            if (scn.LSDecisionAvailable("optional response")) scn.LSPass();
            else if (scn.DSDecisionAvailable("optional response")) scn.DSPass();
            else if (scn.AwaitingDSMovePhaseActions() || scn.AwaitingLSMovePhaseActions()) return false;
            else fail("Unexpected delivery decision: " + scn.GetCurrentDecision().getText());
        }
        fail("Delivery never resolved");
        return false;
    }

    @Test
    public void ImprisoningACaptiveWithoutABountyHereMayRetrieveTwoForce() {
        var scn = EscortToPrison("luke");
        assertTrue(ReachReward(scn));
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("prison"), RETRIEVE);
        scn.PassAllResponses();
        assertEquals(lost - 2, scn.GetDSLostPileCount());
        assertTrue(scn.GetLSCard("luke").isImprisoned());
        assertEquals(scn.GetDSCard("prison"), scn.GetLSCard("luke").getAttachedTo());
    }

    @Test
    public void DungeonPrisonRewardMayBeDeclined() {
        var scn = EscortToPrison("luke");
        assertTrue(ReachReward(scn));
        int lost = scn.GetDSLostPileCount();
        scn.PassAllResponses();
        assertEquals(lost, scn.GetDSLostPileCount());
        assertTrue(scn.GetLSCard("luke").isImprisoned());
    }

    @Test
    public void DungeonPrisonGivesNoRewardForCaptiveWithAnyBountyCard() {
        var scn = Started();
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSCard("prison"), trooper);
        scn.CaptureCardWith(trooper, scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetDSCard("bounty"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSChooseAction("Deliver captive to prison");
        assertFalse(ReachReward(scn));
        assertTrue(scn.GetLSCard("luke").isImprisoned());
    }

    @Test
    public void DungeonPrisonRewardsImprisoningACharacterCapturedHere() {
        var scn = Started();
        var prison = scn.GetDSCard("prison");
        scn.MoveCardsToLocation(prison, scn.GetDSCard("ig88"), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(prison);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("ig88"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.DSChooseOption("Imprison");
        for (int i = 0; i < 10 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(prison, RETRIEVE)); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(prison, RETRIEVE);
        scn.PassAllResponses();
        assertEquals(lost - 2, scn.GetDSLostPileCount());
        assertTrue(scn.GetLSCard("luke").isImprisoned());
    }

    @Test
    public void DungeonPrisonLetsLightSideReleaseImprisonedCaptiveInsteadOfForceDraining() {
        var scn = EscortToPrison("luke");
        ReachReward(scn);
        scn.PassAllResponses();
        var prison = scn.GetDSCard("prison");
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(prison, scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(prison, "Release an imprisoned captive");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("luke").isCaptive());
        assertTrue(scn.CardsAtLocation(prison, scn.GetLSCard("luke")));
        scn.DSPass();
        assertFalse(scn.LSForceDrainAvailable(prison));
    }

    @Test
    public void DungeonPrisonDoesNotLetLightSideReleaseCaptiveWithoutControl() {
        var scn = EscortToPrison("luke");
        ReachReward(scn);
        scn.PassAllResponses();
        scn.MoveCardsToLocation(scn.GetDSCard("prison"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("prison")));
    }
}
