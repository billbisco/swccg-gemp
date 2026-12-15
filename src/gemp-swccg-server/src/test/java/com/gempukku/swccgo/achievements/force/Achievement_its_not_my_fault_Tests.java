package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * It's Not My Fault! (its-not-my-fault), Force group, 1 point. The "it happened to you" row of Eight Drains.
 * Catalog wording: "An opponent cancels 8 or more of your Force drains in one game."
 * <p>
 * Dark Force drains at Light's site every turn; Light's Entrenchment cancels each drain by stacking a Rebel from hand.
 */
public class Achievement_its_not_my_fault_Tests {
    private static final String ID = "its-not-my-fault";

    @Test
    public void ItsNotMyFaultCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It's Not My Fault!", row.name());
        assertEquals("An opponent cancels 8 or more of your Force drains in one game.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void EightOfDarksDrainsCanceledEarnItForDarkSideOnly() {
        var scn = ForceDrains.open();
        var site = scn.GetLSCard("narrow1");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("entrenchment"));

        scn.SkipToPhase(Phase.CONTROL);
        cancelWithEntrenchment(scn, scn.GetLSFiller(1));
        for (int i = 2; i <= 8; i++) {
            scn.SkipToDSTurn(Phase.CONTROL);
            cancelWithEntrenchment(scn, scn.GetLSFiller(i));
        }

        // Dark is the player whose 8 drains were canceled; Light earns Eight Drains instead.
        awards.AssertEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, "eight-drains");
    }

    @Test
    public void SevenCanceledDrainsEarnNothing() {
        var scn = ForceDrains.open();
        var site = scn.GetLSCard("narrow1");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("entrenchment"));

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
