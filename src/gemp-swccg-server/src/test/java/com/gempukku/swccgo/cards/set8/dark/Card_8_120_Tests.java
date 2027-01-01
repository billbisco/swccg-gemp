package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_120_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("door", "8_120");
                    put("backdoor", "8_159");
                    put("bunker", "8_160");
                    put("platform", "8_166");
                    put("warrior", "1_194");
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
    public void ClosedDoorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("door").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(7, card.getDestiny(), scn.epsilon);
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
    }

    private void PutEndorSitesOnTable(VirtualTableScenario scn) {
        var backdoor = scn.GetDSCard("backdoor");
        var bunker = scn.GetDSCard("bunker");
        var platform = scn.GetDSCard("platform");
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(backdoor);
        scn.MoveLocationToTable(platform);
        assertTrue(scn.IsAdjacentTo(platform, bunker));
    }

    @Test
    public void ClosedDoorDeploysOnBackDoorOnlyAndIsImmuneToAlter() {
        var scn = GetScenario();
        var door = scn.GetDSCard("door");
        var backdoor = scn.GetDSCard("backdoor");

        scn.StartGame();
        PutEndorSitesOnTable(scn);
        scn.MoveCardsToDSHand(door);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(door);
        assertTrue(scn.DSHasCardChoiceAvailable(backdoor));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(backdoor);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(backdoor, door));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), door, Title.Alter));
    }

    @Test
    public void ClosedDoorStopsOpponentFromDeployingToBunker() {
        var scn = GetScenario();
        //test1: Light Side may still deploy to Back Door, but not to Bunker
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var door = scn.GetDSCard("door");
        var backdoor = scn.GetDSCard("backdoor");
        var bunker = scn.GetDSCard("bunker");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        PutEndorSitesOnTable(scn);
        scn.AttachCardsTo(backdoor, door);
        scn.MoveCardsToLocation(backdoor, warrior, luke);
        scn.MoveCardsToLocation(bunker, trooper);
        scn.MoveCardsToLSHand(trooper2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(trooper2);
        assertTrue(scn.LSHasCardChoiceAvailable(backdoor)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(bunker));
    }

    @Test
    public void ClosedDoorDoesNotStopYouFromMovingToBunker() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var door = scn.GetDSCard("door");
        var backdoor = scn.GetDSCard("backdoor");
        var bunker = scn.GetDSCard("bunker");
        var platform = scn.GetDSCard("platform");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        PutEndorSitesOnTable(scn);
        scn.AttachCardsTo(backdoor, door);
        scn.MoveCardsToLocation(platform, warrior, luke);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(warrior, "landspeed");
        assertTrue(scn.DSHasCardChoiceAvailable(bunker));
    }

    @Test
    public void ClosedDoorStopsOpponentFromMovingToBunker() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var door = scn.GetDSCard("door");
        var backdoor = scn.GetDSCard("backdoor");
        var bunker = scn.GetDSCard("bunker");
        var platform = scn.GetDSCard("platform");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        PutEndorSitesOnTable(scn);
        scn.AttachCardsTo(backdoor, door);
        scn.MoveCardsToLocation(platform, warrior, luke);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        scn.LSUseCardAction(luke, "landspeed");
        assertFalse(scn.LSHasCardChoiceAvailable(bunker));
    }

    @Test
    public void ClosedDoorIsCanceledWhenOpponentControlsBackDoor() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var door = scn.GetDSCard("door");
        var backdoor = scn.GetDSCard("backdoor");

        scn.StartGame();
        PutEndorSitesOnTable(scn);
        scn.AttachCardsTo(backdoor, door);
        scn.MoveCardsToLocation(backdoor, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, door);
    }

    @Test
    public void ClosedDoorIsCanceledWhenOpponentControlsLandingPlatform() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var door = scn.GetDSCard("door");
        var backdoor = scn.GetDSCard("backdoor");
        var platform = scn.GetDSCard("platform");

        scn.StartGame();
        PutEndorSitesOnTable(scn);
        scn.AttachCardsTo(backdoor, door);
        scn.MoveCardsToLocation(platform, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, door);
    }

    @Test
    public void ClosedDoorIsNotCanceledWhileOpponentOnlyOccupiesBackDoorOrControlsBunker() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var door = scn.GetDSCard("door");
        var backdoor = scn.GetDSCard("backdoor");
        var bunker = scn.GetDSCard("bunker");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        PutEndorSitesOnTable(scn);
        scn.AttachCardsTo(backdoor, door);
        scn.MoveCardsToLocation(backdoor, luke, warrior);
        scn.MoveCardsToLocation(bunker, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(backdoor, door));
    }

    @Test
    public void ClosedDoorIsCanceledWhenYouInitiateForceDrainAtBunker() {
        var scn = GetScenario();
        var door = scn.GetDSCard("door");
        var backdoor = scn.GetDSCard("backdoor");
        var bunker = scn.GetDSCard("bunker");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        PutEndorSitesOnTable(scn);
        scn.AttachCardsTo(backdoor, door);
        scn.MoveCardsToLocation(bunker, warrior);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(bunker);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, door);
    }

    @Test
    public void ClosedDoorIsNotCanceledWhenYouInitiateForceDrainElsewhere() {
        var scn = GetScenario();
        var door = scn.GetDSCard("door");
        var backdoor = scn.GetDSCard("backdoor");
        var platform = scn.GetDSCard("platform");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        PutEndorSitesOnTable(scn);
        scn.AttachCardsTo(backdoor, door);
        scn.MoveCardsToLocation(platform, warrior);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(platform);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(backdoor, door));
    }
}
