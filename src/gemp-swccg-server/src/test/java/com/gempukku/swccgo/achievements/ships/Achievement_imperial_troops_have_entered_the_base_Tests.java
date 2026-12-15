package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Imperial Troops Have Entered the Base (imperial-troops-have-entered-the-base), Ships and places, 1 point, Light Side.
 * Catalog wording: "Your Hoth: Main Power Generators (1st Marker) is blown away."
 * The 1st Marker site belongs to Light.
 */
public class Achievement_imperial_troops_have_entered_the_base_Tests {
    private static final String ID = "imperial-troops-have-entered-the-base";

    @Test
    public void ImperialTroopsHaveEnteredTheBaseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Imperial Troops Have Entered the Base", row.name());
        assertEquals("Your Hoth: Main Power Generators (1st Marker) is blown away.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void GeneratorsBlownAwayEarnsItForTheirOwnerOnly() {
        var scn = MainPowerGeneratorsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        MainPowerGeneratorsHarness.fire(scn, 7, true);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AMissedShotEarnsNothing() {
        var scn = MainPowerGeneratorsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        MainPowerGeneratorsHarness.fire(scn, 0, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlowingAwayTheHothSystemDoesNotEarnIt() {
        var scn = CommencePrimaryIgnitionHarness.armed("hoth", "3_55", Title.Hoth);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "hoth", 7, true);

        awards.AssertNobodyEarned(ID);
    }
}
