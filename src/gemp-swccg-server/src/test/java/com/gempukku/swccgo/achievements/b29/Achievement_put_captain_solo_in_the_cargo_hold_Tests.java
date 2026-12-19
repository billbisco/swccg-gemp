package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Put Captain Solo In The Cargo Hold (put-captain-solo-in-the-cargo-hold), Ships and places, 3 points, Dark Side.
 * Catalog wording: "Your character aboard your Slave I escorts a captive."
 * Boba Fett (5_91) escorts Luke Skywalker (1_19) as a captive at Tatooine: Docking Bay 94 (1_291), where Slave I (5_177)
 * waits. In Dark's move phase Boba embarks on Slave I as its pilot, keeping the captive in a passenger slot.
 * Near miss: Boba embarks with no captive.
 */
public class Achievement_put_captain_solo_in_the_cargo_hold_Tests {
    private static final String ID = "put-captain-solo-in-the-cargo-hold";

    private static VirtualTableScenario ready(boolean captive) {
        var scn = B29Harness.scenario(Map.of("luke", "1_19"), Map.of("bay", "1_291", "slave", "5_177", "boba", "5_91"));
        scn.StartGame();
        var bay = scn.GetDSCard("bay");
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        if (captive) {
            scn.MoveCardsToLocation(bay, scn.GetLSCard("luke"));
            scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        }
        return scn;
    }

    /** Dark's move phase: Boba embarks on Slave I as its pilot. */
    private static void embark(VirtualTableScenario scn) {
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSActivateForceCheat(3);
        scn.DSUseCardAction(scn.GetDSCard("boba"), "Embark");
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("slave"), scn.GetDSCard("boba").getAttachedTo());
    }

    @Test
    public void BobaEmbarkingOnSlaveIWithACaptiveEarnsItForDarkOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        embark(scn);

        assertEquals(List.of(scn.GetLSCard("luke")), scn.GetDSCard("boba").getCardsEscorting());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BobaEmbarkingWithoutACaptiveEarnsNothing() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        embark(scn);

        assertEquals(List.of(), scn.GetDSCard("boba").getCardsEscorting());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void PutCaptainSoloInTheCargoHoldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Put Captain Solo In The Cargo Hold", row.name());
        assertEquals("Your character aboard your Slave I escorts a captive.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
}
