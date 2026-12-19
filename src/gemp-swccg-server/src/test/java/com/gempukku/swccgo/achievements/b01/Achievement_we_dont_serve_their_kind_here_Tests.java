package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * We Don't Serve Their Kind Here (we-dont-serve-their-kind-here), People, 3 points, Dark Side.
 * Catalog wording: "Your Wuher makes 1 or more of an opponent's weapons or droids lost."
 * <p>
 * Wuher (Premiere): "If at the beginning of your control phase any weapons or droids are present at same site, all of
 * them are lost." Dark's own droids there are lost too, but only an opponent's count.
 */
public class Achievement_we_dont_serve_their_kind_here_Tests {
    private static final String ID = "we-dont-serve-their-kind-here";

    static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("cz3", "1_006");        // CZ-3 (Seezee-Three), a droid
                }},
                new HashMap<>() {{
                    put("wuher", "1_198");
                    put("r1g4", "1_192");       // R1-G4 (Arone-Geefour), Dark's own droid
                }});
    }

    /** Dark's control phase begins with Wuher, CZ-3 and R1-G4 at one site: Dark picks the order, both are lost. */
    static void wuherLosesBothDroids(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExpectDecision("Choose card to be lost");
        scn.DSChooseCard(scn.GetLSCard("cz3"));
        scn.PassAllResponsesUntil("Choose Control action or Pass");
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("cz3"), scn.GetDSCard("r1g4"));
    }

    /** Dark's control phase begins with Wuher and only R1-G4 at his site: it is lost. */
    static void wuherLosesDarksOwnDroid(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassAllResponsesUntil("Choose Control action or Pass");
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("r1g4"));
    }

    @Test
    public void WeDontServeTheirKindHereCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We Don't Serve Their Kind Here", row.name());
        assertEquals("Your Wuher makes 1 or more of an opponent's weapons or droids lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void WuherLosingAnOpponentsDroidEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("wuher"), scn.GetLSCard("cz3"), scn.GetDSCard("r1g4"));

        wuherLosesBothDroids(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WuherLosingOnlyDarksOwnDroidDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("wuher"), scn.GetDSCard("r1g4"));

        wuherLosesDarksOwnDroid(scn);

        awards.AssertNobodyEarned(ID);
    }
}
