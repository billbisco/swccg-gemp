package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.HashMap;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Negola Dewaghi Wooldugger (negola-dewaghi-wooldugger), People, 1 point, Generic.
 * Catalog wording: "Your character is Disarmed."
 * <p>
 * Disarmed (Dark 1_214, Light 1_048) deployed on an opponent's armed character during a control phase. Luke carries a
 * Blaster, a Stormtrooper a Blaster Rifle.
 */
public class Achievement_negola_dewaghi_wooldugger_Tests {
    private static final String ID = "negola-dewaghi-wooldugger";

    @Test
    public void NegolaDewaghiWoolduggerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Negola Dewaghi Wooldugger", row.name());
        assertEquals("Your character is Disarmed.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("blaster", "1_152");
                    put("disarmed", "1_048");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("rifle", "1_312");
                    put("disarmed", "1_214");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Luke with a Blaster and a Stormtrooper with a Blaster Rifle at Dark's Marketplace. */
    private static void armBoth(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
    }

    /** Dark deploys its Disarmed on Luke in its first control phase. */
    private static void darkDisarmsLuke(VirtualTableScenario scn) {
        armBoth(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.DSDeployCard(scn.GetDSCard("disarmed"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("luke"), scn.GetDSCard("disarmed").getAttachedTo());
    }

    /** Light deploys its Disarmed on the Stormtrooper in its first control phase. */
    private static void lightDisarmsStormtrooper(VirtualTableScenario scn) {
        armBoth(scn);
        scn.MoveCardsToLSHand(scn.GetLSCard("disarmed"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.LSDeployCard(scn.GetLSCard("disarmed"));
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("stormtrooper"), scn.GetLSCard("disarmed").getAttachedTo());
    }

    @Test
    public void LukeDisarmedEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        darkDisarmsLuke(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void StormtrooperDisarmedEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        lightDisarmsStormtrooper(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DisarmingSomeoneElseDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Dark did the Disarming; its own Stormtrooper still has its rifle.
        darkDisarmsLuke(scn);

        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, "disarmed");
    }
}
