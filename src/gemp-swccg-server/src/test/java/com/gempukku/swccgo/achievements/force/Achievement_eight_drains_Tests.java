package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Eight Drains (eight-drains), Force group, 5 points.
 * Catalog wording: "You cancel 8 or more Force drains in one game."
 * <p>
 * Entrenchment (Light) and Den Of Thieves (Dark) each cancel one Force drain a turn by stacking a character from hand.
 */
public class Achievement_eight_drains_Tests {
    private static final String ID = "eight-drains";

    @Test
    public void EightDrainsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Eight Drains", row.name());
        assertEquals("You cancel 8 or more Force drains in one game.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void EightCancelsByLightSideEarnIt() {
        var scn = ForceDrains.open();
        var site = scn.GetLSCard("narrow1");
        var entrenchment = scn.GetLSCard("entrenchment");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.MoveCardsToLSSideOfTable(entrenchment);

        scn.SkipToPhase(Phase.CONTROL);
        cancelWithEntrenchment(scn, scn.GetLSFiller(1));
        for (int i = 2; i <= 8; i++) {
            scn.SkipToDSTurn(Phase.CONTROL);
            cancelWithEntrenchment(scn, scn.GetLSFiller(i));
        }

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SevenCancelsDoNotEarnIt() {
        var scn = ForceDrains.open();
        var site = scn.GetLSCard("narrow1");
        var entrenchment = scn.GetLSCard("entrenchment");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.MoveCardsToLSSideOfTable(entrenchment);

        scn.SkipToPhase(Phase.CONTROL);
        cancelWithEntrenchment(scn, scn.GetLSFiller(1));
        for (int i = 2; i <= 7; i++) {
            scn.SkipToDSTurn(Phase.CONTROL);
            cancelWithEntrenchment(scn, scn.GetLSFiller(i));
        }

        awards.AssertNobodyEarned(ID);
    }

    /** One Rebel in hand, so Entrenchment stacks that Rebel and cancels the drain. */
    private static void cancelWithEntrenchment(VirtualTableScenario scn, PhysicalCardImpl rebel) {
        var site = scn.GetLSCard("narrow1");
        scn.MoveCardsToHand(rebel);
        scn.DSForceDrainAt(site);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("entrenchment"), "Cancel Force drain");
        scn.PassAllResponses();
    }
}
