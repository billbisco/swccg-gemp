package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Played tests of the Cloud City printed texts (text: PrintedRulesTextStatesTests); each clause is compared with the current card.
 */
public class PrintedRulesCloudCityTests {

    private static VirtualTableScenario scenario(Map<String, String> ls, Map<String, String> ds) {
        return new VirtualTableScenario(new HashMap<>(ls), new HashMap<>(ds), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, // Chasm Walkway, Tatooine: Marketplace
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    // ---- Hindsight: at the end of every turn (current: once during each draw phase) ----

    private static VirtualTableScenario hindsight(String id, boolean withWookiee) {
        var scn = scenario(Map.of("hindsight", id, "threepio", "1_5", "chewie", "2_3"), Map.of("trooper", "1_194"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("threepio"));
        if (withWookiee)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        scn.AttachCardsTo(scn.GetLSCard("threepio"), scn.GetLSCard("hindsight"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(1));
        return scn;
    }

    /** Both players pass from the current draw phase until Light Side may use Hindsight or the next turn began. */
    private static boolean mayExamineAtEndOfTurn(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentPhase() != Phase.ACTIVATE; i++) {
            if (scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("hindsight"), "Examine"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void HindsightPrintedExaminesUsedPileAtTheEndOfEitherPlayersTurn() {
        for (boolean lightTurn : new boolean[]{true, false}) {
            var scn = hindsight("5_26o", false);
            if (lightTurn)
                scn.SkipToLSTurn(Phase.DRAW);
            else
                scn.SkipToDSTurn(Phase.DRAW);
            scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(2));
            assertFalse("not during the draw phase", scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("hindsight")));
            assertTrue(mayExamineAtEndOfTurn(scn));
            assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("hindsight"), "Examine"));
            scn.LSUseCardAction(scn.GetLSCard("hindsight"), "Examine");
            assertTrue(scn.LSAnyDecisionsAvailable());
        }
    }

    @Test
    public void HindsightPrintedDoesNothingWhileThreepioIsPresentWithAWookiee() {
        var scn = hindsight("5_26o", true);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(2));
        assertFalse(mayExamineAtEndOfTurn(scn));
    }

    @Test
    public void HindsightCurrentExaminesUsedPileDuringTheDrawPhase() {
        var scn = hindsight("5_26", false);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("hindsight"), "Examine"));
    }

    // ---- Gambler's Luck: any gambler defending alone (current: your gambler) ----

    private static VirtualTableScenario gamblersLuck(String id, boolean yourGamblerDefends) {
        var scn = scenario(Map.of("luck", id, "devaronian", "6_10", "luke", "1_19"), Map.of("thul", "6_125", "vader", "1_168"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("luck"));
        if (yourGamblerDefends) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("devaronian"), scn.GetDSCard("vader"));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.DSPass();
        } else {
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("thul"));
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
        }
        return scn;
    }

    @Test
    public void GamblersLuckPrintedAddsBattleDestinyWhenAnOpponentsGamblerDefendsAlone() {
        var scn = gamblersLuck("5_48o", false);
        int destiny = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("luck"));
        scn.PassAllResponses();
        assertEquals(destiny + 1, scn.GetLSBattleDestinyCount());

        scn = gamblersLuck("5_48", false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("luck")));
    }

    @Test
    public void GamblersLuckPrintedStillAddsBattleDestinyForYourOwnGambler() {
        for (String id : new String[]{"5_48o", "5_48"}) {
            var scn = gamblersLuck(id, true);
            int destiny = scn.GetLSBattleDestinyCount();
            scn.LSPlayCard(scn.GetLSCard("luck"));
            scn.PassAllResponses();
            assertEquals(id, destiny + 1, scn.GetLSBattleDestinyCount());
        }
    }

    // ---- Higher Ground: the target of your weapon is power -4; one battle destiny canceled before it is drawn ----

    private static VirtualTableScenario higherGround(String id) {
        var scn = scenario(Map.of("ground", id, "luke", "1_19", "rifle", "1_153"),
                Map.of("vader", "1_168", "dewback", "7_312", "pilot", "1_194"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("dewback"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ground"));
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureLSForcePile(5);
        return scn;
    }

    @Test
    public void HigherGroundPrintedReducesPowerOfAVehicleYourWeaponCouldBeFiredAt() {
        var scn = higherGround("5_50o");
        var dewback = scn.GetDSCard("dewback");
        assertTrue(scn.GetPower(dewback) > 0);
        scn.LSPlayCard(scn.GetLSCard("ground"), "USED");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("rifle")))
            scn.LSChooseCard(scn.GetLSCard("rifle"));
        assertTrue(scn.LSHasCardChoicesAvailable(dewback, scn.GetDSCard("vader")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(dewback);
        scn.PassAllResponses();
        assertEquals(0, scn.GetPower(dewback));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("ground"));
        assertFalse("used instead of firing", scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("rifle"), "Fire"));
    }

    @Test
    public void HigherGroundCurrentReducesPowerOfACharacterOnly() {
        var scn = higherGround("5_50");
        scn.LSPlayCard(scn.GetLSCard("ground"), "USED");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("rifle")))
            scn.LSChooseCard(scn.GetLSCard("rifle"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("dewback")));
    }

    @Test
    public void HigherGroundPrintedCancelsABattleDestinyBeforeItIsDrawn() {
        var scn = higherGround("5_50o");
        int force = scn.GetLSForcePileCount();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        int ownDestiny = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("ground"), "LOST");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSBattleDestinyCount());
        assertEquals(ownDestiny, scn.GetLSBattleDestinyCount());
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("ground"));

        scn = higherGround("5_50");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("ground"), "LOST"));
    }

    // ---- End This Destructive Conflict: one battle destiny canceled before it is drawn ----

    private static VirtualTableScenario destructiveConflict(String id) {
        var scn = scenario(Map.of("luke", "1_19"), Map.of("conflict", id, "vader", "1_168"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("conflict"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureDSForcePile(3);
        return scn;
    }

    @Test
    public void EndThisDestructiveConflictPrintedCancelsABattleDestinyBeforeItIsDrawn() {
        var scn = destructiveConflict("5_139o");
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.DSPlayCard(scn.GetDSCard("conflict"), "LOST");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSBattleDestinyCount());
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("conflict"));

        scn = destructiveConflict("5_139");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("conflict")));
    }

    // ---- Put That Down / Force Field: any targeting of your character in battle, not only by a weapon ----

    private static VirtualTableScenario putThatDown(String id, int force) {
        var scn = scenario(Map.of("put", id, "luke", "1_19"), Map.of("wounded", "6_161", "tusken", "1_196"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tusken"));
        scn.MoveCardsToLSHand(scn.GetLSCard("put"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wounded"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.DSPlayCard(scn.GetDSCard("wounded"));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")))
            scn.DSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void PutThatDownPrintedCancelsAnInterruptsTargetingOfYourCharacterInBattle() {
        var scn = putThatDown("5_65o", 3);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("put"), "Cancel targeting"));
        scn.LSPlayCard(scn.GetLSCard("put"), "Cancel targeting");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("luke")));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("put"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void PutThatDownPrintedNeedsThreeForce() {
        var scn = putThatDown("5_65o", 2);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("put")));
    }

    @Test
    public void PutThatDownCurrentDoesNotCancelAnInterruptsTargeting() {
        var scn = putThatDown("5_65", 3);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("put")));
        scn.PassAllResponses();
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("luke")));
    }

    /** Dark Side initiates a battle at Docking Bay 94 and Light Side answers with Fallen Portal on Tarkin. */
    private static VirtualTableScenario forceField(String id) {
        var scn = scenario(Map.of("portal", "6_66", "han", "1_11", "bay", "1_129"), Map.of("field", id, "tarkin", "1_179"));
        var bay = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetLSCard("han"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("portal"));
        scn.MoveCardsToDSHand(scn.GetDSCard("field"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSInitiateBattle(bay);
        scn.PassForceUseResponses();
        scn.PrepareLSDestiny(6);
        scn.LSPlayCard(scn.GetLSCard("portal"));
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("tarkin")))
            scn.LSChooseCard(scn.GetDSCard("tarkin"));
        return scn;
    }

    @Test
    public void ForceFieldPrintedCancelsAnInterruptsTargetingOfYourCharacterInBattle() {
        var scn = forceField("5_142o");
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("field"), "Cancel targeting"));
        scn.DSPlayCard(scn.GetDSCard("field"), "Cancel targeting");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("bay"), scn.GetDSCard("tarkin"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("field"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("portal"));
    }

    @Test
    public void ForceFieldCurrentDoesNotCancelAnInterruptsTargeting() {
        var scn = forceField("5_142");
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("field")));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("tarkin"));
    }

    // ---- Boba Fett: adds power to starships only; Slave I bonuses whenever he is aboard ----

    /** Slave I at Kessel with Fett aboard as pilot or passenger. */
    private static VirtualTableScenario slaveI(String id, boolean asPilot) {
        var scn = scenario(Map.of("xwing", "1_146"), Map.of("boba", id, "slave", "5_177", "bossk", "4_92", "kessel", "1_288"));
        var kessel = scn.GetDSCard("kessel");
        var slave = scn.GetDSCard("slave");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, slave);
        if (asPilot) {
            scn.BoardAsPilot(slave, scn.GetDSCard("boba"));
        } else {
            scn.BoardAsPassenger(slave, scn.GetDSCard("boba"));
        }
        return scn;
    }

    @Test
    public void BobaFettPrintedAddsManeuverToSlaveIEvenAsAPassenger() {
        for (String id : new String[]{"5_91o", "5_91"}) {
            var piloting = slaveI(id, true);
            assertEquals(id, 4 + 2, piloting.GetManeuver(piloting.GetDSCard("slave")));
            assertEquals(id, 4 + 3, piloting.GetPower(piloting.GetDSCard("slave")));
        }
        var printed = slaveI("5_91o", false);
        printed.BoardAsPilot(printed.GetDSCard("slave"), printed.GetDSCard("bossk"));
        var current = slaveI("5_91", false);
        current.BoardAsPilot(current.GetDSCard("slave"), current.GetDSCard("bossk"));
        assertEquals(current.GetManeuver(current.GetDSCard("slave")) + 2, printed.GetManeuver(printed.GetDSCard("slave")));
        assertEquals(current.GetPower(current.GetDSCard("slave")), printed.GetPower(printed.GetDSCard("slave")));
    }

    @Test
    public void BobaFettPrintedAddsPowerOnlyToStarships() {
        Map<String, Integer> power = new HashMap<>();
        for (String id : new String[]{"5_91o", "5_91"}) {
            var scn = scenario(Map.of("trooper", "1_28"), Map.of("boba", id, "walker", "3_157"));
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"));
            scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("boba"));
            power.put(id, scn.GetPower(scn.GetDSCard("walker")));
        }
        assertEquals(power.get("5_91") - 3, (int) power.get("5_91o"));
    }

    // ---- Ability, Ability, Ability: opponent may choose to lose 2 Force at any time in the deploy phase ----

    private static VirtualTableScenario ability(String id) {
        var scn = scenario(Map.of("rebel", "1_28"), Map.of("ability", id, "vader", "1_168"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLSSideOfTable(scn.GetDSCard("ability"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn;
    }

    private static void passDeployPhase(VirtualTableScenario scn) {
        for (int i = 0; i < 30 && scn.GetCurrentPhase() == Phase.DEPLOY; i++) {
            if (scn.AwaitingLSForceLossPayment())
                scn.LSPayForceLossFromReserveDeck();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void AbilityAbilityAbilityPrintedLetsOpponentLoseTwoForceDuringTheDeployPhaseInsteadOfAtItsEnd() {
        var scn = ability("5_110o");
        int lost = scn.GetLSLostPileCount();
        assertTrue(scn.LSCardActionAvailable(scn.GetDSCard("ability"), "Lose 2 Force"));
        scn.LSUseCardAction(scn.GetDSCard("ability"), "Lose 2 Force");
        for (int i = 0; i < 20 && scn.GetLSLostPileCount() < lost + 2; i++) {
            if (scn.AwaitingLSForceLossPayment())
                scn.LSPayForceLossFromReserveDeck();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(Phase.DEPLOY, scn.GetCurrentPhase());
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        scn.PassAllResponses();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetDSCard("ability"), "Lose 2 Force"));
        passDeployPhase(scn);
        assertEquals("no second loss at the end of the phase", lost + 2, scn.GetLSLostPileCount());
    }

    @Test
    public void AbilityAbilityAbilityPrintedTakesTwoForceAtTheEndWhenNoChoiceWasMade() {
        for (String id : new String[]{"5_110o", "5_110"}) {
            var scn = ability(id);
            int lost = scn.GetLSLostPileCount();
            assertEquals(id, id.endsWith("o"), scn.LSCardActionAvailable(scn.GetDSCard("ability")));
            passDeployPhase(scn);
            assertEquals(id, lost + 2, scn.GetLSLostPileCount());
        }
    }

    // ---- Special Delivery: a captive may be delivered again ----

    private static boolean secondDeliveryOfTheSameCaptiveCounts(String id) {
        var scn = scenario(Map.of("rebel", "1_28"), Map.of("delivery1", id, "delivery2", id, "tower", "5_172", "vader", "1_168", "tarkin", "1_179"));
        var rebel = scn.GetLSCard("rebel");
        var tower = scn.GetDSCard("tower");
        var trooper = scn.GetDSFiller(1);
        scn.StartGame();
        scn.MoveLocationToTable(tower);
        scn.AttachCardsTo(tower, scn.GetDSCard("delivery1"));
        scn.MoveCardsToLocation(tower, trooper);
        scn.CaptureCardWith(trooper, rebel);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSChooseAction("Deliver captive to prison");
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("delivery1"));
        scn.PassResponses("SPECIAL_DELIVERY_COMPLETED");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetDSCard("vader"));

        // The trooper takes the captive out of the prison (a prisoner transfer) and delivers the captive again
        scn.AttachCardsTo(tower, scn.GetDSCard("delivery2"));
        scn.PassAllResponses();
        if (!scn.DSAnyDecisionsAvailable())
            scn.LSPass();
        assertTrue(rebel.isImprisoned());
        scn.DSChooseAction("Take imprisoned captive into custody");
        scn.PassAllResponses();
        assertEquals(trooper, rebel.getEscort());
        if (!scn.DSAnyDecisionsAvailable())
            scn.LSPass();
        scn.DSChooseAction("Deliver captive to prison");
        scn.LSPass();
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("delivery2"));
    }

    @Test
    public void SpecialDeliveryPrintedCountsASecondDeliveryOfTheSameCaptive() {
        assertTrue(secondDeliveryOfTheSameCaptiveCounts("5_123o"));
        assertFalse(secondDeliveryOfTheSameCaptiveCounts("5_123"));
    }
}
