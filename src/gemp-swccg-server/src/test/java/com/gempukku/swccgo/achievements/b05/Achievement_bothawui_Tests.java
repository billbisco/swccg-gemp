package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Bothawui (bothawui), People, 3 points, Light Side.
 * Catalog wording: "You have your Bothawui Operative and 2 or more Bothans at Bothawui sites."
 * <p>
 * Your Bothawui Operative (7_6, a Gran) anywhere on table, and 2 or more of your Bothans at sites of the Bothawui system.
 * There is no Bothawui site card: Bothawui sites are generic (◇) sites deployed to the Bothawui system (7_110). In the
 * earned test Light deploys Swamp (7_128) from hand to Bothawui, deploys Bothawui Operative there, then uses the
 * Operative's own "once during each of your deploy phases, may deploy one site to Bothawui from Reserve Deck" to deploy
 * Jungle (7_122), and deploys Bothan Spies (7_5) to both sites. The board is checked when a character deploys (and when a
 * Bothan finishes a move).
 */
public class Achievement_bothawui_Tests {
    private static final String ID = "bothawui";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("bothawui", "7_110");  // Bothawui system
                    put("kiffex", "6_83");     // Kiffex system
                    put("swamp", "7_128");     // Swamp (◇ site)
                    put("jungle", "7_122");    // Jungle (◇ site)
                    put("operative", "7_6");   // Bothawui Operative
                    put("spy1", "7_5");        // Bothan Spy
                    put("spy2", "7_5");        // Bothan Spy
                }},
                new HashMap<>());
    }

    /**
     * Light's deploy phase, for real: Swamp from hand to Bothawui, Bothawui Operative to the Swamp, then the Operative
     * deploys Jungle to Bothawui from Reserve Deck. Bothan Spies 1 and 2 stay in hand.
     */
    private static void lightBuildsBothawui(VirtualTableScenario scn) {
        var swamp = scn.GetLSCard("swamp");
        var jungle = scn.GetLSCard("jungle");
        var operative = scn.GetLSCard("operative");
        scn.MoveLocationToTable(scn.GetLSCard("bothawui"));
        scn.MoveCardsToLSHand(swamp, operative, scn.GetLSCard("spy1"), scn.GetLSCard("spy2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(10);
        // After activating, so the Jungle is still in the Reserve Deck for the Operative.
        scn.MoveCardsToTopOfLSReserveDeck(jungle);

        // Swamp: Bothawui is the only system it can go to (its place next to nothing is chosen automatically).
        scn.LSPlayCard(swamp);
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(Zone.LOCATIONS, swamp.getZone());
        assertEquals(Title.Bothawui, swamp.getPartOfSystem());

        scn.LSDeployCard(operative);
        scn.LSChooseCard(swamp);
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(swamp, operative.getAtLocation());

        // The Operative is at a Bothawui site, so its Reserve Deck action is offered.
        scn.LSUseCardAction(operative, "Deploy site from Reserve Deck");
        scn.LSChooseCard(jungle);
        scn.LSChoose("Right");
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(Zone.LOCATIONS, jungle.getZone());
        assertEquals(Title.Bothawui, jungle.getPartOfSystem());
    }

    /** Light deploys {@code spy} from hand to {@code site}; Dark then passes. */
    private static void lightDeploysSpy(VirtualTableScenario scn, PhysicalCardImpl spy, PhysicalCardImpl site) {
        scn.LSDeployCard(spy);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(site, spy.getAtLocation());
    }

    /** Puts {@code site} on table as a site of {@code system} (table arrangement for the near misses). */
    private static void placeSite(VirtualTableScenario scn, PhysicalCardImpl site, String system) {
        var placements = scn.gameState().getLocationPlacement(scn.game(), site, system, null);
        assertFalse(placements.isEmpty());
        scn.MoveLocationToTable(site, placements.getFirst());
        assertEquals(system, site.getPartOfSystem());
    }

    @Test
    public void BothawuiCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bothawui", row.name());
        assertEquals("You have your Bothawui Operative and 2 or more Bothans at Bothawui sites.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondBothanSpyAtABothawuiSiteEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        lightBuildsBothawui(scn);

        // Operative + 1 Bothan at Bothawui: not yet.
        lightDeploysSpy(scn, scn.GetLSCard("spy1"), scn.GetLSCard("swamp"));
        awards.AssertNobodyEarned(ID);

        // Bothan Spy at Bothawui: Swamp + Bothan Spy at Bothawui: Jungle = 2.
        lightDeploysSpy(scn, scn.GetLSCard("spy2"), scn.GetLSCard("jungle"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void OperativeAwayFromBothawuiStillCounts() {
        // "Your Bothawui Operative" is anywhere on table; only the Bothans must be at Bothawui sites.
        var scn = table();
        var swamp = scn.GetLSCard("swamp");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("bothawui"));
        placeSite(scn, swamp, Title.Bothawui);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("operative"));
        scn.MoveCardsToLocation(swamp, scn.GetLSCard("spy1"));
        awards.AssertNobodyEarned(ID);

        B05Table.lightDeploys(scn, scn.GetLSCard("spy2"), swamp, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OneBothanAtBothawuiAndOneElsewhereDoNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        lightBuildsBothawui(scn);

        // 2 Bothans on table, but only 1 at a Bothawui site; the other is at Light's Cloud City: Chasm Walkway.
        lightDeploysSpy(scn, scn.GetLSCard("spy1"), scn.GetLSCard("swamp"));
        lightDeploysSpy(scn, scn.GetLSCard("spy2"), scn.GetLSStartingLocation());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BothansAtASiteOfAnotherSystemDoNotEarnIt() {
        // The same generic Swamp, but deployed to Kiffex; Bothawui is on table and the Operative is at Chasm Walkway.
        var scn = table();
        var swamp = scn.GetLSCard("swamp");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("bothawui"));
        scn.MoveLocationToTable(scn.GetLSCard("kiffex"));
        placeSite(scn, swamp, Title.Kiffex);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("operative"));
        scn.MoveCardsToLocation(swamp, scn.GetLSCard("spy1"));

        B05Table.lightDeploys(scn, scn.GetLSCard("spy2"), swamp, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoBothansAtBothawuiWithoutTheOperativeDoNotEarnIt() {
        var scn = table();
        var swamp = scn.GetLSCard("swamp");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("bothawui"));
        placeSite(scn, swamp, Title.Bothawui);
        scn.MoveCardsToLocation(swamp, scn.GetLSCard("spy1"));

        // 2 Bothan Spies at Bothawui: Swamp, no Bothawui Operative on table.
        B05Table.lightDeploys(scn, scn.GetLSCard("spy2"), swamp, 6);

        awards.AssertNobodyEarned(ID);
    }
}
