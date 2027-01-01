package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Full Deflector Shields (full-deflector-shields), Plays group, 10 points, Generic.
 * Catalog wording: "You have 10 Defensive Shields on table at once."
 * <p>
 * A player with 9 Defensive Shields on table plays a tenth from under their Starting Effect (see ShieldTable). The
 * tenth also counts for Angle The Deflector Shield (6).
 */
public class Achievement_full_deflector_shields_Tests {
    private static final String ID = "full-deflector-shields";

    @Test
    public void FullDeflectorShieldsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Full Deflector Shields", row.name());
        assertEquals("You have 10 Defensive Shields on table at once.", row.description());
        assertEquals(10, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void PlayingATenthShieldEarnsItForDarkOnly() {
        var scn = ShieldTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ShieldTable.darkPlaysShieldWith(scn, 9);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("10", awards.Detail(scn.DS, ID));
        awards.AssertEarned(scn.DS, "angle-the-deflector-shield");
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PlayingATenthShieldEarnsItForLightOnly() {
        var scn = ShieldTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ShieldTable.lightPlaysShieldWith(scn, 9);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void NineShieldsDoNotEarnIt() {
        var scn = ShieldTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ShieldTable.darkPlaysShieldWith(scn, 8);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, "angle-the-deflector-shield");
    }
}
