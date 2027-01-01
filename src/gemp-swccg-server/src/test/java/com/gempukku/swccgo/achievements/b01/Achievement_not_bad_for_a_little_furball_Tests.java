package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Not Bad For A Little Furball (not-bad-for-a-little-furball), People, 3 points, Light Side.
 * Catalog wording: "Your Ewok Log Jam, Ewok And Roll or Ewok Catapult crashes or loses an opponent's vehicle."
 * <p>
 * Ewok And Roll: "If opponent's creature vehicle or AT-ST just deployed or moved to where your Ewok is present, draw
 * destiny. ... AT-ST crashed if destiny +2 &gt; armor." Dark deploys Tempest Scout 3 (an AT-ST, armor 4) to Endor:
 * Forest Clearing, where Light's Ewok Spearman is.
 * <p>
 * Ewok Log Jam: "If opponent's transport vehicle or AT-ST just deployed or moved to an Endor site, draw destiny. Add 1
 * for each of your Ewoks present. Vehicle lost if total destiny -1 &gt; defense value."
 */
public class Achievement_not_bad_for_a_little_furball_Tests {
    private static final String ID = "not-bad-for-a-little-furball";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("roll", "8_047");       // Ewok And Roll
                    put("logjam", "8_048");     // Ewok Log Jam
                    put("spearman", "8_012");
                }},
                new HashMap<>() {{
                    put("clearing", "8_164");   // Endor: Forest Clearing (Dark)
                    put("tempest", "8_174");    // Tempest Scout 3
                }});
    }

    /** Dark deploys Tempest Scout 3 where the Spearman is; Light answers with Ewok And Roll and draws {@code destiny}. */
    private static void rollAgainstTheAtSt(VirtualTableScenario scn, int destiny) {
        var clearing = scn.GetDSCard("clearing");
        var tempest = scn.GetDSCard("tempest");
        scn.MoveLocationToTable(clearing);
        scn.MoveCardsToLocation(clearing, scn.GetLSCard("spearman"));
        scn.MoveCardsToLSHand(scn.GetLSCard("roll"));
        scn.MoveCardsToDSHand(tempest);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployCard(tempest);
        scn.DSChooseCard(clearing);
        scn.PassForceUseResponses();
        scn.LSExpectDecision("just deployed");
        assertEquals(4, scn.GetArmor(tempest), 0.001);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("roll"));
        scn.LSChooseCard(tempest);
        scn.PassAllResponses();
    }

    @Test
    public void EwokLogJamLosingAnAtStEarnsItForLightOnly() {
        var scn = table();
        var clearing = scn.GetDSCard("clearing");
        var tempest = scn.GetDSCard("tempest");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(clearing);
        scn.MoveCardsToLocation(clearing, scn.GetLSCard("spearman"));
        scn.MoveCardsToLSHand(scn.GetLSCard("logjam"));
        scn.MoveCardsToDSHand(tempest);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployCard(tempest);
        scn.DSChooseCard(clearing);
        scn.PassForceUseResponses();
        scn.LSExpectDecision("just deployed");
        // Destiny 5 + 1 Ewok present - 1 = 5 > defense value (armor) 4: lost.
        scn.PrepareLSDestiny(5);
        scn.LSPlayCard(scn.GetLSCard("logjam"));
        scn.LSChooseCard(tempest);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, tempest);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void NotBadForALittleFurballCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Not Bad For A Little Furball", row.name());
        assertEquals("Your Ewok Log Jam, Ewok And Roll or Ewok Catapult crashes or loses an opponent's vehicle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void EwokAndRollCrashingAnAtStEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 + 2 = 5 > armor 4: crashed.
        rollAgainstTheAtSt(scn, 3);
        assertTrue(scn.GetDSCard("tempest").isCrashed());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EwokAndRollThatFailsToCrashTheAtStEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 + 2 = 4 is not > armor 4.
        rollAgainstTheAtSt(scn, 2);
        assertFalse(scn.GetDSCard("tempest").isCrashed());

        awards.AssertNobodyEarned(ID);
    }
}
