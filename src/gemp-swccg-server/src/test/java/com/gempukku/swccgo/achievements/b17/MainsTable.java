package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Mains decks: the named characters are put on table at the player's starting site and the last one is deployed for
 * real in a deploy phase. Light: Luke Skywalker (1_19), Leia Organa (1_17), Han Solo (1_11), Chewbacca (2_3),
 * C-3PO (1_5), R2-D2 (2_14), and Wedge Antilles (2_23) for a near miss. Dark: Darth Vader (1_168), Emperor Palpatine
 * (9_109, "Never deploys or moves ... except"), Janus Greejatus (9_110) and Sim Aloo (9_120) ("Deploys -3 to Emperor's
 * site"), Grand Moff Tarkin (1_179), Admiral Motti (1_164), General Tagge (1_178), and Moff Jerjerrod (9_117) for a
 * near miss.
 */
final class MainsTable {
    private MainsTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("threepio", "1_5");
                    put("artoo", "2_14");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("emperor", "9_109");
                    put("janus", "9_110");
                    put("simAloo", "9_120");
                    put("tarkin", "1_179");
                    put("motti", "1_164");
                    put("tagge", "1_178");
                    put("jerjerrod", "9_117");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** {@code onTable} are put at Light's site; then Light deploys {@code deployed} there in its deploy phase. */
    static void lightDeploysTheLast(VirtualTableScenario scn, String deployed, String... onTable) {
        var site = scn.GetLSStartingLocation();
        for (String name : onTable)
            scn.MoveCardsToLocation(site, scn.GetLSCard(name));
        PhysicalCardImpl card = scn.GetLSCard(deployed);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(10);
        scn.LSDeployCard(card);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(site, card.getAtLocation());
    }

    /** {@code onTable} are put at Dark's site; then Dark deploys {@code deployed} there in its deploy phase. */
    static void darkDeploysTheLast(VirtualTableScenario scn, String deployed, String... onTable) {
        var site = scn.GetDSStartingLocation();
        for (String name : onTable)
            scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        PhysicalCardImpl card = scn.GetDSCard(deployed);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(10);
        scn.DSDeployCard(card);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(site, card.getAtLocation());
    }
}
