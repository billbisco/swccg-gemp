package com.gempukku.swccgo.achievements.reach;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Landspeed 3 (landspeed-3), Reach group, 3 points.
 * Catalog wording: "You have a character with landspeed 3 or more."
 * <p>
 * Kal'Falnl C'ndros and MSE-6 'Mouse' Droid are landspeed 3. Tzizvvt is landspeed 2.
 */
public class Achievement_landspeed_3_Tests {
    private static final String ID = "landspeed-3";

    @Test
    public void Landspeed3CatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Landspeed 3", row.name());
        assertEquals("You have a character with landspeed 3 or more.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void Landspeed3EarnsItForLightSideOnly() {
        var scn = light(true);
        var quorsav = scn.GetLSCard("quorsav");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quorsav);
        assertEquals(3f, scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), quorsav), scn.epsilon);
        ReachNotice.phase(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void Landspeed3EarnsItForDarkSideOnly() {
        var scn = light(false);
        var mouse = scn.GetDSCard("mouse");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mouse);
        assertEquals(3f, scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), mouse), scn.epsilon);
        ReachNotice.phase(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void Landspeed2EarnsNothing() {
        var scn = light(true);
        PhysicalCardImpl brizzit = scn.GetLSCard("brizzit");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), brizzit);
        assertEquals(2f, scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), brizzit), scn.epsilon);
        ReachNotice.phase(scn);

        awards.AssertNobodyEarned(ID);
    }

    /** {@code fast} is Kal'Falnl (3). Otherwise the deck holds Tzizvvt (2) or the Mouse Droid (3). */
    private static VirtualTableScenario light(boolean lightCharacter) {
        HashMap<String, String> lightCards = new HashMap<>();
        HashMap<String, String> darkCards = new HashMap<>();
        if (lightCharacter) {
            lightCards.put("quorsav", "1_15");
            lightCards.put("brizzit", "2_22");
        } else {
            darkCards.put("mouse", "1_188");
        }
        return new VirtualTableScenario(
                lightCards,
                darkCards,
                5,
                5,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }
}
