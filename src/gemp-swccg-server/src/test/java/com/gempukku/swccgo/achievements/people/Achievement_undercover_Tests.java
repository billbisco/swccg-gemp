package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Undercover (undercover), People, 1 point, Generic.
 * Catalog wording: "You put a spy Undercover."
 * <p>
 * Undercover (Dark 2_129 on Garindan, Light 2_040 on Leia Organa) deployed on your own spy. See {@link SpyHarness}.
 */
public class Achievement_undercover_Tests {
    private static final String ID = "undercover";

    @Test
    public void UndercoverCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Undercover", row.name());
        assertEquals("You put a spy Undercover.", row.description());
        assertEquals(1, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkPutsGarindanUndercoverAndEarnsItForDarkOnly() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.darkPutsGarindanUndercover(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightPutsLeiaUndercoverAndEarnsItForLightOnly() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.lightPutsLeiaUndercover(scn, "stormtrooper");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BreakingCoverDoesNotEarnItAgain() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.darkPutsGarindanUndercover(scn);
        SpyHarness.garindanBreaksCover(scn);

        assertEquals(1, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }
}
