package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Exactly As Planned (exactly-as-planned), Plays group, 1 point, Generic.
 * Catalog wording: "You play an Utinni Effect."
 * <p>
 * Bill, 18 Dec 2026: "completed" means resolved, so playing the Utinni Effect onto its target is enough. Light deploys
 * Kessel Run (not yet brought home); Dark deploys Spice Mines Of Kessel (see UtinniTable). Near miss: Light's Grappling
 * Hook (2_33), an Immediate Effect, not an Utinni Effect (see ImmediateTable).
 */
public class Achievement_exactly_as_planned_Tests {
    private static final String ID = "exactly-as-planned";

    @Test
    public void ExactlyAsPlannedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Exactly As Planned", row.name());
        assertEquals("You play an Utinni Effect.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void KesselRunDeployedOnHanEarnsItForLightOnly() {
        var scn = UtinniTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        UtinniTable.lightReady(scn);

        // Kessel Run lands on Kessel targeting Han; the run itself has not started.
        UtinniTable.lightDeploysKesselRun(scn, "kesselRun1", true);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Kessel Run", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SpiceMinesOfKesselPlayedEarnsItForDarkOnly() {
        var scn = UtinniTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        UtinniTable.darkReady(scn);

        UtinniTable.darkCompletesSpiceMines(scn, 1);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Spice Mines Of Kessel", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnImmediateEffectPlayedDoesNotEarnIt() {
        var scn = ImmediateTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ImmediateTable.darkDeployPhase(scn);

        // Dark plays Ommni Box; Light deploys Grappling Hook, an Immediate Effect, and stacks it there.
        ImmediateTable.darkOmmniBoxHooked(scn, "hook1");

        awards.AssertNobodyEarned(ID);
    }
}
