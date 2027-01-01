package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Die Wanna Wanga (die-wanna-wanga), People, 3 points, Dark Side.
 * Catalog wording: "Your Bib Fortuna, while with Jabba, places your Force Pile in your Used Pile and activates Force."
 * <p>
 * Bib Fortuna (Reflections III): "While with Jabba, ... during your draw phase, may use 1 Force to count the number of
 * cards in your Force Pile, place your Force Pile in your Used Pile, and then activate Force up to the counted number."
 */
public class Achievement_die_wanna_wanga_Tests {
    private static final String ID = "die-wanna-wanga";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("bib", "13_55");        // Bib Fortuna (Reflections III)
                    put("jabba", "6_109");      // Jabba The Hutt
                    put("mosEisley", "1_295");  // Tatooine: Mos Eisley
                }});
    }

    @Test
    public void DieWannaWangaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Die Wanna Wanga", row.name());
        assertEquals("Your Bib Fortuna, while with Jabba, places your Force Pile in your Used Pile and activates Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BibWithJabbaRecyclingTheForcePileEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var bib = scn.GetDSCard("bib");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, bib, scn.GetDSCard("jabba"));
        scn.SkipToPhase(Phase.DRAW);
        int force = scn.GetDSForcePileCount();

        // 1 Force to use the action; the rest of the Force Pile is counted, placed in the Used Pile and activated again.
        scn.DSUseCardAction(bib, "Place Force Pile in Used Pile");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose amount of Force to activate");
        scn.DSDecided(force - 1);
        scn.PassAllResponses();

        assertEquals(force - 1, scn.GetDSForcePileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void BibAwayFromJabbaHasNoActionAndDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var mosEisley = scn.GetDSCard("mosEisley");
        var bib = scn.GetDSCard("bib");
        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        var awards = AchievementRecorder.attach(scn);
        // Bib at Mos Eisley, Jabba at the Marketplace: not with Jabba.
        scn.MoveCardsToLocation(mosEisley, bib);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jabba"));
        scn.SkipToPhase(Phase.DRAW);

        assertFalse(scn.DSCardActionAvailable(bib, "Place Force Pile in Used Pile"));
        scn.DSPass();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
