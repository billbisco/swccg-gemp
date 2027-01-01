package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "5_3");
                    put("trooper2", "5_3");
                    put("rebel", "1_28");
                    put("lando", "5_5");
                    put("dune", "1_130");
                    put("han", "1_11");
                    put("farm", "1_132");
                    put("lobot", "5_6");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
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
    public void LobotStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("lobot").getBlueprint();

        assertEquals("Lobot", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(1, bp.getDestiny(), scn.epsilon);
        assertEquals(0, bp.getPower(), scn.epsilon);
        assertEquals(2, bp.getAbility(), scn.epsilon);
        assertEquals(2, bp.getDeployCost(), scn.epsilon);
        assertEquals(5, bp.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    @Test
    public void LobotDeploysOnlyAsAReactToCloudCitySite() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var lobot = scn.GetLSCard("lobot");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        //test1: not deployable in your deploy phase; test2: deploys as a 'react' to a battle at a Cloud City site
        var cloudCity = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(lobot);
        scn.MoveCardsToLocation(cloudCity, rebel, stormtrooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        assertFalse(scn.LSDeployAvailable(lobot)); //test1
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(cloudCity);
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardPlayAvailable(lobot, "react")); //test2
        scn.LSPlayCard(lobot, "react");
        scn.LSChooseCard(cloudCity);
        scn.PassAllResponses();
        assertAtLocation(cloudCity, lobot);
    }

    @Test
    public void LobotMayReactToWhereYourLandoIsPresentButNotElsewhereOffCloudCity() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var dune = scn.GetLSCard("dune");
        var lobot = scn.GetLSCard("lobot");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        //test1: another Tatooine site without Lando; test2: with Lando present
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLSHand(lobot);
        scn.MoveCardsToLocation(dune, rebel, stormtrooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(dune);
        scn.PassForceUseResponses();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(lobot)); //test1
    }

    @Test
    public void LobotMayReactToWhereYourLandoIsPresent() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var dune = scn.GetLSCard("dune");
        var lobot = scn.GetLSCard("lobot");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLSHand(lobot);
        scn.MoveCardsToLocation(dune, lando, stormtrooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(dune);
        scn.PassForceUseResponses();
        scn.LSPlayCard(lobot, "react");
        scn.LSChooseCard(dune);
        scn.PassAllResponses();
        assertAtLocation(dune, lobot);
    }

    @Test
    public void LobotIsPowerPlusTwoAndReducesOpponentsTotalPowerAtScompLink() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var dune = scn.GetLSCard("dune");
        var farm = scn.GetLSCard("farm");
        var lobot = scn.GetLSCard("lobot");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        //test1: power +2 only where there is a Scomp link; test2: opponent's total power -2 there
        scn.MoveLocationToTable(dune);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(dune, lobot);
        assertEquals(0, scn.GetPower(lobot)); //test1
        scn.MoveCardsToLocation(farm, lobot, rebel, vader);
        assertEquals(2, scn.GetPower(lobot));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(farm);
        scn.PassForceUseResponses();
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSTotalPower()); //test2
        assertEquals(3, scn.GetLSTotalPower());
    }

    @Test
    public void LobotMakesYourCloudCityTroopersDeployFreeAndPowerPlusOneAtSameCloudCitySite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var rebel = scn.GetLSCard("rebel");
        var lobot = scn.GetLSCard("lobot");

        scn.StartGame();
        //test1: power +1 at same Cloud City site; test2: other characters not; test3: deploys free there
        var cloudCity = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(cloudCity, trooper, rebel);
        assertEquals(2, scn.GetPower(trooper));
        scn.MoveCardsToLocation(cloudCity, lobot);
        assertEquals(3, scn.GetPower(trooper)); //test1
        assertEquals(1, scn.GetPower(rebel)); //test2
        scn.MoveCardsToLSHand(trooper2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(trooper2, cloudCity);
        assertAtLocation(cloudCity, trooper2);
        assertEquals(force, scn.GetLSForcePileCount()); //test3
    }
}
