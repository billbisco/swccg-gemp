package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("roll", "8_47");
                    put("wicket", "8_32");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bantha", "1_307");
                    put("scout", "8_175");
                    put("walker", "3_154");
                    put("trooper", "1_194");
                    put("moseisley", "1_295");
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
    public void EwokAndRollStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("roll").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Dark Side deploys a vehicle to the site where Wicket is and Light Side answers with Ewok And Roll. */
        private void DeployVehicleToWicket(VirtualTableScenario scn, PhysicalCardImpl vehicle, int destiny) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLSHand(scn.GetLSCard("roll"));
            scn.MoveCardsToDSHand(vehicle);
            scn.MoveCardsToLocation(site, scn.GetLSCard("wicket"));
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.EnsureDSForcePile(4);
            scn.DSDeployCard(vehicle);
            scn.DSChooseCard(site);
            scn.PassForceUseResponses();
            scn.DSPass();
            scn.PrepareLSDestiny(destiny);
            scn.LSPlayCard(scn.GetLSCard("roll"));
            scn.LSChooseCard(vehicle);
            scn.PassAllResponses();
            assertInZone(Zone.USED_PILE, scn.GetLSCard("roll"));
        }

    @Test
    public void EwokAndRollMakesCreatureVehicleJustDeployedLostWhenDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        assertEquals(2, scn.GetDefense(bantha));
        DeployVehicleToWicket(scn, bantha, 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, bantha);
    }

    @Test
    public void EwokAndRollDoesNothingToCreatureVehicleWhenDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        DeployVehicleToWicket(scn, bantha, 2);
        assertAtLocation(scn.GetDSStartingLocation(), bantha);
    }

    @Test
    public void EwokAndRollCrashesATSTJustDeployedWhenDestinyPlusTwoExceedsArmor() {
        var scn = GetScenario();
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        assertEquals(4, scn.GetArmor(scout));
        DeployVehicleToWicket(scn, scout, 3);
        assertAtLocation(scn.GetDSStartingLocation(), scout);
        assertTrue(scout.isCrashed());
    }

    @Test
    public void EwokAndRollDoesNotCrashATSTWhenDestinyPlusTwoEqualsArmor() {
        var scn = GetScenario();
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        DeployVehicleToWicket(scn, scout, 2);
        assertAtLocation(scn.GetDSStartingLocation(), scout);
        assertFalse(scout.isCrashed());
    }

    @Test
    public void EwokAndRollCanTargetATSTThatJustMovedToWhereYourEwokIsPresent() {
        var scn = GetScenario();
        var roll = scn.GetLSCard("roll");
        var wicket = scn.GetLSCard("wicket");
        var scout = scn.GetDSCard("scout");
        var trooper = scn.GetDSCard("trooper");
        var moseisley = scn.GetDSCard("moseisley");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLSHand(roll);
        scn.MoveCardsToLocation(site, wicket);
        scn.MoveCardsToLocation(moseisley, scout, trooper);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSMoveCard(scout, site);
        scn.PassForceUseResponses();
        scn.PassResponses("MOVING_USING_LANDSPEED");
        scn.LSPlayCard(roll);
        scn.LSChooseCard(scout);
        scn.PrepareLSDestiny(3);
        scn.PassAllResponses();

        assertTrue(scout.isCrashed());
    }

    @Test
    public void EwokAndRollDoesNotTargetOtherVehiclesOrArrivalsWhereNoEwokIsPresent() {
        var scn = GetScenario();
        //test1: an AT-AT is neither a creature vehicle nor an AT-ST
        //test2: the Ewok is at another site
        var roll = scn.GetLSCard("roll");
        var wicket = scn.GetLSCard("wicket");
        var walker = scn.GetDSCard("walker");
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(roll);
        scn.MoveCardsToDSHand(walker, bantha);
        scn.MoveCardsToLocation(site, wicket);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        scn.DSDeployCard(walker);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, walker);
        assertInZone(Zone.HAND, roll);
        assertTrue(scn.AwaitingLSDeployPhaseActions()); //test1
        scn.LSPass();

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wicket);
        scn.DSDeployCard(bantha);
        scn.DSChooseCard(site);
        scn.PassForceUseResponses();
        assertAtLocation(site, bantha); //test2
        assertInZone(Zone.HAND, roll);
    }

    @Test
    public void EwokAndRollAddsTwoToTotalPowerWhileYourEwokIsDefendingABattle() {
        var scn = GetScenario();
        var roll = scn.GetLSCard("roll");
        var wicket = scn.GetLSCard("wicket");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(roll);
        scn.MoveCardsToLocation(site, wicket, trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        int power = scn.GetLSTotalPower();
        scn.DSPass();
        scn.LSPlayCard(roll);
        scn.PassAllResponses();

        assertEquals(power + 2, scn.GetLSTotalPower());
    }

    @Test
    public void EwokAndRollDoesNotAddPowerWhenYourEwokIsAttacking() {
        var scn = GetScenario();
        var roll = scn.GetLSCard("roll");
        var wicket = scn.GetLSCard("wicket");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(roll);
        scn.MoveCardsToLocation(site, wicket, trooper);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.LSCardPlayAvailable(roll));
    }

    @Test
    public void EwokAndRollDoesNotAddPowerWhenYourEwokIsNotInTheBattle() {
        var scn = GetScenario();
        var roll = scn.GetLSCard("roll");
        var wicket = scn.GetLSCard("wicket");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(roll);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wicket);
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(roll));
    }
}
