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
 * Vengeance Of The Dark Prince (vengeance-of-the-dark-prince), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Agents Of Black Sun flips."
 * <p>
 * Agents Of Black Sun: "Flip this card if Xizor is at a battleground site and Luke is not at a battleground
 * site." Tatooine: Marketplace and Cloud City: Chasm Walkway (the default starting sites) are both battlegrounds.
 */
public class Achievement_vengeance_of_the_dark_prince_Tests {
    private static final String ID = "vengeance-of-the-dark-prince";

    /** Prince Xizor for Dark; Luke Skywalker for Light. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("xizor", "10_45"); // Prince Xizor
                }},
                null,
                "10_29"); // Agents of Black Sun / Vengeance of the Dark Prince
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("xizor"));
        // Luke at a battleground site stops the flip; without him the condition is met.
        if (!complete)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
    }

    @Test
    public void VengeanceOfTheDarkPrinceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Vengeance Of The Dark Prince", row.name());
        assertEquals("Your Agents Of Black Sun flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void XizorAtABattlegroundWithNoLukeFlipsItAndEarnsItForDarkOnly() {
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

    /** Xizor is at a battleground site, but so is Luke. */
    @Test
    public void LukeAtABattlegroundSiteStopsTheFlip() {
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
