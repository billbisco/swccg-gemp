package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ralltiir Operations / In The Hands Of The Empire */
public class Card_7_300_Tests {
    private static final StartingSetup RALLTIIR_OPERATIONS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_300");
                put("ralltiir", "2_148");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("desert", "7_281");
                    put("forest", "7_284");
                    put("jungle", "7_285");
                    put("cantina", "1_290");
                    put("vader", "1_168");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, RALLTIIR_OPERATIONS,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RalltiirOperationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("Ralltiir Operations", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void RalltiirOperationsDeploysRalltiirSystem() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("ralltiir"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective"));
    }

    /** Dark Side takes the card from Reserve Deck with the Objective and deploys it to Ralltiir in its deploy phase. */
    private void DeployFromReserveDeck(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.DSUseCardAction(scn.GetDSCard("objective"), "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        scn.LSPass();
    }

    @Test
    public void RalltiirOperationsDeploysOneSiteOrNonUniqueImperialToRalltiirInEachOfYourDeployPhases() {
        //test1: a generic site becomes a Ralltiir site
        //test2: once per deploy phase
        //test3: in the next one, a stormtrooper to that site
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var forest = scn.GetDSCard("forest");
        var trooper = scn.GetDSFiller(1);
        scn.StartGame();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(forest);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, forest);
        assertEquals("Ralltiir", forest.getPartOfSystem()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective)); //test2

        scn.SkipToLSTurn();
        scn.EnsureDSForcePile(3);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(trooper);
        DeployFromReserveDeck(scn, trooper);
        assertEquals(1, scn.GetCardsAtLocation(forest).size()); //test3
    }

    private void PlaceOnRalltiir(VirtualTableScenario scn, String... sites) {
        for (String site : sites) {
            var card = scn.GetDSCard(site);
            scn.MoveLocationToTable(card, scn.gameState().getLocationPlacement(scn.game(), card, "Ralltiir", null).getFirst());
        }
    }

    /** Imperials control this many of the three Ralltiir sites; stops in Dark Side's control phase. */
    private VirtualTableScenario ImperialsControlRalltiirSites(int sites, boolean opponentControlsRalltiir) {
        var scn = GetScenario();
        String[] names = {"desert", "forest", "jungle"};
        scn.StartGame();
        PlaceOnRalltiir(scn, names);
        for (int i = 0; i < sites; i++) scn.MoveCardsToLocation(scn.GetDSCard(names[i]), scn.GetDSFiller(i + 1));
        if (opponentControlsRalltiir) {
            scn.MoveCardsToLocation(scn.GetDSCard("ralltiir"), scn.GetLSCard("xwing"));
        }
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void RalltiirOperationsFlipsIfImperialsControlThreeRalltiirSitesAndOpponentControlsNoRalltiirLocation() {
        assertTrue(ImperialsControlRalltiirSites(3, false).GetDSCard("objective").isFlipped());
        assertFalse(ImperialsControlRalltiirSites(2, false).GetDSCard("objective").isFlipped());
        assertFalse(ImperialsControlRalltiirSites(3, true).GetDSCard("objective").isFlipped());
    }

    @Test
    public void RalltiirOperationsMakesEachRebelDeployForTwoMoreAtRalltiirLocationsOnBothSides() {
        for (int sites : new int[]{0, 3}) {
            var scn = ImperialsControlRalltiirSites(sites, false);
            var luke = scn.GetLSCard("luke");
            assertEquals(sites == 3, scn.GetDSCard("objective").isFlipped());
            scn.MoveCardsToLSHand(luke);
            scn.LSActivateForceCheat(8);
            scn.SkipToLSTurn(Phase.DEPLOY);
            var query = scn.game().getModifiersQuerying();
            assertEquals(3 + 2, query.getDeployCost(scn.gameState(), luke, luke, scn.GetDSCard("desert"), false, null, false, 0, null, false), scn.epsilon);
            assertEquals(3, query.getDeployCost(scn.gameState(), luke, luke, scn.GetLSStartingLocation(), false, null, false, 0, null, false), scn.epsilon);
        }
    }

    @Test
    public void InTheHandsOfTheEmpireReducesOpponentsForceDrainsByOne() {
        var scn = ImperialsControlRalltiirSites(3, false);
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        int icons = scn.GetDSIconsOnLocation(cantina);
        assertEquals(2, icons);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        scn.PassForceDrainStartResponses();
        assertEquals(icons - 1, scn.GetForceDrainTotal());
    }

    @Test
    public void InTheHandsOfTheEmpireAddsNumberOfRalltiirLocationsYourImperialsOccupyToYourTotalBattleDestiny() {
        var scn = ImperialsControlRalltiirSites(3, false);
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(2);
        scn.SkipBattleDestinyDraws(true);
        //Vader adds 1 to his battle destiny draws
        assertEquals(2 + 1 + 3, scn.GetDSTotalDestiny());
    }

    @Test
    public void InTheHandsOfTheEmpireTakesAnyOneCardIntoHandForTwoForceOnceDuringEachOfYourControlPhases() {
        var scn = ImperialsControlRalltiirSites(3, false);
        var objective = scn.GetDSCard("objective");
        var vader = scn.GetDSCard("vader");
        scn.SkipToLSTurn();
        scn.MoveCardsToBottomOfDSReserveDeck(vader);
        scn.SkipToDSTurn(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(objective, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInHand(vader);
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective));
    }

    @Test
    public void InTheHandsOfTheEmpireFlipsBackIfOpponentControlsTwoRalltiirLocations() {
        var scn = ImperialsControlRalltiirSites(3, false);
        var objective = scn.GetDSCard("objective");
        scn.MoveCardsToLocation(scn.GetDSCard("ralltiir"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("desert"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(objective.isFlipped());
    }
}
