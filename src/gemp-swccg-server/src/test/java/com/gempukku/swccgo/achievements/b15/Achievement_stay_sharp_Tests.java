package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Stay Sharp! (stay-sharp), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Stay Sharp! makes an opponent's starship lost."
 * At Kashyyyk (2_64) Light's Mon Calamari Star Cruiser (9_79) carries a Heavy Turbolaser Battery (9_89) and faces Dark's
 * Imperial-Class Star Destroyer (1_302, armor 6). In Light's control phase Light plays Stay Sharp! (7_104): "fire one of
 * your starship weapons (for free) ... 'Hit' target is lost." Heavy Turbolaser Battery: "Draw two destiny. Subtract 1 when
 * targeting a capital starship."
 * Near miss: the same shot draws 1 and 3 and misses, so the Star Destroyer stays.
 */
public class Achievement_stay_sharp_Tests {
    private static final String ID = "stay-sharp";

    /** Kashyyyk: the Star Cruiser with its battery against the Star Destroyer; Stay Sharp! in Light's hand. */
    private static VirtualTableScenario ready() {
        var scn = B15Harness.scenario(
                Map.of("kashyyyk", "2_64", "cruiser", "9_79", "heavy", "9_89", "staySharp", "7_104"),
                Map.of("destroyer", "1_302"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetLSCard("cruiser"), scn.GetLSCard("heavy"));
        scn.MoveCardsToLSHand(scn.GetLSCard("staySharp"));
        return scn;
    }

    /** In Light's control phase Stay Sharp! fires the Heavy Turbolaser Battery at the Star Destroyer. */
    private static void staySharp(VirtualTableScenario scn, int first, int second) {
        scn.SkipToLSTurn(Phase.CONTROL);
        B15Harness.prepareLS(scn, first, second);
        scn.LSPlayCard(scn.GetLSCard("staySharp"));
        scn.LSExpectDecision("Choose starship weapon to fire");
        scn.LSChooseCard(scn.GetLSCard("heavy"));
        // The Star Destroyer is the only target; both players pass every response to the shot.
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Control action or Pass");
    }

    @Test
    public void StaySharpShootingDownTheStarDestroyerEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 4 + 4 - 1 = 7 > the Star Destroyer's armor 6: hit, and Stay Sharp!'s hit target is lost.
        staySharp(scn, 4, 4);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("destroyer").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AMissEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 1 + 3 - 1 = 3 is not more than armor 6: missed.
        staySharp(scn, 1, 3);

        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("destroyer").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void StaySharpCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Stay Sharp!", row.name());
        assertEquals("Your Stay Sharp! makes an opponent's starship lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
