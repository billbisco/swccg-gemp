package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Docking Bay Drain (docking-bay-drain), Plays, 1 point, Generic.
 * Catalog wording: "You Force drain at a docking bay with the +1 from I'll Take The Leader or Fighters Coming In."
 * Tatooine: Docking Bay 94 (1_129) has one icon for each side and is related to Tatooine (1_289).
 * Light: I'll Take The Leader (9_4) on table, an X-wing (1_146) occupies Tatooine, Chewbacca (2_3) drains at Docking Bay
 * 94: 1 + 1 = 2. Dark: Fighters Coming In (9_94) on table, a TIE Fighter (1_304) occupies Tatooine, Darth Vader (1_168)
 * drains there: 1 + 1 = 2.
 * Near miss: Light drains with I'll Take The Leader on table but without occupying Tatooine: no +1, drain of 1.
 */
public class Achievement_docking_bay_drain_Tests {
    private static final String ID = "docking-bay-drain";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("leader", "9_4", "xwing", "1_146", "db94", "1_129", "chewie", "2_3"),
                Map.of("tatooine", "1_289", "tie", "1_304", "fighters", "9_94", "vader", "1_168"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("db94"));
        return scn;
    }

    /** Light Force drains at Docking Bay 94 with Chewbacca; Dark pays from Reserve Deck. Returns the Force Dark lost. */
    private static int lightDrains(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSCard("db94"), scn.GetLSCard("chewie"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("leader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int before = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(scn.GetLSCard("db94"));
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetDSLostPileCount() - before;
    }

    @Test
    public void DrainingWithIllTakeTheLeaderEarnsItForLightOnly() {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
        var awards = AchievementRecorder.attach(scn);

        // 1 icon + 1 from I'll Take The Leader = 2.
        assertEquals(2, lightDrains(scn));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DrainingWithFightersComingInEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSCard("db94"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fighters"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.CONTROL);
        int before = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(scn.GetLSCard("db94"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        // 1 icon + 1 from Fighters Coming In = 2.
        assertEquals(2, scn.GetLSLostPileCount() - before);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DrainingWithoutOccupyingTheSystemEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // No starship at Tatooine: no +1, drain of 1.
        assertEquals(1, lightDrains(scn));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DockingBayDrainCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Docking Bay Drain", row.name());
        assertEquals("You Force drain at a docking bay with the +1 from I'll Take The Leader or Fighters Coming In.", row.description());
        assertEquals(1, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }
}
