package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Cover Me (cover-me), Ships and places, 3 points, Dark Side.
 * Catalog wording: "Your Boosted TIE Cannon hits a starfighter."
 * <p>
 * At Kashyyyk (2_64) Dark's TIE Advanced x1 (1_303) carries a Boosted TIE Cannon (1_313: "May target a starship using
 * 1 Force. Draw destiny. Subtract 1 if targeting a capital starship. Add 1 if targeting a starfighter. Target hit if
 * total destiny > defense value"). Light has an X-wing (1_146, maneuver 4) and a Corellian Corvette (1_140, armor 4).
 */
public class Achievement_cover_me_Tests {
    private static final String ID = "cover-me";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("kashyyyk", "2_64", "xwing", "1_146", "corvette", "1_140"),
                Map.of("tie", "1_303", "cannon", "1_313"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetLSCard("corvette"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon"));
        return scn;
    }

    @Test
    public void CoverMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cover Me", row.name());
        assertEquals("Your Boosted TIE Cannon hits a starfighter.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BoostedTieCannonHittingTheXwingEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var xwing = scn.GetLSCard("xwing");

        B33Table.darkBattles(scn, scn.GetLSCard("kashyyyk"));
        // 4 + 1 (starfighter) = 5 > the X-wing's maneuver 4: hit.
        assertEquals(4, scn.GetDefense(xwing));
        B33Table.darkFires(scn, scn.GetDSCard("cannon"), xwing, 4);

        assertTrue(xwing.isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BoostedTieCannonMissingTheXwingDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var xwing = scn.GetLSCard("xwing");

        B33Table.darkBattles(scn, scn.GetLSCard("kashyyyk"));
        // 3 + 1 = 4 is not more than maneuver 4: a miss.
        B33Table.darkFires(scn, scn.GetDSCard("cannon"), xwing, 3);

        assertFalse(xwing.isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BoostedTieCannonHittingTheCapitalCorvetteDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var corvette = scn.GetLSCard("corvette");

        B33Table.darkBattles(scn, scn.GetLSCard("kashyyyk"));
        // 6 - 1 (capital starship) = 5 > the Corvette's armor 4: hit, but the Corvette is no starfighter.
        assertEquals(4, scn.GetDefense(corvette));
        B33Table.darkFires(scn, scn.GetDSCard("cannon"), corvette, 6);

        assertTrue(corvette.isHit());
        awards.AssertNobodyEarned(ID);
    }
}
