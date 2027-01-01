package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_109_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("speeder", "1_151");
                    put("glider", "8_82");
                    put("luke", "1_19");
                    put("dense", "8_74");
                    put("endor", "8_68");
                    put("bunker", "8_70");
                }},
                new HashMap<>() {{
                    put("tech", "8_109");
                    put("tech2", "8_109");
                    put("hewex", "8_105");
                    put("isd", "1_302");
                    put("yavin", "1_296");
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
    public void NavyTrooperShieldTechnicianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tech").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TROOPER);
        }});
    }

    @Test
    public void NavyTrooperShieldTechnicianForfeitPlusTwoWhileWithHewex() {
        var scn = GetScenario();
        //test1: not while Hewex is elsewhere
        var tech = scn.GetDSCard("tech");
        var hewex = scn.GetDSCard("hewex");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, tech);
        scn.MoveCardsToLocation(chasm, hewex);
        assertEquals(2, scn.GetForfeit(tech)); //test1
        scn.MoveCardsToLocation(site, hewex);
        assertEquals(4, scn.GetForfeit(tech));
    }

    private void EndorAndBunker(VirtualTableScenario scn) {
        var dense = scn.GetLSCard("dense");
        var endor = scn.GetLSCard("endor");
        var bunker = scn.GetLSCard("bunker");
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(dense);
    }

    /** Light Side deploys the card there for exactly this much Force. */
    private void LSDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int cost) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, where);
        assertAtLocation(where, card);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void NavyTrooperShieldTechnicianMakesOpponentsStarshipCostOneMoreToEndorWhenAtBunker() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var endor = scn.GetLSCard("endor");
        var bunker = scn.GetLSCard("bunker");
        var tech = scn.GetDSCard("tech");

        scn.StartGame();
        EndorAndBunker(scn);
        scn.MoveCardsToLocation(bunker, tech);
        LSDeploys(scn, xwing, endor, 3);
    }

    @Test
    public void NavyTrooperShieldTechnicianIsCumulative() {
        var scn = GetScenario();
        //test1: two of them at Bunker, 2 + 2
        var xwing = scn.GetLSCard("xwing");
        var endor = scn.GetLSCard("endor");
        var bunker = scn.GetLSCard("bunker");
        var tech = scn.GetDSCard("tech");
        var tech2 = scn.GetDSCard("tech2");

        scn.StartGame();
        EndorAndBunker(scn);
        scn.MoveCardsToLocation(bunker, tech, tech2);
        LSDeploys(scn, xwing, endor, 4); //test1
    }

    @Test
    public void NavyTrooperShieldTechnicianMakesOpponentsVehicleCostOneMoreToEndorSite() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        var luke = scn.GetLSCard("luke");
        var dense = scn.GetLSCard("dense");
        var bunker = scn.GetLSCard("bunker");
        var tech = scn.GetDSCard("tech");

        scn.StartGame();
        EndorAndBunker(scn);
        scn.MoveCardsToLocation(dense, luke);
        scn.MoveCardsToLocation(bunker, tech);
        LSDeploys(scn, speeder, dense, 3);
    }

    @Test
    public void NavyTrooperShieldTechnicianLeavesEwokVehicleAlone() {
        var scn = GetScenario();
        var glider = scn.GetLSCard("glider");
        var luke = scn.GetLSCard("luke");
        var dense = scn.GetLSCard("dense");
        var bunker = scn.GetLSCard("bunker");
        var tech = scn.GetDSCard("tech");

        scn.StartGame();
        EndorAndBunker(scn);
        scn.MoveCardsToLocation(dense, luke);
        scn.MoveCardsToLocation(bunker, tech);
        LSDeploys(scn, glider, dense, 1);
    }

    @Test
    public void NavyTrooperShieldTechnicianLeavesStarshipsDeployingElsewhereAlone() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var bunker = scn.GetLSCard("bunker");
        var tech = scn.GetDSCard("tech");
        var yavin = scn.GetDSCard("yavin");

        scn.StartGame();
        EndorAndBunker(scn);
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(bunker, tech);
        LSDeploys(scn, xwing, yavin, 2);
    }

    @Test
    public void NavyTrooperShieldTechnicianWorksAboardAStarDestroyerAtEndor() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var endor = scn.GetLSCard("endor");
        var tech = scn.GetDSCard("tech");
        var isd = scn.GetDSCard("isd");

        scn.StartGame();
        EndorAndBunker(scn);
        scn.MoveCardsToLocation(endor, isd);
        scn.BoardAsPassenger(isd, tech);
        LSDeploys(scn, xwing, endor, 3);
    }

    @Test
    public void NavyTrooperShieldTechnicianDoesNothingElsewhereOnEndor() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var dense = scn.GetLSCard("dense");
        var endor = scn.GetLSCard("endor");
        var tech = scn.GetDSCard("tech");

        scn.StartGame();
        EndorAndBunker(scn);
        scn.MoveCardsToLocation(dense, tech);
        LSDeploys(scn, xwing, endor, 2);
    }
}
