package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Carbon Chamber Testing (carbon-chamber-testing), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Carbon Chamber Testing flips."
 * <p>
 * Carbon Chamber Testing is deployed by its own startup text (Carbonite Chamber, Carbonite Chamber Console and
 * Security Tower with a Rebel from Light's Reserve Deck imprisoned there). Its text: "Flip this card if you move a
 * frozen captive to Audience Chamber." A Stormtrooper escorting a frozen Rebel Trooper makes a regular move from
 * Tatooine: Marketplace to the adjacent Jabba's Palace: Audience Chamber.
 */
public class Achievement_carbon_chamber_testing_Tests {
    private static final String ID = "carbon-chamber-testing";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("marketplace", "12_176"); // Tatooine: Marketplace
                    put("audience", "6_162"); // Jabba's Palace: Audience Chamber
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.CarbonChamberObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** A Stormtrooper at Marketplace escorting a Rebel Trooper; {@code frozen} freezes the captive. */
    private void setUp(VirtualTableScenario scn, boolean frozen) {
        var marketplace = scn.GetDSCard("marketplace");
        scn.MoveLocationToTable(marketplace);
        scn.MoveLocationToTable(scn.GetDSCard("audience"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSFiller(1));
        if (frozen)
            scn.FreezeCard(scn.GetLSFiller(1));
    }

    private void moveEscortToAudienceChamber(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scn.GetDSFiller(1), scn.GetDSCard("audience"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("audience"), scn.GetDSFiller(1).getAtLocation());
        assertTrue(scn.GetLSFiller(1).isCaptive());
    }

    @Test
    public void CarbonChamberTestingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Carbon Chamber Testing", row.name());
        assertEquals("Your Carbon Chamber Testing flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void MovingAFrozenCaptiveToAudienceChamberFlipsItAndEarnsItForDarkOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetDSCard("testing");
        setUp(scn, true);
        assertNotFlipped(objective);

        moveEscortToAudienceChamber(scn);

        assertFlipped(objective);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** The same move with a captive that is not frozen. */
    @Test
    public void MovingAnUnfrozenCaptiveToAudienceChamberDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetDSCard("testing");
        setUp(scn, false);

        moveEscortToAudienceChamber(scn);

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
