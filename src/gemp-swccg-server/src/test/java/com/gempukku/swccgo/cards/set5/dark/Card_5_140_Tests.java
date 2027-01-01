package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_140_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("escort", "5_140");
                    put("car", "7_311");
                    put("car2", "7_311");
                    put("tie", "1_304");
                    put("clouds", "5_174");
                    put("clouds2", "5_174");
                    put("bespin", "5_164");
                    put("bay", "5_169");
                    put("plaza", "5_173");
                }},
                10, 10,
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
    public void FlightEscortStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("escort").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        private void SetUpBespin(VirtualTableScenario scn) {
            scn.MoveLocationToTable(scn.GetDSCard("bespin"));
            scn.MoveLocationToTable(scn.GetDSCard("clouds"));
            scn.MoveLocationToTable(scn.GetDSCard("bay"));
            scn.MoveCardsToDSHand(scn.GetDSCard("escort"));
        }

    @Test
    public void FlightEscortRelocatesStarfighterToRelatedSystemDuringYourMovePhase() {
        var scn = GetScenario();
        //test1: the choice is related docking bays and systems only
        //test2: the starfighter ends at the chosen system, at no Force cost
        var escort = scn.GetDSCard("escort");
        var car = scn.GetDSCard("car");
        var car2 = scn.GetDSCard("car2");
        var tie = scn.GetDSCard("tie");
        var clouds = scn.GetDSCard("clouds");
        var clouds2 = scn.GetDSCard("clouds2");
        var bespin = scn.GetDSCard("bespin");
        var bay = scn.GetDSCard("bay");
        var plaza = scn.GetDSCard("plaza");

        scn.StartGame();
        SetUpBespin(scn);
        scn.MoveLocationToTable(clouds2);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(clouds, car, car2, tie);
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();

        assertTrue(scn.DSCardPlayAvailable(escort, "Relocate"));
        scn.DSPlayCard(escort, "Relocate");
        scn.DSChooseCard(tie);
        assertTrue(scn.DSHasCardChoicesAvailable(bespin, bay));
        assertTrue(scn.DSHasCardChoicesNotAvailable(clouds, clouds2, plaza)); //test1
        scn.DSChooseCard(bespin);
        scn.PassAllResponses();

        assertAtLocation(bespin, tie); //test2
        assertAtLocation(clouds, car, car2);
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, escort);
    }

    @Test
    public void FlightEscortRelocatesStarfighterToRelatedDockingBay() {
        var scn = GetScenario();
        var escort = scn.GetDSCard("escort");
        var car = scn.GetDSCard("car");
        var car2 = scn.GetDSCard("car2");
        var tie = scn.GetDSCard("tie");
        var clouds = scn.GetDSCard("clouds");
        var bay = scn.GetDSCard("bay");

        scn.StartGame();
        SetUpBespin(scn);
        scn.MoveCardsToLocation(clouds, car, car2, tie);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPlayCard(escort, "Relocate");
        scn.DSChooseCard(tie);
        scn.DSChooseCard(bay);
        scn.PassAllResponses();

        assertAtLocation(bay, tie);
    }

    @Test
    public void FlightEscortRequiresTwoCombatVehiclesAtTheSameCloudSector() {
        var scn = GetScenario();
        var escort = scn.GetDSCard("escort");
        var car = scn.GetDSCard("car");
        var car2 = scn.GetDSCard("car2");
        var tie = scn.GetDSCard("tie");
        var clouds = scn.GetDSCard("clouds");
        var clouds2 = scn.GetDSCard("clouds2");

        scn.StartGame();
        SetUpBespin(scn);
        scn.MoveLocationToTable(clouds2);
        scn.MoveCardsToLocation(clouds, car, tie);
        scn.MoveCardsToLocation(clouds2, car2);
        scn.SkipToDSTurn(Phase.MOVE);

        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(escort));
    }

    @Test
    public void FlightEscortRequiresStarfighterPresentWithTheVehicles() {
        var scn = GetScenario();
        var escort = scn.GetDSCard("escort");
        var car = scn.GetDSCard("car");
        var car2 = scn.GetDSCard("car2");
        var tie = scn.GetDSCard("tie");
        var clouds = scn.GetDSCard("clouds");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();
        SetUpBespin(scn);
        scn.MoveCardsToLocation(clouds, car, car2);
        scn.MoveCardsToLocation(bespin, tie);
        scn.SkipToDSTurn(Phase.MOVE);

        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(escort));
    }

    @Test
    public void FlightEscortCannotRelocateOutsideYourMovePhase() {
        var scn = GetScenario();
        var escort = scn.GetDSCard("escort");
        var car = scn.GetDSCard("car");
        var car2 = scn.GetDSCard("car2");
        var tie = scn.GetDSCard("tie");
        var clouds = scn.GetDSCard("clouds");

        scn.StartGame();
        SetUpBespin(scn);
        scn.MoveCardsToLocation(clouds, car, car2, tie);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(escort));

        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(escort));
    }

    @Test
    public void FlightEscortAddsOneBattleDestinyWhenYourCombatVehicleDefendsAtCloudSector() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var escort = scn.GetDSCard("escort");
        var car = scn.GetDSCard("car");
        var car2 = scn.GetDSCard("car2");
        var clouds = scn.GetDSCard("clouds");

        scn.StartGame();
        SetUpBespin(scn);
        scn.MoveCardsToLocation(clouds, car, car2, xwing);
        scn.LSStartBattleAndSkipToWeaponsSegment(clouds);
        scn.LSPass();
        assertEquals(1, scn.GetDSBattleDestinyCount());

        assertTrue(scn.DSCardPlayAvailable(escort, "Add one battle destiny"));
        scn.DSPlayCard(escort, "Add one battle destiny");
        scn.PassAllResponses();

        assertEquals(2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void FlightEscortDoesNotAddBattleDestinyWhenYourCombatVehicleIsAttacking() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var escort = scn.GetDSCard("escort");
        var car = scn.GetDSCard("car");
        var car2 = scn.GetDSCard("car2");
        var clouds = scn.GetDSCard("clouds");

        scn.StartGame();
        SetUpBespin(scn);
        scn.MoveCardsToLocation(clouds, car, car2, xwing);
        scn.DSStartBattleAndSkipToWeaponsSegment(clouds);

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(escort));
    }

    @Test
    public void FlightEscortDoesNotAddBattleDestinyWhenOnlyYourStarfighterDefends() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var escort = scn.GetDSCard("escort");
        var tie = scn.GetDSCard("tie");
        var clouds = scn.GetDSCard("clouds");

        scn.StartGame();
        SetUpBespin(scn);
        scn.MoveCardsToLocation(clouds, tie, xwing);
        scn.LSStartBattleAndSkipToWeaponsSegment(clouds);
        scn.LSPass();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(escort));
    }

    @Test
    public void FlightEscortDoesNotAddBattleDestinyWhenYourCombatVehicleDefendsAtSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var escort = scn.GetDSCard("escort");
        var car = scn.GetDSCard("car");
        var clouds = scn.GetDSCard("clouds");

        scn.StartGame();
        SetUpBespin(scn);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, car, luke);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSPass();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(escort));
    }
}
