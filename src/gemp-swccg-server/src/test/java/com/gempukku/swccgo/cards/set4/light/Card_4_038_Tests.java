package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_038_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(

                new HashMap<>() {{
                    put("han","1_011"); //(smuggler)
                    put("blues","4_038"); //Smuggler's Blues
                    put("rycar","1_063"); //Rycar Ryjerd
                    put("kessel_run","1_052");
                    put("kessel","1_126");
                    put("hoth","3_055");
                    put("luminous","9_077");
                    put("luke","1_019"); //pilot, not a smuggler
                    put("rycar2","1_063");
                    put("kessel_run_v","213_046");
                }},
                new HashMap<>() {{
                    put("ponda","1_190"); //(smuggler)
                    put("limited","1_255"); //Limited Resources
                    put("secret_plans","7_240");
                }},
                10,
                10,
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
    public void SmugglersBluesStatsAndKeywordsAreCorrect() {
        /**
         * Title: Smuggler's Blues
         * Uniqueness: Unique
         * Side: Light
         * Type: Effect
         * Subtype: Normal
         * Destiny: 3
         * Icons: Dagobah
         * Game Text: Deploy on a smuggler. May use 2 Force to cancel Limited Resources. Also, if 'trained' by
         *         Rycar Ryjerd and piloting a starship when that starship completes Kessel Run, Rycar's Run or
         *         The First Transport Is Away, any retrieved Force may be taken into hand.
         * Lore: It's the lure of easy credits. It's got a very strong appeal. Perhaps you'd understand better
         *         wearing my flight suit. It's the ultimate special modification, it's the smuggler's blues.
         * Set: Dagobah
         * Rarity: R
         */

        var scn = GetScenario();

        var card = scn.GetLSCard("blues").getBlueprint();

        assertEquals("Smuggler's Blues", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        assertEquals(ExpansionSet.DAGOBAH,card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void SmugglersBluesDeploysOnSmuggler() {
        //test1: cannot deploy on non-smuggler (rebel trooper)
        //test2: can deploy on your smuggler (han)
        //test3: can deploy on opponent's smuggler (ponda)
        //test4: after deploy, stays attached to targeted smuggler
        var scn = GetScenario();

        var blues = scn.GetLSCard("blues");
        var han = scn.GetLSCard("han");
        var rebelTrooper = scn.GetLSFiller(1);

        var ponda = scn.GetDSCard("ponda");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(blues);

        scn.MoveCardsToLocation(site, ponda, han, rebelTrooper);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(blues));
        scn.LSDeployCard(blues);
        assertFalse(scn.LSHasCardChoiceAvailable(rebelTrooper));
        assertTrue(scn.LSHasCardChoiceAvailable(han));
        assertTrue(scn.LSHasCardChoiceAvailable(ponda));
        scn.LSChooseCard(han);
        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertTrue(scn.IsAttachedTo(han, blues));
    }

    @Test
    public void SmugglersBluesMayCancelLimitedResources() {
        //test1: with 2 force available, can take optional response to cancel limited resources
        //test2: 2 force cost paid
        //test3: limited resources canceled (no force loss inflicted by limited resources)
        //test3: limited resources canceled (limited resources sent to lost pile)
        var scn = GetScenario();

        var blues = scn.GetLSCard("blues");

        var ponda = scn.GetDSCard("ponda");
        var limited = scn.GetDSCard("limited");

        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToDSHand(limited);

        scn.MoveCardsToLocation(site, ponda);
        scn.AttachCardsTo(ponda, blues);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        scn.DSPlayCard(limited);

        assertEquals(0, scn.GetLSUsedPileCount());
        assertTrue(scn.GetLSForcePileCount() >= 2); //enough to cancel
        assertTrue(scn.LSCardActionAvailable(blues, "Cancel"));
        scn.LSUseCardAction(blues,"Cancel");
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertEquals(2, scn.GetLSUsedPileCount()); //test2
        assertEquals(0, scn.GetLSLostPileCount()); //test3
        assertEquals(Zone.TOP_OF_LOST_PILE, limited.getZone()); //test4
    }

    private VirtualTableScenario kesselRunCompletedBy(boolean asPilot, boolean trained) {
        var scn = GetScenario();

        scn.StartGame();
        setUpKesselRun(scn);
        if (asPilot) {
            scn.BoardAsPilot(scn.GetLSCard("luminous"), scn.GetLSCard("han"));
        }
        else {
            scn.BoardAsPassenger(scn.GetLSCard("luminous"), scn.GetLSCard("han"));
        }
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blues"));
        if (trained) {
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("rycar"));
        }
        completeKesselRun(scn, scn.GetLSCard("han"));
        return scn;
    }

    private void setUpKesselRun(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSCard("kessel_run"));
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), scn.GetLSCard("luminous")); //has a permanent pilot
    }

    private void completeKesselRun(VirtualTableScenario scn, PhysicalCardImpl smuggler, PhysicalCardImpl... toDeployOnSmuggler) {
        var kessel_run = scn.GetLSCard("kessel_run");
        var kessel = scn.GetLSCard("kessel");
        var luminous = scn.GetLSCard("luminous");

        for (int i = 0; i < 4; ++i) {
            scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        }
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (PhysicalCardImpl card : toDeployOnSmuggler) { //deployed, so that a non-smuggler gets smuggler skill
            scn.LSDeployCard(card);
            scn.LSChooseCard(smuggler);
            scn.PassAllResponses();
            scn.DSPass();
        }
        scn.LSDeployCard(kessel_run);
        scn.LSChooseCard(kessel);
        scn.LSChooseCard(smuggler);
        scn.PassAllResponses();

        scn.PrepareDSDestiny(1); //not 0, so the starship is not lost
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(luminous, "hyperspeed");
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        scn.DSPass(); //move phase
        scn.LSPass();
        scn.LSPass(); //draw phase
        scn.DSPass();
        scn.PassAllResponses();

        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(luminous, "hyperspeed");
        scn.LSChooseCard(scn.GetLSCard("hoth"));
        scn.PassAllResponses();
    }

    @Test
    public void SmugglersBluesOffersHandForForceRetrievedByKesselRun() {
        var scn = kesselRunCompletedBy(true, true);
        int hand = scn.GetLSHandCount();
        for (int i = 0; i < 3; ++i) { //parsec 8 - parsec 5
            scn.LSExpectDecision("Choose where to retrieve");
            scn.LSChoose("Hand");
            scn.PassAllResponses();
        }
        assertEquals(hand + 3, scn.GetLSHandCount());
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void SmugglersBluesDoesNothingForSmugglerNotTrainedByRycarRyjerd() {
        var scn = kesselRunCompletedBy(true, false);
        assertTrue(scn.AwaitingDSMovePhaseActions()); //never asked where to put the Force
        assertEquals(0, scn.GetLSHandCount());
        assertEquals(2, scn.GetLSLostPileCount()); //3 of 4 retrieved, plus Kessel Run itself
    }

    @Test
    public void SmugglersBluesDoesNothingForPassenger() {
        var scn = kesselRunCompletedBy(false, true);
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertEquals(0, scn.GetLSHandCount());
        assertEquals(2, scn.GetLSLostPileCount());
    }

    @Test
    public void SmugglersBluesCannotCancelLimitedResourcesWithLessThanTwoForce() {
        var scn = GetScenario();

        var blues = scn.GetLSCard("blues");
        var limited = scn.GetDSCard("limited");

        scn.StartGame();
        scn.MoveCardsToDSHand(limited);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("ponda"));
        scn.AttachCardsTo(scn.GetDSCard("ponda"), blues);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPass();
        scn.DSPlayCard(limited);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(blues, "Cancel"));
    }

    @Test
    public void SmugglersBluesLetsEachRetrievedForceGoToUsedPileInstead() {
        var scn = kesselRunCompletedBy(true, true);
        int used = scn.GetLSUsedPileCount();
        scn.LSChoose("Used");
        scn.PassAllResponses();
        scn.LSChoose("Hand");
        scn.PassAllResponses();
        scn.LSChoose("Used");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSHandCount());
        assertEquals(used + 2, scn.GetLSUsedPileCount());
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void SmugglersBluesWorksForPilotMadeSmugglerByRycarRyjerd() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        setUpKesselRun(scn);
        scn.BoardAsPilot(scn.GetLSCard("luminous"), luke);
        scn.MoveCardsToLSHand(scn.GetLSCard("rycar"), scn.GetLSCard("blues"));
        completeKesselRun(scn, luke, scn.GetLSCard("rycar"), scn.GetLSCard("blues"));

        scn.LSExpectDecision("Choose where to retrieve");
    }

    @Test
    public void SmugglersBluesAsksOncePerForceWithTwoRycarRyjerds() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");

        scn.StartGame();
        setUpKesselRun(scn);
        scn.BoardAsPilot(scn.GetLSCard("luminous"), han);
        scn.AttachCardsTo(han, scn.GetLSCard("rycar"), scn.GetLSCard("rycar2"), scn.GetLSCard("blues"));
        completeKesselRun(scn, han);

        for (int i = 0; i < 3; ++i) {
            scn.LSChoose("Hand");
            scn.PassAllResponses();
        }
        assertEquals(3, scn.GetLSHandCount());
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void SmugglersBluesNeedsRycarRyjerdOnItsOwnSmuggler() {
        //Rycar Ryjerd trains the passenger who makes the run, not the pilot with Smuggler's Blues
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        setUpKesselRun(scn);
        scn.BoardAsPilot(scn.GetLSCard("luminous"), han);
        scn.BoardAsPassenger(scn.GetLSCard("luminous"), luke);
        scn.MoveCardsToLSHand(scn.GetLSCard("rycar"));
        scn.AttachCardsTo(han, scn.GetLSCard("blues"));
        completeKesselRun(scn, luke, scn.GetLSCard("rycar"));

        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertEquals(0, scn.GetLSHandCount());
    }

    @Test
    public void SmugglersBluesCountsTheStarshipNotWhichSmugglerAboardMakesTheKesselRun() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        setUpKesselRun(scn);
        scn.BoardAsPilot(scn.GetLSCard("luminous"), han);
        scn.BoardAsPassenger(scn.GetLSCard("luminous"), luke);
        scn.MoveCardsToLSHand(scn.GetLSCard("rycar"));
        scn.AttachCardsTo(han, scn.GetLSCard("rycar2"), scn.GetLSCard("blues"));
        completeKesselRun(scn, luke, scn.GetLSCard("rycar"));

        scn.LSExpectDecision("Choose where to retrieve");
    }

    @Test
    public void SmugglersBluesOffersNothingWhenRetrievalIsCanceled() {
        //test1: Force used for Secret Plans: still taken into hand
        //test2: refused: nothing retrieved, no choice
        for (boolean pay : new boolean[]{true, false}) {
            var scn = GetScenario();
            var han = scn.GetLSCard("han");

            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("secret_plans"));
            setUpKesselRun(scn);
            scn.BoardAsPilot(scn.GetLSCard("luminous"), han);
            scn.AttachCardsTo(han, scn.GetLSCard("rycar"), scn.GetLSCard("blues"));
            scn.LSActivateForceCheat(6);
            completeKesselRun(scn, han);

            scn.LSExpectDecision("to proceed with Force retrieval");
            if (pay) {
                scn.LSChooseYes();
                scn.PassAllResponses();
                scn.LSExpectDecision("Choose where to retrieve"); //test1
            }
            else {
                scn.LSChooseNo();
                scn.PassAllResponses();
                assertTrue(scn.AwaitingDSMovePhaseActions()); //test2
                assertEquals(0, scn.GetLSHandCount());
                assertEquals(5, scn.GetLSLostPileCount()); //4 and Kessel Run
            }
        }
    }

    @Test
    public void SmugglersBluesDoesNothingForVirtualKesselRunWhichNoStarshipCompletes() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var kessel = scn.GetLSCard("kessel");
        var kessel_run_v = scn.GetLSCard("kessel_run_v");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSHand(kessel_run_v);
        scn.MoveCardsToLocation(kessel, scn.GetLSCard("luminous"));
        scn.BoardAsPilot(scn.GetLSCard("luminous"), han);
        scn.AttachCardsTo(han, scn.GetLSCard("rycar"), scn.GetLSCard("blues"));
        for (int i = 0; i < 4; ++i) {
            scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSReserveDeck());
        }

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(6);
        scn.LSDeployCard(kessel_run_v);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertEquals(2, scn.GetStackedCards(kessel_run_v).size());

        scn.SkipToPhase(Phase.MOVE);
        scn.PassMoveActions();
        scn.LSChooseCard(scn.GetStackedCards(kessel_run_v).get(0));
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.MOVE);
        scn.PassMoveActions();
        scn.PassAllResponses();

        System.err.println("XX "+scn.GetCurrentPhase()+scn.DescribeDecision(scn.DS)+scn.DescribeDecision(scn.LS));
        assertEquals(Zone.OUT_OF_PLAY, kessel_run_v.getZone());
        assertEquals(0, scn.GetLSLostPileCount()); //4 retrieved without a choice
        assertEquals(0, scn.GetLSHandCount());
    }
}
