package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Underworld Channels (underworld-channels), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your LE-BO2D9 makes an opponent lose Force (after you complete Kessel Run or Rycar's Run)."
 * Light completes Kessel Run (1_052): Han Solo (1_011) pilots Luminous (9_077) from Hoth (3_055) to Kessel (1_126) and back.
 * In Light's next control phase LE-BO2D9 (10_9), waiting at Light's site, makes Dark lose 1 Force.
 * Near miss: Kessel Run is never made, so LE-BO2D9's text gives no Force loss.
 */
public class Achievement_underworld_channels_Tests {
    private static final String ID = "underworld-channels";

    @Test
    public void LeeboMakingDarkLoseForceAfterKesselRunEarnsItForLightOnly() {
        var scn = KesselRunHarness.ready();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leebo"));
        var awards = AchievementRecorder.attach(scn);
        KesselRunHarness.deployRun(scn);
        KesselRunHarness.reachKesselSafely(scn);
        KesselRunHarness.returnToHoth(scn);
        awards.AssertNobodyEarned(ID);

        // Light's next control phase: LE-BO2D9 makes Dark lose 1 Force (Kessel Run completed).
        scn.SkipToLSTurn(Phase.CONTROL);
        int darkLost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("leebo"), "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(darkLost + 1, scn.GetDSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WithoutACompletedRunNothingIsEarned() {
        var scn = KesselRunHarness.ready();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leebo"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.CONTROL);
        int darkLost = scn.GetDSLostPileCount();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leebo"), "Make opponent lose"));
        // The end of Light's control phase passes with no Force loss either.
        scn.SkipToPhase(Phase.DEPLOY);

        assertEquals(darkLost, scn.GetDSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void UnderworldChannelsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Underworld Channels", row.name());
        assertEquals("Your LE-BO2D9 makes an opponent lose Force (after you complete Kessel Run or Rycar's Run).", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
