package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_078_Tests {
    private static final StartingSetup LSObjective = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{ put("objective", "8_78"); put("endor", "8_68"); put("landing", "8_77"); }};
        }

        public void Setup(VirtualTableScenario scn) {}
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dense", "8_72");
                    put("great", "8_74");
                    put("bunker", "8_70");
                    put("deactivate", "8_43");
                    put("page", "8_19");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("ewok", "8_11");
                    put("scout1", "8_10");
                    put("scout2", "8_10");
                    put("scout3", "8_10");
                    put("scout4", "8_10");
                    put("scout5", "8_10");
                    put("scout6", "8_10");
                    put("scout7", "8_10");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
                    put("cantina", "1_290");
                    put("dark", "8_161");
                    put("clearing", "8_164");
                    put("ancient", "8_158");
                    put("tie", "1_304");
                    put("waters", "2_119");
                    put("control", "4_139");
                    put("deathstar", "2_143");
                    put("superlaser", "2_161");
                    put("ignition", "2_130");
                    put("warroom", "1_287");
                    put("core", "1_283");
                    put("military", "1_286");
                    put("conference", "2_144");
                    put("corridor", "1_284");
                    put("dock", "1_285");
                }},
                30, 30,
                LSObjective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RebelStrikeTeamStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void RebelStrikeTeamDeploysEndorSystemAndRebelLandingSite() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var endor = scn.GetLSCard("endor");
        var landing = scn.GetLSCard("landing");

        scn.StartGame();
        assertInZone(Zone.LOCATIONS, endor, landing);
        assertInZone(Zone.SIDE_OF_TABLE, objective);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void RebelStrikeTeamOpponentLosesOnlyOneForceFromForceDrainAtEndorLocation() {
        var scn = GetScenario();
        //test1: the drain is 2 at Endor: Dark Forest
        //test2: Dark Side loses 1 Force
        var luke = scn.GetLSCard("luke");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(dark);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test1
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void RebelStrikeTeamOpponentLosesFullForceFromForceDrainElsewhere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(cantina);
        scn.PassForceDrainStartResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
    }

    /** Light Side uses 2 Force in the deploy phase to take the card into hand; only the two named cards may be chosen, once per phase. */
    private void LSTakes(VirtualTableScenario scn, PhysicalCardImpl card) {
        var bunker = scn.GetLSCard("bunker");
        var deactivate = scn.GetLSCard("deactivate");
        var objective = scn.GetLSCard("objective");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(objective));
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(bunker, deactivate);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Take card");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertInHand(card);
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.DSPass();
        scn.LSExpectDecision("Choose Deploy action");
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    @Test
    public void RebelStrikeTeamTakesBunkerIntoHandOncePerDeployPhase() {
        var scn = GetScenario();
        var bunker = scn.GetLSCard("bunker");

        scn.StartGame();
        LSTakes(scn, bunker);
    }

    @Test
    public void RebelStrikeTeamTakesDeactivateTheShieldGeneratorIntoHandOncePerDeployPhase() {
        var scn = GetScenario();
        var deactivate = scn.GetLSCard("deactivate");

        scn.StartGame();
        LSTakes(scn, deactivate);
    }

    @Test
    public void RebelStrikeTeamCannotTakeCardIntoHandWithOnlyOneForce() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSExpectDecision("Choose Deploy action");
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    /** Puts these Endor Scout Troopers at the site. */
    private void LSScoutsAt(VirtualTableScenario scn, PhysicalCardImpl site, int first, int last) {
        for (int i = first; i <= last; i++)
        scn.MoveCardsToLocation(site, scn.GetLSCard("scout" + i));
    }

    /** Two Rebel scouts at each of Rebel Landing Site, Dense Forest and Great Forest. */
    private void LSControlsThreeExteriorEndorSites(VirtualTableScenario scn) {
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var landing = scn.GetLSCard("landing");
        scn.MoveLocationToTable(dense);
        scn.MoveLocationToTable(great);
        LSScoutsAt(scn, landing, 1, 2);
        LSScoutsAt(scn, dense, 3, 4);
        LSScoutsAt(scn, great, 5, 6);
    }

    @Test
    public void RebelStrikeTeamFlipsDuringYourMovePhaseIfYouControlThreeExteriorEndorSitesWithTwoRebelScoutsAtEach() {
        var scn = GetScenario();
        //test1: not before the move phase
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        LSControlsThreeExteriorEndorSites(scn);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(objective.isFlipped()); //test1
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(objective.isFlipped());
    }

    @Test
    public void RebelStrikeTeamDoesNotFlipWithOnlyOneRebelScoutAtOneOfTheSites() {
        var scn = GetScenario();
        //test1: Luke is there too but is no scout
        var great = scn.GetLSCard("great");
        var luke = scn.GetLSCard("luke");
        var scout6 = scn.GetLSCard("scout6");
        var dark = scn.GetDSCard("dark");
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        LSControlsThreeExteriorEndorSites(scn);
        scn.MoveCardsToLocation(dark, scout6);
        scn.MoveCardsToLocation(great, luke);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(objective.isFlipped()); //test1
    }

    @Test
    public void RebelStrikeTeamDoesNotFlipIfOpponentAlsoOccupiesOneOfTheSites() {
        var scn = GetScenario();
        var great = scn.GetLSCard("great");
        var tarkin = scn.GetDSCard("tarkin");
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        LSControlsThreeExteriorEndorSites(scn);
        scn.MoveCardsToLocation(great, tarkin);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void RebelStrikeTeamDoesNotCountInteriorEndorSites() {
        var scn = GetScenario();
        //test1: the third site is Bunker
        var dense = scn.GetLSCard("dense");
        var bunker = scn.GetLSCard("bunker");
        var objective = scn.GetLSCard("objective");
        var landing = scn.GetLSCard("landing");

        scn.StartGame();
        scn.MoveLocationToTable(dense);
        scn.MoveLocationToTable(bunker);
        LSScoutsAt(scn, landing, 1, 2);
        LSScoutsAt(scn, dense, 3, 4);
        LSScoutsAt(scn, bunker, 5, 6);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(objective.isFlipped()); //test1
    }

    /** Luke controls Bunker and Light Side attempts Deactivate The Shield Generator in the control phase, drawing these two destinies (more than 12 is needed). */
    private void AttemptToBlowAwayBunker(VirtualTableScenario scn, int first, int second) {
        var bunker = scn.GetLSCard("bunker");
        var deactivate = scn.GetLSCard("deactivate");
        var luke = scn.GetLSCard("luke");
        scn.MoveLocationToTable(bunker);
        scn.AttachCardsTo(bunker, deactivate);
        scn.MoveCardsToLocation(bunker, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        scn.LSUseCardAction(deactivate);
        scn.PassAllResponsesUntil("");
    }

    @Test
    public void RebelStrikeTeamFlipsIfBunkerIsBlownAway() {
        var scn = GetScenario();
        var bunker = scn.GetLSCard("bunker");
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        AttemptToBlowAwayBunker(scn, 7, 6);
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(bunker.isBlownAway());
        assertTrue(objective.isFlipped());
    }

    /** Flips the Objective with the scouts and stops in Light Side's move phase. */
    private void Flip(VirtualTableScenario scn) {
        var objective = scn.GetLSCard("objective");
        LSControlsThreeExteriorEndorSites(scn);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(objective.isFlipped());
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedStatsAreCorrect() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        var back = objective.getOtherSideBlueprint();
        assertEquals("Garrison Destroyed", back.getTitle());
        assertEquals(Side.LIGHT, back.getSide());
        assertEquals(7, back.getDestiny(), scn.epsilon);
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedKeepsOpponentFromModifyingOrCancelingYourDrainWhereYouHaveARebelScout() {
        var scn = GetScenario();
        //test1: Dark Waters makes it 1 less before flipping
        //test2: not after flipping
        //test3: Control may not cancel it
        var dense = scn.GetLSCard("dense");
        var waters = scn.GetDSCard("waters");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        scn.AttachCardsTo(dense, waters);
        scn.MoveCardsToDSHand(control);
        Flip(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dense);
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardPlayAvailable(control)); //test3
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedLetsOpponentCancelYourDrainAtEndorSiteWithoutARebelScout() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dark = scn.GetDSCard("dark");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, luke);
        scn.MoveCardsToDSHand(control);
        Flip(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dark);
        scn.DSExpectDecision("ptional responses");
        assertTrue(scn.DSCardPlayAvailable(control));
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedNoLongerLimitsForceLossAtEndor() {
        var scn = GetScenario();
        //test1: the drain of 2 costs Dark Side 2 Force
        var luke = scn.GetLSCard("luke");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, luke);
        Flip(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(dark);
        scn.PassForceDrainStartResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test1
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedMakesRebelScoutsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        //test1: not before flipping
        //test2: a scout anywhere, but not Leia or an alien scout
        var page = scn.GetLSCard("page");
        var leia = scn.GetLSCard("leia");
        var ewok = scn.GetLSCard("ewok");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, page, leia, ewok);
        assertEquals(0, q.getImmunityToAttritionLessThan(scn.gameState(), page), scn.epsilon); //test1
        Flip(scn);
        assertEquals(4, q.getImmunityToAttritionLessThan(scn.gameState(), page), scn.epsilon); //test2
        assertEquals(2, q.getImmunityToAttritionLessThan(scn.gameState(), leia), scn.epsilon);
        assertEquals(0, q.getImmunityToAttritionLessThan(scn.gameState(), ewok), scn.epsilon);
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedRetrievesARebelScoutOfAbilityLessThanThreeOncePerDrawPhase() {
        var scn = GetScenario();
        //test1: not Page (ability 3), Leia or an alien scout
        var page = scn.GetLSCard("page");
        var leia = scn.GetLSCard("leia");
        var ewok = scn.GetLSCard("ewok");
        var scout7 = scn.GetLSCard("scout7");
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToTopOfLSLostPile(scout7, page, leia, ewok);
        scn.SkipToPhase(Phase.DRAW);
        scn.LSUseCardAction(objective, "Retrieve");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(scout7);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scout7);
        scn.DSPass();
        scn.LSExpectDecision("Choose Draw action");
        assertFalse(scn.LSCardActionAvailable(objective));
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedAddsTwoToYourEpicEventDestinyDraws() {
        var scn = GetScenario();
        //test1: 5 + 2 and 4 + 2 are enough, 5 and 4 were not
        var bunker = scn.GetLSCard("bunker");

        scn.StartGame();
        AttemptToBlowAwayBunker(scn, 5, 4);
        assertFalse(bunker.isBlownAway());
        Flip(scn);
        AttemptToBlowAwayBunker(scn, 5, 4);
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(bunker.isBlownAway()); //test1
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedFlipsBackIfOpponentControlsEndorSystemDuringTheirMovePhase() {
        var scn = GetScenario();
        //test1: not before their move phase
        var tie = scn.GetDSCard("tie");
        var objective = scn.GetLSCard("objective");
        var endor = scn.GetLSCard("endor");

        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLocation(endor, tie);
        scn.SkipToDSTurn(Phase.BATTLE);
        assertTrue(objective.isFlipped()); //test1
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(objective.isFlipped());
    }

    /** Puts these sites on table with one stormtrooper each. */
    private void DSControlsExteriorEndorSites(VirtualTableScenario scn, PhysicalCardImpl... sites) {
        int i = 1;
        for (var site : sites) {
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, scn.GetDSFiller(i++));
        }
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedFlipsBackIfOpponentControlsThreeExteriorEndorSitesDuringTheirMovePhase() {
        var scn = GetScenario();
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var ancient = scn.GetDSCard("ancient");
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        Flip(scn);
        DSControlsExteriorEndorSites(scn, dark, clearing, ancient);
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedDoesNotFlipBackIfOpponentControlsOnlyTwoExteriorEndorSites() {
        var scn = GetScenario();
        var dark = scn.GetDSCard("dark");
        var clearing = scn.GetDSCard("clearing");
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        Flip(scn);
        DSControlsExteriorEndorSites(scn, dark, clearing);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(objective.isFlipped());
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedDoesNotFlipBackIfBunkerIsBlownAway() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var objective = scn.GetLSCard("objective");
        var endor = scn.GetLSCard("endor");

        scn.StartGame();
        AttemptToBlowAwayBunker(scn, 7, 6);
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.MoveCardsToLocation(endor, tie);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(objective.isFlipped());
    }

    /** The Death Star, orbiting Endor, fires its superlaser at the planet. */
    private void BlowAwayEndor(VirtualTableScenario scn) {
        var deathstar = scn.GetDSCard("deathstar");
        var superlaser = scn.GetDSCard("superlaser");
        var ignition = scn.GetDSCard("ignition");
        var warroom = scn.GetDSCard("warroom");
        var core = scn.GetDSCard("core");
        var military = scn.GetDSCard("military");
        var conference = scn.GetDSCard("conference");
        var corridor = scn.GetDSCard("corridor");
        var dock = scn.GetDSCard("dock");
        var endor = scn.GetLSCard("endor");
        scn.MoveLocationToTable(deathstar);
        for (var site : new PhysicalCardImpl[]{warroom, core, military, conference, corridor, dock})
        scn.MoveLocationToTable(site);
        scn.AttachCardsTo(deathstar, superlaser);
        deathstar.setSystemOrbited("Endor");
        scn.MoveCardsToDSHand(ignition);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(ignition);
        scn.PassAllResponses();
        scn.LSChoose("X: ");
        scn.PassAllResponsesUntil("");
        for (int i = 0; i < 20 && scn.LSDecisionAvailable("Choose card to put on Lost Pile"); i++) {
            scn.LSDecided("temp0");
            scn.PassAllResponses();
        }
        assertTrue(endor.isBlownAway());
    }

    @Test
    public void RebelStrikeTeamIsPlacedOutOfPlayIfEndorIsBlownAway() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        BlowAwayEndor(scn);
        assertInZone(Zone.OUT_OF_PLAY, objective);
    }

    @Test
    public void RebelStrikeTeamGarrisonDestroyedIsPlacedOutOfPlayIfEndorIsBlownAway() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        Flip(scn);
        BlowAwayEndor(scn);
        assertInZone(Zone.OUT_OF_PLAY, objective);
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("team", "8_78");
                    put("door", "8_69");
                    put("dense", "8_72");
                    put("great", "8_74");
                    put("bunker", "8_70");
                    put("deactivate", "8_43");
                    put("scout1", "8_10");
                    put("scout2", "8_10");
                    put("scout3", "8_10");
                    put("scout4", "8_10");
                    put("scout5", "8_10");
                    put("scout6", "8_10");
                    put("junkin", "8_29");
                    put("page", "8_19");
                    put("son", "4_1");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("audience", "6_162");
                    put("destroyer", "1_302");
                    put("reserves", "7_242");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                }},
                60, 60,
                STRIKE_TEAM,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private static final StartingSetup STRIKE_TEAM = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("team", "8_78"); // Objective
                put("endor", "8_68"); // Endor
                put("landing", "8_77"); // Endor: Rebel Landing Site
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private void attemptToBlowAwayBunker(VirtualTableScenario scn, int eachDestiny) {
        var bunker = scn.GetLSCard("bunker");
        var deactivate = scn.GetLSCard("deactivate");
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("rebel"));
        scn.AttachCardsTo(bunker, deactivate);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(eachDestiny);
        scn.PrepareLSDestiny(eachDestiny);
        scn.LSUseCardAction(deactivate, "Attempt to 'blow away' Bunker");
        scn.PassAllResponses();
    }

    @Test
    public void RebelStrikeTeamAddsNothingToEpicEventDestinyDraws() {
        var scn = GetScenarioWithOtherCards();
        var team = scn.GetLSCard("team");
        var bunker = scn.GetLSCard("bunker");

        scn.StartGame();
        attemptToBlowAwayBunker(scn, 5);
        assertFalse(bunker.isBlownAway());
        assertFalse(team.isFlipped());
    }
}
