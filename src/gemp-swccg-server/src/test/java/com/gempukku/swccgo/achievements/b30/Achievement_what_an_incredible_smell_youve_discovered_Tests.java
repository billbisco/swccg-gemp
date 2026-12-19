package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * What An Incredible Smell You've Discovered (what-an-incredible-smell-youve-discovered), Ships and places, 1 point,
 * Light Side.
 * Catalog wording: "You Force drain at Death Star: Trash Compactor."
 * <p>
 * Death Star: Trash Compactor (1_125; light side: "You may deploy here without presence. If you control, Force drain +1
 * here.") has no Force icons of its own. Presence Of The Force (1_227, "Deploy on any location to add one [Dark Side
 * Force] and one [Light Side Force]") is on it, so either player can drain there. A Rebel Trooper (1_28) or a
 * Stormtrooper (1_194) holds it.
 */
public class Achievement_what_an_incredible_smell_youve_discovered_Tests {
    private static final String ID = "what-an-incredible-smell-youve-discovered";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("compactor", "1_125");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("presence", "1_227");
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        var compactor = scn.GetLSCard("compactor");
        scn.MoveLocationToTable(compactor);
        scn.AttachCardsTo(compactor, scn.GetDSCard("presence"));
        return scn;
    }

    @Test
    public void IncredibleSmellCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("What An Incredible Smell You've Discovered", row.name());
        assertEquals("You Force drain at Death Star: Trash Compactor.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LightDrainingAtTheTrashCompactorEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var compactor = scn.GetLSCard("compactor");
        scn.MoveCardsToLocation(compactor, scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);

        // One Dark Side icon (Presence Of The Force), +1 as Light controls: a drain of 2.
        B30Table.lightDrains(scn, compactor, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDrainingAtTheTrashCompactorDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var compactor = scn.GetLSCard("compactor");
        scn.MoveCardsToLocation(compactor, scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);

        B30Table.darkDrains(scn, compactor, 1);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightDrainingElsewhereDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);

        B30Table.lightDrains(scn, marketplace, 1);

        awards.AssertNobodyEarned(ID);
    }
}
