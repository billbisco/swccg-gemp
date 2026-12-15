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
 * More Dangerous Than You Realize (more-dangerous-than-you-realize), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Dantooine Base Operations flips."
 * <p>
 * Dantooine Base Operations: "Flip this card if Rebels control at least three Dantooine sites and opponent
 * controls no Dantooine locations." The check runs whenever the table changes, so the start of the next phase
 * is enough once the Rebels are in place.
 */
public class Achievement_more_dangerous_than_you_realize_Tests {
    private static final String ID = "more-dangerous-than-you-realize";

    /** Dantooine system and three Light ◇ sites placed on Dantooine: Desert, Farm and Forest. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("dantooine", "1_122");
                    put("desert", "7_119");
                    put("farm", "7_120");
                    put("forest", "7_121");
                }},
                new HashMap<>(),
                "7_135", // Dantooine Base Operations / More Dangerous Than You Realize
                null);
    }

    private VirtualTableScenario setUp(VirtualTableScenario scn, boolean thirdSiteHeld) {
        var objective = scn.GetLSCard("objective");
        placeObjective(scn, objective);
        scn.MoveLocationToTable(scn.GetLSCard("dantooine"));
        placeSite(scn, scn.GetLSCard("desert"), "Dantooine");
        placeSite(scn, scn.GetLSCard("farm"), "Dantooine");
        placeSite(scn, scn.GetLSCard("forest"), "Dantooine");
        // A Rebel Trooper alone at each site: the Rebels control it.
        scn.MoveCardsToLocation(scn.GetLSCard("desert"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSFiller(2));
        if (thirdSiteHeld)
            scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSFiller(3));
        return scn;
    }

    @Test
    public void MoreDangerousThanYouRealizeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("More Dangerous Than You Realize", row.name());
        assertEquals("Your Dantooine Base Operations flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void RebelsControllingThreeDantooineSitesFlipItAndEarnItForLightOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, true);
        var objective = scn.GetLSCard("objective");
        assertNotFlipped(objective);

        // The next phase change is a table change: three Rebel-controlled Dantooine sites, no Imperial there.
        scn.SkipToPhase(Phase.CONTROL);

        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RebelsControllingOnlyTwoDantooineSitesDoNotFlipIt() {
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
