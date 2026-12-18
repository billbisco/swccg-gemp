package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Saving Up (credits-will-do-fine; the id is kept from the row's old name), Force group, 3 points, Generic.
 * Catalog wording: "You have 20 or more cards in your Force Pile at once."
 * <p>
 * The Force Pile is counted each time Force is activated. Light's Force Pile is empty when its first activate phase
 * starts; 8 (or 7) Force already in it are put there with the test helper, then the last Force is activated for real
 * (see ActivationTable).
 */
public class Achievement_credits_will_do_fine_Tests {
    private static final String ID = "credits-will-do-fine";

    @Test
    public void SavingUpCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Saving Up", row.name());
        assertEquals("You have 20 or more cards in your Force Pile at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwentyInTheForcePileEarnItForLightOnly() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.lightLocations(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertEquals(0, scn.GetLSForcePileCount());
        scn.LSActivateForceCheat(8);
        ActivationTable.lightActivates(scn, 12);
        // 8 + 12 = 20.
        assertEquals(20, scn.GetLSForcePileCount());

        awards.AssertEarned(scn.LS, ID);
        assertEquals("20", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwentyInTheForcePileEarnItForDarkOnly() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.darkLocations(scn);
        // Dark's first activate phase began before the locations arrived; its next one counts them.
        scn.SkipToDSTurn(Phase.ACTIVATE);
        // 3 activated in Dark's first turn are still in its Force Pile.
        assertEquals(3, scn.GetDSForcePileCount());
        scn.DSActivateForceCheat(5);
        ActivationTable.darkActivates(scn, 12);
        assertEquals(20, scn.GetDSForcePileCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void NineteenInTheForcePileDoNotEarnIt() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.lightLocations(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertEquals(0, scn.GetLSForcePileCount());
        scn.LSActivateForceCheat(7);
        ActivationTable.lightActivates(scn, 12);
        assertEquals(19, scn.GetLSForcePileCount());

        awards.AssertNobodyEarned(ID);
    }
}
