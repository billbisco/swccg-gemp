package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Angle The Deflector Shield (angle-the-deflector-shield), Plays group, 5 points, Generic.
 * Catalog wording: "You have 6 Defensive Shields on table at once."
 * <p>
 * A player with 5 Defensive Shields on table plays a sixth from under their Starting Effect (see ShieldTable).
 * Under the printed rules a Reflections III Starting Effect plays 3 shields a game, so 6 takes Virtual cards that play
 * shields too (or the game option "Shields: no play limit"); the count is the shields on table, however they came.
 */
public class Achievement_angle_the_deflector_shield_Tests {
    private static final String ID = "angle-the-deflector-shield";

    @Test
    public void AngleTheDeflectorShieldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Angle The Deflector Shield", row.name());
        assertEquals("You have 6 Defensive Shields on table at once.", row.description());
        assertEquals(5, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void PlayingASixthShieldEarnsItForDarkOnly() {
        var scn = ShieldTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ShieldTable.darkPlaysShieldWith(scn, 5);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("6", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PlayingASixthShieldEarnsItForLightOnly() {
        var scn = ShieldTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ShieldTable.lightPlaysShieldWith(scn, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FiveShieldsDoNotEarnIt() {
        var scn = ShieldTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        ShieldTable.darkPlaysShieldWith(scn, 4);

        awards.AssertNobodyEarned(ID);
    }
}
