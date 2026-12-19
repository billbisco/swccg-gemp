package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Angle The Deflector Shield (angle-the-deflector-shield), Plays group, 5 points, Generic.
 * Catalog wording: "You have 6 Defensive Shields on table at once."
 * <p>
 * A player with 5 Defensive Shields on table plays a sixth from under their Starting Effect (see ShieldTable).
 * Shields can also be ordinary cards in the deck and played from hand (in GEMP, during your control phase), so 6 or
 * more needs no Virtual cards (Bill, 18 Dec 2026); the count is the shields on table, however they came.
 */
public class Achievement_angle_the_deflector_shield_Tests {
    private static final String ID = "angle-the-deflector-shield";

    @Test
    public void AngleTheDeflectorShieldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Angle The Deflector Shield", row.name());
        assertEquals("You have 6 Defensive Shields on table at once.", row.description());
        assertEquals(5, row.points());
        assertEquals("Interrupts & Effects", row.group());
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
    public void PlayingASixthShieldFromHandEarnsIt() {
        var scn = ShieldTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        for (int i = 1; i <= 5; i++)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield" + i));
        var sixth = scn.GetDSCard("shield6");
        scn.MoveCardsToDSHand(sixth);
        scn.SkipToPhase(Phase.CONTROL);

        // A Defensive Shield kept in the deck is played from hand like any other card; no Starting Effect needed.
        assertTrue(scn.DSCardPlayAvailable(sixth));
        scn.DSPlayCard(sixth);
        scn.PassAllResponses();

        assertTrue(sixth.getZone().isInPlay());
        assertEquals(6, ShieldTable.onTable(scn, scn.DS));
        awards.AssertEarned(scn.DS, ID);
        assertEquals("6", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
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
