package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * New Hand (new-hand), Plays, 3 points, Light Side.
 * Catalog wording: "Your Bionic Hand deploys on your Disarmed character."
 * <p>
 * Bionic Hand (5_12): "Use 2 Force to deploy on a Disarmed character. Cancels the disarming card." Dark disarms Luke with
 * Disarmed (1_214: "If both players have a character with a weapon present at same site, deploy on that opponent's
 * character during any control phase"): Luke with a Blaster (1_152) faces a Stormtrooper with a Blaster Rifle (1_312).
 * The Virtual Bionic Hand (1106_4, "Deploy on Luke") needs no Disarmed character. See {@link DeviceTable}.
 */
public class Achievement_new_hand_Tests {
    private static final String ID = "new-hand";

    @Test
    public void NewHandCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("New Hand", row.name());
        assertEquals("Your Bionic Hand deploys on your Disarmed character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Luke (Blaster) and a Stormtrooper (Blaster Rifle) at Light's site; {@code hand} in Light's hand. */
    private static void table(VirtualTableScenario scn, String hand) {
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, stormtrooper);
        scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
        scn.AttachCardsTo(stormtrooper, scn.GetDSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
        scn.MoveCardsToLSHand(scn.GetLSCard(hand));
    }

    /** Dark's control phase: Disarmed on Luke. */
    private static void disarmLuke(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.DSDeployCard(scn.GetDSCard("disarmed"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isDisarmed());
    }

    /** Light's deploy phase: {@code hand} deploys on Luke. */
    private static void handOnLuke(VirtualTableScenario scn, String hand) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        scn.LSDeployCard(scn.GetLSCard(hand));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("luke"), scn.GetLSCard(hand).getAttachedTo());
    }

    @Test
    public void BionicHandOnTheDisarmedLukeEarnsItForLightOnly() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        table(scn, "hand");

        disarmLuke(scn);
        handOnLuke(scn, "hand");
        // "Cancels the disarming card": Luke is re-armed.
        assertFalse(scn.GetLSCard("luke").isDisarmed());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void VirtualBionicHandOnAnArmedLukeEarnsNothing() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        table(scn, "vhand");

        // Luke is not Disarmed: the Virtual Bionic Hand deploys on him anyway.
        handOnLuke(scn, "vhand");
        assertFalse(scn.GetLSCard("luke").isDisarmed());

        awards.AssertNobodyEarned(ID);
    }
}
