package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Picked Up (picked-up), Ships and places, 3 points, Generic.
 * Catalog wording: "Your mouse droid picks up an opponent's Utinni Effect."
 * Dark's MSE-6 'Mouse' Droid (1_188) waits at Dark's starting site. Light deploys Yerka Mig (1_069, a Utinni Effect
 * deployed at a location) there, targeting a Stormtrooper at Death Star: Docking Bay 327. The mouse has reached it,
 * so Dark may relocate it onto the mouse. The MSE-6 is a Dark Side card, so only Dark can earn it.
 */
public class Achievement_picked_up_Tests {
    private static final String ID = "picked-up";

    private VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("yerka", "1_069", "dsDb", "1_124")),
                new HashMap<>(Map.of("mouse", "1_188", "trooper", "1_194")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var dsDb = scn.GetLSCard("dsDb");
        scn.MoveLocationToTable(dsDb);
        scn.MoveCardsToLocation(dsDb, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mouse"));
        scn.MoveCardsToLSHand(scn.GetLSCard("yerka"));
        return scn;
    }

    /** Light deploys Yerka Mig at the mouse's site, targeting the Stormtrooper. Dark's relocate window is next. */
    private static void lightDeploysYerkaMigNextToTheMouse(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(scn.GetLSCard("yerka"));
        scn.LSExpectDecision("Choose where to deploy");
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.LSExpectDecision("Choose target");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassResponses("Deploying");
        scn.DSExpectDecision("just deployed");
    }

    @Test
    public void PickedUpCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Picked Up", row.name());
        assertEquals("Your mouse droid picks up an opponent's Utinni Effect.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheMouseRelocatingYerkaMigEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        lightDeploysYerkaMigNextToTheMouse(scn);

        scn.DSChooseAction("Relocate Utinni Effect here");
        scn.DSExpectDecision("Choose Utinni Effect to relocate here");
        scn.DSChooseCard(scn.GetLSCard("yerka"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Deploy action");

        assertEquals(scn.GetDSCard("mouse"), scn.GetLSCard("yerka").getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DecliningToRelocateEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        lightDeploysYerkaMigNextToTheMouse(scn);

        scn.DSPass();
        scn.PassAllResponses();

        assertEquals(scn.GetDSStartingLocation(), scn.GetLSCard("yerka").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }
}
