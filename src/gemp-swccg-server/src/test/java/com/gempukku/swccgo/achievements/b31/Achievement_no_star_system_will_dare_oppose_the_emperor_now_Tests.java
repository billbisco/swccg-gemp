package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * No Star System Will Dare Oppose The Emperor Now (no-star-system-will-dare-oppose-the-emperor-now), Force, 3 points,
 * Dark Side.
 * Catalog wording: "You Force drain for 3 or more at Alderaan."
 * <p>
 * Alderaan (Premiere, Dark): one Light Side icon, "If you control, Force drain +1 here for each Death Star site on table
 * also in your control." Dark's TIE Fighter controls Alderaan; Stormtroopers control Death Star: Docking Bay 327 and
 * * Death Star: Detention Block Corridor. 1 + 2 = 3. Near misses: the same drain with one Death Star site (2), and a drain
 * at Kessel with both Death Star sites controlled (1).
 */
public class Achievement_no_star_system_will_dare_oppose_the_emperor_now_Tests {
    private static final String ID = "no-star-system-will-dare-oppose-the-emperor-now";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("alderaan", "1_281");    // Alderaan (Dark)
                    put("kessel", "1_288");      // Kessel (Dark)
                    put("bay", "1_285");         // Death Star: Docking Bay 327 (Dark)
                    put("corridor", "1_284");    // Death Star: Detention Block Corridor (Dark)
                    put("tie", "1_304");         // TIE Fighter
                    put("trooper1", "1_194");    // Stormtrooper
                    put("trooper2", "1_194");
                }});
    }

    /** A Stormtrooper controls each of the given Death Star sites. */
    private static void controlDeathStarSites(VirtualTableScenario scn, PhysicalCardImpl... sites) {
        for (int i = 0; i < sites.length; i++) {
            scn.MoveLocationToTable(sites[i]);
            scn.MoveCardsToLocation(sites[i], scn.GetDSCard("trooper" + (i + 1)));
        }
    }

    private static void drain(VirtualTableScenario scn, PhysicalCardImpl location, int amount) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(location);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(amount, scn.GetLSLostPileCount());
    }

    @Test
    public void NoStarSystemWillDareOpposeTheEmperorNowCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Star System Will Dare Oppose The Emperor Now", row.name());
        assertEquals("You Force drain for 3 or more at Alderaan.", row.description());
        assertEquals(3, row.points());
        assertEquals("Locations", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ADrainOfThreeAtAlderaanEarnsItForDarkOnly() {
        var scn = table();
        var alderaan = scn.GetDSCard("alderaan");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(alderaan, scn.GetDSCard("tie"));
        controlDeathStarSites(scn, scn.GetDSCard("bay"), scn.GetDSCard("corridor"));

        // 1 Light Side icon + 1 for each of the 2 Death Star sites Dark controls = 3.
        drain(scn, alderaan, 3);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Alderaan", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ADrainOfTwoAtAlderaanEarnsNothing() {
        var scn = table();
        var alderaan = scn.GetDSCard("alderaan");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(alderaan, scn.GetDSCard("tie"));
        controlDeathStarSites(scn, scn.GetDSCard("bay"));

        // 1 Light Side icon + 1 Death Star site = 2.
        drain(scn, alderaan, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ADrainOfOneAtKesselEarnsNothing() {
        var scn = table();
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetDSCard("tie"));
        controlDeathStarSites(scn, scn.GetDSCard("bay"), scn.GetDSCard("corridor"));

        // Kessel's 1 Light Side icon; the Death Star sites add nothing here.
        drain(scn, kessel, 1);

        awards.AssertNobodyEarned(ID);
    }
}
