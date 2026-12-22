package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Avoided By Pilots (avoided-by-pilots), Characters, 1 point, Generic.
 * Catalog wording: "An opponent's pilot's forfeit is reduced by your Sic-Six or Lobel."
 * <p>
 * Changed by Bill 21 Dec 2026: no forfeit is needed (it was "An opponent forfeits a pilot from a site where your
 * Sic-Six or Lobel is", 3 points). Checked when a Sic-Six, a Lobel or a pilot deploys or finishes a move: the
 * pilot's forfeit modifiers must include the Sic-Six or Lobel's reduction.
 * Sic-Six (6_40, Jabba's Palace, Light) and Lobel (7_186, Special Edition, Dark): "Subtracts 2 from forfeit of each
 * opponent's pilot at same site."
 * <ul>
 *   <li>Light's Sic-Six deploys to Tatooine: Marketplace, where Dark's Imperial Pilot (1_180, forfeit 2) is.</li>
 *   <li>Light's Biggs Darklighter (1_3, pilot, forfeit 5) moves to the Marketplace, where Dark's Lobel is.</li>
 *   <li>Near miss: Sic-Six deploys next to a Stormtrooper (1_194, not a pilot).</li>
 * </ul>
 */
public class Achievement_avoided_by_pilots_Tests {
    private static final String ID = "avoided-by-pilots";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("sicSix", "6_40");
                    put("biggs", "1_3");
                }},
                new HashMap<>() {{
                    put("lobel", "7_186");
                    put("pilot", "1_180");
                    put("trooper", "1_194");
                    put("mosEisley", "1_295");
                }});
        scn.StartGame();
        return scn;
    }

    @Test
    public void AvoidedByPilotsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Avoided By Pilots", row.name());
        assertEquals("An opponent's pilot's forfeit is reduced by your Sic-Six or Lobel.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SicSixDeployingToAnImperialPilotEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();
        var pilot = scn.GetDSCard("pilot");
        scn.MoveCardsToLocation(marketplace, pilot);
        assertEquals(2, scn.GetForfeit(pilot));

        B27Table.lightDeploys(scn, scn.GetLSCard("sicSix"), marketplace, 4);
        // Imperial Pilot: forfeit 2 - 2 = 0.
        assertEquals(0, scn.GetForfeit(pilot));

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Imperial Pilot", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BiggsMovingToLobelsSiteEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();
        var mosEisley = scn.GetDSCard("mosEisley");
        var biggs = scn.GetLSCard("biggs");
        scn.MoveLocationToTable(mosEisley);
        assertTrue(scn.IsAdjacentTo(marketplace, mosEisley));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("lobel"));
        scn.MoveCardsToLocation(mosEisley, biggs);
        assertEquals(5, scn.GetForfeit(biggs));

        // Light's move phase: Biggs moves next door to Lobel.
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(biggs, marketplace);
        scn.PassAllResponses();
        assertEquals(marketplace, biggs.getAtLocation());
        // Biggs' forfeit 5, minus 2 from Lobel.
        assertEquals(3, scn.GetForfeit(biggs));

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Biggs Darklighter", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SicSixDeployingToAStormtrooperEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(marketplace, trooper);

        B27Table.lightDeploys(scn, scn.GetLSCard("sicSix"), marketplace, 4);
        // A Stormtrooper is no pilot: forfeit stays 2.
        assertEquals(2, scn.GetForfeit(trooper));

        awards.AssertNobodyEarned(ID);
    }
}
