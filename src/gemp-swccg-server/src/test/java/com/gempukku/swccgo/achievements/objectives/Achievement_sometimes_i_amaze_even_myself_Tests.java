package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;

/**
 * Sometimes I Amaze Even Myself (sometimes-i-amaze-even-myself), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Rescue The Princess flips."
 * <p>
 * Rescue The Princess: "Flip this card if you move Leia to Yavin 4: War Room." Leia (already rescued) moves
 * from Yavin 4: Docking Bay to the adjacent Yavin 4: Massassi War Room during Light's move phase.
 */
public class Achievement_sometimes_i_amaze_even_myself_Tests {
    private static final String ID = "sometimes-i-amaze-even-myself";

    /** Yavin 4: Docking Bay and Yavin 4: Massassi War Room; Leia Organa. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("bay", "1_136"); // Yavin 4: Docking Bay
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>(),
                "7_139", // Rescue The Princess / Sometimes I Amaze Even Myself
                null);
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetLSCard("objective"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("leia"), scn.GetLSFiller(1));
    }

    @Test
    public void SometimesIAmazeEvenMyselfCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sometimes I Amaze Even Myself", row.name());
        assertEquals("Your Rescue The Princess flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void MovingLeiaToTheWarRoomFlipsItAndEarnsItForLightOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, true);
        var objective = scn.GetLSCard("objective");
        assertNotFlipped(objective);

        // Light moves Leia to the War Room (a regular move, 1 Force).
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard("leia"), scn.GetLSCard("warroom"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("warroom"), scn.GetLSCard("leia").getAtLocation());

        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** A Rebel Trooper, not Leia, moves to the War Room. */
    @Test
    public void MovingARebelTrooperToTheWarRoomDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, false);
        var objective = scn.GetLSCard("objective");

        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSFiller(1), scn.GetLSCard("warroom"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("warroom"), scn.GetLSFiller(1).getAtLocation());

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
