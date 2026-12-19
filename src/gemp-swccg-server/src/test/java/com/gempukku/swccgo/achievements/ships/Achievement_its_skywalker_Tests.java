package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * It's Skywalker (its-skywalker), Ships and places, 3 points, Generic.
 * Catalog wording: "You draw 3 race destiny in one podrace draw."
 * Anakin's Podracer draws 2 race destiny, or 3 (keep 2) on the turn after Light trails in its draw phase.
 * Here Light draws 0 and 1 while Dark draws a 7 onto the arena; in Light's draw phase Light trails 1 to 7, so in
 * Dark's next control phase Anakin's Podracer draws 3.
 */
public class Achievement_its_skywalker_Tests {
    private static final String ID = "its-skywalker";

    @Test
    public void ItsSkywalkerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It's Skywalker", row.name());
        assertEquals("You draw 3 race destiny in one podrace draw.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AnakinsPodracerDrawingThreeEarnsItOnceForLightOnly() {
        var scn = PodraceHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);
        PodraceHarness.initiate(scn);
        PodraceHarness.lightDrawsTwo(scn, scn.GetLSDestiny(0), scn.GetLSDestiny(1));
        PodraceHarness.darkDrawsOne(scn, scn.GetDSDestiny(7));
        PodraceHarness.lightThenDarkPass(scn);
        assertEquals(1, PodraceHarness.raceTotal(scn, scn.LS), scn.epsilon);
        assertEquals(7, PodraceHarness.raceTotal(scn, scn.DS), scn.epsilon);

        PodraceHarness.nextDarkControlPhase(scn);
        scn.DSPass();
        PodraceHarness.lightDrawsThreeAndKeepsTwo(scn);

        // 1 + 7 + 6 = 14.
        assertEquals(14, PodraceHarness.raceTotal(scn, scn.LS), scn.epsilon);
        awards.AssertEarned(scn.LS, ID);
        assertEquals("3", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnakinsPodracerDrawingTheUsualTwoEarnsNothing() {
        var scn = PodraceHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);
        PodraceHarness.initiate(scn);

        PodraceHarness.lightDrawsTwo(scn, scn.GetLSDestiny(7), scn.GetLSCard("seven"));

        assertEquals(14, PodraceHarness.raceTotal(scn, scn.LS), scn.epsilon);
        awards.AssertNobodyEarned(ID);
    }
}
