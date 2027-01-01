package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The table every batch b04 test starts from (Jabba's court, second half): default sites (Light's Cloud City: Chasm
 * Walkway, Dark's Tatooine: Marketplace) plus Light's Jabba's Palace: Audience Chamber, put on table by
 * {@link #start}; 20 filler cards a side, Open format. Plus the deploy and battle steps the tests share.
 */
final class B04Table {
    private B04Table() {
    }

    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark) {
        light.put("chamber", "6_081");  // Jabba's Palace: Audience Chamber (Jabba's Palace)
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Starts the game and puts Light's Jabba's Palace: Audience Chamber on table. */
    static void start(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(chamber(scn));
        assertTrue(chamber(scn).getZone().isInPlay());
    }

    /** Jabba's Palace: Audience Chamber. */
    static PhysicalCardImpl chamber(VirtualTableScenario scn) {
        return scn.GetLSCard("chamber");
    }

    /** Tatooine: Marketplace, a site that is not the Audience Chamber. */
    static PhysicalCardImpl marketplace(VirtualTableScenario scn) {
        return scn.GetDSStartingLocation();
    }

    /** Light deploys {@code card} from hand to {@code where} in its next deploy phase, with {@code force} Force. */
    static void lightDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(force);
        scn.LSDeployCard(card);
        scn.LSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
    }

    /**
     * Light's next deploy phase: Light deploys {@code captive} (a card that deploys only as an escorted captive, such
     * as Princess Leia Organa, which deploys free) from hand as the captive of Dark's {@code escort}.
     */
    static void lightDeploysAsCaptive(VirtualTableScenario scn, PhysicalCardImpl captive, PhysicalCardImpl escort) {
        scn.MoveCardsToLSHand(captive);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(captive);
        scn.LSChooseCard(escort);
        scn.PassAllResponses();
        assertTrue(captive.isCaptive());
        assertEquals(escort, captive.getAttachedTo());
    }

    /** Dark deploys {@code card} from hand to {@code where} in its first deploy phase, with {@code force} Force. */
    static void darkDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
    }

    /** Dark battles at {@code site} without battle destiny; Light owes {@code damage} and pays it from the Reserve Deck. */
    static void darkBattlesAndWins(VirtualTableScenario scn, PhysicalCardImpl site, int damage) {
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Dark battles at {@code site} without battle destiny and loses; Dark owes {@code damage} from the Reserve Deck. */
    static void darkBattlesAndLoses(VirtualTableScenario scn, PhysicalCardImpl site, int damage) {
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Light battles at {@code site} without battle destiny; Dark owes {@code damage} and pays it from the Reserve Deck. */
    static void lightBattlesAndWins(VirtualTableScenario scn, PhysicalCardImpl site, int damage) {
        lightBattlesToDamage(scn, site);
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Light battles at {@code site} without battle destiny and loses; Light owes {@code damage} from the Reserve Deck. */
    static void lightBattlesAndLoses(VirtualTableScenario scn, PhysicalCardImpl site, int damage) {
        lightBattlesToDamage(scn, site);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Light's next battle phase: Light battles at {@code site}; both sides pass battle destiny; stops at the damage segment. */
    static void lightBattlesToDamage(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToLSTurn(Phase.BATTLE);
        lightBattlesNowToDamage(scn, site);
    }

    /** Light's current turn goes on to its battle phase and battles at {@code site}, as {@link #lightBattlesToDamage}. */
    static void lightBattlesThisTurnToDamage(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToPhase(Phase.BATTLE);
        lightBattlesNowToDamage(scn, site);
    }

    private static void lightBattlesNowToDamage(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
    }
}
