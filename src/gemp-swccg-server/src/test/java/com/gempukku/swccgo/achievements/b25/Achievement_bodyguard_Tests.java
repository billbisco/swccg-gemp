package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Bodyguard (bodyguard), Characters, 1 point, Dark Side.
 * Catalog wording: "You have your Chokk and your alien leader at the same site."
 * <p>
 * Changed by Bill 21 Dec 2026: no battle is needed (it was "You win a battle you are defending in which your Chokk and
 * your alien leader both take part", 3 points). Checked when Chokk or an alien leader deploys or finishes a move.
 * Chokk (12_99, Coruscant): "Each of your alien leaders present is defense value +2." Ephant Mon (6_101, Jabba's
 * Palace) is an alien leader; a Rodian (2_104) is not. Sites: Dark's Tatooine: Marketplace and Tatooine: Mos Eisley
 * (1_295).
 */
public class Achievement_bodyguard_Tests {
    private static final String ID = "bodyguard";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("chokk", "12_99");      // Chokk
                    put("ephant", "6_101");     // Ephant Mon, alien leader
                    put("rodian", "2_104");     // Rodian, not a leader
                    put("mosEisley", "1_295");  // Tatooine: Mos Eisley
                }});
    }

    @Test
    public void BodyguardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bodyguard", row.name());
        assertEquals("You have your Chokk and your alien leader at the same site.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ChokkDeployingToEphantMonsSiteEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("ephant"));
        awards.AssertNobodyEarned(ID);

        B25Table.darkDeploys(scn, scn.GetDSCard("chokk"), marketplace, 4);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Tatooine: Marketplace", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void EphantMonMovingToChokksSiteEarnsIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var mosEisley = scn.GetDSCard("mosEisley");
        var ephant = scn.GetDSCard("ephant");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(mosEisley);
        assertTrue(scn.IsAdjacentTo(marketplace, mosEisley));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("chokk"));
        scn.MoveCardsToLocation(mosEisley, ephant);

        // Dark's first move phase: Ephant Mon moves next door to Chokk.
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(ephant, marketplace);
        scn.PassAllResponses();
        assertEquals(marketplace, ephant.getAtLocation());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ChokkDeployingToARodiansSiteDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("rodian"));

        // The Rodian is no leader.
        B25Table.darkDeploys(scn, scn.GetDSCard("chokk"), marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ChokkAndEphantMonAtDifferentSitesDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var mosEisley = scn.GetDSCard("mosEisley");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, scn.GetDSCard("ephant"));

        B25Table.darkDeploys(scn, scn.GetDSCard("chokk"), marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }
}
