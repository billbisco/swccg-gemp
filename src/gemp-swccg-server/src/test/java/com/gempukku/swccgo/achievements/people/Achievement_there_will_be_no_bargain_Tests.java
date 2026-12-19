package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * There Will Be No Bargain (there-will-be-no-bargain), People, 1 point, Light Side.
 * Catalog wording: "Your character is eaten by an opponent's Rancor."
 * <p>
 * Rancor (6_139, Dark) attacks the Rebel Trooper (power 1): ferocity 8 + destiny. See {@link CreatureHarness}.
 */
public class Achievement_there_will_be_no_bargain_Tests {
    private static final String ID = "there-will-be-no-bargain";

    @Test
    public void ThereWillBeNoBargainCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("There Will Be No Bargain", row.name());
        assertEquals("Your character is eaten by an opponent's Rancor.", row.description());
        assertEquals(1, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TrooperEatenByRancorEarnsItForLightOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 8 + 3 = 11 > power 1.
        CreatureHarness.rancorAttacksTrooper(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EatenBySarlaccIsNotTheRancor() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.sarlaccAttacksTrooper(scn, 3);

        awards.AssertNobodyEarned(ID);
    }
}
