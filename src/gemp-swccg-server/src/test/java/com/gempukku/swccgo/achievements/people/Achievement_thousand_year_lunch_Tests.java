package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * Thousand-Year Lunch (thousand-year-lunch), People, 1 point, Light Side.
 * Catalog wording: "Your character is eaten by an opponent's Sarlacc."
 * <p>
 * Sarlacc (7_214, Dark) attacks the Rebel Trooper (power 1) at the Great Pit Of Carkoon: ferocity 4 + destiny. See {@link CreatureHarness}.
 */
public class Achievement_thousand_year_lunch_Tests {
    private static final String ID = "thousand-year-lunch";

    @Test
    public void ThousandYearLunchCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Thousand-Year Lunch", row.name());
        assertEquals("Your character is eaten by an opponent's Sarlacc.", row.description());
        assertEquals(1, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TrooperEatenBySarlaccEarnsItForLightOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 4 + 3 = 7 > power 1.
        CreatureHarness.sarlaccAttacksTrooper(scn, 3);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("trooper").getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EatenByRancorIsNotTheSarlacc() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.rancorAttacksTrooper(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
