package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_052B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("planning", "9_52");
                    put("scout", "8_10");
                    put("luke", "1_19");
                    put("camp", "1_131");
                    put("cantina", "1_128");
                    put("lsrebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("fett", "5_91");
                    put("swoop", "7_314");
                    put("atst", "8_171");
                    put("pilot", "2_103");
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
    public void InsertionPlanningStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("planning").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Vader (adding 1 to his battle destiny) battles Luke there and draws a 4 while Light Side holds the card. */
    private void DSBattlesLuke(VirtualTableScenario scn, PhysicalCardImpl where) {
        var planning = scn.GetLSCard("planning");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(where, vader, luke);
        scn.MoveCardsToLSHand(planning);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(where);
        scn.PrepareDSDestiny(4);
        scn.DSPass();
        scn.LSExpectDecision("weapons segment");
    }

    @Test
    public void InsertionPlanningSubtractsThreeFromOpponentsTotalBattleDestinyWithYourScoutInBattleAtExteriorPlanetSite() {
        var scn = GetScenario();
        //test1: 4 + 1 - 3
        var planning = scn.GetLSCard("planning");
        var scout = scn.GetLSCard("scout");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scout);
        DSBattlesLuke(scn, site);
        scn.LSPlayCard(planning);
        scn.PassAllResponsesUntil("");
        scn.SkipToDamageSegment(true);
        assertEquals(4 + 1 - 3, scn.GetDSTotalDestiny()); //test1
        assertInZone(Zone.USED_PILE, planning);
    }

    @Test
    public void InsertionPlanningCannotSubtractWithoutYourScoutInBattle() {
        var scn = GetScenario();
        var planning = scn.GetLSCard("planning");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSBattlesLuke(scn, site);
        assertFalse(scn.LSCardPlayAvailable(planning));
    }

    @Test
    public void InsertionPlanningCannotSubtractAtInteriorSite() {
        var scn = GetScenario();
        var planning = scn.GetLSCard("planning");
        var scout = scn.GetLSCard("scout");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scout);
        DSBattlesLuke(scn, cantina);
        assertFalse(scn.LSCardPlayAvailable(planning));
    }

    /** The vehicle with the rider aboard moves from the Jawa Camp to the Marketplace, where this Light Side character is. */
    private void DSMovesVehicleToScout(VirtualTableScenario scn, PhysicalCardImpl vehicle, PhysicalCardImpl rider, PhysicalCardImpl other) {
        var planning = scn.GetLSCard("planning");
        var camp = scn.GetLSCard("camp");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(camp, vehicle);
        scn.BoardAsPilot(vehicle, rider);
        scn.MoveCardsToLocation(site, other);
        scn.MoveCardsToLSHand(planning);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(vehicle, site);
    }

    private void PassUntilLightSideMayPlay(VirtualTableScenario scn) {
        var planning = scn.GetLSCard("planning");
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(planning)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void InsertionPlanningPlacesCharacterAboardOpenVehicleMovingToYourScoutsSiteInUsedPile() {
        var scn = GetScenario();
        //test1: 2 + 2 against Boba Fett's ability of 3
        var planning = scn.GetLSCard("planning");
        var scout = scn.GetLSCard("scout");
        var fett = scn.GetDSCard("fett");
        var swoop = scn.GetDSCard("swoop");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSMovesVehicleToScout(scn, swoop, fett, scout);
        PassUntilLightSideMayPlay(scn);
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(planning);
        scn.LSChooseCard(fett);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.USED_PILE, fett, planning); //test1
        assertAtLocation(site, swoop);
    }

    @Test
    public void InsertionPlanningDoesNothingWhenDestinyPlusTwoEqualsAbility() {
        var scn = GetScenario();
        //test1: 1 + 2 against Boba Fett's ability of 3
        var planning = scn.GetLSCard("planning");
        var scout = scn.GetLSCard("scout");
        var fett = scn.GetDSCard("fett");
        var swoop = scn.GetDSCard("swoop");

        scn.StartGame();
        DSMovesVehicleToScout(scn, swoop, fett, scout);
        PassUntilLightSideMayPlay(scn);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(planning);
        scn.LSChooseCard(fett);
        scn.PassAllResponsesUntil("");
        assertTrue(scn.IsAboard(swoop, fett)); //test1
    }

    private void FinishMoveWithoutPlanningBeingAvailable(VirtualTableScenario scn) {
        var planning = scn.GetLSCard("planning");
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(planning));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void InsertionPlanningCannotTargetCharacterAboardEnclosedVehicle() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");
        var atst = scn.GetDSCard("atst");
        var pilot = scn.GetDSCard("pilot");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSMovesVehicleToScout(scn, atst, pilot, scout);
        FinishMoveWithoutPlanningBeingAvailable(scn);
        assertAtLocation(site, atst);
    }

    @Test
    public void InsertionPlanningCannotTargetCharacterMovingWithoutYourScoutThere() {
        var scn = GetScenario();
        var lsrebel = scn.GetLSCard("lsrebel");
        var fett = scn.GetDSCard("fett");
        var swoop = scn.GetDSCard("swoop");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSMovesVehicleToScout(scn, swoop, fett, lsrebel);
        FinishMoveWithoutPlanningBeingAvailable(scn);
        assertAtLocation(site, swoop);
    }
}
