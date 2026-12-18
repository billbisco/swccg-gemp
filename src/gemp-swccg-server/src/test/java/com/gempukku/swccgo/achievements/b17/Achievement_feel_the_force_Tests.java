package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Feel The Force (feel-the-force), Force group, 3 points, Generic.
 * Catalog wording: "You activate 12 or more Force in one turn."
 * <p>
 * Activation with the real "Activate Force" action at many Force icons (see ActivationTable). Every activation in the
 * turn adds up; the count starts again next turn.
 */
public class Achievement_feel_the_force_Tests {
    private static final String ID = "feel-the-force";

    @Test
    public void FeelTheForceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Feel The Force", row.name());
        assertEquals("You activate 12 or more Force in one turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwelveActivatedEarnItForLightOnly() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.lightLocations(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivates(scn, 12);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("12", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwelveActivatedEarnItForDarkOnly() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.darkLocations(scn);
        // Dark's first activate phase began before the locations arrived; its next one counts them.
        scn.SkipToDSTurn(Phase.ACTIVATE);
        ActivationTable.darkActivates(scn, 12);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ElevenActivatedDoNotEarnIt() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.lightLocations(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivates(scn, 11);
        ActivationTable.lightEndsActivation(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SixAndSixInOneTurnEarnIt() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.lightLocations(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivates(scn, 6);
        scn.DSPass();
        ActivationTable.lightActivates(scn, 6);

        // Two actions, one turn: 6 + 6 = 12.
        awards.AssertEarned(scn.LS, ID);
    }

    @Test
    public void ElevenThisTurnAndElevenNextTurnDoNotEarnIt() {
        var scn = ActivationTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ActivationTable.lightLocations(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivates(scn, 11);
        ActivationTable.lightEndsActivation(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        ActivationTable.lightActivates(scn, 11);

        awards.AssertNobodyEarned(ID);
    }
}
