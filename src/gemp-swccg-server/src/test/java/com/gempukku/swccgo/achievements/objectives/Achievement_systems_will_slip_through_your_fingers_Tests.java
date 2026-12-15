package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Systems Will Slip Through Your Fingers (systems-will-slip-through-your-fingers), Objectives group, 5 points,
 * Light Side.
 * Catalog wording: "Your Hidden Base flips."
 * <p>
 * Hidden Base is deployed by its own startup text: it deploys Rendezvous Point and places Alderaan (parsec 2, the
 * only planet system outside the deck) face down as the 'Hidden Base'. Its text: "Flip this card any time after you
 * have deployed five battleground systems and your 'Hidden Base' system." Light deploys the systems from hand in
 * its deploy phase; Hidden Base counts each one as it is deployed. Kessel, Tatooine, Yavin 4, Corellia and Endor
 * each have Light and Dark icons (battlegrounds); Alderaan has only a Light icon.
 */
public class Achievement_systems_will_slip_through_your_fingers_Tests {
    private static final String ID = "systems-will-slip-through-your-fingers";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alderaan", "1_121"); // Alderaan
                    put("kessel", "1_126"); // Kessel
                    put("tatooine", "1_127"); // Tatooine
                    put("yavin", "1_135"); // Yavin 4
                    put("corellia", "2_61"); // Corellia
                    put("endor", "8_68"); // Endor
                }},
                new HashMap<>(),
                20,
                20,
                startup(new HashMap<>() {{
                    put("objective", "7_136"); // Hidden Base / Systems Will Slip Through Your Fingers
                    put("rendezvous", "7_123"); // Rendezvous Point
                }}, scn -> { }), // Rendezvous Point and the 'Hidden Base' are the only choices: no decisions.
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                startup(new HashMap<>() {{
                    put("hidden", "1_121"); // Alderaan, outside the deck: the 'Hidden Base'
                }}, scn -> { }),
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Light deploys each system from hand in its deploy phase; Dark passes after each deploy. */
    private void deploySystems(VirtualTableScenario scn, List<String> systems) {
        for (String name : systems)
            scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String name : systems) {
            scn.LSDeployLocation(scn.GetLSCard(name));
            scn.PassAllResponses();
            scn.DSPass();
        }
        scn.LSExpectDecision("Choose Deploy action or Pass");
    }

    @Test
    public void SystemsWillSlipThroughYourFingersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Systems Will Slip Through Your Fingers", row.name());
        assertEquals("Your Hidden Base flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void FiveBattlegroundSystemsAndTheHiddenBaseLetLightFlipItAndEarnIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetLSCard("objective");
        assertNotFlipped(objective);

        deploySystems(scn, List.of("kessel", "tatooine", "yavin", "corellia", "endor", "alderaan"));
        assertTrue(scn.LSCardActionAvailable(objective, "Flip"));
        scn.LSUseCardAction(objective, "Flip");
        scn.PassAllResponses();

        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Four battleground systems and the 'Hidden Base': one battleground short, so there is no Flip action. */
    @Test
    public void FourBattlegroundSystemsAndTheHiddenBaseDoNotAllowTheFlip() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetLSCard("objective");

        deploySystems(scn, List.of("kessel", "tatooine", "yavin", "corellia", "alderaan"));

        assertFalse(scn.LSCardActionAvailable(objective, "Flip"));
        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
