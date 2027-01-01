package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_8_130_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("threepio", "1_5");
                    put("leia", "1_17");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("tracking", "8_130");
                    put("biker", "8_92");
                    put("scout", "2_90");
                    put("spy", "9_106");
                    put("trooper", "1_194");
                    put("cantina", "1_290");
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
    public void RelentlessTrackingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tracking").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void RelentlessTrackingDeploysOnOpponentsNonDroidCharacterAtSameOrAdjacentSiteAsYourScout() {
        var scn = GetScenario();
        //test1: Luke here and Leia at the adjacent Cantina
        //test2: not a droid, your own character or a character two sites or planets away
        var luke = scn.GetLSCard("luke");
        var threepio = scn.GetLSCard("threepio");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var tracking = scn.GetDSCard("tracking");
        var biker = scn.GetDSCard("biker");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, biker, luke, threepio, trooper);
        scn.MoveCardsToLocation(cantina, leia);
        scn.MoveCardsToLocation(chasm, han);
        scn.MoveCardsToDSHand(tracking);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(tracking);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, leia)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(threepio, trooper, biker, han)); //test2
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, tracking));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void RelentlessTrackingCannotDeployWithoutYourScoutNearby() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var tracking = scn.GetDSCard("tracking");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trooper, luke);
        scn.MoveCardsToDSHand(tracking);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(tracking));
    }

    /** With this scout at Luke's site Dark Side uses the Effect in the control phase and Light Side loses this much Force. */
    private void LSLosesForce(VirtualTableScenario scn, PhysicalCardImpl scout1, int amount) {
        var luke = scn.GetLSCard("luke");
        var tracking = scn.GetDSCard("tracking");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, scout1);
        scn.AttachCardsTo(luke, tracking);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(tracking);
        scn.DSChooseCard(scout1);
        scn.PassAllResponsesUntil("");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + amount, scn.GetLSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(tracking));
    }

    @Test
    public void RelentlessTrackingOpponentLosesTwoForceWithYourScoutAtSameSiteOncePerControlPhase() {
        var scn = GetScenario();
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        LSLosesForce(scn, scout, 2);
    }

    @Test
    public void RelentlessTrackingOpponentLosesThreeForceIfTheScoutIsABikerScout() {
        var scn = GetScenario();
        var biker = scn.GetDSCard("biker");

        scn.StartGame();
        LSLosesForce(scn, biker, 3);
    }

    @Test
    public void RelentlessTrackingOpponentLosesForceAtEndOfYourControlPhaseIfNotAskedBefore() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var tracking = scn.GetDSCard("tracking");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, scout);
        scn.AttachCardsTo(luke, tracking);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.PassControlActions();
        scn.PassAllResponsesUntil("Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    @Test
    public void RelentlessTrackingDoesNothingWithScoutAtAdjacentSiteOnly() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var tracking = scn.GetDSCard("tracking");
        var scout = scn.GetDSCard("scout");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scout);
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(luke, tracking);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(tracking));
        scn.PassControlActions();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
    }

    @Test
    public void RelentlessTrackingDoesNothingWhileYourScoutIsUndercover() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var tracking = scn.GetDSCard("tracking");
        var spy = scn.GetDSCard("spy");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, spy);
        scn.MakeCardGoUndercover(spy);
        scn.AttachCardsTo(luke, tracking);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(spy.isUndercover());
        assertFalse(scn.DSCardActionAvailable(tracking));
    }
}
