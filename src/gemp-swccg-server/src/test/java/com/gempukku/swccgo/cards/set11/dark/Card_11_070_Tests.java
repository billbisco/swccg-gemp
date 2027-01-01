package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_070_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "6_19");
                    put("trooper2", "6_19");
                    put("lando", "5_5");
                    put("homeBay", "9_57");
                    put("dune", "1_130");
                    put("staging", "9_40");
                    put("rebel", "1_28");
                    put("bay94", "1_129");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("raider", "1_196");
                    put("anakin", "11_70");
                }},
                30, 30,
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
    public void HisNameIsAnakinStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("anakin").getBlueprint();

        assertEquals("His Name Is Anakin", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    private int CostToDeploy(VirtualTableScenario scn, PhysicalCardImpl alien, PhysicalCardImpl site) {
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(alien, site);
        assertAtLocation(site, alien);
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void HisNameIsAnakinDeploysOnTableAndRaisesOpponentsAlienDeployCostsOnTatooineOnly() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var lando = scn.GetLSCard("lando");
        var dune = scn.GetLSCard("dune");
        var anakin = scn.GetDSCard("anakin");

        scn.StartGame();
        //test1: non-unique alien +2; test2: unique alien +1; test3: not off Tatooine
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToDSHand(anakin);
        scn.MoveCardsToLSHand(trooper, trooper2, lando);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(anakin);
        scn.PassAllResponses();
        assertEquals(Zone.SIDE_OF_TABLE, anakin.getZone());

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(12);
        assertEquals(4, CostToDeploy(scn, trooper, dune)); //test1
        scn.DSPass();
        assertEquals(4, CostToDeploy(scn, lando, dune)); //test2
        scn.DSPass();
        assertEquals(2, CostToDeploy(scn, trooper2, scn.GetLSStartingLocation())); //test3
    }

    @Test
    public void HisNameIsAnakinRaisesOpponentsAlienDeployCostsFurtherWithYourDarkJedi() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var lando = scn.GetLSCard("lando");
        var dune = scn.GetLSCard("dune");
        var vader = scn.GetDSCard("vader");
        var anakin = scn.GetDSCard("anakin");

        scn.StartGame();
        //test1: non-unique alien to your Dark Jedi's site +4; test2: unique alien there +2; test3: other Tatooine site only +2
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToDSSideOfTable(anakin);
        scn.MoveCardsToLocation(dune, vader);
        scn.MoveCardsToLSHand(trooper, trooper2, lando);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(15);
        assertEquals(6, CostToDeploy(scn, trooper, dune)); //test1
        scn.DSPass();
        assertEquals(5, CostToDeploy(scn, lando, dune)); //test2
        scn.DSPass();
        assertEquals(4, CostToDeploy(scn, trooper2, scn.GetDSStartingLocation())); //test3
    }

    @Test
    public void HisNameIsAnakinDoesNotRaiseYourOwnAliensDeployCosts() {
        var scn = GetScenario();
        var dune = scn.GetLSCard("dune");
        var vader = scn.GetDSCard("vader");
        var raider = scn.GetDSCard("raider");
        var anakin = scn.GetDSCard("anakin");

        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToDSSideOfTable(anakin);
        scn.MoveCardsToLocation(dune, vader);
        scn.MoveCardsToDSHand(raider);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(raider, dune);
        assertEquals(2, before - scn.GetDSForcePileCount());
    }

    @Test
    public void HisNameIsAnakinLimitsOnlyNonBattlegroundDockingBaysToOneForce() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var homeBay = scn.GetLSCard("homeBay");
        var staging = scn.GetLSCard("staging");
        var rebel = scn.GetLSCard("rebel");
        var bay94 = scn.GetLSCard("bay94");
        var anakin = scn.GetDSCard("anakin");

        scn.StartGame();
        //test1: without this Effect Staging Areas raises both docking bays; test2: non-battleground limited to 1; test3: battleground not limited
        scn.MoveLocationToTable(homeBay);
        scn.MoveLocationToTable(bay94);
        scn.MoveCardsToLSSideOfTable(staging);
        scn.MoveCardsToLocation(homeBay, rebel);
        scn.MoveCardsToLocation(bay94, trooper);
        var query = scn.game().getModifiersQuerying();
        assertEquals(3, query.getForceGenerationFromLocation(scn.gameState(), homeBay, VirtualTableScenario.LS), scn.epsilon); //test1
        assertEquals(3, query.getForceGenerationFromLocation(scn.gameState(), bay94, VirtualTableScenario.LS), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(anakin);
        assertEquals(1, query.getForceGenerationFromLocation(scn.gameState(), homeBay, VirtualTableScenario.LS), scn.epsilon); //test2
        assertEquals(3, query.getForceGenerationFromLocation(scn.gameState(), bay94, VirtualTableScenario.LS), scn.epsilon); //test3
    }
}
