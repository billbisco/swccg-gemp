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
 * Backseat Driver (backseat-driver), Plays, 3 points, Light Side.
 * Catalog wording: "Your Luke's Backpack carries a character."
 * <p>
 * Luke's Backpack (4_12, on Luke): "May also carry Yoda, Kabe or any one Jawa or Ewok (as if riding a creature
 * vehicle)." Light deploys Kabe (1_14) aboard the Backpack. See {@link DeviceTable}.
 */
public class Achievement_backseat_driver_Tests {
    private static final String ID = "backseat-driver";

    @Test
    public void BackseatDriverCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Backseat Driver", row.name());
        assertEquals("Your Luke's Backpack carries a character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Luke with his Backpack at Light's site; Kabe in hand; Light's deploy phase. */
    private static void backpack(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.AttachCardsTo(luke, scn.GetLSCard("backpack"));
        scn.MoveCardsToLSHand(scn.GetLSCard("kabe"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
    }

    @Test
    public void KabeDeploysIntoTheBackpackAndEarnsItForLightOnly() {
        var scn = DeviceTable.table();
        var kabe = scn.GetLSCard("kabe");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        backpack(scn);

        scn.LSDeployCard(kabe);
        scn.LSChooseCard(scn.GetLSCard("backpack"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("backpack"), kabe.getAttachedTo());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void KabeDeployedToTheSiteIsNotCarried() {
        var scn = DeviceTable.table();
        var kabe = scn.GetLSCard("kabe");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        backpack(scn);

        scn.LSDeployCard(kabe);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, kabe);

        awards.AssertNobodyEarned(ID);
    }
}
