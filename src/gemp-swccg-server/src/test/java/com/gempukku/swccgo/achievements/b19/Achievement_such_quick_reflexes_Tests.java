package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Such Quick Reflexes (such-quick-reflexes), Plays group, 3 points, Generic.
 * Catalog wording: "You deploy 3 Immediate Effects in one game."
 * <p>
 * Tentacle (Dark) and Grappling Hook (Light) are unrestricted Immediate Effects deployed when the opponent plays an
 * Interrupt (see ImmediateTable).
 */
public class Achievement_such_quick_reflexes_Tests {
    private static final String ID = "such-quick-reflexes";

    @Test
    public void SuchQuickReflexesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Such Quick Reflexes", row.name());
        assertEquals("You deploy 3 Immediate Effects in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeTentaclesEarnItForDarkOnly() {
        var scn = ImmediateTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ImmediateTable.lightDeployPhase(scn);

        ImmediateTable.lightBithShuffleTentacled(scn, "tentacle1");
        ImmediateTable.lightTunnelVisionTentacled(scn, "tentacle2");
        awards.AssertNotEarned(scn.DS, ID);
        ImmediateTable.lightBlueMilkTentacled(scn, "tentacle3");

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeGrapplingHooksEarnItForLightOnly() {
        var scn = ImmediateTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ImmediateTable.darkDeployPhase(scn);

        ImmediateTable.darkOmmniBoxHooked(scn, "hook1");
        ImmediateTable.darkImperialSupplyHooked(scn, "hook2");
        ImmediateTable.darkFearHooked(scn, "hook3");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoImmediateEffectsDoNotEarnIt() {
        var scn = ImmediateTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ImmediateTable.lightDeployPhase(scn);

        ImmediateTable.lightBithShuffleTentacled(scn, "tentacle1");
        ImmediateTable.lightTunnelVisionTentacled(scn, "tentacle2");

        awards.AssertNobodyEarned(ID);
    }
}
