package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * This Bounty Hunter Is My Kind Of Scum (this-bounty-hunter-is-my-kind-of-scum), Ships and places, 3 points, Dark Side.
 * Catalog wording: "Your bounty hunter delivers a captive to Jabba's Palace: Dungeon and you retrieve Force."
 * <p>
 * Jabba's Palace: Dungeon (6_164, a prison; dark side: "Whenever a bounty hunter delivers a captive here, retrieve 2
 * Force (once per captive)."). Boba Fett (5_91) is a bounty hunter; a Stormtrooper (1_194) is not. Each holds Leia
 * Organa (1_17) captive at the Dungeon and delivers her to the prison in Dark's move phase. Three filler cards wait in
 * Dark's Lost Pile.
 */
public class Achievement_this_bounty_hunter_is_my_kind_of_scum_Tests {
    private static final String ID = "this-bounty-hunter-is-my-kind-of-scum";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("dungeon", "6_164");
                    put("boba", "5_91");
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dungeon"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        return scn;
    }

    /** {@code escort} holds Leia at the Dungeon and delivers her to the prison in Dark's first move phase. */
    private static void delivers(VirtualTableScenario scn, PhysicalCardImpl escort) {
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToLocation(scn.GetDSCard("dungeon"), escort);
        scn.CaptureCardWith(escort, leia);
        assertTrue(leia.isCaptive());
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(escort, "Deliver captive to prison");
        scn.PassAllResponses();
        assertTrue(leia.isCaptive());
    }

    @Test
    public void KindOfScumCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("This Bounty Hunter Is My Kind Of Scum", row.name());
        assertEquals("Your bounty hunter delivers a captive to Jabba's Palace: Dungeon and you retrieve Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BobaDeliveringLeiaEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        delivers(scn, scn.GetDSCard("boba"));

        // The Dungeon retrieves 2 of the 3.
        assertEquals(1, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AStormtrooperDeliveringLeiaDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        delivers(scn, scn.GetDSCard("trooper"));

        assertEquals(3, scn.GetDSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
