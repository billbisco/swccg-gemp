package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Saber Squadron (saber-squadron), Ships and places, 5 points, Dark Side.
 * Saber 1 (9_162), Saber 2 (9_163) and Saber 3 (9_164) sit at Kashyyyk (2_64) piloted by Baron Soontir Fel (9_99),
 * Major Turr Phennir (9_116) and DS-181-3 (9_107). Saber 4 (9_165) is there too, empty; Dark deploys DS-181-4 (9_108)
 * aboard it, so all four Sabers are on table with a pilot aboard.
 * Near miss: DS-181-4 deploys aboard a TIE Scout (1_305) at Kashyyyk instead, so Saber 4 stays empty.
 */
public class Achievement_saber_squadron_Tests {
    private static final String ID = "saber-squadron";

    private static VirtualTableScenario ready() {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64"),
                Map.of("saber1", "9_162", "saber2", "9_163", "saber3", "9_164", "saber4", "9_165",
                        "fel", "9_99", "phennir", "9_116", "ds1813", "9_107", "ds1814", "9_108", "scout", "1_305"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("saber1"), scn.GetDSCard("saber2"), scn.GetDSCard("saber3"),
                scn.GetDSCard("saber4"), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("saber1"), scn.GetDSCard("fel"));
        scn.BoardAsPilot(scn.GetDSCard("saber2"), scn.GetDSCard("phennir"));
        scn.BoardAsPilot(scn.GetDSCard("saber3"), scn.GetDSCard("ds1813"));
        return scn;
    }

    @Test
    public void SaberSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Saber Squadron", row.name());
        assertEquals("Your Saber 1, Saber 2, Saber 3 and Saber 4 are all on table at once, each with a pilot aboard.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void PilotingTheFourthSaberEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var saber4 = scn.GetDSCard("saber4");

        deployDs1814Aboard(scn, saber4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DS1814AboardATieScoutLeavesSaber4EmptyAndEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        var scout = scn.GetDSCard("scout");
        var pilot = scn.GetDSCard("ds1814");

        // DS-181-4 deploys for 2; the TIE Scout has a pilot and a passenger slot, so Dark picks the pilot slot.
        scn.MoveCardsToDSHand(pilot);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(pilot);
        scn.DSChooseCard(scout);
        scn.DSExpectDecision("capacity slot");
        scn.DSChoose("Pilot");
        scn.PassAllResponses();

        assertEquals(scout, pilot.getAttachedTo());
        awards.AssertNobodyEarned(ID);
    }

    /** Dark deploys DS-181-4 (deploy cost 2) from hand aboard {@code starship}, a TIE with only a pilot slot. */
    private static void deployDs1814Aboard(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var pilot = scn.GetDSCard("ds1814");
        scn.MoveCardsToDSHand(pilot);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(pilot);
        scn.DSChooseCard(starship);
        scn.PassAllResponses();
        assertEquals(starship, pilot.getAttachedTo());
    }
}
