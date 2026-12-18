package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Its Energy Surrounds Us (its-energy-surrounds-us), Force group, 5 points, Generic.
 * Catalog wording: "You activate 16 or more Force in one turn."
 * <p>
 * The next step up from Feel The Force (see ActivationTable).
 */
public class Achievement_its_energy_surrounds_us_Tests {
    private static final String ID = "its-energy-surrounds-us";

    @Test
    public void ItsEnergySurroundsUsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Its Energy Surrounds Us", row.name());
        assertEquals("You activate 16 or more Force in one turn.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SixteenActivatedEarnItForLightOnly() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.lightLocations(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivates(scn, 16);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("16", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, "feel-the-force");
    }

    @Test
    public void SixteenActivatedEarnItForDarkOnly() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.darkLocations(scn);
        // Dark's first activate phase began before the locations arrived; its next one counts them.
        scn.SkipToDSTurn(Phase.ACTIVATE);
        ActivationTable.darkActivates(scn, 16);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FifteenActivatedDoNotEarnIt() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.lightLocations(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivates(scn, 15);
        ActivationTable.lightEndsActivation(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, "feel-the-force");
    }

    @Test
    public void EightAndEightInOneTurnEarnIt() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.lightLocations(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivates(scn, 8);
        scn.DSPass();
        ActivationTable.lightActivates(scn, 8);

        awards.AssertEarned(scn.LS, ID);
    }
}
