package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Your Droids, They'll Have To Wait Outside (your-droids-theyll-have-to-wait-outside), Plays, 3 points, Generic.
 * Catalog wording: "You have 3 or more anti-droid cards on table at once, in any mix of Droid Detector, Wuher, Restraining Bolt and Dismantle On Sight."
 * <p>
 * Counted when one of the four titles deploys, over the deploying player's own cards on table. Dark: Droid Detector
 * (1_202, "Deploy at any interior site", not unique), Wuher (1_198) and Restraining Bolt (1_205, "Deploy on any
 * droid"). Light: Restraining Bolt (1_38) and Dismantle On Sight (5_22, on a droid with armor). Played at Tatooine:
 * Cantina (1_290). See {@link DeviceTable}.
 */
public class Achievement_your_droids_theyll_have_to_wait_outside_Tests {
    private static final String ID = "your-droids-theyll-have-to-wait-outside";

    @Test
    public void YourDroidsTheyllHaveToWaitOutsideCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Your Droids, They'll Have To Wait Outside", row.name());
        assertEquals("You have 3 or more anti-droid cards on table at once, in any mix of Droid Detector, Wuher, Restraining Bolt and Dismantle On Sight.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdDroidDetectorEarnsItForDarkOnly() {
        var scn = DeviceTable.table();
        var cantina = scn.GetDSCard("cantina");
        var third = scn.GetDSCard("detector3");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("detector"), scn.GetDSCard("detector2"));
        scn.MoveCardsToDSHand(third);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);

        scn.DSDeployCard(third);
        scn.DSChooseCard(cantina);
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, third);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void WuherABoltAndADroidDetectorEarnItForDark() {
        var scn = DeviceTable.table();
        var cantina = scn.GetDSCard("cantina");
        var detector = scn.GetDSCard("detector");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        // Wuher away from the droid: his control-phase text would make a droid present lost.
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("wuher"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("r2"));
        scn.AttachCardsTo(scn.GetLSCard("r2"), scn.GetDSCard("bolt"));
        scn.MoveCardsToDSHand(detector);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);

        // Wuher + Restraining Bolt + Droid Detector = 3.
        scn.DSDeployCard(detector);
        scn.DSChooseCard(cantina);
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, detector);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThirdRestrainingBoltEarnsItForLightOnly() {
        var scn = DeviceTable.table();
        var site = scn.GetLSStartingLocation();
        var bolt = scn.GetLSCard("bolt");
        var bolt2 = scn.GetLSCard("bolt2");
        var bolt3 = scn.GetLSCard("bolt3");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetLSCard("c3po"), scn.GetLSCard("r5d4"));
        scn.MoveCardsToLSHand(bolt, bolt2, bolt3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(10);

        // Light deploys three Restraining Bolts on its own droids; the opponent passes in between.
        scn.LSDeployCard(bolt);
        scn.LSChooseCard(scn.GetLSCard("r2"));
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(bolt2);
        scn.LSChooseCard(scn.GetLSCard("c3po"));
        scn.PassAllResponses();
        awards.AssertNobodyEarned(ID);
        scn.DSPass();
        scn.LSDeployCard(bolt3);
        scn.LSChooseCard(scn.GetLSCard("r5d4"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("r5d4"), bolt3.getAttachedTo());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoDroidDetectorsAreNotEnough() {
        var scn = DeviceTable.table();
        var cantina = scn.GetDSCard("cantina");
        var second = scn.GetDSCard("detector2");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("detector"));
        scn.MoveCardsToDSHand(second);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);

        scn.DSDeployCard(second);
        scn.DSChooseCard(cantina);
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, second);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheOpponentsBoltDoesNotCount() {
        var scn = DeviceTable.table();
        var cantina = scn.GetDSCard("cantina");
        var second = scn.GetDSCard("detector2");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("detector"));
        // Light's own Restraining Bolt on Light's R2-D2: 1 Dark detector + 1 Light bolt + the new detector = 2 for Dark.
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("r2"));
        scn.AttachCardsTo(scn.GetLSCard("r2"), scn.GetLSCard("bolt"));
        scn.MoveCardsToDSHand(second);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);

        scn.DSDeployCard(second);
        scn.DSChooseCard(cantina);
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, second);

        awards.AssertNobodyEarned(ID);
    }
}
