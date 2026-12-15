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
 * Court Of The Vile Gangster (court-of-the-vile-gangster), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Court Of The Vile Gangster flips."
 * <p>
 * Court Of The Vile Gangster: "Flip this card if you have two captives (or a captive of ability > 2) at any
 * Jabba's Palace site(s)." Rebel Troopers are ability 1, so it takes two of them.
 */
public class Achievement_court_of_the_vile_gangster_Tests {
    private static final String ID = "court-of-the-vile-gangster";

    /** Jabba's Palace: Audience Chamber and Dungeon. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("audience", "6_162"); // Jabba's Palace: Audience Chamber
                    put("dungeon", "6_164"); // Jabba's Palace: Dungeon
                }},
                null,
                "110_6"); // Court Of The Vile Gangster / I Shall Enjoy Watching You Die
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        var audience = scn.GetDSCard("audience");
        var dungeon = scn.GetDSCard("dungeon");
        scn.MoveLocationToTable(audience);
        scn.MoveLocationToTable(dungeon);
        // Each Stormtrooper escorts a Rebel Trooper (ability 1) as a captive.
        scn.MoveCardsToLocation(audience, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSFiller(1));
        if (complete) {
            scn.MoveCardsToLocation(dungeon, scn.GetDSFiller(2), scn.GetLSFiller(2));
            scn.CaptureCardWith(scn.GetDSFiller(2), scn.GetLSFiller(2));
        }
    }

    @Test
    public void CourtOfTheVileGangsterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Court Of The Vile Gangster", row.name());
        assertEquals("Your Court Of The Vile Gangster flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TwoCaptivesAtJabbasPalaceSitesFlipItAndEarnItForDarkOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, true);
        var objective = scn.GetDSCard("objective");
        assertNotFlipped(objective);

        // The next phase change is a table change, so the objective checks its flip condition.
        scn.SkipToPhase(Phase.CONTROL);

        assertFlipped(objective);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** One captive of ability 1 at a Jabba's Palace site. */
    @Test
    public void OneCaptiveOfAbilityOneDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, false);
        var objective = scn.GetDSCard("objective");

        scn.SkipToPhase(Phase.CONTROL);

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
