package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Weather that makes characters missing or lost, played through the cards' own actions.
 * <ul>
 *   <li>Ice Storm (Dark 3_104, Light 3_037) deploys at the outermost marker, Hoth: Ice Plains (5th marker, exterior).
 *   Every character present there goes missing.</li>
 *   <li>Sandwhirl (Dark 6_148, Light 6_057) deploys on Tatooine: Desert (exterior). Every non-Jawa, non-Tusken
 *   character present goes missing.</li>
 *   <li>Gravel Storm (Dark 1_247) targets an opponent's character present at Tatooine: Dune Sea. Lost if destiny &gt;
 *   ability.</li>
 * </ul>
 * Victims: Rebel Trooper (Light, ability 1) and Stormtrooper (Dark, ability 1).
 */
final class WeatherHarness {
    private WeatherHarness() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_028");
                    put("ice", "3_037");
                    put("sandwhirl", "6_057");
                    put("dune", "1_130");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("ice", "3_104");
                    put("sandwhirl", "6_148");
                    put("gravel", "1_247");
                    put("plains", "3_148");
                    put("desert", "6_169");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark deploys its Ice Storm to Hoth: Ice Plains in its first deploy phase. Every victim there goes missing. */
    static void darkIceStorm(VirtualTableScenario scn, PhysicalCardImpl... victims) {
        var plains = scn.GetDSCard("plains");
        var ice = scn.GetDSCard("ice");
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, victims);
        scn.MoveCardsToDSHand(ice);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);

        scn.DSDeployCard(ice);
        scn.DSChooseCard(plains);
        // Light passes the deploy; the storm's required trigger makes everyone present missing.
        scn.PassAllResponses();

        assertEquals(Zone.ATTACHED, ice.getZone());
        assertAllMissing(scn, victims);
    }

    /** Light deploys its Ice Storm to Hoth: Ice Plains in its first deploy phase. */
    static void lightIceStorm(VirtualTableScenario scn, PhysicalCardImpl... victims) {
        var plains = scn.GetDSCard("plains");
        var ice = scn.GetLSCard("ice");
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, victims);
        scn.MoveCardsToLSHand(ice);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);

        scn.LSDeployCard(ice);
        scn.LSChooseCard(plains);
        scn.PassAllResponses();

        assertEquals(Zone.ATTACHED, ice.getZone());
        assertAllMissing(scn, victims);
    }

    /** Dark deploys its Sandwhirl on Tatooine: Desert, makes everyone there missing, then picks a direction. */
    static void darkSandwhirl(VirtualTableScenario scn, PhysicalCardImpl... victims) {
        var desert = scn.GetDSCard("desert");
        var sandwhirl = scn.GetDSCard("sandwhirl");
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, victims);
        scn.MoveCardsToDSHand(sandwhirl);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);

        scn.DSDeployCard(sandwhirl);
        scn.DSChooseCard(desert);
        scn.PassAllResponses();
        // Two required triggers on the deploy: the missing one first, then the starting direction.
        scn.DSChooseAction("Make characters missing");
        scn.PassAllResponsesUntil("Choose starting direction");
        scn.DSChooseOption("Left");
        scn.PassAllResponses();

        assertEquals(Zone.ATTACHED, sandwhirl.getZone());
        assertAllMissing(scn, victims);
    }

    /** Light deploys its Sandwhirl on Tatooine: Desert in its first deploy phase. */
    static void lightSandwhirl(VirtualTableScenario scn, PhysicalCardImpl... victims) {
        var desert = scn.GetDSCard("desert");
        var sandwhirl = scn.GetLSCard("sandwhirl");
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, victims);
        scn.MoveCardsToLSHand(sandwhirl);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);

        scn.LSDeployCard(sandwhirl);
        scn.LSChooseCard(desert);
        scn.PassAllResponses();
        scn.LSChooseAction("Make characters missing");
        scn.PassAllResponsesUntil("Choose starting direction");
        scn.LSChooseOption("Left");
        scn.PassAllResponses();

        assertEquals(Zone.ATTACHED, sandwhirl.getZone());
        assertAllMissing(scn, victims);
    }

    /**
     * Dark plays Gravel Storm on the Rebel Trooper (ability 1) at Tatooine: Dune Sea with {@code destiny} on top of
     * its Reserve Deck. The trooper is lost only if destiny &gt; 1.
     */
    static void darkGravelStorm(VirtualTableScenario scn, int destiny) {
        var dune = scn.GetLSCard("dune");
        var trooper = scn.GetLSCard("trooper");
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, trooper);
        scn.MoveCardsToDSHand(scn.GetDSCard("gravel"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(1, scn.GetAbility(trooper));
        scn.PrepareDSDestiny(destiny);

        scn.DSPlayCard(scn.GetDSCard("gravel"));
        scn.DSChooseCard(trooper);
        // Light passes the play; destiny is drawn and compared with the trooper's ability.
        scn.PassAllResponses();
    }

    static void assertAllMissing(VirtualTableScenario scn, PhysicalCardImpl... victims) {
        for (PhysicalCardImpl victim : victims)
            assertTrue(victim.getTitle() + " should be missing", Filters.missing.accepts(scn.game(), victim));
    }
}
