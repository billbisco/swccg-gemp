package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Captures made through real cards.
 * <ul>
 *   <li>We Have A Prisoner (2_142): "Use 1 Force if opponent's character is about to be lost or forfeited from battle.
 *   It is captured instead." Darth Vader (1_168, power 6, a warrior who can escort) battles a Rebel Trooper (power 1)
 *   at Dark's Marketplace; Light forfeits the trooper to the 5 battle damage and Dark captures it, seizing with
 *   Vader.</li>
 *   <li>I Will Find Them Quickly, Master (11_071): "If Maul present with Amidala and opponent has no Jedi there, she is
 *   captured." Darth Maul (11_054) and Queen Amidala (14_025).</li>
 *   <li>Bounty (5_113) on Leia Organa (1_017, forfeit 6), captured at Jabba's Palace: Dungeon (a prison) and seized by
 *   Boba Fett (5_091, a bounty hunter; his captive is forfeit +5), then delivered to the prison: Dark retrieves
 *   6 + 5 - 2 = 9 Force.</li>
 * </ul>
 * Earlier captives for the "at once" rows are put in place with {@code CaptureCardWith}, escorted by Stormtroopers
 * at Light's Chasm Walkway, away from the battle.
 */
final class CaptureHarness {
    private CaptureHarness() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_028");
                    put("trooper1", "1_028");
                    put("trooper2", "1_028");
                    put("trooper3", "1_028");
                    put("trooper4", "1_028");
                    put("leia", "1_017");
                    put("amidala", "14_025");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("storm1", "1_194");
                    put("storm2", "1_194");
                    put("storm3", "1_194");
                    put("storm4", "1_194");
                    put("prisoner", "2_142");
                    put("maul", "11_054");
                    put("findthem", "11_071");
                    put("boba", "5_091");
                    put("bounty", "5_113");
                    put("dungeon", "6_164");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark already holds {@code count} Rebel Troopers (trooper1..), each escorted by a Stormtrooper at Chasm Walkway. */
    static void darkAlreadyHolds(VirtualTableScenario scn, int count) {
        var walkway = scn.GetLSStartingLocation();
        for (int i = 1; i <= count; i++) {
            scn.MoveCardsToLocation(walkway, scn.GetDSCard("storm" + i));
            scn.CaptureCardWith(scn.GetDSCard("storm" + i), scn.GetLSCard("trooper" + i));
            assertTrue(scn.GetLSCard("trooper" + i).isCaptive());
        }
    }

    /** Vader battles the Rebel Trooper; Light forfeits it to the battle damage and We Have A Prisoner captures it. */
    static void vaderCapturesTrooper(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), trooper);
        scn.MoveCardsToDSHand(scn.GetDSCard("prisoner"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);

        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        // Vader 6 against the trooper 1: Light owes 5.
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(trooper);
        // Dark answers the forfeit: 1 Force, the trooper is captured instead.
        scn.DSPlayCard(scn.GetDSCard("prisoner"));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        // Vader is the only escort present, so seizing picks him.
        scn.DSChooseOption("Seize");
        scn.PassAllResponses();

        assertTrue(trooper.isCaptive());
        assertEquals(scn.GetDSCard("vader"), trooper.getAttachedTo());
        // The forfeit was replaced by the capture: the trooper's forfeit 2 still counts, Light pays the other 3.
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Same battle, but Dark lets the forfeit happen: the trooper (forfeit 2) goes to the Lost Pile, Light pays 3 more. */
    static void vaderBattlesAndTrooperIsForfeited(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), trooper);
        scn.MoveCardsToDSHand(scn.GetDSCard("prisoner"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);

        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Maul, a Stormtrooper and Queen Amidala at Dark's Marketplace; Dark deploys I Will Find Them Quickly, Master. */
    static void findThemQuickly(VirtualTableScenario scn, String escortKey) {
        var site = scn.GetDSStartingLocation();
        var amidala = scn.GetLSCard("amidala");
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetDSCard("storm1"), amidala);
        scn.MoveCardsToDSHand(scn.GetDSCard("findthem"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);

        scn.DSDeployCard(scn.GetDSCard("findthem"));
        // Light passes the deploy; the Effect's required trigger captures Amidala.
        scn.PassAllResponses();
        scn.DSChooseOption("Seize");
        scn.DSChooseCard(scn.GetDSCard(escortKey));
        scn.PassAllResponses();

        assertTrue(amidala.isCaptive());
        assertEquals(scn.GetDSCard(escortKey), amidala.getAttachedTo());
    }

    /** Boba Fett and Leia at Jabba's Palace: Dungeon, Dark's first deploy phase. */
    static void bobaAndLeiaAtTheDungeon(VirtualTableScenario scn) {
        var dungeon = scn.GetDSCard("dungeon");
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLocation(dungeon, scn.GetDSCard("boba"), scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(scn.GetDSCard("prisoner"), scn.GetDSCard("bounty"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
    }

    /** Dark deploys Bounty on Leia. */
    static void bountyOnLeia(VirtualTableScenario scn) {
        var leia = scn.GetLSCard("leia");
        scn.DSDeployCard(scn.GetDSCard("bounty"));
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        assertEquals(leia, scn.GetDSCard("bounty").getAttachedTo());
    }

    /** Boba battles Leia (4 against 3); Light forfeits her to the 1 battle damage; We Have A Prisoner, seized by Boba. */
    static void bobaCapturesLeia(VirtualTableScenario scn) {
        var dungeon = scn.GetDSCard("dungeon");
        var leia = scn.GetLSCard("leia");
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dungeon);
        scn.SkipToDamageSegment(false);
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(leia);
        scn.DSPlayCard(scn.GetDSCard("prisoner"));
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        // At a prison Dark may also imprison; it seizes with Boba, the only escort present.
        scn.DSChooseOption("Seize");
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("boba"), leia.getAttachedTo());
        // Leia's forfeit 6 covered the 1 battle damage: the battle is over.
        assertFalse(scn.IsActiveBattle());
    }

    /** Next Dark move phase: Boba delivers Leia to the Dungeon. Ten cards wait in Dark's Lost Pile to retrieve. */
    static void bobaDeliversLeia(VirtualTableScenario scn) {
        scn.SkipToDSTurn(Phase.MOVE);
        for (int i = 1; i <= 10; i++)
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(i));
        scn.DSUseCardAction(scn.GetDSCard("boba"), "Deliver captive to prison");
    }

    static void assertHeldByDark(VirtualTableScenario scn, PhysicalCardImpl... captives) {
        for (PhysicalCardImpl captive : captives)
            assertTrue(captive.getTitle() + " should be captive", captive.isCaptive());
    }
}
