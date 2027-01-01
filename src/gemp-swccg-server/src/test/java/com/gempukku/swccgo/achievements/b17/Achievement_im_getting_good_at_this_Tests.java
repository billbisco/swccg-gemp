package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I'm Getting Good At This (im-getting-good-at-this), Plays group, 3 points, Generic.
 * Catalog wording: "You play 5 different Interrupts in one turn."
 * <p>
 * Five different Interrupt titles in one turn, each played to the end (see InterruptTable). The count starts again
 * each turn.
 */
public class Achievement_im_getting_good_at_this_Tests {
    private static final String ID = "im-getting-good-at-this";

    @Test
    public void ImGettingGoodAtThisCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'm Getting Good At This", row.name());
        assertEquals("You play 5 different Interrupts in one turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FiveDifferentInterruptsEarnItForDarkOnly() {
        var scn = InterruptTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        InterruptTable.darkDeployPhaseWith(scn, "crew1", "ommni1", "defensiveFire", "fear", "supply");
        InterruptTable.darkScanningCrew(scn, "crew1");
        InterruptTable.darkOmmniBox(scn, "ommni1");
        InterruptTable.darkDefensiveFire(scn);
        InterruptTable.darkFear(scn);
        awards.AssertNotEarned(scn.DS, ID);
        InterruptTable.darkImperialSupply(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("5", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FiveDifferentInterruptsEarnItForLightOnly() {
        var scn = InterruptTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        InterruptTable.lightDeployPhaseWith(scn, "bith1", "milk", "tunnel", "allWings", "chimes");
        InterruptTable.lightBithShuffle(scn, "bith1");
        InterruptTable.lightBlueMilk(scn);
        InterruptTable.lightTunnelVision(scn);
        InterruptTable.lightAllWings(scn);
        InterruptTable.lightWindChimes(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourDifferentAndARepeatDoNotEarnIt() {
        var scn = InterruptTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        InterruptTable.darkDeployPhaseWith(scn, "crew1", "crew2", "ommni1", "defensiveFire", "fear");
        InterruptTable.darkScanningCrew(scn, "crew1");
        InterruptTable.darkOmmniBox(scn, "ommni1");
        InterruptTable.darkDefensiveFire(scn);
        InterruptTable.darkFear(scn);
        // A second Scanning Crew is a fifth Interrupt but only a fourth title.
        InterruptTable.darkScanningCrew(scn, "crew2");

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeThisTurnAndTwoNextTurnDoNotEarnIt() {
        var scn = InterruptTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        InterruptTable.darkDeployPhaseWith(scn, "crew1", "ommni1", "defensiveFire");
        InterruptTable.darkScanningCrew(scn, "crew1");
        InterruptTable.darkOmmniBox(scn, "ommni1");
        InterruptTable.darkDefensiveFire(scn);
        InterruptTable.nextDarkDeployPhaseWith(scn, "fear", "supply");
        InterruptTable.darkFear(scn);
        InterruptTable.darkImperialSupply(scn);

        awards.AssertNobodyEarned(ID);
    }
}
