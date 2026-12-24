package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_41_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plan", "12_41");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("maneuvers", "1_241");
                    put("maneuvers2", "1_241");
                    put("warrior", "1_194");
                    put("tie", "1_304");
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
    public void BattlePlanAndDrawTheirFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("plan").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BattlePlanAndDrawTheirFireDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var plan = scn.GetLSCard("plan");

        scn.StartGame();
        scn.MoveCardsToLSHand(plan);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(plan);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, plan);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), plan, Title.Alter));
    }

    @Test
    public void BattlePlanAndDrawTheirFireLetsYouInitiateBattlesForFree() {
        var scn = GetScenario();
        var plan = scn.GetLSCard("plan");
        var luke = scn.GetLSCard("luke");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, warrior);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(scn.LSCanInitiateBattle(scn.GetDSStartingLocation()));
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void BattlePlanAndDrawTheirFireDoesNotLetOpponentInitiateBattlesForFree() {
        var scn = GetScenario();
        var plan = scn.GetLSCard("plan");
        var luke = scn.GetLSCard("luke");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, warrior);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCanInitiateBattle(scn.GetDSStartingLocation()));
    }

    private void PutTIEAndInterruptsInPlace(VirtualTableScenario scn) {
        var plan = scn.GetLSCard("plan");
        var luke = scn.GetLSCard("luke");
        var system = scn.GetLSCard("system");
        var maneuvers = scn.GetDSCard("maneuvers");
        var maneuvers2 = scn.GetDSCard("maneuvers2");
        var warrior = scn.GetDSCard("warrior");
        var tie = scn.GetDSCard("tie");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, tie);
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, warrior);
        scn.MoveCardsToDSHand(maneuvers, maneuvers2);
    }

    @Test
    public void BattlePlanAndDrawTheirFireMakesOpponentUseOneForceForEachInterruptDuringBattleYouInitiate() {
        var scn = GetScenario();
        //test1: costs 1 Force
        //test2: not playable with an empty Force Pile
        var maneuvers = scn.GetDSCard("maneuvers");
        var maneuvers2 = scn.GetDSCard("maneuvers2");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        PutTIEAndInterruptsInPlace(scn);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(1);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(maneuvers2));
        scn.DSPlayCard(maneuvers);
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, maneuvers);
        assertEquals(0, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(maneuvers2)); //test2
    }

    @Test
    public void BattlePlanAndDrawTheirFireDoesNotMakeOpponentUseForceForInterruptDuringBattleOpponentInitiates() {
        var scn = GetScenario();
        var maneuvers = scn.GetDSCard("maneuvers");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        PutTIEAndInterruptsInPlace(scn);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DrainDSForcePileTo(0);
        scn.DSPlayCard(maneuvers);
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, maneuvers);
    }

    @Test
    public void BattlePlanAndDrawTheirFireDoesNotMakeOpponentUseForceForInterruptOutsideBattle() {
        var scn = GetScenario();
        var maneuvers = scn.GetDSCard("maneuvers");

        scn.StartGame();
        PutTIEAndInterruptsInPlace(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(maneuvers));
    }

    @Test
    public void BattlePlanAndDrawTheirFireMakesYouUseThreeForceToInitiateForceDrain() {
        var scn = GetScenario();
        var plan = scn.GetLSCard("plan");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DrainLSForcePileTo(3);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(scn.IsActiveForceDrain());
    }

    @Test
    public void BattlePlanAndDrawTheirFireMakesOpponentUseThreeForceToInitiateForceDrain() {
        var scn = GetScenario();
        var plan = scn.GetLSCard("plan");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(3);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertTrue(scn.IsActiveForceDrain());
    }

    @Test
    public void BattlePlanAndDrawTheirFireStopsForceDrainThatCannotBePaidFor() {
        var scn = GetScenario();
        //test1: a battleground system alone does not help, and 2 Force is not enough
        var plan = scn.GetLSCard("plan");
        var system = scn.GetLSCard("system");
        var maneuvers = scn.GetDSCard("maneuvers");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(system, tie);
        scn.MoveCardsToDSHand(maneuvers);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(2);
        scn.DSPlayCard(maneuvers);
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSForceDrainAvailable(system)); //test1
    }

    @Test
    public void BattlePlanAndDrawTheirFireDoesNotChargePlayerWhoOccupiesBattlegroundSiteAndSystem() {
        var scn = GetScenario();
        //test1: Dark Side occupies both and drains for free
        //test2: Light Side occupies only the site and still pays
        var plan = scn.GetLSCard("plan");
        var luke = scn.GetLSCard("luke");
        var system = scn.GetLSCard("system");
        var warrior = scn.GetDSCard("warrior");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(system, tie);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        assertEquals(force, scn.GetDSForcePileCount()); //test1
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        force = scn.GetLSForcePileCount();
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void BattlePlanAndDrawTheirFireDoesNotChargeYouWhileYouOccupyBattlegroundSiteAndSystem() {
        var scn = GetScenario();
        var plan = scn.GetLSCard("plan");
        var luke = scn.GetLSCard("luke");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(system, xwing);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        assertEquals(force, scn.GetLSForcePileCount());
    }
}
