package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Agents Of Black Sun / Vengeance Of The Dark Prince */
public class Card_10_029_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "10_29"); // Agents Of Black Sun
                put("city", "7_277"); // Coruscant: Imperial City
                put("xizor", "10_45"); // Prince Xizor
                put("coruscant", "7_275"); // Coruscant
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("jess", "6_21"); // Jess
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("bossk", "4_92"); // Bossk
                    put("rystall", "7_200"); // Rystall
                    put("labria", "1_184"); // Labria
                    put("ponda", "1_190"); // Ponda Baba
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("slave1", "5_177"); // Slave I
                    put("tie", "1_304"); // TIE Fighter
                    put("droid", "1_193"); // R4-M9 (Arfour-Emmnine)
                    put("bounty", "5_113"); // Bounty
                    put("scan", "1_266"); // Scanning Crew
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("wastes", "1_293"); // Tatooine: Jundland Wastes
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AgentsOfBlackSunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("Agents Of Black Sun", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Starts the game, then puts Xizor at a battleground site so that the Objective flips. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    /** Leaves the control phase, in which Light loses Force at the end because of Xizor's site. */
    private void FinishControlPhase(VirtualTableScenario scn) {
        scn.PassControlActions();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
    }

    @Test
    public void AgentsOfBlackSunDeploysXizorAtImperialCityAndCoruscantSystem() {
        var scn = GetScenario();
        scn.StartGame();

        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective"));
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("city"), scn.GetDSCard("coruscant"));
        assertAtLocation(scn.GetDSCard("city"), scn.GetDSCard("xizor"));
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void AgentsOfBlackSunMakesOwnBlackSunAliensBountyHuntersAndBrokersBlackSunAgents() {
        var scn = GetScenario();
        var jess = scn.GetLSCard("jess");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jess, scn.GetDSCard("rystall"), scn.GetDSCard("boba"),
                scn.GetDSCard("labria"), scn.GetDSCard("ponda"));

        assertTrue(scn.HasKeyword(scn.GetDSCard("rystall"), Keyword.BLACK_SUN_AGENT));
        assertTrue(scn.HasKeyword(scn.GetDSCard("boba"), Keyword.BLACK_SUN_AGENT));
        assertTrue(scn.HasKeyword(scn.GetDSCard("labria"), Keyword.BLACK_SUN_AGENT));
        assertFalse(scn.HasKeyword(scn.GetDSCard("ponda"), Keyword.BLACK_SUN_AGENT));
        // "your aliens": the opponent's alien with the same lore is not one
        assertFalse(scn.HasKeyword(jess, Keyword.BLACK_SUN_AGENT));
    }

    private void assertOnlyAgentsEmperorAndIndependentStarshipsDeploy(VirtualTableScenario scn) {
        scn.MoveCardsToDSHand(scn.GetDSCard("boba"), scn.GetDSCard("rystall"), scn.GetDSCard("labria"), scn.GetDSCard("ponda"),
                scn.GetDSCard("emperor"), scn.GetDSCard("slave1"), scn.GetDSCard("tie"), scn.GetDSCard("droid"), scn.GetDSFiller(1));
        scn.EnsureDSForcePile(15);
        scn.SkipToPhase(Phase.CONTROL);
        if (scn.GetDSCard("objective").isFlipped())
            FinishControlPhase(scn);
        scn.SkipToPhase(Phase.DEPLOY);

        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("boba")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("rystall")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("labria")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("emperor")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("slave1")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("droid"))); // no ability
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("ponda")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("tie"))); // permanent pilot has ability
        assertFalse(scn.DSDeployAvailable(scn.GetDSFiller(1)));
    }

    @Test
    public void AgentsOfBlackSunRestrictsCardsWithAbilityToAgentsEmperorAndIndependentStarships() {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSActivateForceCheat(5);
        assertOnlyAgentsEmperorAndIndependentStarshipsDeploy(scn);
    }

    @Test
    public void AgentsOfBlackSunDeployRestrictionLastsAfterItFlips() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
        assertOnlyAgentsEmperorAndIndependentStarshipsDeploy(scn);
        assertTrue(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void AgentsOfBlackSunStopsScanningCrewOnBothSides() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenario();
            var scan = scn.GetDSCard("scan");
            scn.StartGame();
            scn.MoveCardsToDSHand(scan);
            scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
            scn.EnsureDSForcePile(5);
            if (flipped)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
            scn.SkipToPhase(Phase.CONTROL);

            assertEquals(flipped, scn.GetDSCard("objective").isFlipped());
            assertTrue(scn.AwaitingDSControlPhaseActions());
            assertFalse(scn.DSCardPlayAvailable(scan));
        }
    }

    private VirtualTableScenario GetBountyScenario(boolean flipped) {
        var scn = GetScenario();
        var camp = scn.GetDSCard("camp");
        var wastes = scn.GetDSCard("wastes");
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveLocationToTable(wastes);
        assertTrue(scn.IsAdjacentTo(camp, wastes));
        scn.MoveCardsToLocation(camp, scn.GetDSCard("boba"), scn.GetDSCard("bossk"), scn.GetDSCard("ponda"));
        scn.MoveCardsToLocation(wastes, scn.GetLSFiller(1));
        if (flipped)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
        return scn;
    }

    @Test
    public void AgentsOfBlackSunLetsEachBountyHunterMoveOnceToAdjacentSiteWithBounty() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetBountyScenario(flipped);
            var objective = scn.GetDSCard("objective");
            var boba = scn.GetDSCard("boba");
            var bossk = scn.GetDSCard("bossk");
            scn.AttachCardsTo(scn.GetLSFiller(1), scn.GetDSCard("bounty"));
            scn.EnsureDSForcePile(5);
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(flipped, objective.isFlipped());

            assertTrue(scn.DSCardActionAvailable(objective, "Move bounty hunter"));
            scn.DSUseCardAction(objective, "Move bounty hunter");
            assertTrue(scn.DSHasCardChoicesAvailable(boba, bossk));
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("ponda")));
            int force = scn.GetDSForcePileCount();
            scn.DSChooseCard(boba);
            scn.PassAllResponses();
            assertAtLocation(scn.GetDSCard("wastes"), boba);
            // a regular move is paid for as usual
            assertEquals(force - 1, scn.GetDSForcePileCount());

            scn.LSPass();
            assertTrue(scn.DSCardActionAvailable(objective, "Move bounty hunter"));
            scn.DSUseCardAction(objective, "Move bounty hunter");
            scn.DSChooseCard(bossk);
            scn.PassAllResponses();
            assertAtLocation(scn.GetDSCard("wastes"), bossk);

            scn.LSPass();
            assertTrue(scn.AwaitingDSControlPhaseActions());
            assertFalse(scn.DSCardActionAvailable(objective, "Move bounty hunter"));
        }
    }

    @Test
    public void AgentsOfBlackSunDoesNotMoveBountyHunterWithoutBountyAtAdjacentSite() {
        var scn = GetBountyScenario(false);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Move bounty hunter"));
    }

    @Test
    public void AgentsOfBlackSunMovesBountyHunterOnlyInYourControlPhase() {
        var scn = GetBountyScenario(false);
        scn.AttachCardsTo(scn.GetLSFiller(1), scn.GetDSCard("bounty"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Move bounty hunter"));

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Move bounty hunter"));
    }

    @Test
    public void AgentsOfBlackSunFlipsOnlyWithXizorAndNotLukeAtBattlegroundSites() {
        //test1: Xizor at a battleground site, Luke not on table
        //test2: Xizor at a site that is not a battleground
        //test3: Xizor at a battleground site, Luke at another battleground site
        //test4: Xizor at a battleground site, Luke at a site that is not a battleground
        for (int test = 1; test <= 4; ++test) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("camp"));
            if (test != 2)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
            if (test == 3)
                scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetLSCard("luke"));
            if (test == 4)
                scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.CONTROL);

            assertEquals(test == 1 || test == 4, scn.GetDSCard("objective").isFlipped());
        }
    }

    @Test
    public void VengeanceOfTheDarkPrincePlacesCardFromHandToPeekAtForcePileOncePerTurn() {
        var scn = GetFlippedScenario();
        var objective = scn.GetDSCard("objective");
        var card = scn.GetDSFiller(1);
        scn.MoveCardsToDSHand(card, scn.GetDSFiller(2));
        scn.EnsureDSForcePile(4);
        FinishControlPhase(scn);
        int force = scn.GetDSForcePileCount();

        assertTrue(scn.DSCardActionAvailable(objective, "Peek at Force Pile"));
        scn.DSUseCardAction(objective, "Peek at Force Pile");
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, card);
        assertEquals(force, scn.DSGetBPChoices().size());
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());

        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, "Peek at Force Pile"));

        // "once per turn", so also during the opponent's turn
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(objective, "Peek at Force Pile"));
    }

    @Test
    public void VengeanceOfTheDarkPrincePeekAtForcePileNeedsCardInHand() {
        var scn = GetFlippedScenario();
        scn.EnsureDSForcePile(4);
        FinishControlPhase(scn);

        assertEquals(0, scn.GetDSHandCount());
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Peek at Force Pile"));
    }

    @Test
    public void VengeanceOfTheDarkPrincePeeksAtAsManyReserveDeckCardsAsLocationsOccupied() {
        var scn = GetFlippedScenario();
        var objective = scn.GetDSCard("objective");
        // Xizor occupies one site; a second site is occupied by Boba Fett, and Coruscant by nobody
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("boba"));
        FinishControlPhase(scn);
        scn.SkipToPhase(Phase.BATTLE);
        int reserve = scn.GetLSReserveDeckCount();

        assertTrue(scn.DSCardActionAvailable(objective, "Peek at top 2 cards"));
        scn.DSUseCardAction(objective, "Peek at top 2 cards");
        assertEquals(2, scn.DSGetCardChoiceCount() > 0 ? scn.DSGetCardChoiceCount() : scn.DSGetChoiceCount());
        scn.DSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetBPChoices().size());
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(reserve, scn.GetLSReserveDeckCount());

        scn.LSPass();
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, "Peek at top"));

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, "Peek at top"));
    }

    @Test
    public void VengeanceOfTheDarkPrinceAddsOneAttritionForEachBlackSunAgentInBattle() {
        var scn = GetFlippedScenario();
        var site = scn.GetLSStartingLocation();
        // Xizor and Boba Fett are agents in the battle, Ponda Baba is in it but is no agent, Bossk is an agent elsewhere
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("ponda"), scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("bossk"));
        FinishControlPhase(scn);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);

        assertEquals(3 + 2, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void VengeanceOfTheDarkPrinceDrainsForEachBattlegroundOccupiedByXizorOrEmperor() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveLocationToTable(scn.GetDSCard("wastes"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("emperor"));
        // a battleground that is occupied, but by neither of them
        scn.MoveCardsToLocation(scn.GetDSCard("wastes"), scn.GetDSCard("boba"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();

        assertTrue(scn.DSCardActionAvailable(objective, "lose 2 Force"));
        scn.DSUseCardAction(objective, "lose 2 Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetLSLostPileCount());

        // only once: neither offered again nor carried out at the end of the phase
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    @Test
    public void VengeanceOfTheDarkPrinceDrainIsCarriedOutAtEndOfControlPhaseIfNotUsed() {
        var scn = GetFlippedScenario();
        int lost = scn.GetLSLostPileCount();

        // Imperial City is no battleground, so only Xizor's site counts
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("emperor"));
        scn.PassControlActions();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void VengeanceOfTheDarkPrinceFlipsBackWhenLukeIsAtBattlegroundSite() {
        var scn = GetFlippedScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetLSCard("luke"));
        FinishControlPhase(scn);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.GetDSCard("objective").isFlipped());

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void VengeanceOfTheDarkPrinceFlipsBackOnlyWhenXizorIsNotOnTable() {
        var scn = GetFlippedScenario();
        // away from every battleground, but still on table
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("xizor"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.GetDSCard("objective").isFlipped());

        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSCard("xizor"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }
}
