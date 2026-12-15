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
 * They Will Be Lost And Confused (they-will-be-lost-and-confused), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your We Have A Plan flips."
 * <p>
 * We Have A Plan: "Flip this card if you control Theed Palace Throne Room (with Amidala there)." The check runs
 * whenever the table changes.
 */
public class Achievement_they_will_be_lost_and_confused_Tests {
    private static final String ID = "they-will-be-lost-and-confused";

    /** Naboo: Theed Palace Throne Room and Queen Amidala. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("throne", "12_83"); // Naboo: Theed Palace Throne Room
                    put("amidala", "14_25"); // Queen Amidala
                }},
                new HashMap<>(),
                "14_52", // We Have A Plan / They Will Be Lost And Confused
                null);
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetLSCard("objective"));
        var throne = scn.GetLSCard("throne");
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, scn.GetLSCard("amidala"));
        // A Stormtrooper there too means Light does not control the Throne Room.
        if (!complete)
            scn.MoveCardsToLocation(throne, scn.GetDSFiller(1));
    }

    @Test
    public void TheyWillBeLostAndConfusedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They Will Be Lost And Confused", row.name());
        assertEquals("Your We Have A Plan flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AmidalaControllingTheThroneRoomFlipsItAndEarnsItForLightOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, true);
        var objective = scn.GetLSCard("objective");
        assertNotFlipped(objective);

        // The next phase change is a table change, so the objective checks its flip condition.
        scn.SkipToPhase(Phase.CONTROL);

        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Amidala is in the Throne Room, but a Stormtrooper there means Light does not control it. */
    @Test
    public void AmidalaInAContestedThroneRoomDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, false);
        var objective = scn.GetLSCard("objective");

        scn.SkipToPhase(Phase.CONTROL);

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
