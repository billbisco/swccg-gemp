package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sensors", "13_17");
                    put("generators", "3_61");
                    put("ridge", "3_62");
                    put("storm", "3_37");
                    put("trooper", "3_6");
                }},
                new HashMap<>() {{
                    put("dsstorm", "3_104");
                    put("stormtrooper", "1_194");
                    put("blizzard", "3_155");
                    put("corridor", "3_146");
                    put("rifle", "1_312");
                    put("plains", "3_148");
                    put("tarkin", "1_179");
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
    public void EchoBaseSensorsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sensors").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void EchoBaseSensorsIsImmuneToAlter() {
        var scn = GetScenario();
        var sensors = scn.GetLSCard("sensors");
        assertTrue(sensors.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void EchoBaseSensorsDeploysOnNorthRidgeIfMainPowerGeneratorsOnTable() {
        var scn = GetScenario();
        //test1: not without Main Power Generators
        //test2: only on North Ridge
        var sensors = scn.GetLSCard("sensors");
        var generators = scn.GetLSCard("generators");
        var ridge = scn.GetLSCard("ridge");
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLSHand(sensors);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(sensors)); //test1
        scn.SkipToDSTurn(Phase.DRAW);
        scn.MoveLocationToTable(generators);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(sensors));
        scn.LSDeployCard(sensors);
        assertTrue(scn.LSHasCardChoicesNotAvailable(generators, scn.GetLSStartingLocation())); //test2
        scn.LSChooseCard(ridge);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ridge, sensors));
    }

    /** The Effect is on North Ridge; Dark Side may deploy the cards from hand. */
    private void SensorsOnNorthRidge(VirtualTableScenario scn, PhysicalCardImpl... hand) {
        var sensors = scn.GetLSCard("sensors");
        var generators = scn.GetLSCard("generators");
        var ridge = scn.GetLSCard("ridge");
        var plains = scn.GetDSCard("plains");
        scn.MoveLocationToTable(generators);
        if (ridge.getZone() != Zone.LOCATIONS) scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        scn.AttachCardsTo(ridge, sensors);
        scn.MoveCardsToDSHand(hand);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void EchoBaseSensorsActivatesForceAndStopsMovementOfCharacterDeployedToMarkerSite() {
        var scn = GetScenario();
        //test1: you activate 1 Force
        //test2: that character may not move this turn, a character already there may
        //test3: it may move next turn
        var ridge = scn.GetLSCard("ridge");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var tarkin = scn.GetDSCard("tarkin");
        scn.StartGame();
        SensorsOnNorthRidge(scn, stormtrooper);
        scn.MoveCardsToLocation(ridge, tarkin);
        int force = scn.GetLSForcePileCount();
        scn.DSDeployCard(stormtrooper);
        scn.DSChooseCard(ridge);
        scn.PassAllResponses();
        assertAtLocation(ridge, stormtrooper);
        assertEquals(force + 1, scn.GetLSForcePileCount()); //test1
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(stormtrooper)); //test2
        assertTrue(scn.DSMoveAvailable(tarkin));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(stormtrooper)); //test3
    }

    @Test
    public void EchoBaseSensorsActivatesForceAndStopsMovementOfVehicleDeployedToMarkerSite() {
        var scn = GetScenario();
        var blizzard = scn.GetDSCard("blizzard");
        var plains = scn.GetDSCard("plains");
        scn.StartGame();
        SensorsOnNorthRidge(scn, blizzard);
        int force = scn.GetLSForcePileCount();
        scn.DSDeployCard(blizzard);
        scn.DSChooseCard(plains);
        scn.PassAllResponses();
        assertAtLocation(plains, blizzard);
        assertEquals(force + 1, scn.GetLSForcePileCount());
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(blizzard));
    }

    @Test
    public void EchoBaseSensorsIgnoresCharactersDeployedToOtherSites() {
        var scn = GetScenario();
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        SensorsOnNorthRidge(scn, stormtrooper);
        int force = scn.GetLSForcePileCount();
        scn.DSDeployCard(stormtrooper);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void EchoBaseSensorsIgnoresWeaponsDeployedToMarkerSite() {
        var scn = GetScenario();
        var ridge = scn.GetLSCard("ridge");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, stormtrooper);
        SensorsOnNorthRidge(scn, rifle);
        int force = scn.GetLSForcePileCount();
        scn.DSDeployCard(rifle);
        scn.DSChooseCard(stormtrooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(stormtrooper, rifle));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void EchoBaseSensorsIgnoresYourOwnCharacters() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var ridge = scn.GetLSCard("ridge");
        scn.StartGame();
        SensorsOnNorthRidge(scn);
        scn.MoveCardsToLSHand(trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(ridge);
        scn.PassAllResponses();
        assertAtLocation(ridge, trooper);
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(trooper));
    }

    @Test
    public void EchoBaseSensorsIsLostIfOpponentOccupiesAnEchoSite() {
        var scn = GetScenario();
        //test1: opponent at another Hoth site does not matter
        var sensors = scn.GetLSCard("sensors");
        var ridge = scn.GetLSCard("ridge");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var corridor = scn.GetDSCard("corridor");
        var tarkin = scn.GetDSCard("tarkin");
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(corridor);
        scn.AttachCardsTo(ridge, sensors);
        scn.MoveCardsToLocation(ridge, tarkin);
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(ridge, sensors)); //test1
        scn.DSDeployCard(stormtrooper);
        scn.DSChooseCard(corridor);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sensors);
    }

    @Test
    public void EchoBaseSensorsIsLostIfYourIceStormIsOnTable() {
        var scn = GetScenario();
        var sensors = scn.GetLSCard("sensors");
        var storm = scn.GetLSCard("storm");
        scn.StartGame();
        SensorsOnNorthRidge(scn);
        scn.MoveCardsToLSHand(storm);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(storm);
        scn.LSChooseCard(scn.GetDSCard("plains"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sensors);
    }

    @Test
    public void EchoBaseSensorsStaysWithOpponentsIceStormOnTable() {
        var scn = GetScenario();
        var sensors = scn.GetLSCard("sensors");
        var ridge = scn.GetLSCard("ridge");
        var dsstorm = scn.GetDSCard("dsstorm");
        scn.StartGame();
        SensorsOnNorthRidge(scn, dsstorm);
        scn.DSDeployCard(dsstorm);
        scn.DSChooseCard(scn.GetDSCard("plains"));
        scn.PassAllResponses();
        assertNotEquals(Zone.HAND, dsstorm.getZone());
        assertTrue(scn.IsAttachedTo(ridge, sensors));
    }
}
